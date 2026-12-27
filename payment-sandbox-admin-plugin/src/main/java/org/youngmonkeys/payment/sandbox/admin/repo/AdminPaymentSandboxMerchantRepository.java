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

package org.youngmonkeys.payment.sandbox.admin.repo;

import com.tvd12.ezydata.database.EzyDatabaseRepository;
import com.tvd12.ezyfox.database.annotation.EzyQuery;
import com.tvd12.ezyfox.database.annotation.EzyRepository;
import com.tvd12.ezyfox.util.Next;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;
import org.youngmonkeys.payment.sandbox.repo.PaymentSandboxMerchantRepository;

import java.util.List;

@EzyRepository
public interface AdminPaymentSandboxMerchantRepository extends
    PaymentSandboxMerchantRepository,
    EzyDatabaseRepository<Long, PaymentSandboxMerchant> {

    @EzyQuery(
        "SELECT e FROM PaymentSandboxMerchant e " +
            "WHERE e.id > ?0 " +
            "ORDER BY e.id ASC"
    )
    List<PaymentSandboxMerchant> findByIdGt(
        long idGt,
        Next next
    );

    @EzyQuery(
        "UPDATE PaymentSandboxMerchant e SET e.secretKey = ?1 " +
            "WHERE e.id = ?0"
    )
    void updateSecretKeyById(long id, String secretKey);
}
