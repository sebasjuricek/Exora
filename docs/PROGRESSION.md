# Exora progression

Find a machine by name or jump to its phase. An **Age** is an era, a **Phase** groups related technologies, and a **Stage** describes a useful capability. A request can cover just one **technology or feature**. Stages can overlap. Materials, recipes, tooling and available power determine access. No unlock flags or prescribed development order.

| Age | Phase or specification |
| --- | --- |
| [I · Workshop](#age-i--workshop) | [A · Traditional Manufacturing](#i-a--traditional-manufacturing) |
| [II · Electrical](#age-ii--electrical) | [A · Fundamentals](#ii-a--fundamentals-of-electricity) · [B · Manufacturing](#ii-b--electrical-manufacturing-and-components) · [C · Storage and infrastructure](#ii-c--energy-storage-and-electrical-infrastructure) · [D · Steam and ores](#ii-d--steam-power-and-resource-processing) · [E · Equipment](#ii-e--engineer-equipment) · [F · Utilities and construction](#ii-f--electrical-utilities-and-construction) |
| [III · Mechanized](#age-iii--mechanized) | [A · Foundry](#iii-a--materials-and-foundry) · [B · Factory Networks](#iii-b--factory-networks) · [C · Petroleum and power](#iii-c--petroleum-and-industrial-power) · [D · Roads](#iii-d--road-mobility) · [E · Field systems](#iii-e--field-systems) |
| [IV–VIII](#ages-iv-to-viii) | [Aerospace](AEROSPACE.md) · [Atomic](ATOMIC.md) · [Fusion](FUSION.md) · [Orbital and Planetary](ORBITAL_AND_PLANETARY.md) · [Cosmic Engineering](COSMIC_ENGINEERING.md) |

**Age → Phase → Stage → Technology / Feature.** The age structure is established design. Status refers to the feature, separately from its [scope](SCOPE.md) and [overhaul schedule](ROADMAP.md). A phase label applies to its stages unless a stage says otherwise.

- **Implemented** means supported by current registration, code, data and relevant tests. It does not certify every operating condition or a release.
- **Planned** identifies an accepted capability awaiting implementation.
- **Proposed** describes a candidate mechanic, cost or design detail.
- **Unresolved** marks a choice awaiting evidence or owner direction.

For an implemented stage, follow the phase links for shared registrations and tests, then its specific links. Use the [catalog](CATALOG.md) for a product name.

[First builds](MECHANIZED.md#first-builds) · [Feature scope](SCOPE.md) · [Trace a feature through the code](ARCHITECTURE.md#find-a-feature) · [Art, motion, sound and controls](ART_AND_UX.md) · [Focused checks](../CONTRIBUTING.md)

## Age I — Workshop

*Traditional Crafting and Mechanical Manufacturing.* Turn vanilla stock into reusable parts without FE or storage. Keep this small shop useful for repairs even after electrification. [Workshop operation and captures](WORKSHOP.md) · [Crafts](WORKSHOP.md#balance)

### I-A — Traditional Manufacturing

**Implemented** · Traditional Manufacturing, Mechanical Engineering. [Registration](../src/main/java/exora/industry/WorkshopMachines.java) · [Hand tools](../src/main/java/exora/equipment/WorkshopEquipment.java) · [Parts](../src/main/java/exora/materials/WorkshopMaterials.java) · [Art and audio master](../art/workshop/generate.py)

#### I-A1 — Basic Metalworking

Use a Workshop Hammer to prepare iron or copper Metal Blanks in the grid or on the frame. Budget one durability use per ingot and replace spent tools. [WorkshopHammerItem](../src/main/java/exora/equipment/WorkshopHammerItem.java) · [FrameForming](../src/main/java/exora/industry/FrameForming.java) · [WorkshopCraftingTest](../src/gameTest/java/exora/equipment/WorkshopCraftingTest.java)

#### I-A2 — Mechanical Forming

Fit the Hand Crank to the Mechanical Press. Tap for one stroke or hold for one plate, then release. Preserve queued inputs, the reserved blank and finished output separately on interruption. Check ram motion, sound, the tray and starter-only recovery together. [Pressing recipes](../src/main/resources/data/exora/recipe/pressing) · [MechanicalPressEntity](../src/main/java/exora/industry/MechanicalPressEntity.java) · [PressActions](../src/main/java/exora/industry/PressActions.java) · [PressSave](../src/main/java/exora/industry/PressSave.java) · [WorkshopPressTest](../src/gameTest/java/exora/industry/WorkshopPressTest.java)

#### I-A3 — Mechanical Components

Iron Pressed Plate and Copper Pressed Plate feed both branches. Make the [Workshop Shaft Assembly](../src/main/resources/data/exora/recipe/workshop_shaft_assembly.json) from iron or hammer copper plate into [manual Copper Wire](../src/main/resources/data/exora/recipe/copper_wire.json). [WorkshopRouteTest](../src/gameTest/java/exora/industry/WorkshopRouteTest.java)

#### I-A4 — Workshop Production and Preparation

Stage blanks above and collect plates below with hoppers. Repeated manual production supplies the first Dynamo or Coal Generator and Electric Press. Compare the [16-plate runs](WORKSHOP.md#balance) before changing throughput. Keep the grid fallback and avoid extra stations. Use powered production to save work without disabling manual forming. [MechanicalPressMenu](../src/main/java/exora/industry/MechanicalPressMenu.java) · [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java)

## Age II — Electrical

*Electricity, Manufacturing, and Applied Engineering.* Spend FE to replace repeated work, power a small shop and take equipment into the field. [Electrical operations and service](ELECTRICAL.md). The overhaul covers A and B. C–F retain earlier functionality, with II-C4, II-F3 and II-F4 still planned.

### II-A — Fundamentals of Electricity

**Implemented** · A1–A5 · Electrical Engineering. [First circuit and powered feed](ELECTRICAL.md). Test a hand-powered pair before adding a cable run or a battery. [ElectricalMaterials](../src/main/java/exora/materials/ElectricalMaterials.java) · [ElectricalBlocks](../src/main/java/exora/energy/ElectricalBlocks.java) · [ElectricalMachines](../src/main/java/exora/industry/ElectricalMachines.java) · [FirstLocalCircuitTest](../src/gameTest/java/exora/industry/FirstLocalCircuitTest.java)

#### II-A1 — Electrical Materials

Wrap Workshop Copper Wire with paper and string for [Insulated Cable](../src/main/resources/data/exora/recipe/insulated_cable.json). Add a brick-derived [Ceramic Insulator](../src/main/resources/data/exora/recipe/ceramic_insulator.json) and iron nugget for [Local Cable](../src/main/resources/data/exora/recipe/local_cable.json). Preserve the pre-mill route.

#### II-A2 — Manual Electrical Generation

Fit a Hand Crank to the Dynamo's front socket. Manual FE leaves at the rear. Keep the socket usable for steam drive. [CrankReceiver](../src/main/java/exora/energy/CrankReceiver.java) · [DynamoEntity](../src/main/java/exora/energy/DynamoEntity.java)

#### II-A3 — Basic Distribution

Align rear ports directly or connect local conductors. Check orientation and shared transfer limits with multiple consumers. [LocalCableBlock](../src/main/java/exora/energy/LocalCableBlock.java) · [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) · [ExternalPowerTest](../src/gameTest/java/exora/energy/ExternalPowerTest.java)

#### II-A4 — Electric Manufacturing

The Electric Press powers plate production from Metal Blanks or matching ingots. Cut and reconnect supply mid-job, then recover reserved stock on break. [ElectricPressEntity](../src/main/java/exora/industry/ElectricPressEntity.java) · [ElectricPressRecipe](../src/main/java/exora/industry/ElectricPressRecipe.java) · [Installed recipes](../src/main/resources/data/exora/recipe/electric_pressing)

#### II-A5 — Powered Feed

One [iron](../src/main/resources/data/exora/recipe/electric_pressing/iron_plate_from_ingot.json) or [copper](../src/main/resources/data/exora/recipe/electric_pressing/copper_plate_from_ingot.json) ingot makes one plate at the blank recipe’s FE cost. Direct feed saves one hammer use per plate. The Mechanical Press still makes the starting plates. [Measured comparison](ELECTRICAL.md#powered-feed) · [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java)

### II-B — Electrical Manufacturing and Components

**Implemented** · B1–B5 · Electrical Engineering and Electronics. [First circuit board, operating limits and captures](ELECTRICAL.md#phase-b--manufacturing-and-components) · [ProductionMachines](../src/main/java/exora/industry/ProductionMachines.java) · [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java)

#### II-B1 — Combustion Generation

A Coal Generator starts directly from Workshop parts and a furnace. Supply coal or charcoal above. A full 400-tick burn supplies 9,600 FE and leaves one Ash below. [CoalGeneratorEntity](../src/main/java/exora/energy/CoalGeneratorEntity.java)

#### II-B2 — Electrical Instrumentation

Put a Power Meter in line to see actual FE/t. Read load against the lower adjacent rating. Opposing flows share capacity. [PowerMeterEntity](../src/main/java/exora/energy/PowerMeterEntity.java) · [RouteLoadTest](../src/gameTest/java/exora/energy/RouteLoadTest.java)

#### II-B3 — Industrial Forming

Press [Formed Cases](../src/main/resources/data/exora/recipe/electric_pressing/formed_case.json) and [Contact Strips](../src/main/resources/data/exora/recipe/electric_pressing/contact_strip.json). A strip lets you build the workbench before making an [Electrical Contact](../src/main/resources/data/exora/recipe/electronics_assembly/electrical_contact.json) there.

#### II-B4 — Powered Processing

Draw six wire per plate, run smelting recipes at 800 FE per item and use Reinforced Cable for 128 FE/t sections. [ProductionEntity](../src/main/java/exora/industry/ProductionEntity.java) · [Wire drawing](../src/main/resources/data/exora/recipe/wire_drawing) · [Reinforced Cable](../src/main/resources/data/exora/recipe/reinforced_cable.json)

#### II-B5 — Electronics Manufacturing

The [Electronics Workbench](../src/main/resources/data/exora/recipe/electronics_workbench.json) assembles the Basic Circuit, Capacitor, Control Relay and Wound Coil. Finish the [Electric Motor](../src/main/resources/data/exora/recipe/electric_motor.json) in the grid. [Bench recipes](../src/main/resources/data/exora/recipe/electronics_assembly) · [ProductionRecipe](../src/main/java/exora/industry/ProductionRecipe.java)

### II-C — Energy Storage and Electrical Infrastructure

**Implemented** · C1–C3 · Electrical Engineering, Industrial Automation. Buffer variable supply and service a branch without shutting down the shop. [UtilityBlocks](../src/main/java/exora/energy/UtilityBlocks.java) · [ElectricalEquipment](../src/main/java/exora/equipment/ElectricalEquipment.java) · [LocalUtilityTest](../src/gameTest/java/exora/energy/LocalUtilityTest.java) · [InfrastructureTest](../src/gameTest/java/exora/energy/InfrastructureTest.java)

#### II-C1 — Energy Storage

Build a Battery Cell, Portable Battery and Battery Bank for Level I storage. Check reserves and charge components across reload. [BatteryBankEntity](../src/main/java/exora/energy/BatteryBankEntity.java) · [ItemCharge](../src/main/java/exora/equipment/ItemCharge.java)

#### II-C2 — Charging and Service

Use the Charging Dock for charging and discharging compatible portable stock. Test each direction and worn equipment capacity. [ChargingDockEntity](../src/main/java/exora/energy/ChargingDockEntity.java) · [Field service](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_field_service.json)

#### II-C3 — Circuit Protection

Protect a branch with a Fuse Box and Fuse Cartridge. Isolate it with a Disconnect Switch before servicing. Check overload and reconnection. [FuseBoxEntity](../src/main/java/exora/energy/FuseBoxEntity.java) · [UtilityBlock](../src/main/java/exora/energy/UtilityBlock.java)

#### II-C4 — Local Logistics

**Planned.** A local stock reader should show chest contents. Filtered transfer clips and insulated item links should route stock between nearby chests. Test reserves, full destination, competing extraction and a cut line. Keep chests usable without power. [Short-range design](FACTORY.md#what-a-player-builds) · [Pre-steel parts](MECHANIZED.md#first-builds). No factory controller required.

### II-D — Steam Power and Resource Processing

**Implemented** · Steam Power, Mechanical Engineering. Keep steam competitive as a sustained power source. [Plant layout and rates](ELECTRICAL.md#phase-d-steam-drive-and-ore-production) · [SteamWorks](../src/main/java/exora/energy/SteamWorks.java) · [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java)

#### II-D1 — Water Handling

Supply FE to the Electric Pump over a water source. Run Water Pipe from its top to the boiler's rear. A bucket can start the plant. [ElectricPumpEntity](../src/main/java/exora/energy/ElectricPumpEntity.java) · [MachineTank](../src/main/java/exora/energy/MachineTank.java)

#### II-D2 — Steam Generation

Feed the Steam Boiler coal or charcoal from the front, supply water from D1 and send steam upward to D3. Stop the engine, restore flow and verify remaining burn after reload with `boilerStopsFuelAtBackpressureAndRemembersHeat` in [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java). Check water starvation and redstone pause as well.

- [BoilerEntity](../src/main/java/exora/energy/BoilerEntity.java) owns conversion and saved heat. [SteamMachineEntity](../src/main/java/exora/energy/SteamMachineEntity.java) supplies shared machine behavior. [Craft](../src/main/resources/data/exora/recipe/steam_boiler.json) · [Block states](../src/main/resources/assets/exora/blockstates/steam_boiler.json) · [Model](../src/main/resources/assets/exora/models/block/steam_boiler.json) · [SteamScreen](../src/main/java/exora/energy/client/SteamScreen.java)
- Keep the fuel, tank and vent readings consistent with [JEI](../src/main/java/exora/compat/jei/ThermalRecipeCategory.java) and the [water and venting guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_water_and_venting.json).

#### II-D3 — Mechanical Power Conversion

Face the Steam Engine's shaft into the Dynamo socket. Check partial FE acceptance against steam consumed. [SteamEngineEntity](../src/main/java/exora/energy/SteamEngineEntity.java) · [DynamoEntity](../src/main/java/exora/energy/DynamoEntity.java)

#### II-D4 — Steam Distribution and Safety

Keep Steam Pipe separate from water. Verify shared flow, backpressure and Relief Valve operation on a blocked branch and a split run. [FluidPipeBlock](../src/main/java/exora/energy/FluidPipeBlock.java) · [FluidRoutes](../src/main/java/exora/energy/FluidRoutes.java)

#### II-D5 — Ore Processing

Power the Ore Crusher to double raw copper or iron into crushed ore. Smelt it and recover Tailings for F2. Block each tray in turn. [OreMaterials](../src/main/java/exora/materials/OreMaterials.java) · [ProductionEntity](../src/main/java/exora/industry/ProductionEntity.java) · [Crushing](../src/main/resources/data/exora/recipe/crushing) · [Smelting](../src/main/resources/data/exora/recipe/smelting)

### II-E — Engineer Equipment

**Implemented** · Electrical Engineering, Applied Science. Press heads and panels, assemble a drive, then fit the piece in the grid. Keep the [equipment inventory and recipes](ELECTRICAL.md#engineers-equipment). [EngineerEquipment](../src/main/java/exora/equipment/EngineerEquipment.java) · [EngineerEquipmentTest](../src/gameTest/java/exora/equipment/EngineerEquipmentTest.java)

#### II-E1 — Powered Tools

Engineer pickaxe, axe, shovel, hoe and sword use charge for powered performance. Check depleted behavior and action costs across use and break events. [EngineerTool](../src/main/java/exora/equipment/EngineerTool.java) · [Equipment hooks](../src/main/java/exora/equipment/mixin)

#### II-E2 — Protective Equipment

Helmet, chestplate, leggings and boots provide charge-dependent protection. Verify mixed and depleted pieces independently. [EngineerArmor](../src/main/java/exora/equipment/EngineerArmor.java) · [Panel](../src/main/resources/data/exora/recipe/electric_pressing/engineer_armor_panel.json)

#### II-E3 — Maintenance

Recharge at the Dock. Track service wear separately from remaining charge. Preserve the original stack, name and enchantments through Mending repair and [bench overhaul](../src/main/resources/data/exora/recipe/electronics_assembly/equipment_service.json). Test blocked output and reload with [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java).

#### II-E4 — Field Surveying

Use an empty cell to craft the [Geological Scanner](../src/main/resources/data/exora/recipe/geological_scanner.json). Charge, locate a site, pin and stake it. Bring a hammer and sample canister for manual Bauxite samples. The same survey kit supports III-C1. Expedition profiles remain planned. [SurveyKit](../src/main/java/exora/equipment/SurveyKit.java) · [ScannerItem](../src/main/java/exora/equipment/ScannerItem.java) · [Reserves](../src/main/java/exora/worlds/Reserves.java) · [SurveyTest](../src/gameTest/java/exora/equipment/SurveyTest.java) · [Guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/field_survey.json)

### II-F — Electrical Utilities and Construction

**Implemented** · F1–F2 · Electrical Engineering, Industrial Automation. Make plant state readable and reuse byproducts. [Utilities](ELECTRICAL.md#phase-f-workshop-utilities) · [StatusIndicatorAndConstructionTest](../src/gameTest/java/exora/energy/StatusIndicatorAndConstructionTest.java)

#### II-F1 — Fluid and Status Utilities

Buffer the boiler inlet with the Water Storage Tank. Place an Electrical Status Indicator to read local equipment. [WaterStorageTankEntity](../src/main/java/exora/energy/WaterStorageTankEntity.java) · [WaterStorageTankTest](../src/gameTest/java/exora/energy/WaterStorageTankTest.java) · [StatusIndicatorBlock](../src/main/java/exora/energy/StatusIndicatorBlock.java)

#### II-F2 — Industrial Building Materials

Use Ash and Tailings aggregates alongside Workshop stock for industrial construction. Keep Iron Casing, Copper Panel, Metal Grating and Industrial Flooring accessible. [IndustrialBlocks](../src/main/java/exora/materials/IndustrialBlocks.java) · [Building guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_industrial_construction.json)

#### II-F3 — Construction Guidance

**Planned.** Share [multiblock construction plans](CONSTRUCTION.md) across free holographic previews, material bills, layer navigation and manual diagnosis. Existing [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java) checks and book diagrams cover specific builds. Test rotations, both slag variants, unloaded cells and construction without any guide.

#### II-F4 — Assisted Construction

**Planned.** A rechargeable Level I Construction Setter assists placement and alignment. Keep its [first build](MECHANIZED.md#first-builds) free of steel. Verify interruption, denied placement and retry against actual item and charge debits. **Unresolved** — cost and pace after comparing manual builds. The first Industrial Furnace must always be buildable by hand.

## Age III — Mechanized

*Metallurgy, factory computing, petroleum, transport and elective defense.* Build a steel shop, automate repeated work or take its products straight to an oil field.

[Phase boundaries](MECHANIZED.md#phase-boundaries) · [First builds](MECHANIZED.md#first-builds). Existing steel and oil installations can operate without a network.

### III-A — Materials and Foundry

**Implemented** · Metallurgy, Mechanical Engineering. [Build a steel shop](MECHANIZED.md#a--materials-and-foundry) · [Machine orders](MECHANIZED.md#machine-orders) · [FoundryMachines](../src/main/java/exora/industry/FoundryMachines.java) · [FoundryCraftingTest](../src/gameTest/java/exora/industry/FoundryCraftingTest.java) · [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) · [Models and animation](../art/foundry)

#### III-A1 — Industrial Materials and Metallurgy

Hand-build the Industrial Furnace with Refractory Casing, Furnace Controller, Fuel Hatch and Item Port. Check facing and overlap from the aisle before connecting power. [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java) · [FurnacePort](../src/main/java/exora/industry/FurnacePort.java)

#### III-A2 — Industrial Foundry

Process iron with both coal inputs and earlier FE. A second port allows optional slag recovery. Check heat interruption, backpressure and dismantling. [Steel recipe](../src/main/resources/data/exora/recipe/steelmaking/steel_ingot.json) · [FoundryEntity](../src/main/java/exora/industry/FoundryEntity.java) · [FoundryRecipe](../src/main/java/exora/industry/FoundryRecipe.java)

#### III-A3 — Precision Machining

Turn steel into Steel Rod and Driven Axle stock on the Power Lathe. Check spindle motion with the native and optional renderers. [Turning](../src/main/resources/data/exora/recipe/turning) · [FoundryRenderer](../src/main/java/exora/industry/client/FoundryRenderer.java) · [GeckoLathe](../src/main/java/exora/industry/client/GeckoLathe.java)

#### III-A4 — Industrial Assembly

Use the Assembly Bench for Steel Frame, Linear Actuator, Control Assembly and Drivetrain Assembly orders. Preserve selected recipe identity and paid work through reload. [Recipes](../src/main/resources/data/exora/recipe/mechanized_assembly) · [AssemblyMenu](../src/main/java/exora/industry/AssemblyMenu.java) · [AssemblyView](../src/main/java/exora/industry/AssemblyView.java) · [AssemblySave](../src/main/java/exora/industry/AssemblySave.java) · [AssemblyContractTest](../src/gameTest/java/exora/industry/AssemblyContractTest.java)

#### III-A5 — Mechanical Handling and Factory Preparation

Move visible items by Belt Conveyor through a Filter Gate to a Buffer Crate. Use the Industrial Controller for local hold. Keep hand feeding and independent operation. [Handling](../src/main/java/exora/logistics/Handling.java) · [ConveyorEntity](../src/main/java/exora/logistics/ConveyorEntity.java) · [BufferCrateEntity](../src/main/java/exora/logistics/BufferCrateEntity.java) · [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java)

### III-B — Factory Networks

Stationary industrial computing. [First desk and operating limits](FACTORY.md) · [Server transactions](../src/main/java/exora/computing) · [FactoryTest](../src/gameTest/java/exora/computing/FactoryTest.java). All installed stages run on steel shop parts and Level I power.

#### III-B1 — Network Foundations

**Implemented** · Place one [Factory Desk](../src/main/resources/data/exora/recipe/mechanized_assembly/factory_desk.json) beside a single chest. Supply FE, search, take an exact stack, craft with it and store leftovers. Check offline chest use.

#### III-B2 — Unified Network Storage

**Implemented** · Connect barrels, Buffer Crates and fixed digital Folio Racks using Data Cable. Split the line and reconnect. Verify counts and components across save. **Planned** · Removable folios.

#### III-B3 — Crafting and Inventory Management

**Implemented** · Name, ID and tag search, sorting, session pins, a shared-stock view and a personal 3×3 grid. Test remainders and competing takes. **Planned** · Craftable filters and stock rules.

#### III-B4 — Automated Manufacturing

**Implemented** · Set a machine recipe, preview parts and FE, stage batches, power the machine and collect real results. Test stale recipes, incomplete power and full trays. **Planned** · Chained requests and automatic delivery.

#### III-B5 — Advanced Factory Logistics

**Implemented** · Multiple powered desks and processing endpoints, physical reserves, local routing via crates and belts. **Planned** · Priorities, filtered ports and demand scheduling. Prove bounded throughput and reconnect before scaling.

#### III-B6 — Factory Control and Industrial Computing

**Implemented** · Inspect stores, machine state, shortages, energy and handled count. Owners may enable team access. **Planned** · Profiles, role delegation, queue history and power forecasts. Test revocation during an order.

### III-C — Petroleum and Industrial Power

**Implemented** · Petrochemical Engineering, Electrical Engineering. Preserve [typed fluids, fuel grades and bills](PETROLEUM.md#fabrication-stock) and the [six projects and startup constraints](PETROLEUM.md#commissioning). [Desk supply and monitoring](PETROLEUM.md#desk-service) are optional. [Industrial inspection](ROBOTICS.md) is planned. Trace devices through [FieldWorks](../src/main/java/exora/industry/FieldWorks.java), shapes through [FieldPlan](../src/main/java/exora/industry/FieldPlan.java), state through [FieldUnit](../src/main/java/exora/industry/FieldUnit.java) and [FieldSave](../src/main/java/exora/industry/FieldSave.java), and grades through [Petroleum](../src/main/java/exora/materials/Petroleum.java). [Asset masters](../art/petroleum) · [Finite supply checks](../tools/check_petroleum.py)

#### III-C1 — First Oil

Use the [II-E4 Survey Kit](#ii-e4--field-surveying), manually staged steel assemblies and earlier FE. Run the [Pumpjack](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json) and charcoal-heated Field Still before fueling a Field Engine. Carry the first batch in a Service Can or fit Storage Tank and typed Line Pipe. No petroleum parts, robots or digital storage required. [Field setup](PETROLEUM.md#c1--first-oil) · [StillRecipe](../src/main/java/exora/industry/StillRecipe.java) · [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java)

#### III-C2 — Gathering Lines

Feed Still Bottoms to the Grease Mill. Use grease for Journal Bearings and Bitumen for Asphalt. Add transfer lines, valves, metering and pumping to gather multiple sites. [Layout](PETROLEUM.md#c2--gathering-lines) · [Orders](../src/main/resources/data/exora/recipe/grease_mill) · [Gathering](../src/main/java/exora/industry/Gathering.java) · [GatheringTest](../src/gameTest/java/exora/industry/GatheringTest.java)

#### III-C3 — Gas House

Run the Separator and Gas Dresser for gas and condensate. Reserve heat before running a Gas Engine. Blend condensate with Field Oil in the Blend Drum. Make Polymer and Synthetic Rubber in the Materials Processor before tower seals. Header Pipe and Storage Silo handle larger flows. [Gas plant](PETROLEUM.md#c3--gas-house) · [Orders](../src/main/resources/data/exora/recipe/gas_house) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [GasHouseTest](../src/gameTest/java/exora/industry/GasHouseTest.java)

#### III-C4 — Tower Yard

Build the [Fractionating Tower](PETROLEUM.md#build-a-working-column) with Tray Bundles, sealed fittings and heat. Split Settled Oil into Naphtha, Field Oil and Still Bottoms. Clear all three outlets. Blend Motor Fuel for the Fuel Service Port or Motor Generator, or divert the light cut to materials. Earlier power can start the tower.

- [Controller craft](../src/main/resources/data/exora/recipe/mechanized_assembly/fractionating_tower.json) · [Cuts, blends and liner](../src/main/resources/data/exora/recipe/tower_yard) · [GasRecipe](../src/main/java/exora/industry/GasRecipe.java) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [FuelService](../src/main/java/exora/industry/FuelService.java). Check the [industrial feeder](PETROLEUM.md#commission-an-industrial-feeder), Industrial Trunk, Industrial Meter, Feeder Breaker and Level II batteries via [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) and [FieldPower](../src/main/java/exora/energy/FieldPower.java).
- Match the D outlet to [FieldScreen](../src/main/java/exora/industry/client/FieldScreen.java), [FieldRenderer](../src/main/java/exora/industry/client/FieldRenderer.java), [models](../src/main/resources/assets/exora/models/block/field), [master](../art/petroleum/tower_yard.py), [guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/tower_yard.json) and [FieldCategory](../src/main/java/exora/compat/jei/FieldCategory.java). Exercise rotations, obstructed descent, depot and cancellation in [TowerYardTest](../src/gameTest/java/exora/industry/TowerYardTest.java), power budgets in [IndustrialPowerTest](../src/gameTest/java/exora/energy/IndustrialPowerTest.java) and codec rejection in [GasContractTest](../src/gameTest/java/exora/industry/GasContractTest.java).

#### III-C5 — Conversion Works

Use liners before the Compression Block and Residue Converter. Convert residue to alternative products including Carbon Inserts. Fit a Bulk Head to blend Station Oil. Use the Load Governor to pair the Station Diesel with a Gas Engine. [Conversion and dispatch](PETROLEUM.md#c5--conversion-works) · [Orders](../src/main/resources/data/exora/recipe/conversion_works) · [LoadGovernor](../src/main/java/exora/industry/LoadGovernor.java) · [ConversionWorksTest](../src/gameTest/java/exora/industry/ConversionWorksTest.java)

#### III-C6 — Power District

Use Carbon Inserts for the Turbine Rotor. Run the Gas Turbine Hall on independent feeders with Reserve Relay automatic standby. Check load management, black start and blocked byproducts. [District operation](PETROLEUM.md#c6--power-district) · [DistrictTest](../src/gameTest/java/exora/industry/DistrictTest.java) · [DistrictDutyTest](../src/gameTest/java/exora/industry/DistrictDutyTest.java)

### III-D — Road Mobility

[Vehicle Works and driving](VEHICLES.md) · [Shared chassis](../src/main/java/exora/vehicles) · [Profiles](../src/main/resources/data/exora/vehicle) · [FleetTest](../src/gameTest/java/exora/vehicles/FleetTest.java). Only manufacturing, service stock and an open route are needed.

#### III-D1 — Vehicle Engineering

**Implemented** · Combine driven axles and bearings with rubber for Running Gear. Add steel, polymer and drivetrain parts for a Road Chassis.

#### III-D2 — Vehicle Manufacturing

**Implemented** · Select a design at Vehicle Works. Check the fitting, chassis, clear footprint and FE. A rejected deployment retains the bill.

#### III-D3 — Passenger Vehicles

**Implemented** · Fuel a Juniper Hatchback and drive it home. Try the Facet pickup on battery power. **Planned** · Passenger seating and broader body families.

#### III-D4 — Performance Vehicles

**Implemented** · Compare Kestrel RS acceleration and road clearance against Juniper on the same fuel. **Proposed** · Track variants and specialist electrics.

#### III-D5 — Commercial and Industrial Vehicles

**Implemented** · Haul freight in Relay Cabover or Facet. Compare loaded acceleration. **Planned** · Depot transfers, [mobile logistics and assisted building](ROBOTICS.md), with optional specialist machines.

#### III-D6 — Service and Infrastructure

**Implemented** · Park, unload, repaint, repair and recover via Vehicle Cradle. Redeploy and check fuel and damage. **Planned** · Direct service connections and garage bays.

### III-E — Field Systems

Elective on every route. [Equipment, policy and acceptance](FIELD_SYSTEMS.md) · [Access and targeting](../src/main/java/exora/security) · [OutpostTest](../src/gameTest/java/exora/security/OutpostTest.java). Industry has no command rights. Keep the civilian [Age IV supply trial](PETROLEUM.md#independent-age-iv-manifest) independent.

#### III-E1 — Fortification and Access Security

**Implemented** · Security Gate with private, team and operator access. Test automatic closure and unauthorized entry.

#### III-E2 — Surveillance, Detection, and Early Warning

**Implemented** · Watch Post and redstone alarm. Verify line of sight and exclusions. **Planned** · Camera networks.

#### III-E3 — Automated Defensive Platforms

**Implemented** · Pulse Sentry with owner arming, server policy and a redstone inhibit. Check that a disabled platform consumes nothing.

#### III-E4 — Conventional Ordnance and Missile Systems

**Implemented** · Pulse Tiles and a fictional line effect after two sightings. **Planned** · Signal missiles, interception and practice payloads.

#### III-E5 — Reconnaissance and Military Robotics

**Implemented** · Launch and recall the [Patrol Dock scout](../src/main/java/exora/robotics/Scout.java). Check charge, lost contact and one return.

#### III-E6 — Command, Control, and Defense Networking

**Implemented** · Command Post reads adjacent units and orders stand-down. **Planned** · Remote zones and tactical maps.

#### III-E7 — Ground Combat Equipment and Armored Warfare

**Implemented** · Build the armored Bastion on the [road chassis](VEHICLES.md). Test reduced wear and common recovery. **Planned** · Crew stations, handheld equipment and mounts.

#### III-E8 — Military Infrastructure and Field Operations

**Implemented** · Combine local gates, warning, command, patrol, resupply and vehicle service in a yard. **Planned** · Supervised training events and automated depot resupply.

## Ages IV to VIII

**Planned** · Each age retains its own projects and physical requirements. Detailed builds, ratings and recipes are **Proposed** unless adopted. Bauxite sampling and Aluminum Stock already work. The [independent supply trial](PETROLEUM.md#independent-age-iv-manifest) ends with materials, before aircraft or launch.

| Age and owner | Phases or projects | Physical dependency and first useful result |
| --- | --- | --- |
| [IV · Aerospace](AEROSPACE.md) | A Light fabrication and instruments · B Flight and survey · C Aviation collection and drones · D Lunar round trip | Earlier aluminum, polymer, rubber, fuel and feedstock support composites, sensing and a protected Moon return with Selenite. Reserve air and fuel before departure. |
| [V · Atomic](ATOMIC.md) | V-1 Calibration · V-2 Characterization · V-3 Field Ceramic · V-4 Shield suit · V-5 Cinder | Earlier power and optics support measurement and ceramics. Make first heat protection before obtaining Cinder Ferrite. The reactor is elective. |
| [VI · Fusion](FUSION.md) | VI-1 Field Coil · VI-2 Precision fabrication · VI-3 Reactor startup · VI-4 Useful power | Ferrite, ceramic and earlier power enable advanced coils, nanofabrication and a deep-range refit independent of Nacre. |
| [VII · Orbital and Planetary](ORBITAL_AND_PLANETARY.md) | VII-1 Deep routes · VII-2 Shelter · VII-3 Local industry · VII-4 Restock | Pack the first shelter and return reserves locally. Nacre Alloy enables the Prism fitting. Bring Prism Crystal home. |
| [VIII · Cosmic Engineering](COSMIC_ENGINEERING.md) | VIII-1 Stable Lattice · VIII-2 Phase Link · VIII-3 Stellar Supply · VIII-4 Nexus | Verify metered exchange and two autonomous facilities before phase travel and the Nexus. Preserve local operation on link loss. |

Roman-numbered projects retain their existing design identifiers where a finer phase or stage breakdown is unresolved. A flight trial, purchased vehicle, automated factory or military project never authorizes access.
