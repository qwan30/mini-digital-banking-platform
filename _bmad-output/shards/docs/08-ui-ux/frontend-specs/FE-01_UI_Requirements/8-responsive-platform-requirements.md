# 8. Responsive & Platform Requirements

| Breakpoint  | Width       | Layout                                              |
|-------------|-------------|-----------------------------------------------------|
| Mobile      | < 768px     | Single column; bottom tab nav; full-width cards      |
| Tablet      | 768–1024px  | 2-column optional; top or bottom nav                |
| Desktop     | > 1024px    | shadcn/ui sidebar nav; multi-column dashboard       |

## Tailwind CSS v4 Breakpoint Usage

```typescript
// Use Tailwind v4 responsive utilities
// sm: md: lg: xl: — same breakpoint system as v3
// New in v4: @container queries for component-level responsive design
```

## Platform Targets

| Platform    | Priority | Notes                                             |
|-------------|----------|---------------------------------------------------|
| Mobile Web  | P0       | iOS Safari 16+, Chrome Android; Next.js PWA-ready |
| Desktop Web | P1       | Chrome, Firefox, Safari (latest 2 versions)       |

---

*Frontend UI Requirements v2.0 — Mini Digital Banking Platform*
