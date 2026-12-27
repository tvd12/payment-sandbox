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
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.SavePaymentSandboxMerchantSettingsModel;
import org.youngmonkeys.payment.sandbox.web.constant.WebPaymentSandboxBankTransferScenario;
import org.youngmonkeys.payment.sandbox.web.model.WebPaymentSandboxBankTransferModel;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxBankTransferRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxRegisterRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxSaveSettingsRequest;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;

@EzySingleton
public class WebPaymentSandboxRequestToModelConverter {

    private static final String DEFAULT_BANK_CODE = "MBBank";

    public AddPaymentSandboxMerchantModel toAddMerchantModel(
        PaymentSandboxServiceCode serviceCode,
        WebPaymentSandboxRegisterRequest request
    ) {
        return AddPaymentSandboxMerchantModel.builder()
            .serviceCode(serviceCode.toString())
            .username(request.getEmail().trim().toLowerCase())
            .password(request.getPassword())
            .displayName(request.getDisplayName().trim())
            .build();
    }

    public SavePaymentSandboxMerchantSettingsModel toSaveMerchantSettingsModel(
        PaymentSandboxServiceCode serviceCode,
        WebPaymentSandboxSaveSettingsRequest request
    ) {
        boolean bankTransferService = serviceCode.isBankTransferService();
        return SavePaymentSandboxMerchantSettingsModel.builder()
            .webhookUrl(trimToNull(request.getWebhookUrl()))
            .bankCode(
                bankTransferService ? trimToNull(request.getBankCode()) : null
            )
            .accountNumber(
                bankTransferService
                    ? trimToNull(request.getAccountNumber())
                    : null
            )
            .accountName(
                bankTransferService ? trimToNull(request.getAccountName()) : null
            )
            .build();
    }

    public WebPaymentSandboxBankTransferModel toBankTransferModel(
        WebPaymentSandboxBankTransferRequest request
    ) {
        return WebPaymentSandboxBankTransferModel.builder()
            .bankCode(
                isBlank(request.getBankCode())
                    ? DEFAULT_BANK_CODE
                    : request.getBankCode().trim()
            )
            .accountNumber(trimToNull(request.getAccountNumber()))
            .amount(request.getAmount())
            .content(request.getContent().trim())
            .scenario(
                isBlank(request.getScenario())
                    ? WebPaymentSandboxBankTransferScenario.SUCCESSFUL
                    : WebPaymentSandboxBankTransferScenario.of(
                        request.getScenario()
                    )
            )
            .build();
    }

    private String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
