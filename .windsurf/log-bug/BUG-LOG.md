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

