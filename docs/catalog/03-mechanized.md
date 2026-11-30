# Age III · Mechanized content

Every new entry is proposed. **Path** identifies the certification route. **Technology unlock** identifies a standard age technology available through its listed prerequisites. **Reuse** identifies an earlier resource or machine whose recipe and unlock are owned by its original age. Ingredient lists identify gameplay dependencies. Quantities and balancing values are provisional. [Age specification](../ages/03-mechanized.md)

## Materials and parts

| Content | System | Status | Unlock | Dependency, result, or use |
| --- | --- | --- | --- | --- |
| Pressed Plate and Workshop Shaft Assembly | Industry | Reuse | Workshop | Mechanical Press and basic assembly supply early furnace, conveyors, and actuators. Plates remain useful in frames and casings. |
| Copper Wire, Insulated Cable, and Basic Circuit | Materials | Reuse | Electrical | Electrical work supplies actuator windings, data cable, control hardware, and frame assembly controls. |
| Steel Ingot | Materials | Proposed · Path | Industrial Heat | Iron and a carbon-bearing solid fuel in the hot Industrial Furnace produce steel for the lathe, bench housings, and structures. |
| Steel Rod | Materials | Proposed · Path | Precision Motion | Lathe works steel into rods for frames, bearings, Linear Actuators, and aircraft fabrication. |
| Steel Frame | Industry | Proposed · Path | Precision Motion | Powered Assembly Bench combines rods and plates. Supports workcell hardware, tanks, airframes, and multiblock casings. |
| Linear Actuator | Industry | Proposed · Path | Precision Motion | Assembly Bench combines a rod, shaft assembly, plates, and Copper Wire. Installs in workcell arms, powered fixtures, and flight drives. |
| Furnace Slag and Slag Aggregate | Materials | Proposed · Technology unlock | Bulk Material Recovery | Recover slag through the furnace byproduct port and crush it for aggregate. Substitute in appropriate casings and road recipes. Settled Grit from Electrical Wet Processing can replace part of the aggregate. |

## Machines, multiblocks, power, and fluids

| Content | System | Status | Unlock | Dependency, result, or use |
| --- | --- | --- | --- | --- |
| Industrial Furnace | Industry | Proposed · Path | Industrial Heat | Furnace Controller, Refractory Casings, Fuel Hatch, Item Port, fuel, and low-voltage control power. Runs steel and repeatable high-heat recipes. |
| Furnace Controller | Industry | Proposed · Path | Industrial Heat | Basic Circuit, Pressed Plate, iron, and Insulated Cable. Starts and monitors a valid structure. |
| Refractory Casing | Industry | Proposed · Path | Industrial Heat | Fired brick and iron. Forms the early furnace shell and protects later thermal equipment. |
| Fuel Hatch and Item Port | Industry | Proposed · Path | Industrial Heat | Iron, bricks, and Workshop parts. Dedicated fuel loading and configurable material faces, reusable in furnace variants. |
| Power Lathe | Industry | Proposed · Path | Precision Motion | Steel housing, Basic Circuit, and Workshop Shaft Assembly. Draws low voltage to cut rods and other precision stock. |
| Assembly Bench | Industry | Proposed · Path | Precision Motion | Steel housing, Basic Circuit, Pressed Plate, and cable. Combines machine-made parts and later supplies electronic and flight assembly. |
| Mechanical Dynamo, Power Meter, Low-Voltage Cable | Energy | Reuse | Electrical | Supply and diagnose multiple loads through the existing grid. Stagger machine starts when delivery is limited. |
| Recycling Mill | Industry | Proposed · Technology unlock | Bulk Material Recovery | Steel Frame, shaft assembly, and low voltage. Takes slag or eligible metal scrap and produces aggregate or reprocessable stock. |
| Fluid Pump and Fluid Pipe | Logistics | Proposed · Technology unlock | Fluid Handling | Actuator, pipe fittings, steel, and low-voltage power for the pump. Transfer water and compatible fluids across loaded routes. |
| Feed Tank | Logistics | Proposed · Technology unlock | Fluid Handling | Pressed Plates and Steel Frame provide a tagged buffer with configurable faces. |
| Mixing Vat | Industry | Proposed · Technology unlock | Fluid Handling | Tank, shaft assembly, power, water, and recipe inputs. Batches process liquids and supports scaled binder manufacture in Aerospace. |

## Handling, control, and transport

| Content | System | Status | Unlock | Dependency, result, or use |
| --- | --- | --- | --- | --- |
| Belt Conveyor | Logistics | Proposed · Path | Programmable Lines | Workshop Shaft Assembly, Pressed Plate, and a belt surface. Carries bounded stacks between loaded positions, machines, and crates. |
| Buffer Crate | Logistics | Proposed · Path | Programmable Lines | Wood, iron, and plates. Stages small batches and exposes the free capacity needed to pause a line safely. |
| Filter Gate | Logistics | Proposed · Path | Programmable Lines | Pressed Plates and Basic Circuit. Routes items by exact match or an allowed tag with a visible fallback. |
| Data Cable | Computing | Proposed · Path | Programmable Lines | Insulated Cable and Copper Wire. Carries machine status and authorized commands separately from electricity. |
| Industrial Controller | Computing | Proposed · Path | Programmable Lines | Basic Circuits, steel, and Insulated Cable. Names workcells, schedules recipes, exposes stoppage causes, and records line trials. |
| Splitter and Smart Hopper | Logistics | Proposed · Technology unlock | Batch Routing | Filters, circuits, and Workshop parts. Meter and divide valid inputs among machines with available capacity. |
| Batch Counter | Computing | Proposed · Technology unlock | Batch Routing | Controller attachment built from a Basic Circuit. Applies target quantities to monitored buffers. |
| Stock Terminal, Storage Drive, and Status Display | Computing | Proposed · Technology unlock | Stock Control | Basic Circuits, steel, and data connections. Add limited digital inventory and a display that reads loaded stock and line status. |
| Access Panel | Computing | Proposed · Technology unlock | Stock Control | Steel and Basic Circuit. Exposes role choices for a shared door, port, or line controller. |
| Workcell Arm and Dock Pedestal | Robotics | Proposed · Technology unlock | Workcell Handling | Linear Actuator, Steel Frame, Basic Circuit, and configured inventory faces. Transfers only within the declared work envelope and idles between authorized jobs. |
| Cargo Cart and Loading Bay | Vehicles | Proposed · Technology unlock | Local Freight | Steel Frame, Workshop Shaft Assembly, inventory, and a valid loading area. Shunt bulk goods by hand or hitch the cart to an existing Powered Cart. Load through reserved, authorized bay slots. |

[Catalog index](../CONTENT_CATALOG.md) · [Mechanized progression](../ages/03-mechanized.md)
