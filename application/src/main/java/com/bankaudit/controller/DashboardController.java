package com.bankaudit.controller;

import com.bankaudit.dto.ServiceStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @GetMapping("/summary")
    public ServiceStatus getSummary(@RequestParam Integer legalEntityCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("legalEntityCode", legalEntityCode);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Dashboard summary fetched successfully");
            serviceStatus.setResult(summary);
        } catch (Exception e) {
            logger.error("Error fetching dashboard summary", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching dashboard summary: " + e.getMessage());
        }
        return serviceStatus;
    }
}
