package com.minibank.application.user;

import com.minibank.domain.shared.error.ConflictException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Default {@link AuthService} implementation.
 *
 * <p>Hashes the password with the configured {@link PasswordEncoder} (BCrypt cost 10)
 * before persisting and rejects duplicate emails with HTTP 409 / {@code DUPLICATE_EMAIL}
 * per API Contract §2.1.</p>
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterUserRequest command) {
        String email = command.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            log.info("register rejected: duplicate email");
            throw new ConflictException(ErrorCode.DUPLICATE_EMAIL, "Email already registered");
        }
        String hash = passwordEncoder.encode(command.password());
        User created = users.save(User.newUser(UUID.randomUUID(), email, hash, command.fullName()));
        log.info("user registered userId={}", created.id());
        return new UserResponse(created.id(), created.email(), created.fullName(), created.createdAt());
    }
}
