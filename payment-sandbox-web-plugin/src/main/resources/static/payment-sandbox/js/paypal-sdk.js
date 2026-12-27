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
    var script = document.currentScript;
    var baseUrl = new URL(script ? script.src : window.location.href).origin;

    var newButton = function(text, background, color) {
        var button = document.createElement('button');
        button.type = 'button';
        button.textContent = text;
        button.style.cssText = 'display:block;width:100%;height:45px;border:0;border-radius:4px;'
            + 'margin-block-end:12px;font:italic 800 19px Arial,sans-serif;cursor:pointer;'
            + 'background:' + background + ';color:' + color;
        return button;
    };

    var openCheckout = function(options) {
        var popup = window.open('', 'paypalSandbox', 'width=480,height=720');
        if (!popup) {
            if (options.onError) {
                options.onError(new Error('popup was blocked'));
            }
            return;
        }
        var orderId = null;
        var finished = false;
        var timer = null;
        var finish = function(callback, data) {
            if (finished) {
                return;
            }
            finished = true;
            clearInterval(timer);
            window.removeEventListener('message', onMessage);
            if (!popup.closed) {
                popup.close();
            }
            if (callback) {
                callback(data, {});
            }
        };
        var onMessage = function(event) {
            var data = event.data || {};
            if (event.origin !== baseUrl
                || data.source !== 'paypal-sandbox'
                || data.orderID !== orderId
            ) {
                return;
            }
            finish(
                data.approved ? options.onApprove : options.onCancel,
                {orderID: orderId, payerID: data.payerID}
            );
        };
        window.addEventListener('message', onMessage);
        timer = setInterval(function() {
            if (popup.closed) {
                finish(options.onCancel, {orderID: orderId});
            }
        }, 600);
        Promise.resolve()
            .then(function() {
                return options.createOrder({}, {});
            })
            .then(function(id) {
                if (!id) {
                    throw new Error('createOrder must return an order id');
                }
                orderId = id;
                popup.location = baseUrl + '/payment-sandbox/paypal/checkoutnow?token='
                    + encodeURIComponent(id)
                    + '&lang=' + encodeURIComponent(document.documentElement.lang || 'en');
            })
            .catch(function(error) {
                finish(options.onError, error);
            });
    };

    window.paypal = {
        Buttons: function(options) {
            return {
                isEligible: function() {
                    return true;
                },
                render: function(target) {
                    var container = typeof target === 'string'
                        ? document.querySelector(target)
                        : target;
                    var payButton = newButton('PayPal', '#ffc439', '#003087');
                    var note = document.createElement('div');
                    payButton.addEventListener('click', function() {
                        openCheckout(options);
                    });
                    note.textContent = 'SANDBOX';
                    note.style.cssText = 'text-align:center;font:700 11px Arial,sans-serif;color:#7a5200';
                    container.replaceChildren(payButton, note);
                    return Promise.resolve();
                }
            };
        }
    };
})();
