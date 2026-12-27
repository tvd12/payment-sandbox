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

package org.youngmonkeys.payment.sandbox.admin.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import org.youngmonkeys.ezyplatform.admin.service.AdminSettingService;
import org.youngmonkeys.payment.sandbox.admin.converter.AdminPaymentSandboxEntityToModelConverter;
import org.youngmonkeys.payment.sandbox.admin.converter.AdminPaymentSandboxModelToEntityConverter;
import org.youngmonkeys.payment.sandbox.admin.repo.AdminPaymentSandboxMerchantRepository;
import org.youngmonkeys.payment.sandbox.service.PaymentSandboxMerchantService;

@Service
public class AdminPaymentSandboxMerchantService
    extends PaymentSandboxMerchantService {

    public AdminPaymentSandboxMerchantService(
        AdminSettingService settingService,
        AdminPaymentSandboxMerchantRepository merchantRepository,
        AdminPaymentSandboxEntityToModelConverter entityToModelConverter,
        AdminPaymentSandboxModelToEntityConverter modelToEntityConverter
    ) {
        super(
            settingService,
            merchantRepository,
            entityToModelConverter,
            modelToEntityConverter
        );
    }
}
