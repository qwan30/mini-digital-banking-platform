# Open Decisions

| ID | Question | Default Direction | Needed Before |
|---|---|---|---|
| ODEC-001 | Should deposit and withdraw require `X-Idempotency-Key`, or only transfer? | Keep transfer mandatory now; evaluate all money-movement mutations during API hardening. | API/UI contract hardening |
| ODEC-002 | What exact rate limit policy should Phase 1 use for login/register? | Include rate-limit requirement; choose threshold during security implementation. | Security implementation |
| ODEC-003 | What exact refresh-token/session model should be used? | Include Phase 1 session management; choose cookie/header/storage strategy during API design. | Security implementation |
