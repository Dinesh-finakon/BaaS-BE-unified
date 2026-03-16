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
import com.bankaudit.superwise.model.MaintSeverityScale;
import com.bankaudit.superwise.model.MaintSeverityScaleId;

@RestController
@RequestMapping("/api/maintSeverityScale")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class MaintSeverityScaleController {

    private static final Logger logger = LoggerFactory.getLogger(MaintSeverityScaleController.class);

    @Autowired
    private AbstractDao dao;

    @PostMapping
    public ServiceStatus create(@RequestBody MaintSeverityScale maintSeverityScale) {
        try {
            maintSeverityScale.setMakerTimestamp(new Date());
            dao.save(maintSeverityScale);
            return ServiceStatus.success("Successfully created");
        } catch (Exception e) {
            logger.error("Error creating MaintSeverityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping
    public ServiceStatus update(@RequestBody MaintSeverityScale maintSeverityScale) {
        try {
            maintSeverityScale.setMakerTimestamp(new Date());
            dao.update(maintSeverityScale);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating MaintSeverityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam("legalEntityCode") Integer legalEntityCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            List<MaintSeverityScale> list = dao.getEntitiesByMatchingProperties(MaintSeverityScale.class, properties);
            return ServiceStatus.success(list);
        } catch (Exception e) {
            logger.error("Error retrieving MaintSeverityScale list", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ServiceStatus getByCode(@RequestParam("legalEntityCode") Integer legalEntityCode,
                                   @RequestParam("severityCode") String severityCode) {
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("legalEntityCode", legalEntityCode);
            properties.put("severityCode", severityCode);
            MaintSeverityScale result = dao.getUniqueEntityByMatchingProperties(MaintSeverityScale.class, properties);
            if (result != null) {
                return ServiceStatus.success(result);
            }
            return ServiceStatus.failure("MaintSeverityScale not found");
        } catch (Exception e) {
            logger.error("Error retrieving MaintSeverityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{legalEntityCode}/{severityCode}/{makerId}")
    public ServiceStatus delete(@PathVariable("legalEntityCode") Integer legalEntityCode,
                                @PathVariable("severityCode") String severityCode,
                                @PathVariable("makerId") String makerId) {
        try {
            MaintSeverityScaleId id = new MaintSeverityScaleId(legalEntityCode, severityCode);
            MaintSeverityScale entity = dao.get(MaintSeverityScale.class, id);
            if (entity != null) {
                dao.delete(entity);
                logger.info("MaintSeverityScale deleted by maker: {}", makerId);
                return ServiceStatus.success("Successfully deleted");
            }
            return ServiceStatus.failure("MaintSeverityScale not found");
        } catch (Exception e) {
            logger.error("Error deleting MaintSeverityScale", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
