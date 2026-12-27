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

import com.tvd12.ezyhttp.server.core.annotation.Api;
import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoGet;
import com.tvd12.ezyhttp.server.core.annotation.DoPost;
import com.tvd12.ezyhttp.server.core.annotation.RequestBody;
import com.tvd12.ezyhttp.server.core.annotation.RequestParam;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebPaymentSandboxBankTransferControllerService;
import org.youngmonkeys.payment.sandbox.web.converter.WebPaymentSandboxRequestToModelConverter;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxBankTransferRequest;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxPaymentResponse;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaymentSandboxValidator;

import java.util.Map;

import static java.util.Collections.singletonMap;

@Api
@Controller("/payment-sandbox/api/v1")
@AllArgsConstructor
public class WebApiPaymentSandboxBankTransferController {

    private final WebPaymentSandboxBankTransferControllerService
        controllerService;
    private final WebPaymentSandboxValidator validator;
    private final WebPaymentSandboxRequestToModelConverter
        requestToModelConverter;

    @DoGet("/bank-accounts/check")
    public Map<String, Object> bankAccountsCheckGet(
        @RequestParam("serviceCode") String serviceCode,
        @RequestParam("accountNumber") String accountNumber
    ) {
        validator.validateAccountNumber(
            validator.validateBankTransferServiceCode(serviceCode),
            accountNumber
        );
        return singletonMap("supported", true);
    }

    @DoPost("/bank-transfers")
    public WebPaymentSandboxPaymentResponse bankTransfersPost(
        @RequestBody WebPaymentSandboxBankTransferRequest request
    ) throws Exception {
        PaymentSandboxServiceCode serviceCode = validator
            .validateBankTransferServiceCode(request.getServiceCode());
        validator.validateBankTransferRequest(request);
        return controllerService.transfer(
            validator.validateAccountNumber(
                serviceCode,
                request.getAccountNumber()
            ),
            requestToModelConverter.toBankTransferModel(request)
        );
    }
}
