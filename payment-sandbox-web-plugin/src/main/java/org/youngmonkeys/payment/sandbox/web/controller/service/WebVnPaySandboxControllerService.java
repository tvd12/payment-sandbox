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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tvd12.ezyhttp.core.exception.HttpBadRequestException;
import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.VnPaySandboxCard;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.web.controller.decorator.WebPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxRedirectResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxVnPayParameterService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxWebhookService;

import java.util.Collections;
import java.util.Map;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.*;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.VNPAY;

@Service
@AllArgsConstructor
public class WebVnPaySandboxControllerService {

    private final ObjectMapper objectMapper;
    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaymentSandboxVnPayParameterService parameterService;
    private final WebPaymentSandboxWebhookService webhookService;
    private final WebPaymentSandboxModelDecorator modelDecorator;

    private static final int TOKEN_LENGTH = 40;
    private static final int TRANSACTION_NO_LENGTH = 7;

    public PaymentSandboxMerchantModel getMerchantByTmnCode(String tmnCode) {
        return merchantService.getMerchantByClientKey(
            VNPAY.toString(),
            tmnCode
        );
    }

    public String createTransaction(
        PaymentSandboxMerchantModel merchant,
        Map<String, String> parameters
    ) throws Exception {
        return transactionService.addTransaction(
            AddPaymentSandboxTransactionModel.builder()
                .merchantId(merchant.getId())
                .serviceCode(VNPAY.toString())
                .transactionCode(
                    PaymentSandboxCodes.randomUpperCaseCode(TOKEN_LENGTH)
                )
                .orderCode(parameters.get("vnp_TxnRef"))
                .amount(
                    parameterService.fromVnPayAmount(
                        parameters.get("vnp_Amount")
                    )
                )
                .currencyCode(VNPAY.getCurrencyIsoCode())
                .content(parameters.get("vnp_OrderInfo"))
                .requestData(objectMapper.writeValueAsString(parameters))
                .status(PaymentSandboxTransactionStatus.CREATED.toString())
                .build()
        ).getTransactionCode();
    }

    public WebPaymentSandboxPaymentResponse getPayment(
        PaymentSandboxTransactionModel transaction
    ) {
        return modelDecorator.decoratePayment(transaction);
    }

    public WebPaymentSandboxRedirectResponse pay(
        PaymentSandboxTransactionModel transaction,
        VnPaySandboxCard card
    ) throws Exception {
        boolean success = VNPAY_RESPONSE_CODE_SUCCESS.equals(
            card.getResponseCode()
        );
        return finishTransaction(
            transaction,
            success
                ? PaymentSandboxTransactionStatus.COMPLETED
                : PaymentSandboxTransactionStatus.FAILED,
            success
                ? "1" + PaymentSandboxCodes.randomDigits(TRANSACTION_NO_LENGTH)
                : null,
            card.getResponseCode(),
            card.getBankCode()
        );
    }

    public WebPaymentSandboxRedirectResponse cancel(
        PaymentSandboxTransactionModel transaction,
        boolean expired
    ) throws Exception {
        return finishTransaction(
            transaction,
            expired
                ? PaymentSandboxTransactionStatus.EXPIRED
                : PaymentSandboxTransactionStatus.CANCELLED,
            null,
            expired
                ? VNPAY_RESPONSE_CODE_EXPIRED
                : VNPAY_RESPONSE_CODE_CANCELLED,
            "VNPAY"
        );
    }

    @SuppressWarnings("unchecked")
    private WebPaymentSandboxRedirectResponse finishTransaction(
        PaymentSandboxTransactionModel transaction,
        PaymentSandboxTransactionStatus status,
        String transactionNo,
        String responseCode,
        String bankCode
    ) throws Exception {
        PaymentSandboxTransactionModel finished = transactionService
            .changeTransactionStatus(
                transaction.getId(),
                Collections.singleton(PaymentSandboxTransactionStatus.CREATED),
                status,
                transactionNo,
                responseCode,
                bankCode
            );
        if (finished == null) {
            throw new HttpBadRequestException(
                Collections.singletonMap("transaction", "processed")
            );
        }
        PaymentSandboxMerchantModel merchant = merchantService.getMerchantById(
            finished.getMerchantId()
        );
        webhookService.sendWebhook(merchant, finished);
        Map<String, String> parameters = objectMapper.readValue(
            finished.getRequestData(),
            Map.class
        );
        return new WebPaymentSandboxRedirectResponse(
            parameterService.toSignedUrl(
                parameters.get("vnp_ReturnUrl"),
                merchant,
                finished
            )
        );
    }
}
