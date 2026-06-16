# Document Generation Rules

## 1. Traceability
Every important item should be traceable.

| Item | ID Format |
|---|---|
| Business Objective | BO-001 |
| Business Requirement | BR-001 |
| Feature | F-001 |
| User Story | US-001 |
| Functional Requirement | FR-001 |
| Non-functional Requirement | NFR-001 |
| Use Case | UC-001 |
| Business Flow | BF-001 |
| Screen | SCR-001 |
| Test Scenario | TS-001 |
| Test Case | TC-001 |
| Defect | BUG-001 |

## 2. Consistency
- Use the same actor names everywhere.
- Use the same entity/table names everywhere.
- Use the same status names everywhere.
- Do not create API endpoints that have no related requirement or flow unless explicitly needed.
- Do not create database entities that are unused unless marked as future scope.

## 3. Assumptions
When information is missing:
- Make a reasonable default assumption.
- Mark it as `Assumption`.
- Add open questions for business-critical unknowns.

## 4. State Machines
Any entity with a `Status` field should have a state machine.
Document:
- Allowed states
- Allowed transitions
- Actor allowed to trigger each transition
- Guard/business rule
- Error behavior for invalid transitions

## 5. API Rules
- Document auth requirement for each endpoint.
- Document request/response examples.
- Document validation errors.
- Document pagination/filtering for list APIs.
- Use consistent error codes.

## 6. Database Rules
- Document primary keys, foreign keys, unique constraints, indexes, and check constraints.
- Document sensitive fields.
- Document retention and backup if relevant.

## 7. Testing Rules
- Each important business rule should have at least one test case.
- Each critical E2E flow should have at least one E2E test case.
- Each API module should have integration tests.
- The final `test-summary-report.md` should include pass/fail/blocked counts.

## 8. Handover Rules
At project completion, handover docs should include:
- Source code location
- Deployment guide
- Test summary
- Known issues
- Credentials handover process, without exposing secrets
- Developer onboarding
