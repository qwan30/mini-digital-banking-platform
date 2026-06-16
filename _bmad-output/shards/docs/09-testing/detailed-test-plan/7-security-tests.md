# 7. Security Tests

| TC ID  | Test Case                                                     | Expected | Assertion                                              |
|--------|---------------------------------------------------------------|----------|--------------------------------------------------------|
| TC-300 | Access protected endpoint without token                       | 401      | `UNAUTHORIZED` — no resource data leaked              |
| TC-301 | Access protected endpoint with expired token                  | 401      | `UNAUTHORIZED`                                         |
| TC-302 | Access protected endpoint with malformed token                | 401      | `UNAUTHORIZED`                                         |
| TC-303 | Access another user's account                                 | 403      | `FORBIDDEN`                                            |
| TC-304 | Deposit to another user's account                             | 403      | `FORBIDDEN`                                            |
| TC-305 | Transfer from another user's account                          | 403      | `FORBIDDEN`                                            |
| TC-306 | View transaction history of another user's account            | 403      | `FORBIDDEN`                                            |
| TC-307 | Register endpoint is accessible without token                 | 201      | Public endpoint works without auth                     |
| TC-308 | Login endpoint is accessible without token                    | 200/401  | Public endpoint; returns token on success              |
| TC-309 | Health endpoint is accessible without token                   | 200      | Public endpoint; no auth needed                        |
| TC-310 | API response never contains `password` field                  | Any      | Parse all response bodies; assert no `password` key    |
| TC-311 | SQL injection attempt in `email` field on register            | 400      | Treated as invalid input; no DB error surfaced          |
| TC-312 | Token signed with rotated (old) secret returns 401            | 401      | `UNAUTHORIZED` — verifies secret rotation handling      |

T1.3.6 automated coverage maps JWT provider behavior to `JwtProviderTest`: token issue/parse roundtrip with `sub`, `role`, `iat`, and `exp`; invalid signature rejection; and expired-token rejection.

---
