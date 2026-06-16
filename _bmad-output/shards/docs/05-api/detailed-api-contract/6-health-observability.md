# 6. Health & Observability

## GET /actuator/health

**Description:** Application health check. Public — no auth required.

**Response — 200 OK**

```json
{
  "status": "UP",
  "components": {
    "db":          { "status": "UP" },
    "diskSpace":   { "status": "UP" }
  }
}
```

**Response — 503 Service Unavailable** (DB down)

```json
{
  "status": "DOWN",
  "components": {
    "db": { "status": "DOWN", "details": { "error": "Connection refused" } }
  }
}
```

---

## GET /actuator/info

**Description:** Application build info. Useful for verifying deployed version.

**Response — 200 OK**

```json
{
  "app": {
    "name":    "mini-digital-bank",
    "version": "1.0.0",
    "profile": "production"
  }
}
```

---

## GET /api-docs

**Description:** OpenAPI 3.0 specification (Swagger). Available when `springdoc-openapi` is on the classpath (Phase 3).

```
GET /api-docs          ← raw JSON spec
GET /swagger-ui.html   ← interactive Swagger UI
```

---
