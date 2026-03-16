package com.bankaudit.security.jwt;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import com.bankaudit.dto.GetTokenDetailsDTO;
import com.bankaudit.model.MaintEntity;
import com.bankaudit.model.MaintLegalEntity;
import com.bankaudit.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtTokenUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JwtTokenUtil() {
        // utility class
    }

    // ------------------------------------------------------------------ token generation

    public static String generateTemporaryToken(MaintLegalEntity maintLegalEntity,
                                                User user,
                                                MaintEntity maintEntity,
                                                Integer expirationSeconds) {
        Date now = new Date();
        Date expirationTime = new Date(now.getTime() + (expirationSeconds * 1000L));
        SecretKey key = getSigningKey(maintLegalEntity.getJwtSecret());

        return Jwts.builder()
                .claim("userId", user.getUserId())
                .claim("legalEntityCode", maintLegalEntity.getLegalEntityCode())
                .claim("unitCode", user.getUnitCode())
                .claim("unitName", maintEntity.getUnitName())
                .claim("levelCode", maintEntity.getLevelCode())
                .claim("parentUnitCode", maintEntity.getParentUnitCode())
                .claim("firstName", user.getFirstName())
                .claim("lastName", user.getLastName())
                .claim("middleName", user.getMiddleName())
                .claim("shortName", user.getShortName())
                .claim("legalEntityName", maintLegalEntity.getLegalEntityName())
                .issuedAt(now)
                .expiration(expirationTime)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public static String generateRefreshToken(MaintLegalEntity maintLegalEntity,
                                              User user,
                                              MaintEntity maintEntity,
                                              int expiryInSeconds) {
        Date now = new Date();
        Date expirationTime = new Date(now.getTime() + (expiryInSeconds * 1000L));
        SecretKey key = getSigningKey(maintLegalEntity.getJwtSecret());

        return Jwts.builder()
                .claim("userId", user.getUserId())
                .claim("legalEntityCode", maintLegalEntity.getLegalEntityCode())
                .claim("unitCode", user.getUnitCode())
                .claim("unitName", maintEntity.getUnitName())
                .claim("levelCode", maintEntity.getLevelCode())
                .claim("parentUnitCode", maintEntity.getParentUnitCode())
                .claim("firstName", user.getFirstName())
                .claim("lastName", user.getLastName())
                .claim("middleName", user.getMiddleName())
                .claim("shortName", user.getShortName())
                .claim("legalEntityName", maintLegalEntity.getLegalEntityName())
                .issuedAt(now)
                .expiration(expirationTime)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public static String generatePermanentToken(MaintLegalEntity maintLegalEntity,
                                                GetTokenDetailsDTO tokenDetails,
                                                String roleCode,
                                                String roleName,
                                                Integer expirationSeconds) {
        Date now = new Date();
        Date expirationTime = new Date(now.getTime() + (expirationSeconds * 1000L));
        SecretKey key = getSigningKey(maintLegalEntity.getJwtSecret());

        return Jwts.builder()
                .claim("userId", tokenDetails.getUserId())
                .claim("legalEntityCode", tokenDetails.getLegalEntityCode())
                .claim("unitCode", tokenDetails.getUnitCode())
                .claim("unitName", tokenDetails.getUnitName())
                .claim("levelCode", tokenDetails.getLevelCode())
                .claim("parentUnitCode", tokenDetails.getParentUnitCode())
                .claim("roleName", roleName)
                .claim("roleCode", roleCode)
                .claim("firstName", tokenDetails.getFirstName())
                .claim("shortName", tokenDetails.getShortName())
                .claim("legalEntityName", maintLegalEntity.getLegalEntityName())
                .issuedAt(now)
                .expiration(expirationTime)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    // ------------------------------------------------------------------ validation

    public static boolean validateJwt(String jwt, MaintLegalEntity maintLegalEntity) {
        try {
            SecretKey key = getSigningKey(maintLegalEntity.getJwtSecret());
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jwt);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ------------------------------------------------------------------ unsigned claim extraction

    public static String getUserIdFromJwt(String jwt) {
        Claims claims = parseUnsignedClaims(jwt);
        if (claims != null && claims.containsKey("userId") && claims.get("userId") != null) {
            return String.valueOf(claims.get("userId"));
        }
        return null;
    }

    public static String getLeCodeFromJwt(String jwt) {
        Claims claims = parseUnsignedClaims(jwt);
        if (claims != null && claims.containsKey("legalEntityCode") && claims.get("legalEntityCode") != null) {
            return String.valueOf(claims.get("legalEntityCode"));
        }
        return null;
    }

    public static String getUnitCodeFromJwt(String jwt) {
        Claims claims = parseUnsignedClaims(jwt);
        if (claims != null && claims.containsKey("unitCode") && claims.get("unitCode") != null) {
            return String.valueOf(claims.get("unitCode"));
        }
        return null;
    }

    public static String getRoleCodeFromJwt(String jwt) {
        Claims claims = parseUnsignedClaims(jwt);
        if (claims != null && claims.containsKey("roleCode") && claims.get("roleCode") != null) {
            return String.valueOf(claims.get("roleCode"));
        }
        return null;
    }

    public static Claims decodeJwt(String jwtToken) {
        return parseUnsignedClaims(jwtToken);
    }

    public static GetTokenDetailsDTO getTokenDetails(Claims claims) {
        GetTokenDetailsDTO tokenDetails = new GetTokenDetailsDTO();
        tokenDetails.setUserId(getClaimAsString(claims, "userId"));
        tokenDetails.setLegalEntityCode(getClaimAsInteger(claims, "legalEntityCode"));
        tokenDetails.setLegalEntityName(getClaimAsString(claims, "legalEntityName"));
        tokenDetails.setUnitCode(getClaimAsString(claims, "unitCode"));
        tokenDetails.setUnitName(getClaimAsString(claims, "unitName"));
        tokenDetails.setRoleCode(getClaimAsString(claims, "roleCode"));
        tokenDetails.setRoleName(getClaimAsString(claims, "roleName"));
        tokenDetails.setLevelCode(getClaimAsString(claims, "levelCode"));
        tokenDetails.setParentUnitCode(getClaimAsString(claims, "parentUnitCode"));
        tokenDetails.setFirstName(getClaimAsString(claims, "firstName"));
        tokenDetails.setShortName(getClaimAsString(claims, "shortName"));
        tokenDetails.setLoginTime(convertToLocalDateTime(claims.getIssuedAt()));
        tokenDetails.setTokenExpirationTime(convertToLocalDateTime(claims.getExpiration()));
        return tokenDetails;
    }

    // ------------------------------------------------------------------ internal helpers

    /**
     * Parse JWT claims without signature verification by Base64-decoding the payload (middle) part.
     * This is needed because JJWT 0.12.x removed the unsigned parsing methods.
     */
    @SuppressWarnings("unchecked")
    private static Claims parseUnsignedClaims(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), java.nio.charset.StandardCharsets.UTF_8);
            java.util.Map<String, Object> map = OBJECT_MAPPER.readValue(payload, java.util.Map.class);
            return Jwts.claims().add(map).build();
        } catch (Exception e) {
            return null;
        }
    }

    private static SecretKey getSigningKey(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String getClaimAsString(Claims claims, String key) {
        if (claims == null || !claims.containsKey(key) || claims.get(key) == null) {
            return null;
        }
        return String.valueOf(claims.get(key));
    }

    private static Integer getClaimAsInteger(Claims claims, String key) {
        if (claims == null || !claims.containsKey(key) || claims.get(key) == null) {
            return null;
        }
        Object value = claims.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDateTime convertToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        Instant instant = date.toInstant();
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
