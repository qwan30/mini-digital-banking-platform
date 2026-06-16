-- V5: add account_type column to accounts
-- Supports CHECKING, SAVINGS, CURRENT per Execution Slice 02 (AccountType).
-- Existing rows default to 'CHECKING'.

ALTER TABLE accounts
    ADD COLUMN account_type VARCHAR(20) NOT NULL DEFAULT 'CHECKING';

ALTER TABLE accounts
    ADD CONSTRAINT ck_accounts_account_type
        CHECK (account_type IN ('CHECKING', 'SAVINGS', 'CURRENT'));
