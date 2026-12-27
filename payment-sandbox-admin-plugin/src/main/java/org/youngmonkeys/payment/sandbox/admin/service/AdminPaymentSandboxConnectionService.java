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

package org.youngmonkeys.payment.sandbox.admin.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ecommerce.admin.manager.AdminPaymentServiceManager;
import org.youngmonkeys.ecommerce.admin.service.AdminEcommerceSettingService;
import org.youngmonkeys.ecommerce.admin.service.AdminPaymentServiceSettingService;
import org.youngmonkeys.ecommerce.admin.service.AdminProductCurrencyService;
import org.youngmonkeys.ecommerce.model.PaymentServiceSettingModel;
import org.youngmonkeys.payment.sandbox.admin.converter.AdminPaymentSandboxModelConverter;
import org.youngmonkeys.payment.sandbox.admin.model.AdminPaymentSandboxBackupModel;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.DEFAULT_MERCHANT_USERNAME;

@Service
@AllArgsConstructor
public class AdminPaymentSandboxConnectionService {

    private final AdminPaymentServiceManager paymentServiceManager;
    private final AdminEcommerceSettingService ecommerceSettingService;
    private final AdminPaymentServiceSettingService paymentServiceSettingService;
    private final AdminProductCurrencyService currencyService;
    private final AdminPaymentSandboxMerchantService merchantService;
    private final AdminPaymentSandboxSettingService settingService;
    private final AdminPaymentSandboxModelConverter modelConverter;

    private static final int DEFAULT_PASSWORD_LENGTH = 16;

    public void createDefaultMerchantIfNotExists(
        PaymentSandboxServiceCode code
    ) {
        if (merchantService.getDefaultMerchant(code) != null) {
            return;
        }
        String password = PaymentSandboxCodes.randomKey(
            DEFAULT_PASSWORD_LENGTH
        );
        settingService.setDefaultMerchantPassword(code, password);
        merchantService.addMerchant(
            AddPaymentSandboxMerchantModel.builder()
                .serviceCode(code.toString())
                .username(DEFAULT_MERCHANT_USERNAME)
                .password(password)
                .displayName(code.getDisplayName())
                .build()
        );
    }

    public synchronized void connect(PaymentSandboxServiceCode code) {
        createDefaultMerchantIfNotExists(code);
        PaymentServiceSettingModel current = getPaymentServiceSetting(code);
        if (settingService.getBackup(code) == null) {
            settingService.saveBackup(
                code,
                modelConverter.toBackupModel(
                    current,
                    ecommerceSettingService.getPaymentServiceSecretKey(
                        code.toString()
                    )
                )
            );
        }
        PaymentSandboxMerchantModel merchant = merchantService
            .getDefaultMerchant(code);
        if (isBlank(merchant.getWebhookUrl())) {
            merchantService.saveMerchantSettings(
                merchant.getId(),
                modelConverter.toMerchantSettingsModel(
                    merchant,
                    settingService.getDefaultWebhookUrl(code)
                )
            );
        }
        paymentServiceSettingService.savePaymentServiceSetting(
            modelConverter.toConnectedSettingModel(
                code,
                current,
                settingService.getServiceUrl(code),
                settingService.getServiceApiUrl(code),
                merchant.getClientKey(),
                getCurrencyId(code, current)
            ),
            isClientKeyHashed(code, current)
        );
        ecommerceSettingService.setPaymentServiceSecretKey(
            code.toString(),
            merchant.getSecretKey()
        );
        settingService.addConnectedServiceCode(code);
    }

    public synchronized void disconnect(PaymentSandboxServiceCode code) {
        AdminPaymentSandboxBackupModel backup = settingService.getBackup(code);
        PaymentServiceSettingModel current = getPaymentServiceSetting(code);
        if (backup != null && current != null) {
            paymentServiceSettingService.savePaymentServiceSetting(
                modelConverter.toRestoredSettingModel(current, backup),
                false
            );
            ecommerceSettingService.setPaymentServiceSecretKey(
                code.toString(),
                backup.getSecretKey()
            );
        }
        settingService.removeConnectedServiceCode(code);
        settingService.removeBackup(code);
    }

    public boolean isAvailable(PaymentSandboxServiceCode code) {
        return paymentServiceManager.getOriginalPaymentServiceByCode(
            code.toString()
        ) != null;
    }

    public boolean isBankMissing(PaymentSandboxServiceCode code) {
        if (!code.isBankTransferService()) {
            return false;
        }
        PaymentServiceSettingModel setting = getPaymentServiceSetting(code);
        return setting == null || setting.getBankId() <= 0;
    }

    private PaymentServiceSettingModel getPaymentServiceSetting(
        PaymentSandboxServiceCode code
    ) {
        return paymentServiceSettingService.getPaymentServiceByCode(
            code.toString()
        );
    }

    private boolean isClientKeyHashed(
        PaymentSandboxServiceCode code,
        PaymentServiceSettingModel current
    ) {
        return code.isClientKeySupported()
            && paymentServiceManager.isClientKeyHashed(
                code.toString(),
                current == null ? null : current.getHandlingService()
            );
    }

    private long getCurrencyId(
        PaymentSandboxServiceCode code,
        PaymentServiceSettingModel current
    ) {
        if (current != null && current.getCurrencyId() > 0) {
            return current.getCurrencyId();
        }
        long currencyId = currencyService.getCurrencyIdByIsoCode(
            code.getCurrencyIsoCode()
        );
        return currencyId > 0
            ? currencyId
            : ecommerceSettingService.getDefaultCurrencyId();
    }
}
