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
import com.bankaudit.superwise.model.MaintHealthIndex;
import com.bankaudit.superwise.service.MaintHealthIndexService;

@RestController
@RequestMapping("/api/maintHealthIndex")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class MaintHealthIndexController {

    private static final Logger logger = LoggerFactory.getLogger(MaintHealthIndexController.class);

    @Autowired
    private MaintHealthIndexService maintHealthIndexService;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintHealthIndex maintHealthIndex) {
        try {
            maintHealthIndexService.create(maintHealthIndex);
            return ServiceStatus.success("Successfully created");
        } catch (Exception e) {
            logger.error("Error creating MaintHealthIndex", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintHealthIndex maintHealthIndex) {
        try {
            maintHealthIndexService.update(maintHealthIndex);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating MaintHealthIndex", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam("legalEntityCode") Integer legalEntityCode) {
        try {
            List<MaintHealthIndex> list = maintHealthIndexService.getAll(legalEntityCode);
            return ServiceStatus.success(list);
        } catch (Exception e) {
            logger.error("Error retrieving MaintHealthIndex list", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getByCode(@RequestParam("legalEntityCode") Integer legalEntityCode,
                                   @RequestParam("healthIndexCode") String healthIndexCode) {
        try {
            MaintHealthIndex result = maintHealthIndexService.getByCode(legalEntityCode, healthIndexCode);
            if (result != null) {
                return ServiceStatus.success(result);
            }
            return ServiceStatus.failure("MaintHealthIndex not found");
        } catch (Exception e) {
            logger.error("Error retrieving MaintHealthIndex", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{healthIndexCode}/{makerId}")
    public ServiceStatus delete(@PathVariable("legalEntityCode") Integer legalEntityCode,
                                @PathVariable("healthIndexCode") String healthIndexCode,
                                @PathVariable("makerId") String makerId) {
        try {
            maintHealthIndexService.delete(legalEntityCode, healthIndexCode, makerId);
            return ServiceStatus.success("Successfully deleted");
        } catch (Exception e) {
            logger.error("Error deleting MaintHealthIndex", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
