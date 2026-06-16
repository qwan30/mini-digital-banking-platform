# 10. Security Architecture

## 9.1 Authentication & Authorization Model

```
                    ┌───────────────────────────────┐
  Every request ───►│       JwtAuthFilter            │
                    │  1. Extract Bearer token       │
                    │  2. Validate signature + expiry │
                    │  3. Parse {userId, role}       │
                    │  4. Set SecurityContext        │
                    └───────────────┬───────────────┘
                                    │
                    ┌───────────────▼───────────────┐
                    │       Spring Security          │
                    │  Public routes: /auth/**, /actuator/health │
                    │  Protected routes: everything else         │
                    └───────────────┬───────────────┘
                                    │
                    ┌───────────────▼───────────────┐
                    │    Resource Ownership Check    │
                    │  In every service method:      │
                    │  caller.userId == resource.userId │
                    │  → 403 FORBIDDEN if mismatch  │
                    └───────────────────────────────┘
```

## 9.2 Security Controls

| Control                         | Implementation                                                              |
|---------------------------------|-----------------------------------------------------------------------------|
| **Password hashing**            | BCrypt cost factor 12; never stored or returned in plaintext               |
| **JWT signing**                 | HS256 with secret from environment variable; never hardcoded               |
| **Token expiry**                | 3600 seconds (1 hour); no refresh in Phase 1                               |
| **HTTPS**                       | TLS terminated at load balancer or reverse proxy (Phase 3)                 |
| **SQL injection prevention**    | JPA parameterized queries; no native SQL string concatenation              |
| **Input validation**            | `@Valid` on all request DTOs; `@DecimalMin`, `@NotBlank`, `@Email`          |
| **Sensitive field exclusion**   | `password_hash` never in any DTO or JSON serialization (`@JsonIgnore`)     |
| **No user enumeration**         | Login always returns `INVALID_CREDENTIALS` regardless of which field fails |
| **Secrets management**          | DB credentials, JWT secret read from env vars; Docker secrets in Phase 2  |
| **CSRF**                        | Disabled — stateless JWT API; no session cookies                           |
| **Rate limiting**               | Phase 3: `Bucket4j` per-user per-endpoint token bucket                     |

---
