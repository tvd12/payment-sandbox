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

import java.security.SecureRandom;

public final class PaymentSandboxCodes {

    private static final String DIGITS = "0123456789";
    private static final String UPPER_CASE_CHARACTERS =
        "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789";
    private static final String KEY_CHARACTERS =
        "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PaymentSandboxCodes() {}

    public static String randomKey(int length) {
        return random(KEY_CHARACTERS, length);
    }

    public static String randomUpperCaseCode(int length) {
        return random(UPPER_CASE_CHARACTERS, length);
    }

    public static String randomDigits(int length) {
        return random(DIGITS, length);
    }

    private static String random(String characters, int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; ++i) {
            builder.append(
                characters.charAt(RANDOM.nextInt(characters.length()))
            );
        }
        return builder.toString();
    }
}
