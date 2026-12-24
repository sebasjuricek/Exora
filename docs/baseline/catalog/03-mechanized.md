# Age III · Mechanized and Applied Technology inventory

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

Phase A, [B1](../FIRST_OIL.md), [B2](../GATHERING_LINES.md) and [B3](../GAS_HOUSE.md) are implemented. [B4 Tower Yard](../TOWER_YARD.md) adds the tower, depot, Motor Generator and Level II distribution. [B5 Conversion Works](../CONVERSION_WORKS.md) adds residue conversion, Station Oil and matched dispatch. [B6 Power District](../POWER_DISTRICT.md) adds two independent feeders and automatic standby. Later phases remain proposals. Local handling is available in A, while the Workcell Arm and networked controller features belong to D. This page records content and dependencies. Operating details and provisional acceptance are in the [age specification](../ages/03-mechanized.md).

| Phase | Equipment and results | Physical dependencies and use |
| --- | --- | --- |
| A · Materials and Foundry | Industrial Furnace | Furnace Controller, Fuel Hatch, Item Port and nine Refractory Casings. Replace the top casing above the port with another Item Port to recover slag. The first shop uses earlier parts only. |
| A · Materials and Foundry | Power Lathe | Two Steel Ingots, two Workshop Shaft Assemblies, Electric Motor, Basic Circuit, two Iron Pressed Plates and Insulated Cable. |
| A · Materials and Foundry | Assembly Bench | Two Steel Rods, crafting table, two Steel Ingots, Basic Circuit, two Iron Pressed Plates and Insulated Cable. |
| A · Local handling | Six Belt Conveyors | Three Metal Grating, two Steel Rods, Drivetrain Assembly and Steel Frame. Pull from behind and push forward. |
| A · Local handling | Two Filter Gates | Linear Actuator, Control Assembly and two Metal Grating. A matching sample goes right. |
| A · Local handling | Two Buffer Crates | Two chests around one Steel Frame. Optional Keep One protects part of each stack from automation. |
| A · Local handling | Industrial Controller | Control Assembly, two Insulated Cable, Control Relay and Iron Pressed Plate. Count batches and hold adjacent equipment. |
| B1 · First oil | Survey kit, Bauxite and Aluminum Stock, Pumpjack, Field Still, Field Engine, Service Can, Storage Tank and Line Pipe | [Bills and plans](petroleum.md). Supply power from below, heat with charcoal and store each cut separately. |
| B2 · Gathering lines | Grease Mill, Journal Bearings, Bitumen, Asphalt and gathering fittings | [Mill orders, valves and powered transfer](../GATHERING_LINES.md) on the existing grid. |
| B3 · Gas House | Separator, Gas Dresser, Gas Engine, Blend Drum, Materials Processor, Header Pipe and Storage Silo | [Recover gas and condensate](../GAS_HOUSE.md). Make Polymer and Synthetic Rubber. |
| B4 · Tower Yard | Fractionating Tower, Tray Bundle, Motor Generator, Fuel Service Port, Industrial Trunk, Industrial Meter, Feeder Breaker, Level II Battery Cell, Portable Battery, Battery Bank and Charging Dock | [Seal the tower](../TOWER_YARD.md), blend Motor Fuel or bulk Feedstock, make liners and supply Level II equipment. |
| B5 · Conversion Works | Compression Block, Residue Converter, Bulk Head, Station Oil, Station Diesel, Carbon Insert and Load Governor | [Choose a product route](../CONVERSION_WORKS.md) and match engine draws. |
| B6 · Power District | Gas Turbine Hall, Turbine Rotor and Reserve Relay | [Meter two feeders](../POWER_DISTRICT.md) and restore production on earlier power. |
| C · Road Mobility | Vehicle Works, Charge Bay, Loading Bay, Fuel Service Port | Create and service one recoverable hull from signed fitting data, stocked parts and clear space. Charge or refill in a matched port. |
| C · Road Mobility | Juniper Hatchback, Facet electric pickup, Relay Cabover; sports, luxury, SUVs and high-performance models; small work fleet | One system for body, drive and fittings. Match each model to a physical infrastructure or collectibility payoff. [Vehicle inventory](vehicle-families.md#mechanized-fleets) |
| D · Factory Networks and Robotics | Network Controller, Storage Drive, Storage Module, Data Cable, Access and Crafting Terminals, configurable interfaces | Powered connected storage with real capacity, search, crafting and a starter patterned processing batch. [Digital storage](../systems/digital-storage.md) |
| D · Factory Networks and Robotics | Workcell Arm, networked Industrial Controller | Reach awkward port arrangements and coordinate production over a data link. |
| D · Factory Networks and Robotics | Utility Robot, Robot Dock, Expedition Module, Farm Module | One reusable robot platform. Pay FE and reserve result space for a regional expedition, or plant and harvest a bounded loaded farm. |
| E · Field Systems | Scout Tank, range fixtures, compact handheld collection and game-only projectile and area effects | Reuse steel, motors and controls; operate under server policy using abstract stock. [Combat](../systems/combat.md) |

### Phase B design targets

[Complete works inventory and structure plans](petroleum.md) · [Process orders](../systems/fuel.md#order-sheet) · [Startup and industrial power](../systems/energy.md#petroleum-power-budgets). A [manual regional sample](../systems/resources.md#survey-and-throughput-targets) keeps Aluminum available on old terrain.

## Machine orders

| Station | Load in tray order | Products | FE per batch | Seconds at full rate |
| --- | --- | --- | ---: | ---: |
| Industrial Furnace | 4 iron ingots, 1 coal or charcoal, 1 coal or charcoal for heat | 4 Steel Ingots and 1 Furnace Slag with recovery | 4,800 | 10 |
| Power Lathe | 1 Steel Ingot | 2 Steel Rods | 1,920 | 2 |
| Power Lathe | 1 Steel Ingot, 1 Workshop Shaft Assembly | 1 Driven Axle | 2,880 | 3 |
| Assembly Bench | 4 Steel Rods, 2 Iron Pressed Plates | 1 Steel Frame | 2,880 | 3 |
| Assembly Bench | 1 Steel Rod, 1 Workshop Shaft Assembly, 1 Iron Pressed Plate, 2 Copper Wire | 1 Linear Actuator | 3,840 | 4 |
| Assembly Bench | 1 Basic Circuit, 1 Control Relay, 2 Copper Wire, 1 Steel Ingot | 1 Control Assembly | 2,880 | 3 |
| Assembly Bench | 1 Driven Axle, 1 Electric Motor, 1 Wound Coil, 1 Steel Rod | 1 Drivetrain Assembly | 4,800 | 5 |

Two Furnace Slag, two gravel and one Iron Pressed Plate make four Industrial Flooring at a crafting table. Steel inputs use the common ingot and rod tags. Exora supplies both without another mod. [Recipe data](../../../src/main/resources/data/exora/recipe) · [Operation and troubleshooting](../ages/03-mechanized.md#a--materials-and-foundry)

## Applied vehicles and worksites

An off-road build, recovery fitting or small tracked excavator supports a particular task. The second commercial truck earns its place by moving a distinctly larger or different load. Premium cars are collectible independent of industrial utility. An arm, farm module or expedition can be installed without a transport project. Beyond the [optional petroleum building set](petroleum.md#optional-building-set), extensive rail and marine fleets, service-rover variants and generic construction catalogs are deferred to keep the core factories and vehicles polished. [Industrial products](industrial-products.md) · [Road Mobility](../ages/03-mechanized.md#c--road-mobility) · [Aerospace inventory](04-aerospace.md)
