# Design System

Mini Digital Banking Platform adopts a **Revolut-inspired fintech aesthetic** with high-contrast storytelling and clear transactional UI. The system prioritizes financial clarity, trust, and accessibility through a structured two-mode canvas system, disciplined typography, and intentional colour application.

## Overview

Revolut's design philosophy operates in a **two-mode system**:
- **Dark canvas** (`#000000`) — storytelling, product mockups, features
- **Light canvas** (`#ffffff`) — catalogue, tables, reference sections

The two modes switch in full-bleed bands, creating a magazine-spread rhythm. This approach is adapted for the Mini Digital Banking Platform's dashboard, account, and transaction screens while maintaining the fintech precision and trust signals expected in banking UI.

## Product UI Principles

| Principle | Rule |
|---|---|
| Financial clarity | Prioritize balance, account, and transaction information density; use high contrast and readable font scales |
| Trust | Use restrained colors, clear error states, predictable navigation, and exact amount display |
| Validation | Confirm amounts, destinations, and errors before irreversible money movement; provide real-time feedback |
| Accessibility | Maintain keyboard focus, semantic labels, 1.5:1 minimum contrast (AA), and clear error association |
| Precision | Use decimal types for all amounts; avoid floating-point precision issues |
| Speed | Optimise form entry paths and transaction confirmation flows for mobile-first use |

## Current Implementation Evidence

| Layer | Evidence |
|---|---|
| Component library | `app/frontend/src/components/ui` (shadcn/base UI primitives) |
| Custom components | Account card, balance animation, transaction detail, form wrappers |
| Icon system | `lucide-react` for navigation and status indicators |
| Form validation | React Hook Form + Zod schemas |
| Styling | Tailwind CSS with custom design tokens |

---

# Colors

## Brand & Accent

| Token | Value | Use |
|---|---|---|
| **Cobalt Primary** | `#494fdf` | Featured plan cards, brand accent, status highlights (minimal use). Reserved for highest-priority actions. |
| **Cobalt Bright** | `#4f55f1` | Inline links, accent headers in dark sections. One step up from primary. |
| **Cobalt Deep** | `#3a40c4` | Active/pressed state of cobalt elements, hover feedback. |
| **On-Primary** | `#ffffff` | Label colour on top of cobalt surfaces. |

## Surface & Canvas

| Token | Value | Use |
|---|---|---|
| **Canvas Light** | `#ffffff` | Default background for forms, tables, white-mode sections. |
| **Canvas Dark** | `#000000` | Hero sections, dark-mode cards, full-bleed storytelling bands. True black, never near-black. |
| **Surface Soft** | `#f4f4f4` | Subtle off-white for input backgrounds, toggle backgrounds, inert card groups. |
| **Surface Card** | `#ffffff` | Pure white card surface for feature cards and account overview. |
| **Surface Deep** | `#0a0a0a` | One step up from canvas-dark; inset cards inside dark regions. |
| **Surface Elevated** | `#16181a` | Luminous dark surface for cards inside `canvas-dark` regions (e.g., account cards on dark dashboard). |

## Text & Contrast

| Token | Value | Use |
|---|---|---|
| **Ink** | `#191c1f` | Primary text colour on light surfaces. Warmer than pure black for legibility. |
| **Body** | `#1f2226` | Long-form body text where `ink` would feel sharp. |
| **Charcoal** | `#3a3d40` | Captions, secondary navigation, muted headings. |
| **Mute** | `#505a63` | Supporting text, secondary information. |
| **Stone** | `#8d969e` | Metadata, subtle captions, tertiary labels. |
| **Faint** | `#c9c9cd` | Disabled foreground, low-contrast dividers. |
| **On-Dark** | `#ffffff` | Primary text on dark surfaces. |
| **On-Dark Mute** | `rgba(255,255,255,0.72)` | Secondary text in dark regions. |

## Dividers & Borders

