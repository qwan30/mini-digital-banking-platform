# Bug Log — Mini Digital Banking Platform

This file tracks bugs found and fixed during Phase 1 execution.

---

## BUG-001: TransactionController.java has duplicate class definitions

- **Found during:** Pre-execution code review before T1.5.8
- **File:** `controller/src/main/java/com/minibank/controller/api/transaction/TransactionController.java`
- **Severity:** CRITICAL — prevents compilation
- **Description:** The file contains the complete `TransactionController` class defined twice (lines 1-100 and lines 102-178). The first definition includes the `history` endpoint and proper imports; the second is a truncated duplicate without the history endpoint.
- **Root cause:** Likely a merge conflict or copy-paste error during a previous edit.
- **Fix:** Removed the duplicate class definition (lines 102-178), keeping only the first complete definition with the history endpoint.
- **Status:** ✅ FIXED

---

## BUG-002: TransferServiceImplTest missing EventPublisher constructor arg

- **Found during:** T1.8.2 — wiring EventPublisher into TransferServiceImpl
- **File:** `application/src/test/java/com/minibank/application/transfer/TransferServiceImplTest.java`
- **Severity:** HIGH — 7 test errors
- **Description:** After adding `EventPublisher` as a 4th constructor parameter to `TransferServiceImpl`, the unit test class was not updated, causing "Unresolved compilation problem" in 7 tests.
- **Fix:** Added `mock(EventPublisher.class)` and passed it to the constructor.
- **Status:** ✅ FIXED

---
