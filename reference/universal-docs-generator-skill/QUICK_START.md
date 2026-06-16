# Quick Start

## Option 1: Use manually

Copy the `docs/` folder into your project and start replacing placeholders:

- `{{PROJECT_NAME}}`
- `{{VERSION}}`
- `{{OWNER}}`
- `{{AUTHOR}}`
- `{{DATE}}`
- `{{TBD}}`

## Option 2: Use with AI

Paste this command into your AI tool:

```text
Use the Gen Documentation Skill from `skill/SKILL.md`.
I will provide a project requirement. Generate the full documentation system under `docs/` using the templates.
Where information is missing, make reasonable assumptions and mark them in an Assumptions section.
```

Then provide your project idea using `PROJECT_INPUT_TEMPLATE.md`.

## Minimal command

```text
I want to build [PROJECT_DESCRIPTION].
Actors: [ACTORS].
Features: [FEATURES].
Constraints: [CONSTRAINTS].
Use the Gen Documentation Skill to generate complete project documentation.
```
