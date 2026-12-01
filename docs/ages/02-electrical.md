# Age II · Electrical

**Status** — Proposed. Entry requires [Workshop Commissioned](01-workshop.md#progression). The first development slice uses the Mechanical Dynamo, Low-Voltage Cable, Power Meter, and Circuit Bench. The full age adds ways to supply, store, test, and apply electricity.

## Identity and loop

Separate power production from work. The Workshop's shaft can remain in a utility shed while cables power a machine in another room. Players build a generator from mechanical parts, route electricity to a real load, and make electronics that later control machines.

The recurring loop is press stock → draw and insulate wire → route and meter generation → power a job → use circuits to measure and manage a larger workshop. The [Electrical catalog](../catalog/02-electrical.md) records the pieces used along the way.

## Progression

| Checkpoint | What the player builds or does | Evidence and benefit |
| --- | --- | --- |
| II-1 · Electrical Fundamentals | After commissioning the Workshop, bring a copper Pressed Plate and vanilla redstone to the Research Bench. Build a Wire Jig and draw Copper Wire. Craft Insulated Cable and Fired Ceramic Tile. | The bench opens the recipes for the Mechanical Dynamo, Low-Voltage Cable, Power Meter, Circuit Bench, and Basic Circuit. Basic Water Wheel and shaft recipes are also available here if the player skipped Rotary Drives. |
| II-2 · Metered Power | Couple a Hand Crank or a sustained shaft source to a Mechanical Dynamo. Route its output through Low-Voltage Cable into the Circuit Bench. Place the Power Meter on the cable and start a useful job. | The meter identifies the source and load, shows delivered power, and reports bottlenecks. The first accepted electrical work unlocks the option to study grid operation and diagnostics. |
| II-3 · Circuit Production | Feed Copper Wire, vanilla redstone, and a Fired Ceramic Tile into the Circuit Bench. Supply low-voltage electrical work for the recipe to finish. | The bench produces a Basic Circuit and credits its operator with powered electronics manufacturing. The circuit becomes the common control part for later machines. |
| II-4 · Grid Commissioned | Complete a qualifying Basic Circuit job on the metered Dynamo → cable → Circuit Bench route, and review the run with the circuit at the Research Bench. The required run covers a provisional uninterrupted load window while the bench progresses. | The server checks source, transfer, actual useful work, and the operator's completed job. The circuit remains available for assembly. Age III opens. |

II-2 and II-3 can occur during the same job. A circuit from an earlier or unmetered job is still useful. The player can repeat production when the route is ready for commissioning. A stalled route gives the player a diagnosis and a fresh qualifying window once the cause is fixed. The recipe can resume even if the commissioning window was interrupted.

## Manufacturing the first grid

| Chain | Inputs, station, and output | Reuse |
| --- | --- | --- |
| Wire and cable | Use an unpowered Wire Jig to draw Copper Wire from a copper Pressed Plate. Wrap wire with paper and string to make Insulated Cable. Add iron fittings to that component to craft the Low-Voltage Cable block. | Copper Wire forms contacts and coils. Insulated Cable goes inside machines and into placeable cable runs. |
| Ceramic substrates | Fire vanilla clay in a Furnace to make a vanilla Brick. Shape the brick with a Workshop Hammer to make Fired Ceramic Tile. | Supports Basic Circuits and storage cells. The Workshop Kiln can batch-produce tiles from the same clay supply. |
| Mechanical Dynamo | Combine a Workshop Shaft Assembly, copper wiring, Pressed Plates, and iron fasteners. Mount it facing the crank or shaft and connect the output. | The dynamo converts real mechanical work into electricity. It can continue to power an isolated mine, service bay, or old workshop. |
| Power Meter | Build the instrument from Copper Wire, redstone, and a housing. Mount it on an accessible cable segment. | Reads transfer and helps locate an open, idle, or saturated circuit. A later controller can record measurements remotely. |
| Circuit Bench | Assemble its frame and contacts from a Pressed Plate, Insulated Cable, Fired Ceramic Tile, and vanilla redstone. It produces Basic Circuits first and makes additional electronic parts as their research unlocks. | Starts before the first Basic Circuit exists. Grows into a shared workstation for repair-friendly boards and small components. |
| Basic Circuit | Run a Circuit Bench with Copper Wire, redstone, and a Fired Ceramic Tile. | Controls later furnaces and routing, industrial networks, batteries, and equipment. Advanced circuits can concentrate on other features while this board stays relevant for local control. |

## Electrical, mechanical, and thermal play

The Dynamo has a small integral mechanical reserve sized for a supervised starter run. The player turns the Hand Crank, checks the ready indicator, and starts the Circuit Bench. A Water Wheel and shaft line supply continuous work for repeated batches. The recipes for that alternate route use Workshop stock and remain available through Electrical Fundamentals. The initial route fits within the output and reach of its own cable tier.

Each source and sink has a supported voltage class, accepted transfer rate, and direction. The low-voltage net transfers work automatically. Placeable cable has flow-limiting capacity and a manageable loss over distance. The meter reports generated, routed, and accepted work at the observed segment. It labels a weak source, saturated line, missing sink, or mismatch so the cause can be fixed from the factory floor. A disconnected branch stops transferring power. Incompatible voltage ports reject a connection or trip its breaker without destroying workshop equipment.

Storage and controls expand after the first circuit. A Battery Bank lets the player buffer peak loads and keep a utility line alive while a source is serviced. A Circuit Breaker isolates one branch and trips safely on configurable overload. A Load Priority Relay reserves part of a constrained supply for a critical station. A basic starter grid can run without configuring either device. The native electrical system can interoperate through the NeoForge energy API at an exposed machine port. Starter commissioning asks the player to demonstrate the Exora generator and cable path.

## Electrical research and unlocks

| Discovery | Prerequisite and activity | Tools and new gameplay |
| --- | --- | --- |
| Stored Charge | After Circuit Production, use a Basic Circuit and a ceramic sample to study stored energy. | The Circuit Bench builds empty Lead-Free Cells from a Pressed Plate case, Fired Ceramic Tile, redstone, and Copper Wire. A Battery Bank holds replaceable cells, and a Charging Dock charges portable cells. Cells retain stored energy when removed. |
| Grid Protection | Record metered useful power and show a Basic Circuit. | Circuit Breakers, Load Priority Relays, and a diagnostic mode that exposes demand and delivered work. A tripped branch can be isolated, fixed, and reset locally. |
| Electromechanical Drives | Record circuit production and examine a Workshop Shaft Assembly and wired coil. | An Electric Drive Motor takes grid power and drives a Workshop shaft. A powered Winding Station draws batches of wire and forms Wound Coils for motors, pumps, and instruments. A Wire Jig and crafting table also make starter coils from wire and iron fittings. |
| Steam Services | Demonstrate a live low-voltage line and submit copper stock and a ceramic sample. | A Steam Boiler consumes water and vanilla burnable fuel to make game steam. Rated Steam Pipe brings it to a Steam Engine with a mechanical shaft output. A Relief Valve safely dumps excess steam. A single bucket supply starts testing the boiler. |
| Backup Generation | Complete Metered Power and show a charcoal fuel sample. | A Compact Fuel Generator burns a vanilla solid fuel for a compact low-voltage supply. It trades steady renewable output for fuel handling and portability. |
| Wet Processing | Combine ore samples with evidence from metered operation. | The powered Ore Washer accepts raw ore or Workshop Ore Concentrate and clean water. Washed Ore goes to a vanilla Furnace or future metallurgy. Settled Grit can replace part of the aggregate in Mechanized road blocks and repaired refractory casings. |
| Electrical Instrumentation | Complete Circuit Production and show a working Power Meter. | An Electrical Test Stand powers and checks small circuit, motor, and cell modules. It makes reusable Probe Heads with a ceramic contact and coil. Its Load Trace report gives elective research evidence for automated instrumentation. |
| Local Haulage | Learn Stored Charge and show a charged cell and Basic Circuit. | A Powered Cart carries a buffer of items on existing vanilla rails using a removable cell. A parked cart can unload through hoppers and exchange its cell at a Charging Dock. |

An Intake Pump and Fluid Pipe support water movement in Wet Processing or Steam Services. A test machine can start from buckets. A blocked output or full tank pauses a processor. Automatic pumping and fluid buffering make it easier to run an unattended batch. The Steam Engine can run the original Mechanical Press or feed a Dynamo, while an Electric Drive Motor lets another source power the same Workshop shaft. Energy conversion consumes input and applies losses in both directions.

## Portable Power

After Stored Charge, use a confirmed charging cycle to unlock powered tools, a four-piece rechargeable armor set and portable service equipment. Standard cell sockets share the same charging infrastructure. Keep charge visible and provide a basic manual mode for empty tool grips. Work lights, pumps and diagnostic probes make mobile workshops and field jobs practical. The metered Basic Circuit run remains the age project. [Portable equipment inventory](../catalog/02-electrical.md#rechargeable-tools-armor-and-field-equipment)

## Factory example

A player places a Water Wheel under the mill, drives the press and the Mechanical Dynamo through a coupler, and runs one cable up to a room with a Circuit Bench. Copper blanks go to the press. A hand batch at the Wire Jig stocks the circuit chest. With the meter fitted near the Circuit Bench, the player can see why starting the press and circuit job together slows the system. They can open the mechanical coupler for the electrical test, move the meter to locate the constraint, or add a storage branch once the circuit is available.

A bigger workshop uses vanilla hoppers and machine slot rules to queue circuit batches and empty the output into a chest. A Winding Station replaces hand feeding at the Wire Jig. A small Battery Bank absorbs excess generation and covers short demand spikes. A breaker can isolate the ore-washing line when the battery is nearly empty. The player can see and help stalled jobs at the machine. [Energy](../systems/energy.md) · [Logistics](../systems/logistics.md) · [Computing](../systems/computing.md)

## Survival checks

- Start with Workshop Commissioned and the standard material routes. Mine redstone with vanilla tools and obtain paper, string, clay, copper, and iron from ordinary Overworld play. Craft every required electrical block before the first Basic Circuit.
- Complete Grid Commissioned through a Hand Crank and the Dynamo's own reserve, then repeat with the Water Wheel and shaft catch-up unlock. Complete both routes without Wind Power, batteries, steam, or any later-age machine.
- Disconnect the cable, fill the output, remove the meter, deplete the drive, and unload a participating chunk during a run. Confirm that the recipe's stored work and contents remain consistent, that invalid observations never award commissioning, and that the player can retry after recovery.
- Check that splitting and joining the loaded electrical graph cannot create charge. Check that the NeoForge adapter obeys device limits and that simulated transfers leave energy levels unchanged.
- On a dedicated server, try commissioning with an imported or traded Basic Circuit alone, then complete a valid operating run. Verify that each player's credited job and research remain distinct in a shared facility.

Grid Commissioned provides Age III with measured low-voltage power, Basic Circuits, Copper Wire, Insulated Cable, Pressed Plates, and Workshop Shaft Assemblies. Those materials and the grid can build the first industrial line. Batteries, steam, and powered hauling can support that line as extra capacity and shorter handling routes. [Mechanized](03-mechanized.md) · [Development roadmap](../ROADMAP.md)
