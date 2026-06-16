# Prompt Templates

## Prompt 1: Generate Full Documentation
```text
Use the Gen Documentation Skill from `skill/SKILL.md`.
Generate a full software documentation system for the project below.
Use the complete `docs/` structure.
Where information is missing, make reasonable assumptions and mark them clearly.
Also create an assumptions and open questions section.

Project requirement:
[PASTE REQUIREMENT HERE]
```

## Prompt 2: Generate Core Documentation Only
```text
Use the Gen Documentation Skill.
Generate only the core documentation for this MVP:
- BRD
- PRD
- SRS
- Glossary
- Business Rules
- Architecture
- API Contract
- DB Schema
- ERD
- E2E Business Flow
- User Flow
- State Machine
- Test Plan
- Test Cases
- Deployment Guide
- Handover Document

Requirement:
[PASTE REQUIREMENT HERE]
```

## Prompt 3: Update Existing Docs
```text
Use the Gen Documentation Skill.
I changed the requirement below. Update the affected docs only.
Also tell me which documents changed and why.

Change request:
[PASTE CHANGE HERE]
```

## Prompt 4: Generate Docs for a Specific Module
```text
Use the Gen Documentation Skill.
Generate documentation only for this module:
[MODULE NAME]

Include:
- Requirements
- API contract
- Database schema
- Business/user flow
- Permissions
- Test cases

Module requirement:
[PASTE MODULE REQUIREMENT HERE]
```

## Prompt 5: Review Existing Docs
```text
Use the Gen Documentation Skill as a documentation reviewer.
Review the existing docs for consistency between requirements, API, database, flows, UI, and tests.
List missing docs, contradictions, and recommended fixes.
```
