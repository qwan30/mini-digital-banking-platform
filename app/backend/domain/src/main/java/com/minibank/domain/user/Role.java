package com.minibank.domain.user;

/**
 * Security role of a {@link User}.
 *
 * <p>Currently only {@link #USER} is supported; {@link #ADMIN} is reserved
 * for future management features.</p>
 */
public enum Role {
    USER,
    ADMIN
}
