package com.bankaudit.controller;

import com.bankaudit.dto.ChangePasswordDto;
import com.bankaudit.dto.GetTokenDetailsDTO;
import com.bankaudit.dto.LoginRequest;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.dto.TokenRefreshRequest;
import com.bankaudit.dto.UserRegistrationDto;
import com.bankaudit.model.MaintEntity;
import com.bankaudit.model.MaintLegalEntity;
import com.bankaudit.model.User;
import com.bankaudit.model.UserSession;
import com.bankaudit.repository.MaintEntityRepository;
import com.bankaudit.repository.MaintLegalEntityRepository;
import com.bankaudit.repository.UserRepository;
import com.bankaudit.repository.UserSessionRepository;
import com.bankaudit.security.jwt.JwtTokenUtil;
import com.bankaudit.security.SHA256PasswordEncoder;
import com.bankaudit.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private MaintLegalEntityRepository maintLegalEntityRepository;

    @Autowired
    private MaintEntityRepository maintEntityRepository;

    @Autowired
    private SHA256PasswordEncoder sha256PasswordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @PostMapping("/login")
    public ServiceStatus login(@RequestBody LoginRequest loginRequest) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = loginRequest.getLegalEntityCode();
            String userId = loginRequest.getUserId();
            String password = loginRequest.getPassword();

            // Validate legal entity
            var entityOpt = maintLegalEntityRepository.findById(legalEntityCode);
            if (entityOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid legal entity");
                return serviceStatus;
            }

            MaintLegalEntity legalEntity = entityOpt.get();
            if (!"A".equals(legalEntity.getStatus())) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Legal entity is not active");
                return serviceStatus;
            }

            // Validate user credentials
            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (userOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid user credentials");
                return serviceStatus;
            }

            User user = userOpt.get();
            String encodedPassword = sha256PasswordEncoder.encode(password);
            if (!encodedPassword.equals(user.getPassword())) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid user credentials");
                return serviceStatus;
            }

            // Load MaintEntity for token generation
            Optional<MaintEntity> maintEntityOpt = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    legalEntityCode, user.getUnitCode());
            MaintEntity maintEntity = maintEntityOpt.orElse(new MaintEntity());

            // Generate tokens
            Integer accessTokenTimeout = legalEntity.getAccessTokenTimeout() != null ? legalEntity.getAccessTokenTimeout() : 3600;
            Integer refreshTokenTimeout = legalEntity.getRefreshTokenTimeout() != null ? legalEntity.getRefreshTokenTimeout() : 86400;

            String temporaryToken = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, accessTokenTimeout);
            String refreshToken = JwtTokenUtil.generateRefreshToken(legalEntity, user, maintEntity, refreshTokenTimeout);

            // Save user session
            UserSession session = new UserSession();
            session.setLegalEntityCode(legalEntityCode);
            session.setUserId(userId);
            session.setAccessToken(temporaryToken);
            session.setRefreshToken(refreshToken);
            session.setCreatedAt(new Date());
            session.setActive(true);
            userSessionRepository.save(session);

            // Build response
            Map<String, Object> result = new HashMap<>();
            result.put("token", temporaryToken);
            result.put("refreshToken", refreshToken);
            result.put("userId", userId);
            result.put("legalEntityCode", legalEntityCode);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Login successful");
            serviceStatus.setResult(result);

        } catch (Exception e) {
            logger.error("Login failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Login failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/healthCheck")
    public ServiceStatus healthCheck() {
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("success");
        serviceStatus.setMessage("Application is running");
        return serviceStatus;
    }

    @PostMapping("/logout")
    public ServiceStatus logout(@RequestBody Map<String, Object> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = (Integer) body.get("legalEntityCode");
            String userId = (String) body.get("userId");

            var sessionOpt = userSessionRepository.findByLegalEntityCodeAndUserIdAndActiveTrue(
                    legalEntityCode, userId);
            if (sessionOpt.isPresent()) {
                UserSession session = sessionOpt.get();
                session.setActive(false);
                userSessionRepository.save(session);
            }

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Logged out successfully");
        } catch (Exception e) {
            logger.error("Logout failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Logout failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/refresh-token")
    public ServiceStatus refreshToken(@RequestBody TokenRefreshRequest request) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            String refreshToken = request.getRefreshToken();

            // Extract claims from the refresh token
            String leCodeStr = JwtTokenUtil.getLeCodeFromJwt(refreshToken);
            String userId = JwtTokenUtil.getUserIdFromJwt(refreshToken);

            if (leCodeStr == null || userId == null) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid or expired refresh token");
                return serviceStatus;
            }

            Integer legalEntityCode = Integer.parseInt(leCodeStr);

            // Load entities needed for token generation
            var legalEntityOpt = maintLegalEntityRepository.findById(legalEntityCode);
            if (legalEntityOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid legal entity");
                return serviceStatus;
            }

            MaintLegalEntity legalEntity = legalEntityOpt.get();

            // Validate the refresh token signature
            if (!JwtTokenUtil.validateJwt(refreshToken, legalEntity)) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid or expired refresh token");
                return serviceStatus;
            }

            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (userOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User user = userOpt.get();
            Optional<MaintEntity> maintEntityOpt = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    legalEntityCode, user.getUnitCode());
            MaintEntity maintEntity = maintEntityOpt.orElse(new MaintEntity());

            Integer accessTokenTimeout = legalEntity.getAccessTokenTimeout() != null ? legalEntity.getAccessTokenTimeout() : 3600;
            String newAccessToken = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, accessTokenTimeout);

            Map<String, Object> result = new HashMap<>();
            result.put("token", newAccessToken);
            result.put("refreshToken", refreshToken);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Token refreshed successfully");
            serviceStatus.setResult(result);

        } catch (Exception e) {
            logger.error("Token refresh failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Token refresh failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/verify-otp")
    public ServiceStatus verifyOtp(@RequestBody Map<String, Object> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = (Integer) body.get("legalEntityCode");
            String userId = (String) body.get("userId");
            String otp = (String) body.get("otp");

            // OTP verification logic delegated to service
            boolean valid = userService.validateUser(legalEntityCode, userId, otp);
            if (valid) {
                serviceStatus.setStatus("success");
                serviceStatus.setMessage("OTP verified successfully");
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid OTP");
            }
        } catch (Exception e) {
            logger.error("OTP verification failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("OTP verification failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/resend-otp")
    public ServiceStatus resendOtp(@RequestParam Integer legalEntityCode,
                                   @RequestParam String userId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            // Resend OTP logic
            serviceStatus.setStatus("success");
            serviceStatus.setMessage("OTP resent successfully");
        } catch (Exception e) {
            logger.error("Resend OTP failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Resend OTP failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/updateTokenDetails")
    public ServiceStatus updateTokenDetails(@RequestBody Map<String, Object> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = (Integer) body.get("legalEntityCode");
            String userId = (String) body.get("userId");
            String roleCode = (String) body.get("roleCode");
            String roleName = (String) body.get("roleName");

            // Load legal entity
            var legalEntityOpt = maintLegalEntityRepository.findById(legalEntityCode);
            if (legalEntityOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Invalid legal entity");
                return serviceStatus;
            }

            MaintLegalEntity legalEntity = legalEntityOpt.get();

            // Load user and build token details
            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (userOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User user = userOpt.get();
            Optional<MaintEntity> maintEntityOpt = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    legalEntityCode, user.getUnitCode());
            MaintEntity maintEntity = maintEntityOpt.orElse(new MaintEntity());

            GetTokenDetailsDTO tokenDetails = new GetTokenDetailsDTO();
            tokenDetails.setUserId(user.getUserId());
            tokenDetails.setLegalEntityCode(legalEntityCode);
            tokenDetails.setUnitCode(user.getUnitCode());
            tokenDetails.setUnitName(maintEntity.getUnitName());
            tokenDetails.setLevelCode(maintEntity.getLevelCode());
            tokenDetails.setParentUnitCode(maintEntity.getParentUnitCode());
            tokenDetails.setFirstName(user.getFirstName());
            tokenDetails.setShortName(user.getShortName());

            // Generate permanent token with role info
            Integer accessTokenTimeout = legalEntity.getAccessTokenTimeout() != null ? legalEntity.getAccessTokenTimeout() : 3600;
            String permanentToken = JwtTokenUtil.generatePermanentToken(
                    legalEntity, tokenDetails, roleCode, roleName, accessTokenTimeout);

            // Update session with permanent token
            var sessionOpt = userSessionRepository.findByLegalEntityCodeAndUserIdAndActiveTrue(
                    legalEntityCode, userId);
            if (sessionOpt.isPresent()) {
                UserSession session = sessionOpt.get();
                session.setAccessToken(permanentToken);
                userSessionRepository.save(session);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("token", permanentToken);
            result.put("roleCode", roleCode);
            result.put("roleName", roleName);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Token updated successfully");
            serviceStatus.setResult(result);

        } catch (Exception e) {
            logger.error("Update token details failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Update token details failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/getUserRolesAndDetails")
    public ServiceStatus getUserRolesAndDetails(@RequestBody Map<String, Object> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = (Integer) body.get("legalEntityCode");
            String userId = (String) body.get("userId");

            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (userOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User not found");
                return serviceStatus;
            }

            User user = userOpt.get();
            var roles = userService.getUserRoles(legalEntityCode, userId);

            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.put("roles", roles);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("User roles fetched successfully");
            serviceStatus.setResult(result);

        } catch (Exception e) {
            logger.error("Get user roles failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Get user roles failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping
    public ServiceStatus createUser(@RequestBody UserRegistrationDto userRegistrationDto) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.createUser(userRegistrationDto);
        } catch (Exception e) {
            logger.error("Create user failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Create user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/getAll")
    public ServiceStatus getAllUsers(@RequestParam Integer legalEntityCode,
                                    @RequestParam(defaultValue = "0") int start,
                                    @RequestParam(defaultValue = "10") int length,
                                    @RequestParam(defaultValue = "1") int draw) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.getAllUsers(legalEntityCode, start, length);
            serviceStatus.setDraw(draw);
        } catch (Exception e) {
            logger.error("Get all users failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Get all users failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/get")
    public ServiceStatus getUser(@RequestParam Integer legalEntityCode,
                                 @RequestParam String userId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.getUser(legalEntityCode, userId);
        } catch (Exception e) {
            logger.error("Get user failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Get user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping
    public ServiceStatus updateUser(@RequestBody User user) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.updateUser(user);
        } catch (Exception e) {
            logger.error("Update user failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Update user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @DeleteMapping("/deleteUserByID/{legalEntityCode}/{userId}/{makerId}")
    public ServiceStatus deleteUser(@PathVariable Integer legalEntityCode,
                                    @PathVariable String userId,
                                    @PathVariable String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.deleteUser(legalEntityCode, userId, makerId);
        } catch (Exception e) {
            logger.error("Delete user failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Delete user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/isUser/{legalEntityCode}/{userId}")
    public ServiceStatus isUser(@PathVariable Integer legalEntityCode,
                                @PathVariable String userId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            serviceStatus.setStatus("success");
            serviceStatus.setResult(userOpt.isPresent());
        } catch (Exception e) {
            logger.error("Check user existence failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Check user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/getAllActiveUsers")
    public ServiceStatus getAllActiveUsers(@RequestParam Integer legalEntityCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.getActiveUsers(legalEntityCode);
        } catch (Exception e) {
            logger.error("Get active users failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Get active users failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/validateUserWithIdandMobile")
    public ServiceStatus validateUserWithIdAndMobile(@RequestBody Map<String, Object> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Integer legalEntityCode = (Integer) body.get("legalEntityCode");
            String userId = (String) body.get("userId");
            String mobile = (String) body.get("mobile");

            var userOpt = userRepository.findByLegalEntityCodeAndUserId(legalEntityCode, userId);
            if (userOpt.isPresent() && userOpt.get().getMobile1().equals(mobile)) {
                serviceStatus.setStatus("success");
                serviceStatus.setMessage("User validated successfully");
                serviceStatus.setResult(userOpt.get());
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("User validation failed");
            }
        } catch (Exception e) {
            logger.error("Validate user failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Validate user failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PostMapping("/validateToken")
    public ServiceStatus validateToken(@RequestBody Map<String, String> body) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            String token = body.get("token");

            // Extract legal entity code from token to load the entity for validation
            String leCodeStr = JwtTokenUtil.getLeCodeFromJwt(token);
            if (leCodeStr == null) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Token is invalid or expired");
                return serviceStatus;
            }

            Integer legalEntityCode = Integer.parseInt(leCodeStr);
            var legalEntityOpt = maintLegalEntityRepository.findById(legalEntityCode);
            if (legalEntityOpt.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Token is invalid or expired");
                return serviceStatus;
            }

            boolean valid = JwtTokenUtil.validateJwt(token, legalEntityOpt.get());
            serviceStatus.setStatus(valid ? "success" : "failure");
            serviceStatus.setMessage(valid ? "Token is valid" : "Token is invalid or expired");
        } catch (Exception e) {
            logger.error("Token validation failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Token validation failed: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping("/resetPassword")
    public ServiceStatus resetPassword(@RequestBody ChangePasswordDto changePasswordDto) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            serviceStatus = userService.changePassword(changePasswordDto);
        } catch (Exception e) {
            logger.error("Reset password failed", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Reset password failed: " + e.getMessage());
        }
        return serviceStatus;
    }
}