| Token | Value | Use |
|---|---|---|
| **Hairline Light** | `#e2e2e7` | 1px dividers inside light-mode sections. |
| **Hairline Dark** | `rgba(255,255,255,0.12)` | 1px dividers inside dark-mode sections. |
| **Hairline Strong** | `#191c1f` | Structural full-strength borders, card outlines on light backgrounds. |

## Semantic Colours

These colours are reserved for **product illustrations and inline status indicators** — never as button surfaces.

| Token | Value | Use |
|---|---|---|
| **Success** | `#10B981` | Successful transactions, positive balance changes, confirmation states. |
| **Warning** | `#ec7e00` | Caution, pending, under-review states. Full-saturation orange. |
| **Danger** | `#e23b4a` | Errors, insufficient funds, destructive actions, block states. |
| **Info** | `#376cd5` | Informational messages, inline links on light backgrounds. |
| **Teal Accent** | `#00a87e` | Used in product mockup illustrations; transferred funds highlight. |
| **Pink Accent** | `#e61e49` | Category iconography, feature highlights. |
| **Green Text** | `#006400` | Inline success text, availability indicators. |
| **Deep Red** | `#8b0000` | Inline error text, critical alerts. |

---

# Typography

## Font Stack

- **Display & Heading**: Use **Inter Display** or **General Sans** (open-source alternatives to Aeonik Pro). Weight 500–600, tight letter-spacing on large sizes.
- **Body & UI**: **Inter** (open-source, weight 400 or 600). Positive tracking (`0.16–0.24px`) on UI labels for precision.
- **Fallback**: System fonts if neither is available (`-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto`).

## Typography Scale

| Token | Size | Weight | Line Height | Letter Spacing | Use |
|---|---|---|---|---|---|
| **Display XXL** | 136px | 600 | 1.0 | -2.72px | Hero headline — one per page (e.g., "Digital Banking Platform"). |
| **Display XL** | 80px | 600 | 1.0 | -0.8px | Section openers (e.g., "Manage Your Accounts"). |
| **Display LG** | 48px | 600 | 1.21 | -0.48px | Major sub-section titles. |
| **Display MD** | 40px | 600 | 1.2 | -0.4px | Account card headers, large balance display. |
| **Heading LG** | 32px | 600 | 1.19 | -0.32px | Plan card titles, main dashboard sections. |
| **Heading MD** | 24px | 600 | 1.33 | 0 | Section sub-titles, modal headers. |
| **Heading SM** | 20px | 600 | 1.4 | 0 | List headers, prominent labels, card titles. |
| **Body LG** | 18px | 400 | 1.56 | -0.09px | Marketing prose, hero copy. |
| **Body MD** | 16px | 400 | 1.5 | 0.24px | Default body text, button labels, form labels. |
| **Body MD Bold** | 16px | 600 | 1.5 | 0.16px | Emphatic body, transaction amount, balance display. |
| **Body SM** | 14px | 400 | 1.43 | 0 | Captions, transaction meta, secondary info. |
| **Button LG** | 20px | 600 | 1.4 | 0 | Hero CTAs (if using large buttons). |
| **Button MD** | 16px | 600 | 1.5 | 0.24px | Default button label. Standard CTA. |
| **Button SM** | 14px | 600 | 1.43 | 0 | Pill chips, secondary buttons, sub-nav. |
| **Caption** | 13px | 400 | 1.4 | 0 | Footer disclaimers, regulatory text, timestamps. |
| **Link Emph** | 16px | 700 | 1.5 | 0.24px | Emphatic inline link in dark mode. |

## Typography Principles

- **Display sizes** always run at weight 500–600 with `lineHeight: 1.0` (or 1.19–1.21 below 48px). Negative letter-spacing scales with size — bigger types tighten more.
- **Body Inter** sits at weight 400 with positive tracking (`0.24px`). The small spacing makes UI labels feel mechanical and precise — fitting fintech.
- **Balance & Amount Display** should use `body-md-bold` (16px, weight 600) for clear visual hierarchy.
- **Form Labels** should use `body-sm` (14px, weight 400) with `letter-spacing: 0.24px`.
- **Inline Links** on dark backgrounds should use `link-emph` (weight 700) to hold contrast without relying on colour alone.

