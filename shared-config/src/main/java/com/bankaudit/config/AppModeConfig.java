package com.bankaudit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "application")
public class AppModeConfig {
    private String mode = "both"; // audit, superwise, or both

    public boolean isAuditEnabled() {
        return "audit".equalsIgnoreCase(mode) || "both".equalsIgnoreCase(mode);
    }

    public boolean isSuperwiseEnabled() {
        return "superwise".equalsIgnoreCase(mode) || "both".equalsIgnoreCase(mode);
    }
}
