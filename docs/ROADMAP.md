# Development roadmap

Workshop manufacturing and the first two Electrical phases are playable on Minecraft Java 1.21.1 and NeoForge. The hammer, blanks, press, crank, plates and shaft assembly remain the Workshop line. Electrical adds a hand-powered circuit, coal generation, electric processing and a component workbench, with JEI and Patchouli coverage.

| Work | Status | Acceptance |
| --- | --- | --- |
| Workshop hand forming | Implemented | Both blank recipes consume one hammer use and handle the final use. |
| Mechanical pressing and handling | Implemented | Either metal works. The menu, crank, hoppers and redstone preserve job state and material ownership through interruptions. |
| Reference and discovery | Implemented | Optional guidebook and JEI cover Workshop and the first Electrical circuit with recipes and illustrated setups. |
| Electrical A · First Local Circuit | Implemented | Drive the Dynamo by hand, route FE and finish an iron or copper plate. Verify transfer accounting and saved job recovery. |
| Electrical B · Repeat Production | Implemented | Coal Generator, Electric Furnace, Wire Mill, Electronics Workbench, Reinforced Cable and Power Meter run a repeat batch with saved jobs, face rules and measured transfer. |
| Electrical C · Local Utility and Storage | Next proposal | Approve and implement batteries, charging, switches, fuses, work light and field meter. |
| Electrical D–F | Proposed | Extend storage, steam and ore production, then build and balance the equipment set. |
| Later equipment and destinations | Proposed | Prove one manufacturing or expedition loop per slice before expanding variants. |

## Later slices

| Age | First prototype and acceptance |
| --- | --- |
| III · Mechanized | Build a steel and actuator line from Electrical coils, controls and FE. Measure backpressure and recovery. Add a utility vehicle after a useful manufacturing loop works. |
| IV · Aerospace | Build, recover and service an aircraft. Complete a round trip to the Moon with a rated craft, sealed suit and independent return supply. Restart during travel and reconcile the craft and sample. |
| V · Atomic | Make Field Ceramic with an existing grid. Fit the Shield frame and return Cinder Ferrite. Prototype a modular reactor as an equipment choice and exercise a safe stop. |
| VI · Fusion | Make precision stock on an existing grid and run a productive batch on Fusion power. Refit an existing rocket for deep range. |
| VII · Orbital and Planetary | Verify a supplied lunar habitat and local glass line. Equip and run Nacre and Prism expeditions with distinct environment requirements. Validate one resupply route before a larger station. |
| VIII · Cosmic Engineering | Demonstrate a two-site utility corridor with safe travel, delivered power, authorized remote work and distinct freight. Verify recovery after either site unloads. |

## Evidence for a release

Phase A and B validation passed on Java 21 and NeoForge 21.1.268. The Gradle build passed, and 27 GameTests passed in each dedicated-server run, with and without optional Patchouli integration; ten tests in the Phase B suite cover the new loop. They exercise survival crafting, FE accounting and limits, cable tiers and metering, generator fuel, reserve and ash stalls, full processing batches, workbench tray matching, hopper face rules, backpressure, disconnect and block-entity reload, dismantling recovery, live menu data, and Phase A compatibility. The optional Patchouli run loaded the mod and its resource reload without errors. A client-side check of the JEI categories and guidebook pages has not yet been performed in this environment and remains pending.

Two networked clients, opening a legacy Workshop world, and sustained profiling of many simultaneous large circuits remain manual checks. Phase C can build on the sided FE, saved-job and exact-input contracts after Phase B playtest review.

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.