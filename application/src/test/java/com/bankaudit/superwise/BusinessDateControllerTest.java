package com.bankaudit.superwise;

import com.bankaudit.superwise.controller.BusinessDateController;
import com.bankaudit.superwise.model.BusinessDate;
import com.bankaudit.superwise.service.BusinessDateService;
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

import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BusinessDateController.class)
@ActiveProfiles("test")
class BusinessDateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BusinessDateService businessDateService;

    private BusinessDate testBusinessDate;

    @BeforeEach
    void setUp() {
        testBusinessDate = new BusinessDate();
        testBusinessDate.setLegalEntityCode(1);
        testBusinessDate.setBusinessDate(new Date());
        testBusinessDate.setPreviousBusinessDate(new Date(System.currentTimeMillis() - 86400000L));
        testBusinessDate.setNextBusinessDate(new Date(System.currentTimeMillis() + 86400000L));
        testBusinessDate.setIsHoliday(false);
        testBusinessDate.setEntityStatus("Active");
        testBusinessDate.setStatus("A");
    }

    @Test
    @WithMockUser
    void testGetBusinessDate() throws Exception {
        when(businessDateService.getBusinessDate(1)).thenReturn(testBusinessDate);

        mockMvc.perform(get("/api/businessDate/get")
                .param("legalEntityCode", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"))
            .andExpect(jsonPath("$.result.legalEntityCode").value(1))
            .andExpect(jsonPath("$.result.isHoliday").value(false));
    }

    @Test
    @WithMockUser
    void testGetBusinessDate_NotFound() throws Exception {
        when(businessDateService.getBusinessDate(999)).thenReturn(null);

        mockMvc.perform(get("/api/businessDate/get")
                .param("legalEntityCode", "999"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Failure"))
            .andExpect(jsonPath("$.message").value("BusinessDate not found"));
    }

    @Test
    @WithMockUser
    void testGetBusinessDate_ServiceException() throws Exception {
        when(businessDateService.getBusinessDate(1))
            .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/businessDate/get")
                .param("legalEntityCode", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Failure"))
            .andExpect(jsonPath("$.message").value("Database error"));
    }

    @Test
    @WithMockUser
    void testUpdateBusinessDate() throws Exception {
        doNothing().when(businessDateService).updateBusinessDate(any(BusinessDate.class));

        mockMvc.perform(put("/api/businessDate/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testBusinessDate)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Success"));
    }

    @Test
    @WithMockUser
    void testUpdateBusinessDate_ServiceException() throws Exception {
        doThrow(new RuntimeException("Update failed"))
            .when(businessDateService).updateBusinessDate(any(BusinessDate.class));

        mockMvc.perform(put("/api/businessDate/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testBusinessDate)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("Failure"))
            .andExpect(jsonPath("$.message").value("Update failed"));
    }
}
