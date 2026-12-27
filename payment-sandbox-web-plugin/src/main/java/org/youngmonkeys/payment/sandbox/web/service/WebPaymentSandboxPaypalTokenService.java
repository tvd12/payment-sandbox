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
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.youngmonkeys.ezyplatform.util.Numbers.toLongOrZero;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.PAYPAL;

@Service
@AllArgsConstructor
public class WebPaymentSandboxPaypalTokenService {

    private final ClockProxy clock;
    private final WebPaymentSandboxMerchantService merchantService;

    public static final long TOKEN_LIFE_TIME_IN_SECONDS = 32400;
    private static final int TOKEN_PART_COUNT = 3;
    private static final long MILLIS_PER_SECOND = 1000;
    private static final String TOKEN_PREFIX = "A21AA";

    public String createToken(PaymentSandboxMerchantModel merchant) {
        long expiredAt = clock.toTimestamp(clock.nowDateTime())
            + TOKEN_LIFE_TIME_IN_SECONDS * MILLIS_PER_SECOND;
        String data = merchant.getId() + "." + expiredAt;
        return TOKEN_PREFIX + Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(
                (data + "." + sign(merchant, data))
                    .getBytes(StandardCharsets.UTF_8)
            );
    }

    public PaymentSandboxMerchantModel getMerchant(String token) {
        if (!token.startsWith(TOKEN_PREFIX)) {
            return null;
        }
        String[] parts;
        try {
            parts = new String(
                Base64.getUrlDecoder().decode(
                    token.substring(TOKEN_PREFIX.length())
                ),
                StandardCharsets.UTF_8
            ).split("\\.");
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (parts.length != TOKEN_PART_COUNT
            || toLongOrZero(parts[1]) < clock.toTimestamp(clock.nowDateTime())
        ) {
            return null;
        }
        PaymentSandboxMerchantModel merchant = merchantService
            .getMerchantById(toLongOrZero(parts[0]));
        return merchant != null
            && merchant.isActivated()
            && PAYPAL.equalsValue(merchant.getServiceCode())
            && PaymentSandboxSignatures.isEqual(
                sign(merchant, parts[0] + "." + parts[1]),
                parts[2]
            )
            ? merchant
            : null;
    }

    private String sign(PaymentSandboxMerchantModel merchant, String data) {
        try {
            return PaymentSandboxSignatures.hmacSha256(
                merchant.getSecretKey(),
                data
            );
        } catch (Exception e) {
            throw new IllegalStateException("can not sign access token", e);
        }
    }
}
