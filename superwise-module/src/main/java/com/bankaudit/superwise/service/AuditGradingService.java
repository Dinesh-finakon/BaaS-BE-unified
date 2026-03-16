package com.bankaudit.superwise.service;

import java.util.List;

import com.bankaudit.superwise.model.AuditGrading;

public interface AuditGradingService {

    void create(AuditGrading auditGrading);

    void update(AuditGrading auditGrading);

    List<AuditGrading> getByPlan(Integer legalEntityCode, String auditPlanCode);

    void delete(Integer legalEntityCode, String auditPlanCode, String gradingCode, String makerId);
}
