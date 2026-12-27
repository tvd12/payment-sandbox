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
import com.tvd12.ezyfox.util.Next;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransaction;

import java.util.List;

public interface PaymentSandboxTransactionRepository
    extends EzyDatabaseRepository<Long, PaymentSandboxTransaction> {

    @EzyQuery(
        "SELECT e FROM PaymentSandboxTransaction e " +
            "WHERE e.serviceCode = ?0 AND e.transactionCode = ?1"
    )
    PaymentSandboxTransaction findByServiceCodeAndTransactionCode(
        String serviceCode,
        String transactionCode
    );

    @EzyQuery(
        "SELECT e FROM PaymentSandboxTransaction e " +
            "WHERE e.merchantId = ?0 AND e.externalId = ?1"
    )
    List<PaymentSandboxTransaction> findByMerchantIdAndExternalId(
        long merchantId,
        String externalId,
        Next next
    );

    @EzyQuery(
        "SELECT e FROM PaymentSandboxTransaction e " +
            "WHERE e.merchantId = ?0 AND e.orderCode = ?1 " +
            "ORDER BY e.id DESC"
    )
    List<PaymentSandboxTransaction> findByMerchantIdAndOrderCodeOrderByIdDesc(
        long merchantId,
        String orderCode,
        Next next
    );

    @EzyQuery(
        "SELECT e FROM PaymentSandboxTransaction e " +
            "WHERE e.merchantId = ?0 AND e.id < ?1 " +
            "ORDER BY e.id DESC"
    )
    List<PaymentSandboxTransaction> findByMerchantIdAndIdLtOrderByIdDesc(
        long merchantId,
        long idLt,
        Next next
    );
}
