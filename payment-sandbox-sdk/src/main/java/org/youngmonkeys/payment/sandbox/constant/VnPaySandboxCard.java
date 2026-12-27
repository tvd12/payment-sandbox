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
public enum VnPaySandboxCard {
    VALID("9704198526191432198", "07/15", "NCB", "ATM", "00"),
    NOT_ENOUGH_BALANCE("9704195798459170488", "07/15", "NCB", "ATM", "51"),
    NOT_ACTIVATED("9704192181368742", "07/15", "NCB", "ATM", "09"),
    LOCKED("9704193370791314", "07/15", "NCB", "ATM", "12"),
    EXPIRED("9704194841945513", "07/15", "NCB", "ATM", "99"),
    VISA_VALID("4456530000001005", "12/30", "VISA", "VISA", "00");

    private final String number;
    private final String date;
    private final String bankCode;
    private final String cardType;
    private final String responseCode;

    public boolean isInternational() {
        return this == VISA_VALID;
    }

    public static VnPaySandboxCard ofNumber(String number) {
        if (number == null) {
            return null;
        }
        String normalizedNumber = number.replace(" ", "");
        for (VnPaySandboxCard card : values()) {
            if (card.number.equals(normalizedNumber)) {
                return card;
            }
        }
        return null;
    }
}
