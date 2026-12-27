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
import java.time.LocalDateTime;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxTableNames.TABLE_NAME_PAYMENT_SANDBOX_MERCHANT;

@Getter
@Setter
@ToString(exclude = {"password", "secretKey"})
@Entity
@Table(name = TABLE_NAME_PAYMENT_SANDBOX_MERCHANT)
@AllArgsConstructor
@NoArgsConstructor
public class PaymentSandboxMerchant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "service_code")
    private String serviceCode;

    private String username;

    private String password;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "client_key")
    private String clientKey;

    @Column(name = "secret_key")
    private String secretKey;

    @Column(name = "webhook_url")
    private String webhookUrl;

    @Column(name = "bank_code")
    private String bankCode;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "account_name")
    private String accountName;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
