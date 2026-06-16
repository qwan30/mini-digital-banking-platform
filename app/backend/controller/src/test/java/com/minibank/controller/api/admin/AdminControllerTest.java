package com.minibank.controller.api.admin;

import com.minibank.application.admin.AdminAccountResponse;
import com.minibank.application.admin.AdminAccountStatusResponse;
import com.minibank.application.admin.AdminService;
import com.minibank.application.admin.AdminUserResponse;
import com.minibank.application.security.JwtProvider;
import com.minibank.controller.shared.config.SecurityConfig;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.controller.shared.security.JwtAuthFilter;
import com.minibank.controller.shared.security.JwtAuthenticationEntryPoint;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.user.UserStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        AdminController.class,
        SecurityConfig.class,
        JwtAuthFilter.class,
        JwtAuthenticationEntryPoint.class,
        GlobalExceptionHandler.class,
        JwtProvider.class
    },
    properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.jwt.expiry-seconds=3600"
    })
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired MockMvc mvc;
    @Autowired JwtProvider jwtProvider;
    @MockBean AdminService adminService;

    @Test
    void listUsersAsAdminReturns200WithUserList() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(adminService.listUsers())
            .thenReturn(List.of(new AdminUserResponse(
                userId,
                "customer@example.com",
                "Customer User",
                UserStatus.ACTIVE,
                Instant.parse("2026-05-01T10:00:00Z"))));

        mvc.perform(get("/api/v1/admin/users")
                .header("Authorization", "Bearer " + token("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].userId").value(userId.toString()))
            .andExpect(jsonPath("$.data[0].email").value("customer@example.com"))
            .andExpect(jsonPath("$.data[0].status").value("ACTIVE"));
    }

    @Test
    void listUsersAsCustomerReturns403() throws Exception {
        mvc.perform(get("/api/v1/admin/users")
                .header("Authorization", "Bearer " + token("USER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void listAccountsAsAdminReturns200() throws Exception {
        UUID accountId = UUID.randomUUID();
        Mockito.when(adminService.listAccounts())
            .thenReturn(List.of(new AdminAccountResponse(
                accountId,
                UUID.randomUUID(),
                "ACC-ADMIN",
                new BigDecimal("100.0000"),
                CurrencyCode.VND,
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Instant.parse("2026-05-01T10:00:00Z"))));

        mvc.perform(get("/api/v1/admin/accounts")
                .header("Authorization", "Bearer " + token("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].accountId").value(accountId.toString()))
            .andExpect(jsonPath("$.data[0].status").value("ACTIVE"));
    }

    @Test
    void changeAccountStatusAsAdminReturns200WithAuditReason() throws Exception {
        UUID adminId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Mockito.when(adminService.changeAccountStatus(any()))
            .thenReturn(new AdminAccountStatusResponse(
                accountId,
                AccountStatus.FROZEN,
                adminId,
                "Risk review",
                Instant.parse("2026-05-01T10:00:00Z")));

        mvc.perform(patch("/api/v1/admin/accounts/{accountId}/status", accountId)
                .header("Authorization", "Bearer " + jwtProvider.issueToken(adminId, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"FROZEN\",\"reason\":\"Risk review\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accountId").value(accountId.toString()))
            .andExpect(jsonPath("$.data.status").value("FROZEN"))
            .andExpect(jsonPath("$.data.actorId").value(adminId.toString()))
            .andExpect(jsonPath("$.data.reason").value("Risk review"));
    }

    @Test
    void changeAccountStatusAsAdminWithoutReasonReturns400() throws Exception {
        mvc.perform(patch("/api/v1/admin/accounts/{accountId}/status", UUID.randomUUID())
                .header("Authorization", "Bearer " + token("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"FROZEN\",\"reason\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    private String token(String role) {
        return jwtProvider.issueToken(UUID.randomUUID(), role);
    }
}
