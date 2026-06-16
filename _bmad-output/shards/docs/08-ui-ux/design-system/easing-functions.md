# Easing Functions

| Token | Curve | Use Case |
|---|---|---|
| **Ease In-Out** | `[0.4, 0, 0.2, 1]` | Default; smooth, professional motion |
| **Ease Out** | `[0, 0, 0.2, 1]` | Entrance and expand; feels fast and responsive |
| **Ease In** | `[0.4, 0, 1, 1]` | Exit and collapse; feels natural |
| **Anticipate** | `[0.4, 0, 0.2, 1]` w/ `anticipate: 0.1` | Playful spring effect (optional, rare use) |

```typescript
// src/config/motion-tokens.ts (continued)
export const MOTION_EASE = {
  EASE_IN_OUT: [0.4, 0, 0.2, 1],
  EASE_OUT:    [0, 0, 0.2, 1],
  EASE_IN:     [0.4, 0, 1, 1],
} as const

export const MOTION_VARIANT = {
  fadeIn: {
    initial: { opacity: 0 },
    animate: { opacity: 1 },
    exit:    { opacity: 0 },
    transition: { duration: MOTION_DURATION.NORMAL, ease: MOTION_EASE.EASE_IN_OUT },
  },
  slideInLeft: {
    initial: { opacity: 0, x: -20 },
    animate: { opacity: 1, x: 0 },
    exit:    { opacity: 0, x: -20 },
    transition: { duration: MOTION_DURATION.NORMAL, ease: MOTION_EASE.EASE_OUT },
  },
  slideUp: {
    initial: { opacity: 0, y: 20 },
    animate: { opacity: 1, y: 0 },
    exit:    { opacity: 0, y: 20 },
    transition: { duration: MOTION_DURATION.NORMAL, ease: MOTION_EASE.EASE_OUT },
  },
  scaleIn: {
    initial: { opacity: 0, scale: 0.95 },
    animate: { opacity: 1, scale: 1 },
    exit:    { opacity: 0, scale: 0.95 },
    transition: { duration: MOTION_DURATION.NORMAL, ease: MOTION_EASE.EASE_OUT },
  },
} as const
```
