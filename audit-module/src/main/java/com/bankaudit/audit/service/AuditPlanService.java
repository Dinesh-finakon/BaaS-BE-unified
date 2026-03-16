package com.bankaudit.audit.service;

import java.util.List;

import com.bankaudit.audit.model.AuditPlan;

public interface AuditPlanService {

    AuditPlan createAuditPlan(AuditPlan auditPlan);

    AuditPlan updateAuditPlan(AuditPlan auditPlan);

    AuditPlan getAuditPlan(Integer legalEntityCode, String auditPlanCode);

    List<AuditPlan> getAllAuditPlans(Integer legalEntityCode, String status);

    void deleteAuditPlan(Integer legalEntityCode, String auditPlanCode, String makerId);

    AuditPlan authorizeAuditPlan(Integer legalEntityCode, String auditPlanCode, String checkerId);
}
