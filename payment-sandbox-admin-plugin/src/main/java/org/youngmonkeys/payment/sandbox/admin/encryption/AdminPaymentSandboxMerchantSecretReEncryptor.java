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

package org.youngmonkeys.payment.sandbox.admin.encryption;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.ezyfox.util.Next;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.admin.encryption.AdminEncryptedDataReEncryptor;
import org.youngmonkeys.ezyplatform.admin.encryption.AdminEncryptedValueReEncryptor;
import org.youngmonkeys.payment.sandbox.admin.repo.AdminPaymentSandboxMerchantRepository;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;

import java.util.List;

import static com.tvd12.ezyfox.io.EzyLists.last;
import static com.tvd12.ezyfox.io.EzyStrings.isNotBlank;
import static org.youngmonkeys.ezyplatform.constant.CommonConstants.LIMIT_100_RECORDS;
import static org.youngmonkeys.ezyplatform.constant.CommonConstants.ZERO_LONG;

@EzySingleton
@AllArgsConstructor
public class AdminPaymentSandboxMerchantSecretReEncryptor
    implements AdminEncryptedDataReEncryptor {

    private final AdminPaymentSandboxMerchantRepository merchantRepository;

    @Override
    public void reEncrypt(
        AdminEncryptedValueReEncryptor valueReEncryptor
    ) {
        long idGt = ZERO_LONG;
        int limit = LIMIT_100_RECORDS;
        while (true) {
            List<PaymentSandboxMerchant> entities = merchantRepository
                .findByIdGt(
                    idGt,
                    Next.limit(limit)
                );
            for (PaymentSandboxMerchant entity : entities) {
                if (isNotBlank(entity.getSecretKey())) {
                    merchantRepository.updateSecretKeyById(
                        entity.getId(),
                        valueReEncryptor.reEncrypt(entity.getSecretKey())
                    );
                }
            }
            if (entities.size() < limit) {
                break;
            }
            idGt = last(entities).getId();
        }
    }
}
