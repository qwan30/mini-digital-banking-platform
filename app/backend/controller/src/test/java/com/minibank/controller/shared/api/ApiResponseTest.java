package com.minibank.controller.shared.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    private final ObjectMapper mapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void successEnvelopeSerializesDataAndMeta() throws Exception {
        ApiMeta meta = new ApiMeta("req-abc", Instant.parse("2026-05-01T10:00:00Z"));
        ApiResponse<Map<String, Object>> envelope = ApiResponse.of(Map.of("userId", "usr_1"), meta);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(envelope));

        assertThat(json.has("data")).isTrue();
        assertThat(json.get("data").get("userId").asText()).isEqualTo("usr_1");
        assertThat(json.get("meta").get("requestId").asText()).isEqualTo("req-abc");
        assertThat(json.get("meta").get("timestamp").asText()).isEqualTo("2026-05-01T10:00:00Z");
        assertThat(json.has("error")).isFalse();
        assertThat(json.has("pagination")).isFalse();
    }

    @Test
    void paginatedEnvelopeIncludesPaginationBlock() throws Exception {
        ApiMeta meta = new ApiMeta("req-1", Instant.parse("2026-05-01T10:00:00Z"));
        ApiResponse<List<String>> envelope =
            ApiResponse.paginated(List.of("a", "b"), new Pagination(0, 20, 45L, 3), meta);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(envelope));

        assertThat(json.get("data").size()).isEqualTo(2);
        assertThat(json.get("pagination").get("totalElements").asLong()).isEqualTo(45);
        assertThat(json.get("pagination").get("totalPages").asInt()).isEqualTo(3);
    }

    @Test
    void errorEnvelopeSerializesErrorBlock() throws Exception {
        ApiMeta meta = new ApiMeta("req-2", Instant.parse("2026-05-01T10:00:00Z"));
        ApiError err = ApiError.of(
            "INSUFFICIENT_BALANCE",
            "Account balance is insufficient for this withdrawal.",
            List.of(),
            meta
        );

        JsonNode json = mapper.readTree(mapper.writeValueAsString(err));

        assertThat(json.get("error").get("code").asText()).isEqualTo("INSUFFICIENT_BALANCE");
        assertThat(json.get("error").get("message").asText()).contains("insufficient");
        assertThat(json.get("error").get("details").isArray()).isTrue();
        assertThat(json.get("meta").get("requestId").asText()).isEqualTo("req-2");
        assertThat(json.has("data")).isFalse();
    }

    @Test
    void validationErrorEnvelopeIncludesFieldDetails() throws Exception {
        ApiMeta meta = new ApiMeta("req-3", Instant.parse("2026-05-01T10:00:00Z"));
        ApiError err = ApiError.of(
            "VALIDATION_ERROR",
            "Request validation failed.",
            List.of(new FieldViolation("amount", "must be greater than 0")),
            meta
        );

        JsonNode json = mapper.readTree(mapper.writeValueAsString(err));

        JsonNode details = json.get("error").get("details");
        assertThat(details.size()).isEqualTo(1);
        assertThat(details.get(0).get("field").asText()).isEqualTo("amount");
        assertThat(details.get(0).get("message").asText()).contains("greater than 0");
    }
}
