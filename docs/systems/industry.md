# Industry

**Status** — The Mechanical and Electric Presses provide persistent work and physical controls for data-driven plate recipes. Phase B adds the Coal Generator, Electric Furnace, Wire Mill, Electronics Workbench and the first component assemblies. Storage, steam and ore-processing machines remain proposed. [Machine interaction standard](machine-interaction.md)

Factories grow from making one part by hand to running connected lines and constructing facilities that need multiple services at once. Each step gives the player a different way to organize work. Workshop machines retain value in a field kit, Electrical machines remain inexpensive service equipment, and a Mechanized actuator line keeps supplying advanced factories.

## Production through the ages

| Age | Player builds | Factory outcome |
| --- | --- | --- |
| I. Workshop | Workshop Hammer, Hand Crank, and Mechanical Press | Make a Metal Blank, drive the press to stamp a Pressed Plate, and build a Workshop Shaft Assembly. |
| II. Electrical | Workshop Hammer, Dynamo, Local Cable, Electric Press, Coal Generator, Electric Furnace, Wire Mill and Electronics Workbench | Make wire with Workshop tools, press plates, then run coal-powered batches of smelting, wire drawing and component assembly. Reinforced Cable and a Power Meter measure and extend the line. |
| III. Mechanized | Industrial Furnace, Power Lathe, Assembly Bench, Belt Conveyors, and Industrial Controller | Turn iron into Steel Ingot, steel into Steel Rod, and rod, wire, a Pressed Plate, and a shaft assembly into a Linear Actuator. Link lathe and assembly with controlled transfer and safe stops. |
| IV. Aerospace | Composite Layup Table, Curing Autoclave, Sensor Bench, and Flight Hangar | Cure Composite Panels, build sensors and controls, and assemble a serviceable Survey Plane. Schedule assembly after materials, instrument, and energy availability. |
| V. Atomic | Wet Chemistry Vat, Clarifier, Ceramic Kiln, and Spectrum Analyzer | Create an industrial binder, recover reusable water, fire Field Ceramic, and collect Verified Instrument Data. Run batch chemistry alongside material measurements on a shared power budget. |
| VI. Fusion | Quantum Compute Rack, Nanofabricator, Fusion Reactor and optional worksites | Build Field Coils and fabricate precision stock. Meter a real reactor-powered fabrication job. Launch Assembly refits an existing rocket for deep range. |
| VII. Orbital and Planetary | Transportable machines, Field Furnace, safe shelter, and supply links | Use transported infrastructure to produce Selenite Glass from local Selenite Regolith and supply local construction. |
| VIII. Cosmic Engineering | Exotic Resonator and site assembly infrastructure | Produce Field Lattice, assemble gate and relay components, and prove coordinated operation across established sites. |

## Work, machine ports, and interface

A process specifies product quantities, item and fluid inputs, tools retained or worn down, catalysts where a recipe uses them, energy form, work or temperature requirements. The same machine can accept multiple process definitions with distinct use cases. The recipe preview shows all outputs and secondary streams. Show known consumers and storage where the first batch creates a new product.

The player configures machine faces for material/fuel input, product output, fluid return, or power. Give machines usable defaults when placed, and advanced filters only once there is an actual line to manage. Display status with a headline and the affected port or job. A powered machine should make its actual state visible to players nearby via modest status lighting or a progress display.

| State | Affected work | Player response |
| --- | --- | --- |
| Idle or ready | Recipe known, with no submitted job or continuous start. | Select a recipe, load material, or enable the line. |
| Awaiting input | A named ingredient or reusable tool is absent. | Deliver the item, connect the appropriate port, or choose a compatible recipe. |
| Awaiting power or heat | A running process has insufficient work or an inactive heat band. | Resume cranking, restore the feed, restore heat, or schedule peak loads. |
| Output blocked | Finished or incoming batch needs room for product or secondary stream. | Empty the marked output or configure an overflow. |
| Structure incomplete | A multiblock member or part of the workspace is unavailable. | Inspect the first missing position or re-enter the loaded area. |
| Complete | The product committed and the result can be collected or moved. | Continue the line, collect it, or inspect its recorded campaign evidence. |

### A job from start to finish

1. Resolve the requested recipe and validate inputs, machine ports, and job ownership on the server. Record the active recipe, job identity, starting scope, and retained/escrowed materials once.
2. Advance using accepted mechanical work, electricity, or a valid thermal condition. Save input allocation, produced work, and intermediate progress with that job. In the Workshop, store progress in work units so an interruption has a visible result.
3. Before finishing, check space for the full product and any mandatory byproduct. A pending completed batch stays available to finish when the buffer clears. Its progress is preserved, and repeated outputs or repeated prerequisite spending cannot be attributed to the same job.
4. Commit outputs and job completion together at the owning machine, then publish the completed work. Downstream Logistic and Science consumers process results from that commitment. Reload, network delays, or a repeated event cannot multiply the product or evidence.
5. Cancellation or machine removal uses one documented, inspectable recovery path. Return the allowed inputs before a commitment, preserve committed outputs for pickup, and expose irreversible resource consumption where a recipe explicitly declares it. Mechanized plants can choose automatic restart after a recoverable stop.

For initial code, favor a single machine inventory for input escrow, progress, and output commitment. Across block or dimension boundaries use a persistent reservation or handoff with a unique identity, one source of truth, and recovery for intermediate states. Verify the invariant against the actual save and maintenance behavior before expanding to larger networks.

