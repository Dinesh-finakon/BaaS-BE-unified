package com.bankaudit.controller;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.model.MaintAuditGroup;
import com.bankaudit.repository.MaintAuditGroupRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/maintAuditGroup")
public class MaintAuditGroupController {

    private static final Logger logger = LoggerFactory.getLogger(MaintAuditGroupController.class);

    @Autowired
    private MaintAuditGroupRepository maintAuditGroupRepository;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintAuditGroup maintAuditGroup) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            maintAuditGroup.setMakerTimestamp(new Date());
            maintAuditGroup.setStatus("P");
            maintAuditGroupRepository.save(maintAuditGroup);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Audit group created successfully");
            serviceStatus.setResult(maintAuditGroup);
        } catch (Exception e) {
            logger.error("Error creating audit group", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error creating audit group: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintAuditGroup maintAuditGroup) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            maintAuditGroup.setMakerTimestamp(new Date());
            maintAuditGroupRepository.save(maintAuditGroup);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Audit group updated successfully");
            serviceStatus.setResult(maintAuditGroup);
        } catch (Exception e) {
            logger.error("Error updating audit group", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error updating audit group: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam Integer legalEntityCode,
                                @RequestParam(defaultValue = "0") int start,
                                @RequestParam(defaultValue = "10") int length,
                                @RequestParam(defaultValue = "1") int draw) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            var groups = maintAuditGroupRepository.findByLegalEntityCode(legalEntityCode);
            serviceStatus.setStatus("success");
            serviceStatus.setResult(groups);
            serviceStatus.setDraw(draw);
        } catch (Exception e) {
            logger.error("Error fetching audit groups", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching audit groups: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/get")
    public ServiceStatus get(@RequestParam Integer legalEntityCode,
                             @RequestParam String groupCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintAuditGroup> group = maintAuditGroupRepository
                    .findByLegalEntityCodeAndGroupCode(legalEntityCode, groupCode);
            if (group.isPresent()) {
                serviceStatus.setStatus("success");
                serviceStatus.setResult(group.get());
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Audit group not found");
            }
        } catch (Exception e) {
            logger.error("Error fetching audit group", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching audit group: " + e.getMessage());
        }
        return serviceStatus;
    }

    @DeleteMapping("/delete/{legalEntityCode}/{groupCode}/{makerId}")
    public ServiceStatus delete(@PathVariable Integer legalEntityCode,
                                @PathVariable String groupCode,
                                @PathVariable String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintAuditGroup> group = maintAuditGroupRepository
                    .findByLegalEntityCodeAndGroupCode(legalEntityCode, groupCode);
            if (group.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Audit group not found");
                return serviceStatus;
            }

            MaintAuditGroup dbGroup = group.get();
            dbGroup.setStatus("D");
            dbGroup.setMakerTimestamp(new Date());
            dbGroup.setMaker(makerId);
            maintAuditGroupRepository.save(dbGroup);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Audit group deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting audit group", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error deleting audit group: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping("/authorize")
    public ServiceStatus authorize(@RequestBody MaintAuditGroup maintAuditGroup) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintAuditGroup> existing = maintAuditGroupRepository
                    .findByLegalEntityCodeAndGroupCode(
                            maintAuditGroup.getLegalEntityCode(), maintAuditGroup.getAuditGroupCode());
            if (existing.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Audit group not found");
                return serviceStatus;
            }

            MaintAuditGroup dbGroup = existing.get();
            dbGroup.setStatus("A");
            dbGroup.setCheckerTimestamp(new Date());
            maintAuditGroupRepository.save(dbGroup);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Audit group authorized successfully");
            serviceStatus.setResult(dbGroup);
        } catch (Exception e) {
            logger.error("Error authorizing audit group", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error authorizing audit group: " + e.getMessage());
        }
        return serviceStatus;
    }
}
