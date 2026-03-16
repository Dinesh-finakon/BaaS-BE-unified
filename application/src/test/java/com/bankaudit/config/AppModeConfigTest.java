package com.bankaudit.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppModeConfigTest {

    @Test
    void testAuditMode() {
        AppModeConfig config = new AppModeConfig();
        config.setMode("audit");

        assertTrue(config.isAuditEnabled());
        assertFalse(config.isSuperwiseEnabled());
    }

    @Test
    void testSuperwiseMode() {
        AppModeConfig config = new AppModeConfig();
        config.setMode("superwise");

        assertFalse(config.isAuditEnabled());
        assertTrue(config.isSuperwiseEnabled());
    }

    @Test
    void testBothMode() {
        AppModeConfig config = new AppModeConfig();
        config.setMode("both");

        assertTrue(config.isAuditEnabled());
        assertTrue(config.isSuperwiseEnabled());
    }

    @Test
    void testDefaultMode() {
        AppModeConfig config = new AppModeConfig();
        // Default mode is "both"
        assertEquals("both", config.getMode());
        assertTrue(config.isAuditEnabled());
        assertTrue(config.isSuperwiseEnabled());
    }

    @Test
    void testCaseInsensitivity() {
        AppModeConfig config = new AppModeConfig();

        config.setMode("AUDIT");
        assertTrue(config.isAuditEnabled());
        assertFalse(config.isSuperwiseEnabled());

        config.setMode("SUPERWISE");
        assertFalse(config.isAuditEnabled());
        assertTrue(config.isSuperwiseEnabled());

        config.setMode("BOTH");
        assertTrue(config.isAuditEnabled());
        assertTrue(config.isSuperwiseEnabled());
    }

    @Test
    void testInvalidMode() {
        AppModeConfig config = new AppModeConfig();
        config.setMode("invalid");

        assertFalse(config.isAuditEnabled());
        assertFalse(config.isSuperwiseEnabled());
    }

    @Test
    void testNullMode() {
        AppModeConfig config = new AppModeConfig();
        config.setMode(null);

        assertFalse(config.isAuditEnabled());
        assertFalse(config.isSuperwiseEnabled());
    }
}
