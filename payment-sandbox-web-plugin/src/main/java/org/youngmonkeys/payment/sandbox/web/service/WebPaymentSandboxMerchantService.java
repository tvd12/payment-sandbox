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

package org.youngmonkeys.payment.sandbox.web.service;

import com.tvd12.ezyhttp.server.core.annotation.Service;
import org.youngmonkeys.ezyplatform.web.service.WebSettingService;
import org.youngmonkeys.payment.sandbox.service.PaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaymentSandboxEntityToModelConverter;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaymentSandboxModelToEntityConverter;
import org.youngmonkeys.payment.sandbox.web.repo.WebPaymentSandboxMerchantRepository;

@Service
public class WebPaymentSandboxMerchantService
    extends PaymentSandboxMerchantService {

    public WebPaymentSandboxMerchantService(
        WebSettingService settingService,
        WebPaymentSandboxMerchantRepository merchantRepository,
        WebPaymentSandboxEntityToModelConverter entityToModelConverter,
        WebPaymentSandboxModelToEntityConverter modelToEntityConverter
    ) {
        super(
            settingService,
            merchantRepository,
            entityToModelConverter,
            modelToEntityConverter
        );
    }
}
