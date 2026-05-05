package com.minibank.controller.shared.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Establishes a stable correlation id for every HTTP request.
 *
 * <p>Reads the inbound {@code X-Correlation-Id} header (if present and non-blank);
 * otherwise generates a fresh UUIDv4. The id is published to:
 * <ul>
 *   <li>the SLF4J {@link MDC} under key {@code correlationId} — picked up by the JSON log encoder;</li>
 *   <li>the HTTP response header {@code X-Correlation-Id} — echoed back to the client.</li>
 * </ul>
 * </p>
 *
 * <p>Runs at {@link Ordered#HIGHEST_PRECEDENCE} so the id exists before any other filter
 * (logging, security, exception handling) executes.</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HEADER);
        String correlationId = (header == null || header.isBlank())
            ? UUID.randomUUID().toString()
            : header;
        MDC.put(MDC_KEY, correlationId);
        response.setHeader(HEADER, correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
