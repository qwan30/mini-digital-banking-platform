package com.minibank.infrastructure.user;

import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementing the domain {@link UserRepository} port on top of {@link UserJpaRepository}.
 *
 * <p>Maps between {@link UserEntity} (JPA) and {@link User} (pure domain) at the boundary,
 * so service-layer code never touches JPA types.</p>
 */
@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpa;

    public UserRepositoryAdapter(UserJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public User save(User user) {
        UserEntity saved = jpa.save(UserEntity.fromDomain(user));
        return saved.toDomain();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpa.findById(id).map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(UserEntity::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpa.findAll().stream()
            .map(UserEntity::toDomain)
            .toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }
}
