# Age III · Mechanized and Applied Technology

**Status: Proposed.** Age II Phases A–F are the playable starting point. Every Age III machine, vehicle, robot, and field system below is a design proposal. Recipe ingredients, FE/t, fluid yields, and job limits are starting points for tuning.

The player turns the Electrical workshop into a works that manufactures parts, stages stock, and keeps running while they take a load to another site. The first plant can be hand-fed and powered by existing gear. Once it can make its own steel components, the same works can build a road fleet, automate nearby jobs, and supply a configurable range. Those applications share the factory and service network, while the first Aerospace project needs only the civilian production and fuel chain.

## Phases and practical dependencies

| Phase | Bootstrap | What the player builds and uses | What carries forward |
| --- | --- | --- | --- |
| A · Materials and Foundry | Workshop plates, shaft assemblies, common iron and fired brick, plus Electrical controls and metered FE | Fire an Industrial Furnace, cast steel, machine rods on a Power Lathe, and assemble one Steel Frame and Linear Actuator by hand-feeding the benches | Repeatable structural metal, motion parts, and recoverable Furnace Slag |
| B · Works Power and Production | Stock from A, Electrical coils and contacts, water, and accessible plant or solid feedstock | Link lathe and bench with reserved buffers. Add a Works Generator, Industrial Trunk, Level II storage, and a batch Fuel Processor | A dispatchable works bus, recoverable factory jobs, Fuel Base, Motor Fuel, and compatible fluid service |
| C · Mobility | Frames, motion parts, power or motor fuel, and a prepared bay | Assemble and service a runabout, utility wagon, or Facet electric pickup. Establish a freight loop with trucks, carts, or worksite vehicles | Serviceable chassis, cargo manifests, route and return budgets, charge and fuel facilities |
| D · Applied Automation | A working production cell, defined endpoints, and dock supplies | Install a Workcell Arm. Assign a Claim Miner, Yard Hauler, or Service Rover a specific job inside a loaded worksite | Shared task, tool, permission, berth, and recovery contracts for aircraft drones and later worksites |
| E · Field Systems | Standardized production and optional server range rules | Drive and operate a Scout Tank and use modest game weapon families, Marker Bombs, and Signal Missiles in approved scenarios | One configurable payload and scenario contract that later ages can extend |

A and B establish the core manufacturing path. C, D, and E are parallel applications once their physical requirements are met. A robot can serve a stationary factory without a car. A tank can reuse the same Vehicle Works and drivetrain parts as a truck. A player can trade for parts instead of building the entire works. A successful trial teaches setup and records evidence. It does not unlock recipes or authorize work.

## A · Materials and Foundry

1. Place a **Furnace Controller**, **Refractory Casings**, **Fuel Hatch**, and at least one **Item Port**. Bootstrap the whole footprint from fired brick, iron, Workshop Pressed Plates, a Basic Circuit, and Insulated Cable. Use a Power Meter on its control input. Budget a proposed 12–24 FE/t for metering and handling. Coal or charcoal supplies a separate heat budget. Steel must never be required for the first steel batch.
2. Stage iron and a carbon-bearing game ingredient at the item inlet. The controller shows heat band, fuel, batch progress, and the state of each output. Steel Ingots are the main product. An optional recovery configuration captures Furnace Slag through a separate port. Determine that setting when the job reserves its input. A full enabled byproduct port stalls the line visibly. Slag and Electrical Tailings or Ash aggregate help supply road and site blocks.
3. Use steel housings, circuits, and Workshop shaft assemblies to build the **Power Lathe** and powered **Assembly Bench**. The lathe makes Steel Rods, axles, hubs, bearings and couplings. The bench uses rods and plates for Steel Frames and combines a rod, shaft assembly, Copper Wire, and a plate for a Linear Actuator. Other shared families include forged panels, wheel rims, seals, and insulated control hardware. Starter road seals and wheel surfaces use accessible leather, fiber, and game binder. Aerospace composites are a later choice.
4. Complete one hand-fed rod, frame, and actuator. An operator can still use a Mechanical Press when the bus is down. The furnace keeps valid batch state through power loss, while unmaintained heat decays. Show the cause and port on the controller so repairs are local and obvious.

