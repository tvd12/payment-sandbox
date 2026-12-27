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

package org.youngmonkeys.payment.sandbox.web.service;

import com.tvd12.ezyfox.util.EzyLoggable;
import com.tvd12.ezyhttp.core.constant.HttpMethod;
import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxWebhookResultModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxUrls;
import org.youngmonkeys.payment.sandbox.web.model.WebPaymentSandboxWebhookRequestModel;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.MAX_WEBHOOK_RESPONSE_LENGTH;

@Service
@AllArgsConstructor
public class WebPaymentSandboxWebhookClient extends EzyLoggable {

    private final WebPaymentSandboxSettingService settingService;

    private static final int CONNECT_TIMEOUT = 5000;
    private static final int READ_TIMEOUT = 20000;

    public PaymentSandboxWebhookResultModel call(
        WebPaymentSandboxWebhookRequestModel request
    ) {
        if (!PaymentSandboxUrls.isAllowedWebhookUrl(
            request.getUrl(),
            settingService.getWebUrl()
        )) {
            return toResult(request, 0, "webhook url is not allowed");
        }
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(request.getUrl())
                .openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestMethod(request.getMethod().toString());
            request.getHeaders().forEach(connection::setRequestProperty);
            if (request.getMethod() != HttpMethod.GET) {
                connection.setDoOutput(true);
                try (OutputStream stream = connection.getOutputStream()) {
                    stream.write(
                        request.getBody().getBytes(StandardCharsets.UTF_8)
                    );
                }
            }
            int responseCode = connection.getResponseCode();
            return toResult(request, responseCode, readBody(connection));
        } catch (Exception e) {
            logger.info("call webhook: {} failed", request.getUrl(), e);
            return toResult(
                request,
                0,
                e.getClass().getSimpleName() + ": " + e.getMessage()
            );
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection connection) throws Exception {
        InputStream stream = connection.getErrorStream();
        if (stream == null) {
            stream = connection.getInputStream();
        }
        if (stream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        char[] buffer = new char[1024];
        try (Reader reader = new InputStreamReader(
            stream,
            StandardCharsets.UTF_8
        )) {
            int length = reader.read(buffer);
            while (length >= 0
                && builder.length() < MAX_WEBHOOK_RESPONSE_LENGTH
            ) {
                builder.append(buffer, 0, length);
                length = reader.read(buffer);
            }
        }
        return builder.length() > MAX_WEBHOOK_RESPONSE_LENGTH
            ? builder.substring(0, MAX_WEBHOOK_RESPONSE_LENGTH)
            : builder.toString();
    }

    private PaymentSandboxWebhookResultModel toResult(
        WebPaymentSandboxWebhookRequestModel request,
        int responseCode,
        String responseBody
    ) {
        return PaymentSandboxWebhookResultModel.builder()
            .webhookUrl(request.getUrl())
            .requestBody(request.getBody())
            .responseCode(responseCode)
            .responseBody(responseBody)
            .build();
    }
}
