# BMAD Shard Output Index

Generated on: 2026-05-22

## Purpose

This folder is an execution view of the project documentation. The canonical source of truth remains `docs/`; these shards make the documentation easier to consume as small implementation and review units.

## Generated Outputs

| Output | Purpose |
|---|---|
| [docs/](docs/) | Sharded view of `docs/`, preserving the original folder structure. |
| [docs/00-overview/current-implementation-status/index.md](docs/00-overview/current-implementation-status/index.md) | Sharded live repo status from the latest scan. |
| [docs/00-overview/diagram-index/index.md](docs/00-overview/diagram-index/index.md) | Sharded Mermaid diagram coverage index. |
| [docs/00-overview/master-roadmap/index.md](docs/00-overview/master-roadmap/index.md) | Sharded master roadmap. |
| [../execution-slices/index.md](../execution-slices/index.md) | Micro execution slices generated from the BMAD backlog. |
| [../planning-artifacts/micro-execution-backlog.md](../planning-artifacts/micro-execution-backlog.md) | Source backlog used to generate execution slices. |

## Shard Summary

| Source Set | Source Files | Generated Markdown Files | Notes |
|---|---:|---:|---|
| `docs/**/*.md` with at least two `##` sections | 69 | 481 | Preserves relative docs structure under `shards/docs/`. |
| `docs/00-overview/master-roadmap.md` quick shard | 1 | 8 | Kept as a direct roadmap shortcut. |

## How To Use

1. Start from [../execution-slices/index.md](../execution-slices/index.md).
2. Pick one slice and read its linked source docs.
3. Implement only the tasks in that slice.
4. Record evidence in the slice and in the canonical test or handover docs.
5. Move to the next slice only after the done evidence is clear.

## Source-Of-Truth Rule

Do not edit generated shards as the canonical documentation. If a shard exposes a gap, update the source file under [../../docs/](../../docs/) first, then regenerate the shard output.