## B · Works Power and Production

### Build a line that can pause and resume

Move rods from the lathe over a **Belt Conveyor** and **Filter Gate** to a **Buffer Crate** at the bench. Keep shaft assemblies, wire, and plates on separate stock faces. Use a visible fallback for rejected stacks. An **Industrial Controller** reads the stock level and enables only eligible jobs over **Data Cable**. Power travels over the FE bus and items travel through physical routes. Display the first unavailable ingredient, blocked destination, or lost device. The bench reserves its inputs and output slots, finishes each batch once, and keeps work through a restart.

Optional splitters, smart hoppers, batch counters, and arms make larger cells easier to route. Defer digital storage until the physical line and its ownership are reliable. Use transparent windows and direction marks so players can follow the process from the factory floor.

### Size supply for a working day

An existing Coal Generator delivers 24 FE/t, a coupled Dynamo can deliver up to 64 FE/t, and an existing Reinforced Cable section carries up to 128 FE/t. Those are the implemented ratings. Hand-feed short jobs or stagger starts on that grid. Lathe and bench loads can initially target 24–48 FE/t each. The same shop remains useful during a plant outage.

A proposed **Works Generator** uses fabricated frames, a serviceable drive, controls, and a dispatchable hopper-fed solid-fuel or explicitly selected Motor Fuel configuration. Target about **192 FE/t** sustained per operating unit and **256 FE/t** per shared Industrial Trunk section for the first prototype. A dual-mode generator should account for the selected fuel, actual export, available cooling if fitted, and byproducts. Its burn holds at safe backpressure. It does not turn electricity into fuel. The Industrial Trunk and Industrial Meter are later physical builds, leaving the existing meter, cable and fuse ratings unchanged.

An illustrative working cell uses 24 FE/t furnace controls, 48 each for lathe and bench, and up to 32 for handling or fuel service, about 152 FE/t together. Additional charging can exceed one source's capacity. Meter the trunk, schedule charging, or use a separate source branch. A 256,000 FE Level II bank can bridge about 67–100 loaded seconds at 192–128 FE/t with no generation, and its shared transfer is capped at 256 FE/t. A depleted bank needs generation and time to refill. Local isolation, reserve priorities, and meters preserve restart power for the controls. [Storage ratings and compatibility](../systems/energy-storage.md)

### Process and deliver fictional fuel

Build the **Fuel Processor**, **Feed Tank**, and **Fuel Service Port** from steel, actuator fittings, circuit stock, and configurable pipe ports. Liquid identity, storage, and batch yield are gameplay abstractions. Use the Electrical Water Storage Tank for water and dedicated rated tanks for the fuel grades. Use a powered pump, grade filters, and a second buffer so delivery never spills or substitutes the wrong fluid.

| Job | First design target | Service result |
| --- | --- | --- |
| Base batch | Common charcoal and plant stock, process water, and about 1,600 FE in a heated, metered processing job | 1,000 mB Fuel Base and a documented solid Process Residue output. Early stock is renewable and obtainable without a vehicle. Optional fictional Bitumen deposits can improve output later. |
| Road-grade batch | 1,000 mB Fuel Base, a reusable filter, and power at the processor | About 800 mB Motor Fuel. Store it in a marked tank or load it into a reusable Motor Cartridge at the Fuel Service Port. |
| Plant dispatch | Reserve Motor Fuel for an applicable vehicle or generator, plus space for any exhaust byproduct | Meter only actual consumption. A generator can power more processing while still consuming finite feedstock and fuel. Processing never feeds product back as its own input. |
| Later grade processing · IV | A graded processing unit using the same base, upgraded fittings, and larger FE jobs | Separate Flight Fuel and Launch Propellant. Flight Cartridges and Launch Charges are distinct service containers. A road cartridge cannot fill an aircraft or launch port. |

