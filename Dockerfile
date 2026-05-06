# ────────────────────────────────────────────────
# Mini Digital Banking Platform — Multi-stage build
# ────────────────────────────────────────────────
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

# Copy Maven wrapper and POM files first for dependency caching
COPY app/backend/.mvn/ .mvn/
COPY app/backend/mvnw .
COPY app/backend/pom.xml .
COPY app/backend/domain/pom.xml domain/pom.xml
COPY app/backend/application/pom.xml application/pom.xml
COPY app/backend/infrastructure/pom.xml infrastructure/pom.xml
COPY app/backend/controller/pom.xml controller/pom.xml
COPY app/backend/start/pom.xml start/pom.xml

# Download dependencies (layer cached unless POMs change)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B -q

# Copy source code
COPY app/backend/ .

# Build the fat JAR skipping tests (tests run in CI, not in image build)
RUN ./mvnw package -DskipTests -q -pl start -am

# ────────────────────────────────────────────────
# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S minibank && adduser -S minibank -G minibank

WORKDIR /app

COPY --from=builder /build/start/target/minibank-start-*.jar app.jar

RUN chown -R minibank:minibank /app

USER minibank

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
