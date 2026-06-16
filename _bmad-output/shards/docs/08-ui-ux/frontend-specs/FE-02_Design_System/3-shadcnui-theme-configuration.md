# 3. shadcn/ui Theme Configuration

## 3.1 Installation

```bash
npx shadcn@latest init
# Select: Next.js · TypeScript · Tailwind CSS · CSS variables: yes · Style: New York
```

## 3.2 Components to Install

```bash
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker
```

## 3.3 Component → Screen Mapping

| shadcn/ui Component | Used In                                                    |
|---------------------|------------------------------------------------------------|
| `<Button>`          | All CTAs, form submits, quick actions                      |
| `<Card>`            | Account cards, review step, transaction detail             |
| `<Input>`           | Login, register, transfer, deposit forms                   |
| `<Form>`            | Wraps all React Hook Form instances                        |
| `<FormField>`       | Each field with label + Zod error message                  |
| `<Select>`          | "From account" in transfer; type filter in history         |
| `<Sheet>`           | Transaction detail bottom sheet (mobile)                   |
| `<Dialog>`          | Transaction detail modal (desktop)                         |
| `<Alert>`           | API errors, SUSPENDED account warning                      |
| `<Badge>`           | Account status, transaction type                           |
| `<Skeleton>`        | All loading states                                         |
| `<Sonner>`          | Success/error toasts                                       |
| `<Avatar>`          | User initials in nav + profile                             |
| `<Table>`           | TanStack Table wrapper for transaction history             |
| `<Pagination>`      | Transaction history pages                                  |

---
