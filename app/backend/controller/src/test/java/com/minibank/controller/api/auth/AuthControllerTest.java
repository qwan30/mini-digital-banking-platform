package com.minibank.controller.api.auth;

import com.minibank.application.user.AuthService;
import com.minibank.application.user.TokenResponse;
import com.minibank.application.user.UserResponse;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ConflictException;
import com.minibank.domain.shared.error.ErrorCode;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        AuthController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired MockMvc mvc;
    @MockBean AuthService authService;

    @Test
    void registerReturns201WithEnvelope() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(authService.register(ArgumentMatchers.any()))
            .thenReturn(new UserResponse(id, "alice@example.com", "Alice", Instant.parse("2026-05-01T10:00:00Z")));

        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"Secret123","fullName":"Alice"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.email").value("alice@example.com"))
            .andExpect(jsonPath("$.data.fullName").value("Alice"))
            .andExpect(jsonPath("$.data.userId").value(id.toString()));
    }

    @Test
    void registerReturns409OnDuplicateEmail() throws Exception {
        Mockito.when(authService.register(ArgumentMatchers.any()))
            .thenThrow(new ConflictException("dup"));

        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"Secret123","fullName":"Alice"}
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    void registerReturns400OnValidationFailure() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"not-an-email","password":"short","fullName":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.error.details").isArray());
    }

    @Test
    void loginReturns200WithBearerToken() throws Exception {
        Mockito.when(authService.login(ArgumentMatchers.any()))
            .thenReturn(new TokenResponse("jwt-token", "Bearer", 3600, "refresh-token"));

        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"Secret123"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accessToken").value("jwt-token"))
            .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.data.expiresIn").value(3600))
            .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"));
    }

    @Test
    void loginReturns401ForInvalidCredentials() throws Exception {
        Mockito.when(authService.login(ArgumentMatchers.any()))
            .thenThrow(new BusinessRuleException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password"));

        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"bad"}
                    """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void loginReturns400OnValidationFailure() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"","password":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void refreshReturns200WithRotatedTokens() throws Exception {
        Mockito.when(authService.refresh(ArgumentMatchers.any()))
            .thenReturn(new TokenResponse("new-jwt-token", "Bearer", 3600, "new-refresh-token"));

        mvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"refreshToken":"old-refresh-token"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accessToken").value("new-jwt-token"))
            .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.data.expiresIn").value(3600))
            .andExpect(jsonPath("$.data.refreshToken").value("new-refresh-token"));
    }

    @Test
    void refreshReturns401ForInvalidRefreshToken() throws Exception {
        Mockito.when(authService.refresh(ArgumentMatchers.any()))
            .thenThrow(new BusinessRuleException(ErrorCode.UNAUTHORIZED, "Invalid refresh token"));

        mvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"refreshToken":"bad-refresh-token"}
                    """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void logoutReturns204ForValidRefreshToken() throws Exception {
        mvc.perform(post("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"refreshToken":"logout-refresh-token"}
                    """))
            .andExpect(status().isNoContent());

        Mockito.verify(authService).logout(ArgumentMatchers.any());
    }

    @Test
    void logoutReturns401ForInvalidRefreshToken() throws Exception {
        Mockito.doThrow(new BusinessRuleException(ErrorCode.UNAUTHORIZED, "Invalid refresh token"))
            .when(authService).logout(ArgumentMatchers.any());

        mvc.perform(post("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"refreshToken":"bad-refresh-token"}
                    """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }
}
