# Harness Backlog

Use this file when an agent discovers a missing harness capability but should
not change the operating model immediately.

## Template

```md
## Missing Harness Capability

### Title

Short name.

### Discovered While

Task or story that exposed the gap.

### Current Pain

What was hard, repeated, ambiguous, or unsafe?

### Suggested Improvement

What should be added or changed?

### Risk

Tiny, normal, or high-risk.

### Status

proposed | accepted | implemented | rejected
```

## Items

## Missing Harness Capability

### Title

Repeatable documentation evidence refresh script.

### Discovered While

2026-06-16 documentation and README refresh execution.

### Current Pain

README and source-of-truth docs need synchronized counts for modules, mappings,
migrations, routes, tests, workflows, and GitNexus graph state. Today that
evidence is recomputed with ad hoc shell commands before each docs refresh.

### Suggested Improvement

Add a script that emits a Markdown or JSON evidence snapshot for
`docs/reference/engineering-metrics.md`,
`docs/reference/repository-status.md`, and README metric tables.

### Risk

normal

### Status

proposed

