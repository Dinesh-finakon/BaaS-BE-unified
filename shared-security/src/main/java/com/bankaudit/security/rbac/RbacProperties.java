package com.bankaudit.security.rbac;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rbac")
public class RbacProperties {

    private boolean enabled;
    private Map<String, String> allow = new HashMap<>();
    private Map<String, String> readOnly = new HashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Map<String, String> getAllow() {
        return allow;
    }

    public void setAllow(Map<String, String> allow) {
        this.allow = allow;
    }

    public Map<String, String> getReadOnly() {
        return readOnly;
    }

    public void setReadOnly(Map<String, String> readOnly) {
        this.readOnly = readOnly;
    }
}
