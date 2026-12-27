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

package org.youngmonkeys.payment.sandbox.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentSandboxServiceCode {
    VNPAY("VNPAY", "VND", false, true),
    PAYPAL("PayPal", "USD", false, true),
    SEPAY("SePay", "VND", true, false),
    PAY2S("Pay2S", "VND", true, false),
    PAYFS("PayFS", "VND", true, true);

    private final String displayName;
    private final String currencyIsoCode;
    private final boolean bankTransferService;
    private final boolean clientKeySupported;

    public String getLowerCaseName() {
        return toString().toLowerCase();
    }

    public boolean equalsValue(String value) {
        return toString().equals(value);
    }

    public static PaymentSandboxServiceCode of(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentSandboxServiceCode code : values()) {
            if (code.toString().equalsIgnoreCase(value)) {
                return code;
            }
        }
        return null;
    }
}
