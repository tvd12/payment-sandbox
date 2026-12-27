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

package org.youngmonkeys.payment.sandbox.web.interceptor;

import com.tvd12.ezyhttp.core.annotation.Interceptor;
import com.tvd12.ezyhttp.core.exception.HttpNotFoundException;
import com.tvd12.ezyhttp.server.core.interceptor.RequestInterceptor;
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSettingService;

import java.lang.reflect.Method;

import static java.util.Collections.singletonMap;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.SANDBOX_URI_PREFIX;

@Interceptor
@AllArgsConstructor
public class WebPaymentSandboxInterceptor implements RequestInterceptor {

    private final WebPaymentSandboxSettingService settingService;

    @Override
    public boolean preHandle(
        RequestArguments arguments,
        Method handler
    ) {
        String uri = arguments.getUriTemplate();
        if (uri != null
            && uri.startsWith(SANDBOX_URI_PREFIX)
            && !settingService.isEnabled()
        ) {
            throw new HttpNotFoundException(
                singletonMap("paymentSandbox", "disabled")
            );
        }
        return true;
    }
}
