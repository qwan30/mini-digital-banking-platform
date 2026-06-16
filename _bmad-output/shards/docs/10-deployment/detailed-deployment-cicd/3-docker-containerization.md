# 3. Docker & Containerization

## 3.1 Dockerfile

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

## 3.2 .dockerignore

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

## 3.3 Image Tagging Strategy

```
ghcr.io/[username]/mini-digital-bank:{tag}

Tags:
  :latest          ← latest main branch build
  :1.0.0           ← semantic version tag on release
  :sha-abc1234     ← git commit SHA (for traceability)
  :develop-latest  ← latest develop branch build
```

---
