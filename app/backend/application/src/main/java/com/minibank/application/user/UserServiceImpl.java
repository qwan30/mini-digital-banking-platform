package com.minibank.application.user;

import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Default {@link UserService} implementation.
 *
 * <p>Retrieves user data through the {@link UserRepository} port and projects
 * it into a safe {@link UserResponse} that excludes password fields.</p>
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    /**
     * Create the service with the user persistence port.
     *
     * @param users user repository port
     */
    public UserServiceImpl(UserRepository users) {
        this.users = users;
    }

    /**
     * Fetch the profile of an authenticated user by their UUID.
     *
     * @param userId authenticated user's UUID (from JWT subject)
     * @return public user projection
     * @throws NotFoundException if no user exists for the given ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        User user = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        return new UserResponse(user.id(), user.email(), user.fullName(), user.createdAt());
    }
}
