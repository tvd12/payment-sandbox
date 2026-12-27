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

package org.youngmonkeys.payment.sandbox.web.controller.api;

import com.tvd12.ezyhttp.core.response.ResponseEntity;
import com.tvd12.ezyhttp.server.core.annotation.Api;
import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoGet;
import com.tvd12.ezyhttp.server.core.annotation.DoPost;
import com.tvd12.ezyhttp.server.core.annotation.DoPut;
import com.tvd12.ezyhttp.server.core.annotation.PathVariable;
import com.tvd12.ezyhttp.server.core.annotation.RequestBody;
import com.tvd12.ezyhttp.server.core.annotation.RequestParam;
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebPaymentSandboxBankTransferControllerService;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebPaymentSandboxPortalControllerService;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaymentSandboxRequestToModelConverter;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxBankTransferRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxLoginRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxRegisterRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxSaveSettingsRequest;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxMerchantResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxTransactionResponse;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSessionService;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaymentSandboxValidator;

import java.util.List;

import static java.util.Collections.singletonMap;

@Api
@Controller("/payment-sandbox/api/v1/portal/{serviceCode}")
@AllArgsConstructor
public class WebApiPaymentSandboxPortalController {

    private final WebPaymentSandboxBankTransferControllerService
        bankTransferControllerService;
    private final WebPaymentSandboxPortalControllerService
        portalControllerService;
    private final WebPaymentSandboxSessionService sessionService;
    private final WebPaymentSandboxValidator validator;
    private final WebPaymentSandboxRequestToModelConverter
        requestToModelConverter;

    private static final String HEADER_SET_COOKIE = "Set-Cookie";

    @DoPost("/register")
    public ResponseEntity registerPost(
        @PathVariable("serviceCode") String serviceCodeValue,
        @RequestBody WebPaymentSandboxRegisterRequest request
    ) {
        PaymentSandboxServiceCode serviceCode =
            validator.validateServiceCode(serviceCodeValue);
        validator.validateRegisterRequest(serviceCode, request);
        return toLoggedInResponse(
            portalControllerService.addMerchant(
                requestToModelConverter.toAddMerchantModel(
                    serviceCode,
                    request
                )
            )
        );
    }

    @DoPost("/login")
    public ResponseEntity loginPost(
        @PathVariable("serviceCode") String serviceCodeValue,
        @RequestBody WebPaymentSandboxLoginRequest request
    ) {
        return toLoggedInResponse(
            validator.validateLoginRequest(
                validator.validateServiceCode(serviceCodeValue),
                request
            )
        );
    }

    @DoPost("/logout")
    public ResponseEntity logoutPost(
        @PathVariable("serviceCode") String serviceCodeValue
    ) {
        return ResponseEntity.builder()
            .header(
                HEADER_SET_COOKIE,
                sessionService.createExpiredSessionCookie(
                    validator.validateServiceCode(serviceCodeValue)
                )
            )
            .body(singletonMap("success", true))
            .build();
    }

    @DoPut("/settings")
    public WebPaymentSandboxMerchantResponse settingsPut(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue,
        @RequestBody WebPaymentSandboxSaveSettingsRequest request
    ) {
        PaymentSandboxServiceCode serviceCode =
            validator.validateServiceCode(serviceCodeValue);
        PaymentSandboxMerchantModel merchant = validator.validateSession(
            arguments,
            serviceCode
        );
        validator.validateSaveSettingsRequest(merchant, request);
        return portalControllerService.saveMerchantSettings(
            merchant.getId(),
            requestToModelConverter.toSaveMerchantSettingsModel(
                serviceCode,
                request
            )
        );
    }

    @DoPost("/secret-key")
    public WebPaymentSandboxMerchantResponse secretKeyPost(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue
    ) {
        return portalControllerService.regenerateSecretKey(
            validator.validateSession(
                arguments,
                validator.validateServiceCode(serviceCodeValue)
            ).getId()
        );
    }

    @DoGet("/transactions")
    public List<WebPaymentSandboxTransactionResponse> transactionsGet(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue,
        @RequestParam("idLt") long idLt
    ) {
        return portalControllerService.getTransactions(
            validator.validateSession(
                arguments,
                validator.validateServiceCode(serviceCodeValue)
            ).getId(),
            idLt
        );
    }

    @DoPost("/transactions/{transactionId}/resend-webhook")
    public WebPaymentSandboxTransactionResponse resendWebhookPost(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue,
        @PathVariable("transactionId") long transactionId
    ) throws Exception {
        PaymentSandboxMerchantModel merchant = validator.validateSession(
            arguments,
            validator.validateServiceCode(serviceCodeValue)
        );
        return portalControllerService.resendWebhook(
            merchant,
            validator.validateResendWebhookTransaction(
                merchant,
                transactionId
            )
        );
    }

    @DoPost("/test-transactions")
    public WebPaymentSandboxPaymentResponse testTransactionsPost(
        RequestArguments arguments,
        @PathVariable("serviceCode") String serviceCodeValue,
        @RequestBody WebPaymentSandboxBankTransferRequest request
    ) throws Exception {
        PaymentSandboxMerchantModel merchant = validator.validateSession(
            arguments,
            validator.validateBankTransferServiceCode(serviceCodeValue)
        );
        validator.validateBankTransferRequest(request);
        return bankTransferControllerService.transfer(
            merchant,
            requestToModelConverter.toBankTransferModel(request)
        );
    }

    private ResponseEntity toLoggedInResponse(
        PaymentSandboxMerchantModel merchant
    ) {
        return ResponseEntity.builder()
            .header(
                HEADER_SET_COOKIE,
                sessionService.createSessionCookie(merchant)
            )
            .body(singletonMap("success", true))
            .build();
    }
}
