package com.minibank.controller.shared.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minibank.controller.shared.api.ApiError;
import com.minibank.controller.shared.api.ApiMeta;
import com.minibank.controller.shared.web.CorrelationIdFilter;
import com.minibank.domain.shared.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

/**
 * Custom {@link AuthenticationEntryPoint} that returns Mini Bank's standard
 * {@link ApiError} envelope for unauthenticated (401) requests instead of
 * Spring Security's default HTML or plain-text error page.
 *
 * <p>The entry point is invoked automatically by the {@code SecurityFilterChain}
 * whenever an unauthenticated request hits a protected endpoint. It serializes
 * a JSON {@code ApiError} with code {@code UNAUTHORIZED} and embeds the current
 * correlation id (if available from the {@link CorrelationIdFilter}) into the
 * {@code meta} block.</p>
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    /**
     * Create the entry point with a shared Jackson mapper.
     *
     * @param objectMapper Spring-managed mapper for JSON serialization
     */
    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        ApiMeta meta = new ApiMeta(correlationId, Instant.now());
        ApiError body = ApiError.of(
            ErrorCode.UNAUTHORIZED.name(),
            "Authentication is required to access this resource.",
            List.of(),
            meta);

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
