# Agent Operating Guide

This repository uses the `harness-experimental` operating model, adapted for the
Mini Digital Banking Platform.

The project already has application code and a structured documentation set. Do
not treat this as a blank harness repo. Before changing code, anchor the task in
the existing source-of-truth docs and current implementation status.

## Source Of Truth

Read in this order:

1. `.instructions.md` for project-local Codex behavior.
2. `docs/README.md` for documentation navigation and source-of-truth rules.
3. `docs/00-overview/master-roadmap.md` for the implementation and handover
   roadmap.
4. `docs/00-overview/current-implementation-status.md` for live pass/fail
   status and known divergences.
5. `docs/01-business/`, `docs/02-product/`, and `docs/03-requirements/` for
   business, product, and SRS contracts.
6. `docs/04-architecture/architecture.md` before changing module shape.
7. `docs/05-api/api-contract.md` and
   `docs/05-api/api-ui-contract-matrix.md` before changing backend/frontend
   contracts.
8. `docs/08-ui-ux/` before changing user-facing frontend flows.
9. `docs/09-testing/test-plan.md` and `docs/TEST_MATRIX.md` for validation
   expectations.
10. `docs/HARNESS.md`, `docs/FEATURE_INTAKE.md`, `docs/stories/`, and
    `docs/decisions/` for harness workflow, story packets, and decision records.

## Project Shape

- Backend: Spring Boot modular monolith under `app/backend`.
- Backend modules: `domain`, `application`, `infrastructure`, `controller`,
  and `start`.
- Frontend: Next.js/React/TypeScript under `app/frontend`.
- Database: PostgreSQL with Flyway migrations.
- Main product concerns: authentication, accounts, ledger transactions,
  transfers, idempotency, auditability, admin/back-office, and handover-ready
  validation evidence.

## Task Loop

For every task:

1. Classify the request with `docs/FEATURE_INTAKE.md`.
2. Identify the affected product contract, implementation module, and validation
   evidence.
3. Check `docs/00-overview/current-implementation-status.md` and
   `docs/TEST_MATRIX.md` for known blockers before editing.
4. Work only in the selected lane: tiny, normal, or high-risk.
5. Keep source, docs, and evidence aligned when behavior changes.
6. Before finishing, ask:
   - Did product truth change?
   - Did validation expectations change?
   - Did architecture rules change?
   - Did we discover a repeated failure pattern?
   - Does the next agent need a clearer instruction?
7. Update routine harness files directly, or add a proposal to
   `docs/HARNESS_BACKLOG.md` when the change is structural.

## Harness Change Policy

Agents may update directly:

- Story status and evidence.
- `docs/TEST_MATRIX.md` rows.
- Links from story packets to product docs.
- Validation notes and reports.
- Small clarifications tied to the current task.

Agents should ask for human confirmation before:

- Changing architecture direction.
- Removing validation requirements.
- Changing the source-of-truth hierarchy.
- Changing risk classification rules.
- Replacing the feature workflow.

## Done Definition

A task is done only when:

- The requested change is completed or the blocker is documented.
- Relevant docs, stories, and test matrix entries remain current.
- Validation commands were run when they exist, or skipped with a reason.
- Missing harness capabilities were added to `docs/HARNESS_BACKLOG.md`.
- The final response says what changed and what was not attempted.
