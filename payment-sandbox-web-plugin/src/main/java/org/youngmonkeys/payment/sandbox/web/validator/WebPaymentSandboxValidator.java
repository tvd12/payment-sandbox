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
import com.tvd12.ezyhttp.core.exception.HttpBadRequestException;
import com.tvd12.ezyhttp.core.exception.HttpNotFoundException;
import com.tvd12.ezyhttp.server.core.request.RequestArguments;
import lombok.AllArgsConstructor;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxPasswords;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxUrls;
import org.youngmonkeys.payment.sandbox.web.constant.WebPaymentSandboxBankTransferScenario;
import org.youngmonkeys.payment.sandbox.web.exception.PaymentSandboxResponseException;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxBankTransferRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxLoginRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxRegisterRequest;
import org.youngmonkeys.payment.sandbox.web.request.WebPaymentSandboxSaveSettingsRequest;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxMerchantService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSessionService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxSettingService;
import org.youngmonkeys.payment.sandbox.web.service.WebPaymentSandboxTransactionService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static com.tvd12.ezyfox.io.EzyStrings.isNotBlank;
import static java.util.Collections.singletonMap;

@EzySingleton
@AllArgsConstructor
public class WebPaymentSandboxValidator {

    private final WebPaymentSandboxMerchantService merchantService;
    private final WebPaymentSandboxSessionService sessionService;
    private final WebPaymentSandboxSettingService settingService;
    private final WebPaymentSandboxTransactionService transactionService;

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_URL_LENGTH = 1000;
    private static final int MAX_CONTENT_LENGTH = 500;
    private static final int MAX_AMOUNT_SCALE = 2;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999");
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";

    public PaymentSandboxServiceCode validateServiceCode(String code) {
        PaymentSandboxServiceCode serviceCode =
            PaymentSandboxServiceCode.of(code);
        if (serviceCode == null) {
            throw new HttpNotFoundException(
                singletonMap("paymentService", "notFound")
            );
        }
        return serviceCode;
    }

    public PaymentSandboxServiceCode validateBankTransferServiceCode(
        String code
    ) {
        PaymentSandboxServiceCode serviceCode = validateServiceCode(code);
        if (!serviceCode.isBankTransferService()) {
            throw new HttpNotFoundException(
                singletonMap("paymentService", "notFound")
            );
        }
        return serviceCode;
    }

    public PaymentSandboxMerchantModel validateSession(
        RequestArguments arguments,
        PaymentSandboxServiceCode serviceCode
    ) {
        PaymentSandboxMerchantModel merchant = sessionService.getMerchant(
            arguments,
            serviceCode
        );
        if (merchant == null) {
            throw new PaymentSandboxResponseException(
                StatusCodes.UNAUTHORIZED,
                singletonMap("session", "expired")
            );
        }
        return merchant;
    }

    private PaymentSandboxTransactionModel validateMerchantTransaction(
        PaymentSandboxMerchantModel merchant,
        long transactionId
    ) {
        PaymentSandboxTransactionModel transaction = transactionService
            .getTransactionById(transactionId);
        if (transaction == null
            || transaction.getMerchantId() != merchant.getId()
        ) {
            throw new HttpNotFoundException(
                singletonMap("transaction", "notFound")
            );
        }
        return transaction;
    }

    public PaymentSandboxTransactionModel validateResendWebhookTransaction(
        PaymentSandboxMerchantModel merchant,
        long transactionId
    ) {
        PaymentSandboxTransactionModel transaction =
            validateMerchantTransaction(merchant, transactionId);
        PaymentSandboxServiceCode serviceCode = merchant.getServiceCodeEnum();
        if (serviceCode == PaymentSandboxServiceCode.PAYPAL
            || transaction.hasStatus(PaymentSandboxTransactionStatus.CREATED)
            || serviceCode.isBankTransferService()
            && !transaction.hasStatus(PaymentSandboxTransactionStatus.COMPLETED)
        ) {
            throw new HttpBadRequestException(
                singletonMap("transaction", "invalid")
            );
        }
        if (isBlank(merchant.getWebhookUrl())) {
            throw new HttpBadRequestException(
                singletonMap("webhookUrl", "required")
            );
        }
        return transaction;
    }

    public void validateRegisterRequest(
        PaymentSandboxServiceCode serviceCode,
        WebPaymentSandboxRegisterRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        validateText("displayName", request.getDisplayName(), true, errors);
        String email = request.getEmail();
        validateText("email", email, true, errors);
        if (!errors.containsKey("email")) {
            if (!email.trim().matches(EMAIL_PATTERN)) {
                errors.put("email", "invalid");
            } else if (merchantService.getMerchantByUsername(
                serviceCode.toString(),
                email.trim().toLowerCase()
            ) != null) {
                errors.put("email", "duplicated");
            }
        }
        String password = request.getPassword();
        if (isBlank(password)) {
            errors.put("password", "required");
        } else if (password.length() < MIN_PASSWORD_LENGTH
            || password.length() > MAX_PASSWORD_LENGTH
        ) {
            errors.put("password", "invalid");
        }
        throwIfHasErrors(errors);
    }

