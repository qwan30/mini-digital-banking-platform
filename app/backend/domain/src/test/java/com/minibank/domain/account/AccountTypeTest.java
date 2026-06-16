package com.minibank.domain.account;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link AccountType} enum (Wave 1.1 — TDD RED).
 */
class AccountTypeTest {

    @Test
    void values_containsCheckingSavingsCurrent() {
        AccountType[] values = AccountType.values();
        assertThat(values).containsExactlyInAnyOrder(
            AccountType.CHECKING, AccountType.SAVINGS, AccountType.CURRENT);
    }

    @ParameterizedTest
    @ValueSource(strings = {"CHECKING", "SAVINGS", "CURRENT"})
    void fromString_validValue_returnsEnum(String name) {
        AccountType result = AccountType.valueOf(name);
        assertThat(result.name()).isEqualTo(name);
    }

    @Test
    void fromString_invalidValue_throwsIllegalArgument() {
        assertThatThrownBy(() -> AccountType.valueOf("INVALID"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fromString_lowercaseValue_throwsIllegalArgument() {
        assertThatThrownBy(() -> AccountType.valueOf("checking"))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
