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
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.web.controller.decorator.WebPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.web.model.WebPaymentSandboxBankTransferModel;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxWebhookService;

@Service
@AllArgsConstructor
public class WebPaymentSandboxBankTransferControllerService {

    private final WebPaymentSandboxTransactionService transactionService;
    private final WebPaymentSandboxWebhookService webhookService;
    private final WebPaymentSandboxModelDecorator modelDecorator;

    private static final int TRANSACTION_CODE_LENGTH = 24;
    private static final int REFERENCE_CODE_LENGTH = 14;

    public WebPaymentSandboxPaymentResponse transfer(
        PaymentSandboxMerchantModel merchant,
        WebPaymentSandboxBankTransferModel model
    ) throws Exception {
        PaymentSandboxTransactionModel transaction = transactionService
            .addTransaction(
                AddPaymentSandboxTransactionModel.builder()
                    .merchantId(merchant.getId())
                    .serviceCode(merchant.getServiceCode())
                    .transactionCode(
                        PaymentSandboxCodes.randomUpperCaseCode(
                            TRANSACTION_CODE_LENGTH
                        )
                    )
                    .orderCode(
                        WebPaymentSandboxWebhookService.extractPaymentCode(
                            model.getContent()
                        )
                    )
                    .referenceCode(
                        "FT" + PaymentSandboxCodes.randomDigits(
                            REFERENCE_CODE_LENGTH
                        )
                    )
                    .amount(model.getAmount())
                    .currencyCode(
                        merchant.getServiceCodeEnum().getCurrencyIsoCode()
                    )
                    .content(model.getContent())
                    .bankCode(model.getBankCode())
                    .accountNumber(model.getAccountNumber())
                    .status(
                        PaymentSandboxTransactionStatus.COMPLETED.toString()
                    )
                    .build()
            );
        return modelDecorator.decoratePayment(
            webhookService.sendWebhook(merchant, transaction)
        );
    }
}
