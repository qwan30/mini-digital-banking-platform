package com.minibank.domain.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain-side port for {@link User} persistence.
 * Implemented by the JPA adapter in {@code minibank-infrastructure}.
 */
public interface UserRepository {

    /** Persist a new user or update an existing one. Returns the stored aggregate. */
    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    boolean existsByEmail(String email);
}
