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
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchantStatus;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransaction;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxWebhookStatus;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxWebhookResultModel;
import org.youngmonkeys.payment.sandbox.model.SavePaymentSandboxMerchantSettingsModel;

import java.time.LocalDateTime;

@AllArgsConstructor
public class PaymentSandboxModelToEntityConverter {

    private final ClockProxy clock;

    public PaymentSandboxMerchant toEntity(
        AddPaymentSandboxMerchantModel model,
        String hashedPassword,
        String clientKey,
        String encryptedSecretKey
    ) {
        LocalDateTime now = clock.nowDateTime();
        PaymentSandboxMerchant entity = new PaymentSandboxMerchant();
        entity.setServiceCode(model.getServiceCode());
        entity.setUsername(model.getUsername());
        entity.setPassword(hashedPassword);
        entity.setDisplayName(model.getDisplayName());
        entity.setClientKey(clientKey);
        entity.setSecretKey(encryptedSecretKey);
        entity.setWebhookUrl(model.getWebhookUrl());
        entity.setStatus(PaymentSandboxMerchantStatus.ACTIVATED.toString());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    public PaymentSandboxTransaction toEntity(
        AddPaymentSandboxTransactionModel model
    ) {
        LocalDateTime now = clock.nowDateTime();
        PaymentSandboxTransaction entity = new PaymentSandboxTransaction();
        entity.setMerchantId(model.getMerchantId());
        entity.setServiceCode(model.getServiceCode());
        entity.setTransactionCode(model.getTransactionCode());
        entity.setOrderCode(model.getOrderCode());
        entity.setReferenceCode(model.getReferenceCode());
        entity.setAmount(model.getAmount());
        entity.setCurrencyCode(model.getCurrencyCode());
        entity.setContent(model.getContent());
        entity.setBankCode(model.getBankCode());
        entity.setAccountNumber(model.getAccountNumber());
        entity.setRequestData(model.getRequestData());
        entity.setWebhookStatus(
            PaymentSandboxWebhookStatus.NOT_SENT.toString()
        );
        entity.setStatus(model.getStatus());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        if (PaymentSandboxTransactionStatus.COMPLETED.equalsValue(
            model.getStatus()
        )) {
            entity.setPaidAt(now);
        }
        return entity;
    }

    public void mergeToEntity(
        SavePaymentSandboxMerchantSettingsModel model,
        PaymentSandboxMerchant entity
    ) {
        entity.setWebhookUrl(model.getWebhookUrl());
        entity.setBankCode(model.getBankCode());
        entity.setAccountNumber(model.getAccountNumber());
        entity.setAccountName(model.getAccountName());
        entity.setUpdatedAt(clock.nowDateTime());
    }

    public void mergeToEntity(
        PaymentSandboxWebhookResultModel model,
        PaymentSandboxTransaction entity
    ) {
        entity.setWebhookUrl(model.getWebhookUrl());
        entity.setWebhookRequest(model.getRequestBody());
        entity.setWebhookResponse(model.getResponseBody());
        entity.setWebhookResponseCode(model.getResponseCode());
        entity.setWebhookSentCount(entity.getWebhookSentCount() + 1);
        entity.setWebhookStatus(
            model.isSuccess()
                ? PaymentSandboxWebhookStatus.SUCCESS.toString()
                : PaymentSandboxWebhookStatus.FAILED.toString()
        );
        entity.setUpdatedAt(clock.nowDateTime());
    }

    public void mergeToEntity(
        PaymentSandboxTransactionStatus status,
        PaymentSandboxTransaction entity
    ) {
        LocalDateTime now = clock.nowDateTime();
        entity.setStatus(status.toString());
        entity.setUpdatedAt(now);
        if (status == PaymentSandboxTransactionStatus.COMPLETED) {
            entity.setPaidAt(now);
        }
    }

    public void mergeSecretKeyToEntity(
        String encryptedSecretKey,
        PaymentSandboxMerchant entity
    ) {
        entity.setSecretKey(encryptedSecretKey);
        entity.setUpdatedAt(clock.nowDateTime());
    }
}
