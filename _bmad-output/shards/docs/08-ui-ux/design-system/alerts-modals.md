# Alerts & Modals

## `alert-success` — Success feedback
- **Background**: `rgba(16, 185, 129, 0.1)` (light green tint)
- **Border**: 1px solid `success` (`#10B981`)
- **Border Radius**: `rounded-lg`
- **Padding**: `16px`
- **Icon**: CheckCircle (lucide-react), `success` colour
- **Text**: `body-sm`, `ink` colour
- **Use**: "Transfer sent", "Account created", confirmation messages.
- **Auto-dismiss**: After 4 seconds on non-critical messages.

## `alert-error` — Error feedback
- **Background**: `rgba(226, 59, 74, 0.1)` (light red tint)
- **Border**: 1px solid `danger` (`#e23b4a`)
- **Border Radius**: `rounded-lg`
- **Padding**: `16px`
- **Icon**: AlertCircle (lucide-react), `danger` colour
- **Text**: `body-sm`, `danger` colour
- **Use**: "Insufficient funds", "Invalid amount", validation errors.
- **Persistent**: Does not auto-dismiss.

## `modal` — Dialog container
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
