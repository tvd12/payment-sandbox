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

package org.youngmonkeys.payment.sandbox.web.controller.view;

import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoGet;
import com.tvd12.ezyhttp.server.core.annotation.RequestParam;
import com.tvd12.ezyhttp.server.core.view.View;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebPaypalSandboxControllerService;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaypalSandboxValidator;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.PAYPAL_CHECKOUT_URI;

@Controller
@AllArgsConstructor
public class WebPaypalSandboxController {

    private final WebPaypalSandboxControllerService controllerService;
    private final WebPaypalSandboxValidator validator;

    @DoGet(PAYPAL_CHECKOUT_URI)
    public View checkoutnowGet(@RequestParam("token") String token) {
        return View.builder()
            .template("payment-sandbox/paypal/checkoutnow")
            .addVariable(
                "payment",
                controllerService.getPayment(
                    validator.validateCheckoutOrder(token)
                )
            )
            .build();
    }
}
