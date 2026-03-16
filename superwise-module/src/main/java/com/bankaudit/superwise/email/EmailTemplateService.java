package com.bankaudit.superwise.email;

import java.util.Map;

import com.bankaudit.superwise.model.EmailTemplate;

public interface EmailTemplateService {

    EmailTemplate getTemplate(Integer legalEntityCode, String templateCode);

    void sendEmail(Integer legalEntityCode, String templateCode, String toAddress, Map<String, String> variables);
}
