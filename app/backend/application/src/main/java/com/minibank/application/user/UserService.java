package com.minibank.application.user;

import java.util.UUID;

/**
 * User profile use cases.
 */
public interface UserService {

    /**
     * Retrieve the profile of the authenticated user.
     *
     * @param userId ID of the currently authenticated user
     * @return public user projection (no password fields)
     * @throws com.minibank.domain.shared.error.NotFoundException if the user does not exist
     */
    UserResponse getProfile(UUID userId);
}
