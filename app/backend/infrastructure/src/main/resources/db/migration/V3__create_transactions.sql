-- V3: create transactions table (append-only ledger).
-- Two rows per transfer: TRANSFER_DEBIT on sender + TRANSFER_CREDIT on receiver,
-- linked via correlation_group_id. balance_before / balance_after capture the
-- per-account ledger snapshot for auditing.

CREATE TABLE transactions (
    id                       UUID            PRIMARY KEY,
    account_id               UUID            NOT NULL,
    type                     VARCHAR(20)     NOT NULL,
    amount                   DECIMAL(19, 4)  NOT NULL,
    balance_before           DECIMAL(19, 4)  NOT NULL,
    balance_after            DECIMAL(19, 4)  NOT NULL,
    counterpart_account_id   UUID,
    correlation_group_id     UUID,
    idempotency_key          VARCHAR(64),
    description              VARCHAR(255),
    created_at               TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT fk_tx_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_tx_counterpart FOREIGN KEY (counterpart_account_id) REFERENCES accounts (id),
    CONSTRAINT ck_tx_type CHECK (type IN ('DEPOSIT', 'WITHDRAW', 'TRANSFER_DEBIT', 'TRANSFER_CREDIT')),
    CONSTRAINT ck_tx_amount_pos CHECK (amount > 0)
);

CREATE INDEX idx_tx_account_created ON transactions (account_id, created_at DESC);
CREATE INDEX idx_tx_correlation_group ON transactions (correlation_group_id);
CREATE INDEX idx_tx_idempotency_key ON transactions (idempotency_key);
