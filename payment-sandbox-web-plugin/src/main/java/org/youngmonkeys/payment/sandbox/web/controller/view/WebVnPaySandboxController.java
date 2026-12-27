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
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import com.tvd12.ezyhttp.server.core.view.Redirect;
import com.tvd12.ezyhttp.server.core.view.View;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebVnPaySandboxControllerService;
import org.youngmonkeys.payment.sandbox.web.validator.WebVnPaySandboxValidator;

import java.util.Map;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_PAYMENT_METHOD_URI;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_PAY_URI;

@Controller
@AllArgsConstructor
public class WebVnPaySandboxController {

    private final WebVnPaySandboxControllerService controllerService;
    private final WebVnPaySandboxValidator validator;

    private static final String ERROR_CODE_PROCESSED = "processed";

    @DoGet(VNPAY_PAY_URI)
    public Object vpcpayHtmlGet(RequestArguments arguments) throws Exception {
        Map<String, String> parameters = arguments.getParameters();
        PaymentSandboxMerchantModel merchant = controllerService
            .getMerchantByTmnCode(parameters.get("vnp_TmnCode"));
        String errorCode = validator.validatePayParameters(
            merchant,
            parameters
        );
        if (errorCode != null) {
            return newErrorView(errorCode);
        }
        String token = controllerService.createTransaction(
            merchant,
            parameters
        );
        String lang = "en".equals(parameters.get("vnp_Locale")) ? "en" : "vi";
        return Redirect.to(
            VNPAY_PAYMENT_METHOD_URI + "?token=" + token + "&lang=" + lang
        );
    }

    @DoGet(VNPAY_PAYMENT_METHOD_URI)
    public View paymentMethodHtmlGet(@RequestParam("token") String token) {
        PaymentSandboxTransactionModel transaction =
            validator.validateTransaction(token);
        if (!transaction.hasStatus(PaymentSandboxTransactionStatus.CREATED)) {
            return newErrorView(ERROR_CODE_PROCESSED);
        }
        return View.builder()
            .template("payment-sandbox/vnpay/payment")
            .addVariable("payment", controllerService.getPayment(transaction))
            .build();
    }

    private View newErrorView(String errorCode) {
        return View.builder()
            .template("payment-sandbox/vnpay/error")
            .addVariable("errorCode", errorCode)
            .build();
    }
}
