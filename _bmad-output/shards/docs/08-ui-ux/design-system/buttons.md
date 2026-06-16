# Buttons

## `button-primary` — Dark CTA on light
- **Background**: `canvas-light` (`#ffffff`)
- **Text**: `ink` (`#191c1f`)
- **Type**: `button-md` (Inter 600, 16px)
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Primary call-to-action in light sections ("Transfer", "Confirm", "Submit").
- **Hover**: Darken background to `surface-soft` (`#f4f4f4`).
- **Pressed**: Background `faint` (`#c9c9cd`).

## `button-dark` — Light CTA on dark
- **Background**: `canvas-dark` (`#000000`)
- **Text**: `on-dark` (`#ffffff`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Primary CTA on dark hero bands.

## `button-secondary` — Soft background CTA
- **Background**: `surface-soft` (`#f4f4f4`)
- **Text**: `ink` (`#191c1f`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Secondary action ("Cancel", "Learn more", "Skip").

## `button-outline` — Bordered CTA
- **Background**: Transparent
- **Border**: 1px solid `hairline-strong` (`#191c1f`)
- **Text**: `ink`
- **Type**: `button-md`
- **Padding**: `13px 27px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Tertiary action paired with primary button.

## `button-pill-sm` — Small pill chip
- **Background**: `surface-soft`
- **Text**: `ink`
- **Type**: `button-sm` (Inter 600, 14px)
- **Padding**: `8px 16px`
- **Border Radius**: `rounded-full`
- **Height**: 36px
- **Use**: Filter pills, status badges, tag chips.
- **Adjust on mobile**: Bump to 44px height via padding for touch targets.

## `button-danger` — Destructive action
- **Background**: `danger` (`#e23b4a`)
- **Text**: `on-primary` (`#ffffff`)
- **Type**: `button-md`
- **Padding**: `14px 28px`
- **Border Radius**: `rounded-full`
- **Height**: 48px
- **Use**: Delete account, permanent actions.
- **Confirmation**: Always pair with a modal confirmation.
