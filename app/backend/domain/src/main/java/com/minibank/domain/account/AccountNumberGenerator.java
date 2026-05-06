package com.minibank.domain.account;

import java.util.UUID;

/**
 * Generates unique, non-guessable account numbers in the format
 * {@code ACC-XXXXXXXXXXXX} where X is an uppercase hex fragment
 * derived from a UUID.
 */
public final class AccountNumberGenerator {

    private AccountNumberGenerator() {
        // utility class
    }

    /**
     * Generate a unique account number.
     *
     * @return account number like {@code ACC-A1B2C3D4E5F6}
     */
    public static String generate() {
        String hex = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "ACC-" + hex;
    }
}
