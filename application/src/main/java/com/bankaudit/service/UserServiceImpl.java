package com.bankaudit.service;

import com.bankaudit.dao.UserDao;
import com.bankaudit.dto.ChangePasswordDto;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.dto.UserRegistrationDto;
import com.bankaudit.model.User;
import com.bankaudit.repository.UserRepository;
import com.bankaudit.security.SHA256PasswordEncoder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDao userDao;

    @Autowired
    private SHA256PasswordEncoder sha256PasswordEncoder;

    @Override
    public ServiceStatus createUser(UserRegistrationDto userRegistrationDto) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            // Check if user already exists
            Optional<User> existingUser = userRepository.findByLegalEntityCodeAndUserId(
                    userRegistrationDto.getLegalEntityCode(), userRegistrationDto.getUserId());
            if (existingUser.isPresent()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User already exists");
                return serviceStatus;
            }

            User user = new User();
            user.setLegalEntityCode(userRegistrationDto.getLegalEntityCode());
            user.setUserId(userRegistrationDto.getUserId());
            user.setFirstName(userRegistrationDto.getFirstName());
            user.setEmailId(userRegistrationDto.getEmailId());
            user.setMobile1(userRegistrationDto.getMobile1());
            user.setPassword(sha256PasswordEncoder.encode(userRegistrationDto.getPassword()));
            user.setStatus("A");
            user.setCreatedDate(new Date());
            user.setMaker(userRegistrationDto.getMaker());

            userRepository.save(user);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("User created successfully");
            serviceStatus.setResult(user);

        } catch (Exception e) {
            logger.error("Error creating user", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error creating user: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus updateUser(User user) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<User> existingUser = userRepository.findByLegalEntityCodeAndUserId(
                    user.getLegalEntityCode(), user.getUserId());
            if (existingUser.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User dbUser = existingUser.get();
            dbUser.setFirstName(user.getFirstName());
            dbUser.setEmailId(user.getEmailId());
            dbUser.setMobile1(user.getMobile1());
            dbUser.setStatus(user.getStatus());
            dbUser.setMakerTimestamp(new Date());

            userRepository.save(dbUser);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("User updated successfully");
            serviceStatus.setResult(dbUser);

        } catch (Exception e) {
            logger.error("Error updating user", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error updating user: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus getUser(Integer legalEntityCode, String userId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<User> user = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (user.isPresent()) {
                serviceStatus.setStatus("success");
                serviceStatus.setResult(user.get());
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
            }
        } catch (Exception e) {
            logger.error("Error fetching user", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching user: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus getAllUsers(Integer legalEntityCode, int start, int length) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Map<String, Object> result = userDao.getAllUsers(legalEntityCode, start, length);
            serviceStatus.setStatus("success");
            serviceStatus.setResult(result.get("data"));
            serviceStatus.setTotal((Long) result.get("total"));
        } catch (Exception e) {
            logger.error("Error fetching all users", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching users: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus deleteUser(Integer legalEntityCode, String userId, String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<User> user = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (user.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User dbUser = user.get();
            dbUser.setStatus("D");
            dbUser.setMakerTimestamp(new Date());
            dbUser.setMaker(makerId);
            userRepository.save(dbUser);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("User deleted successfully");

        } catch (Exception e) {
            logger.error("Error deleting user", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error deleting user: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus getActiveUsers(Integer legalEntityCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            List<User> users = userRepository.findByLegalEntityCodeAndStatus(legalEntityCode, "A");
            serviceStatus.setStatus("success");
            serviceStatus.setResult(users);
        } catch (Exception e) {
            logger.error("Error fetching active users", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching active users: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public boolean validateUser(Integer legalEntityCode, String userId, String password) {
        try {
            Optional<User> user = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (user.isPresent()) {
                String encodedPassword = sha256PasswordEncoder.encode(password);
                return encodedPassword.equals(user.get().getPassword());
            }
            return false;
        } catch (Exception e) {
            logger.error("Error validating user", e);
            return false;
        }
    }

    @Override
    public List<?> getUserRoles(Integer legalEntityCode, String userId) {
        return userDao.getUserRoles(legalEntityCode, userId);
    }

    @Override
    public ServiceStatus changePassword(ChangePasswordDto changePasswordDto) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<User> userOpt = userRepository.findByLegalEntityCodeAndUserId(
                    changePasswordDto.getLegalEntityCode(), changePasswordDto.getUserId());

            if (userOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User user = userOpt.get();
            user.setPassword(sha256PasswordEncoder.encode(changePasswordDto.getNewPassword()));
            user.setMakerTimestamp(new Date());
            userRepository.save(user);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Password changed successfully");

        } catch (Exception e) {
            logger.error("Error changing password", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error changing password: " + e.getMessage());
        }
        return serviceStatus;
    }
}
