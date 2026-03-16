package com.bankaudit.audit.dao;

import java.util.List;

import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.dao.Dao;

public interface AuditPlanDao extends Dao {

    List<AuditPlan> getAuditPlans(Integer legalEntityCode, String status);

    AuditPlan getAuditPlanByCode(Integer legalEntityCode, String auditPlanCode);
}
