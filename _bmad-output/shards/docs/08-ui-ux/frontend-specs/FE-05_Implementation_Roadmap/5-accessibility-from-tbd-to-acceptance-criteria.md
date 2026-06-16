# 5. Accessibility: From TBD to Acceptance Criteria

**Current state**: Accessibility checklist exists but is TBD for all screens.

**Decision**: Each screen spec in FE-03 must include **Accessibility Acceptance Criteria** section.

**Pattern**:
```markdown
### Accessibility Acceptance Criteria

- [ ] Form labels are visible and associated via `htmlFor` matching input `id`.
- [ ] Error messages are linked via `aria-describedby="inputId-error"`.
- [ ] Focus indicators are visible (min 3px ring).
- [ ] Interactive elements are reachable via Tab key.
- [ ] Form can be submitted via keyboard (Tab + Space/Enter).
- [ ] Screen reader announces form state (disabled, invalid, required).
- [ ] Colour is not the only indicator of status (e.g., error + red icon + text).
- [ ] All icons have `aria-label` or adjacent text.
- [ ] Modal has focus trap; Escape closes.
- [ ] Contrast ≥ 4.5:1 (normal text) checked via WebAIM.
```

**Mandatory for**: Login, Register, Transfer, Withdraw, Deposit, ProfilePanel.

---
