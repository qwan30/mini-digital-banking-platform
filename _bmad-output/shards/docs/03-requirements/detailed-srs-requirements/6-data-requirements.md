# 6. Data Requirements

| Data Object     | Key Fields                                                                    | Source               | Retention / Privacy                                   |
|-----------------|-------------------------------------------------------------------------------|----------------------|-------------------------------------------------------|
| **User**        | id (UUID), email, passwordHash, fullName, createdAt, status                  | Self-registration    | Email is PII — no external exposure; passwordHash never returned |
| **Account**     | id (UUID), userId (FK), accountNumber, balance (DECIMAL 19,4), currency, status, createdAt | System-generated | Balance is financial data — owner-scoped only   |
| **Transaction** | id (UUID), accountId (FK), type (DEPOSIT/WITHDRAW/TRANSFER_DEBIT/TRANSFER_CREDIT), amount, balanceBefore, balanceAfter, counterpartAccountId, idempotencyKey, createdAt | System-generated | Immutable append-only; retain indefinitely    |
| **IdempotencyLog** | key (VARCHAR), txId (FK), createdAt                                     | System-generated    | Retain for 24h minimum for deduplication              |
| **NotificationEvent** | txId, senderId, receiverId, amount, eventType, publishedAt          | Transaction service  | Kafka topic retention: 7 days                         |

---
