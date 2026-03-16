package com.bankaudit.superwise.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bankaudit.dao.AbstractDao;
import com.bankaudit.superwise.model.AuditGrading;
import com.bankaudit.superwise.model.AuditGradingId;

@Service
@Transactional
public class AuditGradingServiceImpl extends AbstractDao implements AuditGradingService {

    private static final Logger logger = LoggerFactory.getLogger(AuditGradingServiceImpl.class);

    @Override
    public void create(AuditGrading auditGrading) {
        auditGrading.setMakerTimestamp(new Date());
        save(auditGrading);
    }

    @Override
    public void update(AuditGrading auditGrading) {
        auditGrading.setMakerTimestamp(new Date());
        saveOrUpdate(auditGrading);
    }

    @Override
    public List<AuditGrading> getByPlan(Integer legalEntityCode, String auditPlanCode) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("legalEntityCode", legalEntityCode);
        properties.put("auditPlanCode", auditPlanCode);
        return getEntitiesByMatchingProperties(AuditGrading.class, properties);
    }

    @Override
    public void delete(Integer legalEntityCode, String auditPlanCode, String gradingCode, String makerId) {
        AuditGradingId id = new AuditGradingId(legalEntityCode, auditPlanCode, gradingCode);
        AuditGrading entity = get(AuditGrading.class, id);
        if (entity != null) {
            delete(entity);
            logger.info("AuditGrading deleted by maker: {}", makerId);
        }
    }
}
