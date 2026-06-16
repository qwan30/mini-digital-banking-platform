# Accessibility & Reduced Motion

## `prefers-reduced-motion` Support

Wrap all motion variants with a hook that respects system motion preferences:

```typescript
// src/hooks/useMotionConfig.ts
import { useReducedMotion } from 'framer-motion'

export function useMotionConfig() {
  const shouldReduceMotion = useReducedMotion()

  return {
    duration: shouldReduceMotion ? 0 : MOTION_DURATION.NORMAL,
    easing: MOTION_EASE.EASE_IN_OUT,
  }
}
```

**Usage in components:**
```typescript
const motionConfig = useMotionConfig()

<motion.div
  animate={{ opacity: 1 }}
  transition={{ duration: motionConfig.duration }}
>
  {/* Content */}
</motion.div>
```

**Test on macOS:**
System Preferences → Accessibility → Display → Reduce motion → On

## Principles

- **Respect motion preference**: If `prefers-reduced-motion: reduce` is set, reduce duration to 0 or instant transitions.
- **Never hide content**: Animation should never prevent access to interactive elements or state information.
- **Keep it under 500ms**: Longer animations feel sluggish on repeat interactions.
- **Don't stagger aggressively**: Max 100ms stagger per card; only visible items animate.
- **Provide visual feedback**: Submit states, errors, and success messages must be visible immediately, not after animation completes.
