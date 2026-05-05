package com.minibank.domain.shared.error;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorCodeTest {

    @Test
    void catalogContainsEveryCodeFromApiContractSection7() {
        // From docs/04_API_Contract.md §7 Error Catalog.
        assertThat(ErrorCode.values()).extracting(Enum::name).contains(
            "VALIDATION_ERROR",
            "SELF_TRANSFER_NOT_ALLOWED",
            "INVALID_CREDENTIALS",
            "UNAUTHORIZED",
            "FORBIDDEN",
            "NOT_FOUND",
            "DUPLICATE_EMAIL",
            "INSUFFICIENT_BALANCE",
            "ACCOUNT_NOT_ACTIVE",
            "IDEMPOTENT_REPLAY",
            "INTERNAL_ERROR"
        );
    }

    @Test
    void httpStatusMatchesApiContractSpec() {
        assertThat(ErrorCode.VALIDATION_ERROR.httpStatus()).isEqualTo(400);
        assertThat(ErrorCode.SELF_TRANSFER_NOT_ALLOWED.httpStatus()).isEqualTo(400);
        assertThat(ErrorCode.INVALID_CREDENTIALS.httpStatus()).isEqualTo(401);
        assertThat(ErrorCode.UNAUTHORIZED.httpStatus()).isEqualTo(401);
        assertThat(ErrorCode.FORBIDDEN.httpStatus()).isEqualTo(403);
        assertThat(ErrorCode.NOT_FOUND.httpStatus()).isEqualTo(404);
        assertThat(ErrorCode.DUPLICATE_EMAIL.httpStatus()).isEqualTo(409);
        assertThat(ErrorCode.INSUFFICIENT_BALANCE.httpStatus()).isEqualTo(422);
        assertThat(ErrorCode.ACCOUNT_NOT_ACTIVE.httpStatus()).isEqualTo(422);
        assertThat(ErrorCode.IDEMPOTENT_REPLAY.httpStatus()).isEqualTo(200);
        assertThat(ErrorCode.INTERNAL_ERROR.httpStatus()).isEqualTo(500);
    }

    @Test
    void idempotencyKeyReusedExistsForReplayDetection() {
        // Internal-only marker for the idempotency layer; not in the public catalog
        // but needed to differentiate replay-with-same-payload from replay-with-different-payload.
        assertThat(ErrorCode.valueOf("IDEMPOTENCY_KEY_REUSED")).isNotNull();
    }
}
