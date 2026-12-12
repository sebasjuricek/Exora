# Industry

**Status** — Workshop pressing and the Electrical Press, Furnace, Wire Mill, Electronics Workbench and Ore Crusher are playable. [Mechanized Phase A](../ages/03-mechanized.md#a--materials-and-foundry) adds the Industrial Furnace, Power Lathe and Assembly Bench. Each machine owns its saved work and exposes its inventory through physical ports. Later machines, industrial processes and integration are proposed. [Machine interaction standard](machine-interaction.md)

Factories grow from making one part by hand to running connected lines and constructing facilities that need multiple services at once. Each step gives the player a different way to organize work. Workshop machines retain value in a field kit, Electrical machines remain inexpensive service equipment, and a Mechanized actuator line keeps supplying advanced factories.

## Production through the ages

| Age | Player builds | Factory outcome |
| --- | --- | --- |
| I. Workshop | Workshop Hammer, Hand Crank, and Mechanical Press | Make a Metal Blank, drive the press to stamp a Pressed Plate, and build a Workshop Shaft Assembly. |
| II. Electrical | Local power, Workshop tooling, Electric Press, Wire Mill, Electronics Workbench, Ore Crusher and Electric Furnace | Produce plates, cases, wire and circuits. Form Engineer Tool Heads and Armor Panels in the press, assemble drives at the Electronics Workbench, and return worn pieces there for servicing. Use a steam-driven Dynamo to supply repeat manufacturing, recover two smeltable pieces per raw iron or copper, and use tailings in construction. |
| III. Mechanized and Applied Technology | Industrial Furnace, Power Lathe, Assembly Bench, Field Still, Fractionating Tower, Materials Processor, conveyors and Vehicle Works | Turn vanilla and reserve stock into industrial fittings. Refine oil for vehicles, process heat, dispatchable FE and plastics. Connect materials and parts to a powered network, robotics and applied assembly. |
| IV. Aerospace | Composite layup, Curing Autoclave, Sensor Bench, Fuel Finisher and Flight Hangar | Cure composites, fabricate lightweight airframes and fit sensors. Build aircraft and early space hardware and arrange independent charging and fuel service. |
| V. Atomic | Atomic Reactor, ceramic batch and analytical equipment | Turn uranium into an abstract contained reactor input, produce Field Ceramic and use measurements in practical equipment fabrication or service. |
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
| Complete | The product committed and the result can be collected or moved. | Continue the line, collect it or inspect the completed order. |

### A job from start to finish

1. Resolve the requested recipe and validate inputs, machine ports, and job ownership on the server. Record the active recipe, job identity, starting scope, and retained/escrowed materials once.
2. Advance using accepted mechanical work, electricity, or a valid thermal condition. Save input allocation, produced work, and intermediate progress with that job. In the Workshop, store progress in work units so an interruption has a visible result.
3. Before finishing, check space for the full product and any mandatory byproduct. A pending completed batch stays available to finish when the buffer clears. Its progress is preserved, and repeated outputs or repeated prerequisite spending cannot be attributed to the same job.
4. Commit outputs and job completion together at the owning machine, then publish the completed work. Downstream logistics and instrumentation consume that result as needed. Reload, network delays or a repeated event cannot multiply it. Optional guide or measurement records confer no build permission.
5. Cancellation or machine removal uses one documented, inspectable recovery path. Return the allowed inputs before a commitment, preserve committed outputs for pickup, and expose irreversible resource consumption where a recipe explicitly declares it. Mechanized plants can choose automatic restart after a recoverable stop.

For initial code, favor a single machine inventory for input escrow, progress, and output commitment. Across block or dimension boundaries use a persistent reservation or handoff with a unique identity, one source of truth, and recovery for intermediate states. Verify the invariant against the actual save and maintenance behavior before expanding to larger networks.

## Multiblock fabrication

Players place a controller and a documented footprint of casing, power, material, coolant, or service elements where the recipe family uses them. A preview lists the missing requirements and identifies usable port locations. Forming the structure registers its constituent parts with a single controller. Power, items, fluids, and status can enter through configured ports. The controller owns the job and exposes a read-only view to displays and disconnected ports.

Industrial footprints can grow by adding explicit functional sections. A service section improves simultaneous charging or loading. An extra tank makes a longer batch practical. New sections justify their space by changing what the machine can accept, how it feeds downstream equipment, or how easily it services work. Multiple valid layouts share the same recipe families where practical. On a break, unload, or invalid shape, pause the controller and retain recoverable state. Rebuild the affected local structure on placement changes and reassess on reload.

| Facility form | Baseline machines | Why the form matters |
| --- | --- | --- |
| Compact standalone | Power Lathe, Assembly Bench, Materials Processor, introductory plant switches and filters | Put a machine near its stock and serve it by hand, hopper or a network adapter. Give the Lathe a visible tool and rotating stock, the Bench mounted work, and the Materials Processor recognizable fluid and molded stock paths. |
| Small multiblock | Industrial Furnace, Pumpjack, Field Still | Distinct heat, extraction and fuel profiles justify a controller and physical size. The furnace shows a hot chamber and feed gate. The beam and transfer head identify an active Pumpjack. The still has two product catches and one heater. |
| Large fixed structures | Fractionating Tower, Storage Silo, Gas Turbine Hall | Form the [listed plans](../catalog/petroleum.md#fixed-plans). Route between independent controllers through real local stock. |
| Modular workspace | Vehicle Works, Aerospace Hangar and later service facilities | Shared components assemble in an inspection area, with a visible incomplete build, service bay and clearance check. Add capacity through reusable ports or functional sections where it increases simultaneous output. |

Consolidate steps that share one natural operator action. The Materials Processor molds Polymer, Synthetic Rubber or Conversion Liners. The Grease Mill handles early residue recovery. The refinery's future Fuel Finisher is a new service section, so it reuses crude processing, thermal control, typed tanks and batch ownership. A die or fixture can change the result at a press, bench or kiln. Avoid a new machine for an input whose only purpose is to be immediately inserted in the next recipe. Reuse the stock cases, rods, actuators, frames, controllers and motors across the factory, digital storage, robots and vehicles. [Material families](materials.md) · [Visual language](visual-language.md)

### Factory example

Build a Steel Ingot buffer with a manual supply port beside the Industrial Furnace. The Power Lathe turns ingots into rods. A Belt Conveyor and Filter Gate deliver rods to the Assembly Bench, which draws Copper Wire, Workshop Shaft Assemblies, and Pressed Plates from side buffers. The controller measures completed batches and checks that upstream work stops cleanly when the output buffer fills. Reopen the dispatch buffer to resume the line. Feed early actuators into more filters or automation. Later, split that same output between aircraft control assemblies and a robot maintenance bay.

Use some starter steel and Electrical control stock to start a separate Pumpjack and refinery branch. Route gas into a small tank and pack Polymer and Synthetic Rubber at the Materials Processor. Connect side inventory access for the Lathe and Assembly Bench to the powered storage network when the player wants shared stock or automatic requests. The network stages the requested quantities using machine adapters. Each machine still owns its real input and output and can be serviced locally. [Petroleum](fuel.md) · [Computing and networked production](computing.md)

## Validation targets

- Complete the first Workshop process by hand, interrupt drive input during a job, reload, fill the output slot, and resume to exactly one product.
- Keep the same job owner if a second permitted player interacts with a press or collects a product. Give recognition to the appropriate job, separately from physical pickup.
- Verify incorrect ingredients, recipe switching, too little power, blocked secondary output, cancellation, removal, recipe reload, and legacy recipe definitions.
- On the Mechanized line, test replenishment, capped multi-port throughput, backpressure, empty inputs, restoration, and chunk unload across the transfer boundary.
- For later multiblocks, test partial structure unload, replacement, fluid return saturation, and diagnostics. Measure active idle and saturated workloads on a dedicated server. [Architecture](../ARCHITECTURE.md) · [Energy](energy.md) · [Logistics](logistics.md)

## Applied assembly and construction

Use the same process and ownership rules for Crude Oil and each refinery output. Stage fluid in rated tanks, hold a full batch when a mandatory outlet is blocked, then service each vehicle through a compatible port. Charge and propulsion stock remain separate. [Fuel chain](fuel.md)

The Assembly Bench makes repeatable frames, controls, actuators and service kits. A Vehicle Works selects a predefined configuration and reserves those parts before it creates one persistent vehicle identity. Flight Hangars and Orbital Shipyards apply the same staging rules at a different scale. Shipyard sections and surface worksites can enter service in completed phases.

A possible Fusion Constructor previews the bill of materials, placement extent and excluded blocks before committing. Reserve items within a phase, place only authorized matching blocks and record the placement cursor. An interrupted phase retains committed construction and releases unspent stock through one settlement path. Extend resource extraction through expedition capabilities when upgrades open a distinct site or load profile. Defer a separate physical mining worksite until a job warrants its own machinery. [Robotics](robotics.md) · [Fusion](../ages/06-fusion.md)

## Products from shared production lines

Use common machine profiles for small-batch utility goods, manufactured parts and large assemblies. A Press can form deck fittings or crates with a new die. The Kiln can fire reactor liners and optical covers. The Autoclave builds light shelter panels and fairings. The same Assembly Bench fits electronics into controllers and service kits. Use portable jigs and field processing when distance matters, and ship bulky projects on pallets through existing logistics. [Industrial products and services](../catalog/industrial-products.md)
