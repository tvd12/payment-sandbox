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
import com.tvd12.ezyhttp.server.core.annotation.PathVariable;
import com.tvd12.ezyhttp.server.core.annotation.RequestParam;
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import com.tvd12.ezyhttp.server.core.view.Redirect;
import com.tvd12.ezyhttp.server.core.view.View;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.constant.VnPaySandboxCard;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.web.controller.decorator.WebPaymentSandboxModelDecorator;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSessionService;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaymentSandboxValidator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.PORTAL_URI_PREFIX;

@Controller("/payment-sandbox")
@AllArgsConstructor
public class WebPaymentSandboxController {

    private final WebPaymentSandboxSessionService sessionService;
    private final WebPaymentSandboxValidator validator;
    private final WebPaymentSandboxModelDecorator modelDecorator;

    private static final List<String> BANK_CODES = Collections.unmodifiableList(
        Arrays.asList(
            "MBBank",
            "Vietcombank",
            "VietinBank",
            "BIDV",
            "ACB",
            "Techcombank",
            "VPBank",
            "TPBank",
            "OCB",
            "Sacombank"
        )
    );

    @DoGet
    public View indexGet() {
        return View.builder()
            .template("payment-sandbox/index")
            .addVariable("services", PaymentSandboxServiceCode.values())
            .build();
    }

    @DoGet("/portal/{serviceCode}")
    public Redirect portalServiceCodeGet(
        @PathVariable("serviceCode") String serviceCode
    ) {
        return Redirect.to(
            toPortalUri(validator.validateServiceCode(serviceCode), "dashboard")
        );
    }

    @DoGet("/portal/{serviceCode}/register")
    public Object portalServiceCodeRegisterGet(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCode
    ) {
        return getAuthenticationView(arguments, serviceCode, true);
    }

    @DoGet("/portal/{serviceCode}/login")
    public Object portalServiceCodeLoginGet(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCode
    ) {
        return getAuthenticationView(arguments, serviceCode, false);
    }

    @DoGet("/portal/{serviceCode}/dashboard")
    public Object portalServiceCodeDashboardGet(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue
    ) {
        PaymentSandboxServiceCode serviceCode =
            validator.validateServiceCode(serviceCodeValue);
        PaymentSandboxMerchantModel merchant = sessionService.getMerchant(
            arguments,
            serviceCode
        );
        if (merchant == null) {
            return Redirect.to(toPortalUri(serviceCode, "login"));
        }
        return View.builder()
            .template("payment-sandbox/portal/dashboard")
            .addVariable("service", serviceCode)
            .addVariable("merchant", modelDecorator.decorateMerchant(merchant))
            .addVariable("testCards", VnPaySandboxCard.values())
            .addVariable("bankCodes", BANK_CODES)
            .build();
    }

    @DoGet("/bank-transfer")
    public View bankTransferGet(
        @RequestParam("serviceCode") String serviceCode
    ) {
        return View.builder()
            .template("payment-sandbox/bank-transfer")
            .addVariable(
                "service",
                validator.validateBankTransferServiceCode(serviceCode)
            )
            .build();
    }

    private Object getAuthenticationView(
        RequestArguments arguments,
        String serviceCodeValue,
        boolean registration
    ) {
        PaymentSandboxServiceCode serviceCode =
            validator.validateServiceCode(serviceCodeValue);
        if (sessionService.getMerchant(arguments, serviceCode) != null) {
            return Redirect.to(toPortalUri(serviceCode, "dashboard"));
        }
        return View.builder()
            .template("payment-sandbox/portal/auth")
            .addVariable("service", serviceCode)
            .addVariable("registration", registration)
            .build();
    }

    private String toPortalUri(
        PaymentSandboxServiceCode serviceCode,
        String page
    ) {
        return PORTAL_URI_PREFIX + serviceCode.getLowerCaseName() + "/" + page;
    }
}
