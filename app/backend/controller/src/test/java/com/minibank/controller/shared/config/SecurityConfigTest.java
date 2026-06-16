package com.minibank.controller.shared.config;

import com.minibank.application.security.JwtProvider;
import com.minibank.controller.shared.security.JwtAuthFilter;
import com.minibank.controller.shared.security.JwtAuthenticationEntryPoint;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Security integration tests for the JWT filter chain ({@code T1.3.8}).
 *
 * <p>Verifies:</p>
 * <ul>
 *   <li>{@code /auth/register}, {@code /auth/login}, refresh/logout, and {@code /actuator/health} are public</li>
 *   <li>Protected endpoints return {@code 401 UNAUTHORIZED} envelope without token</li>
 *   <li>Malformed and expired tokens return {@code 401 UNAUTHORIZED} envelope</li>
 *   <li>Valid tokens populate the {@code SecurityContext} with the correct principal</li>
 * </ul>
 */
@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        SecurityConfig.class,
        JwtAuthFilter.class,
        JwtAuthenticationEntryPoint.class,
        SecurityConfigTest.ProbeController.class,
        JwtProvider.class
    },
    properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.jwt.expiry-seconds=3600"
    })
@AutoConfigureMockMvc
class SecurityConfigTest {

    private static final String SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Autowired MockMvc mvc;
    @Autowired JwtProvider jwtProvider;

    @Test
    void authRegisterLoginRefreshLogoutAndHealthArePublic() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/logout").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
        mvc.perform(get("/actuator/health"))
            .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutTokenReturns401Envelope() throws Exception {
        mvc.perform(get("/api/v1/protected/probe"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void protectedEndpointWithMalformedTokenReturns401Envelope() throws Exception {
        mvc.perform(get("/api/v1/protected/probe")
                .header("Authorization", "Bearer not-a-jwt"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void protectedEndpointWithExpiredTokenReturns401Envelope() throws Exception {
        mvc.perform(get("/api/v1/protected/probe")
                .header("Authorization", "Bearer " + expiredToken()))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void protectedEndpointWithValidTokenReturnsPrincipal() throws Exception {
        UUID userId = UUID.randomUUID();
        String token = jwtProvider.issueToken(userId, "USER");

        mvc.perform(get("/api/v1/protected/probe")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.principal").value(userId.toString()));
    }

    @Test
    void adminEndpointWithCustomerTokenReturns403() throws Exception {
        String token = jwtProvider.issueToken(UUID.randomUUID(), "USER");

        mvc.perform(get("/api/v1/admin/probe")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpointWithAdminTokenReturns200() throws Exception {
        UUID adminId = UUID.randomUUID();
        String token = jwtProvider.issueToken(adminId, "ADMIN");

        mvc.perform(get("/api/v1/admin/probe")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.principal").value(adminId.toString()));
    }

    @Test
    void corsPreflightFromFrontendOriginIsAllowed() throws Exception {
        mvc.perform(options("/api/v1/auth/register")
                .header("Origin", "http://127.0.0.1:13000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type,x-correlation-id"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:13000"))
            .andExpect(header().string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("POST")));
    }

    private static String expiredToken() {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(UUID.randomUUID().toString())
            .claim("role", "USER")
            .issuedAt(Date.from(now.minusSeconds(2)))
            .expiration(Date.from(now.minusSeconds(1)))
            .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)))
            .compact();
    }

    @RestController
    static class ProbeController {

        @PostMapping("/api/v1/auth/register")
        Map<String, String> register() {
            return Map.of("status", "public");
        }

        @PostMapping("/api/v1/auth/login")
        Map<String, String> login() {
            return Map.of("status", "public");
        }

        @PostMapping("/api/v1/auth/refresh")
        Map<String, String> refresh() {
            return Map.of("status", "public");
        }

        @PostMapping("/api/v1/auth/logout")
        Map<String, String> logout() {
            return Map.of("status", "public");
        }

        @GetMapping("/actuator/health")
        Map<String, String> health() {
            return Map.of("status", "UP");
        }

        @GetMapping("/api/v1/protected/probe")
        Map<String, String> protectedProbe(Authentication authentication) {
            return Map.of("principal", authentication.getName());
        }

        @GetMapping("/api/v1/admin/probe")
        Map<String, String> adminProbe(Authentication authentication) {
            return Map.of("principal", authentication.getName());
        }
    }
}
