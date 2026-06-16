# 10. Defect Classification

| Severity    | Definition                                                                       | Example                                          | SLA to Fix |
|-------------|----------------------------------------------------------------------------------|--------------------------------------------------|------------|
| **S1 — Critical** | Money is created or destroyed; balance incorrect after committed transaction | Transfer succeeds but sender not debited         | Immediate  |
| **S2 — High**     | Security boundary violated; data of another user exposed                   | 200 returned when accessing another user's data  | Same day   |
| **S3 — Medium**   | Incorrect error code or status; idempotency broken; test gate missed       | `INSUFFICIENT_BALANCE` returned as 400 not 422  | Next commit |
| **S4 — Low**      | Minor formatting, non-functional, cosmetic                                  | Timestamp format inconsistent across responses  | Next sprint |

## S1 Invariants — These Must Always Be True

These are the absolute invariants the system must never violate. If any of these fail, it is an S1 defect:

1. **Money conservation:** `sum(all account balances)` before transfer == `sum(all account balances)` after transfer
2. **No negative balance:** No account's balance ever goes below `0.00`
3. **Idempotency:** Submitting the same transfer twice with the same key never results in two debits
4. **Atomicity:** A transfer either appears in both sender and receiver history, or neither

---

*Test Plan v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
