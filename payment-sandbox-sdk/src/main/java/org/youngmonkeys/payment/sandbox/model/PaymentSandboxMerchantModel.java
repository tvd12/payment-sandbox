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

package org.youngmonkeys.payment.sandbox.model;

import lombok.Builder;
import lombok.Getter;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchantStatus;

@Getter
@Builder(toBuilder = true)
public class PaymentSandboxMerchantModel {
    private long id;
    private String serviceCode;
    private String username;
    private String hashedPassword;
    private String displayName;
    private String clientKey;
    private String secretKey;
    private String webhookUrl;
    private String bankCode;
    private String accountNumber;
    private String accountName;
    private String status;
    private long createdAt;

    public boolean isActivated() {
        return PaymentSandboxMerchantStatus.ACTIVATED.equalsValue(status);
    }

    public PaymentSandboxServiceCode getServiceCodeEnum() {
        return PaymentSandboxServiceCode.of(serviceCode);
    }
}
