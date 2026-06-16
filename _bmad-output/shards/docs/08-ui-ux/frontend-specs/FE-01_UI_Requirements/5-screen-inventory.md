# 5. Screen Inventory

| Screen ID | Screen Name             | Route                        | Auth | Priority |
|-----------|-------------------------|------------------------------|------|----------|
| SCR-01    | Login                   | `/login`                     | ❌   | P0       |
| SCR-02    | Register                | `/register`                  | ❌   | P0       |
| SCR-03    | Dashboard               | `/dashboard`                 | ✅   | P0       |
| SCR-04    | Account Detail          | `/accounts/[accountId]`      | ✅   | P0       |
| SCR-05    | Create Account          | `/accounts/new`              | ✅   | P0       |
| SCR-06    | Transfer — Input        | `/transfer`                  | ✅   | P0       |
| SCR-07    | Transfer — Review       | `/transfer` (step 2)         | ✅   | P0       |
| SCR-08    | Transfer — Result       | `/transfer` (step 3)         | ✅   | P0       |
| SCR-09    | Deposit                 | `/deposit/[accountId]`       | ✅   | P0       |
| SCR-10    | Withdraw                | `/withdraw/[accountId]`      | ✅   | P0       |
| SCR-11    | Profile                 | `/profile`                   | ✅   | P1       |
| SCR-12    | 404 Not Found           | `not-found.tsx`              | —    | P1       |
| SCR-13    | Error Boundary          | `error.tsx`                  | —    | P1       |

---
