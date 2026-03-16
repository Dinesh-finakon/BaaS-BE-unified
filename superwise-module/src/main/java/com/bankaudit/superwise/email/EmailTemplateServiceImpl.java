package com.bankaudit.superwise.email;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.bankaudit.dao.AbstractDao;
import com.bankaudit.superwise.model.EmailAuditLog;
import com.bankaudit.superwise.model.EmailTemplate;

@Service
public class EmailTemplateServiceImpl extends AbstractDao implements EmailTemplateService {

    private static final Logger logger = LoggerFactory.getLogger(EmailTemplateServiceImpl.class);

    @Autowired
    private JavaMailSender javaMailSender;

    @Override
    public EmailTemplate getTemplate(Integer legalEntityCode, String templateCode) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("legalEntityCode", legalEntityCode);
        properties.put("templateCode", templateCode);
        return getUniqueEntityByMatchingProperties(EmailTemplate.class, properties);
    }

    @Override
    public void sendEmail(Integer legalEntityCode, String templateCode, String toAddress,
                          Map<String, String> variables) {
        EmailTemplate template = getTemplate(legalEntityCode, templateCode);
        if (template == null) {
            throw new IllegalArgumentException("Email template not found for code: " + templateCode);
        }

        String subject = template.getSubject();
        String body = template.getBodyTemplate();

        // Replace {{variable}} placeholders in template body
        if (variables != null) {
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                subject = subject.replace("{{" + entry.getKey() + "}}", entry.getValue());
                body = body.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
        }

        EmailAuditLog auditLog = new EmailAuditLog();
        auditLog.setLegalEntityCode(legalEntityCode);
        auditLog.setTemplateCode(templateCode);
        auditLog.setToAddress(toAddress);
        auditLog.setSubject(subject);
        auditLog.setBody(body);
        auditLog.setSentAt(new Date());

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toAddress);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);

            auditLog.setStatus("SENT");
            logger.info("Email sent successfully to: {}", toAddress);
        } catch (Exception e) {
            auditLog.setStatus("FAILED");
            auditLog.setErrorMessage(e.getMessage());
            logger.error("Failed to send email to: {}", toAddress, e);
        }

        save(auditLog);
    }
}
