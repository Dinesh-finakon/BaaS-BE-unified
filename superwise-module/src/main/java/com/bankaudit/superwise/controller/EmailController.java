package com.bankaudit.superwise.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.superwise.email.EmailTemplateService;

@RestController
@RequestMapping("/api/email")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class EmailController {

    private static final Logger logger = LoggerFactory.getLogger(EmailController.class);

    @Autowired
    private EmailTemplateService emailTemplateService;

    @PostMapping("/send")
    public ServiceStatus sendEmail(@RequestBody Map<String, Object> request) {
        try {
            Integer legalEntityCode = (Integer) request.get("legalEntityCode");
            String templateCode = (String) request.get("templateCode");
            String toAddress = (String) request.get("toAddress");

            @SuppressWarnings("unchecked")
            Map<String, String> variables = (Map<String, String>) request.get("variables");

            emailTemplateService.sendEmail(legalEntityCode, templateCode, toAddress, variables);
            return ServiceStatus.success("Email sent successfully");
        } catch (Exception e) {
            logger.error("Error sending email", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
