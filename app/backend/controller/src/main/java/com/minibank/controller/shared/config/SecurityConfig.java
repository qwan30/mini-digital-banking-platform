package com.minibank.controller.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Skeleton Spring Security configuration.
 *
 * <p>Phase-1 baseline: stateless session, CSRF disabled (we are token-only),
 * everything permitted while M1.3 endpoints are still being wired. The full
 * route-based authorization rules and JWT filter are added in T1.3.8 once the
 * filter and provider exist.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Provide the password encoder used by authentication use cases.
     *
     * @return BCrypt password encoder with cost factor 10
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Cost 10 = ~0.1s/hash on a modern CPU — good balance between brute-force resistance and login latency.
        return new BCryptPasswordEncoder(10);
    }

    /**
     * Build the servlet security filter chain for stateless API requests.
     *
     * @param http Spring Security HTTP builder for the servlet stack
     * @return configured stateless security filter chain
     * @throws Exception if Spring Security cannot build the filter chain
     */
    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
