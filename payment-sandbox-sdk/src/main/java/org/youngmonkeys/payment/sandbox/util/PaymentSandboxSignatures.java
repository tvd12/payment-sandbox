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

package org.youngmonkeys.payment.sandbox.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.TreeMap;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;

public final class PaymentSandboxSignatures {

    private static final String VNPAY_PARAMETER_PREFIX = "vnp_";
    private static final String VNPAY_SECURE_HASH = "vnp_SecureHash";
    private static final String VNPAY_SECURE_HASH_TYPE = "vnp_SecureHashType";

    private PaymentSandboxSignatures() {}

    public static String hmacSha256(
        String secretKey,
        String data
    ) throws Exception {
        return hmac("HmacSHA256", secretKey, data);
    }

    public static String hmacSha512(
        String secretKey,
        String data
    ) throws Exception {
        return hmac("HmacSHA512", secretKey, data);
    }

    public static boolean isEqual(String expected, String actual) {
        if (isBlank(expected) || isBlank(actual)) {
            return false;
        }
        return MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            actual.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static boolean isValidVnPayParameters(
        Map<String, String> parameters,
        String secretKey
    ) throws Exception {
        String secureHash = parameters.get(VNPAY_SECURE_HASH);
        if (isBlank(secureHash) || isBlank(secretKey)) {
            return false;
        }
        return isEqual(
            hmacSha512(secretKey, toVnPayQuery(parameters)),
            secureHash.toLowerCase()
        );
    }

    public static String toSignedVnPayQuery(
        Map<String, String> parameters,
        String secretKey
    ) throws Exception {
        String query = toVnPayQuery(parameters);
        return query + "&" + VNPAY_SECURE_HASH
            + "=" + hmacSha512(secretKey, query);
    }

    private static String toVnPayQuery(
        Map<String, String> parameters
    ) throws Exception {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> e : new TreeMap<>(parameters).entrySet()) {
            String name = e.getKey();
            String value = e.getValue();
            if (!name.startsWith(VNPAY_PARAMETER_PREFIX)
                || name.equals(VNPAY_SECURE_HASH)
                || name.equals(VNPAY_SECURE_HASH_TYPE)
                || isBlank(value)
            ) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder
                .append(encode(name))
                .append('=')
                .append(encode(value));
        }
        return builder.toString();
    }

    private static String encode(String value) throws Exception {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }

    private static String hmac(
        String algorithm,
        String secretKey,
        String data
    ) throws Exception {
        Mac mac = Mac.getInstance(algorithm);
        mac.init(
            new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),
                algorithm
            )
        );
        byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder builder = new StringBuilder();
        for (byte value : bytes) {
            builder.append(String.format("%02x", value & 0xff));
        }
        return builder.toString();
    }
}
