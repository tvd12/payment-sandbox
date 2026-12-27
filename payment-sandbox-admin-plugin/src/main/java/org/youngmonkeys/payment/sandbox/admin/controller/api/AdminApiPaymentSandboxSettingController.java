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

package org.youngmonkeys.payment.sandbox.admin.controller.api;

import com.tvd12.ezyfox.annotation.EzyFeature;
import com.tvd12.ezyhttp.core.response.ResponseEntity;
import com.tvd12.ezyhttp.server.core.annotation.Api;
import com.tvd12.ezyhttp.server.core.annotation.Authenticated;
import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoPost;
import com.tvd12.ezyhttp.server.core.annotation.DoPut;
import com.tvd12.ezyhttp.server.core.annotation.PathVariable;
import com.tvd12.ezyhttp.server.core.annotation.RequestBody;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.admin.controller.service.AdminPaymentSandboxControllerService;
import org.youngmonkeys.payment.sandbox.admin.request.AdminSavePaymentSandboxSettingsRequest;
import org.youngmonkeys.payment.sandbox.admin.response.AdminPaymentSandboxServiceResponse;
import org.youngmonkeys.payment.sandbox.admin.validator.AdminPaymentSandboxValidator;

@Api
@Authenticated
@Controller("/api/v1")
@EzyFeature("settings_management")
@AllArgsConstructor
public class AdminApiPaymentSandboxSettingController {

    private final AdminPaymentSandboxControllerService controllerService;
    private final AdminPaymentSandboxValidator validator;

    @DoPut("/settings")
    public ResponseEntity settingsPut(
        @RequestBody AdminSavePaymentSandboxSettingsRequest request
    ) {
        controllerService.saveSettings(request.isEnabled());
        return ResponseEntity.noContent();
    }

    @DoPost("/services/{code}/connect")
    public AdminPaymentSandboxServiceResponse servicesCodeConnectPost(
        @PathVariable("code") String code
    ) {
        return controllerService.connectService(
            validator.validateConnectService(code)
        );
    }

    @DoPost("/services/{code}/disconnect")
    public AdminPaymentSandboxServiceResponse servicesCodeDisconnectPost(
        @PathVariable("code") String code
    ) {
        return controllerService.disconnectService(
            validator.validateServiceCode(code)
        );
    }
}
