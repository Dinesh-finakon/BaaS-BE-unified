package com.bankaudit.audit.dao;

import java.util.List;

import com.bankaudit.audit.model.AuditObservation;
import com.bankaudit.dao.Dao;

public interface AuditObservationDao extends Dao {

    List<AuditObservation> getObservationsByPlan(Integer legalEntityCode, String auditPlanCode);

    AuditObservation getObservationByCode(Integer legalEntityCode, String observationCode, String planCode);
}
