package com.bankaudit.service;

import com.bankaudit.dao.UserDao;
import com.bankaudit.dto.ChangePasswordDto;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.dto.UserRegistrationDto;
import com.bankaudit.model.User;
import com.bankaudit.repository.UserRepository;
import com.bankaudit.security.SHA256PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDao userDao;

    @Mock
    private SHA256PasswordEncoder sha256PasswordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLegalEntityCode(1);
        testUser.setUserId("testuser");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmailId("test@test.com");
        testUser.setStatus("A");
        testUser.setEntityStatus("Active");
        testUser.setPassword("encoded_hash");
    }

    @Test
    void testGetUser_Found() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));

        ServiceStatus result = userService.getUser(1, "testuser");

        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertNotNull(result.getResult());
    }

    @Test
    void testGetUser_NotFound() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "unknown"))
            .thenReturn(Optional.empty());

        ServiceStatus result = userService.getUser(1, "unknown");

        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals("User not found", result.getMessage());
    }

    @Test
    void testCreateUser_Success() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setLegalEntityCode(1);
        dto.setUserId("newuser");
        dto.setFirstName("New");
        dto.setPassword("Test@1234");
        dto.setMaker("admin");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "newuser"))
            .thenReturn(Optional.empty());
        when(sha256PasswordEncoder.encode("Test@1234")).thenReturn("encoded_hash");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ServiceStatus result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertEquals("User created successfully", result.getMessage());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testCreateUser_AlreadyExists() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setLegalEntityCode(1);
        dto.setUserId("testuser");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));

        ServiceStatus result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals("User already exists", result.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testUpdateUser_Success() {
        User updatedUser = new User();
        updatedUser.setLegalEntityCode(1);
        updatedUser.setUserId("testuser");
        updatedUser.setFirstName("Updated Name");
        updatedUser.setEmailId("updated@test.com");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ServiceStatus result = userService.updateUser(updatedUser);

        assertNotNull(result);
        assertEquals("success", result.getStatus());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_NotFound() {
        User updatedUser = new User();
        updatedUser.setLegalEntityCode(1);
        updatedUser.setUserId("unknown");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "unknown"))
            .thenReturn(Optional.empty());

        ServiceStatus result = userService.updateUser(updatedUser);

        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals("User not found", result.getMessage());
    }

    @Test
    void testDeleteUser_Success() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ServiceStatus result = userService.deleteUser(1, "testuser", "admin");

        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertEquals("User deleted successfully", result.getMessage());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testDeleteUser_NotFound() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "unknown"))
            .thenReturn(Optional.empty());

        ServiceStatus result = userService.deleteUser(1, "unknown", "admin");

        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals("User not found", result.getMessage());
    }

    @Test
    void testValidateUser_Valid() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));
        when(sha256PasswordEncoder.encode("correctpass")).thenReturn("encoded_hash");

        boolean result = userService.validateUser(1, "testuser", "correctpass");

        assertTrue(result);
    }

    @Test
    void testValidateUser_InvalidPassword() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));
        when(sha256PasswordEncoder.encode("wrongpass")).thenReturn("wrong_hash");

        boolean result = userService.validateUser(1, "testuser", "wrongpass");

        assertFalse(result);
    }

    @Test
    void testValidateUser_UserNotFound() {
        when(userRepository.findByLegalEntityCodeAndUserId(1, "unknown"))
            .thenReturn(Optional.empty());

        boolean result = userService.validateUser(1, "unknown", "password");

        assertFalse(result);
    }

    @Test
    void testChangePassword_Success() {
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setLegalEntityCode(1);
        dto.setUserId("testuser");
        dto.setOldPassword("oldpass");
        dto.setNewPassword("newpass");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "testuser"))
            .thenReturn(Optional.of(testUser));
        when(sha256PasswordEncoder.encode("newpass")).thenReturn("new_encoded_hash");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ServiceStatus result = userService.changePassword(dto);

        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertEquals("Password changed successfully", result.getMessage());
    }

    @Test
    void testChangePassword_UserNotFound() {
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setLegalEntityCode(1);
        dto.setUserId("unknown");
        dto.setNewPassword("newpass");

        when(userRepository.findByLegalEntityCodeAndUserId(1, "unknown"))
            .thenReturn(Optional.empty());

        ServiceStatus result = userService.changePassword(dto);

        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals("User not found", result.getMessage());
    }

    @Test
    void testGetUserRoles() {
        List<?> roles = Collections.singletonList("ADMIN");
        doReturn(roles).when(userDao).getUserRoles(1, "testuser");

        List<?> result = userService.getUserRoles(1, "testuser");

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
