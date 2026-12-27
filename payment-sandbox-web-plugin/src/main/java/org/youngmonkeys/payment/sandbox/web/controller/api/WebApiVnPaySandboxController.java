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
import com.tvd12.ezyhttp.server.core.annotation.DoPost;
import com.tvd12.ezyhttp.server.core.annotation.PathVariable;
import com.tvd12.ezyhttp.server.core.annotation.RequestBody;
import com.tvd12.ezyhttp.server.core.annotation.RequestParam;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebVnPaySandboxControllerService;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebVnPaySandboxQueryControllerService;
import org.youngmonkeys.payment.sandbox.web.request.WebVnPaySandboxPayRequest;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxRedirectResponse;
import org.youngmonkeys.payment.sandbox.web.validator.WebVnPaySandboxValidator;

import java.util.Map;

import static java.util.Collections.singletonMap;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_API_URI;

@Api
@Controller
@AllArgsConstructor
public class WebApiVnPaySandboxController {

    private final WebVnPaySandboxControllerService controllerService;
    private final WebVnPaySandboxQueryControllerService queryControllerService;
    private final WebVnPaySandboxValidator validator;

    private static final String TRANSACTION_URI =
        "/payment-sandbox/api/v1/vnpay/transactions/{token}";

    @DoPost(TRANSACTION_URI + "/verify-card")
    public Map<String, Object> verifyCardPost(
        @PathVariable("token") String token,
        @RequestBody WebVnPaySandboxPayRequest request
    ) {
        validator.validatePendingTransaction(token);
        validator.validateCard(request);
        return singletonMap("success", true);
    }

    @DoPost(TRANSACTION_URI + "/pay")
    public WebPaymentSandboxRedirectResponse payPost(
        @PathVariable("token") String token,
        @RequestBody WebVnPaySandboxPayRequest request
    ) throws Exception {
        return controllerService.pay(
            validator.validatePendingTransaction(token),
            validator.validatePayRequest(request)
        );
    }

    @DoPost(TRANSACTION_URI + "/cancel")
    public WebPaymentSandboxRedirectResponse cancelPost(
        @PathVariable("token") String token,
        @RequestParam("expired") boolean expired
    ) throws Exception {
        return controllerService.cancel(
            validator.validatePendingTransaction(token),
            expired
        );
    }

    @DoPost(VNPAY_API_URI)
    public Map<String, String> transactionPost(
        @RequestBody Map<String, Object> request
    ) throws Exception {
        return queryControllerService.handle(validator.emptyIfNull(request));
    }
}
