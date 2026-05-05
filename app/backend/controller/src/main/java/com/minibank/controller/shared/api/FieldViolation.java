package com.minibank.controller.shared.api;

/**
 * Single field-level validation failure included under {@code error.details[]}.
 *
 * @param field   request field path that failed validation (e.g. {@code amount}, {@code email})
 * @param message human-readable rejection reason
 */
public record FieldViolation(String field, String message) {
}
