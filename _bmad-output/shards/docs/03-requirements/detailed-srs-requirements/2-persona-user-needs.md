# 2. Persona & User Needs

| Persona          | Core Need                                          | Pain Point (Today)                              | Success Signal                                       |
|------------------|----------------------------------------------------|-------------------------------------------------|------------------------------------------------------|
| **Alex — End User** | Send money instantly and know it arrived safely | Worried about double-charges or failed transfers | Transfer completes atomically; notification received |
| **Alex — End User** | Check account balance at any time               | Inconsistent data across channels               | Balance always reflects latest committed state       |
| **Sam — Developer** | Understand API contract to integrate downstream | Undocumented APIs; no error standards           | OpenAPI spec + consistent error response format      |
| **Jordan — Ops**  | Trace any transaction from log alone             | No request IDs; no structured logs              | Structured log with correlationId on every request   |

---
