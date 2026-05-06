package com.minibank.controller.shared.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.minibank.controller.shared.api.ApiError;
import com.minibank.controller.shared.web.CorrelationIdFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link JwtAuthenticationEntryPoint}.
 *
 * <p>Verifies that unauthenticated requests produce a standard {@code ApiError}
 * envelope with {@code UNAUTHORIZED} code.</p>
 */
class JwtAuthenticationEntryPointTest {

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint(mapper);

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void returns401WithUnauthorizedEnvelope() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new BadCredentialsException("bad"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).isEqualTo("application/json");

        ApiError body = mapper.readValue(response.getContentAsString(), ApiError.class);
        assertThat(body.error().code()).isEqualTo("UNAUTHORIZED");
        assertThat(body.error().message()).contains("Authentication is required");
    }

    @Test
    void includesCorrelationIdFromMdc() throws Exception {
        MDC.put(CorrelationIdFilter.MDC_KEY, "test-correlation-id");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new BadCredentialsException("bad"));

        ApiError body = mapper.readValue(response.getContentAsString(), ApiError.class);
        assertThat(body.meta().requestId()).isEqualTo("test-correlation-id");
    }

    @Test
    void handlesNullCorrelationId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new BadCredentialsException("bad"));

        ApiError body = mapper.readValue(response.getContentAsString(), ApiError.class);
        assertThat(body.meta().requestId()).isNull();
        assertThat(body.meta().timestamp()).isNotNull();
    }
}
