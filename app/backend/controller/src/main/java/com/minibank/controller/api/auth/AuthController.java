package com.minibank.controller.api.auth;

import com.minibank.application.user.AuthService;
import com.minibank.application.user.RegisterUserRequest;
import com.minibank.application.user.UserResponse;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints under {@code /api/v1/auth}.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Create an auth controller backed by the registration use case.
     *
     * @param authService service that owns authentication use cases
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user and return the public user projection in the standard envelope.
     *
     * @param req validated registration payload
     * @return HTTP 201 response containing the created user projection
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterUserRequest req) {
        UserResponse created = authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponses.ok(created));
    }
}
