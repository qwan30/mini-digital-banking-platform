# Khuym Skills Installation

Khuym workflow skills have been successfully installed from [hoangnb24/skills](https://github.com/hoangnb24/skills).

## What is Khuym?

Khuym is a **validate-first workflow system** for agentic software development. It provides a structured chain for turning ambiguous requests into reviewed, production-ready changes.

## Installed Skills

### Main Workflow Chain
- **exploring** - Socratic dialogue to lock decisions into CONTEXT.md
- **planning** - Research + synthesis into work shape (epic/phase/story)
- **validating** - Reality gate + feasibility proof (GATING SKILL - THE GATE)
- **swarming** - Launch parallel subagents with local reservations
- **executing** - Per-agent worker loop: claim → reserve → implement → close
- **reviewing** - Multi-agent review passes + 3-level verification
- **compounding** - Capture learnings for future work

### Bootstrap & Support Skills
- **using-khuym** - Bootstrap meta-skill for routing & state resume
- **dream** - Manual consolidation of learnings (on-demand)
- **debugging** - Systematic debugging for blocked workers
- **gkg** - Codebase intelligence via graph
- **writing-khuym-skills** - TDD for skills

### Standalone Skills
- **agent-creator** - Create new agents
- **animated-landing-pages** - Generate animated landing page sites
- **book-sft-pipeline** - Convert books to SFT datasets
- **bootstrap-project-context** - Bootstrap session from repo docs
- **concept-game-builder** - Turn concepts into browser games
- **prompt-leverage** - Upgrade raw prompts for execution
- **refresh-project-docs** - Refresh README/docs to match repo
- **smart-commits** - Group and commit changes cleanly
- **visual-learner** - Turn topics into interactive HTML explainers
- **xia** - Research features before implementation

## How to Use

### Starting a Khuym Workflow

Ask for any feature or complex task:

```
"Add inbound email support for the transaction dashboard"
```

The workflow proceeds through these gates:

1. **GATE 1** (after exploring): Review decisions in CONTEXT.md
2. **GATE 2** (after planning): Approve work shape
3. **GATE 3** (after validating): Approve execution (feasibility validated)
4. **GATE 4** (after reviewing): Address P1 findings before merge

### Compact Example Flow

```
khuym:exploring 
  → CONTEXT.md locked with decisions
  
khuym:planning 
  → approach.md + work shape + epic/phase/story
  
khuym:validating 
  → feasibility matrix + spikes + bead polishing (GATE)
  
khuym:swarming 
  → launch parallel workers
  
khuym:executing 
  → implement with reservations
  
khuym:reviewing 
  → multi-pass review + UAT
  
khuym:compounding 
  → learnings capture
```

## Integration with mini-digital-banking-platform

These skills complement the existing BMad workflow. You can:

1. **Use standalone skills** - e.g., `smart-commits`, `refresh-project-docs`
2. **Use full Khuym chain** - for complex features needing validation gates
3. **Combine with BMad** - use both agent perspectives for richer context

## Repository Structure

All Khuym skills are installed in:
```
.agents/skills/
├── exploring/
├── planning/
├── validating/
├── executing/
├── reviewing/
├── compounding/
├── using-khuym/
├── dream/
├── debugging/
├── gkg/
├── writing-khuym-skills/
├── agent-creator/
├── bootstrap-project-context/
├── book-sft-pipeline/
├── concept-game-builder/
├── prompt-leverage/
├── refresh-project-docs/
├── smart-commits/
├── visual-learner/
├── xia/
└── ... (and more)
```

## Source Repository

- **Repo**: https://github.com/hoangnb24/skills
- **Location in project**: `.khuym-skills/` (reference copy)
- **License**: MIT

## Next Steps

1. Try a standalone skill like `smart-commits` or `refresh-project-docs`
2. For a complex feature, start with `khuym:exploring` to lock decisions
3. Follow the workflow chain through each gate
4. Review learnings in `history/learnings/` after completion

---

For more details, see [.khuym-skills/README.md](.khuym-skills/README.md) and [.khuym-skills/AGENTS.md](.khuym-skills/AGENTS.md)
