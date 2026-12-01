# Industrial products and services

These elective products extend the existing machine chains. A small shop may hand-feed any base recipe at the named station. Factories use filters, buffers and recipes for recurring batches. A product needs a job that the player can see at a worksite, machine, facility or vehicle. Quantities, cycle times and capacities are playtest values.

## Power and thermal service

| Age | Build or manufacture | What players can operate |
| --- | --- | --- |
| II · Portable Power | Electronics Workbench assembles light boards, redstone relays and Battery Cells. Electrical Test Stand fits a plate housing, coil and approved connector. | Make spool lamps, pump cases, charge adapters and a worksite battery. Choose a lamp schedule or a transfer cutoff. A flat cell leaves the mechanical fallback available where fitted. |
| V · Core Engineering | Assembly Bench builds compact, heat-service and high-output reactor controllers from control boards, ceramic and sensors. The Press and Kiln make interchangeable lining panels, port plates and shielding banks. | The compact configuration supplies a remote lab. The heat-service configuration supplies a kiln or cold habitat through an isolated loop. High output needs more cooled casing and connected load. All three use the same Token Core lifecycle. |
| V · Core Engineering and Water Reclamation | Kiln forms ceramic heat plates and residue chambers. Assembly Bench adapts the heat exchanger, Cleanup Station and service monitor with an earlier pump, filter, probe and steel case. | Connect a heat buffer or closed service loop. Protect a dedicated cooling reserve before exporting useful heat. A spent Token Core and collected residue move to separate service trays. |
| V · an interrupted and restored reactor trial | Fit a Basic Circuit, insulated relay and shielded casing into a local isolation switch and sensor pole. | Start, regulate output, pause refuelling or safe stop at the panel. Prominent status reports useful output, load, cooling and service time. If service drops, preserve the safe-stop reserve and wait for checks before restarting. |
| VI · Fusion Engineering | Use the Nanofabricator and Assembly Bench for Field Coils, ceramic shielding, surge dampers and high-load connectors. | Keep precision fabrication ready during a large draw. A powered buffer serves a constructor or spaceport without reducing a protected load. A metered diagnostic job still draws from the reactor. |

