# 8. Out of Scope

| Feature                        | Reason Excluded                                                         |
|--------------------------------|-------------------------------------------------------------------------|
| Frontend / Mobile UI           | API-first; UI is a separate concern and not tested in GoTymeX backend   |
| Multi-currency / FX conversion | Adds domain complexity without demonstrating new engineering skills      |
| OAuth2 / Social login          | JWT is sufficient to demonstrate auth; OAuth2 adds infra, not logic     |
| Loan / lending module          | Out of Phase 1–2 scope; domain is too complex for portfolio timeline     |
| Real email/SMS notification    | Fake log output demonstrates the pattern; real provider adds config cost |
| KYC / identity verification    | Compliance domain; not relevant for this portfolio purpose              |
| Admin backoffice UI            | No user story for admin in Phase 1; defer to Phase 2+                  |
| Automated UAT with Selenium    | API integration tests are sufficient; UI test automation is separate    |

---
