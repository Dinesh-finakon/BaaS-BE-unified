package com.bankaudit.superwise.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.superwise.model.BusinessDate;
import com.bankaudit.superwise.service.BusinessDateService;

@RestController
@RequestMapping("/api/businessDate")
@ConditionalOnExpression("'${application.mode}' == 'superwise' || '${application.mode}' == 'both'")
public class BusinessDateController {

    private static final Logger logger = LoggerFactory.getLogger(BusinessDateController.class);

    @Autowired
    private BusinessDateService businessDateService;

    @GetMapping("/get")
    public ServiceStatus getBusinessDate(@RequestParam("legalEntityCode") Integer legalEntityCode) {
        try {
            BusinessDate businessDate = businessDateService.getBusinessDate(legalEntityCode);
            if (businessDate != null) {
                return ServiceStatus.success(businessDate);
            }
            return ServiceStatus.failure("BusinessDate not found");
        } catch (Exception e) {
            logger.error("Error retrieving BusinessDate", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }

    @PutMapping("/update")
    public ServiceStatus update(@RequestBody BusinessDate businessDate) {
        try {
            businessDateService.updateBusinessDate(businessDate);
            return ServiceStatus.success("Successfully updated");
        } catch (Exception e) {
            logger.error("Error updating BusinessDate", e);
            return ServiceStatus.failure(e.getMessage());
        }
    }
}
