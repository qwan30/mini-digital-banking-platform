package com.minibank.controller.shared.api;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standard success response envelope per API Contract §1.5.
 *
 * <p>Shape:
 * <pre>
 * { "data": ..., "pagination": {...}?, "meta": { "requestId": ..., "timestamp": ... } }
 * </pre>
 * </p>
 *
 * @param data       payload — single resource or array
 * @param pagination present only on paginated responses; otherwise {@code null} and excluded by Jackson
 * @param meta       request metadata (correlation id + timestamp)
 * @param <T>        payload type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(T data, Pagination pagination, ApiMeta meta) {

    public static <T> ApiResponse<T> of(T data, ApiMeta meta) {
        return new ApiResponse<>(data, null, meta);
    }

    public static <T> ApiResponse<T> paginated(T data, Pagination pagination, ApiMeta meta) {
        return new ApiResponse<>(data, pagination, meta);
    }
}
