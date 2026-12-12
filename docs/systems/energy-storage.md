# Electrical storage levels

Age I Workshop has no electrical storage. Ages II–VIII each introduce one storage level, I–VII. A storage level describes what the player can build and what a device can accept. It is independent of cable throughput, generation, and transport fuel. Existing Electrical equipment is Level I as a design classification and keeps its names, recipes, ratings and saved data. Levels II–VII are proposed. [Energy systems](energy.md) · [Electrical baseline](../ages/02-electrical.md#phase-c-local-utility-and-storage)

| Age | Level and status | Battery Cell | Portable Battery | Battery Bank | Bank shared transfer | Dock charge / pack supply |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| I · Workshop | None | — | — | — | — | — |
| II · Electrical | I · Implemented | 4,000 | 8,000 | 32,000 | 64 | 32 / 16 |
| III · Mechanized and Applied Technology | II · Proposed | 16,000 | 64,000 | 256,000 | 256 | 128 / 64 |
| IV · Aerospace | III · Proposed | 64,000 | 256,000 | 1,024,000 | 1,024 | 512 / 256 |
| V · Atomic | IV · Proposed | 256,000 | 1,024,000 | 4,096,000 | 4,096 | 2,048 / 1,024 |
| VI · Fusion | V · Proposed | 1,024,000 | 4,096,000 | 16,384,000 | 16,384 | 8,192 / 4,096 |
| VII · Orbital and Planetary | VI · Proposed | 4,096,000 | 16,384,000 | 65,536,000 | 32,768 | 16,384 / 8,192 |
| VIII · Cosmic Engineering | VII · Proposed | 16,384,000 | 65,536,000 | 262,144,000 | 65,536 | 32,768 / 16,384 |

Capacities are in FE and rates in FE/t. These are starting values for the standard forms. From Level II, a standard pack contains four cells' worth of capacity and a standard bank holds four packs' worth. Line rates grow with the first industrial and flight loads. The highest level emphasizes deeper reserves and parallel feeder branches. A fitted store or port may have a lower rating for its load, enclosure or thermal constraints. Before assigning a rating, measure the stage's representative source, load, charge dwell and reserve requirement.

## Forms and interchange

| Form | What it does | How its level applies |
| --- | --- | --- |
| Battery Cell | Replaceable electrical stock for tools, modules, small robots and manufacturing. | Carry its own level and charge. Use the cell capacity for the standard item. A recipe may specify an empty cell at an exact level. |
| Portable Battery | A reusable pack for swappable equipment, service loads and field backup. | Build from empty cells and a rated enclosure. The pack owns one charge balance and its output has a separate rate cap. Removing a pack transfers the same stack with its remaining charge. |
| Battery Bank | A stationary reserve with directional line ports and a shared total transfer budget. | Build with rated storage modules, controls and enclosure parts. Assign a level by the installed controller and rated modules. Show stored FE, reserved FE, in/out rate and available line headroom separately. |
| Charging Dock and Charge Bay | A service point for one or more compatible battery or equipment sockets. | The charger applies its own rate and the inserted item's limit. The charge still belongs to the item or vehicle. A controller cannot charge the same socket twice in one tick through separate entry points. |
| Energy Cell and application buffers | A fitted electrical store in a suit, robot, traction module, industrial machine or expedition kit. | A proposed Energy Cell is an application-rated electrical cell, with level, actual capacity, form and max draw shown. It can use a smaller capacity than a standard item. A Flight Battery is a Level III pack with flight fittings. Habitat banks and Reserve Buffers use Level VI and VII stationary profiles where the relevant facilities call for them. |

Legacy items keep their Electrical recipes and operating rules. For future generic forms use **Level II Battery Cell**, **Level II Portable Battery**, **Level II Battery Bank** and **Level II Charging Dock**, with the numbered rating shown. A new level needs a representative storage application where capacity or reserve matters. Add a new generic form only if it serves a use across multiple devices. A later expedition module can bring a higher rating while existing tools and ordinary cars keep their original battery sockets. The existing bank's two pack trays share the 64 FE/t line budget. Its dock charges at up to 32 FE/t and can supply up to 16 FE/t from a compatible pack. Existing Engineer equipment, Field Meters and Work Lights retain their implemented charge and service behavior. Dynamo reserve remains a Level I integral machine buffer. Heat reservoirs, fluid tanks, process fuels and exotic Field Cells keep distinct media and ratings. [Current save behavior](../SAVE_COMPATIBILITY.md) · [Field engineering](frontiers.md)

For future equipment, reserve high-drain sockets for approved packs and make adapters explicit. A Level I supply can feed a later compatible charging station slowly where a rated service port allows it. Throughput is limited by the least remaining capacity along the route, including the source, conductor, station and receiver. Keep low-rate branches useful for lighting, controls and backup. A storage label does not raise the rate of the cable it joins.

Proposed fabrication uses empty cells for pack assembly. Use a separate supported transfer or discharge operation before upgrading a charged pack, and show the available destination and expected recovery. Recovering, installing or replacing a module updates one owner, with any discarded charge shown explicitly. An electronic record can reserve charge for a trip or job but does not copy it into its own balance. A receiving station gets energy once, after the authorized transfer commits.

## Manufacture, presentation, and role

These are design cues and example supply chains. Each level uses the materials and interface vocabulary of the age that introduces it. Age is visible in silhouette, lighting and panel organization as well as paint. Apply a readable level numeral or notch, icon and connector shape alongside hue. Use a common status vocabulary for readiness, charging, reserve, pause and faults. The Level I row describes the existing equipment. [Visual language by age](visual-language.md)

| Level | Fabrication and feature | Visible form and operation |
| --- | --- | --- |
| I · Electrical | Existing formed cases, ceramic insulation, contacts and capacitors. Keep the installed cell, portable pack, bank and dock recipes. | Copper and ceramic fittings, local dial or needle, individual trays, simple reserve choices. |
| II · Mechanized | Steel housings and rails, fired ceramic separators, contact stock and Basic Circuits or Control Relays. Assemble rated modules at the Assembly Bench and check them on the local line. | Skid-mounted ribbed racks, replaceable modules, legible ports and separate state, load and reserve readings for workcells or a vehicle depot. |
| III · Aerospace | Lightweight Composite Panels, ceramic isolation, Sensor and Control Modules. Make a flight pack and verify its docking and reserve behavior at the Hangar. | Low-profile quick-swap housings, docking keys, sortie and return allocation shown together on the preflight panel. |
| IV · Atomic | Ceramic-lined steel, sensor-checked isolation and a monitored service rack. Stage a local reserve before handing sustained load to the reactor. | Shielded cabinets with service windows, clear isolation and cooling indicators, and a separately marked reserve channel. |
| V · Fusion | Precision housings, rated connectors and a measured startup reserve built using earlier industrial and laboratory fabrication. | Parallel bus modules and staged reserve readouts that show which startup loads are permitted next. |
| VI · Orbital and Planetary | Serviceable enclosure modules, environment-rated connectors and accessible local spares for off-world sites. | Sealed, swappable habitat racks and a panel that distinguishes critical utilities, solar charging and exportable surplus. |
| VII · Cosmic Engineering | Reserve Buffers use late field-era fabrication and stellar service fittings while storing ordinary FE. A Grid Coupler handles bounded electrical batches. | Segmented reserve stacks and separate local load, transit and export allocations. The exotic Field Cell is visibly distinct from an electrical Energy Cell. |

## Tuning with a real load

The [reserve tests](../PRE_PHASE_B_REVIEW.md#progression-and-storage-review) compare a protected quarter-bank against one application at every level. Measure actual generation, charging and terminal fit separately.

- At Level I, a 32,000 FE bank takes at least about 67 loaded seconds to fill from a single 24 FE/t Coal Generator with the line otherwise idle, consuming roughly three and a third full fuel burns. A short local outage or staged batch is a natural use for the bank.
- At Level II, run the first foundry's 24 FE/t controls from Electrical supply. Compare a proposed 192 FE/t Works Generator on Motor Fuel, up to 256 FE/t on Industrial Gas, and a 256 FE/t Industrial Trunk against a 128–192 FE/t works. A full bank covers this load for about 67–100 loaded seconds with generation stopped, before reserve. With 192 FE/t generation and a steady 128 FE/t load, the 64 FE/t surplus fills an empty bank in about 200 loaded seconds. Storage helps cover peaks and outages. A sustained deficit calls for another supply option or scheduled work.
- A light road car with a standard 64,000 FE Level II pack and 8–10 FE/t average cruise draw gets about 5–7 loaded minutes per charge, or 4–5 minutes before a 20% reserve. Higher acceleration draw may briefly use substantially more of its feed budget. Charging from empty takes 25 loaded seconds with a maintained 128 FE/t supply. Measure practical route lengths and use changes in drive efficiency, load and pack fit before raising all capacities.
- At Level III, a 256,000 FE Flight Battery gives about 6–12 loaded minutes at a 14–28 FE/t average draw with a 20% reserve. Favor clear flight ranges and practical stopover service. Tune aircraft from the worst ordinary return leg of a representative trial. Rocket propellant, launch-site FE and spacecraft reserve have separate requirements. [Fuel and vehicle service](fuel.md)
- At Levels IV–VII, measure distinct jobs before locking the next targets: installation service loads, reactor startup, habitat darkness and receiver outages. Choose a reserve from the duration of the essential load and the measured recovery time. A larger generation site should justify more banks by supporting independent consumers, restart margin and long operations, avoiding mandatory blocks of idle charging.

## Forge Energy limits and save behavior

On Minecraft 1.21.1 the NeoForge `IEnergyStorage` boundary takes and returns signed Java `int` quantities, including stored and maximum FE. Exora uses a nonnegative range up to 2,147,483,647 FE for each exposed store. The largest single bank in this sketch fits within that limit. Serve standard FE on configured sided capabilities. Keep the transaction within the available amount or space, remaining port and cable budgets, and the API range. Simulating consumes no budget or energy. Recheck at commit, debit and credit one transfer, and meter only the committed amount. [NeoForge 1.21.1 capabilities](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/) · [NeoForge energy interface](https://github.com/neoforged/NeoForge/blob/1.21.1/src/main/java/net/neoforged/neoforge/energy/IEnergyStorage.java)

Use wider arithmetic before summing capacities or multiplying values to render gauges. A future multi-bank or multi-site view can report exact aggregates with checked `long` bookkeeping and a server-synced readout. An aggregate display does not represent a second store. If one future controller exceeds the API limit, give it identifiable bounded storage segments with assigned port adapters. Each adapter reports its segment's exact capacity and charge and shares that segment's transfer budget. Never expose a facility-wide clipped capacity as though it represented one port's stored balance. A split, reload or reconnect must not refill the bank, its segment or the line. [Architecture](../ARCHITECTURE.md#proposed-higher-storage-levels)

Persist actual FE with the existing block entity, item or vehicle that owns it. Use a versioned record when introducing new controller state and reserve thresholds. Preserve the current Level I component and save fields. Resolve unloaded or disconnected state consistently with existing loaded networks, with no energy manufactured during time away. Verify clamping near the API limit, multi-port races, repeated simulations, exact totals across unload and rejoin, and charge recovery at a paused line or blocked destination.
