# Development roadmap

Workshop manufacturing is playable on Minecraft Java 1.21.1 and NeoForge. The original hammer, blanks, press, crank, plates and shaft assembly are the first supported factory line. The refactor adds a press panel, physical feedback, a Patchouli guide and JEI recipe access.

| Work | Status | Acceptance |
| --- | --- | --- |
| Workshop hand forming | Implemented | Both blank recipes consume one hammer use and handle the final use. |
| Mechanical pressing and handling | Implemented | Either metal works. The menu, crank, hoppers and redstone preserve job state and material ownership through interruptions. |
| Reference and discovery | Implemented | Optional guidebook and JEI cover Workshop, Electrical A–F and Mechanized A with recipes and illustrated setups. |
| Electrical A · First Local Circuit | Implemented | Drive the Dynamo by hand, route FE and finish an iron or copper plate. Verify transfer accounting and saved job recovery. |
| Electrical B · Repeat Production | Implemented | Run a coal-powered press, furnace, wire mill and electronics bench. Meter mixed-tier branches and verify sided ports, conservation and save recovery. |
| Electrical C · Local utility and storage | Implemented | Charge and carry packs, run a load from saved energy, isolate and reset a branch, and use rechargeable field tools. |
| Electrical D · Mechanical alternative and ore line | Implemented | Use a water-fed Boiler and Engine to drive the Dynamo, then feed a Crusher and recover both outputs. Check fluid accounting, blocked-output recovery, and a full burn on the dedicated GameTest server. |
| Electrical E · Engineer equipment and servicing | Implemented | Manufacture all nine pieces, recharge them, work down their capacity and overhaul the original item. Exercise charged and depleted ratings, enchantments and shared dock access. |
| Electrical F · Workshop utilities and Mechanized handoff | Implemented · playtesting pending | Buffer water between a Pump and Boiler, diagnose a branch with an Indicator, use Ash and Tailings in construction, and exercise the Workshop and Electrical panels. Validate the full survival route before tuning the foundry supply assumptions. |
| III-A · Materials and Foundry | Implemented · balance playtesting pending | [Make steel, motion parts and assemblies](ages/03-mechanized.md#a--materials-and-foundry) and feed a sorted workshop. Verify interruption and recovery with the original Electrical supply. |
| Later equipment and destinations | Proposed | Prove one manufacturing or expedition loop per slice before expanding variants. |

## Later slices

| Age | First prototype and acceptance |
| --- | --- |
| III-B · Petroleum and Industrial Power | Find and pump crude in an existing world, then refine a typed batch using only A and prior power. Close one gas-to-works loop and deliver Polymer and Synthetic Rubber. |
| III-C · Road Mobility | Drive, park, store, refuel or recharge, and recover one road hull. Follow with the Facet and Relay after server and range tests. Expand the collection only after the reusable chassis is good. |
| III-D · Factory Networks and Robotics | Ship a powered terminal and real storage modules first, then import, export, an arm and one processing request. Prove one paid expedition and a loaded farm task before adding repeated requests and higher throughput. |
| III-E · Field Systems (elective) | Validate a driven tracked hull, one authorized payload and cleanup. Then expand optional roles. Complete civilian III and IV supply with effects disabled. |
| IV · Aerospace | Make a light frame and local survey aircraft, then reuse the refinery at a Fuel Finisher and make the Moon trip with separate power, propellant, air and return supplies. Add helicopters, jets, larger civil craft and drones after local flight and recovery. |
| V · Atomic | Make Field Ceramic with an existing grid. Fit the Shield frame and return Cinder Ferrite. Prototype a modular reactor as an equipment choice and exercise a safe stop. |
| VI · Fusion | Make precision stock on an existing grid and run a productive batch on Fusion power. Refit an existing rocket for deep range. |
| VII · Orbital and Planetary | Verify a supplied lunar habitat and local glass line. Equip and run Nacre and Prism expeditions with distinct environment requirements. Validate one resupply route before a larger station. |
| VIII · Cosmic Engineering | Demonstrate a two-site utility corridor with safe travel, delivered power, authorized remote work and distinct freight. Verify recovery after either site unloads. |

### Recommended Age III implementation order

Use the [pre-B review and validation](PRE_PHASE_B_REVIEW.md) for current construction, startup, survey and performance targets. The [pre-A review](PRE_AGE_III_REVIEW.md) records the earlier assumptions. Recheck each proposal against actual recipes as it arrives.

1. Retain the Electrical fixture and [Phase A validation](#mechanized-phase-a-validation). Time a survival run to the first frame, actuator and sorter before locking balance.
2. Implement the region record and scanner on both old and new saves. Verify a manual Bauxite sample. Then add a Pumpjack, typed tanks and one refinery. Use the 22,400 FE low-site test with earlier power and charcoal. Meter a sustained 152 FE/t line on gas before tuning Level II storage.
3. After A and B, develop C and D in parallel: one road hull plus recovery, and one Network Controller plus real drive storage. Finish one physical transfer and one network-requested machine batch before scaling patterns.
4. Add the powered dock and its saved expedition transaction, then farming and further cars. Tune endurance, wait time, facility size and practical yield in a fresh survival run.
5. Add elective field systems, construction or renewable variants when the core is robust. Keep an early route to IV open through steel, petroleum, light stock and an attainable launch plant.

## Evidence for a release

Phase A validation passed on Java 21 and NeoForge 21.1.268. The Gradle build passed, and seven Phase A GameTests passed in each dedicated-server run, with and without optional integrations. They cover survival crafting, FE accounting and limits, disconnect and block-entity reload, hopper and redstone behavior, recovery on dismantling, and two simulated players sharing the crank and press. A Minecraft client with JEI and Patchouli displayed both machine panels, produced a copper plate, opened both pressing recipes from the progress bar, and displayed the guide's recipes and circuit diagram.

Phase B passed 21 dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Tests cover Workshop and Phase A regressions, a complete component chain from Workshop stock, lossless FE accounting, mixed tiers and branch reconnection, simulated transfers, hopper input and output, paused burns, backpressure and save-data recovery. A development client exercised working machines, the meter, the press and electronics JEI categories, and the Patchouli crafting pages and circuit diagram.

Phase C passed 28 required dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Seven new tests cover empty-cell recipes, a manufactured pack powering a remote press, simulated FE, shared budgets and reserve behavior, player handoff, dock hoppers, split and reload conservation, delayed fuse trip and reset, and temporary light expiry. The development client reopened the Phase B fixture world and displayed the live bank, dock and fuse panels, the JEI cell recipe and the Patchouli wiring diagram.

Phase D passed 36 required dedicated-server GameTests with and without JEI and Patchouli on Java 21 and NeoForge 21.1.268. Eight new tests cover a full boiler burn with a working ore line, pump accounting and restart, fluid and FE simulation, saved fractional steam work, relief and backpressure, shared pipe limits and reconnection, both Crusher output trays and hopper extraction, and larger storage ratings. The development client opened a test world and loaded the Exora models, JEI recipe registration and Patchouli resources. Hands-on checks of the new panels, recipe displays and guidebook pages remain open.

Phase E passed all 45 required dedicated-server GameTests both with and without JEI and Patchouli. The nine new tests cover all crafting patterns and enchantment eligibility, both vanilla equipment profiles, exact FE and wear accounting, cancelled actions, per-piece armor, Mending, anvil and grindstone handling, counted press reservations, service interruption and worn-capacity dock export. A client opened a copy of an earlier Electrical save and rendered equipped armor, held tools, the dock, the service panel, JEI’s linked service inputs and outputs, and the Patchouli recipe and overhaul pages.

Two separate clients connected to a loopback integrated server. One put a named pickaxe with 987 FE and 233 wear into the dock. The other took it through the shared menu. Both the receiving client and server saw the correct state, and the server saw one copy. In the single-client visual fixture, seven samples of the integrated server’s rolling average ranged from 5.5 to 16.4 ms/tick.

Phase F passed all 53 required dedicated-server GameTests with and without JEI and Patchouli. The eight added tests exercise Tank ports and reload, a Pump–Tank–Boiler circuit across a split, all three Indicator modes, construction recipes, exact Pump diagnostics, multi-source external FE transfer, and a two-Engine Boiler burn that delivers 51,200 FE without venting. The existing tests also cover legacy Workshop press data, production reservations, shared menus, storage, charging and servicing.

A development client loaded a copy of the Phase D fixture and rendered the Phase F blocks, the 5,500 mB tank readout, the JEI item list and the new Patchouli tank recipe and installation diagram. [Workshop fixture](images/electrical-phase-f-workshop.png) · [Tank panel](images/electrical-phase-f-tank-panel.png)

### Mechanized Phase A validation

On Java 21, NeoForge 21.1.268 and Minecraft 1.21.1 the clean build and 66 dedicated-server GameTests passed. Tested without optional mods, GeckoLib alone, GeckoLib with JEI, GeckoLib with Patchouli and all three together. The 12 new tests cover every crafting pattern and machine order, rotated chambers, unloaded edges, shared walls, slag backpressure, reformation, exact FE cost, save and recovery, conflicting menu actions, transport, filtering, Keep One and controller holds. One Coal Generator burn delivered two steel batches through a Power Meter. [Machine tests](../src/gameTest/java/exora/industry/FoundryTest.java) · [Crafting tests](../src/gameTest/java/exora/industry/FoundryCraftingTest.java) · [Handling tests](../src/gameTest/java/exora/logistics/HandlingTest.java)

The [reachability check](../tools/check_progression.py) found 89 recipes and 37 prerequisites. It separately solves the bootstrap without slag or handling. Disposable edits requiring steel for a controller, rods for a lathe, or a frame or slag for a bench all failed. Both art export checks passed. The release archive contains neither test drivers nor shaded integrations.

Development clients opened copies of an Electrical Phase E world. Observed the three machine panels and JEI categories, the Patchouli furnace and sorting diagrams, resource reload and both rendering paths. Two clients on a loopback integrated server both attempted to shift-click one frame. Both saw the tray empty and the server counted one frame across both players. A restart with a test pack changing steel from four ingots at 4,800 FE to three at 2,400 FE finished the saved order at the original terms, then the next order at the new terms. Two old preview functions in the copied world referenced the optional Patchouli book and failed to parse without it. Neither is shipped. The [existing Patchouli shortcut warning](DEPENDENCIES.md) remains.

A short client check placed 0, 1, 16 and 64 working Power Lathes in view, in that order, with GeckoLib and direct FE supply. Four late samples per stage showed 59–60 FPS at a 60 FPS cap. The integrated server's rolling average ranged from 2.17–2.55, 1.69–1.93, 1.56–1.59 and 1.53–1.57 ms/tick respectively. Warm-up and the frame cap limit comparisons. This check excludes grid distribution and sustained dedicated-server load.

**Next checks.** Time a fresh survival route, compare service and replacement costs, exercise sustained two-client dedicated play with repeated chunk turnover and confirm a retained Electrical Phase F world. Verify book shortcuts in a packaged client. Phase B remains a separate proposal.

### Release checklist

- Reproduce the production loop from a fresh save and an earlier supported save. Record fixtures and remaining playtests.
- Verify interruptions, persistent reservations, authorized actions and output commitment with GameTests. Exercise the normal client interactions and a shared dedicated-server fixture when those paths change.
- Check data-pack definitions, actual in-game recipe visibility and the resources loaded by optional integrations. Profile loaded machines and bound active work before expanding networks.
- Keep the [save compatibility notes](SAVE_COMPATIBILITY.md), [content catalog](CONTENT_CATALOG.md) and [changelog](../CHANGELOG.md) current.
