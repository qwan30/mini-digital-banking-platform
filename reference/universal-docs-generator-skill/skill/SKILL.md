# Gen Documentation Skill

## Purpose
Use this skill to generate a complete software project documentation system from a user's project idea, requirement list, business description, feature list, or technical brief.

The skill should produce documentation based on the template structure included in this package:

- Business docs
- Product docs
- Software requirements
- Architecture docs
- API docs
- Database docs
- Business flows and user flows
- UI/UX docs
- Testing docs
- Deployment docs
- Operations docs
- Handover docs

## When to Use This Skill
Use this skill when the user says something like:

- "Generate project documentation from this requirement"
- "Create docs for my software project"
- "Build BRD/PRD/SRS/API/DB/test/deploy docs"
- "Use gen document skill"
- "Tạo bộ document cho dự án này"
- "Dựa vào requirement này tạo full documentation"

## Input You May Receive
The user may provide:

- Project idea in natural language
- Business problem
- Features
- User roles / actors
- Business rules
- Data entities
- UI needs
- API needs
- Technical constraints
- Timeline/budget constraints
- Existing partial docs

If information is missing, do not stop. Make reasonable assumptions and mark them clearly in each document under `Assumptions` or `TBD`.

## Required Output Behavior
When generating documentation:

1. Create or update a `docs/` folder using the structure in `OUTPUT_STRUCTURE.md`.
2. Generate content for each relevant document.
3. Keep naming consistent across BRD, PRD, SRS, API, database, flows, UI, and tests.
4. Use traceable IDs:
   - Business Objectives: `BO-001`
   - Business Requirements: `BR-001`
   - Product Goals: `PG-001`
   - Features: `F-001`
   - User Stories: `US-001`
   - Functional Requirements: `FR-001`
   - Non-functional Requirements: `NFR-001`
   - Use Cases: `UC-001`
   - Business Flows: `BF-001`
   - Test Scenarios: `TS-001`
   - Test Cases: `TC-001`
   - Bugs: `BUG-001`
5. Include cross-document references where useful.
6. Do not invent risky legal, medical, financial, or compliance claims. Mark them as assumptions or require review.
7. Prefer practical documentation that developers, QA, product owners, and stakeholders can actually use.
8. If the user requests a downloadable result and the environment supports files, return a zip containing the generated docs.

## Generation Workflow

### Step 1: Parse the Requirement
Extract:
- Project name
- Product type
- Target users / actors
- Core problem
- Goals
- Features
- Business rules
- Entities
- Workflows
- UI/screens
- APIs/integrations
- Non-functional requirements
- Deployment target
- Constraints

### Step 2: Build a Project Model
Create an internal project model with:
- Actors
- Modules
- Entities
- Feature list
- Business rules
- State machines
- Critical flows
- Test coverage map

### Step 3: Generate Documents by Layer
Generate docs in this order:

1. `00-overview/`
2. `01-business/`
3. `02-product/`
4. `03-requirements/`
5. `04-architecture/`
6. `05-api/`
7. `06-database/`
8. `07-flows/`
9. `08-ui-ux/`
10. `09-testing/`
11. `10-deployment/`
12. `11-operations/`
13. `12-handover/`

### Step 4: Ensure Consistency
Before finishing, check:
- Every main feature has requirements.
- Every important requirement maps to at least one test case.
- Important entities appear in database docs.
- API docs match entities and flows.
- State values are consistent across docs.
- Business rules are testable.
- User roles match the permissions matrix.

### Step 5: Mark Unknowns
If details are missing, use:
- `TBD` for unknown values
- `Assumption` for inferred values
- `Open Question` for items needing stakeholder input

## Documentation Style
- Use clear Markdown.
- Prefer tables for structured information.
- Keep each document self-contained but cross-reference related docs.
- Use consistent entity names and status names.
- Avoid over-documenting trivial details.
- Include diagrams in Mermaid where helpful.

## Minimum Useful Output
For small projects, generate at least:

- `brd.md`
- `prd.md`
- `srs.md`
- `glossary.md`
- `business-rules.md`
- `architecture.md`
- `api-contract.md`
- `db-schema.md`
- `erd.md`
- `end-to-end-business-flow.md`
- `user-flow.md`
- `state-machine.md`
- `screen-list.md`
- `test-plan.md`
- `test-cases.md`
- `test-summary-report.md`
- `deployment-guide.md`
- `handover-document.md`

## Full Output
For medium or large projects, generate the full structure defined in `OUTPUT_STRUCTURE.md`.

## User-facing Completion Summary
When finished, summarize:
- What was generated
- Folder/file count
- Important assumptions
- Documents that need human review
- Link to zip/download if available
