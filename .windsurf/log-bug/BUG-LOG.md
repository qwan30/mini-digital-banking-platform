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

## 2026-05-05 15:13 — [T1.0.4] PowerShell reports exit code 1 for successful `mvn` runs
- **Symptom:** `mvn -pl start -am test` prints `BUILD SUCCESS` and `Tests run: 1, Failures: 0, Errors: 0`, but PowerShell reports `$LASTEXITCODE = 1`.
- **Root cause:** JDK 21 prints warnings to stderr (`Java agent has been loaded dynamically`, `Sharing is only supported for boot loader classes...`). PowerShell's `2>&1` merge causes those `NativeCommandError` records to bubble up as a non-zero status when piped through other cmdlets.
- **Fix:** Set `MAVEN_OPTS=-XX:+EnableDynamicAgentLoading` to silence the Byte Buddy agent warning and redirect stderr with `2>$null` when a clean exit code is needed. Build itself is fine — no code change required.
- **Commit:** documentation only (this entry)

