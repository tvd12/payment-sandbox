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

dashboard.apiUrl = '/payment-sandbox/api/v1/portal/' + document.body.dataset.service;
dashboard.lastTransactionId = 0;
dashboard.secretKeyShown = false;

dashboard.request = function(method, path, body) {
    return paymentSandbox.request(method, dashboard.apiUrl + path, body)
        .catch(function(error) {
            if (error.status === 401) {
                window.location.reload();
            }
            throw error;
        });
};

dashboard.showTab = function() {
    var tab = window.location.hash.substring(1);
    if (!document.querySelector('[data-panel="' + CSS.escape(tab) + '"]')) {
        tab = 'overview';
    }
    document.querySelectorAll('[data-panel]').forEach(function(element) {
        element.hidden = element.dataset.panel !== tab;
    });
    document.querySelectorAll('[data-tab]').forEach(function(element) {
        element.classList.toggle('active', element.dataset.tab === tab);
    });
    if (tab === 'transactions') {
        dashboard.loadTransactions(true);
    }
};

dashboard.logout = function() {
    dashboard.request('POST', '/logout', {}).then(function() {
        window.location.reload();
    }).catch(paymentSandbox.showErrors);
};

dashboard.copyText = function(id) {
    paymentSandbox.copy(paymentSandbox.byId(id).textContent.trim());
};

dashboard.renderSecretKey = function() {
    paymentSandbox.byId('secretKey').textContent = dashboard.secretKeyShown
        ? dashboard.secretKey
        : '•'.repeat(16);
};

dashboard.toggleSecretKey = function() {
    dashboard.secretKeyShown = !dashboard.secretKeyShown;
    dashboard.renderSecretKey();
};

dashboard.regenerateSecretKey = function() {
    if (!window.confirm(dashboard.messages.regenerate)) {
        return;
    }
    dashboard.request('POST', '/secret-key', {}).then(function(merchant) {
        dashboard.secretKey = merchant.secretKey;
        dashboard.secretKeyShown = true;
        dashboard.renderSecretKey();
    }).catch(paymentSandbox.showErrors);
};

dashboard.newBadge = function(status) {
    var type = '';
    if (status === 'COMPLETED' || status === 'SUCCESS') {
        type = ' badge-success';
    } else if (status === 'FAILED' || status === 'CANCELLED' || status === 'EXPIRED') {
        type = ' badge-danger';
    } else if (status === 'CREATED' || status === 'APPROVED') {
        type = ' badge-warning';
    }
    return paymentSandbox.newElement(
        'span',
        'badge' + type,
        dashboard.messages.statuses[status] || status
    );
};

dashboard.appendDetail = function(parent, label, value) {
    if (value) {
        parent.appendChild(paymentSandbox.newElement('strong', '', label));
        parent.appendChild(paymentSandbox.newElement('pre', '', value));
    }
};

dashboard.newTransactionRows = function(transaction) {
    var row = document.createElement('tr');
    var detailRow = paymentSandbox.newElement('tr', 'detail');
    var newCell = function(value, className) {
        var cell = paymentSandbox.newElement('td', className || 'value', value);
        row.appendChild(cell);
        return cell;
    };
    newCell(transaction.id);
    newCell(new Date(transaction.createdAt).toLocaleString(document.documentElement.lang || 'vi'));
    newCell(transaction.formattedAmount + ' ' + transaction.currencyCode, 'amount');
    newCell(transaction.content);
    newCell('').appendChild(dashboard.newBadge(transaction.status));
    var webhookCell = newCell('');
    if (document.body.dataset.service !== 'paypal') {
        webhookCell.appendChild(dashboard.newBadge(transaction.webhookStatus));
    }
    var button = paymentSandbox.newElement(
        'button',
        'button button-small button-outline',
        dashboard.messages.details
    );
    button.type = 'button';
    button.addEventListener('click', function() {
        detailRow.hidden = !detailRow.hidden;
    });
    newCell('').appendChild(button);

    detailRow.hidden = true;
    var detail = document.createElement('td');
    detail.colSpan = 7;
    detailRow.appendChild(detail);
    dashboard.appendDetail(detail, dashboard.messages.orderCode, transaction.orderCode);
    dashboard.appendDetail(detail, 'Transaction', transaction.externalId || transaction.referenceCode);
    dashboard.appendDetail(detail, 'Webhook URL', transaction.webhookUrl);
    dashboard.appendDetail(detail, dashboard.messages.request, transaction.webhookRequest);
    if (transaction.webhookSentCount > 0) {
        dashboard.appendDetail(
            detail,
            dashboard.messages.response + ' (HTTP ' + transaction.webhookResponseCode + ')',
            transaction.webhookResponse || '-'
        );
    }
    var service = document.body.dataset.service;
    var webhookSendable = service === 'vnpay'
        ? transaction.status !== 'CREATED'
        : service !== 'paypal' && transaction.status === 'COMPLETED';
    if (webhookSendable) {
        var resendButton = paymentSandbox.newElement(
            'button',
            'button button-small',
            dashboard.messages.resend
        );
        resendButton.type = 'button';
        resendButton.addEventListener('click', function() {
            paymentSandbox.withBusyButton(resendButton, dashboard.request(
                'POST',
                '/transactions/' + transaction.id + '/resend-webhook',
                {}
            ).then(function(updated) {
                var rows = dashboard.newTransactionRows(updated);
                rows[1].hidden = false;
                row.replaceWith(rows[0]);
                detailRow.replaceWith(rows[1]);
            }).catch(function(error) {
                if (error.data && error.data.webhookUrl) {
                    paymentSandbox.toast(dashboard.messages.noWebhook);
                    return;
                }
                throw error;
            }));
        });
        detail.appendChild(resendButton);
    }
    return [row, detailRow];
};

dashboard.loadTransactions = function(reload) {
    var idLt = reload ? 0 : dashboard.lastTransactionId;
    dashboard.request('GET', '/transactions?idLt=' + idLt).then(function(transactions) {
        var rows = paymentSandbox.byId('transactionRows');
        if (reload) {
            rows.replaceChildren();
        }
        transactions.forEach(function(transaction) {
            dashboard.newTransactionRows(transaction).forEach(function(row) {
                rows.appendChild(row);
            });
            dashboard.lastTransactionId = transaction.id;
        });
        paymentSandbox.byId('transactionEmpty').hidden = rows.children.length > 0;
        paymentSandbox.byId('loadMoreButton').hidden = transactions.length < 20;
    }).catch(paymentSandbox.showErrors);
};

paymentSandbox.byId('settingsForm').addEventListener('submit', function(event) {
    event.preventDefault();
    paymentSandbox.clearErrors();
    dashboard.request('PUT', '/settings', paymentSandbox.formToObject(this))
        .then(function() {
            paymentSandbox.toast(dashboard.messages.saved);
        })
        .catch(paymentSandbox.showErrors);
});

if (paymentSandbox.byId('testTransactionForm')) {
    paymentSandbox.byId('testTransactionForm').addEventListener('submit', function(event) {
        event.preventDefault();
        paymentSandbox.clearErrors();
        var data = paymentSandbox.formToObject(this);
        data.bankCode = paymentSandbox.byId('bankCode').value;
        data.accountNumber = paymentSandbox.byId('accountNumber').value;
        data.amount = data.amount || null;
        paymentSandbox.withBusyButton(
            paymentSandbox.byId('testTransactionButton'),
            dashboard.request('POST', '/test-transactions', data).then(function() {
                window.location.hash = 'transactions';
            })
        );
    });
}

window.addEventListener('hashchange', dashboard.showTab);
dashboard.showTab();
