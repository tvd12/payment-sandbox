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

vnpay.apiUrl = '/payment-sandbox/api/v1/vnpay/transactions/' + document.body.dataset.token;
vnpay.expiredAt = Number(document.body.dataset.createdAt) + 15 * 60 * 1000;
vnpay.international = false;
vnpay.finished = false;

vnpay.showStep = function(step) {
    paymentSandbox.clearErrors();
    document.querySelectorAll('[data-step]').forEach(function(element) {
        element.hidden = element.dataset.step !== step;
    });
    if (step === 'qr') {
        vnpay.renderQrCode();
    }
};

vnpay.renderQrCode = function() {
    var element = paymentSandbox.byId('qrCode');
    if (element.childNodes.length > 0 || !window.QRCode) {
        return;
    }
    new QRCode(element, {
        text: window.location.href,
        width: 190,
        height: 190,
        correctLevel: QRCode.CorrectLevel.L
    });
};

vnpay.chooseCard = function(international) {
    vnpay.international = international;
    paymentSandbox.byId('cardTitle').textContent = international
        ? vnpay.messages.internationalCard
        : vnpay.messages.domesticCard;
    paymentSandbox.byId('cardDateLabel').textContent = international
        ? vnpay.messages.expirationDate
        : vnpay.messages.issueDate;
    vnpay.showStep('card');
};

vnpay.fillTestCard = function() {
    paymentSandbox.byId('cardNumber').value = vnpay.international
        ? '4456530000001005'
        : '9704198526191432198';
    paymentSandbox.byId('cardHolder').value = 'NGUYEN VAN A';
    paymentSandbox.byId('cardDate').value = vnpay.international ? '12/30' : '07/15';
};

vnpay.getCard = function() {
    return {
        cardNumber: paymentSandbox.byId('cardNumber').value.replace(/\s/g, ''),
        cardDate: paymentSandbox.byId('cardDate').value.trim()
    };
};

vnpay.redirect = function(response) {
    vnpay.finished = true;
    window.location = response.redirectUrl;
};

vnpay.cancel = function(expired) {
    if (!expired && !window.confirm(vnpay.messages.cancel)) {
        return;
    }
    vnpay.finished = expired;
    paymentSandbox.request('POST', vnpay.apiUrl + '/cancel?expired=' + expired, {})
        .then(vnpay.redirect)
        .catch(paymentSandbox.showErrors);
};

paymentSandbox.byId('qrButton').addEventListener('click', function() {
    paymentSandbox.withBusyButton(
        this,
        paymentSandbox.request('POST', vnpay.apiUrl + '/pay', {qrCode: true}).then(vnpay.redirect)
    );
});

paymentSandbox.byId('cardForm').addEventListener('submit', function(event) {
    event.preventDefault();
    paymentSandbox.clearErrors();
    paymentSandbox.withBusyButton(
        paymentSandbox.byId('cardButton'),
        paymentSandbox.request('POST', vnpay.apiUrl + '/verify-card', vnpay.getCard()).then(function() {
            vnpay.showStep('otp');
        })
    );
});

paymentSandbox.byId('otpForm').addEventListener('submit', function(event) {
    event.preventDefault();
    paymentSandbox.clearErrors();
    var data = vnpay.getCard();
    data.otp = paymentSandbox.byId('otp').value.trim();
    paymentSandbox.withBusyButton(
        paymentSandbox.byId('otpButton'),
        paymentSandbox.request('POST', vnpay.apiUrl + '/pay', data).then(vnpay.redirect)
    );
});

vnpay.updateCountdown = function() {
    if (vnpay.finished) {
        return;
    }
    var seconds = Math.max(0, Math.floor((vnpay.expiredAt - Date.now()) / 1000));
    paymentSandbox.byId('countdown').textContent =
        String(Math.floor(seconds / 60)).padStart(2, '0') + ':' + String(seconds % 60).padStart(2, '0');
    if (seconds === 0) {
        vnpay.cancel(true);
    }
};

vnpay.updateCountdown();
setInterval(vnpay.updateCountdown, 1000);
