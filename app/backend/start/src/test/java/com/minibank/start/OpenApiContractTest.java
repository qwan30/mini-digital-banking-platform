package com.minibank.start;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minibank.infrastructure.account.AccountJpaRepository;
import com.minibank.infrastructure.audit.AuditLogJpaRepository;
import com.minibank.infrastructure.idempotency.IdempotencyLogJpaRepository;
import com.minibank.infrastructure.transaction.TransactionJpaRepository;
import com.minibank.infrastructure.user.RefreshTokenJpaRepository;
import com.minibank.infrastructure.user.UserJpaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = "spring.main.web-application-type=servlet"
)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    UserJpaRepository userJpaRepository;

    @MockBean
    AccountJpaRepository accountJpaRepository;

    @MockBean
    TransactionJpaRepository transactionJpaRepository;

    @MockBean
    IdempotencyLogJpaRepository idempotencyLogJpaRepository;

    @MockBean
    RefreshTokenJpaRepository refreshTokenJpaRepository;

    @MockBean
    AuditLogJpaRepository auditLogJpaRepository;

    @MockBean
    EntityManager entityManager;

    @Test
    void openApiSpec_containsAllAuthEndpoints() throws Exception {
        JsonNode api = openApiSpec();

        assertPath(api, "/api/v1/auth/register", "post");
        assertPath(api, "/api/v1/auth/login", "post");
        assertPath(api, "/api/v1/auth/refresh", "post");
        assertPath(api, "/api/v1/auth/logout", "post");
    }

    @Test
    void openApiSpec_containsAllAccountEndpoints() throws Exception {
        JsonNode api = openApiSpec();

        assertPath(api, "/api/v1/accounts", "post");
        assertPath(api, "/api/v1/accounts", "get");
        assertPath(api, "/api/v1/accounts/{id}", "get");
        assertPath(api, "/api/v1/accounts/{id}/deposit", "post");
        assertPath(api, "/api/v1/accounts/{id}/withdraw", "post");
        assertPath(api, "/api/v1/accounts/{id}/transactions", "get");
    }

    @Test
    void openApiSpec_containsAllTransactionEndpoints() throws Exception {
        JsonNode api = openApiSpec();

        assertPath(api, "/api/v1/accounts/{id}/deposit", "post");
        assertPath(api, "/api/v1/accounts/{id}/withdraw", "post");
        assertPath(api, "/api/v1/accounts/{id}/transactions", "get");
    }

    @Test
    void openApiSpec_containsAllTransferEndpoints() throws Exception {
        JsonNode api = openApiSpec();

        assertPath(api, "/api/v1/transactions/transfer", "post");
        JsonNode parameters = operation(api, "/api/v1/transactions/transfer", "post").path("parameters");
        boolean hasIdempotencyHeader = false;
        for (JsonNode parameter : parameters) {
            if ("X-Idempotency-Key".equals(parameter.path("name").asText())) {
                hasIdempotencyHeader = true;
            }
        }
        assertThat(hasIdempotencyHeader).isTrue();
    }

    @Test
    void openApiSpec_containsAllAdminEndpoints() throws Exception {
        JsonNode api = openApiSpec();

        assertPath(api, "/api/v1/admin/users", "get");
        assertPath(api, "/api/v1/admin/accounts", "get");
        assertPath(api, "/api/v1/admin/accounts/{accountId}/status", "patch");
    }

    @Test
    void openApiSpec_containsErrorResponseSchemas() throws Exception {
        JsonNode schemas = openApiSpec().path("components").path("schemas");

        assertThat(schemas.has("ApiResponse")).isTrue();
        assertThat(schemas.has("ApiError")).isTrue();
        assertThat(schemas.has("FieldViolation")).isTrue();
        assertThat(schemas.has("ApiMeta")).isTrue();
    }

    private JsonNode openApiSpec() throws Exception {
        String body = mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return objectMapper.readTree(body);
    }

    private void assertPath(JsonNode api, String path, String method) {
        assertThat(operation(api, path, method).isMissingNode())
            .as("%s %s should be present in OpenAPI paths", method.toUpperCase(), path)
            .isFalse();
    }

    private JsonNode operation(JsonNode api, String path, String method) {
        return api.path("paths").path(path).path(method);
    }
}
