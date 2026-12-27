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

package org.youngmonkeys.payment.sandbox.admin.converter;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import org.youngmonkeys.ecommerce.entity.PaymentServiceSettingStatus;
import org.youngmonkeys.ecommerce.model.PaymentServiceSettingModel;
import org.youngmonkeys.ecommerce.model.SavePaymentServiceSettingModel;
import org.youngmonkeys.payment.sandbox.admin.model.AdminPaymentSandboxBackupModel;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.SavePaymentSandboxMerchantSettingsModel;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.PAYMENT_CALLBACK_URI_PREFIX;

@EzySingleton
public class AdminPaymentSandboxModelConverter {

    public AdminPaymentSandboxBackupModel toBackupModel(
        PaymentServiceSettingModel setting,
        String secretKey
    ) {
        if (setting == null) {
            return AdminPaymentSandboxBackupModel.builder()
                .status(PaymentServiceSettingStatus.INACTIVATED.toString())
                .build();
        }
        return AdminPaymentSandboxBackupModel.builder()
            .existed(true)
            .serviceUrl(setting.getServiceUrl())
            .serviceApiUrl(setting.getServiceApiUrl())
            .callbackUrl(setting.getCallbackUrl())
            .clientKey(setting.getClientKey())
            .secretKey(secretKey)
            .currencyId(setting.getCurrencyId())
            .status(setting.getStatus())
            .build();
    }

    public SavePaymentSandboxMerchantSettingsModel toMerchantSettingsModel(
        PaymentSandboxMerchantModel merchant,
        String webhookUrl
    ) {
        return SavePaymentSandboxMerchantSettingsModel.builder()
            .webhookUrl(webhookUrl)
            .bankCode(merchant.getBankCode())
            .accountNumber(merchant.getAccountNumber())
            .accountName(merchant.getAccountName())
            .build();
    }

    public SavePaymentServiceSettingModel toConnectedSettingModel(
        PaymentSandboxServiceCode code,
        PaymentServiceSettingModel current,
        String serviceUrl,
        String serviceApiUrl,
        String clientKey,
        long currencyId
    ) {
        SavePaymentServiceSettingModel.SavePaymentServiceSettingModelBuilder
            builder = current == null
                ? SavePaymentServiceSettingModel.builder()
                    .code(code.toString())
                    .name(code.getDisplayName())
                    .version("")
                : toBuilder(current);
        String callbackUrl = current == null
            ? null
            : current.getCallbackUrl();
        if (code == PaymentSandboxServiceCode.VNPAY && isBlank(callbackUrl)) {
            callbackUrl = PAYMENT_CALLBACK_URI_PREFIX + code;
        }
        if (serviceUrl != null) {
            builder.serviceUrl(serviceUrl);
        }
        if (serviceApiUrl != null) {
            builder.serviceApiUrl(serviceApiUrl);
        }
        if (code.isClientKeySupported()) {
            builder.clientKey(clientKey);
        }
        return builder
            .callbackUrl(callbackUrl)
            .currencyId(currencyId)
            .status(PaymentServiceSettingStatus.ACTIVATED.toString())
            .build();
    }

    public SavePaymentServiceSettingModel toRestoredSettingModel(
        PaymentServiceSettingModel current,
        AdminPaymentSandboxBackupModel backup
    ) {
        return toBuilder(current)
            .serviceUrl(backup.getServiceUrl())
            .serviceApiUrl(backup.getServiceApiUrl())
            .callbackUrl(backup.getCallbackUrl())
            .clientKey(backup.getClientKey())
            .currencyId(
                backup.isExisted()
                    ? backup.getCurrencyId()
                    : current.getCurrencyId()
            )
            .status(backup.getStatus())
            .build();
    }

    private SavePaymentServiceSettingModel.SavePaymentServiceSettingModelBuilder
        toBuilder(PaymentServiceSettingModel model) {
        return SavePaymentServiceSettingModel.builder()
            .code(model.getCode())
            .name(model.getName())
            .version(model.getVersion())
            .serviceUrl(model.getServiceUrl())
            .serviceApiUrl(model.getServiceApiUrl())
            .callbackUrl(model.getCallbackUrl())
            .logoImageId(model.getLogoImageId())
            .bannerImageId(model.getBannerImageId())
            .clientKey(model.getClientKey())
            .bankId(model.getBankId())
            .currencyId(model.getCurrencyId())
            .priority(model.getPriority())
            .styles(model.getStyles())
            .scripts(model.getScripts())
            .handlingService(model.getHandlingService())
            .status(model.getStatus());
    }
}
