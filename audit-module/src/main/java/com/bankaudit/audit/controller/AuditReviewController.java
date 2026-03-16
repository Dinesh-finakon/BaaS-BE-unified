package com.bankaudit.audit.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.audit.service.AuditReviewService;
import com.bankaudit.dto.ServiceStatus;

@RestController
@RequestMapping("/api/auditReview")
@ConditionalOnExpression("'${application.mode}' == 'audit' || '${application.mode}' == 'both'")
public class AuditReviewController {

    private static final Logger logger = LoggerFactory.getLogger(AuditReviewController.class);

    @Autowired
    private AuditReviewService auditReviewService;

    @PostMapping("/submit")
    public ServiceStatus submitForReview(@RequestParam Integer legalEntityCode,
                                          @RequestParam String auditPlanCode,
                                          @RequestParam String userId) {
        try {
            AuditPlan result = auditReviewService.submitForReview(legalEntityCode, auditPlanCode, userId);
            return ServiceStatus.success(result);
        } catch (Exception e) {
            logger.error("Error submitting audit plan for review", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/approve")
    public ServiceStatus approveReview(@RequestParam Integer legalEntityCode,
                                        @RequestParam String auditPlanCode,
                                        @RequestParam String reviewerId) {
        try {
            AuditPlan result = auditReviewService.approveReview(legalEntityCode, auditPlanCode, reviewerId);
            return ServiceStatus.success(result);
        } catch (Exception e) {
            logger.error("Error approving audit review", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/reject")
    public ServiceStatus rejectReview(@RequestParam Integer legalEntityCode,
                                       @RequestParam String auditPlanCode,
                                       @RequestParam String reviewerId,
                                       @RequestParam String remarks) {
        try {
            AuditPlan result = auditReviewService.rejectReview(legalEntityCode, auditPlanCode, reviewerId, remarks);
            return ServiceStatus.success(result);
        } catch (Exception e) {
            logger.error("Error rejecting audit review", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
