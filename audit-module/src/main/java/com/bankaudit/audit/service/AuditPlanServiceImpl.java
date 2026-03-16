package com.bankaudit.audit.service;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import com.bankaudit.audit.dao.AuditPlanDao;
import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.audit.model.AuditPlanId;

@Service
@Transactional
public class AuditPlanServiceImpl implements AuditPlanService {

    private static final Logger logger = LoggerFactory.getLogger(AuditPlanServiceImpl.class);

    private static final String STATUS_DRAFT = "Draft";
    private static final String STATUS_UNAUTHORIZED = "Unauthorized";
    private static final String STATUS_AUTHORIZED = "Authorized";
    private static final String STATUS_REJECTED = "Rejected";

    @Autowired
    private AuditPlanDao auditPlanDao;

    @Override
    public AuditPlan createAuditPlan(AuditPlan auditPlan) {
        logger.info("Creating audit plan: {}", auditPlan.getAuditPlanCode());
        auditPlan.setStatus(STATUS_DRAFT);
        auditPlan.setEntityStatus("Active");
        auditPlan.setMakerTimestamp(new Date());
        auditPlanDao.save(auditPlan);
        return auditPlan;
    }

    @Override
    public AuditPlan updateAuditPlan(AuditPlan auditPlan) {
        logger.info("Updating audit plan: {}", auditPlan.getAuditPlanCode());
        AuditPlan existing = auditPlanDao.getAuditPlanByCode(
                auditPlan.getLegalEntityCode(), auditPlan.getAuditPlanCode());
        if (existing == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        auditPlan.setStatus(STATUS_UNAUTHORIZED);
        auditPlan.setMakerTimestamp(new Date());
        auditPlanDao.update(auditPlan);
        return auditPlan;
    }

    @Override
    public AuditPlan getAuditPlan(Integer legalEntityCode, String auditPlanCode) {
        return auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
    }

    @Override
    public List<AuditPlan> getAllAuditPlans(Integer legalEntityCode, String status) {
        return auditPlanDao.getAuditPlans(legalEntityCode, status);
    }

    @Override
    public void deleteAuditPlan(Integer legalEntityCode, String auditPlanCode, String makerId) {
        logger.info("Deleting audit plan: {} by maker: {}", auditPlanCode, makerId);
        AuditPlan existing = auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
        if (existing == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        auditPlanDao.deleteById(AuditPlan.class, new AuditPlanId(legalEntityCode, auditPlanCode));
    }

    @Override
    public AuditPlan authorizeAuditPlan(Integer legalEntityCode, String auditPlanCode, String checkerId) {
        logger.info("Authorizing audit plan: {} by checker: {}", auditPlanCode, checkerId);
        AuditPlan existing = auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
        if (existing == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        if (STATUS_DRAFT.equals(existing.getStatus()) || STATUS_UNAUTHORIZED.equals(existing.getStatus())) {
            existing.setStatus(STATUS_AUTHORIZED);
            existing.setChecker(checkerId);
            existing.setCheckerTimestamp(new Date());
            auditPlanDao.update(existing);
            return existing;
        }
        throw new IllegalStateException("Audit plan cannot be authorized in current status: " + existing.getStatus());
    }
}
