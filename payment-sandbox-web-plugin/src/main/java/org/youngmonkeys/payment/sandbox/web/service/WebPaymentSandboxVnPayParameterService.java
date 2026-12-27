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

import com.tvd12.ezyfox.io.EzyDates;
import com.tvd12.ezyhttp.server.core.annotation.Service;
import lombok.AllArgsConstructor;
import org.youngmonkeys.ezyplatform.time.ClockProxy;
import org.youngmonkeys.payment.sandbox.entity.PaymentSandboxTransactionStatus;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxMerchantModel;
import org.youngmonkeys.payment.sandbox.model.PaymentSandboxTransactionModel;
import org.youngmonkeys.payment.sandbox.util.PaymentSandboxSignatures;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.youngmonkeys.ezyplatform.util.Numbers.toNoTrailingZerosString;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_DATE_TIME_PATTERN;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_TRANSACTION_STATUS_FAILED;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.VNPAY_TRANSACTION_STATUS_SUCCESS;

@Service
@AllArgsConstructor
public class WebPaymentSandboxVnPayParameterService {

    private final ClockProxy clock;

    private static final BigDecimal AMOUNT_MULTIPLIER = BigDecimal.valueOf(100);

    public String toSignedUrl(
        String url,
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) throws Exception {
        String query = PaymentSandboxSignatures.toSignedVnPayQuery(
            toReturnParameters(merchant, transaction),
            merchant.getSecretKey()
        );
        return url + (url.contains("?") ? "&" : "?") + query;
    }

    public String toVnPayAmount(BigDecimal amount) {
        return toNoTrailingZerosString(amount.multiply(AMOUNT_MULTIPLIER));
    }

    public BigDecimal fromVnPayAmount(String amount) {
        return new BigDecimal(amount).divide(AMOUNT_MULTIPLIER);
    }

    public String getPayDate(PaymentSandboxTransactionModel transaction) {
        long time = transaction.getPaidAt() > 0
            ? transaction.getPaidAt()
            : transaction.getCreatedAt();
        return EzyDates.format(
            clock.toLocalDateTime(time),
            VNPAY_DATE_TIME_PATTERN
        );
    }

    private Map<String, String> toReturnParameters(
        PaymentSandboxMerchantModel merchant,
        PaymentSandboxTransactionModel transaction
    ) {
        boolean success = transaction.getExternalId() != null
            && !transaction.hasStatus(PaymentSandboxTransactionStatus.FAILED);
        Map<String, String> parameters = new HashMap<>();
        parameters.put("vnp_TmnCode", merchant.getClientKey());
        parameters.put("vnp_TxnRef", transaction.getOrderCode());
        parameters.put("vnp_Amount", toVnPayAmount(transaction.getAmount()));
        parameters.put("vnp_OrderInfo", transaction.getContent());
        parameters.put("vnp_BankCode", transaction.getBankCode());
        parameters.put(
            "vnp_CardType",
            "VISA".equals(transaction.getBankCode()) ? "VISA" : "ATM"
        );
        parameters.put("vnp_PayDate", getPayDate(transaction));
        parameters.put("vnp_ResponseCode", transaction.getReferenceCode());
        parameters.put(
            "vnp_TransactionStatus",
            success
                ? VNPAY_TRANSACTION_STATUS_SUCCESS
                : VNPAY_TRANSACTION_STATUS_FAILED
        );
        parameters.put(
            "vnp_TransactionNo",
            success ? transaction.getExternalId() : "0"
        );
        if (success) {
            parameters.put(
                "vnp_BankTranNo",
                "VNP" + transaction.getExternalId()
            );
        }
        return parameters;
    }
}
