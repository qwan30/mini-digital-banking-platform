# 3. User Module

## GET /users/me

**Description:** Retrieve the authenticated user's profile.

**Request**

```
GET /api/v1/users/me
Authorization: Bearer <token>
```

**Response — 200 OK**

```json
{
  "data": {
    "userId":    "usr_7f3a1b2c-...",
    "email":     "alex@example.com",
    "fullName":  "Alex Nguyen",
    "status":    "ACTIVE",
    "createdAt": "2026-05-01T10:00:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code      | Trigger                   |
|--------|-----------------|---------------------------|
| 401    | `UNAUTHORIZED`  | Missing or expired token  |

---
