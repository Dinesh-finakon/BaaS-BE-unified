package com.bankaudit.audit.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.dto.ServiceStatus;

@RestController
@RequestMapping("/api/report")
@ConditionalOnExpression("'${application.mode}' == 'audit' || '${application.mode}' == 'both'")
public class AuditReportController {

    private static final Logger logger = LoggerFactory.getLogger(AuditReportController.class);

    @GetMapping("/generate")
    public ServiceStatus generateReport(@RequestParam Integer legalEntityCode,
                                         @RequestParam String auditPlanCode) {
        try {
            // TODO: Implement report generation logic
            logger.info("Report generation requested for plan: {}", auditPlanCode);
            return ServiceStatus.success("Report generation initiated for audit plan: " + auditPlanCode);
        } catch (Exception e) {
            logger.error("Error generating report", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/download/{reportId}")
    public ResponseEntity<byte[]> downloadReport(@PathVariable String reportId) {
        try {
            // TODO: Implement report download logic
            logger.info("Report download requested for reportId: {}", reportId);

            byte[] reportContent = new byte[0];

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "audit_report_" + reportId + ".pdf");

            return new ResponseEntity<>(reportContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error downloading report", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
