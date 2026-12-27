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

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;

public final class PaymentSandboxPasswords {

    private static final int ITERATIONS = 60000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final int PART_COUNT = 2;
    private static final String SEPARATOR = ":";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PaymentSandboxPasswords() {}

    public static String hash(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt)
            + SEPARATOR
            + encoder.encodeToString(deriveKey(password, salt));
    }

    public static boolean matches(String password, String hashedPassword) {
        if (isBlank(password) || isBlank(hashedPassword)) {
            return false;
        }
        String[] parts = hashedPassword.split(SEPARATOR);
        if (parts.length != PART_COUNT) {
            return false;
        }
        Base64.Decoder decoder = Base64.getDecoder();
        return MessageDigest.isEqual(
            decoder.decode(parts[1]),
            deriveKey(password, decoder.decode(parts[0]))
        );
    }

    private static byte[] deriveKey(String password, byte[] salt) {
        try {
            return SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(
                    new PBEKeySpec(
                        password.toCharArray(),
                        salt,
                        ITERATIONS,
                        KEY_LENGTH
                    )
                )
                .getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("can not hash password", e);
        }
    }
}
