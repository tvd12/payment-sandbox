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

import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.SavePaymentSandboxMerchantSettingsModel;
import org.youngmonkeys.payment.sandbox.web.controller.decorator.WebPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxMerchantResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxTransactionResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxWebhookService;

import java.util.List;

@Service
@AllArgsConstructor
public class WebPaymentSandboxPortalControllerService {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaymentSandboxWebhookService webhookService;
    private final WebPaymentSandboxModelDecorator modelDecorator;

    private static final int TRANSACTION_LIMIT = 20;

    public PaymentSandboxMerchantModel addMerchant(
        AddPaymentSandboxMerchantModel model
    ) {
        return merchantService.addMerchant(model);
    }

    public WebPaymentSandboxMerchantResponse saveMerchantSettings(
        long merchantId,
        SavePaymentSandboxMerchantSettingsModel model
    ) {
        merchantService.saveMerchantSettings(merchantId, model);
        return getMerchant(merchantId);
    }

    public WebPaymentSandboxMerchantResponse regenerateSecretKey(
        long merchantId
    ) {
        merchantService.regenerateSecretKey(merchantId);
        return getMerchant(merchantId);
    }

    public List<WebPaymentSandboxTransactionResponse> getTransactions(
        long merchantId,
        long idLt
    ) {
        return modelDecorator.decorateTransactions(
            transactionService.getTransactionsByMerchantId(
                merchantId,
                idLt,
                TRANSACTION_LIMIT
            )
        );
    }

    public WebPaymentSandboxTransactionResponse resendWebhook(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        return modelDecorator.decorateTransaction(
            webhookService.sendWebhook(merchant, transaction)
        );
    }

    private WebPaymentSandboxMerchantResponse getMerchant(long merchantId) {
        return modelDecorator.decorateMerchant(
            merchantService.getMerchantById(merchantId)
        );
    }
}
