# Registry Rules

- Screen IDs use the `SCR-000` format.
- Every protected screen must declare auth requirement, primary endpoint dependencies, and real-vs-mock data status.
- Mock-only screens or data must be labeled explicitly and must not be treated as real API coverage.
- Admin/back-office screens are part of the Phase 1 framework, even when implementation is scheduled after customer flows.