Atomic service has four player-facing readouts for core charge, room in the heat buffer, available output and local exposure. Casing changes alter service capacity through named presets. Keep fictional residue near a failed service point and collection recoverable. Store the history of a forced stop as a diagnostic. Earlier generators power metallurgy and ceramic production independently of the Atomic Reactor. [Atomic specification](../ages/05-atomic.md#configurable-atomic-reactor) · [Energy](../systems/energy.md)

## Industrial computing and telecommunications

| Age | Build or manufacture | What players can operate |
| --- | --- | --- |
| III · Practical Automation | Electronics Workbench builds processor and memory boards from a Basic Circuit, Fired Ceramic Tile and redstone. Assembly Bench fits a terminal and a Server Rack with a backplane, wiring and Steel Frame. | Build a program from event, comparison, delay and registered action steps. Use templates for restock, batch queue, tank warning and route calls. More fitted boards increase the published job or instruction budget. |
| III · Stock Control and Programmable Lines | Make a local display, alarm relay and port adapter from a Basic Circuit, probe head, Data Cable and Pressed Plate housing. | Show stock, reported faults and schedule state on the workshop floor. Set a notification threshold or capped maintenance request. A simple line can retain hardwired controls. |
| III · Practical Automation | Winding Station makes matched antenna coils. Assembly Bench puts them with a circuit, mounting bracket and ceramic insulator in a Pairing Mast or rugged receiver. | Link an authorized rail yard, field dock or tank monitor. Height and obstructions affect range. Queued or stale messages show their age. |
| IV · Remote Survey or Flight Instrumentation | Add a Sensor Bench lens and Control Module to a local beacon repeater at the Hangar. A VII Lens Stack is a later service upgrade. | Stage survey waypoints or rescue beacons from a regional mast. Priority flags reserve short status messages during high traffic. |
| VII · Orbital Surveying | Fabricator shapes a lightweight antenna frame. Fit Lens Stacks, control electronics, Flight Batteries and a relay payload at a supplied Station Hub. | Book satellite pass windows for authorized intersite alerts, instrument reports and traffic updates. The link can support a remote request while material delivery follows its own route. |
| VIII · Nexus Engineering | Use the existing coordinator, field optics and compute components to manufacture a site dashboard or redundant network interface. | Mirror queue status, reconcile accepted requests across links and reserve capacity for a critical industry. Use an approved secondary link during maintenance. |

A program reads **buffer below target**, requests a restock job, waits on its receipt and retries after a visible delay if the dock is unavailable. A dry run reports which endpoints would be called and what stock or berth the job would reserve. Provide an operator pause and a manual override at the owning machine. Bound job bursts, expose the last successful command and expire stale requests. Safety presets and manual range payloads cannot be invoked by factory programs. [Computing](../systems/computing.md)

## Robotics, extraction and construction

| Age | Build or manufacture | What players can operate |
| --- | --- | --- |
| III · Practical Automation | A shared robot base uses Steel Frame, two Linear Actuators, Basic Circuit and Battery Cells. Fit a tool head, crate carrier or service tray at the Dock. | A miner works a filtered claim, a hauler serves a specific buffer pair, and a service rover refills supplies or replaces authorized wear parts. They park and charge automatically. A blocked path or unavailable tool sends the job back to the dock queue. |
| III · Vehicle Engineering and Batch Routing | Press screen trays and cut steel teeth at the Power Lathe. Assemble a hopper-fed grading screen, site dump bay and truck weigh pad with actuators and a circuit. | Set a quarry's retained stone, concentrate and aggregate streams. Feed clean fragments to the mill or Ore Washer, and use coarse output as road base or construction fill. |
| III · successful pad lift | Make lift anchors and prefab pallets at the Press and Assembly Bench with steel, shafts and actuator fittings. Press interchangeable road plates, stairs, gutters or bridge panels from Foundry stock and graded aggregate. | Stage physical modules for a crawler crane and manual crews. Inspect the target footprint, then lock the module into its approved position. Repair road surfaces using reclaimed aggregate. |
| IV · Remote Survey | Flight Hangar fits the same drone base with a survey rack, sample carrier or inspection head, using composite panels and a Flight Battery. | Survey loaded terrain, pick up supported specimens from marked points or report a broken cable on an authorized route. Cargo sampling and survey scanning compete for range. |
| VI · Adaptive Robotics and Bulk Excavation | Nanofabricator makes a precision extraction head and geofilter from refined ferrite and Field Ceramic. Mount them on a Fusion Miner or adapt a supported earlier frame at its Dock. | Compare layer previews and estimated buffer needs. Select keep, sort or return-to-fill for eligible materials. Stop at unloaded or excluded blocks. |
| VI · Blueprint Construction | Fabricate precision grippers and alignment guides. Assembly Bench builds a survey stake, pallet interface and placement verifier with probes and circuits. | Fusion Constructor lays one supported phase from a blueprint and stocked pallets. Preview footprint, exclusions, phase order and current inventory. Require new approval when the reserved design changes. |
| VII · Orbital Fabrication | Fit orbital tether fixture, precision gripper and reusable reserve pack into a service robot at the Shipyard. | Inspect an authorized hull section, replace a flagged fixture and tow portable solar parts between approved anchors. |

Setup defines an owner, zone, service berth, tool and output. Autonomous work uses actual block changes and real stocks. After setup a robot can recharge, reserve cargo and resume a route without continuous player supervision. Docks service wear in batches, and report remaining head life and available spare parts. Repeated unload and recovery preserves one robot, cargo reservation and operation cursor. [Robotics](../systems/robotics.md) · [Industry](../systems/industry.md)

## Agriculture, water and environmental engineering

| Age | Build or manufacture | What players can operate |
| --- | --- | --- |
| II · Wet Processing and Portable Power | Fit copper pipe, valves and a Basic Circuit to a portable pump. Press cup-shaped ceramic trays and add a simple filter housing. | Water crops and fill field buffers. Reuse compatible clean fractions through a gravity drain. Each pump has a visible source, receiver and flow limit. |
| III · Controlled Agriculture | Make drip fittings, plot probes, seed trays and actuator harvest heads. A Greenhouse Controller accepts power, clean water, seed and a marked plot. | Set zones for fiber, kelp, grain or wool supply. A cart stocks trays and collects mature output before leaving seeds for another cycle. Growth respects the normal game clock. |
| III · Roadworks and Water Treatment | Use slag and Settled Grit for drainage aggregate. Fit screens and simple valves into a culvert, settling tank or swappable water filter. | Route runoff into an irrigation reserve or manage a low quarry. Sort fine solids for construction filler. Filters need periodic service. |
| IV · a completed composite cure | Cure light preforms and install glass, pipe ports and Sensor Modules at the Assembly Bench. | Build modular greenhouse walls and cargo preservation crates. Ship fiber, seed and plant material to remote shops. |
| V · Water Reclamation | Wet Chemistry Vat and Clarifier separate Washwater, reusable water and Mineral Fines. Ceramic Kiln refits heat-safe troughs and test tiles. | Reuse water in washing or approved irrigation. Test for a visible quality class before routing and service filters from an accessible tray. |
| VII · Planetary Engineering | Build insulated hydroponic trays from Nacre Alloy, Field Ceramic and Selenite Glass. Add temperature probes and existing Atmosphere Controller service. | Grow ordinary crops in a verified habitat. Closed-loop trays use marked water and nutrient buffers. Shelter and air reserves take priority over crop work. |
| VIII · Civilization Projects | Combine Environment Stations, ceramics and field fixtures into staged district service modules. | Expand terraformed settlements in small surveyed cells. Keep heat, water, crop output and freight requirements visible at the Nexus site dashboard. |

## Rail and marine products

| Age | Build or manufacture | What players can operate |
| --- | --- | --- |
| III · Yard Logistics | Press rail strips, shape axle sets and assemble sleepers, switches and cargo drawbars. Steel, Basic Circuit and probes make a block signal and hands-off interlock. | Run a shuttle or freight circuit with dedicated blocks and passing loops. A yard marks the occupied segment and reserved berth. |
| III · Yard Logistics after a loaded test | Make a covered crate wagon, tank wagon or dump wagon at the Vehicle Works. A pallet exchanger uses stock buffers, actuators and a filter. | Exchange an authorized cargo tally at a berth, haul approved liquid, or unload aggregate to a controlled chute. Train length and unloading area differ by load. |
| III · Shore Services | Seal Hull Panels with resin-treated fiber and copper fittings. Lathe makes mooring hardware and the Press forms decking and tank fittings. | Build dock ramps, lock gates, floating markers and sealed freight pallets. Open a lock only when a permitted berth or chamber is free. |
| III · Shore Services and Water Treatment | Combine marine probe, pressure-safe pump, filter and crate buffer with the Workboat or a fixed shore mount. | Dredge marked silt to improve a shallow channel or sample a treatment site. Sort recoverable material at a quay. Full filters and waste buffers pause the job. |
| VII · Surface Operations and a supplied station | Combine Nacre Alloy, pressure collars and route adapters into a cold-site track and sealed dock. | Carry habitat spares between off-world sites using an earlier freight controller. Reserve crew refuge and protect a minimum service buffer. |

## Small-batch goods

| Age | Station and inputs | Product and reason to make it |
| --- | --- | --- |
| II · Electrical Instrumentation | Phase A uses Workshop tooling for Copper Wire and Ceramic Insulators. Later phases add the Wire Mill and Electronics Workbench for volume and Basic Circuits. | Build a local circuit for the Electric Press. Portable work lights and field meters remain proposed. |
| III · Foundry Ready | Mechanical Press and Assembly Bench, steel or iron stock, reusable die and fasteners | Stackable steel crates, work stairs, safety rails, ventilation grilles and bridge fittings. Shared patterns reduce repeated crafting. |
| IV · Flight Materials | Layup Table and Autoclave, resin, fiber and ceramic tiles | Lightweight shelter panels, insulated crates, launch pad markings and replaceable fairings. |
| V · Field Materials | Ceramic Kiln and Press, Field Ceramic, seals and lens stock | Inspection ports, replaceable heat liners and workshop fume hoods. Retrofit a working machine instead of replacing its controller. |
| VI · Precision Fabrication | Nanofabricator, verified field parts and earlier frames | Calibrated jigs, low-wear pump impellers and interchangeable tips for robot or hand tools. |
| VII · Extraterrestrial Materials | Field Furnace and Assembly Bench, Selenite Glass, Nacre Alloy and seals | Pressure windows, modular crew lockers, reflector panels and return cargo sleeves. Local production saves payload space. |
| VIII · Phase Engineering | Resonator and Assembly Bench, Prism optics, lattice offcuts and controls | Alignment beacons, field-safe instrument cases and short-range service panels for existing routes. |

[Content catalog](../CONTENT_CATALOG.md) · [Industry](../systems/industry.md) · [Vehicle families](vehicle-families.md)
