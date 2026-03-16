package com.bankaudit.audit.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.audit.model.AuditObservation;
import com.bankaudit.audit.service.AuditObservationService;
import com.bankaudit.dto.ServiceStatus;

@RestController
@RequestMapping("/api/auditObservation")
@ConditionalOnExpression("'${application.mode}' == 'audit' || '${application.mode}' == 'both'")
public class AuditObservationController {

    private static final Logger logger = LoggerFactory.getLogger(AuditObservationController.class);

    @Autowired
    private AuditObservationService auditObservationService;

    @PostMapping("/")
    public ServiceStatus createObservation(@RequestBody AuditObservation observation) {
        try {
            AuditObservation created = auditObservationService.createObservation(observation);
            return ServiceStatus.success(created);
        } catch (Exception e) {
            logger.error("Error creating audit observation", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/")
    public ServiceStatus updateObservation(@RequestBody AuditObservation observation) {
        try {
            AuditObservation updated = auditObservationService.updateObservation(observation);
            return ServiceStatus.success(updated);
        } catch (Exception e) {
            logger.error("Error updating audit observation", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getObservation(@RequestParam Integer legalEntityCode,
                                         @RequestParam String auditObservationCode,
                                         @RequestParam String auditPlanCode) {
        try {
            AuditObservation observation = auditObservationService.getObservation(
                    legalEntityCode, auditObservationCode, auditPlanCode);
            return ServiceStatus.success(observation);
        } catch (Exception e) {
            logger.error("Error fetching audit observation", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getByPlan")
    public ServiceStatus getObservationsByPlan(@RequestParam Integer legalEntityCode,
                                                @RequestParam String auditPlanCode) {
        try {
            List<AuditObservation> observations = auditObservationService.getObservationsByPlan(
                    legalEntityCode, auditPlanCode);
            return ServiceStatus.success(observations);
        } catch (Exception e) {
            logger.error("Error fetching audit observations by plan", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
