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

package org.youngmonkeys.payment.sandbox.admin.it.encryption;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.test.assertion.Asserts;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.test.IntegrationTest;
import org.youngmonkeys.payment.sandbox.admin.encryption.AdminPaymentSandboxMerchantSecretReEncryptor;
import org.youngmonkeys.payment.sandbox.admin.repo.AdminPaymentSandboxMerchantRepository;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.tvd12.ezyfox.io.EzyStrings.EMPTY_STRING;
import static org.youngmonkeys.ezyplatform.constant.CommonConstants.LIMIT_100_RECORDS;

@EzySingleton
@AllArgsConstructor
public class AdminPaymentSandboxMerchantSecretReEncryptorIT
    implements IntegrationTest {

    private final AdminPaymentSandboxMerchantRepository merchantRepository;
    private final AdminPaymentSandboxMerchantSecretReEncryptor reEncryptor;

    private static final String TEST_SERVICE_CODE = "IT_RE_ENCRYPT";

    @Override
    public void test() {
        reEncryptMoreThanOnePageTest();
    }

    public void reEncryptMoreThanOnePageTest() {
        // given
        String secret = UUID.randomUUID().toString();
        List<Long> ids = new ArrayList<>();
        try {
            ids.add(addEntity(secret));
            for (int i = 1; i < LIMIT_100_RECORDS; ++i) {
                ids.add(addEntity(EMPTY_STRING));
            }
            ids.add(addEntity(secret));

            // when
            reEncryptor.reEncrypt(value ->
                value.equals(secret) ? "new:" + value : value
            );

            // then
            PaymentSandboxMerchant firstEntity = merchantRepository
                .findById(ids.get(0));
            PaymentSandboxMerchant blankEntity = merchantRepository
                .findById(ids.get(1));
            PaymentSandboxMerchant lastEntity = merchantRepository
                .findById(ids.get(LIMIT_100_RECORDS));
            Asserts.assertEquals(firstEntity.getSecretKey(), "new:" + secret);
            Asserts.assertEquals(blankEntity.getSecretKey(), EMPTY_STRING);
            Asserts.assertEquals(lastEntity.getSecretKey(), "new:" + secret);
        } finally {
            ids.forEach(merchantRepository::delete);
        }
    }

    private long addEntity(String secret) {
        String username = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        PaymentSandboxMerchant entity = new PaymentSandboxMerchant();
        entity.setServiceCode(TEST_SERVICE_CODE);
        entity.setUsername(username);
        entity.setPassword(username);
        entity.setDisplayName(username);
        entity.setSecretKey(secret);
        entity.setStatus("INACTIVATED");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        merchantRepository.save(entity);
        return entity.getId();
    }
}
