# Current Controls

| Concern | Current Approach |
|---|---|
| Database contention | Pessimistic locking around balance mutation paths |
| Duplicate requests | Idempotency log for transfers |
| Stateless API | JWT bearer auth and no server session |
| Horizontal API scale | Possible if all instances share PostgreSQL and JWT secret |
| Frontend scale | Static/Next.js deployment possible; current Compose runs one container |
