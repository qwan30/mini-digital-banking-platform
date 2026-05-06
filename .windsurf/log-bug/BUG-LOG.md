# Bug Log — Mini Digital Banking Platform

Append-only log of bugs encountered during execution and how they were fixed.

Format per entry:
```
## YYYY-MM-DD HH:MM — [T<task-id>] <short title>
- **Symptom:** ...
- **Root cause:** ...
- **Fix:** ...
- **Commit:** <sha or "[T<id>] <msg>">
```

---

## 2026-05-06 11:13 — [T1.3.6] Spring could not choose the JWT provider constructor
- **Symptom:** `mvn test` failed in `ContextLoadsTest` with `Failed to instantiate [com.minibank.application.security.JwtProvider]: No default constructor found`.
- **Root cause:** `JwtProvider` had both a production constructor and a package-private clock-injected constructor for deterministic tests. Without an explicit injection marker, Spring did not know which constructor to use.
- **Fix:** Added `@Autowired` to the production constructor that receives `app.jwt.secret` and `app.jwt.expiry-seconds`, while keeping the clock-injected constructor package-private for tests.
- **Commit:** `[T1.3.6] add JWT provider`

## 2026-05-06 10:51 — [T1.3.5] Start smoke test failed after auth service wiring because JPA repositories were disabled
- **Symptom:** `mvn test` failed in `ContextLoadsTest` with `No qualifying bean of type 'com.minibank.infrastructure.user.UserJpaRepository' available`.
- **Root cause:** The lightweight `test` profile excludes JDBC/JPA/Flyway auto-configuration, but full component scanning still creates `UserRepositoryAdapter`, which requires `UserJpaRepository`.
- **Fix:** Added a `@MockBean UserJpaRepository` to `ContextLoadsTest` so the smoke test can validate non-DB application wiring without starting JPA.
- **Commit:** `[T1.3.5] implement auth registration endpoint`

## 2026-05-06 10:52 — [T1.3.5] Non-web smoke test tried to create servlet `SecurityFilterChain`
- **Symptom:** After fixing the JPA mock, `mvn test` failed in `ContextLoadsTest` with `No qualifying bean of type 'org.springframework.security.config.annotation.web.builders.HttpSecurity' available`.
- **Root cause:** `application-test.yml` sets `spring.main.web-application-type=none`, but `SecurityConfig.securityFilterChain` was unconditional and requires servlet-web security infrastructure.
- **Fix:** Guarded the `SecurityFilterChain` bean with `@ConditionalOnWebApplication(type = SERVLET)` while leaving `PasswordEncoder` available for `AuthServiceImpl`.
- **Commit:** `[T1.3.5] implement auth registration endpoint`

## 2026-05-05 15:44 — [T1.2.4] `@WebMvcTest` did not register a test-source `ProbeController`, all requests fell through to 500
- **Symptom:** Six of seven `GlobalExceptionHandlerTest` cases failed with `Status expected:<400/403/404/409/422> but was:<500>`. Stack trace showed `ResourceHttpRequestHandler.handleRequest` was the dispatch target — meaning the request was routed to Spring's default static-resource handler rather than `ProbeController`.
- **Root cause:** `@WebMvcTest(controllers = ProbeController.class)` filters component registration to the named controller, but in our setup it never registered the test-source `ProbeController` bean (likely because the slice's `TypeExcludeFilter` plus the absence of a top-level `@SpringBootConfiguration` in the controller module caused the controller scan to come up empty).
- **Fix:** Switched the test to `@SpringBootTest(classes = {TestApplication.class, ProbeController.class, GlobalExceptionHandler.class})` plus `@AutoConfigureMockMvc`, with `spring.autoconfigure.exclude` for `SecurityAutoConfiguration` to keep the test cheap. With explicit class enumeration the controller, advice, and mocked `ProbeService` all wire correctly and exception handlers fire as expected.
- **Commit:** `[T1.2.4] add GlobalExceptionHandler + ApiResponses helper, all advice mappings test-covered`

## 2026-05-05 15:35 — [T1.2.1] `Instant` serialized as epoch number, not ISO-8601, in unit test
- **Symptom:** `ApiResponseTest.successEnvelopeSerializesDataAndMeta` failed: `expected "2026-05-01T10:00:00Z" but was "1.7776296E9"`.
- **Root cause:** Standalone `ObjectMapper` with only `JavaTimeModule` registered still defaults to `WRITE_DATES_AS_TIMESTAMPS=true`. Spring Boot disables this globally via `JacksonAutoConfiguration`, but unit tests construct their own mapper.
- **Fix:** Disable `SerializationFeature.WRITE_DATES_AS_TIMESTAMPS` on the test mapper. Production behaviour is unaffected because Spring Boot's `Jackson2ObjectMapperBuilder` already disables it when the application context is wired.
- **Commit:** `[T1.2.1] add ApiResponse / ApiError envelopes per API Contract §1.5–1.6`

## 2026-05-05 15:13 — [T1.0.4] PowerShell reports exit code 1 for successful `mvn` runs
- **Symptom:** `mvn -pl start -am test` prints `BUILD SUCCESS` and `Tests run: 1, Failures: 0, Errors: 0`, but PowerShell reports `$LASTEXITCODE = 1`.
- **Root cause:** JDK 21 prints warnings to stderr (`Java agent has been loaded dynamically`, `Sharing is only supported for boot loader classes...`). PowerShell's `2>&1` merge causes those `NativeCommandError` records to bubble up as a non-zero status when piped through other cmdlets.
- **Fix:** Set `MAVEN_OPTS=-XX:+EnableDynamicAgentLoading` to silence the Byte Buddy agent warning and redirect stderr with `2>$null` when a clean exit code is needed. Build itself is fine — no code change required.
- **Commit:** documentation only (this entry)