---

# Spacing & Layout

## Spacing Scale

The system uses a **4px base unit** with working multiples:

| Token | Value | Use |
|---|---|---|
| **XXS** | 4px | Tight component gaps, icon padding. |
| **XS** | 6px | Button icon-text gap. |
| **SM** | 8px | Inline spacing, small component padding. |
| **MD** | 14px | Form input internal padding (vertical). |
| **LG** | 16px | Default padding, section gaps, form spacing. |
| **XL** | 24px | Card internal padding, generous gaps. |
| **XXL** | 32px | Large card padding, section spacing. |
| **XXXL** | 48px | Band spacing, major layout gaps. |
| **Block** | 80px | Hero band vertical padding. |
| **Section** | 88px | Between content sections. |
| **Band** | 120px | Hero and closing band vertical padding. |

## Layout Rules

- **Max content width**: 1200px on desktop body sections; hero bands run full-bleed.
- **Grid systems**:
  - Account grid: 2-up (desktop) → 1-up (mobile)
  - Transaction table: single column with horizontal scroll on mobile
  - Form sections: single column (semantic reading order)
- **Card padding**: Always `32px` (`spacing.xxl`) for consistent rhythm.
- **Section padding**: `88px` vertical between major sections; `120px` on hero sections.
- **Mobile cutoff**: Below 768px, horizontal padding collapses to `16px` (`spacing.lg`).

## Responsive Breakpoints

| Name | Width | Key Changes |
|---|---|---|
| **Desktop XL** | ≥ 1440px | 2-up account grid, full-width transaction table, max content 1200px. |
| **Desktop** | 1280–1439px | Container shrinks; generous side padding. |
| **Tablet Large** | 1024–1279px | 2-up account grid maintained. |
| **Tablet** | 768–1023px | Collapse to 1-up account grid; transaction table horizontal scroll. |
| **Mobile Large** | 426–767px | 1-up layout; hero text clamps to 64px; nav collapses to hamburger. |
| **Mobile** | ≤ 425px | All grids 1-up; hero text 48px; section padding collapses to 64px. |

---

# Shapes & Corners

## Border Radius Scale

| Token | Value | Use |
|---|---|---|
| **None** | 0px | Hero bands, full-bleed sections, table headers. |
| **SM** | 8px | Inline tags, small chips, icon buttons. |
| **MD** | 12px | Form inputs, download tiles, compact buttons. |
| **LG** | 20px | Feature cards, plan cards, account cards. |
| **XL** | 28px | Product mockup containers (phone bezels). |
| **Full** | 9999px | Buttons, pills, badges, tabs. |

**Principles:**
- All **buttons and pills** → `rounded-full`
- All **cards and containers** → `rounded-lg` (20px)
- All **form inputs** → `rounded-md` (12px)
- All **hero/full-bleed sections** → `rounded-none` (0px)

---

# Motion & Animation

The system uses **Framer Motion v11** for state transition feedback and micro-interactions. Animation is purposeful — it clarifies state changes without hiding content or blocking access to results.

## Motion Library

