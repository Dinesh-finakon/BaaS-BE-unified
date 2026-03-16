package com.bankaudit.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class BankAuditConfig {

    @Autowired
    private Environment environment;

    private static BankAuditConfig instance;

    @PostConstruct
    public void init() {
        instance = this;
    }

    public static BankAuditConfig getInstance() {
        return instance;
    }

    public String getConfigValue(String key) {
        return environment.getProperty(key);
    }
}
