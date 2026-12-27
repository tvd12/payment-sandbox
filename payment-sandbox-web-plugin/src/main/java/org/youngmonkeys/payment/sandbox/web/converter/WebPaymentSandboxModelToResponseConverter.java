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

package org.youngmonkeys.payment.sandbox.web.converter;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxMerchantResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxTransactionResponse;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import static org.youngmonkeys.ezyplatform.util.Numbers.toNoTrailingZerosString;

@EzySingleton
public class WebPaymentSandboxModelToResponseConverter {

    private static final String VND = "VND";

    public WebPaymentSandboxMerchantResponse toMerchantResponse(
        PaymentSandboxMerchantModel model,
        String defaultWebhookUrl,
        String serviceUrl,
        String serviceApiUrl
    ) {
        return WebPaymentSandboxMerchantResponse.builder()
            .username(model.getUsername())
            .displayName(model.getDisplayName())
            .clientKey(model.getClientKey())
            .secretKey(model.getSecretKey())
            .webhookUrl(model.getWebhookUrl())
            .defaultWebhookUrl(defaultWebhookUrl)
            .serviceUrl(serviceUrl)
            .serviceApiUrl(serviceApiUrl)
            .bankCode(model.getBankCode())
            .accountNumber(model.getAccountNumber())
            .accountName(model.getAccountName())
            .createdAt(model.getCreatedAt())
            .build();
    }

    public WebPaymentSandboxTransactionResponse toTransactionResponse(
        PaymentSandboxTransactionModel model
    ) {
        return WebPaymentSandboxTransactionResponse.builder()
            .id(model.getId())
            .transactionCode(model.getTransactionCode())
            .orderCode(model.getOrderCode())
            .externalId(model.getExternalId())
            .referenceCode(model.getReferenceCode())
            .amount(toNoTrailingZerosString(model.getAmount()))
            .formattedAmount(formatAmount(model))
            .currencyCode(model.getCurrencyCode())
            .content(model.getContent())
            .bankCode(model.getBankCode())
            .accountNumber(model.getAccountNumber())
            .webhookUrl(model.getWebhookUrl())
            .webhookRequest(model.getWebhookRequest())
            .webhookResponse(model.getWebhookResponse())
            .webhookResponseCode(model.getWebhookResponseCode())
            .webhookSentCount(model.getWebhookSentCount())
            .webhookStatus(model.getWebhookStatus())
            .status(model.getStatus())
            .createdAt(model.getCreatedAt())
            .paidAt(model.getPaidAt())
            .build();
    }

    public WebPaymentSandboxPaymentResponse toPaymentResponse(
        PaymentSandboxTransactionModel model,
        String merchantName
    ) {
        return WebPaymentSandboxPaymentResponse.builder()
            .transactionCode(model.getTransactionCode())
            .referenceCode(model.getReferenceCode())
            .merchantName(merchantName)
            .orderCode(model.getOrderCode())
            .formattedAmount(formatAmount(model))
            .currencyCode(model.getCurrencyCode())
            .content(model.getContent())
            .status(model.getStatus())
            .webhookStatus(model.getWebhookStatus())
            .createdAt(model.getCreatedAt())
            .build();
    }

    private String formatAmount(PaymentSandboxTransactionModel model) {
        BigDecimal amount = model.getAmount();
        boolean vnd = VND.equals(model.getCurrencyCode());
        return new DecimalFormat(
            vnd ? "#,##0.##" : "#,##0.00",
            DecimalFormatSymbols.getInstance(
                vnd ? Locale.GERMANY : Locale.US
            )
        ).format(amount);
    }
}
