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

package org.youngmonkeys.payment.sandbox.admin.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tvd12.ezyhttp.server.core.annotation.Service;
import org.youngmonkeys.ezyplatform.admin.service.AdminSettingService;
import org.youngmonkeys.payment.sandbox.admin.model.AdminPaymentSandboxBackupModel;
import org.youngmonkeys.payment.sandbox.constant.PaymentSandboxServiceCode;
import org.youngmonkeys.payment.sandbox.service.PaymentSandboxSettingService;

import java.util.Set;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;
import static org.youngmonkeys.payment.sandbox.constant.PaymentSandboxConstants.*;

@Service
public class AdminPaymentSandboxSettingService
    extends PaymentSandboxSettingService {

    private final ObjectMapper objectMapper;
    private final AdminSettingService settingService;

    public AdminPaymentSandboxSettingService(
        ObjectMapper objectMapper,
        AdminSettingService settingService
    ) {
        super(settingService);
        this.objectMapper = objectMapper;
        this.settingService = settingService;
    }

    public void setEnabled(boolean enabled) {
        settingService.setBooleanValue(SETTING_KEY_ENABLED, enabled);
    }

    public void setDefaultMerchantPassword(
        PaymentSandboxServiceCode code,
        String password
    ) {
        settingService.setPasswordValue(
            toSettingName(code, SETTING_KEY_SUFFIX_DEFAULT_PASSWORD),
            password
        );
    }

    public void addConnectedServiceCode(PaymentSandboxServiceCode code) {
        Set<String> codes = getConnectedServiceCodes();
        codes.add(code.toString());
        settingService.setArrayValue(
            SETTING_KEY_CONNECTED_SERVICE_CODES,
            codes
        );
    }

    public void removeConnectedServiceCode(PaymentSandboxServiceCode code) {
        Set<String> codes = getConnectedServiceCodes();
        codes.remove(code.toString());
        settingService.setArrayValue(
            SETTING_KEY_CONNECTED_SERVICE_CODES,
            codes
        );
    }

    public AdminPaymentSandboxBackupModel getBackup(
        PaymentSandboxServiceCode code
    ) {
        String value = settingService.getPasswordValue(
            toSettingName(code, SETTING_KEY_SUFFIX_BACKUP)
        );
        if (isBlank(value)) {
            return null;
        }
        try {
            return objectMapper.readValue(
                value,
                AdminPaymentSandboxBackupModel.class
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                "can not read the backup of payment service: " + code,
                e
            );
        }
    }

    public void saveBackup(
        PaymentSandboxServiceCode code,
        AdminPaymentSandboxBackupModel model
    ) {
        String value;
        try {
            value = objectMapper.writeValueAsString(model);
        } catch (Exception e) {
            throw new IllegalStateException(
                "can not write the backup of payment service: " + code,
                e
            );
        }
        settingService.setPasswordValue(
            toSettingName(code, SETTING_KEY_SUFFIX_BACKUP),
            value
        );
    }

    public void removeBackup(PaymentSandboxServiceCode code) {
        settingService.removeSetting(
            toSettingName(code, SETTING_KEY_SUFFIX_BACKUP)
        );
    }
}
