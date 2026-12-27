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

package org.youngmonkeys.payment.sandbox.admin.controller.decorator;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.admin.converter.AdminPaymentSandboxModelToResponseConverter;
import org.youngmonkeys.payment.sandbox.admin.model.AdminPaymentSandboxServiceModel;
import org.youngmonkeys.payment.sandbox.admin.response.AdminPaymentSandboxServiceResponse;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxConnectionService;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxSettingService;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;

import java.util.List;

import static com.tvd12.ezyfox.io.EzyLists.newArrayList;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.DEFAULT_MERCHANT_USERNAME;

@EzySingleton
@AllArgsConstructor
public class AdminPaymentSandboxModelDecorator {

    private final AdminPaymentSandboxConnectionService connectionService;
    private final AdminPaymentSandboxSettingService settingService;
    private final AdminPaymentSandboxModelToResponseConverter
        modelToResponseConverter;

    public List<AdminPaymentSandboxServiceResponse> decorateServices(
        List<PaymentSandboxServiceCode> codes
    ) {
        return newArrayList(codes, this::decorateService);
    }

    public AdminPaymentSandboxServiceResponse decorateService(
        PaymentSandboxServiceCode code
    ) {
        return modelToResponseConverter.toServiceResponse(
            AdminPaymentSandboxServiceModel.builder()
                .code(code)
                .portalUrl(settingService.getPortalUrl(code))
                .username(DEFAULT_MERCHANT_USERNAME)
                .password(settingService.getDefaultMerchantPassword(code))
                .available(connectionService.isAvailable(code))
                .connected(settingService.isConnected(code))
                .bankMissing(connectionService.isBankMissing(code))
                .build()
        );
    }
}
