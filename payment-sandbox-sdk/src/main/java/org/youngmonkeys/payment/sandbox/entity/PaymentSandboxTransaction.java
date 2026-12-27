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

package org.youngmonkeys.payment.sandbox.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxTableNames.TABLE_NAME_PAYMENT_SANDBOX_TRANSACTION;

@Getter
@Setter
@ToString
@Entity
@Table(name = TABLE_NAME_PAYMENT_SANDBOX_TRANSACTION)
@AllArgsConstructor
@NoArgsConstructor
public class PaymentSandboxTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "merchant_id")
    private long merchantId;

    @Column(name = "service_code")
    private String serviceCode;

    @Column(name = "transaction_code")
    private String transactionCode;

    @Column(name = "order_code")
    private String orderCode;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "reference_code")
    private String referenceCode;

    private BigDecimal amount;

    @Column(name = "currency_code")
    private String currencyCode;

    private String content;

    @Column(name = "bank_code")
    private String bankCode;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "request_data")
    private String requestData;

    @Column(name = "webhook_url")
    private String webhookUrl;

    @Column(name = "webhook_request")
    private String webhookRequest;

    @Column(name = "webhook_response")
    private String webhookResponse;

    @Column(name = "webhook_response_code")
    private long webhookResponseCode;

    @Column(name = "webhook_sent_count")
    private long webhookSentCount;

    @Column(name = "webhook_status")
    private String webhookStatus;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}
