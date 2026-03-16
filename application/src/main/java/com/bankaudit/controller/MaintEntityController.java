package com.bankaudit.controller;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.model.MaintEntity;
import com.bankaudit.service.MaintEntityService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintEntity")
public class MaintEntityController {

    private static final Logger logger = LoggerFactory.getLogger(MaintEntityController.class);

    @Autowired
    private MaintEntityService maintEntityService;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.create(maintEntity);
        } catch (Exception e) {
            logger.error("Error creating entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error creating entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.update(maintEntity);
        } catch (Exception e) {
            logger.error("Error updating entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error updating entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam Integer legalEntityCode,
                                @RequestParam(defaultValue = "0") int start,
                                @RequestParam(defaultValue = "10") int length,
                                @RequestParam(defaultValue = "1") int draw,
                                @RequestParam(required = false) String orderColumn,
                                @RequestParam(required = false) String orderDir) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.getAll(legalEntityCode, start, length, orderColumn, orderDir);
            serviceStatus.setDraw(draw);
        } catch (Exception e) {
            logger.error("Error fetching entities", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching entities: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/get")
    public ServiceStatus get(@RequestParam Integer legalEntityCode,
                             @RequestParam String unitCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.get(legalEntityCode, unitCode);
        } catch (Exception e) {
            logger.error("Error fetching entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @DeleteMapping("/delete/{legalEntityCode}/{unitCode}/{makerId}")
    public ServiceStatus delete(@PathVariable Integer legalEntityCode,
                                @PathVariable String unitCode,
                                @PathVariable String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.delete(legalEntityCode, unitCode, makerId);
        } catch (Exception e) {
            logger.error("Error deleting entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error deleting entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping("/authorize")
    public ServiceStatus authorize(@RequestBody MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = maintEntityService.authorize(maintEntity);
        } catch (Exception e) {
            logger.error("Error authorizing entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error authorizing entity: " + e.getMessage());
        }
        return serviceStatus;
    }
}
