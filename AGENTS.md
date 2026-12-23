# Working on Exora

Exora is an industrial Minecraft Java 1.21.1 mod for NeoForge and Java 21. Keep mod ID `exora`, one JAR, MIT and the checked-in Gradle wrapper. [Build pins](gradle.properties) and [build configuration](build.gradle) govern versions.

## Start a fresh session

1. Read the user's assignment, [design guide and decision log](docs/README.md), [roadmap](docs/ROADMAP.md) and the owning specification it links. Open the [audit](docs/AUDIT.md) for the original implementation. Inspect current code, recipes, tests, Git status and history before assuming a feature exists. Preserve unrelated work.
2. Distinguish current behavior, 2.0 targets and tuning proposals. All of [docs/baseline](docs/baseline/README.md) is historical, including the old roadmap and catalogs. Old B1–B6 refer to petroleum. In the redesign III-B means factory networks and robotics, III-C means petroleum, III-D means roads. Current gameplay may still use old names.
3. Choose the requested starting revision. For new work default to updated main on a dedicated branch. Verify the prerequisite rows are present. Use the [eight-field assignment card](docs/ASSIGNMENTS.md#standard-assignment-card). Work on one coherent slice and stop at its acceptance criteria. Resolve routine details from the project evidence. Explain a real blocker precisely.
4. If a design changes, update the owning page and log consequential choices and reasons in the guide. Do not promote an untested assumption to shipped status. Preserve the historical snapshot and never use a player's original world as a test fixture.

## Development rules

- Follow [progression](docs/PROGRESSION.md). Make the first instance of each technology obtainable from earlier physical resources. Keep manual starting, service and recovery routes. No mandatory badges, combat or research gate. Keep combat, atomic and exotic content abstract and game-focused.
- Apply the [architecture](docs/ARCHITECTURE.md). Keep simulation on the logical server and rendering in client code. Recheck authority and actual loaded targets. Bound every search, queue and payload. Test concurrent claims, unload and paid-job recovery. A breaking redesign may require a fresh world. Specify the boundary, protect backups and retain same-version persistence.
- Prefer data-driven recipes and narrow NeoForge adapters. Keep integrations optional. Evaluate any dependency by need, exact version, license, maintenance and verification. Use original or explicitly permitted assets with reproducible sources.
- Apply the [art and interaction standard](docs/ART_AND_UX.md) across every age. Support JEI discovery and Patchouli instructions for all applicable items, machines and processes. Ensure the complete operating path works with both absent. No mass replacement before a reviewed prototype.

## Finish the slice

Follow [validation and delivery](CONTRIBUTING.md). Build implementation changes, run targeted checks and report missing evidence. Update the relevant status, guide, player-facing documentation and [changelog](CHANGELOG.md). Keep commits scoped. Publish only as requested. Report the revision, results, known risks and next eligible assignment. Never infer merge authority from a request for a PR.
