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

package org.youngmonkeys.payment.sandbox.repo;

import com.tvd12.ezydata.database.EzyDatabaseRepository;
import com.tvd12.ezyfox.database.annotation.EzyQuery;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;

public interface PaymentSandboxMerchantRepository
    extends EzyDatabaseRepository<Long, PaymentSandboxMerchant> {

    @EzyQuery(
        "SELECT e FROM PaymentSandboxMerchant e " +
            "WHERE e.serviceCode = ?0 AND e.username = ?1"
    )
    PaymentSandboxMerchant findByServiceCodeAndUsername(
        String serviceCode,
        String username
    );

    @EzyQuery(
        "SELECT e FROM PaymentSandboxMerchant e " +
            "WHERE e.serviceCode = ?0 AND e.clientKey = ?1"
    )
    PaymentSandboxMerchant findByServiceCodeAndClientKey(
        String serviceCode,
        String clientKey
    );

    @EzyQuery(
        "SELECT e FROM PaymentSandboxMerchant e " +
            "WHERE e.serviceCode = ?0 AND e.accountNumber = ?1"
    )
    PaymentSandboxMerchant findByServiceCodeAndAccountNumber(
        String serviceCode,
        String accountNumber
    );
}
