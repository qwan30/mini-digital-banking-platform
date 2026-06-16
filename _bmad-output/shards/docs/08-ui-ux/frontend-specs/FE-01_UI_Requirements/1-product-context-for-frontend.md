# 1. Product Context for Frontend

## 1.1 What Is This Product?

A **mobile-first digital banking web app** (Next.js App Router) where users can:
- Register and log in securely
- Open and manage multiple accounts (wallets)
- Deposit, withdraw, and transfer money
- View full transaction history with filters and data tables

## 1.2 Product Tone & Brand Direction

| Attribute       | Direction                                                                 |
|-----------------|---------------------------------------------------------------------------|
| **Tone**        | Trustworthy, modern, calm — neobank aesthetic (Wise, Revolut, Tide)       |
| **Feeling**     | "My money is safe and I am in control"                                    |
| **NOT**         | Traditional bank (heavy, corporate); startup chaos (flashy, gimmicky)     |
| **Key emotion** | Confidence + clarity                                                      |

## 1.3 Key Design Principles

1. **Balance is the hero** — The balance number is the most important element on every account screen. Make it readable from across the room.
2. **Errors must never panic** — Insufficient balance, failed transfer: communicate clearly, suggest next action, never expose raw API or Zod errors.
3. **Loading states are trust signals** — A spinner during transfer tells the user "we are working on it, don't tap again."
4. **Irreversible actions need confirmation** — Transfer, withdraw: always show a review step before final submit.
5. **Forms are first-class citizens** — React Hook Form + Zod handles all validation; no custom validation logic in components.

---
