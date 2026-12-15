# Architecture

## Repository scaffold

Gradle builds a single Java 21 JAR. ModDevGradle supplies the NeoForge compile environment and client and server development tasks. Mod metadata is expanded during resource processing. The entry point registers the Workshop, Electrical and Mechanized blocks, machinery, materials and equipment on the mod event bus. The remaining package directories reserve ownership for planned modules.

## Package ownership

| Package | Owns | May consume |
| --- | --- | --- |
| `exora.core` | Loader lifecycle, shared identifiers, configuration, networking entry points, permissions, storage conventions | NeoForge and Minecraft |
| `exora.materials` | Material identities, common tags, standardized components | Core |
| `exora.energy` | Mechanical, electrical, thermal, and exotic transfer contracts and implementations | Core |
| `exora.industry` | Machine recipes, inventories, work execution, multiblock orchestration | Core, Materials, Energy, proposed Worlds site query |
| `exora.science` | Calibration, measurements and instrument readings | Core, Materials, Energy, Industry |
| `exora.logistics` | Item and fluid routes, filters, physical and digital storage services | Core, Energy, Industry |
| `exora.computing` | Compute resources, network control, security devices and policy administration | Core, Energy, Logistics, Science |
| `exora.robotics` | Robot jobs, docking, capabilities and fleet controls | Core, Energy, Industry, Logistics, Computing |
| `exora.worlds` | Dimensions, environments, resources and environmental queries | Core, Materials |
| `exora.equipment` | Powersuit platform, modules, tools and servicing | Core, Energy, Industry, Worlds |
| `exora.vehicles` | Vehicle components, assemblies, cargo and driving behavior | Core, Energy, Industry, Logistics, Worlds |
| `exora.aerospace` | Rockets, spacecraft, trajectory abstractions and orbital facilities | Core, Energy, Science, Equipment, Vehicles, Worlds |
| `exora.frontiers` | Exotic applications and campaign-scale engineering | Capability APIs of earlier modules |

Dependencies in this table are proposed upper bounds. Producers of gameplay events stay independent of the consumers. For example, Industry owns machine work and emits a committed result when a consumer needs it. Science can subscribe and derive progression evidence from it.

## Foundation contracts

These are proposed boundaries for the first implementation. Use concrete types until a demonstrated second use or interoperability boundary calls for an interface.

| Contract | Responsibility |
| --- | --- |
| Material and component identity | Stable resource IDs and Minecraft tags resolve interchangeable ingredients. Definitions describe properties used by recipes. |
| Energy endpoint and transfer | Explicit energy type, access direction, maximum throughput and simulation before committed transfer. Use bounded quantities and account for losses. Expose the electrical adapter through NeoForge's integer energy capability. Keep storage level, connector compatibility and throughput independent. |
| Machine and recipe | A recipe describes ingredients, result, duration, and required capability. Persist progress and in-flight work, and commit output once per successful job. Distinguish stalled states so UI and automation can act on causes. |
| Network and maintenance | Loaded endpoints expose transfer or status. A network owns topology. Machine status describes measurable wear and servicing needs when the feature exists. |
| Environment and ownership | Query local atmosphere, gravity, temperature, and exposure. Resolve ownership and action permissions on the logical server at the point of use. |

## Lifecycle and data

Use NeoForge deferred registries for stable game objects, recipe types, menus, and serializers. Use server config for per-world settings and client config for visual preferences. Define recipe and measurement inputs with codecs or serializers appropriate to their reload path. Keep IDs stable across reloads.

Use block-entity data for machine state and world-level SavedData for shared networks and sites. Persist stable IDs with a schema version for records that need migration. Define load defaults and migration tests before changing existing schemas.

The logical server owns inventory, energy, ownership, and machine progress. Proposed design uses NeoForge payload registration for bounded, versioned messages and dedicated client packages for screens and rendering. Validate action, permission, coordinates, and current menu ownership before applying a request. Send client views on open and changes afterwards, and send a fresh snapshot on reconnect. Work from verified server state when the client is stale.

Use event-driven graph invalidation on block, chunk, or topology changes. Keep tick work bounded and schedule by loaded network or active job where possible. Avoid loading chunks just to move items, process work, or deliver a client update. Handle split and merge transitions without duplicating stored resources.

### Workshop press

