# Execution Principles

- Phase 1 must make the modular monolith robust before any microservice split.
- Docs should be complete from A-Z, then decomposed into smaller implementation stories and tasks.
- Implementation should conform to the agreed docs; divergence must be recorded and resolved deliberately.
- Advanced roadmap items may stay in docs, but must be labeled as later milestones when not implemented.
- Release readiness requires current evidence, not only intended commands.
- API, UI specs, tests, and docs must converge on the same contract.
- Security should be stable for local/interview demo use: JWT, password hashing, ownership checks, safe secrets, validation, rate-limit-ready design, and audit-friendly records.
- Docker Compose is the first release target. VPS/AWS are later milestones.
