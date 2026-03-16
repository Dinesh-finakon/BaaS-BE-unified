package com.bankaudit.audit.service;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import com.bankaudit.audit.dao.AuditPlanDao;
import com.bankaudit.audit.model.AuditPlan;

@Service
@Transactional
public class AuditReviewServiceImpl implements AuditReviewService {

    private static final Logger logger = LoggerFactory.getLogger(AuditReviewServiceImpl.class);

    private static final String STATUS_SUBMITTED = "Submitted";
    private static final String STATUS_REVIEW_APPROVED = "ReviewApproved";
    private static final String STATUS_REVIEW_REJECTED = "ReviewRejected";

    @Autowired
    private AuditPlanDao auditPlanDao;

    @Override
    public AuditPlan submitForReview(Integer legalEntityCode, String auditPlanCode, String userId) {
        logger.info("Submitting audit plan {} for review by user {}", auditPlanCode, userId);
        AuditPlan auditPlan = auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
        if (auditPlan == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        auditPlan.setStatus(STATUS_SUBMITTED);
        auditPlan.setMaker(userId);
        auditPlan.setMakerTimestamp(new Date());
        auditPlanDao.update(auditPlan);
        return auditPlan;
    }

    @Override
    public AuditPlan approveReview(Integer legalEntityCode, String auditPlanCode, String reviewerId) {
        logger.info("Approving review for audit plan {} by reviewer {}", auditPlanCode, reviewerId);
        AuditPlan auditPlan = auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
        if (auditPlan == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        if (!STATUS_SUBMITTED.equals(auditPlan.getStatus())) {
            throw new IllegalStateException("Audit plan must be in Submitted status for review approval");
        }
        auditPlan.setStatus(STATUS_REVIEW_APPROVED);
        auditPlan.setChecker(reviewerId);
        auditPlan.setCheckerTimestamp(new Date());
        auditPlanDao.update(auditPlan);
        return auditPlan;
    }

    @Override
    public AuditPlan rejectReview(Integer legalEntityCode, String auditPlanCode, String reviewerId, String remarks) {
        logger.info("Rejecting review for audit plan {} by reviewer {}", auditPlanCode, reviewerId);
        AuditPlan auditPlan = auditPlanDao.getAuditPlanByCode(legalEntityCode, auditPlanCode);
        if (auditPlan == null) {
            throw new IllegalArgumentException("Audit plan not found");
        }
        if (!STATUS_SUBMITTED.equals(auditPlan.getStatus())) {
            throw new IllegalStateException("Audit plan must be in Submitted status for review rejection");
        }
        auditPlan.setStatus(STATUS_REVIEW_REJECTED);
        auditPlan.setChecker(reviewerId);
        auditPlan.setCheckerTimestamp(new Date());
        auditPlan.setAuthRejRemarks(remarks);
        auditPlanDao.update(auditPlan);
        return auditPlan;
    }
}
