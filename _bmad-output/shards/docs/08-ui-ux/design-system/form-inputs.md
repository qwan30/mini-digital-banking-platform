# Form Inputs

## `text-input` — Default input field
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

## `textarea` — Multi-line input
- **Same as `text-input`** but `min-height: 120px`, `resize: vertical`.
- **Use**: Transaction notes, feedback, special instructions.

## `select` — Dropdown input
- **Background**: `canvas-light`
- **Border**: 1px solid `hairline-light`
- **Type**: `body-md`
- **Padding**: `14px 16px`
- **Border Radius**: `rounded-md`
- **Height**: 56px
- **Arrow icon**: Use `lucide-react` ChevronDown in `charcoal` colour.
- **Use**: Account selection, currency selection, transaction type.

## `checkbox` — Checkbox input
- **Size**: 20px × 20px
- **Border Radius**: `rounded-sm` (8px)
- **Checked background**: `cobalt-primary` (`#494fdf`)
- **Checkmark**: `on-primary` (`#ffffff`), weight 3px
- **Use**: Terms agreement, notification preferences.

## `radio` — Radio button group
- **Size**: 20px × 20px (outer circle)
- **Unchecked border**: 2px solid `hairline-light`
- **Checked border**: 2px solid `cobalt-primary`
- **Checked fill**: Inner 8px circle in `cobalt-primary`
- **Use**: Account type selection, transfer destination type.