A recipe reserves each input and all required output space before work. A failed delivery leaves fluid at its recorded source or in the port's owned staging tank. Empty canisters return to service and charge or fuel is conserved on transfer, removal, and reload. No work or production continues in unloaded chunks. Test the chain from feedstock to a driven route and back to a stocked refinery barrel. [Fuel processing and mission supply](../systems/fuel.md)

## C · Mobility

Fit a **Vehicle Works** to a **Loading Bay** with a clear exit. Reserve a frame, axles or track set, drive, controls, selected service slots, and optional cargo fixture before creating a persistent vehicle. Fit an electrical drivetrain from coils and a Level II traction pack, or a compatible cartridge drivetrain and fuel reserve. Service from a **Charge Bay** or **Fuel Service Port**, with measured transfer and recoverable cargo. A cart, runabout, and vehicle recovery can be tried before building a refinery. The road-fuel branch adds an alternative when charger spacing and battery reserve become inconvenient.

| Build | Player job and trade-off |
| --- | --- |
| Runabout and Utility Wagon | Everyday driving between shops. A light electric runabout favors short errands. The cartridge wagon carries a crew or service rack further between depots. |
| Facet electric pickup | Original angular electric utility pickup inspired by the broad wedge-truck idea. A steel frame, protected battery tray, sizeable bed, and tow fitting suit industrial routes. Cargo and towing spend range. |
| Cargo Cart, Flatbed, Tanker, Recovery Truck | Shunt or tow crates, deliver pallets or approved fluids, and rescue an authorized stalled vehicle. Each has a different cargo or berth interface. |
| Excavator, Wheel Loader, Crawler Crane | Choose a bucket, fork, or lift fixture and work inside a permitted cut, yard, or construction zone. A clear dump point or lift destination matters as much as the machine. |
| Rail and water work | Shun wagons with a battery unit, schedule a loaded rail route, or serve a mooring with a skiff, workboat, or barge. These are extensions after road loading and return loops are proven. |

Before a freight run, inspect payload, available range and a destination or return reserve. A prepared road and a light load can extend the same pack's useful range. A heavier electric drivetrain needs enough rated pack slots to meet its sustained draw. The baseline test is a cargo run over two marked stops and a recovery of the original vehicle if it runs out of energy. No passenger, held module, or cargo stack changes ownership during a failed docking attempt. [Vehicle models](../catalog/vehicle-families.md#mechanized-fleets) · [Vehicle system](../systems/vehicles.md)

## D · Applied Automation

A **Robot Dock** supplies FE, berth space, consumables and repair stock. The controller assigns one declared job and verifies the reachable route, marked work area, tools, cargo, permissions and a return allowance before dispatch. A Workcell Arm precedes mobile pathing. More advanced programming terminals, server racks and short-range radio can schedule approved templates with quotas rather than invent arbitrary jobs. Crops follow normal growth. A greenhouse controller or irrigation manifold can stage crop and replenishment jobs for the same systems.

| Robot | Job and requirements | Stop or recover |
| --- | --- | --- |
| Workcell Arm | Fixed pick and place between permitted inventories inside its reach. Requires an actuator, mount, wired controller and marked source and destination. | Hold stock or stop when an arm envelope is blocked or the destination fills. |
| Claim Miner | Extract eligible ore or stone within a marked claim. Requires a serviceable head, Level II pack, configured dock, and accessible output buffer. | Return or request help at protected blocks, full cargo, worn tools or insufficient round-trip budget. |
| Yard Hauler | Move reserved crates or stock between named buffers, loaders and bays. Requires a cargo tray, route, charge, and receiving capacity before dispatch. | Hold authoritatively in one inventory on failure. Wait at a safe stop or return to the dock when a route closes. |
| Service Rover | Bring known spares or replace explicitly allowlisted service items at a reachable stop. Requires a supplied depot, compatible service fixture and job permissions. | Report missing stock or rejected work. Preserve the owner's existing modules and cargo. |

