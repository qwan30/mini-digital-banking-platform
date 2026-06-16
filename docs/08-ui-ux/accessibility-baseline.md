# Accessibility Baseline

## Purpose

This document records the Phase 1 accessibility baseline for local/interview demo readiness. It does not claim full production banking compliance.

## Target Checks

| Area | Phase 1 Target |
|---|---|
| Labels | Inputs and controls have accessible names. |
| Focus Order | Keyboard focus follows visual and workflow order. |
| Keyboard Path | Login, account creation, transfer, and transaction review can be completed without a mouse. |
| Error Association | Validation errors are associated with the relevant fields. |
| Contrast | Text and interactive controls meet practical contrast requirements for the selected theme. |
| Responsive Layout | Critical flows work on desktop and mobile viewport sizes. |

## Evidence Log

| Date | Scope | Tool / Method | Result | Notes |
|---|---|---|---|---|
| TBD | Login, dashboard, money movement, admin framework | Manual keyboard review, browser checks, optional Lighthouse | TBD | Fill after implementation or first QA run. |

## Known Gaps

- Accessibility evidence is not complete until the real UI is implemented and checked.
- Admin screens require the same baseline before they can be considered review-ready.
- Any mocked UI test must be recorded separately from real-stack E2E evidence.

## Source References

- [Accessibility](accessibility.md)
- [Test Plan](../09-testing/test-plan.md)
- [Test Summary Report](../09-testing/test-summary-report.md)
- [Screen State Matrix](screen-state-matrix.md)
