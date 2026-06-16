# Global Components

| Component | Behavior |
|---|---|
| Auth guard | Redirect unauthenticated users to login; preserve intended route when practical |
| App shell | Provides navigation to dashboard, accounts, transfer, profile, and admin if authorized |
| Money input | Accepts positive decimal amount, formats VND display, prevents invalid submit |
| Status badge | Shows account/user status with accessible text, not color alone |
| Error banner | Shows user-safe API errors and correlation ID when available |
| Success toast/banner | Confirms completed money movement with amount and account reference |
| Ledger table/list | Displays immutable transaction rows newest first; no inline edit/delete |
| Confirm panel | Used for transfer and admin status actions before final submit |
| Empty state | Explains no data and offers the next valid action |
| Loading skeleton | Keeps layout stable while data loads |
