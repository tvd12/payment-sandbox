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

package org.youngmonkeys.payment.sandbox.admin.validator;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.ezyhttp.core.exception.HttpBadRequestException;
import com.tvd12.ezyhttp.core.exception.HttpNotFoundException;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ecommerce.admin.manager.AdminPaymentServiceManager;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxSettingService;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static java.util.Collections.singletonMap;

@EzySingleton
@AllArgsConstructor
public class AdminPaymentSandboxValidator {

    private final AdminPaymentServiceManager paymentServiceManager;
    private final AdminPaymentSandboxSettingService settingService;

    public PaymentSandboxServiceCode validateServiceCode(String code) {
        PaymentSandboxServiceCode serviceCode =
            PaymentSandboxServiceCode.of(code);
        if (serviceCode == null) {
            throw new HttpNotFoundException(
                singletonMap("paymentService", "notFound")
            );
        }
        return serviceCode;
    }

    public PaymentSandboxServiceCode validateConnectService(String code) {
        PaymentSandboxServiceCode serviceCode = validateServiceCode(code);
        if (paymentServiceManager.getOriginalPaymentServiceByCode(
            serviceCode.toString()
        ) == null) {
            throw new HttpBadRequestException(
                singletonMap("paymentService", "unavailable")
            );
        }
        if (isBlank(settingService.getWebUrl())) {
            throw new HttpBadRequestException(
                singletonMap("webUrl", "required")
            );
        }
        return serviceCode;
    }
}
