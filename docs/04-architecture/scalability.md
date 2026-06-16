# Scalability

## Current Scale Assumption

Phase 1 targets local/demo scale. The system favors correctness, readability, and testability over distributed scale.

## Current Controls

| Concern | Current Approach |
|---|---|
| Database contention | Pessimistic locking around balance mutation paths |
| Duplicate requests | Idempotency log for transfers |
| Stateless API | JWT bearer auth and no server session |
| Horizontal API scale | Possible if all instances share PostgreSQL and JWT secret |
| Frontend scale | Static/Next.js deployment possible; current Compose runs one container |

## Future Improvements

- Add load testing and explicit latency/throughput targets.
- Add read pagination metadata consistently where list endpoints need totals.
- Add production-grade metrics, traces, and dashboards.
- Consider splitting modules only after clear operational need appears.

