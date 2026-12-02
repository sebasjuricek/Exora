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

The Gradle build and all 32 GameTests pass on Java 21 and NeoForge 21.1.268, both with and without the optional integrations. The Phase B suite covers exact coal and charcoal accounting, sided NeoForge FE access, branch limits, simulated transfers, metering and idle readings, hopper backpressure, saved jobs and dismantling recovery. An end-to-end test splits and reconnects a shared line, forms parts in the press, mills wire and completes the workbench and motor recipes from their outputs. The Phase A fixtures include the original two-slot Electric Press inventory and an in-flight plate job.

In a singleplayer client, the Phase B JEI categories displayed their recipe inputs, yields and FE costs. The Patchouli Electrical chapter displayed the Phase B crafting pages, component costs and circuit diagrams.

Two networked clients, opening a legacy Workshop world, and sustained profiling of many simultaneous large circuits remain manual checks. Phase C can build on the sided FE, saved-job and exact-input contracts after Phase B playtest review.

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.
