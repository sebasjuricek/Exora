# Development roadmap

Workshop manufacturing is playable on Minecraft Java 1.21.1 and NeoForge. The original hammer, blanks, press, crank, plates and shaft assembly are the first supported factory line. The refactor adds a press panel, physical feedback, a Patchouli guide and JEI recipe access.

| Work | Status | Acceptance |
| --- | --- | --- |
| Workshop hand forming | Implemented | Both blank recipes consume one hammer use and handle the final use. |
| Mechanical pressing and handling | Implemented | Either metal works. The menu, crank, hoppers and redstone preserve job state and material ownership through interruptions. |
| Reference and discovery | Implemented | Optional guidebook and JEI cover Workshop and Electrical Phases A–B with recipes and illustrated setups. |
| Electrical A · First Local Circuit | Implemented | Drive the Dynamo by hand, route FE and finish an iron or copper plate. Verify transfer accounting and saved job recovery. |
| Electrical B · Repeat Production | Implemented | Run a coal-powered press, furnace, wire mill and electronics bench. Meter mixed-tier branches and verify sided ports, conservation and save recovery. |
| Electrical C–F | Proposed · C is next | Extend storage, steam and ore production, then build and balance the equipment set. |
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

Phase A validation passed on Java 21 and NeoForge 21.1.268. The Gradle build passed, and seven Phase A GameTests passed in each dedicated-server run, with and without optional integrations. They cover survival crafting, FE accounting and limits, disconnect and block-entity reload, hopper and redstone behavior, recovery on dismantling, and two simulated players sharing the crank and press. A Minecraft client with JEI and Patchouli displayed both machine panels, produced a copper plate, opened both pressing recipes from the progress bar, and displayed the guide's recipes and circuit diagram.

Phase B passed 21 dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Tests cover Workshop and Phase A regressions, a complete component chain from Workshop stock, lossless FE accounting, mixed tiers and branch reconnection, simulated transfers, hopper input and output, paused burns, backpressure and save-data recovery. A development client exercised working machines, the meter, the press and electronics JEI categories, and the Patchouli crafting pages and circuit diagram.

A manual start-to-finish Phase B survival run, two live networked clients, opening a legacy Workshop world, and sustained profiling of many simultaneous large circuits remain manual checks. Phase B extends the sided FE and saved-job contracts to repeat production. The next proposed slice is Electrical Phase C, local utility and storage.

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.
