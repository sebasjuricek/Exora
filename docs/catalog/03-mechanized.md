# Age III · Mechanized content

New entries are proposed. Earlier parts, machines and supplies are listed where they support the manufacturing route. Operating requirements describe actual equipment and resources.

## Materials and parts

| Content | System | Status | Dependency, result, or use |
| --- | --- | --- | --- |
| Pressed Plate and Workshop Shaft Assembly | Industry | Reuse | Mechanical Press and basic assembly supply early furnace, conveyors, and actuators. Plates remain useful in frames and casings. |
| Copper Wire, Insulated Cable, and Basic Circuit | Materials | Reuse | Electrical work supplies actuator windings, data cable, control hardware, and frame assembly controls. |
| Steel Ingot | Materials | Proposed · Path | Iron and a carbon-bearing solid fuel in the hot Industrial Furnace produce steel for the lathe, bench housings, and structures. |
| Steel Rod | Materials | Proposed · Path | Lathe works steel into rods for frames, bearings, Linear Actuators, and aircraft fabrication. |
| Steel Frame | Industry | Proposed · Path | Powered Assembly Bench combines rods and plates. Supports workcell hardware, tanks, airframes, and multiblock casings. |
| Linear Actuator | Industry | Proposed · Path | Assembly Bench combines a rod, shaft assembly, plates, and Copper Wire. Installs in workcell arms, powered fixtures, and flight drives. |
| Furnace Slag and Slag Aggregate | Materials | Proposed | Recover slag through the furnace byproduct port and crush it for aggregate. Substitute in appropriate casings and road recipes. Settled Grit from Electrical ore processing can replace part of the aggregate. |

## Machines, multiblocks, power, and fluids

| Content | System | Status | Dependency, result, or use |
| --- | --- | --- | --- |
| Industrial Furnace | Industry | Proposed · Path | Furnace Controller, Refractory Casings, Fuel Hatch, Item Port, fuel, and low-voltage control power. Runs steel and repeatable high-heat recipes. |
| Furnace Controller | Industry | Proposed · Path | Basic Circuit, Pressed Plate, iron, and Insulated Cable. Starts and monitors a valid structure. |
| Refractory Casing | Industry | Proposed · Path | Fired brick and iron. Forms the early furnace shell and protects later thermal equipment. |
| Fuel Hatch and Item Port | Industry | Proposed · Path | Iron, bricks, and Workshop parts. Dedicated fuel loading and configurable material faces, reusable in furnace variants. |
| Power Lathe | Industry | Proposed · Path | Steel housing, Basic Circuit, and Workshop Shaft Assembly. Draws low voltage to cut rods and other precision stock. |
| Assembly Bench | Industry | Proposed · Path | Steel housing, Basic Circuit, Pressed Plate, and cable. Combines machine-made parts and later supplies electronic and flight assembly. |
| Mechanical Dynamo, Power Meter, Low-Voltage Cable | Energy | Reuse | Supply and diagnose multiple loads through the existing grid. Stagger machine starts when delivery is limited. |
| Recycling Mill | Industry | Proposed | Steel Frame, shaft assembly, and low voltage. Takes slag or eligible metal scrap and produces aggregate or reprocessable stock. |
| Fluid Pump and Fluid Pipe | Logistics | Proposed | Actuator, pipe fittings, steel, and low-voltage power for the pump. Transfer water and compatible fluids across loaded routes. |
| Feed Tank | Logistics | Proposed | Pressed Plates and Steel Frame provide a tagged buffer with configurable faces. |
| Mixing Vat | Industry | Proposed | Tank, shaft assembly, power, water, and recipe inputs. Batches process liquids and supports scaled binder manufacture in Aerospace. |

## Handling, control, and transport

| Content | System | Status | Dependency, result, or use |
| --- | --- | --- | --- |
| Belt Conveyor | Logistics | Proposed · Path | Workshop Shaft Assembly, Pressed Plate, and a belt surface. Carries bounded stacks between loaded positions, machines, and crates. |
| Buffer Crate | Logistics | Proposed · Path | Wood, iron, and plates. Stages small batches and exposes the free capacity needed to pause a line safely. |
| Filter Gate | Logistics | Proposed · Path | Pressed Plates and Basic Circuit. Routes items by exact match or an allowed tag with a visible fallback. |
| Data Cable | Computing | Proposed · Path | Insulated Cable and Copper Wire. Carries machine status and authorized commands separately from electricity. |
| Industrial Controller | Computing | Proposed · Path | Basic Circuits, steel, and Insulated Cable. Names workcells, schedules recipes, exposes stoppage causes, and records line trials. |
| Splitter and Smart Hopper | Logistics | Proposed | Filters, circuits, and Workshop parts. Meter and divide valid inputs among machines with available capacity. |
| Batch Counter | Computing | Proposed | Controller attachment built from a Basic Circuit. Applies target quantities to monitored buffers. |
| Stock Terminal, Storage Drive, and Status Display | Computing | Proposed | Basic Circuits, steel, and data connections. Add limited digital inventory and a display that reads loaded stock and line status. |
| Access Panel | Computing | Proposed | Steel and Basic Circuit. Exposes role choices for a shared door, port, or line controller. |
| Workcell Arm and Dock Pedestal | Robotics | Proposed | Linear Actuator, Steel Frame, Basic Circuit, and configured inventory faces. Transfers only within the declared work envelope and idles between authorized jobs. |
| Cargo Cart and Loading Bay | Vehicles | Proposed | Steel Frame, Workshop Shaft Assembly, inventory, and a valid loading area. Shunt bulk goods by hand or hitch the cart to a compatible powered vehicle. Load through reserved, authorized bay slots. |

