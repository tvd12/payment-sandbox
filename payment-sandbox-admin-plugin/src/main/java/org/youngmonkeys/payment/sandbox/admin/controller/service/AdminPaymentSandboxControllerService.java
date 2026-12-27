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

package org.youngmonkeys.payment.sandbox.admin.controller.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.admin.controller.decorator.AdminPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.admin.response.AdminPaymentSandboxServiceResponse;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxConnectionService;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxSettingService;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;

import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
public class AdminPaymentSandboxControllerService {

    private final AdminPaymentSandboxConnectionService connectionService;
    private final AdminPaymentSandboxSettingService settingService;
    private final AdminPaymentSandboxModelDecorator modelDecorator;

    public List<AdminPaymentSandboxServiceResponse> getServices() {
        return modelDecorator.decorateServices(
            Arrays.asList(PaymentSandboxServiceCode.values())
        );
    }

    public void saveSettings(boolean enabled) {
        settingService.setEnabled(enabled);
    }

    public AdminPaymentSandboxServiceResponse connectService(
        PaymentSandboxServiceCode code
    ) {
        connectionService.connect(code);
        return modelDecorator.decorateService(code);
    }

    public AdminPaymentSandboxServiceResponse disconnectService(
        PaymentSandboxServiceCode code
    ) {
        connectionService.disconnect(code);
        return modelDecorator.decorateService(code);
    }
}
