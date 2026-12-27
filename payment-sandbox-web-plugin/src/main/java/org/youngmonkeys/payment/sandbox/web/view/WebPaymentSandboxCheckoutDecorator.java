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

package org.youngmonkeys.payment.sandbox.web.view;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.ezyhttp.server.core.view.View;
import com.tvd12.ezyhttp.server.core.view.ViewDecorator;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSettingService;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.youngmonkeys.ezyplatform.constant.CommonConstants.VIEW_VARIABLE_ADDITIONAL_SCRIPT_FILES;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.PAYPAL;

@EzySingleton
@AllArgsConstructor
public class WebPaymentSandboxCheckoutDecorator implements ViewDecorator {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxSettingService settingService;

    private static final String PAYPAL_TEMPLATE = "checkout/paypal";
    private static final Set<String> BANK_TRANSFER_TEMPLATES =
        Collections.unmodifiableSet(
            new HashSet<>(
                Arrays.asList(
                    "checkout/sepay",
                    "checkout/pay2s",
                    "checkout/payfs",
                    "account/shipping-requests"
                )
            )
        );

    @Override
    public void decorate(HttpServletRequest request, View view) {
        String template = view.getTemplate();
        if (PAYPAL_TEMPLATE.equals(template)) {
            if (settingService.isEnabled() && isSandboxPaypalClient(view)) {
                view.setTemplate("payment-sandbox/paypal/checkout");
            }
        } else if (BANK_TRANSFER_TEMPLATES.contains(template)
            && settingService.isEnabled()
        ) {
            view.appendValueToVariable(
                VIEW_VARIABLE_ADDITIONAL_SCRIPT_FILES,
                "/payment-sandbox/js/checkout.js"
            );
        }
    }

    private boolean isSandboxPaypalClient(View view) {
        String clientId = view.getVariable("paypalClientId");
        return merchantService.getMerchantByClientKey(
            PAYPAL.toString(),
            clientId
        ) != null;
    }
}
