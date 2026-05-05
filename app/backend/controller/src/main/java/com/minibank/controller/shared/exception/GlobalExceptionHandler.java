package com.minibank.controller.shared.exception;

import com.minibank.controller.shared.api.ApiError;
import com.minibank.controller.shared.api.ApiResponses;
import com.minibank.controller.shared.api.FieldViolation;
import com.minibank.domain.shared.error.DomainException;
import com.minibank.domain.shared.error.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Centralised translation from exceptions to {@link ApiError} envelopes per
 * API Contract §1.6 / §7.
 *
 * <p>Each {@code @ExceptionHandler} returns the standard envelope and an HTTP status
 * derived from the {@link ErrorCode} carried by the exception. Unhandled exceptions
 * fall through to {@link #handleUnhandled(Exception)} which logs the cause at ERROR
 * and returns a generic {@code INTERNAL_ERROR / 500}.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> handleDomain(DomainException ex) {
        ErrorCode code = ex.errorCode();
        log.warn("Domain exception code={} message={}", code, ex.getMessage());
        ApiError body = ApiResponses.error(code.name(), ex.getMessage());
        return ResponseEntity.status(code.httpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBeanValidation(MethodArgumentNotValidException ex) {
        List<FieldViolation> details = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> new FieldViolation(fe.getField(),
                fe.getDefaultMessage() == null ? "invalid" : fe.getDefaultMessage()))
            .toList();
        ApiError body = ApiResponses.error(
            ErrorCode.VALIDATION_ERROR.name(),
            "Request validation failed.",
            details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldViolation> details = ex.getConstraintViolations().stream()
            .map(v -> new FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
        ApiError body = ApiResponses.error(
            ErrorCode.VALIDATION_ERROR.name(),
            "Request validation failed.",
            details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.warn("Request body unreadable: {}", ex.getMessage());
        ApiError body = ApiResponses.error(
            ErrorCode.VALIDATION_ERROR.name(),
            "Malformed JSON request body.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnhandled(Exception ex) {
        log.error("Unhandled exception", ex);
        ApiError body = ApiResponses.error(
            ErrorCode.INTERNAL_ERROR.name(),
            "An unexpected error occurred.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
