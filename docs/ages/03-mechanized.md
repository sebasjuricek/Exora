# Age III · Mechanized

**Status** — Proposed. Entry requires **Grid Commissioned**. The Electrical Age supplies a metered low-voltage grid, Basic Circuits, Copper Wire, and Insulated Cable. Workshop presses and shafts already manufacture parts the new factory needs. [Electrical Age](02-electrical.md)

The player turns individual machines into a repeatable factory. They build the line, choose where materials wait, and set the conditions under which each machine runs. A useful line can process a full supply chest into finished products while the player works nearby. Its status panel tells the player what ran, what is blocked, and where to look.

## Progression

| Milestone | Knowledge and prerequisites | Engineering evidence |
| --- | --- | --- |
| III-1 · Foundry Ready | Study **Industrial Heat** at the Research Bench with a Basic Circuit and an iron sample after Grid Commissioned. | Produce Steel Ingots in an assembled and powered Industrial Furnace. |
| III-2 · Motion Components | Inspect the first steel batch and use samples to study **Precision Motion**. | Use a Power Lathe to cut a Steel Rod and an Assembly Bench to build a Linear Actuator. |
| III-3 · Line Under Control | Study **Programmable Lines** from a completed actuator job and a Basic Circuit. | Instrument two machines with an Industrial Controller and demonstrate automatic delivery through a Belt Conveyor and Filter Gate into the intermediate buffer. |
| III-4 · Automated Line Certified | Prepare a configured, authorized line with available materials and power. | Run repeated unattended Steel Rod and Linear Actuator jobs, verify a safe pause under backpressure, and verify that the line resumes when space opens. |

### III-1 · Foundry Ready

Study Industrial Heat and build an **Industrial Furnace** with a Furnace Controller, Refractory Casings, a Fuel Hatch, and an Item Port. The structure uses vanilla bricks, iron, Workshop Pressed Plates, a Basic Circuit, and Insulated Cable. Its control port draws low-voltage electricity for monitoring and metered handling. Solid fuel in the Fuel Hatch supplies process heat. Stage iron ingots and coal or charcoal at the material port for the steel job. The controller shows heat readiness, fuel remaining, and output space.

The furnace produces **Steel Ingots** and can process other iron and metal recipes supplied by the same hatches. When configured to recover **Furnace Slag**, send it through a secondary Item Port to a barrel. Slag can be crushed into aggregate for casings and road blocks, or the player can disable slag recovery before a job and trade off that reuse. A full enabled recovery port pauses new batches and appears as a distinct status. Electricity loss pauses control safely. The remaining heat decays gradually and gives the player time to restore the low-voltage connection.

### III-2 · Motion Components

Steel from the first furnace builds the housings for a **Power Lathe** and **Assembly Bench**. The lathe consumes electricity and accepts steel. It produces **Steel Rods** for actuators, bearings, and later airframes. A player can feed its first jobs by hand and see their recipe and remaining work at the machine.

The Assembly Bench combines separate ingredients in a configurable, powered job. Its first recipe takes a Steel Rod, Workshop Shaft Assembly, Copper Wire, and Pressed Plate to produce a **Linear Actuator**. A second recipe combines Steel Rods and Pressed Plates into a **Steel Frame**, a load-bearing assembly used by fluid equipment, transport, multiblocks, and airframes. The same bench serves later Control Module and Flight Drive recipes. Hand feed remains available for commissioning or repairing an automated bench. The machine keeps a job's reserved inputs, tracks its progress, and deposits an output once when capacity allows.

### III-3 · Line Under Control

Craft an **Industrial Controller** from Basic Circuits, steel, and Insulated Cable. Attach it to the Power Lathe and Assembly Bench with **Data Cable**. Use its panel to bind an authorized machine, inspect states, and specify conditions such as minimum input, enabled recipe, and an output buffer with space. An operator sees the cause of a pause with the location of the affected machine or port. The controller carries status and commands. Power remains on the electrical grid, and items continue through the physical handling system.

Use **Belt Conveyors** and a **Filter Gate** to carry Steel Rods from the lathe into a **Buffer Crate** adjacent to the Assembly Bench. A belt conveyor section uses earlier Workshop parts so players can extend the line without a robotics branch. The first transfer must be able to move one rod into an eligible destination automatically. Branch filters can use an exact item or a tag. Nonmatching material takes a marked fallback route or stops at the rejected side of a filter. Configure two separate slots or routes so the supporting shaft assemblies, wire, and plates never occupy the rod slot.

### III-4 · Automated Line Certified

Start a line trial in the Industrial Controller after loading a finite batch of steel and supporting ingredients. During the counted portion of the trial the lathe and assembly bench complete repeated jobs from the staged stock, and the belts handle the transfer. The controller checks the actual recipe completions and transfer that supplied the second machine. Nearby manual jobs and preloaded rods can help bootstrap tests, while the certification counter follows only rods routed from the registered lathe during the trial.

Use a limited destination buffer or the controller's output-space test to demonstrate backpressure. The receiving port fills, the assembly bench holds at a safe boundary, and the upstream machine stops once the intermediate buffer reaches its limit. The trial credits a restart after the player drains the output or sets an appropriate route. The verification interval counts loaded operating time. An unload pauses the trial, and changing its required recipe or equipment starts a new measurement. The milestone is recorded for the initiating progression scope when the trial succeeds and opens Aerospace research.

