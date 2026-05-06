package com.minibank.controller.api.transfer;

import com.minibank.application.transfer.TransferResponse;
import com.minibank.application.transfer.TransferService;
import com.minibank.controller.shared.exception.GlobalExceptionHandler;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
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
 * Controller tests for transfer endpoint (T1.6.5).
 */
@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        TransferController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class TransferControllerTest {

    @Autowired MockMvc mvc;
    @MockBean TransferService transferService;

    private final UUID userId = UUID.randomUUID();
    private final UUID accA = UUID.randomUUID();
    private final UUID accB = UUID.randomUUID();

    @Test
    void transferReturns201OnSuccess() throws Exception {
        Mockito.when(transferService.transfer(any()))
            .thenReturn(new TransferResponse(UUID.randomUUID(), accA, accB,
                new BigDecimal("100"), new BigDecimal("900"), new BigDecimal("600"), Instant.now()));

        mvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Idempotency-Key", "key-1")
                .content("{\"fromAccountId\":\"" + accA + "\",\"toAccountId\":\"" + accB + "\",\"amount\":100}")
                .with(req -> { req.setUserPrincipal(auth(userId)); return req; }))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.senderBalanceAfter").value(900));
    }

    @Test
    void selfTransferReturns400() throws Exception {
        Mockito.when(transferService.transfer(any()))
            .thenThrow(new BusinessRuleException(ErrorCode.SELF_TRANSFER_NOT_ALLOWED, "same"));

        mvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Idempotency-Key", "key-2")
                .content("{\"fromAccountId\":\"" + accA + "\",\"toAccountId\":\"" + accA + "\",\"amount\":100}")
                .with(req -> { req.setUserPrincipal(auth(userId)); return req; }))
            .andExpect(status().isBadRequest());
    }

    @Test
    void insufficientBalanceReturns422() throws Exception {
        Mockito.when(transferService.transfer(any()))
            .thenThrow(new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE, "low"));

        mvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Idempotency-Key", "key-3")
                .content("{\"fromAccountId\":\"" + accA + "\",\"toAccountId\":\"" + accB + "\",\"amount\":9999}")
                .with(req -> { req.setUserPrincipal(auth(userId)); return req; }))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void nonOwnerReturns403() throws Exception {
        Mockito.when(transferService.transfer(any()))
            .thenThrow(new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied"));

        mvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Idempotency-Key", "key-4")
                .content("{\"fromAccountId\":\"" + accA + "\",\"toAccountId\":\"" + accB + "\",\"amount\":10}")
                .with(req -> { req.setUserPrincipal(auth(userId)); return req; }))
            .andExpect(status().isForbidden());
    }

    private static UsernamePasswordAuthenticationToken auth(UUID userId) {
        return new UsernamePasswordAuthenticationToken(
            userId.toString(), null,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
