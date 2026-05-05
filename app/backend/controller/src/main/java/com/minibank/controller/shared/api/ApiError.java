package com.minibank.controller.shared.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Standard error response envelope per API Contract §1.6.
 *
 * <p>Shape:
 * <pre>
 * { "error": { "code": "...", "message": "...", "details": [...] }, "meta": { ... } }
 * </pre>
 * </p>
 *
 * @param error error payload
 * @param meta  request metadata (correlation id + timestamp)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(ErrorPayload error, ApiMeta meta) {

    public static ApiError of(String code, String message, List<FieldViolation> details, ApiMeta meta) {
        return new ApiError(new ErrorPayload(code, message, details == null ? List.of() : details), meta);
    }

    /**
     * Inner error block per API Contract §1.6.
     *
     * @param code    machine-readable error code from the {@code ErrorCode} catalog
     * @param message human-readable, user-safe message
     * @param details optional list of field-level violations (empty for non-validation errors)
     */
    public record ErrorPayload(String code, String message, List<FieldViolation> details) {
    }
}
