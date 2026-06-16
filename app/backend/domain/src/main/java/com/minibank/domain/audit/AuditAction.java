package com.minibank.domain.audit;

public enum AuditAction {
    LOGIN,
    LOGOUT,
    REGISTER,
    REFRESH,
    DEPOSIT,
    WITHDRAW,
    TRANSFER,
    ACCOUNT_CREATE,
    ACCOUNT_SUSPEND,
    ACCOUNT_CLOSE,
    ADMIN_STATUS_CHANGE,
    AUTH_FAILURE
}
