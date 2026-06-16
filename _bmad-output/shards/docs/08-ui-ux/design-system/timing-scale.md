# Timing Scale

| Token | Duration | Use Case |
|---|---|---|
| **Fast** | 150ms | Quick feedback (button press, icon rotation, focus ring) |
| **Normal** | 300ms | Default state transition (form field show/hide, card entrance, modal fade) |
| **Slow** | 500ms | Deliberate transitions (balance count-up on dashboard, staggered card mount, page transition) |
| **Lazy** | 800ms | Extended feedback (loading spinner, skeleton fade, large data load) |

```typescript
// src/config/motion-tokens.ts
export const MOTION_DURATION = {
  FAST:   150,   // ms
  NORMAL: 300,   // ms
  SLOW:   500,   // ms
  LAZY:   800,   // ms
} as const
```
