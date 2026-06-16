# 5. Risks

| Risk ID | Risk | Impact | Mitigation |
|---|---|---|---|
| R-001 | Docs drift from implementation | High | Keep API/database docs tied to controllers and Flyway migrations |
| R-002 | Concurrency bugs in money movement | High | Maintain pessimistic locking and integration tests |
| R-003 | Local Docker dependency blocks verification | Medium | Document Docker requirement and provide unit-test commands |
| R-004 | CI integration test step hides failures if allowed to continue | Medium | Review workflow behavior before production release |