## Electrical repeat processing

Phase B uses one shared processing contract for the Electric Furnace, Wire Mill and Electronics Workbench. A machine holds one input set, one result and one FE budget. On an accepted match it reserves exactly one item from each matched slot, records the result and required FE, then spends stored FE at its published rate. It commits the complete result once, clears the reservation and returns to ready. The job, spent FE and selected result survive a reload. A full output blocks the job before another input or work unit is accepted, and breaking the machine returns both committed output and reserved inputs.

The face contract is fixed: FE enters only at the rear, item input enters only from the top, and only the bottom may extract. Menus, hoppers and external item capabilities share one inventory. The output slot rejects insertion. Redstone pauses new jobs but does not wipe an active reservation or stored FE. A comparator reports output fill, while the menu status separates empty input, invalid match, missing power, redstone pause, full output and a conductor-limit fault.

The Electronics Workbench matches occupied trays exactly: one occupied tray per recipe ingredient, with extra occupied trays causing no match. This prevents a full tray from being silently consumed as a different component. When several recipes match, a stable selector cycles them. The initial six assemblies cover contacts, coils, capacitors, Basic Circuits, Control Relays and Fuse Cartridges; the Electric Press adds Formed Cases and Contact Strips through its fitting slot. A shapeless crafting recipe assembles an Electric Motor from a Wound Coil, Workshop Shaft Assembly and Formed Case.

The Coal Generator is a fuel process rather than a recipe machine: it consumes one fuel item to start a burn, adds its rate to a bounded reserve each tick, and settles one Ash at completion. Full reserve, redstone and a full ash slot are explicit stalls. Saved state includes the reserve, both inventories, total and remaining burn and pending ash. The generator exports through the same sided FE endpoint as the Dynamo, without a special network object.

## Multiblock fabrication

Players place a controller and a documented footprint of casing, power, material, coolant, or service elements where the recipe family uses them. A preview lists the missing requirements and identifies usable port locations. Forming the structure registers its constituent parts with a single controller. Power, items, fluids, and status can enter through configured ports. The controller owns the job and exposes a read-only view to displays and disconnected ports.

Industrial footprints can grow by adding explicit functional sections. A service section improves simultaneous charging or loading. An extra tank makes a longer batch practical. New sections justify their space by changing what the machine can accept, how it feeds downstream equipment, or how easily it services work. Multiple valid layouts share the same recipe families where practical. On a break, unload, or invalid shape, pause the controller and retain recoverable state. Rebuild the affected local structure on placement changes and reassess on reload.

### Factory example

Build a Steel Ingot buffer with a manual supply port beside the Industrial Furnace. The Power Lathe turns ingots into rods. A Belt Conveyor and Filter Gate deliver rods to the Assembly Bench, which draws Copper Wire, Workshop Shaft Assemblies, and Pressed Plates from side buffers. The controller measures completed batches and checks that upstream work stops cleanly when the output buffer fills. Reopen the dispatch buffer to resume the line. Feed early actuators into more filters or automation. Later, split that same output between aircraft control assemblies and a robot maintenance bay.

## Validation targets

- Complete the first Workshop process by hand, interrupt drive input during a job, reload, fill the output slot, and resume to exactly one product.
- Keep the same job owner if a second permitted player interacts with a press or collects a product. Give recognition to the appropriate job, separately from physical pickup.
- Verify incorrect ingredients, recipe switching, too little power, blocked secondary output, cancellation, removal, recipe reload, and legacy recipe definitions. For Phase B, also cover exact workbench tray counts, generator ash blockage, full-output energy refusal, saved active jobs, hopper faces, meter direction and mixed cable tiers.
- On the Mechanized line, test replenishment, capped multi-port throughput, backpressure, empty inputs, restoration, and chunk unload across the transfer boundary.
- For later multiblocks, test partial structure unload, replacement, fluid return saturation, and diagnostics. Measure active idle and saturated workloads on a dedicated server. [Architecture](../ARCHITECTURE.md) · [Energy](energy.md) · [Logistics](logistics.md)

## Applied assembly and construction

The Assembly Bench makes repeatable frames, controls, actuators and service kits. A Vehicle Works selects a predefined configuration and reserves those parts before it creates one persistent vehicle identity. Flight Hangars and Orbital Shipyards apply the same staging rules at a different scale. Shipyard sections and surface worksites can enter service in completed phases.

A Fusion Constructor previews bill of materials, placement extent and excluded blocks before committing. Reserve items within a phase, place only authorized matching blocks and record the placement cursor. An interrupted phase retains committed construction and releases unspent stock through one settlement path. The Fusion Miner shares the worksite boundary and records actual extraction before issuing material. Use throughput limits per worksite and across the server. [Fusion worksites](../ages/06-fusion.md#applied-fabrication)

## Products from shared production lines

Use common machine profiles for small-batch utility goods, manufactured parts and large assemblies. A Press can form deck fittings or crates with a new die. The Kiln can fire reactor liners and optical covers. The Autoclave builds light shelter panels and fairings. The same Assembly Bench fits electronics into controllers and service kits. Use portable jigs and field processing when distance matters, and ship bulky projects on pallets through existing logistics. [Industrial products and services](../catalog/industrial-products.md)