package com.bankaudit.audit.service;

import java.util.List;

import com.bankaudit.audit.model.AuditObservation;

public interface AuditObservationService {

    AuditObservation createObservation(AuditObservation observation);

    AuditObservation updateObservation(AuditObservation observation);

    AuditObservation getObservation(Integer legalEntityCode, String observationCode, String planCode);

    List<AuditObservation> getObservationsByPlan(Integer legalEntityCode, String auditPlanCode);
}
