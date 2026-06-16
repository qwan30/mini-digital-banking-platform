# 2. Authentication Module

## POST /auth/register

**Description:** Register a new user account. Public endpoint — no auth required.

**Request**

```
POST /api/v1/auth/register
Content-Type: application/json
```

```json
{
  "email":    "alex@example.com",
  "password": "Secure@1234",
  "fullName": "Alex Nguyen"
}
```

| Field      | Type   | Required | Constraints                                         |
|------------|--------|----------|-----------------------------------------------------|
| `email`    | string | Yes      | Valid email format; max 255 chars; unique            |
| `password` | string | Yes      | Min 8 chars; at least 1 uppercase, 1 digit          |
| `fullName` | string | Yes      | Min 2 chars; max 100 chars                          |

**Response — 201 Created**

```json
{
  "data": {
    "userId":    "usr_7f3a1b2c-...",
    "email":     "alex@example.com",
    "fullName":  "Alex Nguyen",
    "createdAt": "2026-05-01T10:00:00Z"
  },
  "meta": { "requestId": "srv-abc123", "timestamp": "2026-05-01T10:00:00Z" }
}
```

> ⚠️ `password` is **never** returned in any response.

**Error Responses**

| Status | Error Code         | Trigger                   |
|--------|--------------------|---------------------------|
| 400    | `VALIDATION_ERROR` | Missing field or bad format |
| 409    | `DUPLICATE_EMAIL`  | Email already registered  |

---

## POST /auth/login

**Description:** Authenticate and receive a JWT access token. Public endpoint.

**Request**

```
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email":    "alex@example.com",
  "password": "Secure@1234"
}
```

| Field      | Type   | Required |
|------------|--------|----------|
| `email`    | string | Yes      |
| `password` | string | Yes      |

**Response — 200 OK**

```json
{
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType":   "Bearer",
    "expiresIn":   3600
  },
  "meta": { "requestId": "srv-abc123", "timestamp": "2026-05-01T10:00:00Z" }
}
```

**JWT Payload (decoded)**

```json
{
  "sub":   "usr_7f3a1b2c-...",
  "email": "alex@example.com",
  "role":  "USER",
  "iat":   1746093600,
  "exp":   1746097200
}
```

**Error Responses**

| Status | Error Code            | Trigger                          |
|--------|-----------------------|----------------------------------|
| 400    | `VALIDATION_ERROR`    | Missing field                    |
| 401    | `INVALID_CREDENTIALS` | Wrong email or password          |

> 🔒 **Security note:** Both "wrong email" and "wrong password" return the same `INVALID_CREDENTIALS` error with identical response body and HTTP 401 status. This prevents user enumeration attacks. The implementation must not distinguish between non-existent email and wrong password.

---
