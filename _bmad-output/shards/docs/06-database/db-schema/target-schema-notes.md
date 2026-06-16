# Target Schema Notes

- `transactions` is the financial ledger and should be append-only.
- `audit_log` is separate from the ledger. It records who did what and why, including admin/status/security actions.
- Phase 1 target docs may describe `audit_log` and account type constraints before the corresponding migration exists. Implementation should add the migration or explicitly record a deferral.
