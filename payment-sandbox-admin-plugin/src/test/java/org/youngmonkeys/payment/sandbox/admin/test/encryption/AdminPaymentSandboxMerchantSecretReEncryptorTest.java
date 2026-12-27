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

package org.youngmonkeys.payment.sandbox.admin.test.encryption;

import com.tvd12.ezyfox.util.Next;
import org.testng.annotations.Test;
import org.youngmonkeys.payment.sandbox.admin.encryption.AdminPaymentSandboxMerchantSecretReEncryptor;
import org.youngmonkeys.payment.sandbox.admin.repo.AdminPaymentSandboxMerchantRepository;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxMerchant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class AdminPaymentSandboxMerchantSecretReEncryptorTest {

    @Test
    public void reEncryptTest() {
        // given
        PaymentSandboxMerchant entity = new PaymentSandboxMerchant();
        entity.setId(1L);
        entity.setSecretKey("oldSecretKey");
        List<PaymentSandboxMerchant> firstPage = new ArrayList<>();
        firstPage.add(entity);
        for (long id = 2; id <= 100; ++id) {
            PaymentSandboxMerchant blankEntity = new PaymentSandboxMerchant();
            blankEntity.setId(id);
            firstPage.add(blankEntity);
        }
        PaymentSandboxMerchant lastEntity = new PaymentSandboxMerchant();
        lastEntity.setId(101L);
        lastEntity.setSecretKey("last");
        AdminPaymentSandboxMerchantRepository repository = mock(
            AdminPaymentSandboxMerchantRepository.class
        );
        when(repository.findByIdGt(eq(0L), any(Next.class)))
            .thenReturn(firstPage);
        when(repository.findByIdGt(eq(100L), any(Next.class)))
            .thenReturn(Collections.singletonList(lastEntity));
        AdminPaymentSandboxMerchantSecretReEncryptor sut =
            new AdminPaymentSandboxMerchantSecretReEncryptor(repository);

        // when
        sut.reEncrypt(value -> "new-" + value);

        // then
        verify(repository).findByIdGt(eq(0L), any(Next.class));
        verify(repository).findByIdGt(eq(100L), any(Next.class));
        verify(repository).updateSecretKeyById(1L, "new-oldSecretKey");
        verify(repository).updateSecretKeyById(101L, "new-last");
        verifyNoMoreInteractions(repository);
    }
}
