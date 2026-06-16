package com.minibank.controller.api.account;

import com.minibank.application.account.AccountResponse;
import com.minibank.application.account.AccountService;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for account endpoints (T1.4.5, T1.4.6, T1.4.7).
 */
@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        AccountController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class AccountControllerTest {

    @Autowired MockMvc mvc;
    @MockBean AccountService accountService;

    // ─── POST /api/v1/accounts ───

    @Test
    void createReturns201WithAccountEnvelope() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Mockito.when(accountService.createAccount(any()))
            .thenReturn(new AccountResponse(accountId, userId, "ACC-A1B2C3D4E5F6",
                BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()));

        mvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currency\":\"VND\"}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.accountId").value(accountId.toString()))
            .andExpect(jsonPath("$.data.accountNumber").value("ACC-A1B2C3D4E5F6"))
            .andExpect(jsonPath("$.data.balance").value(0))
            .andExpect(jsonPath("$.data.currency").value("VND"))
            .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createWithNullBodyDefaultsToVnd() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(accountService.createAccount(any()))
            .thenReturn(new AccountResponse(UUID.randomUUID(), userId, "ACC-XYZ",
                BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()));

        mvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.currency").value("VND"));
    }

    // ─── GET /api/v1/accounts ───

    @Test
    void listReturns200WithOwnedAccounts() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(accountService.listAccounts(userId))
            .thenReturn(List.of(
                new AccountResponse(UUID.randomUUID(), userId, "ACC-001",
                    BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()),
                new AccountResponse(UUID.randomUUID(), userId, "ACC-002",
                    new BigDecimal("100.0000"), CurrencyCode.VND, AccountType.SAVINGS, AccountStatus.ACTIVE, Instant.now())));

        mvc.perform(get("/api/v1/accounts")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].accountNumber").value("ACC-001"))
            .andExpect(jsonPath("$.data[1].accountNumber").value("ACC-002"));
    }

    // ─── GET /api/v1/accounts/{id} ───

    @Test
    void getByIdReturns200ForOwner() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Mockito.when(accountService.getAccount(eq(accountId), eq(userId)))
            .thenReturn(new AccountResponse(accountId, userId, "ACC-OWN",
                BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()));

        mvc.perform(get("/api/v1/accounts/{id}", accountId)
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accountId").value(accountId.toString()));
    }

    @Test
    void getByIdReturns403ForNonOwner() throws Exception {
        UUID accountId = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();
        Mockito.when(accountService.getAccount(eq(accountId), eq(callerId)))
            .thenThrow(new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied"));

        mvc.perform(get("/api/v1/accounts/{id}", accountId)
                .with(request -> { request.setUserPrincipal(auth(callerId)); return request; }))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }

    @Test
    void getByIdReturns404ForMissing() throws Exception {
        UUID accountId = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();
        Mockito.when(accountService.getAccount(eq(accountId), eq(callerId)))
            .thenThrow(new NotFoundException("Account not found"));

        mvc.perform(get("/api/v1/accounts/{id}", accountId)
                .with(request -> { request.setUserPrincipal(auth(callerId)); return request; }))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    // ── Wave 2.1 — Account Type in API ──

    @Test
    void createWithExplicitSavingsReturnsAccountType() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Mockito.when(accountService.createAccount(any()))
            .thenReturn(new AccountResponse(accountId, userId, "ACC-SAV001",
                BigDecimal.ZERO, CurrencyCode.VND, AccountType.SAVINGS, AccountStatus.ACTIVE, Instant.now()));

        mvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currency\":\"VND\",\"accountType\":\"SAVINGS\"}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.accountType").value("SAVINGS"));
    }

    @Test
    void createWithNoAccountTypeDefaultsToChecking() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(accountService.createAccount(any()))
            .thenReturn(new AccountResponse(UUID.randomUUID(), userId, "ACC-DEF001",
                BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()));

        mvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currency\":\"VND\"}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.accountType").value("CHECKING"));
    }

    @Test
    void listIncludesAccountTypeInResponse() throws Exception {
        UUID userId = UUID.randomUUID();
        Mockito.when(accountService.listAccounts(userId))
            .thenReturn(List.of(
                new AccountResponse(UUID.randomUUID(), userId, "ACC-CHK",
                    BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now()),
                new AccountResponse(UUID.randomUUID(), userId, "ACC-SAV",
                    BigDecimal.ZERO, CurrencyCode.VND, AccountType.SAVINGS, AccountStatus.ACTIVE, Instant.now())));

        mvc.perform(get("/api/v1/accounts")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].accountType").value("CHECKING"))
            .andExpect(jsonPath("$.data[1].accountType").value("SAVINGS"));
    }

    private static UsernamePasswordAuthenticationToken auth(UUID userId) {
        return new UsernamePasswordAuthenticationToken(
            userId.toString(), null,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
