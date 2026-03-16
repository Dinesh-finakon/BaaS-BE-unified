package com.bankaudit.audit.controller;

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

import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.audit.service.AuditPlanService;
import com.bankaudit.dto.ServiceStatus;

@RestController
@RequestMapping("/api/auditPlan")
@ConditionalOnExpression("'${application.mode}' == 'audit' || '${application.mode}' == 'both'")
public class AuditPlanController {

    private static final Logger logger = LoggerFactory.getLogger(AuditPlanController.class);

    @Autowired
    private AuditPlanService auditPlanService;

    @PostMapping("/")
    public ServiceStatus createAuditPlan(@RequestBody AuditPlan auditPlan) {
        try {
            AuditPlan created = auditPlanService.createAuditPlan(auditPlan);
            return ServiceStatus.success(created);
        } catch (Exception e) {
            logger.error("Error creating audit plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/")
    public ServiceStatus updateAuditPlan(@RequestBody AuditPlan auditPlan) {
        try {
            AuditPlan updated = auditPlanService.updateAuditPlan(auditPlan);
            return ServiceStatus.success(updated);
        } catch (Exception e) {
            logger.error("Error updating audit plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getAuditPlan(@RequestParam Integer legalEntityCode,
                                      @RequestParam String auditPlanCode) {
        try {
            AuditPlan auditPlan = auditPlanService.getAuditPlan(legalEntityCode, auditPlanCode);
            return ServiceStatus.success(auditPlan);
        } catch (Exception e) {
            logger.error("Error fetching audit plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ServiceStatus getAllAuditPlans(@RequestParam Integer legalEntityCode,
                                          @RequestParam(required = false) String status) {
        try {
            List<AuditPlan> plans = auditPlanService.getAllAuditPlans(legalEntityCode, status);
            return ServiceStatus.success(plans);
        } catch (Exception e) {
            logger.error("Error fetching audit plans", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{auditPlanCode}/{makerId}")
    public ServiceStatus deleteAuditPlan(@PathVariable Integer legalEntityCode,
                                          @PathVariable String auditPlanCode,
                                          @PathVariable String makerId) {
        try {
            auditPlanService.deleteAuditPlan(legalEntityCode, auditPlanCode, makerId);
            return ServiceStatus.success("Audit plan deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting audit plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/authorize")
    public ServiceStatus authorizeAuditPlan(@RequestParam Integer legalEntityCode,
                                             @RequestParam String auditPlanCode,
                                             @RequestParam String checkerId) {
        try {
            AuditPlan authorized = auditPlanService.authorizeAuditPlan(legalEntityCode, auditPlanCode, checkerId);
            return ServiceStatus.success(authorized);
        } catch (Exception e) {
            logger.error("Error authorizing audit plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