Fixed infrastructure remains faster for repetitive straight routes. Robots earn their place where a route branches, a service face moves, or a player needs to combine work and carriage. Later frames reuse the same dock, permission and reservation model for survey, construction, inspection and station tasks. [Robotics](../systems/robotics.md)

## E · Field Systems

**Optional and server-configurable.** The range uses the same chassis, controls, electronics and maintenance parts as the civilian fleet. Range equipment is made from abstract Exora stock and represented by game-only item, platform and effect definitions. Players can rehearse and service it without requiring military recipes for any campaign route.

- **Scout Tank.** Build a tracked steel hull with an actuator drive, armor panels, a protected seat and a turret fitting in the Vehicle Works. The player drives and stops independently of turret control. On an enabled range, the turret can consume a game round, launch a bounded effect, and show a cooldown and remaining stock. A shield variant protects a practice objective. A recovery variant tows a permitted disabled vehicle.
- **Four handheld firearm roles.** A sidearm, light carbine, utility shotgun and marksman rifle give clear differences in the game through handling, game range, ammunition economy and reload pacing. Recognizable references for role and era are the M1911, M1 Carbine, Remington 870 and M1903. The planned items use original game names and models. The selector works with standardized fictional round classes and replaceable game modules.
- **Marker Bomb and Signal Missile.** Place or release a Marker Bomb to affect a bounded practice objective, or launch a Signal Missile from a compatible range fixture for a distinct moving effect. Authorized players see readiness and expiry. The same payload interface later supports airborne effects, countermeasures and scripted objectives. Default effects use scoreboard, shield or illuminated markers and leave terrain intact. Servers can opt into limited combat effects against approved game targets.
- **Manufacturing and operations.** A proposed Range Bench fixture fits generic stock, a Control Board and standardized effect modules to approved outputs. A Range Console selects scenario, permitted effects and cooldown quotas. The server owns vehicle seats, firing and placement, replenishment, effect radius, permissions and cleanup.

The next ages can add stabilized aircraft payloads, abstract Atomic scenario effects and a proposed Age VII fictional nuclear missile as a separately controlled high-tier range item. They inherit the scenario and payload API rather than the civilian fuel recipes or launch mission budget. [Field systems and combat](../systems/combat.md)

## Demonstrate a working site

Start with iron, bricks, charcoal, one Basic Circuit stock barrel, and metered Electrical supply. Craft the first actuator by hand-feeding a steel line. Add a rod belt, a stock crate, and a controlled bench. Put a generator and Level II bank on a measured trunk. Make a short batch of Motor Fuel and reserve a fraction for the run back. Drive a crate of machine fittings to a second bay in a runabout or wagon. Have a hauler move material from that bay to a receiving buffer. A separate optional range can test the Scout Tank and payload service without affecting the return route.

Acceptance checks for future implementation:

- Bootstrap A from vanilla and I–II components. Start B with the grid that made the first steel. Document one steady and one burst load without tuning the shipped Electrical equipment.
- Block a slag or fuel output, unload a belt or branch, interrupt a reservation, and reload. Recover the job and commit products, fluid and FE once. Confirm older hoppers, switches and meters still behave as before.
- Test electric and cartridge fleets with different cargo, empty reserve, invalid grade, lost operator and a contested bay. Verify the actual loaded distance between two service points.
- Dispatch, recall, reload, and unload each fixed or mobile work role. Test a full buffer, denied claim, and blocked route. Preserve stock, power and the original unit at every boundary.
- Exercise each range opt-in, two competing operators and disabled modes. Verify that practice effects expire and the civilian line passes the same trials with the entire optional branch disabled.

**Carry forward:** stockpiles of steel, actuators and controls, an industrial grid and graded fuel network, proven cargo and work-order conventions, and optional field equipment. Aerospace adds airframes, Flight Fuel and Launch Propellant, and separates flight and launch FE from propulsion and the return reserve. [Aerospace](04-aerospace.md) · [Mechanized inventory](../catalog/03-mechanized.md) · [Presentation by age](../systems/visual-language.md) · [Technical references](../TECHNICAL_REFERENCES.md)
