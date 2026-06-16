# Universal Documentation Template + Gen Document Skill

This package contains a reusable documentation template for software projects and an AI skill called **Gen Documentation Skill**.

Use it when you want an AI assistant to generate a full project documentation system from a short requirement, product idea, feature list, or technical brief.

## What is included

- `docs/`: reusable documentation folder structure.
- `skill/SKILL.md`: AI skill instructions for generating project documentation.
- `skill/INPUT_SCHEMA.md`: recommended input format.
- `skill/OUTPUT_STRUCTURE.md`: expected output folder and file structure.
- `skill/PROMPT_TEMPLATES.md`: prompts you can paste into an AI tool.
- `scripts/create_project_docs_from_template.py`: simple script to copy the template into a new project.

## Recommended usage

1. Copy this package into a new software project.
2. Give your AI assistant the content of `skill/SKILL.md` as project instruction or skill instruction.
3. Provide a requirement using `PROJECT_INPUT_TEMPLATE.md`.
4. Ask the AI: `Use the Gen Documentation Skill to generate complete docs for this project.`

## Output goal

The generated documentation should help a team understand:

- Business requirements
- Product requirements
- Software requirements
- Architecture
- API contracts
- Database schema and data flow
- Business flows and user flows
- UI/UX design standards
- Testing strategy and test cases
- Deployment
- Operations
- Handover

## Notes

This template is intentionally generic. Keep what is useful, remove what is unnecessary, and rename module-specific files for each project.
