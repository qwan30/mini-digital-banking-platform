# Appendix — Quick Reference

## Package Versions

```json
{
  "next":                       "^16.0.0",
  "react":                      "^19.0.0",
  "typescript":                 "^5.0.0",
  "tailwindcss":                "^4.0.0",
  "@tanstack/react-query":      "^5.0.0",
  "@tanstack/react-table":      "^8.0.0",
  "react-hook-form":            "^7.0.0",
  "@hookform/resolvers":        "^3.0.0",
  "zod":                        "^3.0.0",
  "axios":                      "^1.0.0",
  "motion":                     "^11.0.0",
  "recharts":                   "^2.0.0",
  "zustand":                    "^5.0.0",
  "sonner":                     "^1.0.0",
  "next-themes":                "^0.4.0",
  "lucide-react":               "^0.400.0"
}
```

## API Quick Reference

| Action           | Method | Endpoint                         | Auth | Special Header        |
|------------------|--------|----------------------------------|------|-----------------------|
| Register         | POST   | `/auth/register`                 | ❌   | —                     |
| Login            | POST   | `/auth/login`                    | ❌   | —                     |
| Get profile      | GET    | `/users/me`                      | ✅   | —                     |
| Create account   | POST   | `/accounts`                      | ✅   | —                     |
| List accounts    | GET    | `/accounts`                      | ✅   | —                     |
| Get account      | GET    | `/accounts/:id`                  | ✅   | —                     |
| Deposit          | POST   | `/accounts/:id/deposit`          | ✅   | —                     |
| Withdraw         | POST   | `/accounts/:id/withdraw`         | ✅   | —                     |
| Transfer         | POST   | `/transactions/transfer`         | ✅   | `X-Idempotency-Key`   |
| Txn history      | GET    | `/accounts/:id/transactions`     | ✅   | —                     |
| Get transaction  | GET    | `/transactions/:id`              | ✅   | —                     |
| Health check     | GET    | `/actuator/health`               | ❌   | —                     |

---

*Frontend API Integration Guide v2.0 — Mini Digital Banking Platform*
