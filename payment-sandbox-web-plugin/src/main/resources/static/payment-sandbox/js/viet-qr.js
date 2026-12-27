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

var vietQr = {};

vietQr.parseFields = function(content) {
    var fields = {};
    var index = 0;
    while (index + 4 <= content.length) {
        var tag = content.substring(index, index + 2);
        var length = parseInt(content.substring(index + 2, index + 4), 10);
        if (isNaN(length) || index + 4 + length > content.length) {
            break;
        }
        fields[tag] = content.substring(index + 4, index + 4 + length);
        index += 4 + length;
    }
    return fields;
};

vietQr.bankNames = {
    '970422': 'MBBank',
    '970436': 'Vietcombank',
    '970415': 'VietinBank',
    '970418': 'BIDV',
    '970416': 'ACB',
    '970407': 'Techcombank',
    '970432': 'VPBank',
    '970423': 'TPBank',
    '970448': 'OCB',
    '970403': 'Sacombank',
    '970405': 'Agribank'
};

vietQr.parse = function(content) {
    var fields = vietQr.parseFields(content || '');
    var account = vietQr.parseFields(vietQr.parseFields(fields['38'] || '')['01'] || '');
    var additional = vietQr.parseFields(fields['62'] || '');
    var bankBin = account['00'] || '';
    return {
        bankCode: vietQr.bankNames[bankBin] || bankBin,
        accountNumber: account['01'] || '',
        amount: fields['54'] || '',
        content: additional['08'] || ''
    };
};
