package com.bankaudit.security;

import com.bankaudit.dto.GetTokenDetailsDTO;
import com.bankaudit.model.MaintEntity;
import com.bankaudit.model.MaintLegalEntity;
import com.bankaudit.model.User;
import com.bankaudit.security.jwt.JwtTokenUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

    private MaintLegalEntity legalEntity;
    private User user;
    private MaintEntity maintEntity;

    // JWT secret must be at least 32 bytes for HS256
    private static final String JWT_SECRET = "test-jwt-secret-key-that-is-at-least-32-bytes!!";

    @BeforeEach
    void setUp() {
        legalEntity = new MaintLegalEntity();
        legalEntity.setLegalEntityCode(1);
        legalEntity.setLegalEntityName("Test Bank");
        legalEntity.setJwtSecret(JWT_SECRET);
        legalEntity.setAccessTokenTimeout(3600);
        legalEntity.setRefreshTokenTimeout(86400);

        user = new User();
        user.setLegalEntityCode(1);
        user.setUserId("testuser");
        user.setUnitCode("U001");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setMiddleName("M");
        user.setShortName("TU");

        maintEntity = new MaintEntity();
        maintEntity.setUnitName("Test Unit");
        maintEntity.setLevelCode("L1");
        maintEntity.setParentUnitCode("ROOT");
    }

    @Test
    void testGenerateTemporaryToken() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        // Token should have 3 parts (header.payload.signature)
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length);
    }

    @Test
    void testGenerateTemporaryToken_ContainsCorrectClaims() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        String userId = JwtTokenUtil.getUserIdFromJwt(token);
        String leCode = JwtTokenUtil.getLeCodeFromJwt(token);
        String unitCode = JwtTokenUtil.getUnitCodeFromJwt(token);

        assertEquals("testuser", userId);
        assertEquals("1", leCode);
        assertEquals("U001", unitCode);
    }

    @Test
    void testGenerateRefreshToken() {
        String token = JwtTokenUtil.generateRefreshToken(legalEntity, user, maintEntity, 86400);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        String userId = JwtTokenUtil.getUserIdFromJwt(token);
        assertEquals("testuser", userId);
    }

    @Test
    void testGeneratePermanentToken() {
        GetTokenDetailsDTO tokenDetails = new GetTokenDetailsDTO();
        tokenDetails.setUserId("testuser");
        tokenDetails.setLegalEntityCode(1);
        tokenDetails.setUnitCode("U001");
        tokenDetails.setUnitName("Test Unit");
        tokenDetails.setLevelCode("L1");
        tokenDetails.setParentUnitCode("ROOT");
        tokenDetails.setFirstName("Test");
        tokenDetails.setShortName("TU");

        String token = JwtTokenUtil.generatePermanentToken(
            legalEntity, tokenDetails, "ROLE_ADMIN", "Administrator", 7200);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        String roleCode = JwtTokenUtil.getRoleCodeFromJwt(token);
        assertEquals("ROLE_ADMIN", roleCode);
    }

    @Test
    void testValidateJwt_Valid() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        boolean valid = JwtTokenUtil.validateJwt(token, legalEntity);

        assertTrue(valid);
    }

    @Test
    void testValidateJwt_InvalidSignature() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        MaintLegalEntity wrongEntity = new MaintLegalEntity();
        wrongEntity.setJwtSecret("different-secret-key-that-is-at-least-32-bytes!!");

        boolean valid = JwtTokenUtil.validateJwt(token, wrongEntity);

        assertFalse(valid);
    }

    @Test
    void testValidateJwt_MalformedToken() {
        boolean valid = JwtTokenUtil.validateJwt("not.a.valid.token", legalEntity);

        assertFalse(valid);
    }

    @Test
    void testValidateJwt_ExpiredToken() {
        // Generate a token that expires immediately (0 seconds)
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 0);

        // Token should be invalid because it is already expired
        boolean valid = JwtTokenUtil.validateJwt(token, legalEntity);

        assertFalse(valid);
    }

    @Test
    void testGetUserIdFromJwt() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        String userId = JwtTokenUtil.getUserIdFromJwt(token);

        assertEquals("testuser", userId);
    }

    @Test
    void testGetLeCodeFromJwt() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        String leCode = JwtTokenUtil.getLeCodeFromJwt(token);

        assertEquals("1", leCode);
    }

    @Test
    void testGetUnitCodeFromJwt() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        String unitCode = JwtTokenUtil.getUnitCodeFromJwt(token);

        assertEquals("U001", unitCode);
    }

    @Test
    void testGetRoleCodeFromJwt_TemporaryToken() {
        // Temporary tokens do not contain roleCode
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        String roleCode = JwtTokenUtil.getRoleCodeFromJwt(token);

        assertNull(roleCode);
    }

    @Test
    void testDecodeJwt() {
        String token = JwtTokenUtil.generateTemporaryToken(legalEntity, user, maintEntity, 3600);

        Claims claims = JwtTokenUtil.decodeJwt(token);

        assertNotNull(claims);
        assertEquals("testuser", claims.get("userId"));
        assertEquals(1, claims.get("legalEntityCode"));
    }

    @Test
    void testGetTokenDetails() {
        GetTokenDetailsDTO details = new GetTokenDetailsDTO();
        details.setUserId("testuser");
        details.setLegalEntityCode(1);
        details.setUnitCode("U001");
        details.setUnitName("Test Unit");
        details.setLevelCode("L1");
        details.setParentUnitCode("ROOT");
        details.setFirstName("Test");
        details.setShortName("TU");

        String token = JwtTokenUtil.generatePermanentToken(
            legalEntity, details, "ROLE_ADMIN", "Administrator", 7200);

        Claims claims = JwtTokenUtil.decodeJwt(token);
        GetTokenDetailsDTO result = JwtTokenUtil.getTokenDetails(claims);

        assertNotNull(result);
        assertEquals("testuser", result.getUserId());
        assertEquals(1, result.getLegalEntityCode());
        assertEquals("ROLE_ADMIN", result.getRoleCode());
        assertEquals("Administrator", result.getRoleName());
    }

    @Test
    void testGetUserIdFromJwt_InvalidToken() {
        String userId = JwtTokenUtil.getUserIdFromJwt("invalid");

        assertNull(userId);
    }

    @Test
    void testGetLeCodeFromJwt_InvalidToken() {
        String leCode = JwtTokenUtil.getLeCodeFromJwt("invalid");

        assertNull(leCode);
    }
}
