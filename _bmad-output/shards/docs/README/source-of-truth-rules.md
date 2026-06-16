# Source of Truth Rules

- Use the new folder structure for new documentation work.
- Treat [00-overview/master-roadmap.md](00-overview/master-roadmap.md) as the main source of truth for implementation and handover flow.
- Keep traceable IDs stable: `BO`, `BR`, `PG`, `F`, `US`, `FR`, `NFR`, `UC`, `BF`, `SCR`, `TS`, `TC`, `BUG`.
- Mark missing information as `TBD`, `Assumption`, or `Open Question`.
- Do not expose credentials in docs. Use placeholder environment variable names.
- If source code and docs conflict, use the decision log to decide whether code should be updated to match docs or docs should be corrected.
