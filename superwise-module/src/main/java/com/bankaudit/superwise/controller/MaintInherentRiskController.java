package com.bankaudit.superwise.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.bankaudit.dao.AbstractDao;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.superwise.model.MaintInherentRisk;
import com.bankaudit.superwise.model.MaintInherentRiskId;

@RestController
@RequestMapping("/api/maintInherentRisk")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class MaintInherentRiskController {

    private static final Logger logger = LoggerFactory.getLogger(MaintInherentRiskController.class);

    @Autowired
    private AbstractDao dao;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintInherentRisk maintInherentRisk) {
        try {
            maintInherentRisk.setMakerTimestamp(new Date());
            dao.save(maintInherentRisk);
            return ServiceStatus.success("Successfully created");
        } catch (Exception e) {
            logger.error("Error creating MaintInherentRisk", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintInherentRisk maintInherentRisk) {
        try {
            maintInherentRisk.setMakerTimestamp(new Date());
            dao.update(maintInherentRisk);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating MaintInherentRisk", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam("legalEntityCode") Integer legalEntityCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            List<MaintInherentRisk> list = dao.getEntitiesByMatchingProperties(MaintInherentRisk.class, properties);
            return ServiceStatus.success(list);
        } catch (Exception e) {
            logger.error("Error retrieving MaintInherentRisk list", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getByCode(@RequestParam("legalEntityCode") Integer legalEntityCode,
                                   @RequestParam("inherentRiskCode") String inherentRiskCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            properties.put("inherentRiskCode", inherentRiskCode);
            MaintInherentRisk result = dao.getUniqueEntityByMatchingProperties(MaintInherentRisk.class, properties);
            if (result != null) {
                return ServiceStatus.success(result);
            }
            return ServiceStatus.failure("MaintInherentRisk not found");
        } catch (Exception e) {
            logger.error("Error retrieving MaintInherentRisk", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{inherentRiskCode}/{makerId}")
    public ServiceStatus delete(@PathVariable("legalEntityCode") Integer legalEntityCode,
                                @PathVariable("inherentRiskCode") String inherentRiskCode,
                                @PathVariable("makerId") String makerId) {
        try {
            MaintInherentRiskId id = new MaintInherentRiskId(legalEntityCode, inherentRiskCode);
            MaintInherentRisk entity = dao.get(MaintInherentRisk.class, id);
            if (entity != null) {
                dao.delete(entity);
                logger.info("MaintInherentRisk deleted by maker: {}", makerId);
                return ServiceStatus.success("Successfully deleted");
            }
            return ServiceStatus.failure("MaintInherentRisk not found");
        } catch (Exception e) {
            logger.error("Error deleting MaintInherentRisk", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
