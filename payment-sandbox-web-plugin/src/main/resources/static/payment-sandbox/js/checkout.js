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

(function() {
    var DEBT_PAYMENT_QR_CODE_URI = '/api/v1/shipping-requests/debt-payment-qr-code';
    var BANK_TRANSFER_SERVICE_CODES = ['PAYFS', 'PAY2S', 'SEPAY'];
    var lang = document.documentElement.lang || 'vi';

    var withVietQr = function(callback) {
        if (window.vietQr) {
            callback();
            return;
        }
        var script = document.createElement('script');
        script.src = '/payment-sandbox/js/viet-qr.js';
        script.onload = callback;
        document.body.appendChild(script);
    };

    var checkAccountNumber = function(serviceCode, qrContent) {
        var transfer = window.vietQr.parse(qrContent);
        return fetch(
            '/payment-sandbox/api/v1/bank-accounts/check?serviceCode=' + serviceCode
                + '&accountNumber=' + encodeURIComponent(transfer.accountNumber)
        ).then(function(response) {
            return response.ok;
        });
    };

    var newTestPaymentLink = function(serviceCode, qrContent, suffix) {
        var link = document.createElement('a');
        link.href = '/payment-sandbox/bank-transfer?serviceCode=' + serviceCode
            + '&qr=' + encodeURIComponent(qrContent)
            + '&lang=' + encodeURIComponent(lang);
        link.target = '_blank';
        link.textContent = (lang === 'vi'
            ? 'Thanh toán thử (Sandbox)'
            : 'Test payment (Sandbox)') + (suffix || '');
        link.style.cssText = 'background:#f59e0b;color:#1f2937;font-weight:700;'
            + 'border-radius:999px;text-decoration:none;';
        return link;
    };

    var showCheckoutLink = function(serviceCode, qrContent) {
        checkAccountNumber(serviceCode, qrContent).then(function(supported) {
            if (!supported) {
                return;
            }
            var link = newTestPaymentLink(serviceCode, qrContent);
            link.style.cssText += 'position:fixed;inset-block-end:24px;inset-inline-start:24px;'
                + 'z-index:1050;padding:12px 20px;box-shadow:0 6px 20px rgba(0,0,0,.25);';
            document.body.appendChild(link);
        });
    };

    var showDebtPaymentLinks = function(modalBody, qrContent) {
        var oldContainer = document.getElementById('payment-sandbox-debt-links');
        if (oldContainer) {
            oldContainer.remove();
        }
        var container = document.createElement('div');
        container.id = 'payment-sandbox-debt-links';
        container.style.cssText = 'display:grid;gap:8px;margin-block-start:16px;text-align:center;';
        modalBody.appendChild(container);
        Promise.all(BANK_TRANSFER_SERVICE_CODES.map(function(serviceCode) {
            return checkAccountNumber(serviceCode, qrContent);
        })).then(function(supports) {
            BANK_TRANSFER_SERVICE_CODES.forEach(function(serviceCode, index) {
                if (supports[index]) {
                    var link = newTestPaymentLink(serviceCode, qrContent, ' - ' + serviceCode);
                    link.style.padding = '9px 16px';
                    container.appendChild(link);
                }
            });
        });
    };

    var match = window.location.pathname.match(/\/checkout\/(sepay|pay2s|payfs)/i);
    var checkoutQrContent = window.qrCodeContent;
    if (match && checkoutQrContent) {
        withVietQr(function() {
            showCheckoutLink(match[1].toUpperCase(), checkoutQrContent);
        });
    }

    var debtModalBody = document.querySelector('#debt-payment-qr-modal .modal-body');
    if (debtModalBody && window.jQuery) {
        window.jQuery(document).ajaxSuccess(function(event, xhr, settings, data) {
            if (settings.url.split('?')[0] === DEBT_PAYMENT_QR_CODE_URI && data && data.qrCode) {
                withVietQr(function() {
                    showDebtPaymentLinks(debtModalBody, data.qrCode);
                });
            }
        });
    }
})();