The server accepts discrete crank strokes on the copper socket. The first stroke snapshots the recipe, operator, input, result and work. The top item port feeds queued input and the bottom exposes committed output. A full result commits or waits for space. The menu edits the same container as hoppers. Output removal schedules a retry after inventory transfers settle. Idle presses have no ticker.

The menu validates distance, the exact block entity, viewer and cancellation ownership. Vanilla menu data syncs progress and status. The renderer receives one representative stock item and a block event per stroke. Press save IDs and job fields are stable. [Machine standard](systems/machine-interaction.md) · [Existing saves](SAVE_COMPATIBILITY.md)

### First local circuit

The Dynamo’s existing crank receiver converts accepted strokes to a persisted FE reserve. Native dynamos push through sided FE capabilities after machine ticks. The Electric Press can also receive an external push or pull from an external FE source. Cables discover bounded loaded routes on demand. Transfer counters apply to each cable block for the server tick and never become saved energy. Device ports and the grid both enforce their rate limits on simulated and committed calls.

The Electric Press snapshots its blank, output, FE cost and progress after receiving its first FE. The server commits an output once. Menu slots and sided item capabilities share the same inventory. Saved energy and active recipe state remain with their respective block entities. Client menus and renderers read synchronized state.

### Repeat production

The Coal Generator and Dynamo share post-tick dispatch. Native consumers pull only from external FE sources before dispatch. The grid discovers bounded loaded routes and accounts for Local Cable, Reinforced Cable and two-sided Power Meter throughput in one per-block budget. Only committed transfers update the meter. Grid counts reset each tick. Device reserves and work survive local topology changes.

The Electric Furnace, Wire Mill and Electronics Workbench share a saved-order implementation and menu layout. The furnace reads vanilla smelting results at a fixed FE cost. The other two use data-driven recipes with explicit counts, with a shared recipe selector at the Workbench. Work orders snapshot exact inputs, output, recipe ID, FE cost and progress. The Electric Press extends its original format with a fitting and a recipe ID. Rendering and optional JEI stay in their client-side adapters.

### Local utility and storage

The Battery Bank extends the existing FE buffer with one shared input and output allowance. It treats local pack exchange as a real transfer and reserves stationary energy for its trays. The Charging Dock is a sided adapter to the inserted item's NeoForge energy capability and owns no second FE pool. Item charge persists and syncs as a data component. Both devices publish as backup sources after the primary generators.

The existing grid treats closed switches and armed fuses as two-sided conductors. Physical cable arms still show the connected terminals on open controls. A fuse probes the two loaded sides before native dispatch. It checks upstream supply separately from downstream requested load, so ordinary cable throughput saturation does not masquerade as demand. The fuse snapshots configuration, overload count, cartridge and trip state. Phase B production menus share their slot and control-validation code with the Phase C devices. This preserves existing processor layouts and makes the new service trays accessible through the same click and inventory rules.

### Preparation for Mechanized B

[MenuFields](../src/main/java/exora/core/MenuFields.java) transports each signed integer as a low and high word. Preserve the logical index and read the source once per refresh. This applies to MachineMenu, both press menus and the Dynamo. Custom work and FE recipes use positive integer costs and VarInt streams. Multiplication for gauges must widen before scaling. No long-valued packet or aggregate store is needed yet.

[LocalPowerGrid.Conductor](../src/main/java/exora/energy/LocalPowerGrid.java) gives a conductor its own rate and sided connections. A route takes the minimum remaining allowance across traversed positions. Include future blocks in sided capability registration. New fluid blocks use [FluidPipeBlock.Terminal](../src/main/java/exora/energy/FluidPipeBlock.java) for visible sockets and inlet routing. Invalidate the fluid topology and capabilities on placement, removal or face-role changes. Register each pipe with its exact fluid supplier, positive per-tick limit and sided pipe port. The [fixed tank](../src/main/java/exora/energy/MachineTank.java) keeps internal exchanges separate from the optional shared external rate. Owner callbacks run after all local balances change. Never include external capabilities in the atomic exchange.

