# 10. Runbook — Common Operations

## 10.1 View Live Application Logs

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

## 10.2 Check Database State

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

## 10.3 Manual Deploy (Skip CI)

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

## 10.4 Scale Down (Cost Saving — Stop App, Keep DB)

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

## 10.5 Verify Pipeline Health (GitHub CLI)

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
