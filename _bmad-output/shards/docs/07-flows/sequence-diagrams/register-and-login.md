# Register And Login

```mermaid
sequenceDiagram
    actor Guest
    participant FE as Next.js Frontend
    participant API as AuthController
    participant Auth as AuthService
    participant Users as UserRepository
    participant DB as PostgreSQL

    Guest->>FE: Submit registration form
    FE->>API: POST /api/v1/auth/register
    API->>Auth: register(request)
    Auth->>Users: existsByEmail(email)
    Users->>DB: Query users by email
    DB-->>Users: Not found
    Auth->>Auth: Hash password with BCrypt
    Auth->>Users: save(new user)
    Users->>DB: INSERT users
    API-->>FE: 201 ApiResponse<UserResponse>
    Guest->>FE: Submit login form
    FE->>API: POST /api/v1/auth/login
    API->>Auth: login(request)
    Auth->>Users: findByEmail(email)
    Users->>DB: SELECT user
    Auth->>Auth: Verify password and issue JWT
    API-->>FE: 200 ApiResponse<TokenResponse>
```
