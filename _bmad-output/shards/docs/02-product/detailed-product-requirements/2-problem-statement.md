# 2. Problem Statement

## 2.1 The real-world problem this models

Digital banks operating at scale face three consistent hard problems:

**Money movement correctness.** A transfer must debit one account and credit another atomically. Any partial failure — network drop, DB timeout, app crash mid-operation — must leave both balances unchanged. Without this, banks lose customer money or create phantom balances.

**Duplicate request safety.** Users retry failed requests. Payment gateways retry on timeout. Without idempotency controls, a retry turns into a double charge. At scale, this is both a customer trust problem and a regulatory problem.

**Async decoupling.** Sending notifications (email, push, webhook) synchronously in the transfer path adds latency and creates failure coupling. If the notification system is down, the transfer should still succeed. This requires event-driven design.

## 2.2 Why this matters for a portfolio project

Most backend portfolios show: `POST /todos`, `GET /users/{id}`. They demonstrate CRUD, not engineering judgment.

This platform is specifically designed to force decisions that reveal engineering maturity:
- How do you handle `INSUFFICIENT_BALANCE` vs a DB constraint violation — same or different?
- What isolation level do you use for a concurrent withdrawal?
- What happens if the Kafka broker is unreachable during a transfer?

These are exactly the questions GoTymeX and similar fintech companies ask in technical interviews. This project is the answer.

---
