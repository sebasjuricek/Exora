# Development roadmap

Workshop manufacturing is playable on Minecraft Java 1.21.1 and NeoForge. The original hammer, blanks, press, crank, plates and shaft assembly are the first supported factory line. The refactor adds a press panel, physical feedback, a Patchouli guide and JEI recipe access.

| Work | Status | Acceptance |
| --- | --- | --- |
| Workshop hand forming | Implemented | Both blank recipes consume one hammer use and handle the final use. |
| Mechanical pressing and handling | Implemented | Either metal works. The menu, crank, hoppers and redstone preserve job state and material ownership through interruptions. |
| Reference and discovery | Implemented | Optional guidebook and JEI cover Workshop with actual recipes, an illustrated setup and planned age chapters. |
| Electrical phases A–B · first circuit and repeat production | Implemented | Crank a Dynamo, cable an Electric Press, then run a Coal Generator, Electric Furnace, Wire Mill and Electronics Workbench from the same stock. Job reservations survive interruption and reload. |
| Electrical phases C–D · storage, diagnostics and steam | Implemented | Battery Bank, cells, dock, meter, switch, fuse, boiler, engine, pump and pipes each report empty, full, blocked and paused states distinctly. |
| Electrical phase E · Engineer's equipment | Implemented | Nine charged pieces with iron fallback, wear, service and charge at the dock. |
| Electrical phase F · balance, reference and polish | Implemented | JEI covers three machine families and four guidebook chapters document setup and recovery. Numerical tuning remains open. |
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

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.
