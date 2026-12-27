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

package org.youngmonkeys.payment.sandbox.web.validator;

import com.tvd12.ezyfox.bean.annotation.EzySingleton;
import com.tvd12.ezyhttp.core.constant.StatusCodes;
import com.tvd12.ezyhttp.core.exception.HttpNotFoundException;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxCodes;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;
import org.youngmonkeys.payment.sandbox.web.exception.PaymentSandboxResponseException;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxPaypalTokenService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode.PAYPAL;

@EzySingleton
@AllArgsConstructor
public class WebPaypalSandboxValidator {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxPaypalTokenService tokenService;
    private final WebPaymentSandboxTransactionService transactionService;

    private static final int UNPROCESSABLE_ENTITY = 422;
    private static final int DEBUG_ID_LENGTH = 13;
    private static final int MAX_AMOUNT_SCALE = 2;
    private static final int MAX_REFERENCE_ID_LENGTH = 255;
    private static final String BASIC_PREFIX = "Basic ";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final Set<String> SUPPORTED_CURRENCIES =
        Collections.unmodifiableSet(
            new HashSet<>(
                Arrays.asList(
                    "AUD", "BRL", "CAD", "CNY", "CZK", "DKK", "EUR", "HKD",
                    "HUF", "ILS", "JPY", "MYR", "MXN", "TWD", "NZD", "NOK",
                    "PHP", "PLN", "GBP", "SGD", "SEK", "CHF", "THB", "USD"
                )
            )
        );
    private static final Set<String> ZERO_DECIMAL_CURRENCIES =
        Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("HUF", "JPY", "TWD"))
        );

    public PaymentSandboxMerchantModel validateBasicAuthorization(
        String authorization
    ) {
        if (authorization != null && authorization.startsWith(BASIC_PREFIX)) {
            try {
                String[] parts = new String(
                    Base64.getDecoder().decode(
                        authorization.substring(BASIC_PREFIX.length()).trim()
                    ),
                    StandardCharsets.UTF_8
                ).split(":", 2);
                PaymentSandboxMerchantModel merchant = merchantService
                    .getMerchantByClientKey(PAYPAL.toString(), parts[0]);
                if (merchant != null
                    && merchant.isActivated()
                    && PaymentSandboxSignatures.isEqual(
                        merchant.getSecretKey(),
                        parts[1]
                    )
                ) {
                    return merchant;
                }
            } catch (IllegalArgumentException
                | ArrayIndexOutOfBoundsException e
            ) {
                throw newInvalidClientException();
            }
        }
        throw newInvalidClientException();
    }

    public PaymentSandboxMerchantModel validateBearerAuthorization(
        String authorization
    ) {
        PaymentSandboxMerchantModel merchant = authorization != null
            && authorization.startsWith(BEARER_PREFIX)
            ? tokenService.getMerchant(
                authorization.substring(BEARER_PREFIX.length()).trim()
            )
            : null;
        if (merchant == null) {
            throw newException(
                StatusCodes.UNAUTHORIZED,
                "AUTHENTICATION_FAILURE",
                "INVALID_TOKEN",
                "Authentication failed due to invalid access token."
            );
        }
        return merchant;
    }

    public PaymentSandboxTransactionModel validateOrder(
        PaymentSandboxMerchantModel merchant,
        String orderId
    ) {
        PaymentSandboxTransactionModel transaction = transactionService
            .getTransactionByCode(PAYPAL.toString(), orderId);
        if (transaction == null
            || transaction.getMerchantId() != merchant.getId()
        ) {
            throw newNotFoundException();
        }
        return transaction;
    }

    public PaymentSandboxTransactionModel validateCapture(
        PaymentSandboxMerchantModel merchant,
        String captureId
    ) {
        PaymentSandboxTransactionModel transaction = transactionService
            .getTransactionByExternalId(merchant.getId(), captureId);
        if (transaction == null) {
            throw newNotFoundException();
        }
        return transaction;
    }

    public PaymentSandboxTransactionModel validateCheckoutOrder(
        String orderId
    ) {
        PaymentSandboxTransactionModel transaction = orderId == null
            ? null
            : transactionService.getTransactionByCode(
                PAYPAL.toString(),
                orderId
            );
        if (transaction == null) {
            throw new HttpNotFoundException(singletonMap("order", "notFound"));
        }
        return transaction;
    }

    public Map<String, Object> validateCreateOrderRequest(
        Map<String, Object> request
    ) {
        Object purchaseUnits = request == null
            ? null
            : request.get("purchase_units");
        if (request == null || !"CAPTURE".equals(request.get("intent"))) {
            throw newInvalidRequestException(
                "INVALID_PARAMETER_VALUE",
                "The sandbox supports the CAPTURE intent only."
            );
        }
        if (!(purchaseUnits instanceof List)
            || ((List<?>) purchaseUnits).size() != 1
            || !(((List<?>) purchaseUnits).get(0) instanceof Map)
        ) {
            throw newInvalidRequestException(
                "MISSING_REQUIRED_PARAMETER",
                "The sandbox requires exactly one purchase unit."
            );
        }
        Map<String, Object> purchaseUnit = toMap(
            ((List<?>) purchaseUnits).get(0)
        );
        validateAmount(toMap(purchaseUnit.get("amount")));
        Object referenceId = purchaseUnit.get("reference_id");
        if (referenceId != null
            && referenceId.toString().length() > MAX_REFERENCE_ID_LENGTH
        ) {
            throw newInvalidRequestException(
                "INVALID_STRING_MAX_LENGTH",
                "The reference_id is too long."
            );
        }
        return purchaseUnit;
    }

    public BigDecimal validateRefundAmount(
        PaymentSandboxTransactionModel transaction,
        Map<String, Object> request
    ) {
        Map<String, Object> amount = request == null
            ? Collections.emptyMap()
            : toMap(request.get("amount"));
        if (amount.isEmpty()) {
            return transaction.getAmount();
        }
        BigDecimal value = validateAmount(amount);
        if (value.compareTo(transaction.getAmount()) > 0
            || !transaction.getCurrencyCode().equals(
                amount.get("currency_code")
            )
        ) {
            throw newUnprocessableException(
                "REFUND_AMOUNT_EXCEEDED",
                "The refund amount must be less than or equal to the capture amount."
            );
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> toMap(Object value) {
        return value instanceof Map
            ? (Map<String, Object>) value
            : Collections.emptyMap();
    }

    public PaymentSandboxResponseException newUnprocessableException(
        String issue,
        String description
    ) {
        return newException(
            UNPROCESSABLE_ENTITY,
            "UNPROCESSABLE_ENTITY",
            issue,
            description
        );
    }

    private BigDecimal validateAmount(Map<String, Object> amount) {
        String currency = String.valueOf(amount.get("currency_code"));
        BigDecimal value;
        try {
            value = new BigDecimal(String.valueOf(amount.get("value")));
        } catch (NumberFormatException e) {
            throw newInvalidRequestException(
                "MISSING_REQUIRED_PARAMETER",
                "The amount value is required."
            );
        }
        if (!SUPPORTED_CURRENCIES.contains(currency)) {
            throw newUnprocessableException(
                "CURRENCY_NOT_SUPPORTED",
                "Currency code is not supported."
            );
        }
        if (value.signum() <= 0) {
            throw newUnprocessableException(
                "CANNOT_BE_ZERO_OR_NEGATIVE",
                "Must be greater than zero."
            );
        }
        int maxScale = ZERO_DECIMAL_CURRENCIES.contains(currency)
            ? 0
            : MAX_AMOUNT_SCALE;
        if (value.stripTrailingZeros().scale() > maxScale) {
            throw newUnprocessableException(
                "DECIMAL_PRECISION",
                "The value has too many decimal places for this currency."
            );
        }
        return value;
    }

    private PaymentSandboxResponseException newInvalidClientException() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "invalid_client");
        body.put("error_description", "Client Authentication failed");
        return new PaymentSandboxResponseException(
            StatusCodes.UNAUTHORIZED,
            body
        );
    }

    private PaymentSandboxResponseException newInvalidRequestException(
        String issue,
        String description
    ) {
        return newException(
            StatusCodes.BAD_REQUEST,
            "INVALID_REQUEST",
            issue,
            description
        );
    }

    private PaymentSandboxResponseException newNotFoundException() {
        return newException(
            StatusCodes.NOT_FOUND,
            "RESOURCE_NOT_FOUND",
            "INVALID_RESOURCE_ID",
            "Specified resource ID does not exist."
        );
    }

    private PaymentSandboxResponseException newException(
        int statusCode,
        String name,
        String issue,
        String description
    ) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("issue", issue);
        details.put("description", description);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("message", description);
        body.put(
            "debug_id",
            PaymentSandboxCodes.randomUpperCaseCode(DEBUG_ID_LENGTH)
                .toLowerCase()
        );
        body.put("details", singletonList(details));
        return new PaymentSandboxResponseException(statusCode, body);
    }
}
