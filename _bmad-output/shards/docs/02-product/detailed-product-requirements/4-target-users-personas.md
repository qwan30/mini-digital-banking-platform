# 4. Target Users & Personas

## 4.1 Persona 1 — Alex (End User)

| Attribute    | Detail                                                                      |
|--------------|-----------------------------------------------------------------------------|
| Who          | An individual banking customer using the platform via mobile/web client     |
| Goal         | Manage money: check balance, receive funds, send money to another user      |
| Pain today   | Afraid of double-charges; doesn't trust async systems                       |
| Expectation  | If I tap "Send", the money either moved or it didn't — never stuck in between |
| Tech fluency | Non-technical; interacts only through client app (API consumer)             |

**User needs:**
- Know my balance is always accurate, not cached
- Know a failed transfer means my money is safe
- Get notified when someone sends me money

---

## 4.2 Persona 2 — Sam (API Consumer / Frontend Developer)

| Attribute    | Detail                                                                      |
|--------------|-----------------------------------------------------------------------------|
| Who          | A frontend or mobile developer integrating against this API                 |
| Goal         | Build a reliable UI that handles all edge cases without guessing            |
| Pain today   | Backend returns `500` with no message; or `200` for a failed transfer       |
| Expectation  | Consistent, documented error codes; predictable response shapes             |
| Tech fluency | High — reads API specs, tests with Postman                                  |

**User needs:**
- Standard error response format on every failure
- Clear HTTP status codes (not 200-for-everything)
- OpenAPI/Swagger documentation

---

## 4.3 Persona 3 — Jordan (Ops / Interviewer)

| Attribute    | Detail                                                                        |
|--------------|-------------------------------------------------------------------------------|
| Who          | A senior engineer or ops person reviewing the codebase or investigating prod  |
| Goal         | Understand what happened in any transaction from logs alone                   |
| Pain today   | Logs say "Error" with no context; no request ID; can't trace a failed transfer |
| Expectation  | Every log line has: timestamp, correlationId, operation, outcome              |
| Tech fluency | Very high — reads code, schema, CI config                                     |

**User needs:**
- Structured JSON logs with correlationId threading
- Health endpoint for uptime monitoring
- CI pipeline that enforces test coverage gate

---
