# 8. Motion & Animation

```bash
npm install motion
```

## 8.1 Animation Tokens

```typescript
// lib/animations.ts
export const fadeUp = {
  initial:    { opacity: 0, y: 12 },
  animate:    { opacity: 1, y: 0 },
  exit:       { opacity: 0, y: -8 },
  transition: { duration: 0.2, ease: [0.4, 0, 0.2, 1] },
}

export const stagger = (i: number) => ({
  initial:    { opacity: 0, y: 16 },
  animate:    { opacity: 1, y: 0 },
  transition: { duration: 0.2, delay: i * 0.06, ease: [0.4, 0, 0.2, 1] },
})

export const spring = { type: 'spring', stiffness: 300, damping: 30 }
```

## 8.2 Key Animation Patterns

**Account cards stagger:**
```typescript
import { motion } from 'motion/react'
{accounts.map((account, i) => (
  <motion.div key={account.accountId} {...stagger(i)}>
    <AccountCard account={account} />
  </motion.div>
))}
```

**Balance count-up:**
```typescript
import { useMotionValue, useTransform, animate } from 'motion/react'

function AnimatedBalance({ value }: { value: number }) {
  const count = useMotionValue(0)
  const display = useTransform(count, v =>
    Math.round(v).toLocaleString('vi-VN')
  )
  useEffect(() => {
    const controls = animate(count, value, { duration: 0.8, ease: 'easeOut' })
    return controls.stop
  }, [value])
  return <motion.span className="font-mono text-4xl font-bold">{display}</motion.span>
}
```

**Transfer success checkmark:**
```typescript
<motion.svg viewBox="0 0 50 50" className="w-14 h-14 text-primary">
  <motion.circle cx="25" cy="25" r="22"
    fill="none" stroke="currentColor" strokeWidth="2.5"
    initial={{ pathLength: 0 }} animate={{ pathLength: 1 }}
    transition={{ duration: 0.5, ease: 'easeOut' }}
  />
  <motion.path d="M14 25 L21 33 L36 17"
    fill="none" stroke="currentColor" strokeWidth="2.5"
    strokeLinecap="round" strokeLinejoin="round"
    initial={{ pathLength: 0 }} animate={{ pathLength: 1 }}
    transition={{ duration: 0.4, delay: 0.4, ease: 'easeOut' }}
  />
</motion.svg>
```

**Reduced motion:**
```typescript
import { useReducedMotion } from 'motion/react'

function AnimatedCard({ children }) {
  const shouldReduce = useReducedMotion()
  return (
    <motion.div
      initial={shouldReduce ? false : { opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
    >
      {children}
    </motion.div>
  )
}
```

---
