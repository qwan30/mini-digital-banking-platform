# Target Admin Account Status Change

```mermaid
sequenceDiagram
    actor Admin
    participant FE as Admin UI
    participant API as AdminController Target
    participant AdminSvc as AdminAccountService Target
    participant Accounts as AccountRepository
    participant Audit as AuditLogService Target
    participant DB as PostgreSQL

    Admin->>FE: Submit account status change with reason
    FE->>API: PATCH /api/v1/admin/accounts/{id}/status
    API->>API: Verify ADMIN authority
    API->>AdminSvc: changeStatus(accountId, status, reason)
    AdminSvc->>Accounts: findByIdForUpdate(accountId)
    Accounts->>DB: SELECT account FOR UPDATE
    AdminSvc->>Accounts: save(updated status)
    Accounts->>DB: UPDATE accounts
    AdminSvc->>Audit: record admin action
    Audit->>DB: INSERT audit_log
    API-->>FE: 200 ApiResponse<AccountResponse>
```
