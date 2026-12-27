/*
 * Copyright 2026 youngmonkeys.org
 *
 * Licensed under the ezyplatform, Version 1.0.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://youngmonkeys.org/licenses/ezyplatform-1.0.0.txt
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.youngmonkeys.payment.sandbox.web.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tvd12.ezyfox.io.EzyDates;
import com.tvd12.ezyhttp.core.constant.HttpMethod;
import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxWebhookResultModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;
import org.youngmonkeys.payment.sandbox.web.model.WebPaymentSandboxWebhookRequestModel;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;

@Service
@AllArgsConstructor
public class WebPaymentSandboxWebhookService {

    private final ClockProxy clock;
    private final ObjectMapper objectMapper;
    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaymentSandboxVnPayParameterService vnPayParameterService;
    private final WebPaymentSandboxWebhookClient webhookClient;

    private static final int STATUS_OK = 200;
    private static final int STATUS_MULTIPLE_CHOICES = 300;
    private static final int CHECKSUM_LENGTH = 32;
    private static final long MILLIS_PER_SECOND = 1000;
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final Pattern PAYMENT_CODE_PATTERN =
        Pattern.compile("(?:^|\\s)([A-Za-z][A-Za-z0-9_.-]*\\d+)(?=\\s|$)");

    public PaymentSandboxTransactionModel sendWebhook(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        PaymentSandboxServiceCode serviceCode = merchant.getServiceCodeEnum();
        if (isBlank(merchant.getWebhookUrl())
            || serviceCode == PaymentSandboxServiceCode.PAYPAL
        ) {
            return transaction;
        }
        PaymentSandboxWebhookResultModel result = webhookClient.call(
            createRequest(serviceCode, merchant, transaction)
        );
        return transactionService.saveWebhookResult(
            transaction.getId(),
            PaymentSandboxWebhookResultModel.builder()
                .webhookUrl(result.getWebhookUrl())
                .requestBody(result.getRequestBody())
                .responseCode(result.getResponseCode())
                .responseBody(result.getResponseBody())
                .success(isSuccess(serviceCode, result))
                .build()
        );
    }

    public static String extractPaymentCode(String content) {
        if (isBlank(content)) {
            return null;
        }
        Matcher matcher = PAYMENT_CODE_PATTERN.matcher(content);
        return matcher.find() ? matcher.group(1) : null;
    }

    private WebPaymentSandboxWebhookRequestModel createRequest(
        PaymentSandboxServiceCode serviceCode,
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        switch (serviceCode) {
            case VNPAY:
                return createVnPayRequest(merchant, transaction);
            case SEPAY:
                return createPostRequest(
                    merchant,
                    Collections.singletonMap(
                        "Authorization",
                        "Apikey " + merchant.getSecretKey()
                    ),
                    objectMapper.writeValueAsString(toSepayBody(transaction))
                );
            case PAY2S:
                return createPostRequest(
                    merchant,
                    Collections.singletonMap(
                        "Authorization",
                        "Bearer " + merchant.getSecretKey()
                    ),
                    objectMapper.writeValueAsString(
                        toPay2sBody(merchant, transaction)
                    )
                );
            default:
                return createPayFsRequest(merchant, transaction);
        }
    }

    private WebPaymentSandboxWebhookRequestModel createVnPayRequest(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        return WebPaymentSandboxWebhookRequestModel.builder()
            .method(HttpMethod.GET)
            .url(
                vnPayParameterService.toSignedUrl(
                    merchant.getWebhookUrl(),
                    merchant,
                    transaction
                )
            )
            .headers(Collections.emptyMap())
            .build();
    }

    private WebPaymentSandboxWebhookRequestModel createPayFsRequest(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        Map<String, Object> body = new TreeMap<>();
        body.put("account_id", String.valueOf(merchant.getId()));
        body.put("amount", toJsonAmount(transaction.getAmount()));
        body.put("bank", transaction.getBankCode());
        body.put("bank_account_number", transaction.getAccountNumber());
        body.put("content", transaction.getContent());
        body.put(
            "transaction_date",
            Instant.ofEpochMilli(transaction.getCreatedAt()).toString()
        );
        body.put("transaction_id", transaction.getTransactionCode());
        body.put("transfer_type", "credit");
        String json = objectMapper.writeValueAsString(body);
        String timestamp = String.valueOf(
            clock.toTimestamp(clock.nowDateTime()) / MILLIS_PER_SECOND
        );
        Map<String, String> headers = new HashMap<>();
        headers.put("X-Client-API-Key", merchant.getClientKey());
        headers.put(
            "X-PayFS-Signature",
            PaymentSandboxSignatures.hmacSha256(
                merchant.getSecretKey(),
                timestamp + "." + json
            )
        );
        headers.put("X-PayFS-Timestamp", timestamp);
        headers.put("X-PayFS-Webhook-ID", String.valueOf(merchant.getId()));
        headers.put(
            "X-PayFS-Attempt",
            String.valueOf(transaction.getWebhookSentCount() + 1)
        );
        headers.put(
            "X-PayFS-Event-ID",
            UUID
                .nameUUIDFromBytes(transaction.getTransactionCode().getBytes())
                .toString()
                .replace("-", "")
        );
        return createPostRequest(merchant, headers, json);
    }

    private WebPaymentSandboxWebhookRequestModel createPostRequest(
        PaymentSandboxMerchantModel merchant,
        Map<String, String> headers,
        String body
    ) {
        Map<String, String> allHeaders = new HashMap<>(headers);
        allHeaders.put("Content-Type", "application/json");
        return WebPaymentSandboxWebhookRequestModel.builder()
            .method(HttpMethod.POST)
            .url(merchant.getWebhookUrl())
            .headers(allHeaders)
            .body(body)
            .build();
    }

    private Map<String, Object> toSepayBody(
        PaymentSandboxTransactionModel transaction
    ) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", transaction.getId());
        body.put("gateway", transaction.getBankCode());
        body.put("transactionDate", toDateTimeText(transaction));
        body.put("accountNumber", transaction.getAccountNumber());
        body.put("subAccount", null);
        body.put("code", transaction.getOrderCode());
        body.put("content", transaction.getContent());
        body.put("transferType", "in");
        body.put("description", transaction.getContent());
        body.put("transferAmount", toJsonAmount(transaction.getAmount()));
        body.put("referenceCode", transaction.getReferenceCode());
        body.put("accumulated", toJsonAmount(transaction.getAmount()));
        return body;
    }

    private Map<String, Object> toPay2sBody(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", transaction.getId());
        body.put("gateway", transaction.getBankCode());
        body.put("transactionDate", toDateTimeText(transaction));
        body.put("transactionNumber", transaction.getReferenceCode());
        body.put("accountNumber", transaction.getAccountNumber());
        body.put("content", transaction.getContent());
        body.put("transferType", "IN");
        body.put("transferAmount", toJsonAmount(transaction.getAmount()));
        body.put(
            "checksum",
            PaymentSandboxSignatures.hmacSha256(
                merchant.getSecretKey(),
                transaction.getTransactionCode()
            ).substring(0, CHECKSUM_LENGTH)
        );
        return Collections.singletonMap(
            "transactions",
            Collections.singletonList(body)
        );
    }

    private boolean isSuccess(
        PaymentSandboxServiceCode serviceCode,
        PaymentSandboxWebhookResultModel result
    ) {
        long responseCode = result.getResponseCode();
        boolean successCode = responseCode >= STATUS_OK
            && responseCode < STATUS_MULTIPLE_CHOICES;
        switch (serviceCode) {
            case VNPAY:
                Object rspCode = readJson(result.getResponseBody()).get("RspCode");
                return responseCode == STATUS_OK
                    && ("00".equals(rspCode) || "02".equals(rspCode));
            case SEPAY:
                return successCode && Boolean.TRUE.equals(
                    readJson(result.getResponseBody()).get("success")
                );
            default:
                return successCode;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> readJson(String text) {
        try {
            Map<String, Object> map = objectMapper.readValue(text, Map.class);
            return map == null ? Collections.emptyMap() : map;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private String toDateTimeText(PaymentSandboxTransactionModel transaction) {
        return EzyDates.format(
            clock.toLocalDateTime(transaction.getCreatedAt()),
            DATE_TIME_PATTERN
        );
    }

    private Object toJsonAmount(BigDecimal amount) {
        BigDecimal value = amount.stripTrailingZeros();
        return value.scale() <= 0 ? (Object) value.longValue() : value;
    }
}
