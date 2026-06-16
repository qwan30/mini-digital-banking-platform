# WCAG Compliance Target: Level AA

| Requirement | Implementation |
|---|---|
| **Colour contrast** | All text ≥ 4.5:1 on normal text, ≥ 3:1 on large text (18px+). Test with WebAIM contrast checker. |
| **Focus indicators** | All interactive elements → `ring: 2px ring-cobalt-primary` on `:focus`. Min 3px visible focus ring. |
| **Form labels** | Every input must have `<label>` with `htmlFor` matching input `id`. Error messages linked via `aria-describedby`. |
| **Error messages** | Associate error text with input via `aria-describedby="inputId-error"`. Use `aria-invalid="true"` on error inputs. |
| **Button text** | All buttons must have accessible text (not icon-only without aria-label). |
| **Keyboard navigation** | All interactive elements must be keyboard-accessible via Tab. Modal focus trap → shift+Tab wraps backwards. |
| **Semantic HTML** | Use `<form>`, `<button>`, `<a>`, `<main>`, `<nav>`, `<article>`. Avoid `<div>` for clickable elements. |
| **Image alt text** | All icons → `aria-label` (if no adjacent text). Balance chart → descriptive `alt` tag. |
| **Motion & animation** | Respect `prefers-reduced-motion` media query; no auto-play videos without user control. |
| **Mobile touch targets** | Minimum 44px × 44px (WCAG AAA), 48px default for buttons. Inputs 56px tall. |

---
