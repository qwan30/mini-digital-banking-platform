# BUG-002: TransferServiceImplTest missing EventPublisher constructor arg

- **Found during:** T1.8.2 — wiring EventPublisher into TransferServiceImpl
- **File:** `application/src/test/java/com/minibank/application/transfer/TransferServiceImplTest.java`
- **Severity:** HIGH — 7 test errors
- **Description:** After adding `EventPublisher` as a 4th constructor parameter to `TransferServiceImpl`, the unit test class was not updated, causing "Unresolved compilation problem" in 7 tests.
- **Fix:** Added `mock(EventPublisher.class)` and passed it to the constructor.
- **Status:** ✅ FIXED

---
