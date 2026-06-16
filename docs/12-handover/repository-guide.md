# Repository Guide

## Top-Level Structure

| Path | Purpose |
|---|---|
| `app/backend` | Spring Boot modular monolith |
| `app/frontend` | Next.js frontend |
| `docs` | Structured documentation, detailed references, Postman collection, and handover material |
| `.github/workflows` | CI/CD workflows |
| `reference` | Reference implementations and research material |
| `scripts` | Utility scripts |

## Backend Structure

| Path | Purpose |
|---|---|
| `domain` | Framework-free business model |
| `application` | Use cases and service implementations |
| `infrastructure` | Persistence and event adapters |
| `controller` | REST API, security, exception mapping |
| `start` | Spring Boot application composition |

## Frontend Structure

| Path | Purpose |
|---|---|
| `src/app` | Next.js routes |
| `src/api` | API clients |
| `src/hooks` | Query/mutation hooks |
| `src/lib/schemas` | Zod validation schemas |
| `src/components` | UI and feature components |
| `e2e` | Playwright tests |
