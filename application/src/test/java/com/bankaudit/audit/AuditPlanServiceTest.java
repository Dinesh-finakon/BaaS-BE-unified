package com.bankaudit.audit;

import com.bankaudit.audit.dao.AuditPlanDao;
import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.audit.model.AuditPlanId;
import com.bankaudit.audit.service.AuditPlanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditPlanServiceTest {

    @Mock
    private AuditPlanDao auditPlanDao;

    @InjectMocks
    private AuditPlanServiceImpl auditPlanService;

    private AuditPlan testPlan;

    @BeforeEach
    void setUp() {
        testPlan = new AuditPlan();
        testPlan.setLegalEntityCode(1);
        testPlan.setAuditPlanCode("AP001");
        testPlan.setAuditTypeCode("AT01");
        testPlan.setUnitCode("U001");
        testPlan.setAuditYear(2026);
        testPlan.setAuditPlanDesc("Annual Audit Plan");
        testPlan.setEntityStatus("Active");
        testPlan.setMaker("admin");
    }

    @Test
    void testCreateAuditPlan() {
        doNothing().when(auditPlanDao).save(any(AuditPlan.class));

        AuditPlan result = auditPlanService.createAuditPlan(testPlan);

        assertNotNull(result);
        assertEquals("Draft", result.getStatus());
        assertEquals("Active", result.getEntityStatus());
        assertNotNull(result.getMakerTimestamp());
        verify(auditPlanDao).save(any(AuditPlan.class));
    }

    @Test
    void testGetAuditPlan() {
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);

        AuditPlan result = auditPlanService.getAuditPlan(1, "AP001");

        assertNotNull(result);
        assertEquals("AP001", result.getAuditPlanCode());
        assertEquals(1, result.getLegalEntityCode());
    }

    @Test
    void testGetAuditPlan_NotFound() {
        when(auditPlanDao.getAuditPlanByCode(1, "UNKNOWN")).thenReturn(null);

        AuditPlan result = auditPlanService.getAuditPlan(1, "UNKNOWN");

        assertNull(result);
    }

    @Test
    void testGetAllAuditPlans() {
        AuditPlan plan2 = new AuditPlan();
        plan2.setLegalEntityCode(1);
        plan2.setAuditPlanCode("AP002");
        plan2.setStatus("Draft");

        when(auditPlanDao.getAuditPlans(1, "Draft"))
            .thenReturn(Arrays.asList(testPlan, plan2));

        List<AuditPlan> result = auditPlanService.getAllAuditPlans(1, "Draft");

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testAuthorizeAuditPlan_FromDraft() {
        testPlan.setStatus("Draft");
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);
        doNothing().when(auditPlanDao).update(any(AuditPlan.class));

        AuditPlan result = auditPlanService.authorizeAuditPlan(1, "AP001", "checker1");

        assertNotNull(result);
        assertEquals("Authorized", result.getStatus());
        assertEquals("checker1", result.getChecker());
        assertNotNull(result.getCheckerTimestamp());
        verify(auditPlanDao).update(any(AuditPlan.class));
    }

    @Test
    void testAuthorizeAuditPlan_FromUnauthorized() {
        testPlan.setStatus("Unauthorized");
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);
        doNothing().when(auditPlanDao).update(any(AuditPlan.class));

        AuditPlan result = auditPlanService.authorizeAuditPlan(1, "AP001", "checker1");

        assertNotNull(result);
        assertEquals("Authorized", result.getStatus());
    }

    @Test
    void testAuthorizeAuditPlan_AlreadyAuthorized() {
        testPlan.setStatus("Authorized");
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);

        assertThrows(IllegalStateException.class, () ->
            auditPlanService.authorizeAuditPlan(1, "AP001", "checker1"));
    }

    @Test
    void testAuthorizeAuditPlan_NotFound() {
        when(auditPlanDao.getAuditPlanByCode(1, "UNKNOWN")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
            auditPlanService.authorizeAuditPlan(1, "UNKNOWN", "checker1"));
    }

    @Test
    void testDeleteAuditPlan() {
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);
        doNothing().when(auditPlanDao).deleteById(eq(AuditPlan.class), any(AuditPlanId.class));

        assertDoesNotThrow(() ->
            auditPlanService.deleteAuditPlan(1, "AP001", "admin"));

        verify(auditPlanDao).deleteById(eq(AuditPlan.class), any(AuditPlanId.class));
    }

    @Test
    void testDeleteAuditPlan_NotFound() {
        when(auditPlanDao.getAuditPlanByCode(1, "UNKNOWN")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
            auditPlanService.deleteAuditPlan(1, "UNKNOWN", "admin"));
    }

    @Test
    void testUpdateAuditPlan() {
        when(auditPlanDao.getAuditPlanByCode(1, "AP001")).thenReturn(testPlan);
        doNothing().when(auditPlanDao).update(any(AuditPlan.class));

        AuditPlan updatedPlan = new AuditPlan();
        updatedPlan.setLegalEntityCode(1);
        updatedPlan.setAuditPlanCode("AP001");
        updatedPlan.setAuditPlanDesc("Updated Description");

        AuditPlan result = auditPlanService.updateAuditPlan(updatedPlan);

        assertNotNull(result);
        assertEquals("Unauthorized", result.getStatus());
        assertNotNull(result.getMakerTimestamp());
        verify(auditPlanDao).update(any(AuditPlan.class));
    }

    @Test
    void testUpdateAuditPlan_NotFound() {
        AuditPlan updatedPlan = new AuditPlan();
        updatedPlan.setLegalEntityCode(1);
        updatedPlan.setAuditPlanCode("UNKNOWN");

        when(auditPlanDao.getAuditPlanByCode(1, "UNKNOWN")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
            auditPlanService.updateAuditPlan(updatedPlan));
    }
}
