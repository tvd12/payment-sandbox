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

var paymentSandbox = {messages: {}};

paymentSandbox.getMessage = function(key) {
    return paymentSandbox.messages[key] || paymentSandbox.messages.error || key;
};

paymentSandbox.byId = function(id) {
    return document.getElementById(id);
};

paymentSandbox.newElement = function(tag, className, text) {
    var element = document.createElement(tag);
    if (className) {
        element.className = className;
    }
    if (text !== undefined && text !== null) {
        element.textContent = String(text);
    }
    return element;
};

paymentSandbox.toast = function(message) {
    var element = paymentSandbox.newElement('div', 'toast', message);
    element.setAttribute('role', 'status');
    document.body.appendChild(element);
    setTimeout(function() {
        element.remove();
    }, 2600);
};

paymentSandbox.request = function(method, url, body) {
    var options = {method: method, credentials: 'same-origin', headers: {}};
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    return fetch(url, options).then(function(response) {
        return response.text().then(function(text) {
            var data = null;
            try {
                data = text ? JSON.parse(text) : null;
            } catch (e) {
                data = null;
            }
            if (!response.ok) {
                var error = new Error('request failed: ' + response.status);
                error.status = response.status;
                error.data = data || {};
                throw error;
            }
            return data;
        });
    });
};

paymentSandbox.showErrors = function(error) {
    var data = error && error.data ? error.data : {};
    var shown = false;
    document.querySelectorAll('[data-error]').forEach(function(element) {
        var code = data[element.dataset.error];
        element.textContent = code ? paymentSandbox.getMessage(code) : '';
        shown = shown || !!code;
    });
    if (!shown && error) {
        var codes = Object.keys(data).map(function(key) {
            return data[key];
        });
        paymentSandbox.toast(paymentSandbox.getMessage(codes[0] || 'error'));
    }
};

paymentSandbox.clearErrors = function() {
    paymentSandbox.showErrors(null);
};

paymentSandbox.formToObject = function(form) {
    var object = {};
    new FormData(form).forEach(function(value, key) {
        object[key] = value;
    });
    return object;
};

paymentSandbox.withBusyButton = function(button, promise) {
    button.disabled = true;
    return promise.catch(paymentSandbox.showErrors).then(function() {
        button.disabled = false;
    });
};

paymentSandbox.copy = function(text) {
    var onCopied = function() {
        paymentSandbox.toast(paymentSandbox.getMessage('copied'));
    };
    if (navigator.clipboard) {
        navigator.clipboard.writeText(text).then(onCopied);
        return;
    }
    var input = document.createElement('textarea');
    input.value = text;
    document.body.appendChild(input);
    input.select();
    document.execCommand('copy');
    input.remove();
    onCopied();
};

paymentSandbox.changeLanguage = function(lang) {
    var url = new URL(window.location.href);
    url.searchParams.set('lang', lang);
    window.location = url.toString();
};

paymentSandbox.withLanguage = function(url) {
    return url + (url.indexOf('?') >= 0 ? '&' : '?')
        + 'lang=' + encodeURIComponent(document.documentElement.lang || 'vi');
};

document.addEventListener('DOMContentLoaded', function() {
    var lang = document.documentElement.lang;
    document.querySelectorAll('.lang-switch [data-lang]').forEach(function(element) {
        element.classList.toggle('active', element.dataset.lang === lang);
    });
});
