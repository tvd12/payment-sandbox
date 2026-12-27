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

import com.tvd12.ezyhttp.core.constant.StatusCodes;
import com.tvd12.ezyhttp.core.response.ResponseEntity;
import com.tvd12.ezyhttp.server.core.annotation.Api;
import com.tvd12.ezyhttp.server.core.annotation.Controller;
import com.tvd12.ezyhttp.server.core.annotation.DoGet;
import com.tvd12.ezyhttp.server.core.annotation.DoPost;
import com.tvd12.ezyhttp.server.core.annotation.PathVariable;
import com.tvd12.ezyhttp.server.core.annotation.RequestBody;
import com.tvd12.ezyhttp.server.core.annotation.RequestHeader;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.web.controller.service.WebPaypalSandboxControllerService;
import org.youngmonkeys.payment.sandbox.web.response.WebPaymentSandboxRedirectResponse;
import org.youngmonkeys.payment.sandbox.web.validator.WebPaypalSandboxValidator;

import java.util.Map;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.PAYPAL_URI_PREFIX;

@Api
@Controller
@AllArgsConstructor
public class WebApiPaypalSandboxController {

    private final WebPaypalSandboxControllerService controllerService;
    private final WebPaypalSandboxValidator validator;

    private static final String ORDERS_URI =
        PAYPAL_URI_PREFIX + "/v2/checkout/orders";
    private static final String CHECKOUT_URI =
        "/payment-sandbox/api/v1/paypal/orders/{orderId}";

    @DoPost(PAYPAL_URI_PREFIX + "/v1/oauth2/token")
    public Map<String, Object> oauth2TokenPost(
        @RequestHeader("Authorization") String authorization
    ) {
        return controllerService.createAccessToken(
            validator.validateBasicAuthorization(authorization)
        );
    }

    @DoPost(ORDERS_URI)
    public ResponseEntity ordersPost(
        @RequestHeader("Authorization") String authorization,
        @RequestBody Map<String, Object> request
    ) throws Exception {
        PaymentSandboxMerchantModel merchant =
            validator.validateBearerAuthorization(authorization);
        Map<String, Object> purchaseUnit =
            validator.validateCreateOrderRequest(request);
        return ResponseEntity
            .of(
                StatusCodes.CREATED,
                controllerService.createOrder(merchant, request, purchaseUnit)
            )
            .build();
    }

    @DoGet(ORDERS_URI + "/{orderId}")
    public Map<String, Object> ordersOrderIdGet(
        @RequestHeader("Authorization") String authorization,
        @PathVariable("orderId") String orderId
    ) {
        return controllerService.getOrder(
            validator.validateOrder(
                validator.validateBearerAuthorization(authorization),
                orderId
            )
        );
    }

    @DoPost(ORDERS_URI + "/{orderId}/capture")
    public ResponseEntity ordersOrderIdCapturePost(
        @RequestHeader("Authorization") String authorization,
        @PathVariable("orderId") String orderId
    ) {
        return ResponseEntity
            .of(
                StatusCodes.CREATED,
                controllerService.captureOrder(
                    validator.validateOrder(
                        validator.validateBearerAuthorization(authorization),
                        orderId
                    )
                )
            )
            .build();
    }

    @DoPost(PAYPAL_URI_PREFIX + "/v2/payments/captures/{captureId}/refund")
    public ResponseEntity capturesCaptureIdRefundPost(
        @RequestHeader("Authorization") String authorization,
        @PathVariable("captureId") String captureId,
        @RequestBody Map<String, Object> request
    ) {
        PaymentSandboxTransactionModel transaction = validator.validateCapture(
            validator.validateBearerAuthorization(authorization),
            captureId
        );
        return ResponseEntity
            .of(
                StatusCodes.CREATED,
                controllerService.refundCapture(
                    transaction,
                    validator.validateRefundAmount(transaction, request)
                )
            )
            .build();
    }

    @DoPost(CHECKOUT_URI + "/approve")
    public WebPaymentSandboxRedirectResponse orderApprovePost(
        @PathVariable("orderId") String orderId
    ) throws Exception {
        return controllerService.approveOrder(
            validator.validateCheckoutOrder(orderId)
        );
    }

    @DoPost(CHECKOUT_URI + "/decline")
    public WebPaymentSandboxRedirectResponse orderDeclinePost(
        @PathVariable("orderId") String orderId
    ) throws Exception {
        return controllerService.declineOrder(
            validator.validateCheckoutOrder(orderId)
        );
    }

    @DoPost(CHECKOUT_URI + "/cancel")
    public WebPaymentSandboxRedirectResponse orderCancelPost(
        @PathVariable("orderId") String orderId
    ) throws Exception {
        return controllerService.cancelOrder(
            validator.validateCheckoutOrder(orderId)
        );
    }
}
