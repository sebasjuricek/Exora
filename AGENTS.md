# Working on Exora

Exora is an industrial Minecraft Java 1.21.1 mod for NeoForge and Java 21. Keep mod ID `exora`, one JAR, MIT and the checked-in Gradle wrapper. [Build pins](gradle.properties) and [build configuration](build.gradle) govern versions.

## Start or resume a milestone

1. Read the user's authorization, [design guide](docs/README.md), [roadmap](docs/ROADMAP.md), [feature scope](docs/SCOPE.md) and relevant owning specifications. Use [the audit](docs/AUDIT.md) for historical evidence. Inspect Git status, base, branch, existing review, source, data and tests before assuming work is done. Protect unrelated edits and never test on a player's only save.
2. Follow the requested base and delivery instructions. Continue on a named branch or PR when given. For new work default to updated main and a dedicated branch. Record the [assignment card](docs/ASSIGNMENTS.md#standard-assignment-card) once per authorized outcome. A narrower request stays narrow.
3. Separate present behavior from targets and tuning trials. [Baseline documents](docs/baseline/README.md) preserve earlier designs. Archiving cancels nothing. Old B1–B6 refer to oil. In 2.0 III-B is factory networks and robotics, III-C petroleum, III-D roads and III-E elective field systems.

## Work autonomously within scope

- Complete all related steps in the authorized milestone. Trace dependencies, implement necessary prerequisites, make routine design decisions, run tests, fix issues uncovered by the work and update documentation. Continue across row boundaries without waiting for another conversation, approval or merge.
- Split, combine or reorder assignments and adjust implementation details when the evidence supports it. Preserve row IDs or record their replacements, dependencies, acceptance cases and reasons. Make coherent commits at tested boundaries. Keep a short record of completed work, open cases and exact checks so another session can resume without chat history.
- Ask only for a consequential departure from the vision, a genuine blocker after reasonable recovery, an irreversible action or work outside authorization. Explain the specific decision, impact and best option. Continue independent authorized work in the meantime. Never merge without explicit authorization.

## Development rules

- Follow [progression](docs/PROGRESSION.md). Prove first builds with earlier physical resources. Preserve manual startup, service and recovery. Prefer good defaults and immediate feedback. Keep advanced routing and optimization optional for everyday use. No mandatory research currency or combat. Keep atomic, exotic and field mechanics abstract and game-focused.
- Follow the [architecture](docs/ARCHITECTURE.md). The logical server owns state. Recheck rights, loaded targets and actual acceptance. Bound work and payloads, measure cost and tune limits. Preserve resource accounting across contention, interruption and restart. Document incompatible schemas before use, protect backups and prevent silent data loss.
- Prefer data-driven recipes and narrow NeoForge adapters. Keep integrations optional. Evaluate dependencies by need, exact version, license, maintenance and verification. Support JEI discovery and Patchouli guidance for applicable content. Ensure ordinary operation without either.
- Apply the [art and interaction standard](docs/ART_AND_UX.md) to all ages and asset families. Use original or explicitly permitted work, reproducible masters and in-game evidence. Choose suitable geometry, resolution, motion, audio and layouts freely within accessibility, readability and measured performance requirements.

## Verify and deliver

Follow [validation and delivery](CONTRIBUTING.md). Check each changed behavior and the integrated milestone. Update owning specifications, status, user-facing help and [changelog](CHANGELOG.md) as relevant. Record consequential design decisions in the guide and changes to family status in the scope register. Report the revision, covered steps, evidence, skipped checks, remaining risks and next milestone. Keep incomplete criteria visible. Publish only as requested and leave reviews open unless directed otherwise.
