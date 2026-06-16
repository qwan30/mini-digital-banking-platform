# Clarified for Phase 1

- **Dark mode**: Infrastructure setup via `next-themes` is required (compatibility cost paid upfront). However, the dark mode toggle is NOT exposed to users in Phase 1; the app defaults to light mode. Phase 2 can reveal the toggle without code refactors.
- **Animation library**: Framer Motion v11 is standardised (see Motion & Animation section). Timing, easing, and component-level variants are documented; developers reference `motion-tokens.ts` for reusable patterns.
- **Font stack**: Phase 1 uses **Inter** (open-source) for all display, headings, and body text. Aeonik Pro is a future premium alternative if licensed; do not import from Google Fonts (it's commercial/local font).
- **Accessibility**: Each screen spec in FE-03 must include Accessibility Acceptance Criteria checkboxes (keyboard, screen reader, contrast, error association). See FE-05 § 5 for standardised format.
- **Money precision**: `MoneyAmount` type (`{ minor: number; currency: 'VND' }`) and utilities are defined in `src/lib/money.ts`. All form inputs use Zod moneySchema validation. No parseFloat for amounts.
