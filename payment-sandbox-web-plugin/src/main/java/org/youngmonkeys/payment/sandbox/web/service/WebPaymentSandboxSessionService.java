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

package org.youngmonkeys.payment.sandbox.web.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;

import java.util.concurrent.TimeUnit;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.ezyplatform.util.Numbers.toLongOrZero;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.SANDBOX_URI_PREFIX;

@Service
@AllArgsConstructor
public class WebPaymentSandboxSessionService {

    private final ClockProxy clock;
    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxSettingService settingService;

    private static final int TOKEN_PART_COUNT = 3;
    private static final long SESSION_DAYS = 7;
    private static final String COOKIE_NAME_PREFIX = "payment_sandbox_";

    public String createSessionCookie(PaymentSandboxMerchantModel merchant) {
        long expiredAt = clock.toTimestamp(clock.nowDateTime())
            + TimeUnit.DAYS.toMillis(SESSION_DAYS);
        String data = merchant.getId() + "." + expiredAt;
        return toCookie(
            merchant.getServiceCodeEnum(),
            data + "." + sign(data, merchant),
            TimeUnit.DAYS.toSeconds(SESSION_DAYS)
        );
    }

    public String createExpiredSessionCookie(
        PaymentSandboxServiceCode serviceCode
    ) {
        return toCookie(serviceCode, "", 0);
    }

    public PaymentSandboxMerchantModel getMerchant(
        RequestArguments arguments,
        PaymentSandboxServiceCode serviceCode
    ) {
        String token = arguments.getCookieValue(getCookieName(serviceCode));
        if (isBlank(token)) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != TOKEN_PART_COUNT
            || toLongOrZero(parts[1]) < clock.toTimestamp(clock.nowDateTime())
        ) {
            return null;
        }
        PaymentSandboxMerchantModel merchant = merchantService
            .getMerchantById(toLongOrZero(parts[0]));
        if (merchant == null
            || !merchant.isActivated()
            || !serviceCode.equalsValue(merchant.getServiceCode())
        ) {
            return null;
        }
        String signature = sign(parts[0] + "." + parts[1], merchant);
        return PaymentSandboxSignatures.isEqual(signature, parts[2])
            ? merchant
            : null;
    }

    private String sign(String data, PaymentSandboxMerchantModel merchant) {
        try {
            return PaymentSandboxSignatures.hmacSha256(
                merchant.getHashedPassword(),
                data
            );
        } catch (Exception e) {
            throw new IllegalStateException("can not sign session token", e);
        }
    }

    private String toCookie(
        PaymentSandboxServiceCode serviceCode,
        String value,
        long maxAge
    ) {
        return getCookieName(serviceCode) + "=" + value
            + "; Path=" + SANDBOX_URI_PREFIX
            + "; Max-Age=" + maxAge
            + "; HttpOnly; SameSite=Lax"
            + (settingService.getWebUrl().startsWith("https") ? "; Secure" : "");
    }

    private String getCookieName(PaymentSandboxServiceCode serviceCode) {
        return COOKIE_NAME_PREFIX + serviceCode.getLowerCaseName();
    }
}
