# 2. Local Development Setup

## 2.1 Prerequisites

| Tool              | Minimum Version | Check Command             |
|-------------------|-----------------|---------------------------|
| Java (JDK)        | 17              | `java -version`           |
| Maven             | 3.9+            | `mvn -version`            |
| Docker Desktop    | 24+             | `docker --version`        |
| Docker Compose    | 2.x             | `docker compose version`  |
| Git               | 2.x             | `git --version`           |

## 2.2 First-Time Setup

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
# Import: docs/05-api/postman/MiniBank.postman_collection.json
# Set environment: docs/05-api/postman/local.postman_environment.json if created
```

## 2.3 docker-compose.yml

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

## 2.4 Common Local Commands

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
