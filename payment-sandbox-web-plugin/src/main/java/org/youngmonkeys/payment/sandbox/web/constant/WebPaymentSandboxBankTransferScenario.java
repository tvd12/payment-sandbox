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

package org.youngmonkeys.payment.sandbox.web.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;

@Getter
@AllArgsConstructor
public enum WebPaymentSandboxBankTransferScenario {
    SUCCESSFUL(PaymentSandboxTransactionStatus.COMPLETED),
    REJECTED(PaymentSandboxTransactionStatus.CANCELLED),
    FAILED(PaymentSandboxTransactionStatus.FAILED),
    INVALID_SIGNATURE(PaymentSandboxTransactionStatus.COMPLETED),
    DUPLICATE_WEBHOOK(PaymentSandboxTransactionStatus.COMPLETED);

    private final PaymentSandboxTransactionStatus transactionStatus;

    public static WebPaymentSandboxBankTransferScenario of(String value) {
        for (WebPaymentSandboxBankTransferScenario scenario : values()) {
            if (scenario.toString().equals(value)) {
                return scenario;
            }
        }
        return null;
    }
}
