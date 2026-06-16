# 6. AWS Deployment — Phase 3

## 6.1 Infrastructure Overview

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

## 6.2 EC2 Bootstrap Script (User Data)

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

## 6.3 EC2 `docker-compose.prod.yml`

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

## 6.4 AWS Security Group Rules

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
