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

package org.youngmonkeys.payment.sandbox.web.controller.decorator;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaymentSandboxModelToResponseConverter;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxMerchantResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxTransactionResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSettingService;

import java.util.List;

import static com.tvd12.ezyfox.io.EzyLists.newArrayList;

@EzySingleton
@AllArgsConstructor
public class WebPaymentSandboxModelDecorator {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxSettingService settingService;
    private final WebPaymentSandboxModelToResponseConverter
        modelToResponseConverter;

    public WebPaymentSandboxMerchantResponse decorateMerchant(
        PaymentSandboxMerchantModel model
    ) {
        PaymentSandboxServiceCode serviceCode = model.getServiceCodeEnum();
        return modelToResponseConverter.toMerchantResponse(
            model,
            settingService.getDefaultWebhookUrl(serviceCode),
            settingService.getServiceUrl(serviceCode),
            settingService.getServiceApiUrl(serviceCode)
        );
    }

    public WebPaymentSandboxTransactionResponse decorateTransaction(
        PaymentSandboxTransactionModel model
    ) {
        return modelToResponseConverter.toTransactionResponse(model);
    }

    public List<WebPaymentSandboxTransactionResponse> decorateTransactions(
        List<PaymentSandboxTransactionModel> models
    ) {
        return newArrayList(
            models,
            modelToResponseConverter::toTransactionResponse
        );
    }

    public WebPaymentSandboxPaymentResponse decoratePayment(
        PaymentSandboxTransactionModel model
    ) {
        return modelToResponseConverter.toPaymentResponse(
            model,
            merchantService
                .getMerchantById(model.getMerchantId())
                .getDisplayName()
        );
    }
}
