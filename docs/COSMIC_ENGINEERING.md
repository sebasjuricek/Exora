# Age VIII · Cosmic Engineering

[Progression and dependencies](PROGRESSION.md#ages-iv-to-viii) · [Products](#products) · [Scope](SCOPE.md#vehicles-science-and-exploration)

**Planned age.** The following build details, ratings, variants and operating trials are **proposed**. Carry forward earlier items at their actual capabilities. No completion flag grants access.

Lunar glass, Prism Crystal and earlier field hardware support the first installation. Resonant fields and stellar services are fictional.

The player makes and controls exotic fields, then builds dependable links between specialized sites. A Field Lattice supports phase transport and metered interdimensional services. Matter manipulation starts with explicit, bounded recovery or fabrication recipes whose feedstock and energy are visible. The core loop is fabricate field hardware, build a route, test real transfers, use the resulting infrastructure to grow an industrial network, and choose new engineering projects. The Exora Nexus begins with a surface installation on the Moon and an Overworld factory, then adds other planets and services. A space station, Dyson project, or larger construction project can make the network larger after the infrastructure is operating.

## Progression

### VIII-1 · Stable Lattice

Build an **Exotic Resonator** with Heat-Shield Tiles, a Field Coil, Control Modules, and a protected electrical supply. Fit a replaceable Selenite Glass optical fixture and use the Resonator to fabricate a **Field Lattice** from Prism Crystal, Selenite Glass, Field Ceramic and a Field Coil.

A Lattice is a durable building part in gate assemblies, stellar relays, and project modules. The Resonator's charging operation uses electricity and a Lattice fixture to charge reusable **Field Cells**, built from a Field Coil, Selenite Glass, and a Steel Frame. Stored fictional exotic energy has its own capacity and serves field actuators and transit pulses. Grid electricity still powers computers, pumps, shops, buffers, and other conventional loads. A field fixture can be serviced at the Resonator with replacement optics when flagged by the controller.

### VIII-2 · Phase Link

Use the Nanofabricator and existing industrial lines to make gate housings and modules. Build two **Phase Gates** with Composite Panels, Control Modules, Field Lattices, and local **Reserve Buffers** that store electrical energy. Each Reserve Buffer houses Flight Batteries and adds an allocation ledger to standard battery service. A receiving or sending port can reserve storage without draining a habitat circuit. A Gate uses a replaceable Field Cell for a transit pulse and grid power for standby and destination checks. An existing power source can supply either endpoint.

1. Build one Gate at the Moon site and one at the Overworld site. Place a clearly marked arrival area inside the pressure boundary at each hazardous destination. Its controller runs pressure, clearance, capacity, and access checks. Use conventional flight to deliver and configure the second Gate.
2. At each controller choose the same authorized endpoint pair. It shows current status, field charge, receiving availability, and safe fallback details. The linked Gate can move one consenting player, a booked crew group, or a bounded cargo manifest. Each transaction reserves capacity and charge before commitment.
3. Perform the first verified transfer. A stable route proves addressing, pressure-safe delivery, and enough local power to recover at the arrival end. The return path consumes a separate charge and uses its own reservation. An invalid destination cancels before departure or redirects an already committed traveller to their registered safe shelter with the appropriate inventory preserved.

Gates report actual safety, reserve and route status. Inventory pipes cannot trigger player trips. Player and freight permissions are independent.

### VIII-3 · Stellar Supply

Build a surface **Stellar Collector** from Lens Stacks, Composite Panels, Control Modules, and Field Lattices. Its modular sky-facing array uses fictional stellar collection to feed a dedicated electrical branch. Long daytime range, orientation, and obstruction are simplified site constraints, with storage covering weak periods. Its collection status shows gross generation, local draw, charged reserves, and export capacity. Age VII Solar Masts and older grids remain local supplies and serve loads while collector capacity is reserved for export.

Attach a **Stellar Relay** and a Level VII electrical **Reserve Buffer** at the collector end. The Relay uses Field Lattices, a Field Coil, and a Control Module to meter and reserve energy exports to one paired receiver. On the Overworld end, build a **Grid Coupler** from a Relay-capable frame, Field Coil, and Industrial Controller. Connect its receive buffer to a dedicated measured load through normal electrical wiring. The Coupler accepts verified export batches, converts them to ordinary electrical supply, and displays throughput, conversion overhead, and delivered balance. The exported resource remains measured electrical energy throughout the route. Field Cells enable phase transitions and reserve conversion actions for advanced equipment with separate accounting.

Run a sustained collection interval, confirm one verified delivery, and power the test load from the imported reserve. The initial chain uses the Moon surface to reach Age VIII stellar collection without a station or deep-space deposit.

### VIII-4 · Operate the Exora Nexus

Assemble Nexus Coordinators from Field Lattices, Industrial Controllers, Quantum Compute Rack components and Nacre Alloy. Install a node at each endpoint and attach the phase route, dedicated receivers and local compute service. Choose one registered Moon–Overworld endpoint pair with a stable path and enough reserves for a complete test. Inspect each of the following services on that endpoint pair.

- The collector fed a sustained metered export interval and the Relay reserved a real quantity of generated electricity.
- The destination Coupler received and discharged verified imported energy into a dedicated powered machine or test load for a complete stable interval. Provenance at the dedicated port verifies that the current batch was supplied by the Relay.
- The paired Phase Gates carried an authorized player to a verified safe arrival point.
- One Nexus node sent a permitted work order to a linked site. The remote node accepted it and returned a completion receipt for the actual destination job.
- The scheduler moved a separate physical cargo manifest through the same phase corridor and acknowledged unload once. Manufactured freight adapters, a basic coordinator queue and job templates provide this service without a technology unlock. Equip the freight adapter with a Control Module and Seal Kit and connect authorized stock at each end. An initial work order can ask the receiving node to run a metered Field Furnace batch from staged inputs. Further console and server upgrades expand scheduling.

A solo player can stage the source reserve while the Moon is loaded, commit a flight or Gate trip, then run the imported test load after the Overworld loads. The same route ties the evidence together. A remote order or shipment can wait until its owner travels to the receiving site. Reserved energy, stock and job state persist separately. A staffed pair may perform live concurrent transfer while both sites are loaded. Timing requirements use active-operation intervals with clearly shown progress. Break a port or exhaust a reserve and the current test pauses or resets, with unused energy closed out.

Both endpoints remain usable factory sites. The first Nexus closes a repeatable loop between independently useful sites. Its commissioning checks describe service behavior and never unlock other recipes. Add routes or large engineering experiments after the useful links work. Realm-scale construction and population systems are outside the core campaign.

The electrical buffer and the Gate's Field Cell use separate media. Level VII wraps export and receiver storage in inspectable, rated sections that keep local use and committed deliveries separate. Higher-rate exports require matching ports at both sites. [Electrical storage architecture](ELECTRICAL.md#storage-levels)

## Operating model

| System | Operation and failure response |
| --- | --- |
| Field charge | Field Cells accept a bounded charge per Resonator operation. A low charge prevents a new transfer and shows the recharge target. Cell and buffer contents survive reload and are not invented during network joins or splits. |
| Route state | A paired Gate registers stable endpoint IDs and accepts authorized player or payload visits. A transaction reserves field charge, receiving slots, and safe arrival capacity before crossing. Delayed arrival keeps one authoritative manifest and resumes delivery once. |
| Energy export | A loaded collector debits permitted exports to a Relay reserve. Export batches carry a route ID, source credit, and a once-only receipt. A receiver can take a whole or partial delivery into capacity it has reserved. Failed deposits return only unused reservation credit or remain in transit. Old reservations retain a bounded lifetime and are reported in the console. |
| Unloaded and changing sites | Background jobs do not keep worlds loaded. A route using the stored export reserve can wait for ordinary destination loading. A committed player trip may use the explicit landing transition. Decommission a route to stop new work and safely settle reserved cargo and energy. |
| Site controls | Industrial Controllers manage stop, resume, buffer minima, and per-destination limits. A status panel reports the first unmet condition, including missing permission, blocked arrival, invalid pressure, dark collector, depleted buffer, or unavailable port. |

## Optional engineering projects

| Specialization | Construction and gameplay payoff |
| --- | --- |
| **Dimensional Freight Network** | Add more Phase Gates, a Routing Console, and earlier digital storage or landing inventories. Program explicit station quotas and reserved local stocks. Book a bulk cargo manifest using available power, space, and priority policy. A failed far end leaves freight waiting at the reserve boundary until the next authorized receipt. |
| **Matter Reclamation and Replication** | A Reclamation Chamber breaks categorized salvage into mass feedstock, and a Matter Replicator combines that feedstock, power, and a validated pattern to make bulk approved materials. Recipe profiles limit replication to approved untagged bulk items. Reclaiming the resulting stock pays back only part of its feedstock cost. Replica recipes exclude active vehicle IDs and unique equipment. A player can substitute replica stock for common construction or use ordinary production for scarce categories. |
| **Gravity and Construction** | Install a Gravity Projector from Field Lattices, Field Cells, and Steel bracing to define a bounded assistance volume. Suit teams can move cargo or build comfortably in a low-gravity installation. Installations consume charge while in use and fail into normal local gravity with a clear service alert. An industrial Field Winch uses the same supply to move supported modular panels within the build zone. |
| **Holographics and Coordination** | A Holographic Planner consumes power and compute from a Quantum Compute Rack. It shows staged multiblock placement, missing parts, and network load. Players place blocks by hand or issue bounded Construction Robot tasks through an approved blueprint and reserved stock. |
| **Artificial Habitats and Planetary Engineering** | Grow independent pressure sections into a Habitat Ring with service corridors and zone controllers. On supported planet tiles, expand a Terraforming Array with water, construction feedstock, compute, and energy to alter atmosphere or temperature bands over time. A surveyed site and stable test zone allow phased work before expanding. Hazard and ownership remain evaluated at the actual work site. |
| **Orbital Ring** | Use an Orbital Shipyard for ring segments, Pressure Hull, bracing, collector arms, and docking lanes. Complete independently useful segments first. Finished linked sectors support high-capacity solar export and freight staging. |
| **Dyson Swarm and Dyson Sphere** | Launch collector modules from supplied orbital yards. A Swarm Coordinator registers clusters, checks site supply and relay capacity, and displays aggregated output by segment. Swarm clusters run as individual facilities. A complete shell is a larger project with surface sector completion and stronger export throughput. Construction grows in phases and uses standard frames, ceramics, glass optics, and electronics at scale. |

For large builds, each **project segment** publishes its available service, running electrical draw, and minimum local reserve through an Industrial Controller. A first ring arc can provide safe berths and export while more arcs are staged. A Swarm Coordinator reports the output and share of relay capacity by cluster, letting players add a receiver or aggregate smaller loads before expanding. A Dyson shell can connect operating clusters with Field Lattice and composite structures to pool surplus generation. During a sector outage, active sectors keep serving their own protected loads. A player can pause expansion and operate the existing segments as a smaller project.

## Factory example

Keep a conventional grid and factory on the Overworld and build the first Exotic Resonator beside its ceramic and optics inventory. Send Field Lattices and other frames through the Aerospace rocket route. On the Moon, leave the Solar Mast and battery feeding the shelter, and set up a Stellar Collector on a clear ridge with a separate export buffer. Use the Phase Gate inside the Airlock boundary to step back home, where a Grid Coupler receives the reserved power and runs a measured load. Use that connection for workshop materials and off-world optics after the infrastructure is operating. Expand with a designated cargo Gate and send excess power to a Matter Replicator that supplies construction stock to orbital projects.

## Survival checks

- Make the first Field Lattice from the Moon glass, Prism Crystal and earlier field parts. Bootstrap the Gate pair with earlier local power and conventional flights.
- Bring a surface Collector online and Relay using the Age VII Moon site and the proposed Survey Rocket. Verify the dedicated receiver can power its load from actual imported energy with no locally sourced contribution during the test.
- Perform the solo buffered verification and the staffed live route. Test depleted reserves, duplicate receipts, a blocked vacuum arrival, lost permissions, and reload during both export credit and committed transit.
- Complete the finale without orbital surveying, additional planets, terraforming, replication, or a megastructure. For each continuing project, check that its first useful build has a budget and materials available after the finale.
- Verify inventory settlement for traded or manufactured stock. Dismantling releases only unconsumed reserves.

## Nexus expansion after the infrastructure is operating

New planets and orbital settlements join through registered sites, tested routes and separate allocations for power, compute and freight. Add alternate paths for priority deliveries. Accept recurring construction and supply orders and scale them with capacity installed at real factories. Unloaded sites keep their bookings until they can accept work.

| Project | Prerequisite and manufacturing | Service |
| --- | --- | --- |
| Dyson Swarm | Orbital construction facilities and an operating export node. Assemble collector satellites from lenses, lattice, station panels and control boards at the Orbital Shipyard. | Each surveyed sector supplies metered electricity to an assigned receiver. Add sectors and receivers as demand grows. |
| Space Elevator | Orbital Shipyard and aligned surface and orbital sites. Assemble Nacre Alloy anchors, composite tethers, field counterweights and freight climbers at the shipyard. | Sustained cargo service between a planet and its station, with rocket trips available during maintenance. |
| Orbital Shipyard expansion | A supplied Station Hub and fabrication equipment. Add precision fabrication arms, alloy frames and pressure bays. | Assemble larger configurable spacecraft with staged hull work and physical cargo orders. |
| Terraforming district and settlement | Local habitat, heat and water. Use ceramic and field parts for Environment Stations, water and heat plants and Terraforming Arrays. | Condition a marked district. Add farms, housing and utility branches. Keep refuge and reserves for outages. |
| Valkron collection | Proposed subject to ownership review. Use an assembler with precision boards, lattice offcuts and optical stock. | Exora-exclusive endgame collection with server-controlled fictional game effects. [Integration review](DEPENDENCIES.md) |

## Starter field physics

Field engineering adds a managed type of work with tuning and a finite local reserve. A standard electrical bus supplies controllers and reserve storage. Field Lattices support stable fabrication and Field Cells store exotic work for individual pulses. Borrowed control, storage, telemetry and access interfaces keep the network operable from familiar factories. The grid can route surplus power to a Frontier line while preserving emergency and habitat loads.

| Machine or facility | Inputs and equipment | Output or purpose |
| --- | --- | --- |
| Exotic Resonator | Prism Crystal, Selenite Glass, Field Coil, Field Ceramic and existing electrical supply | Tunes and produces Field Lattice. Display current draw, stability window, queued batch and a reason for any halt. Preserve accounted work on safe pause. |
| Field Cell | Reusable cell charged at the Exotic Resonator using electricity and a Field Lattice fixture | Supplies a measured exotic pulse for a gate or local field device. Consume the required charge while keeping the cell available for reuse. |
| Reserve Buffer | Level VII electrical storage with a rated FE interface | Holds a bounded electrical reserve for standby, dispatch and measured export. The owner can set local priorities and inspect recharge state. |
| Phase Gate | Field Lattice, physical frame, Field Cell, Reserve Buffer, authorized endpoint and established local grid | Moves an approved player or bounded shipment between linked endpoints. A diagnostic run exercises a world-to-world route. |
| Stellar Collector | Surface installation built from existing industrial components and exotic fabrication | Generates a measurable supply under the site's supported profile. Orbital structures require suitable orbital construction facilities. |
| Stellar Relay and Grid Coupler | Existing grids, paired relays, buffer and link permission | Route accounted energy to a compatible metered load in another world. Support live delivery or bounded pre-funded export with visible remaining energy. |

## Build and test the network

1. Produce and use the first stable Field Lattice. The player can see whether inputs, electrical reserve or stability condition is holding up a batch.
2. Prepare safe arrival areas on the Moon and Overworld. Use a pressurized destination at a hazardous site and wear the equipped suit when servicing exposed parts. Set each Phase Gate's public or private access, reserve policy, arrival pad and recovery endpoint. Pair and test the link. Show worst-case reserve and available arrival capacity before opening transport.
3. Supply a Stellar Collector and link its Stellar Relay to a remote Grid Coupler. Configure export reserve and rate. Use the earlier Power Meter and a dedicated remote load to prove real delivery. Prior Electrical equipment still provides generation backup, buffering, and distribution.
4. Exercise the **Exora Nexus** with authorized transit, a metered imported load, a completed remote work order and one separate automated freight delivery over the same corridor.

A solo player can fund a bounded export reserve at the active sender from actual metered generation. The relay records and deducts the exported energy into a durable transfer budget before the sender unloads. Receive the budget once at the destination and meter its delivery over the measurement interval. Energy cannot accumulate while a source is unloaded. Check that destination receipt, conversion losses, and unused reserve remain accounted. A dedicated test port checks import provenance and accepts no local substitute during the test. Two loaded cooperating sites can instead exercise live export. Power and cargo use independent resource budgets and common authorization.

On a gate obstruction, low reserve, changed destination, or unsafe arrival, the source rejects dispatch before charge and cargo are committed. If already committed, the transit record chooses a single safe completion or recovery path. Show active route, remaining allocated charge, and arrival condition. A controller can pause shipments for a berth or habitat fault. Reserve return or fallback power for protected travel rather than treating the gate as the only way home. Valid launches remain valuable for opening new sites and moving bulk cargo efficiently. [Aerospace](AEROSPACE.md) · [Logistics](FACTORY.md)

## Scale and verification

Represent multiblock segments as owned persistent modules with capacities and linked ports. Recompute affected parts on structural changes. Use graph summaries and bounded schedules for inactive regions, and preserve real accounting during split, merge and transfer. Prevent a giant structure from issuing work across unloaded regions without an explicit valid transfer record. Inspect through the same controller interface as a local factory.

Test a two-world run performed solo and with two active operators. Cover linked paths that loop, a full receiving buffer, rapid reconnection, restart between export and receipt, authorization change in transit, obstructed landing, broken modules, and rebuilding a gate after a test. Check a baseline where the player reaches the finale with the minimum surface infrastructure, and verify that branches remain useful after the finale. [Energy](ELECTRICAL.md#storage-levels) · [Computing](FACTORY.md) · [Architecture](ARCHITECTURE.md)

## Valkron collection

**Deferred and optional.** The following proposals require permission, separate identities and proven recovery. No integration or migration ships with Exora.

**Status** — Proposed for Cosmic Engineering using Cosmic Engineering materials. Integration depends on documented permission to redistribute the original Valkron code and assets. The source reviewed is [Valkron 1.0.0 at 87eb536](https://github.com/sebasjuricek/Valkron/tree/87eb536d907bcbecce4728409c7754a198220557). Its metadata specifies All Rights Reserved, Minecraft 1.21.1 and NeoForge 21.1.267 through the 21.1 series.

### Endgame production

The proposed collection shares Exora permissions and equipment servicing. At a powered Assembly Bench with an endgame fixture made from Field Lattice offcuts, Nacre Alloy, lenses and a precision control board, assemble the fictional devices and their separate game consumables. The fixture uses Nacre and precision hardware already made for the Nexus. Each pair offers a different game effect or practice role within server-approved contexts. Device configuration and consumable stock remain visible at the equipment station.

| Standalone item and consumable IDs in the `valkron` namespace | Exora production inputs | Elective game use |
| --- | --- | --- |
| `pulse_rifle` and `pulse_cell` | Nacre case, precision board and reusable pulse cell housing | Repeatable light-marker range events and short visual feedback. |
| `plasma_cannon` and `plasma_capsule` | Ceramic-lined alloy case and renewable light-effect inserts | Slow range game scoring with a visible bounded virtual area. |
| `railgun` and `rail_slug` | Field Coil, alloy mounting and marked game tokens | Timing challenges with virtual target lanes. |
| `laser_carbine` and `laser_cell` | Lens Stack, Prism optics and charged game cell housing | Optical marker challenges and short line-of-sight game effects. |
| `ion_blaster` and `ion_shell` | Field component, ceramic fittings and reusable ion token housings | Virtual shield or sensor disruption in enabled scenarios. |

Server presets control collection availability, permitted effects and damage rules. Default range content can use props and abstract scoring. Valkron, range equipment, and its consumables form an optional collection outside ordinary industry and site operation.

### Identity and compatibility

- Publish a versioned map for all five device IDs and all five consumable IDs to stable `exora` IDs. Keep the `valkron` namespace with the standalone mod. Enable the collection on a fresh Exora save through Nexus entitlement, independent of standalone ownership. Align names and models after confirming the rights for each asset.
- Preserve stack count, custom name and supported item data during conversion. Validate the standalone integer component `valkron:rounds` against the destination capacity. Keep extra rounds as the same compatible consumable in the migration return buffer, with a count recorded on the receipt. The server's collection settings apply equally to converted items.
- Treat client key bindings, network payloads and runtime state separately. Exora registers its own protocol and controls. Rebuild client reload state from Exora data after conversion. A standalone reload or active projectile must settle in the source world before the conversion begins. Keep projectile entity, sound, damage type, recipe and advancement IDs separately documented, and remove their dependencies from converted save records before retiring the standalone mod.
- Coexistence uses unique IDs and distinct key bindings. A standalone installation remains a separate mod. An optional authorized migration adapter can read both registries. Check both mods on the chosen NeoForge patch before shipping, and document the supported source and destination versions.

### Save migration and release gates

1. Back up the world and server configuration. Publish a report-only scan using the supported source version. List recognized items and supported storage, entity and player records that still depend on Valkron. Report unknown addon data for manual review.
2. With both registries available, stage eligible stacks and owners from player inventories, ender chests, loaded and offline storage, and dropped item records covered by the migration tool. Produce a durable source and destination receipt. Reserve room for any returned rounds before conversion. If storage is unsupported or unavailable, hold the item for manual exchange or leave standalone enabled until it can be recovered.
3. Convert a staged entry once and reconcile on restart. Verify nested containers and offline players on a copy. A second run reports already migrated entries without creating more output. If verification fails, restore the backup.
4. Verify the converted copy with standalone removed, including registry reload, player login, recipe discovery and server presets. Retire the standalone installation only after the scan reports all required records accounted for. Fresh installations require no migration.

Release validation covers fresh Exora, coexistence, interrupted conversion, unknown legacy data, disabled collections and different server permissions. Confirm that backups, migration policy and asset notices are published before moving the collection into the single Exora JAR. [Dependency review](DEPENDENCIES.md) · [Cosmic inventory](#products)

## Products

### Field fabrication and transport

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Exotic Resonator | Proposed | Heat-Shield Tiles, Field Coil, Control Modules, and optical fixture → fabricate and service field components and charge Field Cells. |
| Field Lattice | Proposed | Prism Crystal, Selenite Glass, Field Ceramic, Field Coil, and electricity in the Exotic Resonator → durable element for Gates, Relays, Collectors, and advanced project modules. |
| Field Cell | Proposed | A Field Coil, Selenite Glass, and a Steel Frame form a cell. It charges at a powered Exotic Resonator with its Lattice fixture. A reusable unit stores fictional field charge for transit and project machines. |
| Phase Gate | Proposed | Nanofabricated housing, Composite Panels, Control Modules, Field Lattice, Reserve Buffer, and Field Cell → paired player or booked cargo transfer with clear and permitted destination. |
| Routing Console | Proposed | Industrial Controller, optical link, and a linked storage or dock inventory → station quotas, reservations, and freight scheduling for several Gates. |
| Gravity Projector and Field Winch | Proposed | Field Lattice, active Field Cell, and Steel bracing → local movement and construction assistance. The Winch handles supported modular lift jobs. |

### Electrical supply and export

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Reserve Buffer | Proposed | Level VII modules, reinforced housing, and Control Module → bounded electrical storage for Gate standby and separately metered export or receipt. Field Cells use separate fictional charge. [Storage levels](ELECTRICAL.md#storage-levels) |
| Stellar Collector | Proposed | Lens Stacks, Composite Panels, Control Modules, Field Lattice, and sky access → modular surface-scale generation and flexible export allocation. |
| Stellar Relay | Proposed | Field Lattice, Field Coil, Control Module, and charged Reserve Buffer → a metered export reservation tied to one paired receiver. |
| Grid Coupler | Proposed | Relay-capable frame, Field Coil, and Industrial Controller → receives each verified export once and supplies a standard electrical grid or measured load. |

### Optional engineering projects

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Reclamation Chamber and Matter Replicator | Proposed | Categorized salvage at the Chamber → mass feedstock. Feedstock, supported recipe pattern, and electricity at the Replicator → approved bulk construction material. |
| Holographic Planner | Proposed | Field Lattice, Lens Stack, power, and Quantum Compute Rack → staged build views, missing-part reports, and approved construction jobs. |
| Habitat Ring and expanded Terraforming Array | Proposed | Multiple pressure sections, repairable service corridors, and localized environment controls → growing safe habitat or a surveyed planetary zone with managed conditions. |
| Orbital Ring segments and docking lanes | Proposed | Install prefabricated structural segments, collectors, pressure compartments, and docking lanes from a supplied Orbital Shipyard → high-capacity export and freight staging. |
| Swarm Coordinator, Dyson collector modules, and shell sectors | Proposed | Orbital collector clusters, Relay infrastructure, and a structural fabrication supply chain → phased stellar export with independent sectors and phased shell completion. |

### Exora Nexus and later projects

See the [Prism-Lattice material set](CATALOG.md), [Nexus equipment and district services](CATALOG.md) and [Valkron collection and migration](COSMIC_ENGINEERING.md#valkron-collection).

| Entry | Production and use |
| --- | --- |
| Prism Crystal | Mine the marked deposit with steel and return an attributed specimen. Use with Selenite Glass in the first Field Lattice. |
| Nexus Coordinator | Lattice, Nacre Alloy, Industrial Controller and Quantum Compute components support site schedules, freight and combined route status. |
| Elevator anchor, tether and climber | Assemble Nacre Alloy, station panels, composites and lattice for cargo service between surface and orbital berths. |
| Valkron collection | Field equipment assembler uses lattice offcuts, precision boards and optical stock. Server rules govern availability and effects. |

## Optional equipment

Proposed set. Ordinary equipment remains usable. A material upgrade alone does not provide rated life support.

| Age and set | Manufacturing and inputs | Trade-off and upkeep |
| --- | --- | --- |
| VIII · Prism-Lattice | Exotic Resonator makes lattice inserts and the Nanofabricator mounts them on Nacre alloy bodies with optical fixtures and Field Cell connectors. | Local field tricks use a dedicated rechargeable Field Cell. Passive use remains available while the field service recharges. Optical fixtures wear under sustained use. |

| Set | Pickaxe | Axe | Shovel | Hoe | Sword |
| --- | --- | --- | --- | --- | --- |
| Prism-Lattice | Match marked material within a bounded local face | Trim registered structures around protected markers | Level one previewed layer without touching fixtures | Apply water or soil amendments from a staged supply | Spend field charge on a temporary virtual shield pulse |

| Set | Helmet | Chestplate | Leggings | Boots |
| --- | --- | --- | --- | --- |
| Prism-Lattice | Show permitted phase markers | Field fixture and reserve warning | Stabilize short movements near surveyed sites | Spend charge to steady a low-gravity landing |

## Optional defense

[Field policy and inherited limits](FIELD_SYSTEMS.md#rules-that-protect-multiplayer-worlds) · Proposed elective extension

After a stable Field Lattice, metered Phase Link and stellar service, fit Prism Crystal and Nacre Alloy into exotic defense panels. A strategic shipyard may refit a VII capital hull into a **Solstice** command carrier with a phase-service cradle. Preserve the original serial, crew grants, physical inventory and emergency return. The refit consumes a real berth and dedicated power.

Build a **Dawn Ring** in verified sections. Each powered section supplies a timed planetary shield sector or a warning relay. Join sections into an optional defense megastructure only after checking coverage locally. Stellar-powered infrastructure funds intervals from a separate capped reserve. Losing a section visibly opens a gap. A civilian ring or habitat remains usable.

Interplanetary defense networks coordinate authorized requests across independently governed sites. Phase-enabled military logistics pays the ordinary freight cost and requires destination capacity and one delivery receipt. A Nexus defense panel reads approved readiness and may request stand-down. It cannot engage devices, fabricate missing cargo or draw from finale reserves. Prove split-site recovery, an expired fleet request and the complete peaceful Nexus commissioning with no military equipment.
