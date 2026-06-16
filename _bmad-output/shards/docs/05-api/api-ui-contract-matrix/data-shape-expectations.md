# Data Shape Expectations

| Area | Phase 1 Shape |
|---|---|
| API envelope | `ApiResponse<T>` with `data`, optional `meta`, and no required pagination object unless endpoint explicitly documents it |
| Account | `id`, `accountNumber`, `type`, `currency`, `balance`, `status`, timestamps |
| Account type | `CHECKING`, `SAVINGS`, `CURRENT` |
| Currency | `VND` only |
| Transaction | `id`, `accountId`, `type`, `amount`, `currency`, `description/reference`, `createdAt`, optional correlation/group ID |
| Transaction history | List envelope, newest first unless otherwise documented |
| Admin status change | Target status and reason; every successful change creates audit log entry |
| Audit log | `id`, `actorId`, `actorRole`, `action`, `resourceType`, `resourceId`, `reason`, `correlationId`, `createdAt` |
