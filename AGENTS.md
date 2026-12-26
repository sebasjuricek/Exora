# Working on Exora

Exora is an industrial technology mod for Minecraft Java 1.21.1, NeoForge and Java 21. Keep `exora`, one MIT JAR and the checked-in wrapper. [Developer guide](docs/README.md) · [Build and validation](CONTRIBUTING.md)

## Start with the requested outcome

1. Check Git status, base, head and any existing PR. Preserve unrelated edits. Resume the named branch when given, otherwise branch from current `main`. Respect review-only and local-only requests.
2. Find the feature in [Age → Phase → Stage → Technology / Feature](docs/PROGRESSION.md). Read its linked spec, source, resources and tests. Check only the dependencies the change touches. Trust registrations, installed data and tests for current behavior. Check [decisions](docs/DECISIONS.md) for intent and [roadmap](docs/ROADMAP.md) for delivery. Distinguish playable features from overhaul progress.
3. Work on that outcome and its necessary supporting changes. A single machine or behavior is enough. Independent stages can proceed in parallel. No assignment card, phase-wide audit or standing implementation queue.

## Keep the contracts

- The owner decides consequential additions, removals, balance, costs, mechanics, progression, vehicle and robot behavior and creative direction. Identify open choices and tradeoffs. Handle routine details autonomously and continue independent work. Keep proposals distinct from decisions.
- Preserve physical startup, manual operation and recovery. No research permission, mandatory automation or combat. Keep fictional systems game-focused.
- Follow [architecture](docs/ARCHITECTURE.md). Reuse proven adapters, menus, fixtures and masters. Keep Java changes local, recipes data-driven and client classes isolated. The logical server rechecks identity, loaded state, permissions and acceptance. Bound work and conserve items, fluids and FE across contention, interruption, reload and restart.
- Preserve registry IDs, tags, components, save schemas, pack and wire contracts. Any incompatible change needs owner agreement, a migration and tested recovery. Use disposable copies. Protect the original world.
- Review [dependencies](docs/DEPENDENCIES.md) before adding or upgrading one. Keep JEI, Patchouli and GeckoLib optional at runtime. Preserve native operation, discovery and help. Apply the [industrial art and interaction standard](docs/ART_AND_UX.md) to original models, motion, audio, legible controls and feedback.

## Verify and finish

Choose [focused checks](CONTRIBUTING.md#choose-evidence-for-the-change) first. Investigate the failing case before expanding coverage. Update the owning spec, stage status, player help and changelog only where affected. Record durable decisions [once](docs/DECISIONS.md). Use a [short handoff](CONTRIBUTING.md#resume-unfinished-work) only for unfinished work.

Follow [How to Update Documentation](docs/README.md#how-to-update-documentation). Maintain one page per subject, one progression status hierarchy and one roadmap. Edit in place and use Git for history. Do not add archives, duplicate specifications or dated replacements. Run `python -B tools/check_docs.py` for documentation changes. Treat open PRs as proposals until merged.

Make coherent commits. Open or update the appropriate PR for implementation work within the requested delivery scope. Report changes, actual checks, remaining work, risks or decisions and the PR link. Stop at the requested boundary. Never merge without explicit authorization.
