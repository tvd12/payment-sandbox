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
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxUrls;
import org.youngmonkeys.payment.sandbox.web.controller.decorator.WebPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaypalSandboxModelToResponseConverter;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxRedirectResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxPaypalTokenService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSettingService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaypalSandboxValidator;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.PAYPAL;

@Service
@AllArgsConstructor
public class WebPaypalSandboxControllerService {

    private final ObjectMapper objectMapper;
    private final WebPaymentSandboxPaypalTokenService tokenService;
    private final WebPaymentSandboxSettingService settingService;
    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaypalSandboxValidator validator;
    private final WebPaymentSandboxModelDecorator modelDecorator;
    private final WebPaypalSandboxModelToResponseConverter
        modelToResponseConverter;

    private static final int ID_LENGTH = 17;

    public Map<String, Object> createAccessToken(
        PaymentSandboxMerchantModel merchant
    ) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(
            "scope",
            "https://uri.paypal.com/services/payments/payment"
        );
        response.put("access_token", tokenService.createToken(merchant));
        response.put("token_type", "Bearer");
        response.put(
            "expires_in",
            WebPaymentSandboxPaypalTokenService.TOKEN_LIFE_TIME_IN_SECONDS
        );
        return response;
    }

    public Map<String, Object> createOrder(
        PaymentSandboxMerchantModel merchant,
        Map<String, Object> request,
        Map<String, Object> purchaseUnit
    ) throws Exception {
        Map<String, Object> amount = validator.toMap(
            purchaseUnit.get("amount")
        );
        Object referenceId = purchaseUnit.get("reference_id");
        Object description = purchaseUnit.get("description");
        return toOrderResponse(
            transactionService.addTransaction(
                AddPaymentSandboxTransactionModel.builder()
                    .merchantId(merchant.getId())
                    .serviceCode(PAYPAL.toString())
                    .transactionCode(
                        PaymentSandboxCodes.randomUpperCaseCode(ID_LENGTH)
                    )
                    .orderCode(
                        referenceId == null
                            ? "default"
                            : referenceId.toString()
                    )
                    .amount(new BigDecimal(amount.get("value").toString()))
                    .currencyCode(amount.get("currency_code").toString())
                    .content(
                        description == null ? null : description.toString()
                    )
                    .requestData(objectMapper.writeValueAsString(request))
                    .status(PaymentSandboxTransactionStatus.CREATED.toString())
                    .build()
            )
        );
    }

    public Map<String, Object> getOrder(
        PaymentSandboxTransactionModel transaction
    ) {
        return toOrderResponse(transaction);
    }

    public Map<String, Object> captureOrder(
        PaymentSandboxTransactionModel transaction
    ) {
        if (transaction.getExternalId() != null) {
            throw newAlreadyCapturedException();
        }
        if (transaction.hasStatus(PaymentSandboxTransactionStatus.FAILED)) {
            throw validator.newUnprocessableException(
                "INSTRUMENT_DECLINED",
                "The instrument presented was either declined by the processor "
                    + "or bank, or it can't be used for this payment."
            );
        }
        if (!transaction.hasStatus(PaymentSandboxTransactionStatus.APPROVED)) {
            throw validator.newUnprocessableException(
                "ORDER_NOT_APPROVED",
                "Payer has not yet approved the Order for payment."
            );
        }
        PaymentSandboxTransactionModel captured = transactionService
            .changeTransactionStatus(
                transaction.getId(),
                Collections.singleton(PaymentSandboxTransactionStatus.APPROVED),
                PaymentSandboxTransactionStatus.COMPLETED,
                PaymentSandboxCodes.randomUpperCaseCode(ID_LENGTH),
                null,
                null
            );
        if (captured == null) {
            throw newAlreadyCapturedException();
        }
        return toOrderResponse(captured);
    }

    public Map<String, Object> refundCapture(
        PaymentSandboxTransactionModel transaction,
        BigDecimal amount
    ) {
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
        if (refunded == null) {
            throw validator.newUnprocessableException(
                "CAPTURE_FULLY_REFUNDED",
                "The capture has already been refunded."
            );
        }
        return modelToResponseConverter.toRefundResponse(
            refunded,
            PaymentSandboxCodes.randomUpperCaseCode(ID_LENGTH),
            amount
        );
    }

    public WebPaymentSandboxPaymentResponse getPayment(
        PaymentSandboxTransactionModel transaction
    ) {
        return modelDecorator.decoratePayment(transaction);
    }

    public WebPaymentSandboxRedirectResponse approveOrder(
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        return finishCheckout(
            transaction,
            PaymentSandboxTransactionStatus.APPROVED,
            "return_url"
        );
    }

    public WebPaymentSandboxRedirectResponse declineOrder(
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        return finishCheckout(
            transaction,
            PaymentSandboxTransactionStatus.FAILED,
            "return_url"
        );
    }

    public WebPaymentSandboxRedirectResponse cancelOrder(
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        return new WebPaymentSandboxRedirectResponse(
            getRedirectUrl(transaction, "cancel_url")
        );
    }

    private WebPaymentSandboxRedirectResponse finishCheckout(
        PaymentSandboxTransactionModel transaction,
        PaymentSandboxTransactionStatus status,
        String redirectUrlName
    ) throws Exception {
        PaymentSandboxTransactionModel changed = transactionService
            .changeTransactionStatus(
                transaction.getId(),
                Collections.singleton(PaymentSandboxTransactionStatus.CREATED),
                status,
                null,
                null,
                null
            );
        if (changed == null) {
            throw new HttpBadRequestException(
                Collections.singletonMap("order", "processed")
            );
        }
        return new WebPaymentSandboxRedirectResponse(
            getRedirectUrl(changed, redirectUrlName)
        );
    }

    @SuppressWarnings("unchecked")
    private String getRedirectUrl(
        PaymentSandboxTransactionModel transaction,
        String name
    ) throws Exception {
        Map<String, Object> request = objectMapper.readValue(
            transaction.getRequestData(),
            Map.class
        );
        Object url = validator
            .toMap(request.get("application_context"))
            .get(name);
        if (url == null) {
            Map<String, Object> paypal = validator.toMap(
                validator.toMap(request.get("payment_source")).get("paypal")
            );
            url = validator.toMap(paypal.get("experience_context")).get(name);
        }
        if (url == null || !PaymentSandboxUrls.isHttpUrl(url.toString())) {
            return null;
        }
        return url
            + (url.toString().contains("?") ? "&" : "?")
            + "token=" + transaction.getTransactionCode()
            + "&PayerID=SANDBOXBUYER1";
    }

    private RuntimeException newAlreadyCapturedException() {
        return validator.newUnprocessableException(
            "ORDER_ALREADY_CAPTURED",
            "Order already captured."
        );
    }

    private Map<String, Object> toOrderResponse(
        PaymentSandboxTransactionModel transaction
    ) {
        return modelToResponseConverter.toOrderResponse(
            transaction,
            settingService.getServiceApiUrl(PAYPAL)
        );
    }
}
