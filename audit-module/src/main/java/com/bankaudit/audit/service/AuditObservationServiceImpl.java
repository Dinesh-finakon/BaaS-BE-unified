package com.bankaudit.audit.service;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import com.bankaudit.audit.dao.AuditObservationDao;
import com.bankaudit.audit.model.AuditObservation;

@Service
@Transactional
public class AuditObservationServiceImpl implements AuditObservationService {

    private static final Logger logger = LoggerFactory.getLogger(AuditObservationServiceImpl.class);

    @Autowired
    private AuditObservationDao auditObservationDao;

    @Override
    public AuditObservation createObservation(AuditObservation observation) {
        logger.info("Creating audit observation: {}", observation.getAuditObservationCode());
        observation.setStatus("Draft");
        observation.setEntityStatus("Active");
        observation.setMakerTimestamp(new Date());
        auditObservationDao.save(observation);
        return observation;
    }

    @Override
    public AuditObservation updateObservation(AuditObservation observation) {
        logger.info("Updating audit observation: {}", observation.getAuditObservationCode());
        AuditObservation existing = auditObservationDao.getObservationByCode(
                observation.getLegalEntityCode(),
                observation.getAuditObservationCode(),
                observation.getAuditPlanCode());
        if (existing == null) {
            throw new IllegalArgumentException("Audit observation not found");
        }
        observation.setMakerTimestamp(new Date());
        auditObservationDao.update(observation);
        return observation;
    }

    @Override
    public AuditObservation getObservation(Integer legalEntityCode, String observationCode, String planCode) {
        return auditObservationDao.getObservationByCode(legalEntityCode, observationCode, planCode);
    }

    @Override
    public List<AuditObservation> getObservationsByPlan(Integer legalEntityCode, String auditPlanCode) {
        return auditObservationDao.getObservationsByPlan(legalEntityCode, auditPlanCode);
    }
}
