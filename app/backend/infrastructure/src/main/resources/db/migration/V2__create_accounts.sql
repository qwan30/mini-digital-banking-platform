-- V2: create accounts table
-- One user can own many accounts. Balance stored as DECIMAL(19,4) per AC-04.

CREATE TABLE accounts (
    id              UUID            PRIMARY KEY,
    user_id         UUID            NOT NULL,
    account_number  VARCHAR(20)     NOT NULL,
    balance         DECIMAL(19, 4)  NOT NULL DEFAULT 0,
    currency        VARCHAR(3)      NOT NULL DEFAULT 'VND',
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_accounts_account_number UNIQUE (account_number),
    CONSTRAINT ck_accounts_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    CONSTRAINT ck_accounts_balance_nonneg CHECK (balance >= 0)
);

CREATE INDEX idx_accounts_user_id ON accounts (user_id);
