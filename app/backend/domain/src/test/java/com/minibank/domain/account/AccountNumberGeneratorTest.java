package com.minibank.domain.account;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link AccountNumberGenerator} (T1.4.2).
 */
class AccountNumberGeneratorTest {

    @Test
    void generatedNumberMatchesExpectedFormat() {
        String number = AccountNumberGenerator.generate();
        assertThat(number).matches("ACC-[A-F0-9]{12}");
    }

    @Test
    void generatesUniqueNumbers() {
        Set<String> numbers = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            numbers.add(AccountNumberGenerator.generate());
        }
        assertThat(numbers).hasSize(1_000);
    }
}
