# Account Lifecycle

| State | Meaning | Allowed Customer Actions | Admin Actions |
|---|---|---|---|
| `ACTIVE` | Account can receive and send money | Deposit, withdraw, transfer, view history | Freeze or close according to rules |
| `FROZEN` | Account is restricted for risk/support reasons | View details and history only | Reactivate or close |
| `CLOSED` | Account is no longer usable | View historical records only | No mutation except approved audit annotation |
