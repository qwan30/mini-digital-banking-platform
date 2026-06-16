# 8. Rollback Strategy

## 8.1 Application Rollback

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

## 8.2 Database Rollback

**Flyway does not support automatic rollback.** Approach:

| Scenario                              | Action                                                          |
|---------------------------------------|-----------------------------------------------------------------|
| Migration fails on deploy             | Flyway stops; previous schema intact; fix migration and redeploy |
| Bad migration already committed to DB | Write a new `V{next}__rollback_xxx.sql` migration that reverses the change |
| Data corruption                       | Restore from RDS automated snapshot (7-day retention)           |

## 8.3 Rollback Decision Tree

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
