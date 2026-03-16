package com.bankaudit.security.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.bankaudit.repository.MaintLegalEntityRepository;
import com.bankaudit.security.jwt.JwtTokenFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PERMITTED_ENDPOINTS = {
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
    };

    private final MaintLegalEntityRepository maintLegalEntityRepository;

    public SecurityConfig(MaintLegalEntityRepository maintLegalEntityRepository) {
        this.maintLegalEntityRepository = maintLegalEntityRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PERMITTED_ENDPOINTS).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public JwtTokenFilter jwtTokenFilter() {
        return new JwtTokenFilter(maintLegalEntityRepository);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new SHA256PasswordEncoder();
    }

    /**
     * Security configuration that permits all requests -- useful for development/testing.
     */
    @Configuration
    @ConditionalOnProperty(name = "security.mode", havingValue = "permit-all")
    public static class PermitAllSecurityConfig {

        @Bean
        public SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
            http
                    .cors(Customizer.withDefaults())
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
    }
}
