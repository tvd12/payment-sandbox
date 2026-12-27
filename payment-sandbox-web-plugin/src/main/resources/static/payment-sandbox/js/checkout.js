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
    var match = window.location.pathname.match(/\/checkout\/(sepay|pay2s|payfs)/i);
    var qrContent = window.qrCodeContent;
    if (!match || !qrContent) {
        return;
    }
    var serviceCode = match[1].toUpperCase();
    var script = document.createElement('script');
    script.src = '/payment-sandbox/js/viet-qr.js';
    script.onload = function() {
        var transfer = vietQr.parse(qrContent);
        var url = '/payment-sandbox/api/v1/bank-accounts/check?serviceCode=' + serviceCode
            + '&accountNumber=' + encodeURIComponent(transfer.accountNumber);
        fetch(url).then(function(response) {
            if (!response.ok) {
                return;
            }
            var lang = document.documentElement.lang || 'vi';
            var link = document.createElement('a');
            link.href = '/payment-sandbox/bank-transfer?serviceCode=' + serviceCode
                + '&qr=' + encodeURIComponent(qrContent)
                + '&lang=' + encodeURIComponent(lang);
            link.target = '_blank';
            link.textContent = lang === 'vi'
                ? 'Thanh toán thử (Sandbox)'
                : 'Test payment (Sandbox)';
            link.style.cssText = 'position:fixed;inset-block-end:24px;inset-inline-start:24px;z-index:1050;'
                + 'background:#f59e0b;color:#1f2937;font-weight:700;padding:12px 20px;'
                + 'border-radius:999px;text-decoration:none;box-shadow:0 6px 20px rgba(0,0,0,.25)';
            document.body.appendChild(link);
        });
    };
    document.body.appendChild(script);
})();