- **Library**: [Framer Motion](https://www.framer.com/motion) v11.0.0+
- **Setup**: `npm install framer-motion`
- **Bundle impact**: ~40KB gzipped; React 19 compatible
- **Token file**: `src/config/motion-tokens.ts` — centralised timing, easing, and reusable variants

## Timing Scale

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

## Easing Functions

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

## Component Animation Use Cases

### Loading & Submission

**Button submit state**
- On click: button → `disabled`, text fade out (150ms)
- Spinner fade in (150ms), centered
- On success/error: alert entrance (300ms slide-up), form accessible again
- **Don't hide** result state behind animation — error/success visible immediately

```typescript
<motion.button
  disabled={isSubmitting}
  animate={{ opacity: isSubmitting ? 0.6 : 1 }}
  transition={{ duration: MOTION_DURATION.FAST }}
>
  {isSubmitting ? <Loader2 className="animate-spin" /> : 'Submit'}
</motion.button>
```

### Form Interactions

**Password strength bar**
- Width animates on input change (150ms ease-out)
- Colour transitions match width (same duration, no stagger)

```typescript
<motion.div
  animate={{ width: `${strengthPercent}%` }}
  transition={{ duration: MOTION_DURATION.FAST, ease: MOTION_EASE.EASE_OUT }}
  className="h-1.5 bg-success-500 rounded-full"
/>
```

**Form field error message**
- Slide up + fade in (150ms) on validation trigger
- Red text in `danger` colour
- **Don't hide** the error behind animation — appear immediately

```typescript
<AnimatePresence mode="wait">
  {error && (
    <motion.div
      key="error"
      initial={{ opacity: 0, y: -10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
      transition={{ duration: MOTION_DURATION.FAST }}
      className="text-sm text-danger-500"
    >
      {error.message}
    </motion.div>
  )}
</AnimatePresence>
```

### Account & Balance Display

**Balance count-up on dashboard load**
- Old balance → new balance, count animate over 500ms
- Uses `MotionConfig` for synchronised timing
- **Don't block** access to account actions during count-up

```typescript
<motion.div className="text-display-md font-bold">
  <motion.span
    key={accountId} // Remount on account change
    initial={{ opacity: 0 }}
    animate={{ opacity: 1 }}
  >
    <MotionValue
      from={previousBalance}
      to={currentBalance}
      duration={MOTION_DURATION.SLOW}
    />
  </motion.span>
</motion.div>
```

### Card & Container Entrance

**Account card list (staggered)**
- First card enters immediately (150ms slide-up)
- Subsequent cards stagger by 100ms each (max 5 cards visible)
- **Don't stagger** beyond the viewport; only visible cards animate

```typescript
<motion.div
  initial="hidden"
  animate="visible"
  variants={{
    visible: {
      transition: {
        staggerChildren: 0.1,
        delayChildren: 0,
      },
    },
  }}
>
  {accounts.map((account, idx) => (
    <motion.div
      key={account.id}
      variants={MOTION_VARIANT.slideUp}
      transition={{ ...MOTION_VARIANT.slideUp.transition, delay: idx * 0.05 }}
    >
      <AccountCard account={account} />
    </motion.div>
  ))}
</motion.div>
```

### Modal & Alert Entrance

**Alert success/error**
- Slide up from bottom + fade in (300ms ease-out)
- Auto-dismiss after 4s (success only)
- **Keep dismissible** throughout animation

```typescript
<AnimatePresence>
  {showAlert && (
    <motion.div
      initial={MOTION_VARIANT.slideUp.initial}
      animate={MOTION_VARIANT.slideUp.animate}
      exit={MOTION_VARIANT.slideUp.exit}
      transition={MOTION_VARIANT.slideUp.transition}
      className="fixed bottom-4 right-4"
    >
      <Alert variant={alertType}>{message}</Alert>
    </motion.div>
  )}
</AnimatePresence>
```

**Modal/dialog entrance**
- Backdrop fade in (300ms)
- Content scale in (300ms ease-out) from centre
- Synchronised via `AnimatePresence`

```typescript
<AnimatePresence>
  {isOpen && (
    <>
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        transition={{ duration: MOTION_DURATION.NORMAL }}
        className="fixed inset-0 bg-black/50"
      />
      <motion.div
        initial={MOTION_VARIANT.scaleIn.initial}
        animate={MOTION_VARIANT.scaleIn.animate}
        exit={MOTION_VARIANT.scaleIn.exit}
        transition={MOTION_VARIANT.scaleIn.transition}
      >
        <Dialog>{children}</Dialog>
      </motion.div>
    </>
  )}
</AnimatePresence>
```

## Accessibility & Reduced Motion

### `prefers-reduced-motion` Support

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

### Principles

- **Respect motion preference**: If `prefers-reduced-motion: reduce` is set, reduce duration to 0 or instant transitions.
- **Never hide content**: Animation should never prevent access to interactive elements or state information.
- **Keep it under 500ms**: Longer animations feel sluggish on repeat interactions.
- **Don't stagger aggressively**: Max 100ms stagger per card; only visible items animate.
- **Provide visual feedback**: Submit states, errors, and success messages must be visible immediately, not after animation completes.

## Do's and Don'ts

### Do ✅

- Use `MOTION_DURATION.FAST` (150ms) for quick micro-interactions (button press, icon spin, focus entry).
- Use `MOTION_DURATION.NORMAL` (300ms) for state transitions (modal entrance, form visibility, error message).
- Use `MOTION_DURATION.SLOW` (500ms) for deliberate feedback (balance count-up, large card stagger, page transition).
- Create motion variants in `motion-tokens.ts` and reuse across the app.
- Wrap all transitions with `useMotionConfig()` to respect `prefers-reduced-motion`.
- Test animations on real devices — 150ms may feel fast on high-refresh desktop but sluggish on mobile.
- Animate state changes (loading → success, disabled → enabled) to clarify feedback.
- Combine entrance animations with content — card slides in while data loads, no white space flicker.

### Don't ❌

- Don't use motion to hide business state (error message timing out during animation is confusing).
- Don't stagger more than 5 items or exceed 600ms total stagger (felt as lag).
- Don't use bounce or spring easing for banking UI — keep it professional and predictable.
- Don't block form submission or action during animation — user should feel responsive, not stuck.
- Don't animate ledger rows in ways that imply records are mutable (no delete animations, no row reordering).
- Don't use colour transitions alone — pair with opacity or scale for clarity.
- Don't exceed `MOTION_DURATION.LAZY` (800ms) except for rare page transitions.
- Don't forget to test with `prefers-reduced-motion` enabled — animations must gracefully degrade.

---

# Components

## Buttons

### `button-primary` — Dark CTA on light
- **Background**: `canvas-light` (`#ffffff`)
- **Text**: `ink` (`#191c1f`)
- **Type**: `button-md` (Inter 600, 16px)
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Primary call-to-action in light sections ("Transfer", "Confirm", "Submit").
- **Hover**: Darken background to `surface-soft` (`#f4f4f4`).
- **Pressed**: Background `faint` (`#c9c9cd`).

### `button-dark` — Light CTA on dark
- **Background**: `canvas-dark` (`#000000`)
- **Text**: `on-dark` (`#ffffff`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Primary CTA on dark hero bands.

### `button-secondary` — Soft background CTA
- **Background**: `surface-soft` (`#f4f4f4`)
- **Text**: `ink` (`#191c1f`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Secondary action ("Cancel", "Learn more", "Skip").

### `button-outline` — Bordered CTA
- **Background**: Transparent
- **Border**: 1px solid `hairline-strong` (`#191c1f`)
- **Text**: `ink`
- **Type**: `button-md`
- **Padding**: `13px 27px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Tertiary action paired with primary button.

### `button-pill-sm` — Small pill chip
- **Background**: `surface-soft`
- **Text**: `ink`
- **Type**: `button-sm` (Inter 600, 14px)
- **Padding**: `8px 16px`
- **Border Radius**: `rounded-full`
- **Height**: 36px
- **Use**: Filter pills, status badges, tag chips.
- **Adjust on mobile**: Bump to 44px height via padding for touch targets.

### `button-danger` — Destructive action
- **Background**: `danger` (`#e23b4a`)
- **Text**: `on-primary` (`#ffffff`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Delete account, permanent actions.
- **Confirmation**: Always pair with a modal confirmation.

## Form Inputs

### `text-input` — Default input field
- **Background**: `canvas-light` or `surface-soft`
- **Border**: 1px solid `hairline-light` (`#e2e2e7`)
- **Text**: `ink` (`#191c1f`), placeholder `mute` (`#505a63`)
- **Type**: `body-md` (Inter 400, 16px)
- **Padding**: `14px 16px` (vertical) × `16px` (horizontal)
- **Border Radius**: `rounded-md` (12px)
- **Height**: 56px
- **Use**: Login, register, transfer amount, payee selection.
- **Focus**: Border colour → `cobalt-primary` (`#494fdf`), shadow `ring-2 ring-cobalt-primary`.
- **Error**: Border → `danger` (`#e23b4a`), helper text in red.
- **Disabled**: Background `surface-soft`, text `faint`, cursor not-allowed.

### `textarea` — Multi-line input
- **Same as `text-input`** but `min-height: 120px`, `resize: vertical`.
- **Use**: Transaction notes, feedback, special instructions.

### `select` — Dropdown input
- **Background**: `canvas-light`
- **Border**: 1px solid `hairline-light`
- **Type**: `body-md`
- **Padding**: `14px 16px`
- **Border Radius**: `rounded-md`
- **Height**: 56px
- **Arrow icon**: Use `lucide-react` ChevronDown in `charcoal` colour.
- **Use**: Account selection, currency selection, transaction type.

### `checkbox` — Checkbox input
- **Size**: 20px × 20px
- **Border Radius**: `rounded-sm` (8px)
- **Checked background**: `cobalt-primary` (`#494fdf`)
- **Checkmark**: `on-primary` (`#ffffff`), weight 3px
- **Use**: Terms agreement, notification preferences.

### `radio` — Radio button group
- **Size**: 20px × 20px (outer circle)
- **Unchecked border**: 2px solid `hairline-light`
- **Checked border**: 2px solid `cobalt-primary`
- **Checked fill**: Inner 8px circle in `cobalt-primary`
- **Use**: Account type selection, transfer destination type.

## Cards & Containers

### `card-account` — Account overview card
- **Background**: `surface-card` (`#ffffff`)
- **Border**: 1px solid `hairline-light`
- **Border Radius**: `rounded-lg` (20px)
- **Padding**: `32px`
- **Shadow**: None (elevation via border + contrast)
- **Content layout**:
  - Account name (top-left): `heading-md` (24px, 600)
  - Account type badge (top-right): `button-pill-sm`
  - Balance display (centre): `display-md` (40px, 600) in `body-md-bold` → `ink`
  - Last transaction timestamp (bottom): `body-sm`, `mute` colour
- **Use**: Dashboard account listing, account overview screen.

### `card-transaction` — Transaction row / detail card
- **Background**: `canvas-light`
- **Border**: None (divider between rows only)
- **Padding**: `16px 0` (vertical divider)
- **Content layout**:
  - Transaction type icon (left): `lucide-react` icon, `charcoal` colour
  - Counterparty name (left, bold): `body-md-bold`
  - Transaction date (left, small): `body-sm`, `mute`
  - Amount (right, bold): `body-md-bold`, green if deposit (`success`), red if withdraw (`danger`)
- **Use**: Transaction history list, statement export.
- **Detail card variant**: Full-bleed on modal, `padding: 32px`, `border-radius: rounded-lg`.

### `card-form` — Form container
- **Background**: `canvas-light`
- **Border**: 1px solid `hairline-light`
- **Border Radius**: `rounded-lg`
- **Padding**: `32px`
- **Section spacing**: `24px` between form sections
- **Use**: Transfer form, account creation, profile settings.
- **Dark mode variant**: Background `surface-elevated`, border `hairline-dark`.

## Navigation

### `nav-top` — Top navigation bar
- **Background**: `canvas-light` (light mode) or `canvas-dark` (dark mode)
- **Height**: 64px
- **Padding**: `16px 24px`
- **Content layout**:
  - Left: Logo / brand wordmark
  - Centre: Top-level nav (Dashboard, Accounts, Transactions)
  - Right: User menu, settings, logout
- **Text colour**: `ink` (light mode), `on-dark` (dark mode)
- **Type**: `button-md` for nav items
- **Responsive**: Collapse centre nav to hamburger icon at < 768px.

### `nav-breadcrumb` — Breadcrumb trail
- **Type**: `body-sm` (14px, 400)
- **Separator**: `/` or `>` in `charcoal`
- **Current page**: Bold, `ink` colour
- **Use**: Sub-pages (account detail, transaction detail).

### `nav-tab` — Tab navigation
- **Type**: `button-md`
- **Active tab**: Border-bottom 2px solid `cobalt-primary`, text `cobalt-primary`
- **Inactive tab**: Text `charcoal`, hover → background `surface-soft`
- **Use**: Filter tabs, view toggles ("All", "Sent", "Received").

## Alerts & Modals

### `alert-success` — Success feedback
- **Background**: `rgba(16, 185, 129, 0.1)` (light green tint)
- **Border**: 1px solid `success` (`#10B981`)
- **Border Radius**: `rounded-lg`
- **Padding**: `16px`
- **Icon**: CheckCircle (lucide-react), `success` colour
- **Text**: `body-sm`, `ink` colour
- **Use**: "Transfer sent", "Account created", confirmation messages.
- **Auto-dismiss**: After 4 seconds on non-critical messages.

### `alert-error` — Error feedback
- **Background**: `rgba(226, 59, 74, 0.1)` (light red tint)
- **Border**: 1px solid `danger` (`#e23b4a`)
- **Border Radius**: `rounded-lg`
- **Padding**: `16px`
- **Icon**: AlertCircle (lucide-react), `danger` colour
- **Text**: `body-sm`, `danger` colour
- **Use**: "Insufficient funds", "Invalid amount", validation errors.
- **Persistent**: Does not auto-dismiss.

### `modal` — Dialog container
- **Overlay**: `rgba(25, 28, 31, 0.5)` (dark overlay)
- **Container background**: `canvas-light`
- **Border Radius**: `rounded-lg`
- **Padding**: `32px`
- **Header**: `heading-md` (24px, 600)
- **Close button**: `button-outline`, positioned top-right
- **Buttons**: Primary + secondary at bottom
- **Max width**: 480px (mobile-friendly)
- **Use**: Confirmation dialogs, transfer details, account settings.

---

# Component Inventory

| Component | Location | Status | Notes |
|---|---|---|---|
| **Account Card** | `src/components/account-card.tsx` | ✅ Exists | Update styling to match `card-account` spec. |
| **Transaction List** | `src/components/transaction-list.tsx` | ✅ Exists | Standardize row layout per `card-transaction`. |
| **Balance Display** | `src/components/balance-chart.tsx` | ✅ Exists | Ensure `display-md` or `heading-lg` typography. |
| **Transfer Form** | `src/components/transfer-form.tsx` | ⚠️ TBD | Build form layout using `card-form` + input specs. |
| **Login Form** | `src/app/login/page.tsx` | ⚠️ TBD | Responsive form, error states, link to register. |
| **Button Variants** | `src/components/ui/button.tsx` | ✅ Exists | Ensure all variants match specs above. |
| **Input Variants** | `src/components/ui/input.tsx` | ✅ Exists | Add focus ring, error state, disabled state. |
| **Alert/Toast** | `src/components/ui/alert.tsx` | ⚠️ TBD | Implement success/error/warning variants. |
| **Modal/Dialog** | `src/components/ui/modal.tsx` | ⚠️ TBD | Build with accessible focus trap. |
| **Breadcrumb** | `src/components/breadcrumb.tsx` | ⚠️ TBD | Link navigation, semantic `<nav>`. |
| **Navigation Bar** | `src/components/nav-top.tsx` | ✅ Exists | Update branding, responsive collapse. |

---

# Accessibility

## WCAG Compliance Target: Level AA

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

# Do's and Don'ts

## Do ✅

- Use `cobalt-primary` (`#494fdf`) sparingly — reserve it for highest-priority CTAs and featured states.
- Apply `rounded-full` to every button and pill.
- Set card padding to `32px` (`spacing.xxl`) — consistent rhythm across account cards, transaction modals, and forms.
- Use `body-md-bold` (16px, weight 600) for balance display and transaction amounts — clear visual hierarchy.
- Set form input height to 56px minimum — fintech-grade accessibility and mobile touch targets.
- Run contrast checks on all colour pairs using WebAIM; aim for ≥ 4.5:1 on normal text.
- Test responsive behaviour at 1440px (desktop), 1024px (tablet), 768px (mobile), and 425px (small mobile).
- Show product mockups full-bleed inside dark sections.
- Use **Inter** for body and UI; keep **Inter Display** / **General Sans** for headings only.

## Don't ❌

- Don't use accent colours (`success`, `warning`, `danger`) as button surfaces — reserve them for inline status and illustrative elements.
- Don't pair white text with `cobalt-primary` inside body content. Cobalt is for featured surfaces only.
- Don't add drop shadows on cards. Use border + contrast for elevation.
- Don't introduce secondary brand colours beyond cobalt-primary.
- Don't loosen display `lineHeight` past 1.0 on sizes 48px+. Tight stacking is structural.
- Don't bump body Inter to weight 500. Use 400 (default) or 600 (emphatic) only.
- Don't use near-black canvas — the brand is `#000000`, not `#0a0a0a`.
- Don't pair `canvas-dark` with surfaces beyond `surface-elevated`. The dark surface ladder has only two steps.
- Don't create form inputs shorter than 56px tall on desktop (44px minimum on mobile).
- Don't hide error messages inside placeholders — always show beside or below the field with `aria-describedby`.

---

# Iteration & Maintenance

1. **Add new component**: Create variant tokens (`-pressed`, `-featured`, `-disabled`) as separate entries, not buried in prose.
2. **Update existing component**: Change spec entry only; bump version in `CHANGELOG.md`.
3. **Test responsiveness**: Every component must be tested at desktop (1440px), tablet (1024px), and mobile (425px).
4. **Accessibility review**: Run Lighthouse accessibility audit; fix contrast and keyboard navigation before shipping.
5. **Reference tokens**: Always use token names (`cobalt-primary`, `button-md`, `rounded-lg`) — don't paraphrase.

---

# Known Gaps & Future Work

## Clarified for Phase 1

- **Dark mode**: Infrastructure setup via `next-themes` is required (compatibility cost paid upfront). However, the dark mode toggle is NOT exposed to users in Phase 1; the app defaults to light mode. Phase 2 can reveal the toggle without code refactors.
- **Animation library**: Framer Motion v11 is standardised (see Motion & Animation section). Timing, easing, and component-level variants are documented; developers reference `motion-tokens.ts` for reusable patterns.
- **Font stack**: Phase 1 uses **Inter** (open-source) for all display, headings, and body text. Aeonik Pro is a future premium alternative if licensed; do not import from Google Fonts (it's commercial/local font).
- **Accessibility**: Each screen spec in FE-03 must include Accessibility Acceptance Criteria checkboxes (keyboard, screen reader, contrast, error association). See FE-05 § 5 for standardised format.
- **Money precision**: `MoneyAmount` type (`{ minor: number; currency: 'VND' }`) and utilities are defined in `src/lib/money.ts`. All form inputs use Zod moneySchema validation. No parseFloat for amounts.

## Out of Scope for Phase 1

- **Right-to-left (RTL)**: RTL language support is deferred; styles assume LTR layout.
- **Logged-in app surfaces for admin operations beyond basic list/filter**: Account suspension, user lockout, advanced audit are covered in Epic 5; scope them separately before implementation.
- **Micro-interactions beyond documented patterns**: Hover states, loading spinners, undo flows are captured in component contracts (see FE-05 § 7); expand as needed during implementation.
- **Illustration style**: Brand colour palette is defined; product-specific illustrations are documented per-feature during implementation.
- **Internationalization (i18n)**: VND only in Phase 1. Multi-currency and locale support are future scope.
