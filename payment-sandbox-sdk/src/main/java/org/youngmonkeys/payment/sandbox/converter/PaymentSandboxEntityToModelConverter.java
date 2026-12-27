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

package org.youngmonkeys.payment.sandbox.converter;

import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransaction;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;

import java.time.LocalDateTime;

@AllArgsConstructor
public class PaymentSandboxEntityToModelConverter {

    private final ClockProxy clock;

    public PaymentSandboxTransactionModel toModel(
        PaymentSandboxTransaction entity
    ) {
        if (entity == null) {
            return null;
        }
        return PaymentSandboxTransactionModel.builder()
            .id(entity.getId())
            .merchantId(entity.getMerchantId())
            .serviceCode(entity.getServiceCode())
            .transactionCode(entity.getTransactionCode())
            .orderCode(entity.getOrderCode())
            .externalId(entity.getExternalId())
            .referenceCode(entity.getReferenceCode())
            .amount(entity.getAmount())
            .currencyCode(entity.getCurrencyCode())
            .content(entity.getContent())
            .bankCode(entity.getBankCode())
            .accountNumber(entity.getAccountNumber())
            .requestData(entity.getRequestData())
            .webhookUrl(entity.getWebhookUrl())
            .webhookRequest(entity.getWebhookRequest())
            .webhookResponse(entity.getWebhookResponse())
            .webhookResponseCode(entity.getWebhookResponseCode())
            .webhookSentCount(entity.getWebhookSentCount())
            .webhookStatus(entity.getWebhookStatus())
            .status(entity.getStatus())
            .createdAt(toTimestampOrZero(entity.getCreatedAt()))
            .updatedAt(toTimestampOrZero(entity.getUpdatedAt()))
            .paidAt(toTimestampOrZero(entity.getPaidAt()))
            .build();
    }

    public PaymentSandboxMerchantModel toModel(
        PaymentSandboxMerchant entity,
        String decryptedSecretKey
    ) {
        return PaymentSandboxMerchantModel.builder()
            .id(entity.getId())
            .serviceCode(entity.getServiceCode())
            .username(entity.getUsername())
            .hashedPassword(entity.getPassword())
            .displayName(entity.getDisplayName())
            .clientKey(entity.getClientKey())
            .secretKey(decryptedSecretKey)
            .webhookUrl(entity.getWebhookUrl())
            .bankCode(entity.getBankCode())
            .accountNumber(entity.getAccountNumber())
            .accountName(entity.getAccountName())
            .status(entity.getStatus())
            .createdAt(toTimestampOrZero(entity.getCreatedAt()))
            .build();
    }

    private long toTimestampOrZero(LocalDateTime dateTime) {
        return dateTime == null ? 0L : clock.toTimestamp(dateTime);
    }
}
