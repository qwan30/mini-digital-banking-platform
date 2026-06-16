package com.minibank.controller.shared.config;

import com.minibank.controller.shared.security.JwtAuthFilter;
import com.minibank.controller.shared.security.JwtAuthenticationEntryPoint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security configuration for the Mini Bank API.
 *
 * <p>Stateless, token-only security chain. CSRF is disabled because
 * the API uses bearer tokens (no cookies). Public routes are explicitly
 * whitelisted; everything else requires a valid JWT.</p>
 *
 * <p>The {@link JwtAuthFilter} is registered before
 * {@link UsernamePasswordAuthenticationFilter} to parse and validate the
 * {@code Authorization: Bearer ...} header on every request. Invalid or
 * missing tokens result in a standard {@code ApiError} envelope returned
 * by the {@link JwtAuthenticationEntryPoint}.</p>
 *
 * @see JwtAuthFilter
 * @see JwtAuthenticationEntryPoint
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    /**
     * Create security configuration with the JWT filter and entry point.
     *
     * @param jwtAuthFilter            filter that extracts and validates bearer tokens
     * @param authenticationEntryPoint entry point that produces standard 401 envelopes
     */
    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          JwtAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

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

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "X-Correlation-Id",
            "X-Idempotency-Key"));
        configuration.setExposedHeaders(List.of("X-Correlation-Id"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Build the servlet security filter chain for stateless API requests.
     *
     * <p>Public endpoints:</p>
     * <ul>
     *   <li>{@code POST /api/v1/auth/register}</li>
     *   <li>{@code POST /api/v1/auth/login}</li>
     *   <li>{@code POST /api/v1/auth/refresh}</li>
     *   <li>{@code POST /api/v1/auth/logout}</li>
     *   <li>{@code GET  /actuator/health}</li>
     * </ul>
     *
     * <p>Admin routes require {@code ROLE_ADMIN}. All other routes require an authenticated JWT.</p>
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
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/api/v1/auth/refresh",
                    "/api/v1/auth/logout").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
