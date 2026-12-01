# Exora agent instructions

- Read [confirmed decisions](docs/DECISIONS.md), [architecture](docs/ARCHITECTURE.md), and the relevant system and age specifications before changing behavior. Label design proposals and document any change to a confirmed decision.
- Target Minecraft Java 1.21.1, NeoForge, Java 21, and mod ID `exora`. Keep one downloadable JAR and organize implementation in the existing `exora` packages.
- Use physical recipe ingredients, machinery and operating requirements for progression. Keep technological ages as an organizational guide. Record proposals in the catalog before implementing them.
- Implement one coherent, testable feature at a time. Use the [roadmap](docs/ROADMAP.md) to keep foundational and Workshop work ahead of advanced systems.
- Keep world simulation and machine state server-authoritative. Isolate client UI and rendering. Validate requests on the server, consider ownership and chunk lifecycle, and preserve saved data across changes.
- Prefer data-driven definitions and appropriate NeoForge APIs. Keep optional integrations behind narrow adapters and record the reason, license, version, and verification for new dependencies.
- Run `./gradlew build` for implementation changes. Add targeted unit tests or NeoForge GameTests where they cover meaningful behavior. Record the launch, multiplayer, and save/reload checks relevant to the change and note any checks still pending.
- Update the affected design documents, content statuses, and [changelog](CHANGELOG.md). Identify known limitations and the next development task.
- Use original assets or assets with documented permission. Keep atomic, exotic, and combat mechanics abstract and game-focused.

# Developer Notes

- Please make sure that all implemented items are compatible with Just Enough Items and the Patchouli Guidebook.
