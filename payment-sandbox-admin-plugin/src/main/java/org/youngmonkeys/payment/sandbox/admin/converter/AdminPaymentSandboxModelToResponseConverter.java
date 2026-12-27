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

package org.youngmonkeys.payment.sandbox.admin.converter;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import org.youngmonkeys.payment.sandbox.admin.model.AdminPaymentSandboxServiceModel;
import org.youngmonkeys.payment.sandbox.admin.response.AdminPaymentSandboxServiceResponse;

@EzySingleton
public class AdminPaymentSandboxModelToResponseConverter {

    public AdminPaymentSandboxServiceResponse toServiceResponse(
        AdminPaymentSandboxServiceModel model
    ) {
        return AdminPaymentSandboxServiceResponse.builder()
            .code(model.getCode().toString())
            .displayName(model.getCode().getDisplayName())
            .portalUrl(model.getPortalUrl())
            .username(model.getUsername())
            .password(model.getPassword())
            .available(model.isAvailable())
            .connected(model.isConnected())
            .bankMissing(model.isBankMissing())
            .build();
    }
}
