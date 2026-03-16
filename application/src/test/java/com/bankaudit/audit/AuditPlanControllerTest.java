package com.bankaudit.audit;

import com.bankaudit.audit.controller.AuditPlanController;
import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.audit.service.AuditPlanService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuditPlanController.class)
@ActiveProfiles("test")
class AuditPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuditPlanService auditPlanService;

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
        testPlan.setStatus("Draft");
        testPlan.setEntityStatus("Active");
        testPlan.setMaker("admin");
        testPlan.setMakerTimestamp(new Date());
    }

    @Test
    @WithMockUser
    void testCreatePlan() throws Exception {
        when(auditPlanService.createAuditPlan(any(AuditPlan.class))).thenReturn(testPlan);

        mockMvc.perform(post("/api/auditPlan/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testPlan)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result.auditPlanCode").value("AP001"));
    }

    @Test
    @WithMockUser
    void testGetPlan() throws Exception {
        when(auditPlanService.getAuditPlan(1, "AP001")).thenReturn(testPlan);

        mockMvc.perform(get("/api/auditPlan/get")
                .param("legalEntityCode", "1")
                .param("auditPlanCode", "AP001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result.auditPlanCode").value("AP001"))
            .andExpect(jsonPath("$.result.legalEntityCode").value(1));
    }

    @Test
    @WithMockUser
    void testGetAllPlans() throws Exception {
        AuditPlan plan2 = new AuditPlan();
        plan2.setLegalEntityCode(1);
        plan2.setAuditPlanCode("AP002");
        plan2.setStatus("Draft");

        List<AuditPlan> plans = Arrays.asList(testPlan, plan2);
        when(auditPlanService.getAllAuditPlans(1, null)).thenReturn(plans);

        mockMvc.perform(get("/api/auditPlan/getAll")
                .param("legalEntityCode", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result").isArray())
            .andExpect(jsonPath("$.result.length()").value(2));
    }

    @Test
    @WithMockUser
    void testGetAllPlans_WithStatus() throws Exception {
        when(auditPlanService.getAllAuditPlans(1, "Draft"))
            .thenReturn(Collections.singletonList(testPlan));

        mockMvc.perform(get("/api/auditPlan/getAll")
                .param("legalEntityCode", "1")
                .param("status", "Draft"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result.length()").value(1));
    }

    @Test
    @WithMockUser
    void testAuthorizePlan() throws Exception {
        AuditPlan authorizedPlan = new AuditPlan();
        authorizedPlan.setLegalEntityCode(1);
        authorizedPlan.setAuditPlanCode("AP001");
        authorizedPlan.setStatus("Authorized");
        authorizedPlan.setChecker("checker1");
        authorizedPlan.setCheckerTimestamp(new Date());

        when(auditPlanService.authorizeAuditPlan(1, "AP001", "checker1"))
            .thenReturn(authorizedPlan);

        mockMvc.perform(put("/api/auditPlan/authorize")
                .param("legalEntityCode", "1")
                .param("auditPlanCode", "AP001")
                .param("checkerId", "checker1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result.status").value("Authorized"))
            .andExpect(jsonPath("$.result.checker").value("checker1"));
    }

    @Test
    @WithMockUser
    void testDeletePlan() throws Exception {
        mockMvc.perform(delete("/api/auditPlan/delete/1/AP001/admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"));
    }

    @Test
    @WithMockUser
    void testCreatePlan_ServiceException() throws Exception {
        when(auditPlanService.createAuditPlan(any(AuditPlan.class)))
            .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/auditPlan/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testPlan)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Failure"))
            .andExpect(jsonPath("$.message").value("Database error"));
    }
}
