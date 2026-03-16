package com.bankaudit.service;

import com.bankaudit.dto.ChangePasswordDto;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.dto.UserRegistrationDto;
import com.bankaudit.model.User;

import java.util.List;

public interface UserService {

    ServiceStatus createUser(UserRegistrationDto userRegistrationDto);

    ServiceStatus updateUser(User user);

    ServiceStatus getUser(Integer legalEntityCode, String userId);

    ServiceStatus getAllUsers(Integer legalEntityCode, int start, int length);

    ServiceStatus deleteUser(Integer legalEntityCode, String userId, String makerId);

    ServiceStatus getActiveUsers(Integer legalEntityCode);

    boolean validateUser(Integer legalEntityCode, String userId, String password);

    List<?> getUserRoles(Integer legalEntityCode, String userId);

    ServiceStatus changePassword(ChangePasswordDto changePasswordDto);
}
