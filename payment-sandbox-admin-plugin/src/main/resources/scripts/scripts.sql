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

CREATE TABLE IF NOT EXISTS `payment_sandbox_merchants` (
    `id` bigint unsigned NOT NULL AUTO_INCREMENT,
    `service_code` varchar(50) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `username` varchar(120) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `password` varchar(255) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `display_name` varchar(255) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `client_key` varchar(120) COLLATE utf8mb4_bin DEFAULT NULL,
    `secret_key` mediumtext COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `webhook_url` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `bank_code` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `account_number` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `account_name` varchar(255) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `status` varchar(50) COLLATE utf8mb4_unicode_520_ci NOT NULL DEFAULT 'ACTIVATED',
    `created_at` datetime NOT NULL,
    `updated_at` datetime NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `key_service_code_username` (`service_code`, `username`),
    UNIQUE KEY `key_service_code_client_key` (`service_code`, `client_key`),
    UNIQUE KEY `key_service_code_account_number` (`service_code`, `account_number`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_520_ci;

CREATE TABLE IF NOT EXISTS `payment_sandbox_transactions` (
    `id` bigint unsigned NOT NULL AUTO_INCREMENT,
    `merchant_id` bigint unsigned NOT NULL,
    `service_code` varchar(50) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `transaction_code` varchar(120) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `order_code` varchar(255) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `external_id` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `reference_code` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `amount` decimal(20,5) NOT NULL DEFAULT 0,
    `currency_code` varchar(25) COLLATE utf8mb4_unicode_520_ci NOT NULL,
    `content` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `bank_code` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `account_number` varchar(120) COLLATE utf8mb4_unicode_520_ci DEFAULT NULL,
    `request_data` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `webhook_url` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `webhook_request` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `webhook_response` mediumtext COLLATE utf8mb4_unicode_520_ci,
    `webhook_response_code` bigint NOT NULL DEFAULT 0,
    `webhook_sent_count` bigint NOT NULL DEFAULT 0,
    `webhook_status` varchar(50) COLLATE utf8mb4_unicode_520_ci NOT NULL DEFAULT 'NOT_SENT',
    `status` varchar(50) COLLATE utf8mb4_unicode_520_ci NOT NULL DEFAULT 'CREATED',
    `created_at` datetime NOT NULL,
    `updated_at` datetime NOT NULL,
    `paid_at` datetime DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `key_service_code_transaction_code` (`service_code`, `transaction_code`),
    INDEX `index_merchant_id_external_id` (`merchant_id`, `external_id`),
    INDEX `index_merchant_id_order_code_id` (`merchant_id`, `order_code`, `id`),
    INDEX `index_merchant_id_id` (`merchant_id`, `id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_520_ci;
