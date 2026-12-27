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

package org.youngmonkeys.payment.sandbox.web.controller;

import com.tvd12.ezyfox.util.EzyLoggable;
import com.tvd12.ezyhttp.core.response.ResponseEntity;
import com.tvd12.ezyhttp.server.core.annotation.ExceptionHandler;
import com.tvd12.ezyhttp.server.core.annotation.TryCatch;
import org.youngmonkeys.payment.sandbox.web.exception.PaymentSandboxResponseException;

@ExceptionHandler
public class WebPaymentSandboxExceptionHandler extends EzyLoggable {

    @TryCatch(PaymentSandboxResponseException.class)
    public ResponseEntity handle(PaymentSandboxResponseException e) {
        logger.info("payment sandbox request failed: {}", e.getMessage());
        return ResponseEntity
            .of(e.getStatusCode(), e.getResponseBody())
            .build();
    }
}
