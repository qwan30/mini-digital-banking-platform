# 1. Environment Overview

## 1.1 Environment Stages

```
Developer Laptop          GitHub Actions           AWS (Phase 3)
─────────────────         ──────────────           ─────────────────────
  LOCAL                     CI (ephemeral)           SIT / UAT / PROD

  docker compose up         mvn test                 EC2 + RDS
  app:8080                  build JAR                EC2:8080 → ALB:443
  postgres:5432             docker build             RDS PostgreSQL 15
  kafka:9092 (Phase 2)      push image               Docker on EC2
```

## 1.2 Environment Inventory

| Environment | Purpose                                  | Infrastructure          | Trigger              | URL                              |
|-------------|------------------------------------------|-------------------------|----------------------|----------------------------------|
| **LOCAL**   | Developer daily work, debugging          | Docker Compose (laptop) | Manual               | `http://localhost:8080`          |
| **CI**      | Automated test + build on every push/PR  | GitHub Actions runner   | git push / PR open   | — (ephemeral, no URL)            |
| **SIT**     | System Integration Testing               | EC2 t3.micro + RDS      | Merge to `develop`   | `http://sit.minibank.example.com`|
| **UAT**     | User Acceptance Testing / demo           | EC2 t3.micro + RDS      | Merge to `staging`   | `http://uat.minibank.example.com`|
| **PROD**    | Live system                              | EC2 t3.medium + RDS     | Merge to `main` + manual approval | `https://api.minibank.example.com` |

## 1.3 Branching Strategy (GitFlow)

```
main          ←── hotfix/*
  ↑
staging       ←── release/*
  ↑
develop       ←── feature/*
                  bugfix/*
```

| Branch       | Protected | CI Runs  | Deploys To | Requires PR Review |
|--------------|-----------|----------|------------|--------------------|
| `main`       | ✅        | ✅       | PROD       | ✅ (1 approver)    |
| `staging`    | ✅        | ✅       | UAT        | ✅                 |
| `develop`    | ✅        | ✅       | SIT        | ✅                 |
| `feature/*`  | ❌        | ✅       | —          | ❌                 |
| `hotfix/*`   | ❌        | ✅       | —          | ✅                 |

---
