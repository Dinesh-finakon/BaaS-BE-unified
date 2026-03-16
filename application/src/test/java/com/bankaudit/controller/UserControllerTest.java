package com.bankaudit.controller;

import com.bankaudit.dto.LoginRequest;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.dto.UserRegistrationDto;
import com.bankaudit.model.MaintLegalEntity;
import com.bankaudit.model.User;
import com.bankaudit.repository.MaintEntityRepository;
import com.bankaudit.repository.MaintLegalEntityRepository;
import com.bankaudit.repository.UserRepository;
import com.bankaudit.repository.UserSessionRepository;
import com.bankaudit.security.SHA256PasswordEncoder;
import com.bankaudit.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private MaintLegalEntityRepository legalEntityRepository;

    @MockitoBean
    private MaintEntityRepository maintEntityRepository;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private UserSessionRepository userSessionRepository;

    @MockitoBean
    private SHA256PasswordEncoder passwordEncoder;

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/user/healthCheck"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.message").value("Application is running"));
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setLegalEntityCode(1);
        loginRequest.setUserId("admin");
        loginRequest.setPassword("Admin@123");

        MaintLegalEntity entity = new MaintLegalEntity();
        entity.setLegalEntityCode(1);
        entity.setStatus("A");
        entity.setJwtSecret("test-secret-key-that-is-at-least-32-bytes-long!!");

        User user = new User();
        user.setLegalEntityCode(1);
        user.setUserId("admin");
        user.setPassword("encoded_hash");

        when(legalEntityRepository.findById(1)).thenReturn(Optional.of(entity));
        when(userRepository.findByLegalEntityCodeAndUserId(1, "admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("Admin@123")).thenReturn("encoded_hash");

        mockMvc.perform(post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.result.token").exists())
            .andExpect(jsonPath("$.result.userId").value("admin"));
    }

    @Test
    void testLogin_InvalidCredentials() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setLegalEntityCode(1);
        loginRequest.setUserId("admin");
        loginRequest.setPassword("wrongpass");

        MaintLegalEntity entity = new MaintLegalEntity();
        entity.setLegalEntityCode(1);
        entity.setStatus("A");

        User user = new User();
        user.setLegalEntityCode(1);
        user.setUserId("admin");
        user.setPassword("correct_hash");

        when(legalEntityRepository.findById(1)).thenReturn(Optional.of(entity));
        when(userRepository.findByLegalEntityCodeAndUserId(1, "admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("wrongpass")).thenReturn("wrong_hash");

        mockMvc.perform(post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("failure"))
            .andExpect(jsonPath("$.message").value("Invalid user credentials"));
    }

    @Test
    @WithMockUser
    void testGetUser() throws Exception {
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("success");
        User user = new User();
        user.setLegalEntityCode(1);
        user.setUserId("admin");
        user.setFirstName("Admin");
        serviceStatus.setResult(user);

        when(userService.getUser(1, "admin")).thenReturn(serviceStatus);

        mockMvc.perform(get("/api/user/get")
                .param("legalEntityCode", "1")
                .param("userId", "admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser
    void testCreateUser() throws Exception {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setLegalEntityCode(1);
        dto.setUserId("newuser");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setEmailId("new@test.com");
        dto.setMaker("admin");

        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("success");
        serviceStatus.setMessage("User created successfully");

        when(userService.createUser(any(UserRegistrationDto.class))).thenReturn(serviceStatus);

        mockMvc.perform(post("/api/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser
    void testDeleteUser() throws Exception {
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("success");
        serviceStatus.setMessage("User deleted successfully");

        when(userService.deleteUser(1, "testuser", "admin")).thenReturn(serviceStatus);

        mockMvc.perform(delete("/api/user/deleteUserByID/1/testuser/admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"));
    }
}