Industry uses [BatchStock](../src/main/java/exora/industry/BatchStock.java) for common output checks, merges and counted reservations. Recipe choice, heat, cancellation, recovery and persistence stay with the machine. See the [proposed controller contract](#petroleum-ownership) before implementing new multiblocks.

### Proposed higher storage levels

Electrical's Battery Bank, Charging Dock, Battery Cell and Portable Battery are the implemented Level I baseline. Keep the existing identifiers, recipes, ratings, persisted values and UI. A future Level II store can reuse the bank's rating, separate line ports, reserve behavior and wide menu values. Later forms can define their own capacity, per-socket limits, compatible item or vehicle fittings, and shared transfer budget using the same concepts. Introduce a new schema or contract only when a real load exceeds the existing one. [Storage design and rating sketch](systems/energy-storage.md)

Keep a single balance under the block entity, installed equipment, item stack or assembly controller that owns it. A dock or grid view can expose that balance from an authorized endpoint. A reservation protects an amount against competing use until commitment, expiry or cancellation. The menu and the route planner read the reservation without duplicating the stored FE. Swapping a pack between a vehicle and dock transfers its stack and exact charge under one server-side operation.

The Minecraft 1.21.1 NeoForge `IEnergyStorage` methods use signed `int` values. Limit each stored/capacity value and each transaction at the adapter to the range `0..Integer.MAX_VALUE`. Allow simulation without changing resources or consuming a tick's allowance. On commit, enforce the source, destination and shared route budgets and meter only the successful exchange. Aggregate capacities and allocation totals may use checked `long` arithmetic and exact UI synchronization. If a proposed controller ever holds more FE than one capability can represent, partition its actual storage among identifiable segments with bounded port views. Invalidate sided capability caches whenever ports change or disappear. [NeoForge 1.21.1 capabilities](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/) · [NeoForge energy interface](https://github.com/neoforged/NeoForge/blob/1.21.1/src/main/java/net/neoforged/neoforge/energy/IEnergyStorage.java)

Deployment checks should exercise two opposing port requests in one tick, full and empty segments, loaded boundaries, owner changes, forced unload, save/restart and a failed transfer after simulation. Verify the sum of the individual balances and metered transfers, including when a displayed network aggregate exceeds the FE limit. Treat charged equipment, committed work and export manifests as distinct owners or records with tested recovery.

### Steam drive and dual-output manufacturing

Steam appliances own fixed-media tanks and tick on the logical server. The Boiler progresses only on a committed water-to-steam conversion. The Engine pays for the Dynamo's accepted FE with persisted fixed-point steam credit. Hand cranking and the coupled Engine use the same Dynamo reserve and sided export allowance. The Pump spaces its draws by four ticks and puts accepted water in its small local tank. Loaded fluid networks route pushes and allocate per-pipe throughput. They cache bounded topology by inlet, refresh on placement, neighbor and chunk changes, and hold no stored resources. Relief ports are served after normal sinks. Comparators update at signal thresholds and the client receives activity transitions and menu values.

The Crusher extends the production order with an ordered secondary output. Its codec and stream are specific to crushing; the Phase B recipe formats retain their original structure. Both crusher output slots are checked before the reservation and before settlement, and the output port is extraction-only. Machine screens and JEI are client adapters drawing from the same recipe and machine data.

Battery Bank capacity, line and tray rates, and reserve choices come from one rating. Menu data carries full integer amounts for larger storage tiers. Rechargeable item capacities and discharge rates are set per item; charge remains on the stack and the dock talks to the standard FE capability. A later generator can dispatch through the existing grid by providing a sided FE endpoint. Its conversion and input state stay inside the generator.

### Engineer equipment and servicing

Each piece stores charge and service wear as synced item components. Capacity and powered performance derive from those two values. Tool actions delegate to the corresponding vanilla item and armor uses the vanilla equipment slots. Dock and Bank transfers query the stack’s current FE capability. The dock publishes a model change at each visible needle position.

The loader’s bundled Mixin hooks sample confirmed server block removal, committed item use after protection checks, the armor reduction step and the XP left after ordinary Mending. Equipment attributes refresh before damage is sampled, including consecutive actions within one tick. Equipment needs no inventory ticker, player attachment or custom network payload.

Electric Press recipes can specify an input count. The default is one. The Electronics Workbench service recipe uses the existing selected order and snapshots both the original reserved piece and its restored output. Dismantling returns the original inputs. Completion publishes only the restored output. Recipe selection, blocked trays and save recovery use the existing machine contracts.

### Electrical workshop utilities

The Water Storage Tank uses separate input and output faces with one saved water balance. Pipe pushes and direct fluid handlers settle against that balance. The client receives an exact menu count and a visual gauge driven by synchronized block-entity state. The indicator uses local block state and server-side probes. Its FE mode checks simulated availability on the attached branch and never schedules a transfer.

## Shared implementation boundaries

Use `LoadedBlocks.loadedState` for server-side adjacency checks. Treat a missing chunk as an unavailable edge. Power and fluid routes share this lookup, with distinct capacity and scheduling rules. `MachineInventory` restores fixed item slots without letting a saved size change a live port layout. Keep the [save contract](SAVE_COMPATIBILITY.md) when adding slots.

The [animation fixture](ASSETS.md) is isolated in the client test sources. Keep common gameplay state independent of visual assets. See the [pre-Age III review](PRE_AGE_III_REVIEW.md) for the remaining differences between the proposed package table and the implementation.

## Mechanized Phase A

[FoundryEntity](../src/main/java/exora/industry/FoundryEntity.java) owns five fixed slots, a shared one-tick FE buffer, one saved order and a completed batch counter. Recipes use the Electrical counted part codec. The furnace requires three inputs and a secondary result. A lathe or bench can use one to four inputs. Costs range from 1 to 2,147,483,647 FE. MachineMenu validates interactions and uses signed pairs through MenuFields. A selection button carries the expected sorted index plus one, reserving zero for a missing recipe after reload. The table is sorted by recipe ID. A running order retains the original product and cost across data changes.

The [furnace structure](../src/main/java/exora/industry/FurnaceStructure.java) checks a 12-cell footprint. A revision per level invalidates the cached result after a fitting, casing, controller or chunk change. Only on revalidation does it check for complete overlapping furnaces within two horizontal blocks and one vertical block. The hatch and ports are stateless, sided capability views. Access resolves the loaded controller again, including when another mod keeps the same view after a repair. Only the controller owns the fuel, carbon, steel, optional slag and progress.

[ConveyorEntity](../src/main/java/exora/logistics/ConveyorEntity.java) stages at most eight items. After a simulated offer the source keeps the actual insertion remainder. Each endpoint attempt checks up to 27 slots and continues from the in-memory cursor on the next attempt. Empty belts probe every eight ticks. Stopped loads retry every four. A deck never pulls from another deck. Stock and route updates go to tracking clients on transitions and the renderer interpolates travel. Gate samples are configuration. The crate uses a vanilla menu over its own 18 slots. Keep One applies only to automatic extraction.

## Proposed Age III seams

- **Worlds owns regional reserves.** Use a seeded candidate function keyed by dimension, region and profile version. Persist discovered site snapshots and stable IDs. Scanner queries and a register-on-use lookup avoid loading or rewriting chunks. A reservoir rate is shared across loaded controllers by site ID. Yield demand and per-site limits are server data, never items awarded by discovery. Keep manual bootstrap sampling bounded and separately tested on existing worlds.
- **Industry owns refinery batches.** Reuse the reserved job pattern for exact item and fluid inputs, explicit FE and heat, and all product buffers. Extend the typed recipe seam only as needed for a multi-output oil batch. Use the demonstrated FE capability boundary and fluid conservation rules. Give one controller the process state and ports bounded views. Keep the A/B proof on the existing grid before introducing a trunk, renewables or new energy endpoints.
- **Logistics owns module stock.** One powered data segment indexes real Storage Module contents. A Data Cable holds no stock. Aggregate counts are derived. Stable module IDs, loaded topology, reservations and paged terminal views make references cheap and enforce merge/split semantics. Match variant data, roll back uncommitted jobs once and reconcile any machine receipt before reissuing a request. Computing can issue an approved request, while machine processing stays under Industry.
- **Robotics owns expeditions.** Persist dock, region profile, expected capacity, a paid FE debit, one deterministic result, and a due server tick under a durable operation ID. Use a bounded index for due records. Active elapsed server time can finish an already paid job while the dock is unloaded. Awarding, presenting or recovering the result must settle once even after a restart or dock removal. No offline catch-up, repeating unloaded trips, distant entity pathfinding or chunk tickets. Physically loaded farms and arms use ordinary local simulation.
- **Vehicles own one serialized hull and its role.** A bay holds assembly reservations and placement rights, without duplicating the entity or its cargo. Keep chassis, propulsion and fittings as compact data. Authoritative shared controls issue confirmed snapshots. Road/air profiles diverge only where motion and feedback differ. Practice and fictional effects use the server's explicit policy, quotas and action validation rather than sharing propulsion reservations.

Before extracting general interfaces, demonstrate a basic steel batch, typed refinery, one digital transaction, one paid trip and one drivable chassis. Adopt suitable server fixtures and measured per-tick or per-owner budgets, including a split, stale menus, contested slots and interruption at every ownership boundary. [Resources](systems/resources.md) · [Petroleum](systems/fuel.md) · [Digital storage](systems/digital-storage.md) · [Robotics](systems/robotics.md) · [Vehicle references](TECHNICAL_REFERENCES.md)

## Petroleum ownership

**[B1 implementation boundaries](FIRST_OIL.md#ownership-and-packs) and [B2 ownership](GATHERING_LINES.md#ownership-and-packs).** Gathering devices use the existing FieldUnit, MachineTank and FluidRoutes. The mill reserves one local order. A Transfer Station draws from an adjacent passive source and pays only to exchange stock between its own two tanks. Cached spans compare loaded availability for each touched chunk, including the frontier, before reuse. This handles changes in access before unload callbacks. [Gas House](GAS_HOUSE.md#ownership-and-packs) extends the same plans and tanks. GasProcess handles a fixed grade list, signed per-port quantities and an immutable paid order inside FieldUnit. FieldPower accounts for accepted FE on both push and pull. The existing still selects one of two typed orders and spends one source of heat. The remaining builds and generalizations below are proposed. Keep the existing [preparation](PRE_PHASE_B_REVIEW.md#technical-findings-and-changes), replace its four-output assumption with small, independent orders. [Process data](systems/fuel.md#order-sheet) · [Plans](catalog/petroleum.md#fixed-plans) · [Acceptance](ROADMAP.md#mechanized-b-delivery-plan)

### Boundaries and definitions

- Keep the 13-package, one-JAR layout. Worlds owns placement, sampled snapshots and the rotating site budget. Permit **Industry → Worlds** for a narrow loaded-site query and synchronous grant, an addition to the proposed dependency table. Worlds knows site keys, controller IDs, positions, eligible amount and actual settlement. It never imports a machine, keeps a tank or looks up a GUI. Equipment supplies scanner interaction. Industry owns the pump and heated processing, with server recipes. Energy owns generation, storage, local FE scheduling and existing physical fluid primitives. Logistics supplies routing appliances. Retain the concrete pipe implementation in Energy. No Energy → Industry dependency for generator formation. Put the shared footprint coordinate and occupancy checks in Core once both consumers exist, with layout-specific state in the owner.
- Put stable fluid and component identities in Materials. Keep one registered plain fluid per medium, exact equality on stored and reserved fluid, no world placement. Reuse fixed `FluidPipeBlock` registrations per supported grade and rating. A crossing or valve is a block entity terminal. No unrestricted programmable fluid in a pipe block state. Keep water/steam IDs, legacy codec, 100 mB/t node rates, dispatch and overflow behavior. Existing tanks, bank fields, meter limits and steam recipes do not change.
- Give Industry a bounded process recipe family (data codec and matching network stream). Fields include stable ID, station kind, allowed fitting, ordered item requirements with components, exact fluid IDs with port roles and amounts, allowed heat choices, total FE and max FE/t, ordered outputs and optional irreversible item conversion. Up to two process fluid inputs, one independent heater, three fluid outputs, two item requirements and two item results. Validate positive integer quantities, distinct tank indices, available slots, fit for a whole job, explicit alternatives as separate orders, no mixed types or implicit discard, and checked widened totals. Expression-free profiles only. Reject impossible empty outputs, free conversion cycles and invalid grade substitutions on reload. Provide errors with recipe and port. Define pump grades, generator fuel values and rate profiles separately. Capacity reductions need migration, never an implicit clamp.
- Reuse A's assembly and turning where their schemas fit. Keep normal crafting for empty-component predicates. Ship stable descriptive order keys. Keep the existing JEI and Patchouli adapters optional, pulling from the same valid server-synced recipes. No additional runtime library. [Selection and setup](systems/visual-language.md#the-petroleum-works)

### One writer per operation

1. **Ready.** Resolve the loaded controller by dimension, position and incarnation UUID, local facing and role. Require a complete conflict-free plan. Check permission, hold, selected order and recipe revision, exact stock, free product space and heat. Only request FE for useful work, capped at remaining cost and rated input. An input buffer can hold one tick of FE. After external calls recheck all conditions before using that buffer. Short supply is normal. One accepted FE can start a job.
2. **Reserved.** In one guarded local mutation remove exact item and fluid quantities into a private order, spend one heat choice, reserve space for its outputs, apply first FE and advance serial. Keep all reserved inputs outside public tanks. Save version, machine ID, serial, operator or automation authority, recipe ID and snapshot (including components, selected heat, fitting, port map, products, total cost and rate), paid FE, heat spent and phase. Reject changes to the fitting, medium or recipe while busy. Future stock can queue, including in the space vacated by the reservation. No reservation at a neighbor.
3. **Running or held.** Add at most the actual paid amount once per tick. Pause on invalid structure, redstone, missing power or unavailable required space. Allow collection of committed products at valid ports. Preserve the original terms on a recipe change or removal if all snapshot types still resolve. Mark the paid job pending if final validation fails. No further debit. Resume automatically on repair or release. Stop-after-job is distinct from immediate hold.
4. **Settlement.** Guard against reentry. Revalidate all slots and tanks. Stage item merges using [BatchStock](../src/main/java/exora/industry/BatchStock.java). [MachineTank.exchange](../src/main/java/exora/energy/MachineTank.java) validates distinct local tanks and applies signed deltas together but its callbacks run before return. Bind those callbacks to a deferred dirty flag within the owner's mutation. Preflight the complete write set, then perform only infallible local changes, including tray merges, cleared order and last-settled serial. Publish dirty state, menus, capability changes, neighbors and one completion event only afterwards. Never expose a partly settled order. Do not reuse this operation for foreign handlers.
5. **Stop and recover.** Breaking a section drops just that part. Block ordinary ports until repaired. Stop admitting new jobs on a controller stop. Permit the initiating operator or authorized maintainer to cancel. Return the entire reserved feed exactly once to a private recovery tray/tanks if the normal inlets have refilled. Block new starts until recovery is clear. Paid FE and spent heat never return. A committed order can only be collected. Drain controls show the precise remainder even if the machine has no power.
6. **Dismantle.** For survival removal of an occupied B controller, tank, valve or inline appliance, produce **one** non-stackable sealed form of that same block. Carry its versioned stock, queued trays, fitting, recovery and uncommitted feed, remaining FE and fuel credit. Cancel the job as above. Release the claim and invalidate the old identity. Suppress all competing inventory/loot drops. Restore into a new incarnation once on placement, with automation held until reviewed. No site rights travel with the item. For an empty unit drop the ordinary block. A storage bank follows its separately documented charge policy. Disallow piston movement, filled crafting ingredients, nested sealed items and state-bearing pick-block copies. Test explosions with one recovery path under ordinary drop rules. Normal destruction of dropped items remains possible.

Use bounded server-side component codecs. Reject stock with unsupported components or excessive serialized size **on intake**, including service items, so recovery stays serializable. Send summaries to tracking clients, never nested recovery data. Quarantine unknown schemas, removed media, oversize amounts or irreconcilable owners intact with a diagnostic and authorized export/repair path. Never fall back to empty or substitute oil. A display clamp is not a save migration. [Upgrade policy](SAVE_COMPATIBILITY.md#proposed-petroleum-saves)

### Transfers, fuel and access

- **Survey and lift.** Only a currently loaded, ticking, valid head advertises a paid stroke. Rotate through bounded per-site requests on the level thread. Recheck ID, local FE and headroom under a local guard. Commit the accepted volume and FE together with that tick's grant. Discard unspent capacity. Record cooldown on successful mineral settlement. No regional tank or background simulation. Respect [the regional rules](systems/resources.md#survey-and-throughput-targets).
- **Sided service.** Treat menu, can, automatic push, neighbor drain and direct interaction as competing users of the same tank allowance. Pure simulation changes no stock, energy, counters or events. A can tray operates on a checked copy of the exact item, verifies destination room and swaps once with its local tank mutation. External calls use the declared face and the lower of requested, permitted, simulated and still available. Lock stock against reentry during execute. Settle only actual accepted quantities. For a station pull reserve local headroom first. Never discard the result of an external drain. Hold an unexpected return separately for recovery and disconnect a misbehaving endpoint. Do not promise rollback for a lying or crashing third-party capability. Prefer native adjacent pushes.
- **Generation.** For one fixed grade let available FE be credit plus spendable whole mB times the snapped value, bounded by terminal, common remaining rating, cable and actual demand. For an accepted draw D, take the smallest nonnegative whole mB covering D after existing credit. New credit equals old credit plus that conversion minus D. For example, 192 from Motor Fuel spends two mB and retains 64 FE. The next 192 needs one. Preserve credit across disconnection, holds, reload and dismantling. Finish old credit before applying a changed profile. Use checked long intermediates. Neither simulation nor zero demand ignites fuel. No credit from tank transfers. Protect the spendable quantity during outward FE calls. A generator needs an Energy-side source adapter for post-machine scheduling and external extraction with one shared budget. In particular, [LocalPowerGrid.deliver](../src/main/java/exora/energy/LocalPowerGrid.java) calls the receiver before its final source debit. Reserve a bound locally across that call and bar competing withdrawals until actual acceptance is accounted. Do not mint fuel credit on both paths.
- **Physical access.** Start with ordinary server build/use permissions at every affected block. Public use on unprotected ground, automation only at enabled faces. Keep cancellation, mode edits, destructive recovery and release subject to operator/maintainer rights. For a placement spanning a claim boundary require authorization over the complete occupied set. Support a denial signal from server protection policy. Avoid making a persistent site claim exclusive ownership of geology. A final team policy is open. Only server-issued, short-lived menu actions in reach may change state. Recheck user, dimension, position, incarnation, menu, action bounds, expected revision, held stack and role. Drop replayed nonces and stale selection indices after reload. Send fresh status on rejection. A second viewer cannot consume the same slot, operate through an unloaded fitting or reset a reserved lift.
- **Conservation evidence.** Per medium reconcile opening + actual receipts + committed production = closing + actual shipments + consumption, counting escrow and recovery in closing until spent. For FE include stored credit, batteries, machine buffers and spent work. Treat movement between two counted endpoints as internal. Track recipe sinks and heat independently. Audit items by identity and components. Every readout is derived. No extra stock in a meter, network graph, tally or client.

### Loaded work and cost

Use [LoadedBlocks](../src/main/java/exora/core/LoadedBlocks.java) and check ticking eligibility for active work. Register a bounded reverse index of occupied positions to loaded controllers by chunk. Dirty on placement, rotation, neighbor role change, conflict and chunk transition. On load revalidate the full fixed plan and every binding before enabling capabilities. Conflicts suspend both owners. Missing chunks stay unknown. Retained views re-resolve the exact loaded owner on every operation as [A's furnace](#mechanized-phase-a) does. Invalidate sided capabilities and pipe discovery on role or medium changes. Do not put a ticker or inventory in each wall. Consider a budget of eight full plan validations per level tick, pause dirty owners until served and measure queue latency. Coalesce repeated edits per owner. Never dispatch with a stale plan.

Retain the [measured bounds](PRE_PHASE_B_REVIEW.md#routing-measurements) of 128 pipes, 256 cached roots, four-tick native pushes and 256 conductors. No additional FE topology cache. Use compact indexed loaded request lists, trial eight active heads per site with rotating waiting claims and one server scan per player per 20 ticks. No range-based ticking of all sites. Limit menu refreshes to changed values, use paired signed words via MenuFields and widen gauge arithmetic. Separate transitions and occasional quantized visual updates from near-viewer menus. Expire route details with the queried edge. Profile before changing cache invalidation or adding a global service. [Test matrix](ROADMAP.md#mechanized-b-delivery-plan)

## Proposed simulation boundaries

| Shared operation | Authoritative owner | State exchanged |
| --- | --- | --- |
| Allocate power, work or heat | Energy | Endpoint identity, accepted units and available capacity, and bounded transfer or storage results. Industry owns the job consuming the units. |
| Manufacture a part | Industry | Recipe and machine IDs, committed inputs and outputs, current job owner, durable event for completed work. Logistics sees transfer ports and Computing sees an inspectable snapshot. |
| Move or store resources | Logistics | Module-owned stock and actual transfers at permitted interfaces. Computing observes jobs; Robotics controls its own workcell, farm or expedition state. |
| Dispatch movement or a robot | Vehicles, Aerospace, or Robotics, according to operation | An operation ID, permissions, payload or cargo, route and reserve. Positions and operating state follow the authoritative owner. An expedition resolves a regional profile without simulating a terrain route. |
| Query exposure and protection | Worlds for environment, Equipment for suit | A local atmosphere/temperature/gravity snapshot, suit fitting and consumable state, and an exposure decision for the acting entity. |
| Operate a phase or stellar connection | Frontiers | Paired endpoint IDs, reachability and safe landing status, transfer receipts, reserved power, and verified completion. Energy still governs local dispatch. |

The API boundaries should follow a proved consumer. Start with concrete implementations for the first adjacent crank and press. Extract the endpoint contract when the Dynamo or another producer can use it. The same rule applies to advanced multiblocks, fictional fields and off-world jobs.

## State and lifecycle

A process can be ready, active, paused, output-blocked, or finished. A pause keeps its reservation and progress, and a canceled process has an explicit settlement rule. Commit an output and mark its job complete under one authoritative operation. Derive evidence from confirmed completion. Put persistent state next to the authority that can recover it. Track IDs across persistence and synchronization so duplicate requests, reconnects and chunk unloads cannot grant an output twice.

A network has a finite set of loaded endpoints and current route rules. Invalidate cached topology after a link, port mode or chunk changes. Keep buffers tied to block, inventory or controller state so a network split cannot copy them. Meter an actual committed transfer. Request restricted remote views on demand and expire them when the station becomes unavailable.

A multiblock must identify one controller and unique port positions. Report missing, unloaded, invalid, or conflicting parts to the controller. Stop reserving new work when invalid. Finish or pause a checkpoint according to the documented process, and settle reserved items on dismantle. Capacity and speed changes are recipe or structure properties rather than new item identities.

World-facing services can use separate checkpoints for departure, transit, arrival and reconciliation. Site records reference stable dimension, facility and route IDs. Resolving a route must respect permissions, snapshot freshness and destination safety. A persistent mission record can represent an abstract time in transit. Simulation of active entities, inventories and facility state remains bounded to loaded or explicitly budgeted sites. Off-world travel needs a clearly defined recovery location and transfer rules before adding scheduled freight. [Aerospace](systems/aerospace.md) · [Worlds](systems/worlds.md) · [Frontiers](systems/frontiers.md)

## Applied systems and shared state

Vehicles own hull identity, loadout, motion and the parked-to-active transition. Aerospace owns launch, destination and recovery transitions. Worlds owns site and environment profiles. Equipment evaluates fitted protection. Instrumentation records current readings. A changed route or unsafe loadout can hold departure.

An Industrial or Network Controller, or a later Nexus Coordinator submits a versioned job request with an authorized owner, destination, action ID and request ID. The receiving service admits work under its own policy and returns an acceptance or completion receipt. The Nexus reads energy, transit, work and freight results from the owning modules. It coordinates them using one registered corridor ID without duplicating buffers, manifests or inventory state. A later policy change can suspend a service while completed transfers stay settled.

Use validated configuration for chassis slots, route hazard requirements, site services and fictional effect presets. Staged work orders reserve items, volume, destination capacity or energy before commitment. Keep one authoritative cursor and a recoverable receipt through disconnect, chunk unload and restart. Bound route search, work, messages and chunk loading per owner and per server. A proposed Valkron collection can use campaign entitlement and equipment interfaces after license and migration review. Keep its Exora registry IDs distinct from standalone. A staged converter needs versioned item and component mappings, receipts for stack and round settlement, and coverage of player and offline storage before standalone is removed. [Collection and migration](catalog/valkron-collection.md)

## Data owners and editable scope

| Definition | Likely source | Validation or policy |
| --- | --- | --- |
| Materials and part equivalence | Item and fluid tags, recipe data | Preserve semantic differences between interchangeable ingredient families, materials with different quality and evidence. |
| Recipes and support requirements | Recipe manager or a scoped data reload | Validate a positive duration, available outputs, typed transfer operations and reproducible conditions. Persist a recoverable definition or settlement for jobs active during a change. |
| Bodies, biomes and site rules | Minecraft world data and Exora environment definitions | Default unknown local conditions predictably. Provision a travel and recovery path for each required destination. |
| Limits and authority | Server config and durable world ownership | Bound route search, sync size, participant limits, tickets and active jobs. Keep access changes auditable where they affect another player. |

Compose the first save and networking fixtures when a feature starts writing meaningful state. Future checks should cover repeated actions, one successful commit under concurrent requests, server restarts mid-operation, moved owners, blockers with full inventories, and readable reasons in the client. Any automatic JSON or datapack validation introduced later should be tested against the base survival route and a small modified pack. [Development roadmap](ROADMAP.md)

[NeoForge 1.21.1 documentation](https://docs.neoforged.net/docs/1.21.1/) · [ModDevGradle](https://github.com/neoforged/ModDevGradle)
