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
import com.bankaudit.superwise.model.MaintProbabilityScale;
import com.bankaudit.superwise.model.MaintProbabilityScaleId;

@RestController
@RequestMapping("/api/maintProbabilityScale")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class MaintProbabilityScaleController {

    private static final Logger logger = LoggerFactory.getLogger(MaintProbabilityScaleController.class);

    @Autowired
    private AbstractDao dao;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintProbabilityScale maintProbabilityScale) {
        try {
            maintProbabilityScale.setMakerTimestamp(new Date());
            dao.save(maintProbabilityScale);
            return ServiceStatus.success("Successfully created");
        } catch (Exception e) {
            logger.error("Error creating MaintProbabilityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintProbabilityScale maintProbabilityScale) {
        try {
            maintProbabilityScale.setMakerTimestamp(new Date());
            dao.update(maintProbabilityScale);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating MaintProbabilityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam("legalEntityCode") Integer legalEntityCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            List<MaintProbabilityScale> list = dao.getEntitiesByMatchingProperties(MaintProbabilityScale.class, properties);
            return ServiceStatus.success(list);
        } catch (Exception e) {
            logger.error("Error retrieving MaintProbabilityScale list", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getByCode(@RequestParam("legalEntityCode") Integer legalEntityCode,
                                   @RequestParam("probabilityCode") String probabilityCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            properties.put("probabilityCode", probabilityCode);
            MaintProbabilityScale result = dao.getUniqueEntityByMatchingProperties(MaintProbabilityScale.class, properties);
            if (result != null) {
                return ServiceStatus.success(result);
            }
            return ServiceStatus.failure("MaintProbabilityScale not found");
        } catch (Exception e) {
            logger.error("Error retrieving MaintProbabilityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{probabilityCode}/{makerId}")
    public ServiceStatus delete(@PathVariable("legalEntityCode") Integer legalEntityCode,
                                @PathVariable("probabilityCode") String probabilityCode,
                                @PathVariable("makerId") String makerId) {
        try {
            MaintProbabilityScaleId id = new MaintProbabilityScaleId(legalEntityCode, probabilityCode);
            MaintProbabilityScale entity = dao.get(MaintProbabilityScale.class, id);
            if (entity != null) {
                dao.delete(entity);
                logger.info("MaintProbabilityScale deleted by maker: {}", makerId);
                return ServiceStatus.success("Successfully deleted");
            }
            return ServiceStatus.failure("MaintProbabilityScale not found");
        } catch (Exception e) {
            logger.error("Error deleting MaintProbabilityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
