# Deployment & CI/CD Guide
## Mini Digital Banking Platform

---

| Field     | Value                                      |
|-----------|--------------------------------------------|
| Project   | Mini Digital Banking Platform              |
| Version   | 1.0                                        |
| Status    | Draft Done                                 |
| Author    | [Author Name]                                |
| Date      | 2026-05-01                                 |

---

## Document Control

| Version | Date       | Author      | Changes                                        |
|---------|------------|-------------|------------------------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                                  |
| 1.0     | 2026-05-01 | [Author Name] | Full CI/CD + Deployment — all sections complete |
| 1.1     | 2026-05-06 | Cascade     | Clarified JWT secret encoding for T1.3.6       |

---

## Table of Contents

1. [Environment Overview](#1-environment-overview)
2. [Local Development Setup](#2-local-development-setup)
3. [Docker & Containerization](#3-docker--containerization)
4. [GitHub Actions CI/CD Pipeline](#4-github-actions-cicd-pipeline)
5. [Environment Configuration & Secrets](#5-environment-configuration--secrets)
6. [AWS Deployment — Phase 3](#6-aws-deployment--phase-3)
7. [Database Migration Strategy](#7-database-migration-strategy)
8. [Rollback Strategy](#8-rollback-strategy)
9. [Observability & Health Checks](#9-observability--health-checks)
10. [Runbook — Common Operations](#10-runbook--common-operations)

---

## 1. Environment Overview

### 1.1 Environment Stages

```
Developer Laptop          GitHub Actions           AWS (Phase 3)
─────────────────         ──────────────           ─────────────────────
  LOCAL                     CI (ephemeral)           SIT / UAT / PROD

  docker compose up         mvn test                 EC2 + RDS
  app:8080                  build JAR                EC2:8080 → ALB:443
  postgres:5432             docker build             RDS PostgreSQL 15
  kafka:9092 (Phase 2)      push image               Docker on EC2
```

### 1.2 Environment Inventory

| Environment | Purpose                                  | Infrastructure          | Trigger              | URL                              |
|-------------|------------------------------------------|-------------------------|----------------------|----------------------------------|
| **LOCAL**   | Developer daily work, debugging          | Docker Compose (laptop) | Manual               | `http://localhost:8080`          |
| **CI**      | Automated test + build on every push/PR  | GitHub Actions runner   | git push / PR open   | — (ephemeral, no URL)            |
| **SIT**     | System Integration Testing               | EC2 t3.micro + RDS      | Merge to `develop`   | `http://sit.minibank.example.com`|
| **UAT**     | User Acceptance Testing / demo           | EC2 t3.micro + RDS      | Merge to `staging`   | `http://uat.minibank.example.com`|
| **PROD**    | Live system                              | EC2 t3.medium + RDS     | Merge to `main` + manual approval | `https://api.minibank.example.com` |

### 1.3 Branching Strategy (GitFlow)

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

## 2. Local Development Setup

### 2.1 Prerequisites

| Tool              | Minimum Version | Check Command             |
|-------------------|-----------------|---------------------------|
| Java (JDK)        | 17              | `java -version`           |
| Maven             | 3.9+            | `mvn -version`            |
| Docker Desktop    | 24+             | `docker --version`        |
| Docker Compose    | 2.x             | `docker compose version`  |
| Git               | 2.x             | `git --version`           |

### 2.2 First-Time Setup

```bash
# 1. Clone the repository
git clone https://github.com/[your-username]/mini-digital-bank.git
cd mini-digital-bank

# 2. Copy environment template
cp .env.example .env
# Edit .env and fill in values (see Section 5)

# 3. Start all services (app + postgres + kafka)
docker compose up -d

# 4. Verify health
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP"}

# 5. Run tests
mvn test

# 6. Import Postman collection
# Import: docs/postman/MiniDigitalBank.postman_collection.json
# Set environment: docs/postman/local.postman_environment.json
```

### 2.3 docker-compose.yml

```yaml
version: '3.9'

services:

  app:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: mini-bank-app
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/minibank
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      APP_JWT_SECRET: ${JWT_SECRET}
      APP_JWT_EXPIRY_SECONDS: 3600
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092  # Phase 2
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - mini-bank-net
    restart: on-failure

  postgres:
    image: postgres:15-alpine
    container_name: mini-bank-postgres
    ports:
      - "5432:5432"
    environment:
      POSTGRES_DB: minibank
      POSTGRES_USER: ${DB_USERNAME}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USERNAME} -d minibank"]
      interval: 5s
      timeout: 5s
      retries: 10
    networks:
      - mini-bank-net

  # Phase 2 — Kafka (comment out for Phase 1)
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    container_name: mini-bank-zookeeper
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
    networks:
      - mini-bank-net

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    container_name: mini-bank-kafka
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
    depends_on:
      - zookeeper
    networks:
      - mini-bank-net

volumes:
  postgres_data:

networks:
  mini-bank-net:
    driver: bridge
```

### 2.4 Common Local Commands

```bash
# Start all services (detached)
docker compose up -d

# View logs (all services)
docker compose logs -f

# View logs (app only)
docker compose logs -f app

# Restart app only (after rebuild)
docker compose up -d --build app

# Stop all services (keep volumes)
docker compose stop

# Stop and remove all (including volumes — wipes DB data)
docker compose down -v

# Connect to PostgreSQL directly
docker exec -it mini-bank-postgres psql -U minibank_user -d minibank

# Run tests only (no Docker needed for unit tests)
mvn test -Dspring.profiles.active=test

# Run with coverage report
mvn verify
open target/site/jacoco/index.html
```

---

## 3. Docker & Containerization

### 3.1 Dockerfile

```dockerfile
# Stage 1: Build
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Copy Maven wrapper and POM first (layer cache for dependencies)
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -q

# Copy source and build
COPY src ./src
RUN ./mvnw package -DskipTests -q

# Stage 2: Runtime (minimal image)
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Non-root user for security
RUN addgroup -S minibank && adduser -S minibank -G minibank
USER minibank

# Copy JAR from build stage
COPY --from=build /app/target/mini-bank-*.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
```

**Key decisions explained (interview-ready):**

| Decision | Rationale |
|----------|-----------|
| Multi-stage build | Final image contains only JRE + JAR — no Maven, no source code, no build tools. Reduces image size by ~60% |
| `dependency:go-offline` before source copy | Docker layer cache. If only source changes (not `pom.xml`), dependencies are not re-downloaded |
| Non-root user | Security best practice — process cannot write to system directories even if compromised |
| `-XX:UseContainerSupport` | Tells JVM to respect Docker memory limits, not host RAM |
| `-XX:MaxRAMPercentage=75.0` | JVM heap = 75% of container memory limit; prevents OOM kill |

### 3.2 .dockerignore

```
.git
.github
target/
*.md
*.log
.env
.env.*
!.env.example
docs/
```

### 3.3 Image Tagging Strategy

```
ghcr.io/[username]/mini-digital-bank:{tag}

Tags:
  :latest          ← latest main branch build
  :1.0.0           ← semantic version tag on release
  :sha-abc1234     ← git commit SHA (for traceability)
  :develop-latest  ← latest develop branch build
```

---

## 4. GitHub Actions CI/CD Pipeline

### 4.1 Pipeline Overview

```
git push / PR open
        │
        ▼
┌───────────────────────────────────────────────────────┐
│                  CI Pipeline                          │
│                                                       │
│  ┌──────────┐   ┌──────────┐   ┌───────────────────┐ │
│  │  test    │──►│  build   │──►│  docker-build-push│ │
│  │          │   │          │   │                   │ │
│  │ mvn test │   │ mvn pkg  │   │ docker build      │ │
│  │ jacoco   │   │ -skip-   │   │ docker push       │ │
│  │ coverage │   │ Tests    │   │ ghcr.io           │ │
│  └──────────┘   └──────────┘   └───────────────────┘ │
│                                         │             │
└─────────────────────────────────────────┼─────────────┘
                                          │ (on develop/staging/main only)
                                          ▼
                               ┌──────────────────────┐
                               │     deploy           │
                               │                      │
                               │  SSH to EC2          │
                               │  docker pull         │
                               │  docker compose up   │
                               └──────────────────────┘
```

### 4.2 CI Workflow — `.github/workflows/ci.yml`

```yaml
name: CI Pipeline

on:
  push:
    branches: [ main, staging, develop, 'feature/**', 'hotfix/**' ]
  pull_request:
    branches: [ main, staging, develop ]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}
  JAVA_VERSION: '17'

jobs:

  # ─────────────────────────────────────────────────
  # JOB 1: Test
  # ─────────────────────────────────────────────────
  test:
    name: Test & Coverage
    runs-on: ubuntu-latest

    services:
      postgres:
        image: postgres:15-alpine
        env:
          POSTGRES_DB: minibank_test
          POSTGRES_USER: test_user
          POSTGRES_PASSWORD: test_pass
        ports:
          - 5432:5432
        options: >-
          --health-cmd pg_isready
          --health-interval 5s
          --health-timeout 5s
          --health-retries 10

    steps:
      - name: Checkout source
        uses: actions/checkout@v4

      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: 'maven'

      - name: Run tests with coverage
        run: mvn verify -Dspring.profiles.active=ci
        env:
          TEST_DB_URL: jdbc:postgresql://localhost:5432/minibank_test
          TEST_DB_USERNAME: test_user
          TEST_DB_PASSWORD: test_pass
          APP_JWT_SECRET: ci-test-secret-key-256-bits-minimum-length

      - name: Publish test results
        uses: dorny/test-reporter@v1
        if: always()
        with:
          name: JUnit Test Results
          path: target/surefire-reports/*.xml
          reporter: java-junit

      - name: Upload JaCoCo coverage report
        uses: actions/upload-artifact@v4
        with:
          name: jacoco-report
          path: target/site/jacoco/

      - name: Check coverage threshold (80%)
        run: |
          COVERAGE=$(python3 -c "
          import xml.etree.ElementTree as ET
          tree = ET.parse('target/site/jacoco/jacoco.xml')
          root = tree.getroot()
          for counter in root.iter('counter'):
              if counter.get('type') == 'INSTRUCTION':
                  missed = int(counter.get('missed'))
                  covered = int(counter.get('covered'))
                  pct = covered / (covered + missed) * 100
                  print(f'{pct:.1f}')
                  break
          ")
          echo "Coverage: $COVERAGE%"
          python3 -c "assert float('$COVERAGE') >= 80, f'Coverage {float(\"$COVERAGE\"):.1f}% < 80% gate'"

  # ─────────────────────────────────────────────────
  # JOB 2: Build JAR
  # ─────────────────────────────────────────────────
  build:
    name: Build JAR
    runs-on: ubuntu-latest
    needs: test

    steps:
      - name: Checkout source
        uses: actions/checkout@v4

      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: 'maven'

      - name: Build JAR (skip tests — already run)
        run: mvn package -DskipTests -q

      - name: Upload JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: app-jar
          path: target/mini-bank-*.jar
          retention-days: 7

  # ─────────────────────────────────────────────────
  # JOB 3: Docker Build & Push
  # ─────────────────────────────────────────────────
  docker:
    name: Docker Build & Push
    runs-on: ubuntu-latest
    needs: build
    permissions:
      contents: read
      packages: write

    steps:
      - name: Checkout source
        uses: actions/checkout@v4

      - name: Download JAR artifact
        uses: actions/download-artifact@v4
        with:
          name: app-jar
          path: target/

      - name: Log in to GitHub Container Registry
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Extract Docker metadata (tags + labels)
        id: meta
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}
          tags: |
            type=ref,event=branch
            type=ref,event=pr
            type=sha,prefix=sha-
            type=semver,pattern={{version}}
            type=raw,value=latest,enable=${{ github.ref == 'refs/heads/main' }}

      - name: Build and push Docker image
        uses: docker/build-push-action@v5
        with:
          context: .
          push: ${{ github.event_name != 'pull_request' }}
          tags: ${{ steps.meta.outputs.tags }}
          labels: ${{ steps.meta.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max

  # ─────────────────────────────────────────────────
  # JOB 4: Deploy to SIT (develop branch only)
  # ─────────────────────────────────────────────────
  deploy-sit:
    name: Deploy to SIT
    runs-on: ubuntu-latest
    needs: docker
    if: github.ref == 'refs/heads/develop' && github.event_name == 'push'
    environment: sit

    steps:
      - name: Deploy to SIT via SSH
        uses: appleboy/ssh-action@v1
        with:
          host: ${{ secrets.SIT_EC2_HOST }}
          username: ec2-user
          key: ${{ secrets.SIT_EC2_SSH_KEY }}
          script: |
            cd /opt/mini-bank
            echo "${{ secrets.GITHUB_TOKEN }}" | \
              docker login ghcr.io -u ${{ github.actor }} --password-stdin
            docker compose pull app
            docker compose up -d app
            docker image prune -f

      - name: Smoke test SIT health endpoint
        run: |
          sleep 30
          curl --fail --retry 5 --retry-delay 10 \
            http://${{ secrets.SIT_EC2_HOST }}:8080/actuator/health

  # ─────────────────────────────────────────────────
  # JOB 5: Deploy to UAT (staging branch only)
  # ─────────────────────────────────────────────────
  deploy-uat:
    name: Deploy to UAT
    runs-on: ubuntu-latest
    needs: docker
    if: github.ref == 'refs/heads/staging' && github.event_name == 'push'
    environment: uat

    steps:
      - name: Deploy to UAT via SSH
        uses: appleboy/ssh-action@v1
        with:
          host: ${{ secrets.UAT_EC2_HOST }}
          username: ec2-user
          key: ${{ secrets.UAT_EC2_SSH_KEY }}
          script: |
            cd /opt/mini-bank
            echo "${{ secrets.GITHUB_TOKEN }}" | \
              docker login ghcr.io -u ${{ github.actor }} --password-stdin
            docker compose pull app
            docker compose up -d app
            docker image prune -f

      - name: Smoke test UAT
        run: |
          sleep 30
          curl --fail http://${{ secrets.UAT_EC2_HOST }}:8080/actuator/health

  # ─────────────────────────────────────────────────
  # JOB 6: Deploy to PROD (main branch + manual approval)
  # ─────────────────────────────────────────────────
  deploy-prod:
    name: Deploy to PROD
    runs-on: ubuntu-latest
    needs: docker
    if: github.ref == 'refs/heads/main' && github.event_name == 'push'
    environment: production    # GitHub Environment with required reviewers

    steps:
      - name: Deploy to PROD via SSH
        uses: appleboy/ssh-action@v1
        with:
          host: ${{ secrets.PROD_EC2_HOST }}
          username: ec2-user
          key: ${{ secrets.PROD_EC2_SSH_KEY }}
          script: |
            cd /opt/mini-bank
            echo "${{ secrets.GITHUB_TOKEN }}" | \
              docker login ghcr.io -u ${{ github.actor }} --password-stdin

            # Tag current image as rollback target before pulling new
            docker tag ghcr.io/${{ github.repository }}:latest \
                       ghcr.io/${{ github.repository }}:rollback || true

            docker compose pull app
            docker compose up -d app
            docker image prune -f

      - name: Smoke test PROD
        run: |
          sleep 45
          curl --fail --retry 5 --retry-delay 15 \
            https://api.minibank.example.com/actuator/health
```

### 4.3 Pipeline Flow by Branch

```
feature/* push  →  test → build → docker (no push on PR)
develop push    →  test → build → docker push → deploy SIT → smoke test
staging push    →  test → build → docker push → deploy UAT → smoke test
main push       →  test → build → docker push → [MANUAL APPROVAL] → deploy PROD → smoke test
```

### 4.4 PR Checks (Branch Protection Rules)

Configure in GitHub → Settings → Branches → Branch protection rules for `main`, `staging`, `develop`:

```
✅ Require a pull request before merging
✅ Require status checks to pass before merging
   Required checks:
     - Test & Coverage
     - Build JAR
     - Docker Build & Push
✅ Require branches to be up to date before merging
✅ Do not allow bypassing the above settings
```

---

## 5. Environment Configuration & Secrets

### 5.1 `.env.example` (committed to repo)

```bash
# Database
DB_USERNAME=minibank_user
DB_PASSWORD=CHANGE_ME_STRONG_PASSWORD

# JWT — base64-encoded secret whose decoded value is at least 256 bits for HS256
JWT_SECRET=BASE64_ENCODED_32_BYTE_MINIMUM_SECRET

# App
SPRING_PROFILES_ACTIVE=local

# Kafka (Phase 2)
KAFKA_BOOTSTRAP_SERVERS=kafka:9092

# AWS (Phase 3)
AWS_REGION=ap-southeast-1
```

### 5.2 GitHub Secrets Configuration

Navigate to: GitHub Repo → Settings → Secrets and Variables → Actions

| Secret Name          | Used In Job        | Value                                      |
|----------------------|--------------------|--------------------------------------------|
| `JWT_SECRET`         | All deploy jobs    | Min 32-char random string                  |
| `DB_PASSWORD`        | All deploy jobs    | Strong DB password per environment         |
| `SIT_EC2_HOST`       | deploy-sit         | EC2 public IP or hostname                  |
| `SIT_EC2_SSH_KEY`    | deploy-sit         | PEM private key content                    |
| `UAT_EC2_HOST`       | deploy-uat         | EC2 public IP or hostname                  |
| `UAT_EC2_SSH_KEY`    | deploy-uat         | PEM private key content                    |
| `PROD_EC2_HOST`      | deploy-prod        | EC2 public IP or hostname                  |
| `PROD_EC2_SSH_KEY`   | deploy-prod        | PEM private key content                    |
| `GITHUB_TOKEN`       | docker             | Auto-provided by GitHub — no setup needed  |

### 5.3 Spring Boot Configuration by Profile

```
src/main/resources/
  application.yml           ← base config (shared across all profiles)
  application-local.yml     ← local Docker Compose overrides
  application-ci.yml        ← CI GitHub Actions overrides
  application-sit.yml       ← SIT EC2 overrides
  application-prod.yml      ← PROD EC2 overrides (minimal — secrets via env)

src/test/resources/
  application-test.yml      ← unit test config (no DB)
```

**application.yml (base)**

```yaml
spring:
  application:
    name: mini-digital-bank
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
  flyway:
    enabled: true
    locations: classpath:db/migration
  kafka:
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

app:
  jwt:
    secret: ${APP_JWT_SECRET}
    expiry-seconds: ${APP_JWT_EXPIRY_SECONDS:3600}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized

logging:
  pattern:
    console: >-
      {"timestamp":"%d{yyyy-MM-dd'T'HH:mm:ss.SSSZ}",
       "level":"%level","correlationId":"%X{correlationId}",
       "logger":"%logger{36}","message":"%msg"}%n
```

---

## 6. AWS Deployment — Phase 3

### 6.1 Infrastructure Overview

```
Internet
    │
    ▼
[Route 53] → api.minibank.example.com
    │
    ▼
[ALB — Application Load Balancer]
 HTTPS:443 → HTTP:8080 (target group)
    │
    ▼
[EC2 t3.micro — ap-southeast-1a]
  Docker: mini-bank-app container
  OS: Amazon Linux 2023
  Storage: 20GB gp3
    │
    ▼
[RDS — db.t3.micro — PostgreSQL 15]
  Multi-AZ: false (cost; enable for real prod)
  Storage: 20GB gp2 auto-scaling
  Backup: 7 days automated
  Private subnet only (no public access)
```

### 6.2 EC2 Bootstrap Script (User Data)

```bash
#!/bin/bash
# Run once on EC2 first launch

# Update system
yum update -y

# Install Docker
yum install -y docker
systemctl enable docker
systemctl start docker
usermod -aG docker ec2-user

# Install Docker Compose plugin
mkdir -p /usr/local/lib/docker/cli-plugins
curl -SL https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64 \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

# Create app directory
mkdir -p /opt/mini-bank
chown ec2-user:ec2-user /opt/mini-bank

# Install CloudWatch agent (optional monitoring)
yum install -y amazon-cloudwatch-agent
```

### 6.3 EC2 `docker-compose.prod.yml`

```yaml
version: '3.9'

services:
  app:
    image: ghcr.io/[your-username]/mini-digital-bank:latest
    container_name: mini-bank-app
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:postgresql://${RDS_ENDPOINT}:5432/minibank
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      APP_JWT_SECRET: ${JWT_SECRET}
      APP_JWT_EXPIRY_SECONDS: 3600
    restart: unless-stopped
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
    healthcheck:
      test: ["CMD", "wget", "-qO-", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
```

### 6.4 AWS Security Group Rules

**EC2 Security Group (mini-bank-app-sg)**

| Type      | Protocol | Port  | Source              | Purpose                            |
|-----------|----------|-------|---------------------|------------------------------------|
| Inbound   | TCP      | 22    | Your IP only        | SSH for deployment                 |
| Inbound   | TCP      | 8080  | ALB security group  | App traffic from ALB               |
| Outbound  | TCP      | 5432  | RDS security group  | DB connection                      |
| Outbound  | TCP      | 443   | 0.0.0.0/0           | Docker pull from GHCR              |

**RDS Security Group (mini-bank-rds-sg)**

| Type      | Protocol | Port  | Source              | Purpose                            |
|-----------|----------|-------|---------------------|------------------------------------|
| Inbound   | TCP      | 5432  | EC2 security group  | Only allow EC2 app to connect      |

---

## 7. Database Migration Strategy

### 7.1 Flyway Migration Structure

```
src/main/resources/db/migration/
  V1__create_users_table.sql
  V2__create_accounts_table.sql
  V3__create_transactions_table.sql
  V4__create_idempotency_log_table.sql
  V5__add_indexes.sql
  V6__add_account_status_constraint.sql
```

### 7.2 Migration File Example

```sql
-- V3__create_transactions_table.sql
CREATE TABLE transactions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id          UUID NOT NULL REFERENCES accounts(id),
    type                VARCHAR(30) NOT NULL
                            CHECK (type IN (
                                'DEPOSIT', 'WITHDRAW',
                                'TRANSFER_DEBIT', 'TRANSFER_CREDIT'
                            )),
    amount              DECIMAL(19, 4) NOT NULL CHECK (amount > 0),
    balance_before      DECIMAL(19, 4) NOT NULL,
    balance_after       DECIMAL(19, 4) NOT NULL,
    counterpart_account_id UUID REFERENCES accounts(id),
    reference           VARCHAR(255),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Immutability enforced at DB level
-- No UPDATE or DELETE privileges granted on this table in production

CREATE INDEX idx_transactions_account_created
    ON transactions(account_id, created_at DESC);
```

### 7.3 Migration Rules

| Rule | Enforcement |
|------|-------------|
| Never modify an existing migration file | Flyway checksums detect tampering; migration fails |
| New changes always get a new version number | V1, V2, V3... sequentially |
| Migrations must be backward-compatible where possible | Avoids downtime during rolling deploys |
| Run `flyway validate` in CI before deploy | Catches drift between code and DB |
| No `DDL` in application code | Schema changes via Flyway only |

### 7.4 Zero-Downtime Migration Pattern

For schema changes that require downtime (column rename, type change):

```
Step 1: Add new column (backward compatible)        → deploy
Step 2: Dual-write to old + new column in app code  → deploy
Step 3: Migrate data in background batch job        → run
Step 4: Switch reads to new column                  → deploy
Step 5: Remove old column + dual-write code         → deploy
```

---

## 8. Rollback Strategy

### 8.1 Application Rollback

```bash
# On EC2 — rollback to previous image tagged :rollback
# (set during deploy job — see CI pipeline step)

cd /opt/mini-bank

# Switch to rollback image
sed -i 's|:latest|:rollback|g' docker-compose.prod.yml
docker compose up -d app

# Verify
curl http://localhost:8080/actuator/health

# Restore latest tag after fix
sed -i 's|:rollback|:latest|g' docker-compose.prod.yml
```

### 8.2 Database Rollback

**Flyway does not support automatic rollback.** Approach:

| Scenario                              | Action                                                          |
|---------------------------------------|-----------------------------------------------------------------|
| Migration fails on deploy             | Flyway stops; previous schema intact; fix migration and redeploy |
| Bad migration already committed to DB | Write a new `V{next}__rollback_xxx.sql` migration that reverses the change |
| Data corruption                       | Restore from RDS automated snapshot (7-day retention)           |

### 8.3 Rollback Decision Tree

```
Production incident detected
        │
        ▼
Is the issue in application code only?
  YES → Redeploy :rollback image (< 2 min)
  NO  →
        │
        ▼
Is the DB schema affected?
  YES → Write compensating migration → deploy
  NO  → Check config / env vars → fix secrets → redeploy
```

---

## 9. Observability & Health Checks

### 9.1 Health Endpoint

```bash
GET /actuator/health
# → {"status":"UP","components":{"db":{"status":"UP"}}}

GET /actuator/info
# → {"app":{"name":"mini-digital-bank","version":"1.0.0"}}
```

### 9.2 Structured Log Format

Every log line is JSON, parseable by any log aggregator (CloudWatch, ELK, Grafana Loki):

```json
{
  "timestamp":     "2026-05-01T10:20:35.412+07:00",
  "level":         "INFO",
  "correlationId": "req-abc123def456",
  "logger":        "c.m.transaction.TransactionService",
  "message":       "Transfer completed",
  "transferId":    "txg_c3d4e5f6",
  "amount":        "100000.00",
  "durationMs":    47
}
```

### 9.3 Key Log Events to Instrument

| Event                           | Level | Fields                                                    |
|---------------------------------|-------|-----------------------------------------------------------|
| Request received                | INFO  | correlationId, method, path                               |
| Request completed               | INFO  | correlationId, status, durationMs                         |
| Transfer initiated              | INFO  | correlationId, fromAccountId, toAccountId, amount         |
| Transfer completed              | INFO  | correlationId, transferId, durationMs                     |
| Transfer failed (business rule) | WARN  | correlationId, errorCode, reason                          |
| Idempotency replay              | INFO  | correlationId, idempotencyKey, originalTxId               |
| Kafka publish failed            | WARN  | correlationId, transferId, kafkaError (non-blocking)      |
| Unhandled exception             | ERROR | correlationId, exceptionClass, stackTrace                 |

### 9.4 CorrelationId MDC Filter

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Correlation-Id";
    private static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        String correlationId = Optional
            .ofNullable(request.getHeader(HEADER))
            .filter(h -> !h.isBlank())
            .orElse("req-" + UUID.randomUUID().toString().substring(0, 12));

        MDC.put(MDC_KEY, correlationId);
        response.setHeader(HEADER, correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
```

---

## 10. Runbook — Common Operations

### 10.1 View Live Application Logs

```bash
# SSH into EC2
ssh -i ~/.ssh/minibank-key.pem ec2-user@{EC2_HOST}

# Stream app logs
docker logs mini-bank-app -f --tail 100

# Filter for errors only
docker logs mini-bank-app -f 2>&1 | grep '"level":"ERROR"'

# Filter by correlationId (trace a specific request)
docker logs mini-bank-app 2>&1 | grep '"correlationId":"req-abc123"'
```

### 10.2 Check Database State

```bash
# Connect to RDS via EC2 (RDS not publicly accessible)
docker exec -it mini-bank-app \
  psql "jdbc:postgresql://{RDS_ENDPOINT}:5432/minibank" \
  -U minibank_user

# Check account balance
SELECT id, account_number, balance, status
FROM accounts
WHERE id = '{account-uuid}';

# Check transfer records
SELECT id, type, amount, balance_before, balance_after, created_at
FROM transactions
WHERE account_id = '{account-uuid}'
ORDER BY created_at DESC
LIMIT 20;

# Verify idempotency log
SELECT idempotency_key, transaction_id, created_at
FROM idempotency_log
ORDER BY created_at DESC
LIMIT 10;
```

### 10.3 Manual Deploy (Skip CI)

```bash
# SSH into EC2
ssh -i ~/.ssh/minibank-key.pem ec2-user@{EC2_HOST}
cd /opt/mini-bank

# Pull latest image and redeploy
echo "{GITHUB_TOKEN}" | docker login ghcr.io -u {github_username} --password-stdin
docker compose -f docker-compose.prod.yml pull app
docker compose -f docker-compose.prod.yml up -d app

# Verify
docker ps
curl http://localhost:8080/actuator/health
```

### 10.4 Scale Down (Cost Saving — Stop App, Keep DB)

```bash
# Stop app container (keeps DB data)
docker compose -f docker-compose.prod.yml stop app

# Stop EC2 instance (RDS still running — incurs cost)
aws ec2 stop-instances --instance-ids {instance-id}

# Restart
aws ec2 start-instances --instance-ids {instance-id}
# Wait ~60s then:
docker compose -f docker-compose.prod.yml up -d app
```

### 10.5 Verify Pipeline Health (GitHub CLI)

```bash
# Install GitHub CLI: brew install gh

# List recent workflow runs
gh run list --repo {your-username}/mini-digital-bank --limit 10

# Watch a specific run
gh run watch {run-id}

# Download JaCoCo artifact from CI
gh run download {run-id} --name jacoco-report --dir ./coverage
open ./coverage/index.html
```

---

## Appendix — Repository Structure

```
mini-digital-bank/
├── .github/
│   └── workflows/
│       └── ci.yml                    ← Full CI/CD pipeline
├── docs/
│   ├── 01_Business_Case_BRD.md
│   ├── 02_PRD_Product_Requirements.md
│   ├── 03_SRS_Software_Requirements.md
│   ├── 04_API_Contract.md
│   ├── 05_System_Architecture_SDD.md
│   ├── 06_Test_Plan.md
│   ├── 07_Deployment_CICD.md
│   ├── architecture-diagram.png      ← Export from draw.io or Excalidraw
│   └── postman/
│       ├── MiniDigitalBank.postman_collection.json
│       └── local.postman_environment.json
├── src/
│   ├── main/
│   │   ├── java/com/minibank/
│   │   │   ├── auth/                 ← AuthController, AuthService, JwtService
│   │   │   ├── user/                 ← UserController, UserService, UserRepository
│   │   │   ├── account/              ← AccountController, AccountService, AccountRepository
│   │   │   ├── transaction/          ← TransactionController, TransactionService
│   │   │   │   ├── idempotency/      ← IdempotencyService, IdempotencyLogRepository
│   │   │   │   └── event/            ← EventPublisher, TransferCompletedEvent
│   │   │   └── shared/              ← Filters, ExceptionHandler, SecurityConfig
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-local.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/         ← Flyway SQL scripts
│   └── test/
│       ├── java/com/minibank/
│       │   ├── auth/                 ← AuthServiceTest, AuthControllerIT
│       │   ├── account/              ← AccountServiceTest, AccountControllerIT
│       │   └── transaction/          ← TransactionServiceTest, TransferIT, ConcurrencyIT
│       └── resources/
│           └── application-test.yml
├── .dockerignore
├── .env.example
├── .gitignore
├── docker-compose.yml               ← Local dev
├── docker-compose.prod.yml          ← Production
├── Dockerfile                       ← Multi-stage build
├── pom.xml                          ← JaCoCo gate configured here
└── README.md                        ← Setup guide + architecture overview
```

---

*Deployment & CI/CD Guide v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
