package com.minibank.infrastructure.user;

import com.minibank.domain.user.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenRepositoryAdapterTest {

    @Mock RefreshTokenJpaRepository jpa;
    RefreshTokenRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new RefreshTokenRepositoryAdapter(jpa);
    }

    @Test
    void savePersistsAndReturnsDomainRefreshToken() {
        RefreshToken token = token("refresh-token");
        when(jpa.save(any(RefreshTokenEntity.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        RefreshToken saved = adapter.save(token);

        assertThat(saved).isEqualTo(token);
    }

    @Test
    void findByTokenMapsEntityToDomain() {
        RefreshToken token = token("lookup-token");
        when(jpa.findByToken("lookup-token")).thenReturn(Optional.of(RefreshTokenEntity.fromDomain(token)));

        Optional<RefreshToken> found = adapter.findByToken("lookup-token");

        assertThat(found).contains(token);
    }

    @Test
    void revokeAllByUserIdDelegatesToJpaBulkUpdate() {
        UUID userId = UUID.randomUUID();

        adapter.revokeAllByUserId(userId);

        verify(jpa).revokeAllByUserId(userId);
    }

    private static RefreshToken token(String value) {
        Instant now = Instant.parse("2026-05-01T10:00:00Z");
        return new RefreshToken(UUID.randomUUID(), UUID.randomUUID(), value,
            now.plusSeconds(1800), false, now);
    }
}
