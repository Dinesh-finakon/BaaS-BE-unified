package com.bankaudit.security.rbac;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

@Service
@ConditionalOnProperty(name = "rbac.enabled", havingValue = "true")
public class RbacService {

    private final RbacProperties rbacProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public RbacService(RbacProperties rbacProperties) {
        this.rbacProperties = rbacProperties;
    }

    /**
     * Check whether the given role is allowed to access the specified path with the given HTTP method.
     *
     * @param roleCode   the role code to check
     * @param path       the request path
     * @param httpMethod the HTTP method (GET, POST, PUT, DELETE, etc.)
     * @return true if access is allowed, false otherwise
     */
    public boolean isAllowed(String roleCode, String path, String httpMethod) {
        if (roleCode == null || path == null || httpMethod == null) {
            return false;
        }

        // Check if role is in the read-only map -- read-only roles only allow GET
        if (isReadOnlyRole(roleCode, path)) {
            return "GET".equalsIgnoreCase(httpMethod);
        }

        // Check if role is in the allow map
        if (isAllowedRole(roleCode, path)) {
            return true;
        }

        // Default: deny
        return false;
    }

    private boolean isAllowedRole(String roleCode, String path) {
        Map<String, String> allowMap = rbacProperties.getAllow();
        if (allowMap == null || allowMap.isEmpty()) {
            return false;
        }
        return matchesRolePattern(allowMap, roleCode, path);
    }

    private boolean isReadOnlyRole(String roleCode, String path) {
        Map<String, String> readOnlyMap = rbacProperties.getReadOnly();
        if (readOnlyMap == null || readOnlyMap.isEmpty()) {
            return false;
        }
        return matchesRolePattern(readOnlyMap, roleCode, path);
    }

    /**
     * Checks if the given role code has a matching entry whose path pattern covers the request path.
     * The map keys are role codes and values are comma-separated path patterns.
     */
    private boolean matchesRolePattern(Map<String, String> rolePathMap, String roleCode, String path) {
        for (Map.Entry<String, String> entry : rolePathMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(roleCode)) {
                String patterns = entry.getValue();
                if (patterns == null || patterns.isBlank()) {
                    continue;
                }
                String[] pathPatterns = patterns.split(",");
                for (String pattern : pathPatterns) {
                    if (pathMatcher.match(pattern.trim(), path)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
