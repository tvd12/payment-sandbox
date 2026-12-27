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

package org.youngmonkeys.payment.sandbox.web.validator;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.ezyfox.io.EzyDates;
import com.tvd12.ezyhttp.core.exception.HttpBadRequestException;
import com.tvd12.ezyhttp.core.exception.HttpNotFoundException;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.constant.VnPaySandboxCard;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxUrls;
import org.youngmonkeys.payment.sandbox.web.request.WebVnPaySandboxPayRequest;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static java.util.Collections.singletonMap;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_DATE_TIME_PATTERN;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_TEST_OTP;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.VNPAY;

@EzySingleton
@AllArgsConstructor
public class WebVnPaySandboxValidator {

    private final ClockProxy clock;
    private final WebPaymentSandboxTransactionService transactionService;

    private static final int MAX_TXN_REF_LENGTH = 100;
    private static final List<String> REQUIRED_PARAMETERS = Arrays.asList(
        "vnp_Version",
        "vnp_Command",
        "vnp_TmnCode",
        "vnp_Amount",
        "vnp_CreateDate",
        "vnp_CurrCode",
        "vnp_IpAddr",
        "vnp_Locale",
        "vnp_OrderInfo",
        "vnp_OrderType",
        "vnp_ReturnUrl",
        "vnp_TxnRef",
        "vnp_SecureHash"
    );

    public String validatePayParameters(
        PaymentSandboxMerchantModel merchant,
        Map<String, String> parameters
    ) throws Exception {
        for (String name : REQUIRED_PARAMETERS) {
            if (isBlank(parameters.get(name))) {
                return "03";
            }
        }
        if (merchant == null || !merchant.isActivated()) {
            return "72";
        }
        if (!PaymentSandboxSignatures.isValidVnPayParameters(
            parameters,
            merchant.getSecretKey()
        )) {
            return "70";
        }
        if (!"pay".equals(parameters.get("vnp_Command"))
            || !"VND".equals(parameters.get("vnp_CurrCode"))
            || !parameters.get("vnp_Amount").matches("[1-9]\\d{0,13}")
            || parameters.get("vnp_TxnRef").length() > MAX_TXN_REF_LENGTH
            || !PaymentSandboxUrls.isHttpUrl(parameters.get("vnp_ReturnUrl"))
        ) {
            return "03";
        }
        String expireDate = parameters.get("vnp_ExpireDate");
        if (isBlank(expireDate)) {
            return null;
        }
        try {
            return EzyDates
                .parseDateTime(expireDate, VNPAY_DATE_TIME_PATTERN)
                .isBefore(clock.nowDateTime()) ? "15" : null;
        } catch (Exception e) {
            return "03";
        }
    }

    public PaymentSandboxTransactionModel validateTransaction(String token) {
        PaymentSandboxTransactionModel transaction = isBlank(token)
            ? null
            : transactionService.getTransactionByCode(VNPAY.toString(), token);
        if (transaction == null) {
            throw new HttpNotFoundException(
                singletonMap("transaction", "notFound")
            );
        }
        return transaction;
    }

    public PaymentSandboxTransactionModel validatePendingTransaction(
        String token
    ) {
        PaymentSandboxTransactionModel transaction = validateTransaction(token);
        if (!transaction.hasStatus(PaymentSandboxTransactionStatus.CREATED)) {
            throw new HttpBadRequestException(
                singletonMap("transaction", "processed")
            );
        }
        return transaction;
    }

    public VnPaySandboxCard validateCard(WebVnPaySandboxPayRequest request) {
        VnPaySandboxCard card = VnPaySandboxCard.ofNumber(
            request.getCardNumber()
        );
        if (card == null) {
            throw new HttpBadRequestException(
                singletonMap("cardNumber", "invalid")
            );
        }
        if (!card.getDate().equals(request.getCardDate())) {
            throw new HttpBadRequestException(
                singletonMap("cardDate", "invalid")
            );
        }
        return card;
    }

    public VnPaySandboxCard validatePayRequest(
        WebVnPaySandboxPayRequest request
    ) {
        if (request.isQrCode()) {
            return VnPaySandboxCard.VALID;
        }
        VnPaySandboxCard card = validateCard(request);
        if (!VNPAY_TEST_OTP.equals(request.getOtp())) {
            throw new HttpBadRequestException(singletonMap("otp", "invalid"));
        }
        return card;
    }

    public Map<String, Object> emptyIfNull(Map<String, Object> body) {
        return body == null ? Collections.emptyMap() : body;
    }
}
