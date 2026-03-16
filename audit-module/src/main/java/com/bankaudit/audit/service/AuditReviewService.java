package com.bankaudit.audit.service;

import com.bankaudit.audit.model.AuditPlan;

public interface AuditReviewService {

    AuditPlan submitForReview(Integer legalEntityCode, String auditPlanCode, String userId);

    AuditPlan approveReview(Integer legalEntityCode, String auditPlanCode, String reviewerId);

    AuditPlan rejectReview(Integer legalEntityCode, String auditPlanCode, String reviewerId, String remarks);
}
