package com.minibank.controller.api.transaction;

import com.minibank.application.transaction.TransactionResponse;
import com.minibank.application.transaction.TransactionService;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.transaction.TransactionType;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for deposit/withdraw endpoints (T1.5.5, T1.5.7).
 */
@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        TransactionController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class TransactionControllerTest {

    @Autowired MockMvc mvc;
    @MockBean TransactionService transactionService;

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();

    // ─── Deposit ───

    @Test
    void depositReturns200WithTransaction() throws Exception {
        Mockito.when(transactionService.deposit(any()))
            .thenReturn(new TransactionResponse(
                UUID.randomUUID(), accountId, TransactionType.DEPOSIT,
                new BigDecimal("500.00"), BigDecimal.ZERO, new BigDecimal("500.00"),
                "Deposit", Instant.now()));

        mvc.perform(post("/api/v1/accounts/{id}/deposit", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":500.00}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.type").value("DEPOSIT"))
            .andExpect(jsonPath("$.data.balanceAfter").value(500.00));
    }

    @Test
    void depositReturns400ForMissingAmount() throws Exception {
        mvc.perform(post("/api/v1/accounts/{id}/deposit", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void depositReturns404ForMissingAccount() throws Exception {
        Mockito.when(transactionService.deposit(any()))
            .thenThrow(new NotFoundException("Account not found"));

        mvc.perform(post("/api/v1/accounts/{id}/deposit", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":100}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isNotFound());
    }

    // ─── Withdraw ───

    @Test
    void withdrawReturns200WithTransaction() throws Exception {
        Mockito.when(transactionService.withdraw(any()))
            .thenReturn(new TransactionResponse(
                UUID.randomUUID(), accountId, TransactionType.WITHDRAW,
                new BigDecimal("200.00"), new BigDecimal("500.00"), new BigDecimal("300.00"),
                "Withdrawal", Instant.now()));

        mvc.perform(post("/api/v1/accounts/{id}/withdraw", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":200.00}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.type").value("WITHDRAW"))
            .andExpect(jsonPath("$.data.balanceAfter").value(300.00));
    }

    @Test
    void withdrawReturns422ForInsufficientBalance() throws Exception {
        Mockito.when(transactionService.withdraw(any()))
            .thenThrow(new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE, "Insufficient balance"));

        mvc.perform(post("/api/v1/accounts/{id}/withdraw", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":9999}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.error.code").value("INSUFFICIENT_BALANCE"));
    }

    @Test
    void withdrawReturns403ForNonOwner() throws Exception {
        Mockito.when(transactionService.withdraw(any()))
            .thenThrow(new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied"));

        mvc.perform(post("/api/v1/accounts/{id}/withdraw", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":10}")
                .with(request -> { request.setUserPrincipal(auth(userId)); return request; }))
            .andExpect(status().isForbidden());
    }

    private static UsernamePasswordAuthenticationToken auth(UUID userId) {
        return new UsernamePasswordAuthenticationToken(
            userId.toString(), null,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
