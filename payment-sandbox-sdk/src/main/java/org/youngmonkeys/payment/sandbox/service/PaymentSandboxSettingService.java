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
import org.youngmonkeys.ezyplatform.service.MutableSettingService;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.*;

@AllArgsConstructor
public class PaymentSandboxSettingService {

    private final MutableSettingService settingService;

    public boolean isEnabled() {
        return settingService.getBooleanValue(
            SETTING_KEY_ENABLED,
            Boolean.TRUE
        );
    }

    public Set<String> getConnectedServiceCodes() {
        return new HashSet<>(
            settingService.getSetStringValue(
                SETTING_KEY_CONNECTED_SERVICE_CODES,
                Collections.emptySet()
            )
        );
    }

    public boolean isConnected(PaymentSandboxServiceCode serviceCode) {
        return getConnectedServiceCodes().contains(serviceCode.toString());
    }

    public String getDefaultMerchantPassword(
        PaymentSandboxServiceCode serviceCode
    ) {
        return settingService.getPasswordValue(
            toSettingName(serviceCode, SETTING_KEY_SUFFIX_DEFAULT_PASSWORD)
        );
    }

    public String getDefaultWebhookUrl(PaymentSandboxServiceCode serviceCode) {
        return serviceCode == PaymentSandboxServiceCode.PAYPAL
            ? null
            : getWebUrl() + PAYMENT_VERIFY_URI_PREFIX + serviceCode;
    }

    public String getServiceUrl(PaymentSandboxServiceCode serviceCode) {
        return serviceCode == PaymentSandboxServiceCode.VNPAY
            ? getWebUrl() + VNPAY_PAY_URI
            : null;
    }

    public String getServiceApiUrl(PaymentSandboxServiceCode serviceCode) {
        switch (serviceCode) {
            case VNPAY:
                return getWebUrl() + VNPAY_API_URI;
            case PAYPAL:
                return getWebUrl() + PAYPAL_URI_PREFIX;
            default:
                return null;
        }
    }

    public String getPortalUrl(PaymentSandboxServiceCode serviceCode) {
        return getWebUrl() + PORTAL_URI_PREFIX + serviceCode.getLowerCaseName();
    }

    public String getWebUrl() {
        String webUrl = settingService.getWebUrl();
        if (isBlank(webUrl)) {
            return "";
        }
        return webUrl.endsWith("/")
            ? webUrl.substring(0, webUrl.length() - 1)
            : webUrl;
    }

    protected static String toSettingName(
        PaymentSandboxServiceCode serviceCode,
        String suffix
    ) {
        return SETTING_KEY_PREFIX + serviceCode.getLowerCaseName() + suffix;
    }
}
