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

package org.youngmonkeys.payment.sandbox.web.converter;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;

@EzySingleton
public class WebPaypalSandboxModelToResponseConverter {

    public Map<String, Object> toOrderResponse(
        PaymentSandboxTransactionModel model,
        String serviceApiUrl
    ) {
        Map<String, Object> purchaseUnit = new LinkedHashMap<>();
        purchaseUnit.put("reference_id", model.getOrderCode());
        purchaseUnit.put("amount", toAmount(model, model.getAmount()));
        purchaseUnit.put("description", model.getContent());
        boolean captured = model.getExternalId() != null;
        if (captured) {
            purchaseUnit.put(
                "payments",
                singletonMap("captures", singletonList(toCapture(model)))
            );
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", model.getTransactionCode());
        response.put("intent", "CAPTURE");
        response.put("status", captured
            ? PaymentSandboxTransactionStatus.COMPLETED.toString()
            : toOrderStatus(model)
        );
        response.put("purchase_units", singletonList(purchaseUnit));
        if (!model.hasStatus(PaymentSandboxTransactionStatus.CREATED)) {
            response.put("payer", toPayer());
        }
        response.put("create_time", toTime(model.getCreatedAt()));
        response.put("links", toLinks(model, serviceApiUrl, captured));
        return response;
    }

    public Map<String, Object> toRefundResponse(
        PaymentSandboxTransactionModel model,
        String refundId,
        BigDecimal amount
    ) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", refundId);
        response.put("status", "COMPLETED");
        response.put("amount", toAmount(model, amount));
        return response;
    }

    private Map<String, Object> toCapture(
        PaymentSandboxTransactionModel model
    ) {
        Map<String, Object> capture = new LinkedHashMap<>();
        capture.put("id", model.getExternalId());
        capture.put("status", model.getStatus());
        capture.put("amount", toAmount(model, model.getAmount()));
        capture.put("final_capture", true);
        capture.put("create_time", toTime(model.getPaidAt()));
        return capture;
    }

    private Map<String, Object> toPayer() {
        Map<String, Object> name = new LinkedHashMap<>();
        name.put("given_name", "John");
        name.put("surname", "Doe");
        Map<String, Object> payer = new LinkedHashMap<>();
        payer.put("name", name);
        payer.put("email_address", "buyer@example.com");
        payer.put("payer_id", "SANDBOXBUYER1");
        return payer;
    }

    private List<Map<String, Object>> toLinks(
        PaymentSandboxTransactionModel model,
        String serviceApiUrl,
        boolean captured
    ) {
        String orderUrl = serviceApiUrl
            + "/v2/checkout/orders/"
            + model.getTransactionCode();
        List<Map<String, Object>> links = new ArrayList<>();
        links.add(toLink(orderUrl, "self", "GET"));
        if (!captured) {
            links.add(
                toLink(
                    serviceApiUrl
                        + "/checkoutnow?token="
                        + model.getTransactionCode(),
                    "approve",
                    "GET"
                )
            );
            links.add(toLink(orderUrl + "/capture", "capture", "POST"));
        }
        return Collections.unmodifiableList(links);
    }

    private Map<String, Object> toLink(String href, String rel, String method) {
        Map<String, Object> link = new LinkedHashMap<>();
        link.put("href", href);
        link.put("rel", rel);
        link.put("method", method);
        return link;
    }

    private Map<String, Object> toAmount(
        PaymentSandboxTransactionModel model,
        BigDecimal value
    ) {
        Map<String, Object> amount = new LinkedHashMap<>();
        amount.put("currency_code", model.getCurrencyCode());
        amount.put(
            "value",
            value.setScale(2, RoundingMode.HALF_UP).toPlainString()
        );
        return amount;
    }

    private String toOrderStatus(PaymentSandboxTransactionModel model) {
        if (model.hasStatus(PaymentSandboxTransactionStatus.CANCELLED)) {
            return "VOIDED";
        }
        return model.hasStatus(PaymentSandboxTransactionStatus.FAILED)
            ? PaymentSandboxTransactionStatus.APPROVED.toString()
            : model.getStatus();
    }

    private String toTime(long time) {
        return Instant
            .ofEpochMilli(time)
            .truncatedTo(ChronoUnit.SECONDS)
            .toString();
    }
}
