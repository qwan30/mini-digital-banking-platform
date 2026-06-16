# Developer Onboarding

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Goal
Help a new developer understand and run the project quickly.

## First Day Checklist
- [ ] Get repository access
- [ ] Read `README.md`
- [ ] Read `docs/00-overview/documentation-index.md`
- [ ] Set up local environment
- [ ] Run tests
- [ ] Review architecture and module breakdown

## Setup Steps
```bash
# Replace with project-specific commands
cp .env.example .env
npm install
npm run dev
```

## Recommended Reading Order
1. `docs/00-overview/project-context.md`
2. `docs/01-business/brd.md`
3. `docs/02-product/prd.md`
4. `docs/03-requirements/srs.md`
5. `docs/04-architecture/architecture.md`
6. `docs/05-api/api-contract.md`
7. `docs/06-database/db-schema.md`
8. `docs/07-flows/business-flow-overview.md`


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
