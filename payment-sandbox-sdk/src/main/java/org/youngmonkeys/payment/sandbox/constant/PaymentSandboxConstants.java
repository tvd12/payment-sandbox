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

package org.youngmonkeys.payment.sandbox.constant;

public final class PaymentSandboxConstants {

    public static final String MODULE_NAME = "payment-sandbox";
    public static final String SANDBOX_URI_PREFIX = "/payment-sandbox";
    public static final String VNPAY_URI_PREFIX = SANDBOX_URI_PREFIX + "/vnpay";
    public static final String VNPAY_PAY_URI =
        VNPAY_URI_PREFIX + "/paymentv2/vpcpay.html";
    public static final String VNPAY_PAYMENT_METHOD_URI =
        VNPAY_URI_PREFIX + "/paymentv2/Transaction/PaymentMethod.html";
    public static final String VNPAY_API_URI =
        VNPAY_URI_PREFIX + "/merchant_webapi/api/transaction";
    public static final String PAYPAL_URI_PREFIX = SANDBOX_URI_PREFIX + "/paypal";
    public static final String PAYPAL_CHECKOUT_URI =
        PAYPAL_URI_PREFIX + "/checkoutnow";
    public static final String PORTAL_URI_PREFIX = SANDBOX_URI_PREFIX + "/portal/";

    public static final String PAYMENT_CALLBACK_URI_PREFIX = "/payment/callback/";
    public static final String PAYMENT_VERIFY_URI_PREFIX = "/payment/verify/";

    public static final String SETTING_KEY_ENABLED = "payment_sandbox_enabled";
    public static final String SETTING_KEY_CONNECTED_SERVICE_CODES =
        "payment_sandbox_connected_service_codes";
    public static final String SETTING_KEY_PREFIX = "payment_sandbox_";
    public static final String SETTING_KEY_SUFFIX_DEFAULT_PASSWORD =
        "_default_password";
    public static final String SETTING_KEY_SUFFIX_BACKUP = "_backup";

    public static final String VNPAY_DATE_TIME_PATTERN = "yyyyMMddHHmmss";
    public static final String VNPAY_RESPONSE_CODE_SUCCESS = "00";
    public static final String VNPAY_RESPONSE_CODE_EXPIRED = "11";
    public static final String VNPAY_RESPONSE_CODE_CANCELLED = "24";
    public static final String VNPAY_TRANSACTION_STATUS_SUCCESS = "00";
    public static final String VNPAY_TRANSACTION_STATUS_FAILED = "02";
    public static final String VNPAY_TEST_OTP = "123456";

    public static final String DEFAULT_MERCHANT_USERNAME = "admin";
    public static final int MAX_WEBHOOK_RESPONSE_LENGTH = 4000;

    private PaymentSandboxConstants() {}
}
