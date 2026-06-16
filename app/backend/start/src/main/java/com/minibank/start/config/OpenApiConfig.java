package com.minibank.start.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Springdoc configuration for Mini Bank API documentation.
 *
 * <p>Accessible at {@code /swagger-ui.html} and {@code /v3/api-docs}.</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI miniBankOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Mini Digital Banking Platform API")
                .description("RESTful API for digital banking operations: auth, accounts, "
                    + "deposits, withdrawals, transfers, and transaction history.")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Mini Bank Team")
                    .email("dev@minibank.com"))
                .license(new License()
                    .name("MIT")
                    .url("https://opensource.org/licenses/MIT")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Auth"))
            .components(new Components()
                .addSecuritySchemes("Bearer Auth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT token obtained from POST /api/v1/auth/login")));
    }

    @Bean
    public OpenApiCustomizer reusableEnvelopeSchemas() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            openApi.getComponents()
                .addSchemas("ApiResponse", apiResponseSchema())
                .addSchemas("ApiError", apiErrorSchema())
                .addSchemas("ErrorPayload", errorPayloadSchema())
                .addSchemas("FieldViolation", fieldViolationSchema())
                .addSchemas("ApiMeta", apiMetaSchema())
                .addSchemas("Pagination", paginationSchema());
        };
    }

    private Schema<?> apiResponseSchema() {
        return new ObjectSchema()
            .description("Standard success envelope. Concrete endpoint schemas specialize the data property.")
            .addProperty("data", new Schema<>().nullable(true))
            .addProperty("pagination", new Schema<>().$ref("#/components/schemas/Pagination"))
            .addProperty("meta", new Schema<>().$ref("#/components/schemas/ApiMeta"));
    }

    private Schema<?> apiErrorSchema() {
        return new ObjectSchema()
            .description("Standard error envelope.")
            .addProperty("error", new Schema<>().$ref("#/components/schemas/ErrorPayload"))
            .addProperty("meta", new Schema<>().$ref("#/components/schemas/ApiMeta"));
    }

    private Schema<?> errorPayloadSchema() {
        return new ObjectSchema()
            .description("Machine-readable error payload.")
            .addProperty("code", new StringSchema().description("ErrorCode catalog value"))
            .addProperty("message", new StringSchema().description("User-safe error message"))
            .addProperty("details", new ArraySchema()
                .items(new Schema<>().$ref("#/components/schemas/FieldViolation")));
    }

    private Schema<?> fieldViolationSchema() {
        return new ObjectSchema()
            .description("Single field-level validation error.")
            .addProperty("field", new StringSchema().description("Request field path"))
            .addProperty("message", new StringSchema().description("Validation rejection reason"));
    }

    private Schema<?> apiMetaSchema() {
        return new ObjectSchema()
            .description("Response metadata used for tracing.")
            .addProperty("requestId", new StringSchema().description("Correlation id"))
            .addProperty("timestamp", new StringSchema().format("date-time"));
    }

    private Schema<?> paginationSchema() {
        return new ObjectSchema()
            .description("Pagination metadata when an endpoint explicitly supports pagination.")
            .addProperty("page", new IntegerSchema().format("int32"))
            .addProperty("size", new IntegerSchema().format("int32"))
            .addProperty("totalElements", new IntegerSchema().format("int64"))
            .addProperty("totalPages", new IntegerSchema().format("int32"));
    }
}