    public PaymentSandboxMerchantModel validateLoginRequest(
        PaymentSandboxServiceCode serviceCode,
        WebPaymentSandboxLoginRequest request
    ) {
        String username = request.getUsername();
        String password = request.getPassword();
        PaymentSandboxMerchantModel merchant = isBlank(username)
            ? null
            : merchantService.getMerchantByUsername(
                serviceCode.toString(),
                username.trim().toLowerCase()
            );
        if (merchant == null
            || !merchant.isActivated()
            || isBlank(password)
            || password.length() > MAX_PASSWORD_LENGTH
            || !PaymentSandboxPasswords.matches(
                password,
                merchant.getHashedPassword()
            )
        ) {
            throw new HttpBadRequestException(
                singletonMap("account", "incorrect")
            );
        }
        return merchant;
    }

    public void validateSaveSettingsRequest(
        PaymentSandboxMerchantModel merchant,
        WebPaymentSandboxSaveSettingsRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        String webhookUrl = request.getWebhookUrl();
        if (isNotBlank(webhookUrl)
            && (webhookUrl.length() > MAX_URL_LENGTH
            || !PaymentSandboxUrls.isAllowedWebhookUrl(
                webhookUrl,
                settingService.getWebUrl()
            ))
        ) {
            errors.put("webhookUrl", "invalid");
        }
        validateText("bankCode", request.getBankCode(), false, errors);
        validateText("accountName", request.getAccountName(), false, errors);
        String accountNumber = request.getAccountNumber();
        if (isNotBlank(accountNumber)) {
            if (!accountNumber.trim().matches("[A-Za-z0-9]{4,30}")) {
                errors.put("accountNumber", "invalid");
            } else {
                PaymentSandboxMerchantModel existed = merchantService
                    .getMerchantByAccountNumber(
                        merchant.getServiceCode(),
                        accountNumber.trim()
                    );
                if (existed != null && existed.getId() != merchant.getId()) {
                    errors.put("accountNumber", "duplicated");
                }
            }
        }
        throwIfHasErrors(errors);
    }

    public void validateBankTransferRequest(
        WebPaymentSandboxBankTransferRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        BigDecimal amount = request.getAmount();
        if (amount == null) {
            errors.put("amount", "required");
        } else if (amount.compareTo(BigDecimal.ZERO) <= 0
            || amount.compareTo(MAX_AMOUNT) > 0
            || amount.stripTrailingZeros().scale() > MAX_AMOUNT_SCALE
        ) {
            errors.put("amount", "invalid");
        }
        String content = request.getContent();
        if (isBlank(content)) {
            errors.put("content", "required");
        } else if (content.length() > MAX_CONTENT_LENGTH) {
            errors.put("content", "invalid");
        }
        if (!isBlank(request.getScenario())
            && WebPaymentSandboxBankTransferScenario
                .of(request.getScenario()) == null
        ) {
            errors.put("scenario", "invalid");
        }
        validateText("bankCode", request.getBankCode(), false, errors);
        validateText("accountNumber", request.getAccountNumber(), false, errors);
        throwIfHasErrors(errors);
    }

    public PaymentSandboxMerchantModel validateAccountNumber(
        PaymentSandboxServiceCode serviceCode,
        String accountNumber
    ) {
        PaymentSandboxMerchantModel merchant = findMerchantByAccountNumber(
            serviceCode,
            accountNumber
        );
        if (merchant == null) {
            throw new HttpNotFoundException(
                singletonMap("accountNumber", "notFound")
            );
        }
        return merchant;
    }

    private PaymentSandboxMerchantModel findMerchantByAccountNumber(
        PaymentSandboxServiceCode serviceCode,
        String accountNumber
    ) {
        PaymentSandboxMerchantModel merchant = merchantService
            .getMerchantByAccountNumber(
                serviceCode.toString(),
                accountNumber == null ? null : accountNumber.trim()
            );
        return merchant == null && settingService.isConnected(serviceCode)
            ? merchantService.getDefaultMerchant(serviceCode)
            : merchant;
    }

    private void validateText(
        String field,
        String value,
        boolean required,
        Map<String, String> errors
    ) {
        if (isBlank(value)) {
            if (required) {
                errors.put(field, "required");
            }
        } else if (value.trim().length() > MAX_NAME_LENGTH) {
            errors.put(field, "invalid");
        }
    }

    private void throwIfHasErrors(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new HttpBadRequestException(errors);
        }
    }
}
