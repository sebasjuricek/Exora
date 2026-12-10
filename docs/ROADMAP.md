# Development roadmap

Workshop manufacturing is playable on Minecraft Java 1.21.1 and NeoForge. The original hammer, blanks, press, crank, plates and shaft assembly are the first supported factory line. The refactor adds a press panel, physical feedback, a Patchouli guide and JEI recipe access.

| Work | Status | Acceptance |
| --- | --- | --- |
| Workshop hand forming | Implemented | Both blank recipes consume one hammer use and handle the final use. |
| Mechanical pressing and handling | Implemented | Either metal works. The menu, crank, hoppers and redstone preserve job state and material ownership through interruptions. |
| Reference and discovery | Implemented | Optional guidebook and JEI cover Workshop and Electrical Phases A–F with recipes and illustrated setups. |
| Electrical A · First Local Circuit | Implemented | Drive the Dynamo by hand, route FE and finish an iron or copper plate. Verify transfer accounting and saved job recovery. |
| Electrical B · Repeat Production | Implemented | Run a coal-powered press, furnace, wire mill and electronics bench. Meter mixed-tier branches and verify sided ports, conservation and save recovery. |
| Electrical C · Local utility and storage | Implemented | Charge and carry packs, run a load from saved energy, isolate and reset a branch, and use rechargeable field tools. |
| Electrical D · Mechanical alternative and ore line | Implemented | Use a water-fed Boiler and Engine to drive the Dynamo, then feed a Crusher and recover both outputs. Check fluid accounting, blocked-output recovery, and a full burn on the dedicated GameTest server. |
| Electrical E · Engineer equipment and servicing | Implemented | Manufacture all nine pieces, recharge them, work down their capacity and overhaul the original item. Exercise charged and depleted ratings, enchantments and shared dock access. |
| Electrical F · Workshop utilities and Mechanized handoff | Implemented · playtesting pending | Buffer water between a Pump and Boiler, diagnose a branch with an Indicator, use Ash and Tailings in construction, and exercise the Workshop and Electrical panels. Validate the full survival route before tuning the foundry supply assumptions. |
| Later equipment and destinations | Proposed | Prove one manufacturing or expedition loop per slice before expanding variants. |

## Later slices

| Age | First prototype and acceptance |
| --- | --- |
| III-A · Materials and Foundry | From Electrical stock, hand-feed steel, rod, frame and actuator jobs. Verify heat, FE and blocked byproduct recovery. |
| III-B · Works Power and Production | Prove a reserved conveyor job and a metered generator, trunk and Level II bank. Process a road-grade batch with typed storage and exact transfer. |
| III-C · Mobility | Drive, load, refuel or recharge, and recover a first ground vehicle. Compare electric and fuel operation over two service points before expanding fleets. |
| III-D · Applied Automation | Prove one fixed workcell and one round-trip mobile job with a return reserve. Extend to dedicated roles after reload and permissions checks. |
| III-E · Field Systems (elective) | Verify vehicle seats, manual operation, scenario permission and effect cleanup on a bounded range. Complete A–D and Aerospace supply with all field systems disabled. |
| IV · Aerospace | Build, recover and service an aircraft. Complete a round trip to the Moon with a rated craft, sealed suit and independent return supply. Restart during travel and reconcile the craft and sample. |
| V · Atomic | Make Field Ceramic with an existing grid. Fit the Shield frame and return Cinder Ferrite. Prototype a modular reactor as an equipment choice and exercise a safe stop. |
| VI · Fusion | Make precision stock on an existing grid and run a productive batch on Fusion power. Refit an existing rocket for deep range. |
| VII · Orbital and Planetary | Verify a supplied lunar habitat and local glass line. Equip and run Nacre and Prism expeditions with distinct environment requirements. Validate one resupply route before a larger station. |
| VIII · Cosmic Engineering | Demonstrate a two-site utility corridor with safe travel, delivered power, authorized remote work and distinct freight. Verify recovery after either site unloads. |

## Evidence for a release

Phase A validation passed on Java 21 and NeoForge 21.1.268. The Gradle build passed, and seven Phase A GameTests passed in each dedicated-server run, with and without optional integrations. They cover survival crafting, FE accounting and limits, disconnect and block-entity reload, hopper and redstone behavior, recovery on dismantling, and two simulated players sharing the crank and press. A Minecraft client with JEI and Patchouli displayed both machine panels, produced a copper plate, opened both pressing recipes from the progress bar, and displayed the guide's recipes and circuit diagram.

Phase B passed 21 dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Tests cover Workshop and Phase A regressions, a complete component chain from Workshop stock, lossless FE accounting, mixed tiers and branch reconnection, simulated transfers, hopper input and output, paused burns, backpressure and save-data recovery. A development client exercised working machines, the meter, the press and electronics JEI categories, and the Patchouli crafting pages and circuit diagram.

Phase C passed 28 required dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Seven new tests cover empty-cell recipes, a manufactured pack powering a remote press, simulated FE, shared budgets and reserve behavior, player handoff, dock hoppers, split and reload conservation, delayed fuse trip and reset, and temporary light expiry. The development client reopened the Phase B fixture world and displayed the live bank, dock and fuse panels, the JEI cell recipe and the Patchouli wiring diagram.

Phase D passed 36 required dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Eight new tests cover a full boiler burn with a working ore line, pump accounting and restart, fluid and FE simulation, saved fractional steam work, relief and backpressure, shared pipe limits and reconnection, both Crusher output trays and hopper extraction, and larger storage ratings. The development client opened a test world and loaded the Exora models, JEI recipe registration and Patchouli resources. Hands-on checks of the new panels, recipe displays and guidebook pages remain open.

Phase E passed all 45 required dedicated-server GameTests both with and without JEI and Patchouli. The nine new tests cover all crafting patterns and enchantment eligibility, both vanilla equipment profiles, exact FE and wear accounting, cancelled actions, per-piece armor, Mending, anvil and grindstone handling, counted press reservations, service interruption and worn-capacity dock export. A client opened a copy of an earlier Electrical save and rendered equipped armor, held tools, the dock, the service panel, JEI’s linked service inputs and outputs, and the Patchouli recipe and overhaul pages.

Two separate clients connected to a loopback integrated server. One put a named pickaxe with 987 FE and 233 wear into the dock. The other took it through the shared menu. Both the receiving client and server saw the correct state, and the server saw one copy. In the single-client visual fixture, seven samples of the integrated server’s rolling average ranged from 5.5 to 16.4 ms/tick.

Phase F passed all 53 required dedicated-server GameTests with and without JEI and Patchouli. The eight added tests exercise Tank ports and reload, a Pump–Tank–Boiler circuit across a split, all three Indicator modes, construction recipes, exact Pump diagnostics, multi-source external FE transfer, and a two-Engine Boiler burn that delivers 51,200 FE without venting. The existing tests also cover legacy Workshop press data, production reservations, shared menus, storage, charging and servicing.

A development client loaded a copy of the Phase D fixture and rendered the Phase F blocks, the 5,500 mB tank readout, the JEI item list and the new Patchouli tank recipe and installation diagram. [Workshop fixture](images/electrical-phase-f-workshop.png) · [Tank panel](images/electrical-phase-f-tank-panel.png)

Phase F release validation still needs a timed survival playthrough from spawn, sustained multiplayer play with two dedicated clients, a Workshop-only world check and profiling near the 256-conductor cap. Check panel and equipment readability at different GUI scales and the value of servicing versus crafting a spare during the survival run.

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.
