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
