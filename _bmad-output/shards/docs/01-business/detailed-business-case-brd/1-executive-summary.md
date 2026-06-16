# 1. Executive Summary

## 1.1 Business Problem

The fintech and digital banking industry increasingly demands backend engineers who can reason about **financial-grade system design** — not just CRUD applications. The gap between a typical CS graduate portfolio (todo apps, blog APIs) and what companies like GoTymeX expect (transaction consistency, idempotency, event-driven design, CI/CD discipline) is wide and rarely bridged in academic settings.

There is no publicly available, well-documented open-source reference project that demonstrates a **production-honest banking core** at intern/junior level — one that is simultaneously simple enough to build solo in 4–6 weeks, yet deep enough to sustain a 60-minute technical interview.

## 1.2 Business Objective

Build a **Mini Digital Banking Platform** that:

1. Demonstrates mastery of every technical requirement listed in the GoTymeX Backend Java Intern JD
2. Produces a defensible, interview-ready codebase with documented design decisions
3. Serves as a reusable portfolio artifact for fintech job applications beyond GoTymeX
4. Functions as a personal learning vehicle for production engineering practices

## 1.3 Success Metrics

| Metric                                                        | Target                         |
|---------------------------------------------------------------|--------------------------------|
| GoTymeX JD requirements covered by the project               | 100%                           |
| Technical interview questions answerable from project context | ≥ 10 distinct deep questions   |
| CI pipeline green on every merge                              | 100% builds passing            |
| Transfer atomicity under concurrent load test                 | 0 partial states               |
| Service layer test coverage                                   | ≥ 80%                          |
| Time-to-demo (local setup from README)                        | < 10 minutes                   |

## 1.4 Decision Needed

Approve the scope, architecture approach (Modular Monolith Phase 1 → Microservice Phase 2), and 6-week delivery timeline outlined in this document before development begins.

---
