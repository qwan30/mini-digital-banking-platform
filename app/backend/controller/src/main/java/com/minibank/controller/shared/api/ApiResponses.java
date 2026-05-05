package com.minibank.controller.shared.api;

import com.minibank.controller.shared.web.CorrelationIdFilter;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.List;

/**
 * Builder helpers that consistently attach the request correlation id (from MDC,
 * populated by {@link com.minibank.controller.shared.web.CorrelationIdFilter}) and a
 * server-generated timestamp to every response envelope.
 *
 * <p>Use this in controllers and the global exception handler so the {@code meta}
 * block is uniform across success and error responses.</p>
 */
public final class ApiResponses {

    private ApiResponses() {
    }

    public static ApiMeta currentMeta() {
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        return new ApiMeta(correlationId, Instant.now());
    }

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.of(data, currentMeta());
    }

    public static ApiError error(String code, String message) {
        return ApiError.of(code, message, List.of(), currentMeta());
    }

    public static ApiError error(String code, String message, List<FieldViolation> details) {
        return ApiError.of(code, message, details == null ? List.of() : details, currentMeta());
    }
}
