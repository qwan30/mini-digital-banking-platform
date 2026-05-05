-- V4: create idempotency_log table.
-- Stores client-supplied X-Idempotency-Key for transfer/deposit/withdraw operations
-- so that retries within a 24h window replay the original response instead of
-- executing the operation a second time.

CREATE TABLE idempotency_log (
    key                 VARCHAR(64)   PRIMARY KEY,
    user_id             UUID          NOT NULL,
    operation           VARCHAR(30)   NOT NULL,
    transaction_id      UUID,
    response_payload    JSONB,
    response_status     INTEGER       NOT NULL,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT fk_idem_transaction FOREIGN KEY (transaction_id) REFERENCES transactions (id)
);

CREATE INDEX idx_idem_created_at ON idempotency_log (created_at);
CREATE INDEX idx_idem_user_op ON idempotency_log (user_id, operation);
