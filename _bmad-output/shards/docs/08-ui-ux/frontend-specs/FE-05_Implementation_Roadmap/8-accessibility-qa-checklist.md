# 8. Accessibility & QA Checklist

### Pre-Launch Screen QA

For each screen, before marking "done":

**Mobile (390px, 425px)**
- [ ] Layout single column, no horizontal scroll.
- [ ] Touch targets ≥ 44px (buttons, inputs, links).
- [ ] Form can be submitted via keyboard + touch.
- [ ] Modals have close button accessible.

**Tablet (768px, 1024px)**
- [ ] 2-up grid if applicable (accounts, transactions).
- [ ] Nav adapts (hamburger or visible).

**Desktop (1440px)**
- [ ] Max content width ~1200px.
- [ ] Whitespace reasonable.

**Keyboard Navigation**
- [ ] Tab order logical (left-to-right, top-to-bottom).
- [ ] All buttons/inputs/links reachable via Tab.
- [ ] Escape closes modal/drawer.
- [ ] Enter submits forms.

**Accessibility (Lighthouse + Manual)**
- [ ] Lighthouse Accessibility ≥ 90.
- [ ] NVDA (Windows) / VoiceOver (Mac) reads all labels, errors, status.
- [ ] Colour contrast ≥ 4.5:1 (normal text), ≥ 3:1 (large text).
- [ ] No colour-only status indicators (use icon + text).
- [ ] `prefers-reduced-motion: reduce` respected (animations disabled).

**Error & Empty States**
- [ ] Error messages visible, not buried.
- [ ] Empty states have actionable next step (button, link).
- [ ] Loading state does not trap keyboard.

---
