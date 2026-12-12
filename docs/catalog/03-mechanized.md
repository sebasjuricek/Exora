# Age III · Mechanized and Applied Technology inventory

Phase A is implemented. Later phases remain proposals. Local handling is available in A, while the Workcell Arm and networked controller features belong to D. This page records content and dependencies. Operating details and provisional acceptance are in the [age specification](../ages/03-mechanized.md).

| Phase | Equipment and results | Physical dependencies and use |
| --- | --- | --- |
| A · Materials and Foundry | Industrial Furnace | Furnace Controller, Fuel Hatch, Item Port and nine Refractory Casings. Replace the top casing above the port with another Item Port to recover slag. The first shop uses earlier parts only. |
| A · Materials and Foundry | Power Lathe | Two Steel Ingots, two Workshop Shaft Assemblies, Electric Motor, Basic Circuit, two Iron Pressed Plates and Insulated Cable. |
| A · Materials and Foundry | Assembly Bench | Two Steel Rods, crafting table, two Steel Ingots, Basic Circuit, two Iron Pressed Plates and Insulated Cable. |
| A · Local handling | Six Belt Conveyors | Three Metal Grating, two Steel Rods, Drivetrain Assembly and Steel Frame. Pull from behind and push forward. |
| A · Local handling | Two Filter Gates | Linear Actuator, Control Assembly and two Metal Grating. A matching sample goes right. |
| A · Local handling | Two Buffer Crates | Two chests around one Steel Frame. Optional Keep One protects part of each stack from automation. |
| A · Local handling | Industrial Controller | Control Assembly, two Insulated Cable, Control Relay and Iron Pressed Plate. Count batches and hold adjacent equipment. |
| B · Petroleum and Industrial Power | Geological Scanner, Sample Canister, Crude Oil, Pumpjack, rated tanks, pipes and pumps | Survey new or existing regions. Cap flow at each persistent reservoir, pumping station and shared line. The Pumpjack starts on existing FE and early steel. |
| B · Petroleum and Industrial Power | Petroleum Refinery, Motor Fuel, Industrial Gas, Petrochemical Feedstock, Bitumen, reusable canister and Fuel Service Port | Split crude in one repeatable in-game batch. Distinct ports support vehicle refueling, generation, materials, road surfacing and an Aerospace finisher. |
| B · Petroleum and Industrial Power | Materials Processor, Polymer, Synthetic Rubber, Bauxite and Aluminum | Convert refinery feedstock into durable electronics and chassis inputs. Bauxite is first useful for lightweight metal in IV; acquisition is possible in III. |
| B · Petroleum and Industrial Power | Works Generator, Industrial Trunk, Industrial Meter, Level II cells, packs, banks and charging interfaces | Build from steel and existing components. First large generator uses Motor Fuel or Industrial Gas. Keep existing generation for startup and auxiliary loads. |
| C · Road Mobility | Vehicle Works, Charge Bay, Loading Bay, Fuel Service Port | Create and service one recoverable hull from signed fitting data, stocked parts and clear space. Charge or refill in a matched port. |
| C · Road Mobility | Juniper Hatchback, Facet electric pickup, Relay Cabover; sports, luxury, SUVs and high-performance models; small work fleet | One system for body, drive and fittings. Match each model to a physical infrastructure or collectibility payoff. [Vehicle inventory](vehicle-families.md#mechanized-fleets) |
| D · Factory Networks and Robotics | Network Controller, Storage Drive, Storage Module, Data Cable, Access and Crafting Terminals, configurable interfaces | Powered connected storage with real capacity, search, crafting and a starter patterned processing batch. [Digital storage](../systems/digital-storage.md) |
| D · Factory Networks and Robotics | Workcell Arm, networked Industrial Controller | Reach awkward port arrangements and coordinate production over a data link. |
| D · Factory Networks and Robotics | Utility Robot, Robot Dock, Expedition Module, Farm Module | One reusable robot platform. Pay FE and reserve result space for a regional expedition, or plant and harvest a bounded loaded farm. |
| E · Field Systems | Scout Tank, range fixtures, compact handheld collection and game-only projectile and area effects | Reuse steel, motors and controls; operate under server policy using abstract stock. [Combat](../systems/combat.md) |

### Phase B design targets

[Construction quantities, startup and operating budgets](../PRE_PHASE_B_REVIEW.md#construction-and-first-fill) are proposals. Keep four independent outlet tanks. The first heater takes charcoal. A Materials Processor converts feedstock to insulation or seals and gives Bitumen a road outlet. The optional recovery outlet can pack Bitumen for later use. A [manual regional sample](../systems/resources.md#survey-and-throughput-targets) keeps Aluminum available on old terrain.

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

Two Furnace Slag, two gravel and one Iron Pressed Plate make four Industrial Flooring at a crafting table. Steel inputs use the common ingot and rod tags. Exora supplies both without another mod. [Recipe data](../../src/main/resources/data/exora/recipe) · [Operation and troubleshooting](../ages/03-mechanized.md#a--materials-and-foundry)

## Applied vehicles and worksites

An off-road build, recovery fitting or small tracked excavator supports a particular task. The second commercial truck earns its place by moving a distinctly larger or different load. Premium cars are collectible independent of industrial utility. An arm, farm module or expedition can be installed without a transport project. Decor, extensive rail and marine fleets, service-rover variants and generic construction catalogs are deferred to keep the core factories and vehicles polished. [Industrial products](industrial-products.md) · [Road Mobility](../ages/03-mechanized.md#c--road-mobility) · [Aerospace inventory](04-aerospace.md)
