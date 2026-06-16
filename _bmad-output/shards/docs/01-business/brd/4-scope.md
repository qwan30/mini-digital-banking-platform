# 4. Scope

## In Scope

- Customer registration and login.
- JWT-protected profile and account APIs.
- Account creation, list, and detail.
- Deposit, withdraw, transaction history, and transfer.
- PostgreSQL persistence with Flyway migrations.
- Next.js frontend for customer workflows.
- Unit, integration, and frontend tests.
- Docker Compose local stack.

## Out of Scope

- Real bank integrations, payment networks, KYC, AML, chargebacks, and regulatory reporting.
- Production-grade fraud monitoring and licensed banking operations.
- Admin/back-office tooling unless explicitly added later.
- Multi-currency FX conversion beyond storing an account currency code.
