# Admin/Back-office Target Screens

## SCR-012 Admin Dashboard

```text
+--------------------------------------------------+
| Admin Dashboard                                  |
| Users summary | Accounts summary | Risk states   |
| Recent audit log entries                         |
+--------------------------------------------------+
```

**Behavior**

- Admin-only.
- Customer access returns forbidden and should not render admin data.
- Links to account review and audit log.

## SCR-013 Admin Account Review

```text
+--------------------------------------------------+
| Account search/filter                            |
| Account details                                  |
| Status action: ACTIVE / FROZEN / CLOSED          |
| Reason                                           |
| [Confirm status change]                          |
+--------------------------------------------------+
```

**Behavior**

- Admin can freeze/reactivate/close according to account lifecycle rules.
- Admin cannot manually edit balances.
- Every status action requires a reason and creates an audit log entry.

## SCR-014 Audit Log

```text
+--------------------------------------------------+
| Filters: actor, action, resource, date           |
| Audit rows: time, actor, action, resource, reason |
+--------------------------------------------------+
```

**Behavior**

- Admin-only.
- Used for interview/handover review of security and operational traceability.