[Catalog index](../CONTENT_CATALOG.md) · [Mechanized progression](../ages/03-mechanized.md)

## Applied vehicles and worksites

See [individual vehicle builds](vehicle-families.md#mechanized-fleets), [Foundry Steel tools and armor](tool-and-armor-sets.md) and [industrial products](industrial-products.md) for the full applied inventory.

**Vehicle Engineering** follows Motion Components and a powered drive test. Build a Vehicle Works from Steel Frames, an Industrial Controller, Linear Actuators and a Loading Bay. Feed it fabricated frames, drivetrains, wheels or tracks and a control board. The common fuel engine consumes fictional Motor Cartridges filled at a powered Fuel Service Port using charcoal and reusable casings. The electrical drive uses Wound Coils and removable cells. All variants have predefined chassis and compatible payload, power and wheel slots.

| Family and variants | Additional manufacture | Jobs and trade-offs |
| --- | --- | --- |
| Automobiles · runabout, utility wagon, electric pickup | Light steel chassis, drive, wheels and battery tray for the pickup | Runabout is economical, wagon carries a crew and the Tesla Cybertruck design target emphasizes electric towing and cargo. Use an original angular electric pickup as the fallback if brand and design rights are unavailable. |
| Trucks · flatbed, tanker, recovery truck | Reinforced shaft assembly plus bed, fluid tank with approved ports or a winch kit | Carry crates, move authorized liquids or tow a disabled vehicle. Heavy loads reduce route range. |
| Heavy machinery · excavator, wheel loader, crawler crane | Heavy chassis, actuator packs and interchangeable bucket, blade or lift | Excavate a marked cut, move filled pallets or lift construction modules. Set a legal worksite and keep stock or dump capacity available. |
| Rail · battery shunter, cartridge freight engine, maintenance railcar | Reuse wheels, steel bogies, power units and loading ports. Rail Yard uses a controller and surveyed blocks. | Switch wagons at a factory, haul sealed consignments, or deliver repair stock to trackside works. Use signals, turnout priorities and reserved berths. |
| Marine · survey skiff, workboat, cargo barge | Mooring Port and Vehicle Works assemble buoyant hull panels, drive and sealed cargo fixtures. | Map waterways, serve a dredge or pump station, or move bulk stock at low speed. Warn on shallow approaches and full berths. |
| Optional fictional range vehicles · scout tank, shield tank, recovery tank | Tracked chassis, armor plates, actuator drive and a Range Console interface | Drive practice courses and support virtual team objectives under the range preset. See the [range catalog](vehicle-families.md#fictional-range-vehicles-and-payloads). |

**Practical Automation** follows Line Under Control. The Programming Terminal uses a Basic Circuit, redstone and a Fired Ceramic Tile to make a processor and memory board at the Electronics Workbench. Fit the boards into an Industrial Controller housing. Build a Server Rack from the same boards and a Steel Frame to host persistent programs and job queues. Cable links serve local tasks. Pair radio masts made from Wound Coils and circuits for bounded wireless links. A dashboard can signal a tank refill, send a truck to a berth or request a robot job through the same permissions and quotas.

| Worksite | Assembly and manufacture | Useful output |
| --- | --- | --- |
| Autonomous mining and haulage | After Practical Automation, fit a tool head or cargo tray to an actuator-driven robot chassis with charged cells, controller and Dock. Mark authorized extraction and receiving areas. | Mining robot clears actual marked ore or stone. Hauler moves stock to a yard, truck or machine. Both return to charge and stop when storage, terrain or access blocks work. |
| Controlled agriculture | After Wet Processing and Line Under Control, use pumps, pipes, probes and actuators to build an Irrigation Manifold, Greenhouse Controller and harvest cart. | Meter water to planted plots and move harvested material into buffers. Farms supply wool, kelp and plant fiber for binder, filters and lining. Crop growth follows the game's normal timing. |
| Roadworks and water treatment | After Motion Components, use Settled Grit, slag and steel to make road aggregate, culverts and treatment housings at the Assembly Bench. | Build routes that improve traction and manage water in quarry and farm districts. Treated washwater supplies selected production and irrigation loops. |
| Foundry steel tool and armor sets | After Foundry Ready, use the Power Lathe and Assembly Bench to shape heads, fittings and layered armor from steel and Workshop plates. | Pickaxe, axe, shovel, hoe and sword take longer to wear. Helmet, chestplate, leggings and boots resist industrial bumps and improve stability at the cost of movement and charge-powered conveniences. |
