# Product Docs

This project already has product and requirements contracts in the numbered
documentation folders. Use this folder as the harness product entrypoint and
route to the existing source-of-truth set.

## Primary Product Sources

| Area | Path |
| --- | --- |
| Business rules and scope | `../01-business/` |
| Product requirements | `../02-product/` |
| Functional and non-functional requirements | `../03-requirements/` |
| API contract | `../05-api/api-contract.md` |
| API/UI contract matrix | `../05-api/api-ui-contract-matrix.md` |
| User flows | `../07-flows/end-to-end-business-flow.md` |
| UI and screen behavior | `../08-ui-ux/` |
| Roadmap and current status | `../00-overview/master-roadmap.md`, `../00-overview/current-implementation-status.md` |

## Update Rule

When behavior changes:

1. Update the affected numbered product doc.
2. Update or create the relevant story packet.
3. Update `../TEST_MATRIX.md`.
4. Record a decision if the change affects architecture, scope, risk, or a
   previously settled product rule.
