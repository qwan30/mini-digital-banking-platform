# Current Evidence Notes

- `AuthServiceImpl` uses `PasswordEncoder`; `SecurityConfig` provides BCrypt cost 10.
- `SecurityConfig` permits only register, login, health, and Swagger/OpenAPI routes without JWT.
- Ownership is enforced in account, transaction, and transfer application services.
- `CorrelationIdFilterTest`, `SecurityConfigTest`, `JwtAuthFilterTest`, and `GlobalExceptionHandlerTest` pass inside the controller module.
- Refresh/logout, admin role enforcement, rate limiting, and dedicated audit logging are target controls without implementation evidence.
