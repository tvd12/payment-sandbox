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

package org.youngmonkeys.payment.sandbox.admin.controller.view;

import com.tvd12.ezyfox.annotation.EzyFeature;
import com.tvd12.ezyhttp.server.core.annotation.Authenticated;
import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoGet;
import com.tvd12.ezyhttp.server.core.view.View;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.admin.controller.service.AdminPaymentSandboxControllerService;
import org.youngmonkeys.payment.sandbox.admin.service.AdminPaymentSandboxSettingService;

import static org.youngmonkeys.ezyplatform.constant.CommonConstants.VIEW_VARIABLE_PAGE_TITLE;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.SANDBOX_URI_PREFIX;

@Controller
@Authenticated
@EzyFeature("settings_management")
@AllArgsConstructor
public class AdminPaymentSandboxSettingController {

    private final AdminPaymentSandboxControllerService controllerService;
    private final AdminPaymentSandboxSettingService settingService;

    @DoGet("/settings")
    public View settingsGet() {
        return View.builder()
            .template("payment-sandbox/setting/index")
            .addVariable(VIEW_VARIABLE_PAGE_TITLE, "payment_sandbox_settings")
            .addVariable("sandboxEnabled", settingService.isEnabled())
            .addVariable(
                "sandboxWebUrl",
                settingService.getWebUrl() + SANDBOX_URI_PREFIX
            )
            .addVariable("sandboxServices", controllerService.getServices())
            .build();
    }
}
