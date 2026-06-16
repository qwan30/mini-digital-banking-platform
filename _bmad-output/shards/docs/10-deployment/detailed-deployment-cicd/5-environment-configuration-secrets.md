# 5. Environment Configuration & Secrets

## 5.1 `.env.example` (committed to repo)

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

## 5.2 GitHub Secrets Configuration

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

## 5.3 Spring Boot Configuration by Profile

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
