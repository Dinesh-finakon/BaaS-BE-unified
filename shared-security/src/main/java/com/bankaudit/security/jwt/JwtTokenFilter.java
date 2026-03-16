package com.bankaudit.security.jwt;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bankaudit.model.MaintLegalEntity;
import com.bankaudit.repository.MaintLegalEntityRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JwtTokenFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenFilter.class);

    private final MaintLegalEntityRepository maintLegalEntityRepository;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final List<String> PERMITTED_ENDPOINTS = Arrays.asList(
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**",
            "/api/user/healthCheck",
            "/api/user/login",
            "/api/users/forgot-password",
            "/api/users/validate-otp",
            "/api/user/validateUserWithIdandMobile",
            "/api/user/validateToken",
            "/api/user/resetPassword",
            "/api/user/updateTokenDetails",
            "/api/user/logout",
            "/api/user/getUserRolesAndDetails",
            "/api/user/refresh-token"
    );

    public JwtTokenFilter(MaintLegalEntityRepository maintLegalEntityRepository) {
        this.maintLegalEntityRepository = maintLegalEntityRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI().substring(request.getContextPath().length());

        // Skip filtering for OPTIONS requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Skip filtering for permitted endpoints
        if (isPermittedEndpoint(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract token from Authorization header or accessToken header
        String token = extractToken(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract legalEntityCode from JWT payload (without signature verification)
            String leCode = JwtTokenUtil.getLeCodeFromJwt(token);
            if (leCode == null) {
                sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid token: missing legal entity code");
                return;
            }

            // Load MaintLegalEntity
            MaintLegalEntity maintLegalEntity = maintLegalEntityRepository.findByLegalEntityCode(
                    Integer.parseInt(leCode));
            if (maintLegalEntity == null) {
                sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid token: legal entity not found");
                return;
            }

            // Validate JWT signature and expiry
            if (JwtTokenUtil.validateJwt(token, maintLegalEntity)) {
                String userId = JwtTokenUtil.getUserIdFromJwt(token);

                // Set authentication in SecurityContext
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.error("Error processing JWT token", e);
            // Do not block the request; let security config handle unauthorized access
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        // Try Authorization header first
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }

        // Fall back to accessToken header
        String accessToken = request.getHeader("accessToken");
        if (accessToken != null && !accessToken.isBlank()) {
            return accessToken;
        }

        return null;
    }

    private boolean isPermittedEndpoint(String requestPath) {
        return PERMITTED_ENDPOINTS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, requestPath));
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("success", false);
        responseMap.put("message", message);
        response.getWriter().write(objectMapper.writeValueAsString(responseMap));
    }
}
