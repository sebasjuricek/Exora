# Age II · Electrical

**Status** — The [starter grid](02-electrical-starter.md) is implemented through Grid Commissioned. Entry requires [Workshop Commissioned](01-workshop.md#progression). The elective technologies below remain proposed.

## Identity and loop

Separate power production from work. The Hand Crank and Dynamo can stay in a utility shed while cables power the Circuit Bench in another room. Players build a generator from Workshop parts and make electronics that can control later machines.

The recurring loop is press stock → draw and insulate wire → route and meter generation → power a job → use circuits to measure and manage a larger workshop. The [Electrical catalog](../catalog/02-electrical.md) records the pieces used along the way.

## Progression

| Checkpoint | What the player builds or does | Evidence and benefit |
| --- | --- | --- |
| II-1 · Electrical Fundamentals | In the Electrical tab of the Research Bench, spend a Copper Pressed Plate and redstone after commissioning the Workshop. Use the Workshop Hammer to form Copper Wire and Fired Ceramic Tile. | The bench unlocks starter components, the Dynamo, cable, meter and Circuit Bench. |
| II-2 · Metered Power | Mount a Hand Crank on the Dynamo's front. Run cable from the rear and place a Power Meter in the line to the Circuit Bench. Start a circuit job. | Inspect the meter to see accepted power. The final four full, consecutive pulses qualify the job. |
| II-3 · Circuit Production | Feed Copper Wire, vanilla redstone, and a Fired Ceramic Tile into the Circuit Bench. Supply low-voltage electrical work for the recipe to finish. | The bench produces a Basic Circuit and credits its operator with powered electronics manufacturing. The circuit becomes the common control part for later machines. |
| II-4 · Grid Commissioned | Complete a qualifying Basic Circuit job on the metered Dynamo → cable → Circuit Bench route, and review the run with the circuit at the Research Bench. The required run covers a provisional uninterrupted load window while the bench progresses. | The server checks source, transfer, actual useful work, and the operator's completed job. The circuit remains available for assembly. Age III opens. |

II-2 and II-3 can occur during the same job. A circuit from an earlier or unmetered job is still useful. The player can repeat production when the route is ready for commissioning. A stalled route gives the player a diagnosis and a fresh qualifying window once the cause is fixed. The recipe can resume even if the commissioning window was interrupted.

## Manufacturing the first grid

| Chain | Inputs, station, and output | Reuse |
| --- | --- | --- |
| Wire and cable | Use a Workshop Hammer to draw Copper Wire from a copper Pressed Plate. Wrap wire with paper and string to make Insulated Cable. Add an iron nugget to craft two Low-Voltage Cable blocks. | Copper Wire forms contacts and coils. Insulated Cable goes inside machines and into placeable cable runs. |
| Ceramic substrates | Fire vanilla clay in a Furnace to make a vanilla Brick. Shape the brick with a Workshop Hammer to make Fired Ceramic Tile. | Supports Basic Circuits and storage cells. The Workshop Kiln can batch-produce tiles from the same clay supply. |
| Mechanical Dynamo | Combine a Workshop Shaft Assembly, copper wiring, Pressed Plates, and iron fasteners. Mount it facing the crank or shaft and connect the output. | The dynamo converts real mechanical work into electricity. It can continue to power an isolated mine, service bay, or old workshop. |
| Power Meter | Build the instrument from Copper Wire, redstone, and a housing. Mount it on an accessible cable segment. | Reads transfer and helps locate an open, idle, or saturated circuit. A later controller can record measurements remotely. |
| Circuit Bench | Assemble its frame and contacts from a Pressed Plate, Insulated Cable, Fired Ceramic Tile, and vanilla redstone. It produces Basic Circuits first and makes additional electronic parts as their research unlocks. | Starts before the first Basic Circuit exists. Grows into a shared workstation for repair-friendly boards and small components. |
| Basic Circuit | Run a Circuit Bench with Copper Wire, redstone, and a Fired Ceramic Tile. | Controls later furnaces and routing, industrial networks, batteries, and equipment. Advanced circuits can concentrate on other features while this board stays relevant for local control. |

## Electrical, mechanical, and thermal play

The Dynamo has a 256 FE reserve. Four crank strokes supply the 128 FE required for one Basic Circuit. Place the meter in the actual cable path. A meter placed on a dead end can be inspected but earns no evidence for the job.

The starter line carries electricity through face-adjacent blocks. The meter reports the amount accepted in the latest pulse, and the Circuit Bench distinguishes a disconnected path from an empty source. Voltage tiers, loss, and grid protection belong to later slices.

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

An Intake Pump and Fluid Pipe support water movement in Wet Processing or Steam Services. A test machine can start from buckets. A blocked output or full tank pauses a processor. Automatic pumping and fluid buffering make it easier to run an unattended batch. A Steam Engine or Electric Drive Motor could drive an adjacent Workshop machine in a later slice.

## Portable Power

After Stored Charge, use a confirmed charging cycle to unlock powered tools, a four-piece rechargeable armor set and portable service equipment. Standard cell sockets share the same charging infrastructure. Keep charge visible and provide a basic manual mode for empty tool grips. Work lights, pumps and diagnostic probes make mobile workshops and field jobs practical. The metered Basic Circuit run remains the age project. [Portable equipment inventory](../catalog/02-electrical.md#rechargeable-tools-armor-and-field-equipment)

## Factory example

A player gives the press and Dynamo a crank each. The press supplies copper plates for wire. A cable from the Dynamo passes through a meter on the way to the Circuit Bench. Once the Dynamo has four strokes of charge, the player can start a metered circuit job while the press stays available for the next batch.

Proposed expansions include a Winding Station for wire production, a Battery Bank for peak loads, and a breaker that isolates a branch. [Energy](../systems/energy.md) · [Logistics](../systems/logistics.md) · [Computing](../systems/computing.md)

## Survival checks

- Start with Workshop Commissioned and the standard material routes. Mine redstone with vanilla tools and obtain paper, string, clay, copper, and iron from ordinary Overworld play. Craft every required electrical block before the first Basic Circuit.
- Complete Grid Commissioned using the Hand Crank and the Dynamo's reserve.
- Disconnect the cable, fill the output, remove the meter, deplete the drive, and unload a participating chunk during a run. Confirm that the recipe's stored work and contents remain consistent, that invalid observations never award commissioning, and that the player can retry after recovery.
- Check that splitting and joining the loaded electrical graph cannot create charge. Check that the NeoForge adapter obeys device limits and that simulated transfers leave energy levels unchanged.
- On a dedicated server, try commissioning with an imported or traded Basic Circuit alone, then complete a valid operating run. Verify that each player's credited job and research remain distinct in a shared facility.

Grid Commissioned provides Age III with measured low-voltage power, Basic Circuits, Copper Wire, Insulated Cable, Pressed Plates, and Workshop Shaft Assemblies. Those materials and the grid can build the first industrial line. Batteries, steam, and powered hauling can support that line as extra capacity and shorter handling routes. [Mechanized](03-mechanized.md) · [Development roadmap](../ROADMAP.md)
