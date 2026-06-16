# Cards & Containers

## `card-account` — Account overview card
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

## `card-transaction` — Transaction row / detail card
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

## `card-form` — Form container
- **Background**: `canvas-light`
- **Border**: 1px solid `hairline-light`
- **Border Radius**: `rounded-lg`
- **Padding**: `32px`
- **Section spacing**: `24px` between form sections
- **Use**: Transfer form, account creation, profile settings.
- **Dark mode variant**: Background `surface-elevated`, border `hairline-dark`.
