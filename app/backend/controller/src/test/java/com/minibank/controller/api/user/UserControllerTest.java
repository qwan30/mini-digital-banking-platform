package com.minibank.controller.api.user;

import com.minibank.application.user.UserResponse;
import com.minibank.application.user.UserService;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.domain.shared.error.NotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for {@code GET /api/v1/users/me} (T1.3.9).
 *
 * <p>Security is excluded; authorization is tested in {@code SecurityConfigTest}.</p>
 */
@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        UserController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired MockMvc mvc;
    @MockBean UserService userService;

    @Test
    void meReturns200WithProfileEnvelope() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(userService.getProfile(userId))
            .thenReturn(new UserResponse(userId, "alice@example.com", "Alice", Instant.parse("2026-05-01T10:00:00Z")));

        mvc.perform(get("/api/v1/users/me")
                .with(request -> {
                    request.setUserPrincipal(authentication(userId));
                    return request;
                }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.userId").value(userId.toString()))
            .andExpect(jsonPath("$.data.email").value("alice@example.com"))
            .andExpect(jsonPath("$.data.fullName").value("Alice"))
            .andExpect(jsonPath("$.data.createdAt").exists());
    }

    @Test
    void meReturns404WhenUserNotFound() throws Exception {
        Mockito.when(userService.getProfile(any()))
            .thenThrow(new NotFoundException("User not found"));

        UUID userId = UUID.randomUUID();
        mvc.perform(get("/api/v1/users/me")
                .with(request -> {
                    request.setUserPrincipal(authentication(userId));
                    return request;
                }))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void responseDoesNotContainPasswordFields() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(userService.getProfile(userId))
            .thenReturn(new UserResponse(userId, "alice@example.com", "Alice", Instant.parse("2026-05-01T10:00:00Z")));

        mvc.perform(get("/api/v1/users/me")
                .with(request -> {
                    request.setUserPrincipal(authentication(userId));
                    return request;
                }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.password").doesNotExist())
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    private static UsernamePasswordAuthenticationToken authentication(UUID userId) {
        return new UsernamePasswordAuthenticationToken(
            userId.toString(), null,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
