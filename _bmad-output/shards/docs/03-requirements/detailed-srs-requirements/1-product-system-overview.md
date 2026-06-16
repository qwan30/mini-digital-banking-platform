# 1. Product / System Overview

## 1.1 Problem Statement

Traditional banking infrastructure is slow, fragmented, and inaccessible for many users in emerging markets. Existing systems tightly couple business logic, making it hard to iterate quickly, ensure consistency in financial transactions, or scale to millions of users. There is a clear need for a **clean, modular banking core** that enforces transactional integrity while remaining extensible to a microservice architecture.

## 1.2 Product Vision

> Build a **production-minded mini digital banking platform** that demonstrates mastery of financial transaction consistency, event-driven design, CI/CD discipline, and clean REST API design — serving as both a working product and a living portfolio of fintech engineering best practices.

The platform operates in two phases:

- **Phase 1 (MVP — Modular Monolith):** Full banking core (user, account, transaction) deployed as a single Spring Boot application with clean module separation.
- **Phase 2 (Extension — Microservices):** Split services over REST + Kafka, with async notification.

## 1.3 Target Users

| Role             | Description                                                        |
|------------------|--------------------------------------------------------------------|
| **End User**     | Individual who registers, owns accounts, deposits/withdraws/transfers money |
| **System Admin** | Operator who monitors transactions, manages users (Phase 2+)       |
| **Notification Consumer** | Downstream service that receives and processes transfer events |

## 1.4 Release Scope

| Phase   | Scope                                                              | Target  |
|---------|--------------------------------------------------------------------|---------|
| Phase 1 | User auth, account management, deposit/withdraw/transfer, logging  | MVP     |
| Phase 2 | Microservice split, Kafka notification, Docker, GitHub Actions CI  | Bonus   |
| Phase 3 | AWS deploy (EC2 + RDS), Redis cache, rate limiting, Swagger        | Stretch |

---
