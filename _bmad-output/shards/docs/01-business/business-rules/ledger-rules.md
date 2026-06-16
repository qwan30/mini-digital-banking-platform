# Ledger Rules

- Ledger entries are append-only.
- Deposit creates one credit ledger entry.
- Withdraw creates one debit ledger entry.
- Transfer creates one debit entry for the source account and one credit entry for the destination account.
- Ledger entries must retain correlation metadata so linked transfer entries can be reviewed together.
- Reversal/refund behavior is not a Phase 1 mutation shortcut. If added later, it must be modeled as compensating ledger entries, not edits to existing rows.
