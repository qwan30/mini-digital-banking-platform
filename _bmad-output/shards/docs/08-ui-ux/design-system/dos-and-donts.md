# Do's and Don'ts

## Do ✅

- Use `MOTION_DURATION.FAST` (150ms) for quick micro-interactions (button press, icon spin, focus entry).
- Use `MOTION_DURATION.NORMAL` (300ms) for state transitions (modal entrance, form visibility, error message).
- Use `MOTION_DURATION.SLOW` (500ms) for deliberate feedback (balance count-up, large card stagger, page transition).
- Create motion variants in `motion-tokens.ts` and reuse across the app.
- Wrap all transitions with `useMotionConfig()` to respect `prefers-reduced-motion`.
- Test animations on real devices — 150ms may feel fast on high-refresh desktop but sluggish on mobile.
- Animate state changes (loading → success, disabled → enabled) to clarify feedback.
- Combine entrance animations with content — card slides in while data loads, no white space flicker.

## Don't ❌

- Don't use motion to hide business state (error message timing out during animation is confusing).
- Don't stagger more than 5 items or exceed 600ms total stagger (felt as lag).
- Don't use bounce or spring easing for banking UI — keep it professional and predictable.
- Don't block form submission or action during animation — user should feel responsive, not stuck.
- Don't animate ledger rows in ways that imply records are mutable (no delete animations, no row reordering).
- Don't use colour transitions alone — pair with opacity or scale for clarity.
- Don't exceed `MOTION_DURATION.LAZY` (800ms) except for rare page transitions.
- Don't forget to test with `prefers-reduced-motion` enabled — animations must gracefully degrade.

---
