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

package org.youngmonkeys.payment.sandbox.web.controller.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxVnPayParameterService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.VNPAY;

@Service
@AllArgsConstructor
public class WebVnPaySandboxQueryControllerService {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaymentSandboxVnPayParameterService parameterService;

    private static final int RESPONSE_ID_LENGTH = 32;
    private static final String COMMAND_QUERY = "querydr";
    private static final String COMMAND_REFUND = "refund";
    private static final String FULL_REFUND_TYPE = "02";
    private static final String PARTIAL_REFUND_TYPE = "03";
    private static final List<String> QUERY_FIELDS = Arrays.asList(
        "vnp_RequestId",
        "vnp_Version",
        "vnp_Command",
        "vnp_TmnCode",
        "vnp_TxnRef",
        "vnp_TransactionDate",
        "vnp_CreateDate",
        "vnp_IpAddr",
        "vnp_OrderInfo"
    );
    private static final List<String> REFUND_FIELDS = Arrays.asList(
        "vnp_RequestId",
        "vnp_Version",
        "vnp_Command",
        "vnp_TmnCode",
        "vnp_TransactionType",
        "vnp_TxnRef",
        "vnp_Amount",
        "vnp_TransactionNo",
        "vnp_TransactionDate",
        "vnp_CreateBy",
        "vnp_CreateDate",
        "vnp_IpAddr",
        "vnp_OrderInfo"
    );
    private static final List<String> RESPONSE_FIELDS = Arrays.asList(
        "vnp_ResponseId",
        "vnp_Command",
        "vnp_ResponseCode",
        "vnp_Message",
        "vnp_TmnCode",
        "vnp_TxnRef",
        "vnp_Amount",
        "vnp_BankCode",
        "vnp_PayDate",
        "vnp_TransactionNo",
        "vnp_TransactionType",
        "vnp_TransactionStatus",
        "vnp_OrderInfo"
    );

    public Map<String, String> handle(
        Map<String, Object> request
    ) throws Exception {
        String command = getValue(request, "vnp_Command");
        boolean refund = COMMAND_REFUND.equals(command);
        if (!refund && !COMMAND_QUERY.equals(command)) {
            return toErrorResponse("99", "Unknown command");
        }
        PaymentSandboxMerchantModel merchant = merchantService
            .getMerchantByClientKey(
                VNPAY.toString(),
                getValue(request, "vnp_TmnCode")
            );
        if (merchant == null) {
            return toErrorResponse("02", "Invalid TmnCode");
        }
        String expectedHash = PaymentSandboxSignatures.hmacSha512(
            merchant.getSecretKey(),
            joinValues(request, refund ? REFUND_FIELDS : QUERY_FIELDS)
        );
        if (!PaymentSandboxSignatures.isEqual(
            expectedHash,
            getValue(request, "vnp_SecureHash").toLowerCase()
        )) {
            return toErrorResponse("97", "Invalid Checksum");
        }
        PaymentSandboxTransactionModel transaction = transactionService
            .getLatestTransactionByOrderCode(
                merchant.getId(),
                getValue(request, "vnp_TxnRef")
            );
        if (transaction == null) {
            return toErrorResponse("91", "Transaction not found");
        }
        return refund
            ? refundTransaction(merchant, transaction, request)
            : toResponse(
                merchant,
                transaction,
                command,
                "01",
                transaction.getAmount()
            );
    }

    private Map<String, String> refundTransaction(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction,
        Map<String, Object> request
    ) throws Exception {
        if (transaction.hasStatus(PaymentSandboxTransactionStatus.REFUNDED)) {
            return toErrorResponse("94", "Refund request is duplicated");
        }
        if (!transaction.hasStatus(PaymentSandboxTransactionStatus.COMPLETED)) {
            return toErrorResponse("95", "Transaction is not successful");
        }
        String amountText = getValue(request, "vnp_Amount");
        String type = getValue(request, "vnp_TransactionType");
        if (!amountText.matches("[1-9]\\d{0,13}")) {
            return toErrorResponse("99", "Invalid amount");
        }
        BigDecimal amount = parameterService.fromVnPayAmount(amountText);
        int comparison = amount.compareTo(transaction.getAmount());
        boolean valid = FULL_REFUND_TYPE.equals(type) && comparison == 0
            || PARTIAL_REFUND_TYPE.equals(type) && comparison < 0;
        if (!valid) {
            return toErrorResponse("99", "Invalid amount or transaction type");
        }
        PaymentSandboxTransactionModel refunded = transactionService
            .changeTransactionStatus(
                transaction.getId(),
                Collections.singleton(
                    PaymentSandboxTransactionStatus.COMPLETED
                ),
                PaymentSandboxTransactionStatus.REFUNDED,
                null,
                null,
                null
            );
        return refunded == null
            ? toErrorResponse("94", "Refund request is duplicated")
            : toResponse(merchant, refunded, COMMAND_REFUND, type, amount);
    }

    private Map<String, String> toResponse(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction,
        String command,
        String transactionType,
        BigDecimal amount
    ) throws Exception {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("vnp_ResponseId", newResponseId());
        response.put("vnp_Command", command);
        response.put("vnp_ResponseCode", "00");
        response.put("vnp_Message", "Success");
        response.put("vnp_TmnCode", merchant.getClientKey());
        response.put("vnp_TxnRef", transaction.getOrderCode());
        response.put("vnp_Amount", parameterService.toVnPayAmount(amount));
        response.put("vnp_BankCode", nullToEmpty(transaction.getBankCode()));
        response.put("vnp_PayDate", parameterService.getPayDate(transaction));
        response.put(
            "vnp_TransactionNo",
            transaction.getExternalId() == null
                ? "0"
                : transaction.getExternalId()
        );
        response.put("vnp_TransactionType", transactionType);
        response.put("vnp_TransactionStatus", toTransactionStatus(transaction));
        response.put("vnp_OrderInfo", transaction.getContent());
        String data = joinValues(response, RESPONSE_FIELDS);
        if (COMMAND_QUERY.equals(command)) {
            response.put("vnp_PromotionCode", "");
            response.put("vnp_PromotionAmount", "");
            data += "||";
        }
        response.put(
            "vnp_SecureHash",
            PaymentSandboxSignatures.hmacSha512(merchant.getSecretKey(), data)
        );
        return response;
    }

    private String toTransactionStatus(
        PaymentSandboxTransactionModel transaction
    ) {
        switch (
            PaymentSandboxTransactionStatus.valueOf(transaction.getStatus())
        ) {
            case CREATED:
                return "01";
            case COMPLETED:
            case REFUNDED:
                return "00";
            default:
                return "02";
        }
    }

    private Map<String, String> toErrorResponse(String code, String message) {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("vnp_ResponseId", newResponseId());
        response.put("vnp_ResponseCode", code);
        response.put("vnp_Message", message);
        return response;
    }

    private String newResponseId() {
        return PaymentSandboxCodes.randomUpperCaseCode(RESPONSE_ID_LENGTH);
    }

    private String joinValues(Map<String, ?> values, List<String> fields) {
        return fields
            .stream()
            .map(it -> getValue(values, it))
            .collect(Collectors.joining("|"));
    }

    private String getValue(Map<String, ?> values, String name) {
        Object value = values.get(name);
        return value == null ? "" : value.toString();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
