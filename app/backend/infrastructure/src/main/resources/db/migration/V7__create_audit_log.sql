CREATE TABLE audit_log (
    id UUID PRIMARY KEY,
    actor VARCHAR(128) NOT NULL,
    target VARCHAR(128) NOT NULL,
    action VARCHAR(64) NOT NULL,
    result VARCHAR(32) NOT NULL,
    correlation_id VARCHAR(128),
    reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_audit_action CHECK (
        action IN (
            'LOGIN',
            'LOGOUT',
            'REGISTER',
            'REFRESH',
            'DEPOSIT',
            'WITHDRAW',
            'TRANSFER',
            'ACCOUNT_CREATE',
            'ACCOUNT_SUSPEND',
            'ACCOUNT_CLOSE',
            'ADMIN_STATUS_CHANGE',
            'AUTH_FAILURE'
        )
    ),
    CONSTRAINT ck_audit_result CHECK (result IN ('SUCCESS', 'FAILURE'))
);

CREATE INDEX idx_audit_log_correlation_id ON audit_log(correlation_id);
CREATE INDEX idx_audit_log_actor_created_at ON audit_log(actor, created_at DESC);
CREATE INDEX idx_audit_log_action_created_at ON audit_log(action, created_at DESC);
