# Navigation

## `nav-top` — Top navigation bar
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

## `nav-breadcrumb` — Breadcrumb trail
- **Type**: `body-sm` (14px, 400)
- **Separator**: `/` or `>` in `charcoal`
- **Current page**: Bold, `ink` colour
- **Use**: Sub-pages (account detail, transaction detail).

## `nav-tab` — Tab navigation
- **Type**: `button-md`
- **Active tab**: Border-bottom 2px solid `cobalt-primary`, text `cobalt-primary`
- **Inactive tab**: Text `charcoal`, hover → background `surface-soft`
- **Use**: Filter tabs, view toggles ("All", "Sent", "Received").
