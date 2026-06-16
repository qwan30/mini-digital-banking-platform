# First Commands

```bash
docker compose up -d postgres
cd app/backend
mvn test -pl domain,application,controller
```

```bash
cd app/frontend
npm ci
npm run lint
npm run test
```
