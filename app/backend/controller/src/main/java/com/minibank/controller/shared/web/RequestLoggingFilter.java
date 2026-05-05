package com.minibank.controller.shared.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Logs one structured INFO line per HTTP request with method, path, status, durationMs.
 *
 * <p>Sensitive bodies are never logged. The {@code correlationId} is already in MDC
 * (set by {@link CorrelationIdFilter}) so the JSON encoder picks it up automatically.</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - start;
            String userId = currentUserId();
            log.info("http_request method={} path={} status={} durationMs={} userId={}",
                request.getMethod(), request.getRequestURI(), response.getStatus(), durationMs,
                userId == null ? "-" : userId);
        }
    }

    private String currentUserId() {
        try {
            var ctx = SecurityContextHolder.getContext();
            var auth = ctx == null ? null : ctx.getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                return auth.getName();
            }
        } catch (Exception ignored) {
            // never let logging break the request
        }
        return null;
    }
}