## Technology unlocks

| Research | Study using | Builds | Practical advantage |
| --- | --- | --- | --- |
| Bulk Material Recovery | Foundry Ready and a sample of slag or eligible metal scrap | Recycling Mill, Slag Aggregate, return belts | Sort and process scrap or slag into usable stock. Route recovered material back to construction or the foundry. |
| Fluid Handling | Motion Components, a bucket of water, and a Pressed Plate | Fluid Pump, Fluid Pipe, Feed Tank, Mixing Vat | Route water and compatible process fluids to loaded machines. Filter incompatible fluids and reserve tank space before jobs begin. Introduce batch mixing for later resins and coolants. |
| Workcell Handling | Motion Components and a Linear Actuator | Workcell Arm, Dock Pedestal | Service a compact cell with awkward input faces. Bind reachable inventories and program fixed pick and place jobs. The same actuator and controller conventions return in mobile drones. |
| Batch Routing | Line Under Control and a Basic Circuit | Splitter, Smart Hopper, Batch Counter | Send identical stock to multiple jobs, stage ingredients before dispatch, and stop producing when a target buffer is full. |
| Stock Control | Line Under Control and an authorized buffer to inspect | Stock Terminal, Storage Drive, Access Panel, Status Display | Read stock and set alerts from another room. Digital storage provides indexed inventory with capacity and power budgets. Secure shared settings and inventory ports through server-owned roles. |
| Local Freight | Motion Components and a Steel Frame | Cargo Cart, Loading Bay | Manually shunt a passive high-capacity Cargo Cart among nearby workcells or hitch it to an Electrical Powered Cart for traction. A loading bay reserves slots and handles departure conditions for either vehicle. |

All listed technologies are available through normal Mechanized research. A player can use belts rather than arms, physical buffers rather than drives, and short hand-fed batches rather than an extensive fuel-handling system. The next age introduces its own minimum supply route when it needs a material connected to one of these branches.

## Energy, logistics, and recovery

- Park the low-voltage bus near the workcells and use the Power Meter to see aggregate draw. Increase supply with parallel permitted generation, stagger foundry and bench loads, or add a Battery Bank from the Electrical storage branch. The mandatory line can run on expanded Electrical generation alone.
- Separate hot batch work from fine processing. Use the Workshop Hand Crank and Mechanical Press to make plates even while a busy electrical line is offline. Sustained shaft power can keep the Mechanical Dynamo and a local press useful in remote, low-load workcells.
- Filter and reserve before moving items. If power, access, route, or output capacity disappears after a transfer is selected, delivery completes only against a valid reservation or leaves the stack in its current buffer. Machines distinguish an invalid input, a lost data connection, and a full output.
- Allow a bounded batch to finish or suspend at a restartable boundary on unload. Keep the machine, cargo, and progress attached to persistent authority. When a route or permission changes, clear obsolete reservations and recheck endpoints before resuming.

## Applied industry

Vehicle Engineering adds the Vehicle Works after a powered drivetrain test. A runabout or electric pickup can service scattered factories. Trucks support higher payload and specialized hauling. Excavators, loaders and cranes make quarry and construction jobs worth staging. A rail yard makes repeated loads predictable, while a mooring port gives waterways a bulk freight role.

Practical Automation turns the Industrial Controller's production data into bounded programs and schedules. A player can build a Server Rack and pair wireless masts to dispatch a mining robot or call a haulage job when a buffer runs low. Controlled agriculture, treated process water and paved routes give those jobs regular destinations. All are elective after the relevant discoveries. [Applied manufacturing catalog](../catalog/03-mechanized.md#applied-vehicles-and-worksites)

## Factory example

A player puts an Industrial Furnace beside a charcoal farm and keeps a chest of steel ingots near the factory floor. A Water Wheel and Mechanical Dynamo energize the bench and lathe. The original press sits on its own spur and fills the sheet-metal barrel. A short conveyor joins the lathe to the bench, and the controller shows when the actuator chest fills. The player drains the chest to build a Workcell Arm. In a second room, the same control network starts a frame order only when the rod buffer has stock.

The next age consumes Steel Frames, Steel Rods, Linear Actuators, Workshop Shaft Assemblies, Basic Circuits, and controlled assembly. The plant can keep manufacturing those parts while a flight shop adds new specialized machines.

## Survival checks

- Begin with vanilla iron, bricks, and solid fuel gathered through survival. The furnace structure and research are obtainable using Electrical and Workshop output before first steel.
- Produce the first rod and actuator by hand-fed machine jobs before crafting conveyors and before researching Programmable Lines. Confirm that the controller and transfer path use equipment already unlocked in III.
- Prove the safe unattended cycle with a power loss, a blocked filter fallback, and an intermediate buffer full. Reload mid-transfer and reload after a completed job. Require correct inventories and single milestone credit each time.
- Verify a second player can use a public input without changing locked recipes or claiming the trial. Test recovery after machine removal, route rebuild, and controller access change.

[Mechanized content catalog](../catalog/03-mechanized.md) · [Industry](../systems/industry.md) · [Logistics](../systems/logistics.md) · [Computing](../systems/computing.md) · [Robotics](../systems/robotics.md) · [Aerospace Age](04-aerospace.md)
