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

package org.youngmonkeys.payment.sandbox.service;

import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.exception.ResourceNotFoundException;
import org.youngmonkeys.ezyplatform.service.MutableSettingService;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.converter.PaymentSandboxEntityToModelConverter;
import org.youngmonkeys.payment.sandbox.converter.PaymentSandboxModelToEntityConverter;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.SavePaymentSandboxMerchantSettingsModel;
import org.youngmonkeys.payment.sandbox.repo.PaymentSandboxMerchantRepository;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxPasswords;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.DEFAULT_MERCHANT_USERNAME;

@AllArgsConstructor
public class PaymentSandboxMerchantService {

    private final MutableSettingService settingService;
    private final PaymentSandboxMerchantRepository merchantRepository;
    private final PaymentSandboxEntityToModelConverter entityToModelConverter;
    private final PaymentSandboxModelToEntityConverter modelToEntityConverter;

    private static final int VNPAY_CLIENT_KEY_LENGTH = 8;
    private static final int KEY_LENGTH = 32;
    private static final int PAYPAL_KEY_LENGTH = 78;

    public PaymentSandboxMerchantModel addMerchant(
        AddPaymentSandboxMerchantModel model
    ) {
        PaymentSandboxServiceCode serviceCode = PaymentSandboxServiceCode.of(
            model.getServiceCode()
        );
        merchantRepository.save(
            modelToEntityConverter.toEntity(
                model,
                PaymentSandboxPasswords.hash(model.getPassword()),
                generateClientKey(serviceCode),
                settingService.encryptValue(generateSecretKey(serviceCode))
            )
        );
        return getMerchantByUsername(
            model.getServiceCode(),
            model.getUsername()
        );
    }

    public void saveMerchantSettings(
        long merchantId,
        SavePaymentSandboxMerchantSettingsModel model
    ) {
        PaymentSandboxMerchant entity = getEntityByIdOrThrow(merchantId);
        modelToEntityConverter.mergeToEntity(model, entity);
        merchantRepository.save(entity);
    }

    public void regenerateSecretKey(long merchantId) {
        PaymentSandboxMerchant entity = getEntityByIdOrThrow(merchantId);
        modelToEntityConverter.mergeSecretKeyToEntity(
            settingService.encryptValue(
                generateSecretKey(
                    PaymentSandboxServiceCode.of(entity.getServiceCode())
                )
            ),
            entity
        );
        merchantRepository.save(entity);
    }

    public PaymentSandboxMerchantModel getMerchantById(long merchantId) {
        return toModel(merchantRepository.findById(merchantId));
    }

    public PaymentSandboxMerchantModel getMerchantByUsername(
        String serviceCode,
        String username
    ) {
        return isBlank(username)
            ? null
            : toModel(
                merchantRepository.findByServiceCodeAndUsername(
                    serviceCode,
                    username
                )
            );
    }

    public PaymentSandboxMerchantModel getMerchantByClientKey(
        String serviceCode,
        String clientKey
    ) {
        return isBlank(clientKey)
            ? null
            : toModel(
                merchantRepository.findByServiceCodeAndClientKey(
                    serviceCode,
                    clientKey
                )
            );
    }

    public PaymentSandboxMerchantModel getMerchantByAccountNumber(
        String serviceCode,
        String accountNumber
    ) {
        return isBlank(accountNumber)
            ? null
            : toModel(
                merchantRepository.findByServiceCodeAndAccountNumber(
                    serviceCode,
                    accountNumber
                )
            );
    }

    public PaymentSandboxMerchantModel getDefaultMerchant(
        PaymentSandboxServiceCode serviceCode
    ) {
        return getMerchantByUsername(
            serviceCode.toString(),
            DEFAULT_MERCHANT_USERNAME
        );
    }

    private PaymentSandboxMerchantModel toModel(
        PaymentSandboxMerchant entity
    ) {
        return entity == null
            ? null
            : entityToModelConverter.toModel(
                entity,
                settingService.decryptValue(entity.getSecretKey())
            );
    }

    private PaymentSandboxMerchant getEntityByIdOrThrow(long merchantId) {
        PaymentSandboxMerchant entity = merchantRepository.findById(merchantId);
        if (entity == null) {
            throw new ResourceNotFoundException("merchant");
        }
        return entity;
    }

    private String generateClientKey(PaymentSandboxServiceCode serviceCode) {
        switch (serviceCode) {
            case VNPAY:
                return PaymentSandboxCodes.randomUpperCaseCode(
                    VNPAY_CLIENT_KEY_LENGTH
                );
            case PAYPAL:
                return "A" + PaymentSandboxCodes.randomKey(PAYPAL_KEY_LENGTH);
            case PAYFS:
                return PaymentSandboxCodes.randomKey(KEY_LENGTH);
            default:
                return null;
        }
    }

    private String generateSecretKey(PaymentSandboxServiceCode serviceCode) {
        switch (serviceCode) {
            case VNPAY:
                return PaymentSandboxCodes.randomUpperCaseCode(KEY_LENGTH);
            case PAYPAL:
                return "E" + PaymentSandboxCodes.randomKey(PAYPAL_KEY_LENGTH);
            default:
                return PaymentSandboxCodes.randomKey(KEY_LENGTH);
        }
    }
}
