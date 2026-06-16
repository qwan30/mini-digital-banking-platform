# 4. GitHub Actions CI/CD Pipeline

## 4.1 Pipeline Overview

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

## 4.2 CI Workflow — `.github/workflows/ci.yml`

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

## 4.3 Pipeline Flow by Branch

```
feature/* push  →  test → build → docker (no push on PR)
develop push    →  test → build → docker push → deploy SIT → smoke test
staging push    →  test → build → docker push → deploy UAT → smoke test
main push       →  test → build → docker push → [MANUAL APPROVAL] → deploy PROD → smoke test
```

## 4.4 PR Checks (Branch Protection Rules)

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
