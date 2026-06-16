# Start Stack

```bash
docker compose up --build
```

Expected services:

| Service | Expected |
|---|---|
| PostgreSQL | Container healthy |
| Backend API | `http://localhost:8080/actuator/health` returns healthy status |
| Frontend | `http://localhost:3000` loads |
