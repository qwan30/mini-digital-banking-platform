# Slice 10 - Audit Log Table And Events

Status: Planned

Goal: Make audit logging explicit and separate from user transaction history.

Source docs:
- [DB Schema](../../docs/06-database/db-schema.md)
- [Data Dictionary](../../docs/06-database/data-dictionary.md)
- [Security Checklist](../../docs/04-architecture/security-checklist.md)
- [Operations Guide](../../docs/11-operations/operations-guide.md)

Execution tasks:
- [ ] Confirm dedicated `audit_log` table fields.
- [ ] Define audit-significant actions for auth, money movement, admin actions, and security failures.
- [ ] Document actor, target, action, result, correlation id, and timestamp expectations.
- [ ] Add audit test cases or blockers.

Done evidence:
- Audit log schema and checklist match implementation target.
- Current repo gap: `audit_log` is target design only; no migration/service/tests exist.
