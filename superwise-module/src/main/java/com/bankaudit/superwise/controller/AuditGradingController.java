package com.bankaudit.superwise.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.superwise.model.AuditGrading;
import com.bankaudit.superwise.service.AuditGradingService;

@RestController
@RequestMapping("/api/auditGrading")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class AuditGradingController {

    private static final Logger logger = LoggerFactory.getLogger(AuditGradingController.class);

    @Autowired
    private AuditGradingService auditGradingService;

    @PostMapping
    public ServiceStatus create(@RequestBody AuditGrading auditGrading) {
        try {
            auditGradingService.create(auditGrading);
            return ServiceStatus.success("Successfully created");
        } catch (Exception e) {
            logger.error("Error creating AuditGrading", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping
    public ServiceStatus update(@RequestBody AuditGrading auditGrading) {
        try {
            auditGradingService.update(auditGrading);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating AuditGrading", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getByPlan")
    public ServiceStatus getByPlan(@RequestParam("legalEntityCode") Integer legalEntityCode,
                                   @RequestParam("auditPlanCode") String auditPlanCode) {
        try {
            List<AuditGrading> list = auditGradingService.getByPlan(legalEntityCode, auditPlanCode);
            return ServiceStatus.success(list);
        } catch (Exception e) {
            logger.error("Error retrieving AuditGrading list", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{auditPlanCode}/{gradingCode}/{makerId}")
    public ServiceStatus delete(@PathVariable("legalEntityCode") Integer legalEntityCode,
                                @PathVariable("auditPlanCode") String auditPlanCode,
                                @PathVariable("gradingCode") String gradingCode,
                                @PathVariable("makerId") String makerId) {
        try {
            auditGradingService.delete(legalEntityCode, auditPlanCode, gradingCode, makerId);
            return ServiceStatus.success("Successfully deleted");
        } catch (Exception e) {
            logger.error("Error deleting AuditGrading", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
