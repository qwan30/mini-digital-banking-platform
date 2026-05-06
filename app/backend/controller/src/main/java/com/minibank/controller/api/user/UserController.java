package com.minibank.controller.api.user;

import com.minibank.application.user.UserResponse;
import com.minibank.application.user.UserService;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * User profile endpoints under {@code /api/v1/users}.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    /**
     * Create a user controller backed by the profile use case.
     *
     * @param userService service that owns user profile use cases
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Return the authenticated user's own profile.
     *
     * <p>The user ID is extracted from the JWT principal set by
     * {@link com.minibank.controller.shared.security.JwtAuthFilter}.</p>
     *
     * @param authentication Spring Security authentication populated by the JWT filter
     * @return HTTP 200 with the user profile in the standard envelope
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        UserResponse profile = userService.getProfile(userId);
        return ResponseEntity.ok(ApiResponses.ok(profile));
    }
}
