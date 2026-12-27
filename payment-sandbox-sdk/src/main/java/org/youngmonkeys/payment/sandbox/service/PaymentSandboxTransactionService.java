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

package org.youngmonkeys.payment.sandbox.service;

import com.tvd12.ezyfox.io.EzyLists;
import com.tvd12.ezyfox.util.Next;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.exception.ResourceNotFoundException;
import org.youngmonkeys.payment.sandbox.converter.PaymentSandboxEntityToModelConverter;
import org.youngmonkeys.payment.sandbox.converter.PaymentSandboxModelToEntityConverter;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransaction;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.AddPaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxWebhookResultModel;
import org.youngmonkeys.payment.sandbox.repo.PaymentSandboxTransactionRepository;

import java.util.List;
import java.util.Set;

import static com.tvd12.ezyfox.io.EzyLists.newArrayList;

@AllArgsConstructor
public class PaymentSandboxTransactionService {

    private final PaymentSandboxTransactionRepository transactionRepository;
    private final PaymentSandboxEntityToModelConverter entityToModelConverter;
    private final PaymentSandboxModelToEntityConverter modelToEntityConverter;

    public PaymentSandboxTransactionModel addTransaction(
        AddPaymentSandboxTransactionModel model
    ) {
        PaymentSandboxTransaction entity = modelToEntityConverter.toEntity(model);
        transactionRepository.save(entity);
        return getTransactionByCode(
            model.getServiceCode(),
            model.getTransactionCode()
        );
    }

    public synchronized PaymentSandboxTransactionModel changeTransactionStatus(
        long transactionId,
        Set<PaymentSandboxTransactionStatus> allowedStatuses,
        PaymentSandboxTransactionStatus status,
        String externalId,
        String referenceCode,
        String bankCode
    ) {
        PaymentSandboxTransaction entity = getEntityByIdOrThrow(transactionId);
        PaymentSandboxTransactionStatus currentStatus =
            PaymentSandboxTransactionStatus.valueOf(entity.getStatus());
        if (!allowedStatuses.contains(currentStatus)) {
            return null;
        }
        modelToEntityConverter.mergeToEntity(status, entity);
        if (externalId != null) {
            entity.setExternalId(externalId);
        }
        if (referenceCode != null) {
            entity.setReferenceCode(referenceCode);
        }
        if (bankCode != null) {
            entity.setBankCode(bankCode);
        }
        transactionRepository.save(entity);
        return entityToModelConverter.toModel(entity);
    }

    public synchronized PaymentSandboxTransactionModel saveWebhookResult(
        long transactionId,
        PaymentSandboxWebhookResultModel result
    ) {
        PaymentSandboxTransaction entity = getEntityByIdOrThrow(transactionId);
        modelToEntityConverter.mergeToEntity(result, entity);
        transactionRepository.save(entity);
        return entityToModelConverter.toModel(entity);
    }

    public PaymentSandboxTransactionModel getTransactionById(
        long transactionId
    ) {
        return entityToModelConverter.toModel(
            transactionRepository.findById(transactionId)
        );
    }

    public PaymentSandboxTransactionModel getTransactionByCode(
        String serviceCode,
        String transactionCode
    ) {
        return entityToModelConverter.toModel(
            transactionRepository.findByServiceCodeAndTransactionCode(
                serviceCode,
                transactionCode
            )
        );
    }

    public PaymentSandboxTransactionModel getTransactionByExternalId(
        long merchantId,
        String externalId
    ) {
        return toFirstModel(
            transactionRepository.findByMerchantIdAndExternalId(
                merchantId,
                externalId,
                Next.limit(1)
            )
        );
    }

    public PaymentSandboxTransactionModel getLatestTransactionByOrderCode(
        long merchantId,
        String orderCode
    ) {
        return toFirstModel(
            transactionRepository.findByMerchantIdAndOrderCodeOrderByIdDesc(
                merchantId,
                orderCode,
                Next.limit(1)
            )
        );
    }

    public List<PaymentSandboxTransactionModel> getTransactionsByMerchantId(
        long merchantId,
        long idLt,
        int limit
    ) {
        return newArrayList(
            transactionRepository.findByMerchantIdAndIdLtOrderByIdDesc(
                merchantId,
                idLt > 0 ? idLt : Long.MAX_VALUE,
                Next.limit(limit)
            ),
            entityToModelConverter::toModel
        );
    }

    private PaymentSandboxTransactionModel toFirstModel(
        List<PaymentSandboxTransaction> entities
    ) {
        return entityToModelConverter.toModel(EzyLists.first(entities, null));
    }

    private PaymentSandboxTransaction getEntityByIdOrThrow(
        long transactionId
    ) {
        PaymentSandboxTransaction entity = transactionRepository.findById(
            transactionId
        );
        if (entity == null) {
            throw new ResourceNotFoundException("transaction");
        }
        return entity;
    }
}
