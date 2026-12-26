# Architecture

Preserve one Java 21 NeoForge JAR, `exora` IDs and the separate GameTest source set. Read [dependencies](DEPENDENCIES.md) for version pins and [progression](PROGRESSION.md) for current implementation. Package roles below describe both installed and future responsibilities. Empty packages reserve names only.

[Find a feature](#find-a-feature) · [Package owners](#who-writes-what) · [Transactions](#action-and-custody-rules) · [Route limits](#installed-bounds) · [Save support](#save-support) · [Bench](#assembly-bench-contract) · [Press](#mechanical-press-contract)

## Find a feature

Start with a [stage](PROGRESSION.md) and the registry path (for example `steam_boiler`). Search both that ID and the class name with `git grep -n -E 'steam_boiler|BoilerEntity' -- src art`. Omit unrelated paths for a narrow change.

| Follow | Source of truth |
| --- | --- |
| Registration and capabilities | [Exora](../src/main/java/exora/core/Exora.java) wires family registrars to the mod bus. Follow the family's deferred blocks, items, entity types, menus, recipe serializers and capability events. Keep IDs stable. |
| Process and stock | [Recipe data](../src/main/resources/data/exora/recipe) → recipe type and codec → server entity → [inventory](../src/main/java/exora/core/MachineInventory.java), [power](../src/main/java/exora/energy/PowerBuffer.java) or [tanks](../src/main/java/exora/energy/MachineTank.java). Look up the result ID as filenames can differ. Check [tags](../src/main/resources/data), loot and pack overrides. No Gradle data generation run is configured. |
| Persistence | Read entity save and load together with reservation snapshots, e.g. [PressSave](../src/main/java/exora/industry/PressSave.java) and [AssemblySave](../src/main/java/exora/industry/AssemblySave.java). Item charge, service wear and transfer window use [data components](../src/main/java/exora/equipment/ElectricalEquipment.java). Preserve unknown data and test supported older records. |
| Control and display | [MachineMenu](../src/main/java/exora/core/MachineMenu.java) and [MenuFields](../src/main/java/exora/core/MenuFields.java) carry shared readings. Follow specialized actions in [AssemblyMenu](../src/main/java/exora/industry/AssemblyMenu.java) and [PressActions](../src/main/java/exora/industry/PressActions.java). Start at [ExoraClient](../src/main/java/exora/core/ExoraClient.java) and family client subscribers for screens and renderers. |
| Appearance and help | [Assets](../src/main/resources/assets/exora) → blockstates → models → textures. Check language keys, sounds and subtitles, [asset census](ART_AND_UX.md#asset-inventory), [masters](../art), [JEI](../src/main/java/exora/compat/jei) and [guide entries](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries). |
| Regression | [GameTests](../src/gameTest/java/exora) mirror the domain packages. Search the fixture for the observable behavior. Client studies live in [client](../src/gameTest/java/exora/client). Use [focused validation](../CONTRIBUTING.md#choose-evidence-for-the-change). |

## Installed Mechanized boundaries

- [Stations](../src/main/java/exora/core/Stations.java) registers the shared enclosures and FE inlets. [Station](../src/main/java/exora/core/Station.java) checks the active instance, dimension, reach and ticking state. Each domain owns sharing, command and save semantics.
- [FactorySite](../src/main/java/exora/computing/FactorySite.java) constructs bounded views on demand and rechecks stores on the server thread. Open menus refresh twice per second. Read-only preview slots never enter vanilla click handling. Buttons carry a view revision. The desk limits action bursts and keeps the actual grid separate. A [stock rule](../src/main/java/exora/computing/StockRule.java) polls once per second, owns no paid work and binds to one machine incarnation and recipe. Existing bench IDs remain stable. Older lathes and furnaces acquire an additive `ShopEndpoint` when saved. No schema conversion is required. Ordinary removal of a charged station retains its FE in the dropped item. Racks and sentries release their stock separately. Placement assigns a new owner and starts with no standing orders or arming authority.
- [Road vehicles](../src/main/java/exora/vehicles/RoadVehicle.java) consume vanilla rider input on the server. The client cannot claim movement authority. Chassis, charge, paint, wear, owner and cargo save with the entity. Recover only an empty vehicle. [Fleet](../src/main/java/exora/vehicles/Fleet.java) reloads bounded motion coefficients without changing cargo size or grade.
- [Outpost](../src/main/java/exora/security/Outpost.java) has a separate owner and control policy. A [scout](../src/main/java/exora/robotics/Scout.java) returns to one assigned UUID. Detection requires loaded terrain and an available operator. Only [DefensePolicy](../src/main/java/exora/security/DefensePolicy.java) can authorize a sentry hit. No general-purpose bus action maps to that operation.

The sections below also describe future expansion contracts. The live limits are in [Factory Networks](FACTORY.md), [Vehicles](VEHICLES.md) and [Field Systems](FIELD_SYSTEMS.md).

## Who writes what

| Owner under [src/main/java/exora](../src/main/java/exora) | Authoritative data and allowed dependencies |
| --- | --- |
| `core` | Loader wiring, common identity, loaded access, action validation and small value types. Keep the registration entry point as the composition root. No dependency on devices in shared primitives. |
| `materials` and `worlds` | Materials owns IDs, tags and fluid identities. Worlds owns seeded sites, arbitration and environmental observations. Offer queries and paid grants. Neither reaches into a consuming machine. |
| `energy` | FE source credit, shared face budgets and electrical routing. Keep local mechanical receivers, thermal work and physical pipe routing explicit. No single convertible power currency. Preserve existing pipe ownership until two uses justify extracting it. |
| `industry` | Recipes, stationary controller state, plan definition and validation, job input custody and output. Depends on the above. Expose bounded status, admission and receipt operations. No dependency on a network, screen or robot. |
| `equipment` | Chargeable handhelds, wear and on-foot use. Invoke the same plan action as a builder. Never register a fake second inventory for the held item. |
| `logistics` | Belts, gates and local Buffer Crate reserves. Expose real stock and respect machine faces. Proposed clips handle short filtered routes. |
| `computing` | Wired membership, display and settlement, fixed rack inventory, crafting and stock rules. Ordinary stores and machine trays own their own goods. |
| `vehicles` | Works deployment, profiles and live hull custody. Use existing Service Can and electrical charge components. |
| `security` | Owned barriers, sensor pulses, approved targets and local commands. Keep controls distinct from item service. |
| `robotics` | Docks, task progress, mobile cargo and paid claims. Consume published world, industry, power and logistics operations. A local dock works without computing. Register optional task handling at the composition root to avoid reverse dependencies. |
| `science`, `aerospace`, `frontiers` | Future measurements, flight manifests and Nexus coordination respectively. Consume existing observations, service receipts and environment checks. Defer packages or services until there is a working consumer. |
| `*/client` and `compat` | Screens, sound, animation, overlays, JEI and optional adapters. Server models never import client classes. Patchouli resources describe the same facts as menus. |

Keep [data](../src/main/resources/data), [runtime assets](../src/main/resources/assets), [editable masters](../art), [offline checks](../tools) and [GameTests](../src/gameTest) separate. Use registry IDs, tagged ingredients and validated recipe codecs. Reject unknown grades, invalid faces, impossible counts, nonpositive rates, unbounded component payloads and overflows before publication. Rebuild derived catalogs on reload. Snapshot paid orders. A changed recipe invalidates an unpaid quote with a visible reason.

[Electrical production](ELECTRICAL.md#phase-b--manufacturing-and-components) keeps fuel and burn credit on the generator, paid stock in the machine and committed throughput in the local grid. Use the same rear terminal guard for pushes and pulls. Clients receive a motion sample when draw or order changes. The meter retains its last transfer and peak across saves and starts a fresh live window.

## Incremental changes

1. **Verify the source of truth.** Compare the offline graph to decoded recipes. Keep the dressing rate and optional slag port parity tests. Keep negative pack fixtures. Establish a test with the present machine before changing storage.
2. **Name one machine snapshot.** Follow the bench's existing [named view](../src/main/java/exora/industry/AssemblyView.java) pattern with instance, revision, selected recipe ID, port roles, actual draw, work, blocking reason and remedy. Keep `MenuFields` for bounded numbers. Derive the machine face, panel and automation state from the same facts. Add paged payloads only for lists or actions the menu cannot express.
3. **Share geometry before placement.** Adapt `FurnaceStructure` first. Check parity with `WorksSection.Role` and `FieldPlan` on a second shape before extracting plan utilities. Keep one controller per formed structure. Verify each family as it moves.
4. **Admit one ordered batch.** Extend the [foundry snapshot](../src/main/java/exora/industry/FoundryOrder.java) with request/step ID and result disposition. A local machine can still run independently. After the first end-to-end bench job, support another recipe, then a fluid process. The existing [FieldUnit](../src/main/java/exora/industry/FieldUnit.java) coordinates several device kinds, power, grade selection and persistence. For a change confined to one process, prefer its existing collaborator such as [GasProcess](../src/main/java/exora/industry/GasProcess.java). Extract further behavior only with a concrete second use or isolated failure and matching restart, grade and accounting fixtures. Keep device IDs, port order and save ownership stable.

## Action and custody rules

- **Authority.** The logical server thread commits world changes. A client sends intent with action ID, open menu or held tool, target identity, expected revision and bounded arguments. Check player reach at the active terminal, menu or tool. For connected endpoints verify current membership and the authorized path instead of requiring the player to stand beside every chest. Recheck dimension, instance, ticking eligibility, ownership, world limits, protection, face mode and exact stack at each affected endpoint. A replaced block at the same coordinates is a new instance. On denial send only permitted current state. Repeated requests return the same recorded result or a stale response.
- **Access.** A new site is private with full local use for its owner. Attaching an authorized coupler opts that face into ordinary terminal access. Solo setup needs no role editor. The owner grants view, use and maintain separately. View reveals permitted counts only. Use submits and takes allowed stock. Maintain changes routes, cancels others' orders or recovers jobs. Physical containers still obey their own access rules. Fitting an intake, outlet or process interface enables its specific automation on a permitted face. Recheck the owner’s continuing permission. Honor placement/use/break events and claim denials. Unsupported protected operations pause. Do not grant bypass rights to a fake player. Revocation stops new actions and preserves owned cargo.
- **State for durable jobs.** Quote → admit → stage → run → ready → deliver → acknowledge. Keep short inventory operations direct. A terminal click does not require a persisted delivery job. Require a durable recovery record for an unfinished transfer spanning independent owners. A quote owns nothing. Each step names one durable owner. Hold, lost power, full output, split, revoked access or unload pause at that step with a reason. Cancel returns unspent staged inputs to a checked destination or a visible recovery tray. Apply the machine's specific paid-work policy once. Never refund consumed fuel, paid travel or FE. Queues and observations cannot mint replacements.
- **Transfers.** Simulate without mutation. Recheck source and destination under a reentry guard, reserve capacity locally and commit only the actual accepted count. Stage any remainder exactly once. Settle all outputs together inside one controller. For external handlers assume neither reservation nor rollback. Isolate unexpected returns, suspend an inconsistent endpoint and preserve evidence for recovery. A separate view of the same port shares its tick budget. Test a partial accept, a changed component and competing player extraction.
- **Persistence.** Local job and inventory live together on the owning block entity. Use versioned SavedData for genuinely shared records such as module custody and paid trips. Persist stable owner/instance IDs, revision, job step, quantities, paid work and last settlement with the owner. Reconcile sender and recipient receipts before repeating an interrupted handoff. Keep completed IDs until both owners checkpoint, then compact using a per-owner acknowledged sequence. Quarantine malformed, duplicate or irreconcilable claims. Chunk and world saves can reach disk at different times. Fault-inject mismatched saves before claiming crash safety.
- **Accounting.** For every exact item plus components, and every fluid grade, opening + actual receipts + produced = closing + accepted shipments + consumed. Closing includes staged, sealed, in-flight and recovery holdings exactly once. Cancel internal transfers when summing a site. Reconcile FE separately with stored charge, fractional credit, generated, spent and lost work. Use checked wide arithmetic. Rebuild displays and indexes from owners after reload.

## Scale without fixing the final size

| Keep invariant | Leave adjustable as evidence grows |
| --- | --- |
| One authoritative writer per resource and a consistent view of membership for each operation | Desk count, terminal placement, topology, index partitioning and scheduling. A single active site authority is a starting implementation. A larger network may partition ownership without duplicating stock. |
| Checked arithmetic, validated inputs, bounded messages, no lost quantities | Storage density, machine rates, energy tiers, throughput, page size and transfer windows. Keep units explicit. Use checked wide totals internally and split large operations at the capability boundary. Preserve fractional credit. |
| Every search has finite work per tick and a safe response to overload | Graph, path and planner budgets, active job counts, route length and cadence. Resume a valid scan at its saved cursor next tick. Show pending state or a specific limit. Never expose a partial graph as complete. |
| Authorization at the actual endpoint and replay-safe settlement | Local wiring today, potentially authorized nearby wireless access, paired facilities or later interworld services. A remote observation has a timestamp and grants no right to move goods. |

For the [desk](FACTORY.md), key observations by site, dimension, endpoint instance and revision. Keep dirty indexes disposable and inventory with the owner. Use paged queries, deltas and bounded refresh for handlers without notifications. Separate interactive and bulk queues with fair progress. Throttle or refuse new work before memory or saved queues grow without bound. A limit change cannot erase existing stock, duplicate a job or strand an acknowledged transfer.

When a second facility actually needs a link, start with a named source and destination, explicit rights, cost, expiry and a durable receipt for shipment. Reuse local admission and recovery. A disconnected facility remains independently usable. Unavailable destinations pause safely. Do not turn remote monitoring into chunk loading or prebuild cross-world infrastructure. Treat later FE, heat, fuel and exotic services according to their distinct transfer rules.

## Bounded work and proof

Use `LoadedBlocks` for reads and separately require ticking for work. Invalidate on port, topology, plan, permission and chunk changes. Suspend dirty routes immediately, then coalesce by owner. Never load distant chunks to satisfy a query. Use the [installed bounds](#installed-bounds) as a comparison point. For new services trial **per level per tick** 256 new graph visits, eight plan rechecks and 32 transfer attempts across all sites, with rotating queues and a reserved share for recovery. Count failures against limits. Publish queue age and backpressure. These figures bound a scheduling turn. A factory may span many turns. Profile with existing FE and pipe workloads. Revise legacy limits only alongside tests for saturation, splits and recovery. No whole-world scan on tick, join or menu refresh.

For comparable measurements start with the same seed, JVM and machine with 1, 16 and 64 active cells, then idle equivalents. Warm up, collect at least 1,200 ticks per case, repeat under interrupted power, split/rejoin and chunk churn. Record median and p95 server ms/t, worst queue age, work counts, retained records, packet bytes per viewer and the client frame cost separately. Compare with the unchanged fixture. Investigate a rising idle slope, persistent starvation, unbounded memory or p95 approaching the 50 ms tick interval before raising caps. Profile first. An operation count alone cannot guarantee a time budget.

### Installed bounds

| Owner | Contract | Check |
| --- | --- | --- |
| [LoadedBlocks](../src/main/java/exora/core/LoadedBlocks.java) | Use `getChunkNow` for inspection. Loaded state can disappear before an unload event. Check ticking and current identity before work. | [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) |
| [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) | 256 loaded conductors per connected search. Local, reinforced and industrial sections share 32, 128 and 256 FE/t respectively across branches. Recheck the narrowest allowance under mixed traffic. | [IndustrialPowerTest](../src/gameTest/java/exora/energy/IndustrialPowerTest.java), [ExternalPowerTest](../src/gameTest/java/exora/energy/ExternalPowerTest.java) |
| [FluidRoutes](../src/main/java/exora/energy/FluidRoutes.java) | 128 connected pipes, 256 cached roots, dispatch every four ticks. Invalidate topology on chunk and connection changes. Check current availability before reuse. Keep a separate budget per medium. | [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java), [GatheringTest](../src/gameTest/java/exora/industry/GatheringTest.java) |
| [MachineTank](../src/main/java/exora/energy/MachineTank.java) and [BatchStock](../src/main/java/exora/industry/BatchStock.java) | Check every signed tank change and both output trays before publishing a conversion. Simulated space can change. Reject reentry and account for partial acceptance. | [InfrastructureTest](../src/gameTest/java/exora/energy/InfrastructureTest.java) |
| [MenuFields](../src/main/java/exora/core/MenuFields.java) | Keep a logical signed integer as two signed words. Widen multiplication before scaling a gauge. Work values can exceed 32,767. Keep field order and menu layouts matched on both sides. | [WideOrderTest](../src/gameTest/java/exora/industry/WideOrderTest.java) |

Profile with `EXORA_PROFILE_ROUTES=1` and the dedicated GameTest task without GeckoLib. [RouteLoadTest](../src/gameTest/java/exora/energy/RouteLoadTest.java) compares loaded planes with shared receivers. At 128 nodes a previous [routing study](https://github.com/sebasjuricek/Exora/commit/25be53c2a3191b0b9ecf5869f78aaeb86a4cafb2) measured 24.25 µs per simulated electrical search, 2.25 µs for cached water and 29.12 µs with a rebuild. Treat these as single-machine comparisons. Measure saturation, churn and full tick cost before raising limits.

## Save support

Back up the entire stopped world, matching packs, configs and mods before an upgrade. Validate on a disposable copy and update clients and server together. A breaking change requires explicit agreement, tested migration and recovery. Unsupported records require diagnosis. Do not edit version numbers to bypass a reader. Downgrades can discard unknown blocks, components and orders.

The removed Research Bench and original Electrical starter grid have no migration. Recover stock in the previous build first. Minecraft can discard obsolete placements, inventory and FE. Preserve the unused `exora_workshop.dat` when backing up. Packs with orders above 32,767 FE need the wide codecs until those orders finish.

### Machine and item records

- [MachineInventory](../src/main/java/exora/core/MachineInventory.java) restores the declared fixed slot count. In-range slot IDs keep their stacks. An old `Size` cannot resize a port, but skipped slots are not a migration. Reordering or shrinking a layout needs a conversion.
- The Electric Press retains input and output indices, a separate fitting and a paid snapshot. `Blank` contains the real input, including ingots, count and components. Manufacturing jobs retain cost, reserved stacks and results through pack reload. If a selected bench recipe disappears, require a fresh choice for unpaid work. [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java) covers both selection and reservation.
- The generator owns remaining burn, stored FE and ash. A meter retains its last reading and peak. Live windows, path caches and tick allowances are transient. Water and steam retain IDs, tank amounts and the legacy steam flag reader. Boilers save active heat, engines save fractional credit, and pumps own their FE and water. A pipe holds no fluid. Drain placed storage before removal.
- Level I charge and reserve settings retain their meaning. Level II adds storage version 1, preserving tray mode and inventory. Drain stationary FE before moving a bank. Portable stock keeps its own charge. The dock remembers mode and stack. A fuse retains settings, timer, cartridge and latched trip. Missing `exora:service_wear` means zero. Preserve names, components and enchantments during service.
- The furnace uses slots 0–2 for iron, carbon and fuel, 3 for steel and 4 for slag. Lathe and bench use feeds 0–3 and output 4. A paid job stores exact refundable inputs, outputs, cost and spent work. Furnace heat is spent. A conveyor and gate save actual cargo, entry and travel. A gate's comparison sample is never a second drop. Crates keep stock and reserve preference.

### Reserves and petroleum

[Reserves](../src/main/java/exora/worlds/Reserves.java) owns per-dimension `exora_reserves.dat` with schema and placement version 1. Preserve signed region keys, discovered sites, original grade and controller claims across profile changes. The Overworld scanner works in explored chunks. Bauxite ore generation applies to new terrain only. Unknown versions suspend access while preserving data.

[FieldSave](../src/main/java/exora/industry/FieldSave.java) checks field schema 1, unit kind, grades and credit before publishing state. On invalid data preserve the raw record and hold automation. A normally dismantled occupied controller seals actual stock and converts unfinished reservations to recoverable feed. A replacement requires review. Never refund spent heat or FE. A broken fitting pauses the owner.

| Record | Compatibility requirement |
| --- | --- |
| Gathering | Keep `gathering=1`, mill serial, paid transfers, isolated receipts, both crossing chambers, valve floors and switch latches. |
| Heat and processing | A legacy still starts with empty gas storage, charcoal and crude. Paid older jobs retain yield and heat. Save feed, heat choice and each product separately. Preserve the silo's grade and floor. |
| Tower and depot | Preserve three outlets, reserved feed, paid FE and heat, inserted can, request and delivered volume. The generator owns fractional credit. |
| Conversion | Preserve process version 1 and drum can slot 0. Initialize the new fitting empty on an older drum. Station Oil requires the physical head. Seal both converter feeds independently. Preserve governor version, mode, ratio, both buffers and remainder. |
| District | Preserve the isolation mask, common gas and FE credit, shaft phase and relay latch. Resume recovered equipment held. Resample the bank on load. |

Use [the stage tests](PROGRESSION.md#iii-c--petroleum-and-industrial-power) for real device behavior. A normal restart must restore one owner. Chunk files, player saves and dimension data are separate disk writes. Test forced termination independently. On conflicting evidence, suspend and recover against a backup. A future deferred transfer needs a durable receipt and idempotent reconciliation.

## Assembly Bench contract

The existing bench remains a shared, local machine. Its [view](../src/main/java/exora/industry/AssemblyView.java) names the current ID, facing, feed and product roles, reason, remedy, actual draw, buffer, paid FE, cost and completed count. Rear and bottom discharge. Other faces feed. Menu words 3 and 4 carry facing and batches here only. The remaining wide words and slot positions are unchanged. The old index is diagnostic. A client may briefly have no binding on open.

[Selection](../src/main/java/exora/industry/AssemblyMenu.java) uses the negotiated `exora:assembly` channel, version 1. Update both sides together. Vanilla inventory actions stay on the container protocol. An open-menu nonce, signed-in viewer, persistent bench UUID, current object at its position and recipe revision bind a request. The revision is scoped to that session and changes on catalog replacement, selection, job admission, completion or load. Tick progress cannot invalidate a choice. One successful action consumes its revision. Wrong type, missing ID, busy bench, competing viewer or stale intent cannot advance another step. The server publishes the current binding on change. A new session always starts with a fresh binding. World, ticking chunk, vanilla interaction distance, life, spectator and server world checks apply to the local menu. No remote authority, site roles or third-party claim adapter is implied.

### Supported saves and recovery

Back up the stopped world's complete directory, mod set, configs and data packs together. Verify the copy separately before upgrading. Support covers the unversioned bench emitted by PR #30 and schema 1 with `BenchId`, a five-slot inventory, 0–48 FE and a nonnegative batch counter. [Validation](../src/main/java/exora/industry/AssemblySave.java) accepts job version 1 with paid FE from zero through cost. A removed recipe can finish from its original reservation. The next batch waits for valid input and selection. Ordinary dismantling returns queued stock and reserved materials once. Paid energy stays spent.

Unknown versions or invalid local records suspend operation, deny access and retain the data for recovery. A normal bench loot drop carries the suspended record. Creative removal, explosions and modified loot can destroy evidence. Leave the block in place, stop the server, preserve that save separately and restore the complete supported backup with its matching packs and mod versions. In a copy, reopen the bench and compare owner UUID, selection, queued counts and paid work before resuming. Never strip the schema tag to force a downgrade. This boundary covers local save/reload and normal interruption. It makes no claim about corrupt region files, copied administrative NBT, cross-chunk crash atomicity or arbitrary external handlers.

## Mechanical Press contract

The [press](../src/main/java/exora/industry/MechanicalPressEntity.java) owns two trays and at most one reservation. Admission consumes exactly one blank and snapshots recipe ID, operator, result and work. A change of recipes affects the next admission. A full or incompatible tray retains completed work. On output change or load a scheduled tick retries settlement without advancing progress. This keeps slot probes and hopper transactions separate from completion. The comparator observes committed output. No background work timer runs.

The first turn uses ordinary block interaction. The version 1 [Workshop payloads](../src/main/java/exora/industry/PressActions.java) add `exora:press_turn` and `exora:press_recover`. A successful nonfinal empty-hand stroke can issue one short-lived grant to its operator. The client consumes it only while still using that crank. On receipt the server checks live machine and handle objects, level, reach, ticking, permissions, actor, empty hand, target ray, cooldown and expiry. A too-early grant may be replaced once within its original expiry. The handler re-enters normal block use. A released key schedules nothing. A packet already sent may settle. A server cannot inspect physical keys. Each approved use can buy only one stroke, even from a modified client. Reload, removal and another successful stroke invalidate old grants.

Any player in reach can continue the job. Only its starter can return it, including a finished but blocked blank. The [menu](../src/main/java/exora/industry/MechanicalPressMenu.java) ties a recovery UUID to the live viewer, open menu and reserved object. The original numerical button no longer cancels. The panel previews the output item type and count. The full item components remain authoritative in the job. Menu actions and access to trays require the original live press.

**Upgrade.** Back up the entire stopped world and its matching mods, configs and packs. Upgrade both ends together. [PressSave](../src/main/java/exora/industry/PressSave.java) accepts the unversioned PR #31 layout and `PressSchema` 1. The cooldown, trays and job persist. A hand grip never persists. Unsupported schemas or unreadable trays or jobs suspend access and keep the raw record for resave. Normal loot preserves a suspended record on a dropped press when a press item drops. Leave it in place and restore a verified complete backup. Creative deletion, missing loot, explosions and modified drops can destroy evidence. Downgrade and mixed versions are unsupported. No separate world conversion is required.

## Data owners and editable scope

| Definition | Likely source | Validation or policy |
| --- | --- | --- |
| Materials and part equivalence | Item and fluid tags, recipe data | Preserve semantic differences between interchangeable ingredient families, materials with different quality and evidence. |
| Recipes and support requirements | Recipe manager or a scoped data reload | Validate a positive duration, available outputs, typed transfer operations and reproducible conditions. Persist a recoverable definition or settlement for jobs active during a change. |
| Bodies, biomes and site rules | Minecraft world data and Exora environment definitions | Default unknown local conditions predictably. Provision a travel and recovery path for each required destination. |
| Limits and authority | Server config and durable world ownership | Bound route search, sync size, participant limits, tickets and active jobs. Keep access changes auditable where they affect another player. |

## Client, pack and server boundaries

Client code renders synchronized samples and interpolates motion. Keep optional adapters behind presence and version checks. Only the server settles work. Send bounded state changes to interested players and a full snapshot on open or resync. Revalidate every action on the game thread. For asynchronous computation, copy immutable inputs, check revisions before applying a result and discard stale work.

Recipe and profile overrides must keep stable names, valid tags, signed deltas, allowed ports and positive costs. Reject invalid data before use. Rebuild caches on reload without rewriting paid terms. Test [gas codec parity](../src/gameTest/java/exora/industry/GasContractTest.java) against the [shared manifest](../src/gameTest/resources/exora/gas_orders.json). Require a second furnace item port for slag in reachability checks. Verify both successful and rejected operations.

Use [focused validation](../CONTRIBUTING.md#choose-evidence-for-the-change) on disposable worlds. A fresh development `runServer` properties file binds to loopback. Existing files retain their settings. Inspect them before running offline profiles.
