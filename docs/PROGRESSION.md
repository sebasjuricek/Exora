# Exora progression

Find a machine by name or jump to its phase. An **Age** is an era, a **Phase** groups related technologies, and a **Stage** describes a useful capability. A request can cover just one **technology or feature**. Stages can overlap. Materials, recipes, tooling and available power determine access. No unlock flags or prescribed development order.

| Age | Phase or specification |
| --- | --- |
| [I · Workshop](#age-i--workshop) | [A · Traditional Manufacturing](#i-a--traditional-manufacturing) |
| [II · Electrical](#age-ii--electrical) | [A · Fundamentals](#ii-a--fundamentals-of-electricity) · [B · Manufacturing](#ii-b--electrical-manufacturing-and-components) · [C · Storage and infrastructure](#ii-c--energy-storage-and-electrical-infrastructure) · [D · Steam and ores](#ii-d--steam-power-and-resource-processing) · [E · Equipment](#ii-e--engineer-equipment) · [F · Utilities and construction](#ii-f--electrical-utilities-and-construction) |
| [III · Mechanized](#age-iii--mechanized) | [A · Foundry](#iii-a--materials-and-foundry) · [B · Factory and robotics](#iii-b--factory-networks-and-robotics) · [C · Petroleum and power](#iii-c--petroleum-and-industrial-power) · [D · Roads](#iii-d--road-mobility) · [E · Field systems](#iii-e--field-systems) |
| [IV–VIII](#ages-iv-to-viii) | [Aerospace](baseline/ages/04-aerospace.md) · [Atomic](baseline/ages/05-atomic.md) · [Fusion](baseline/ages/06-fusion.md) · [Orbital and Planetary](baseline/ages/07-orbital-and-planetary.md) · [Cosmic Engineering](baseline/ages/08-cosmic-engineering.md) |

**Read status separately from scope.** The agreed hierarchy and retained direction are **Established Design**. **Implemented** marks **Implemented Behavior** supported by source, data or tests. **Planned** marks a design target with no working feature yet. **Proposed Design** covers candidate solutions or tuning. **Needs Revision** flags a known gap. An **Open Decision** belongs to the owner. Read each phase status as the default for its stages. Individual stages flag exceptions.

[Physical dependencies and first builds](ROUTE.md) · [Feature scope](SCOPE.md) · [Trace a feature through the code](ARCHITECTURE.md#find-a-feature) · [Art, motion, sound and controls](ART_AND_UX.md) · [Focused checks](../CONTRIBUTING.md)

## Age I — Workshop

*Traditional Crafting and Mechanical Manufacturing.* Turn vanilla stock into reusable parts without FE or storage. Keep this small shop useful for repairs even after electrification. [Workshop operation and captures](WORKSHOP.md) · [Crafts](baseline/catalog/01-workshop.md)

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

*Electricity, Manufacturing, and Applied Engineering.* Spend FE to replace repeated work, power a small shop and take equipment into the field. [Operating notes](baseline/ages/02-electrical.md) and [inventory](baseline/catalog/02-electrical.md) predate the new stages. Their completion labels apply only to that snapshot.

### II-A — Fundamentals of Electricity

**Implemented A1–A5** · Electrical Engineering. [First circuit and powered feed](ELECTRICAL.md). Test a hand-powered pair before adding a cable run or a battery. [ElectricalMaterials](../src/main/java/exora/materials/ElectricalMaterials.java) · [ElectricalBlocks](../src/main/java/exora/energy/ElectricalBlocks.java) · [ElectricalMachines](../src/main/java/exora/industry/ElectricalMachines.java) · [FirstLocalCircuitTest](../src/gameTest/java/exora/industry/FirstLocalCircuitTest.java)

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

**Implemented** · Electrical Engineering, Electronics. Generation, contact surfaces and conductors deliver power. Circuits and relays provide control. [Repeat production](baseline/ages/02-electrical.md#phase-b-repeat-production) · [ProductionMachines](../src/main/java/exora/industry/ProductionMachines.java) · [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java)

#### II-B1 — Combustion Generation

A Coal Generator starts directly from Workshop parts and a furnace. Feed coal or charcoal and clear Ash. Test a full ash tray and restart. [CoalGeneratorEntity](../src/main/java/exora/energy/CoalGeneratorEntity.java)

#### II-B2 — Electrical Instrumentation

Put a Power Meter in line to see actual FE/t. Compare committed flow with conductor limits under competing loads. [PowerMeterEntity](../src/main/java/exora/energy/PowerMeterEntity.java) · [RouteLoadTest](../src/gameTest/java/exora/energy/RouteLoadTest.java)

#### II-B3 — Industrial Forming

Press [Formed Cases](../src/main/resources/data/exora/recipe/electric_pressing/formed_case.json) and [Contact Strips](../src/main/resources/data/exora/recipe/electric_pressing/contact_strip.json). A strip lets you build the workbench before making an [Electrical Contact](../src/main/resources/data/exora/recipe/electronics_assembly/electrical_contact.json) there.

#### II-B4 — Powered Processing

Draw wire in the Wire Mill, run smelting recipes in the Electric Furnace and use Reinforced Cable for higher loads. [ProductionEntity](../src/main/java/exora/industry/ProductionEntity.java) · [Wire drawing](../src/main/resources/data/exora/recipe/wire_drawing) · [Reinforced Cable](../src/main/resources/data/exora/recipe/reinforced_cable.json)

#### II-B5 — Electronics Manufacturing

The [Electronics Workbench](../src/main/resources/data/exora/recipe/electronics_workbench.json) assembles the Basic Circuit, Capacitor, Control Relay and Wound Coil. Finish the [Electric Motor](../src/main/resources/data/exora/recipe/electric_motor.json) in the grid. [Bench recipes](../src/main/resources/data/exora/recipe/electronics_assembly) · [ProductionRecipe](../src/main/java/exora/industry/ProductionRecipe.java)

### II-C — Energy Storage and Electrical Infrastructure

**Implemented through C3** · Electrical Engineering, Industrial Automation. Buffer variable supply and service a branch without shutting down the shop. [UtilityBlocks](../src/main/java/exora/energy/UtilityBlocks.java) · [ElectricalEquipment](../src/main/java/exora/equipment/ElectricalEquipment.java) · [LocalUtilityTest](../src/gameTest/java/exora/energy/LocalUtilityTest.java) · [InfrastructureTest](../src/gameTest/java/exora/energy/InfrastructureTest.java)

#### II-C1 — Energy Storage

Build a Battery Cell, Portable Battery and Battery Bank for Level I storage. Check reserves and charge components across reload. [BatteryBankEntity](../src/main/java/exora/energy/BatteryBankEntity.java) · [ItemCharge](../src/main/java/exora/equipment/ItemCharge.java)

#### II-C2 — Charging and Service

Use the Charging Dock for charging and discharging compatible portable stock. Test each direction and worn equipment capacity. [ChargingDockEntity](../src/main/java/exora/energy/ChargingDockEntity.java) · [Field service](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_field_service.json)

#### II-C3 — Circuit Protection

Protect a branch with a Fuse Box and Fuse Cartridge. Isolate it with a Disconnect Switch before servicing. Check overload and reconnection. [FuseBoxEntity](../src/main/java/exora/energy/FuseBoxEntity.java) · [UtilityBlock](../src/main/java/exora/energy/UtilityBlock.java)

#### II-C4 — Local Logistics

**Planned.** A local stock reader should show chest contents. Filtered transfer clips and insulated item links should route stock between nearby chests. Test reserves, full destination, competing extraction and a cut line. Keep chests usable without power. [Short-range design](FACTORY.md#what-a-player-builds) · [Pre-steel parts](ROUTE.md#first-build-proofs-to-require). No factory controller required.

### II-D — Steam Power and Resource Processing

**Implemented** · Steam Power, Mechanical Engineering. Keep steam competitive as a sustained power source. [Plant layout and rates](baseline/ages/02-electrical.md#phase-d-steam-drive-and-ore-production) · [SteamWorks](../src/main/java/exora/energy/SteamWorks.java) · [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java)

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

**Implemented** · Electrical Engineering, Applied Science. Press heads and panels, assemble a drive, then fit the piece in the grid. Keep the [equipment inventory and recipes](baseline/ages/02-electrical.md#engineers-equipment). [EngineerEquipment](../src/main/java/exora/equipment/EngineerEquipment.java) · [EngineerEquipmentTest](../src/gameTest/java/exora/equipment/EngineerEquipmentTest.java)

#### II-E1 — Powered Tools

Engineer pickaxe, axe, shovel, hoe and sword use charge for powered performance. Check depleted behavior and action costs across use and break events. [EngineerTool](../src/main/java/exora/equipment/EngineerTool.java) · [Equipment hooks](../src/main/java/exora/equipment/mixin)

#### II-E2 — Protective Equipment

Helmet, chestplate, leggings and boots provide charge-dependent protection. Verify mixed and depleted pieces independently. [EngineerArmor](../src/main/java/exora/equipment/EngineerArmor.java) · [Panel](../src/main/resources/data/exora/recipe/electric_pressing/engineer_armor_panel.json)

#### II-E3 — Maintenance

Recharge at the Dock. Track service wear separately from remaining charge. Preserve the original stack, name and enchantments through Mending repair and [bench overhaul](../src/main/resources/data/exora/recipe/electronics_assembly/equipment_service.json). Test blocked output and reload with [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java).

#### II-E4 — Field Surveying

Use an empty cell to craft the [Geological Scanner](../src/main/resources/data/exora/recipe/geological_scanner.json). Charge, locate a site, pin and stake it. Bring a hammer and sample canister for manual Bauxite samples. The same survey kit supports III-C1. Expedition profiles remain planned. [SurveyKit](../src/main/java/exora/equipment/SurveyKit.java) · [ScannerItem](../src/main/java/exora/equipment/ScannerItem.java) · [Reserves](../src/main/java/exora/worlds/Reserves.java) · [SurveyTest](../src/gameTest/java/exora/equipment/SurveyTest.java) · [Guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/field_survey.json)

### II-F — Electrical Utilities and Construction

**Implemented through F2** · Electrical Engineering, Industrial Automation. Make plant state readable and reuse byproducts. [Utilities](baseline/ages/02-electrical.md#phase-f-workshop-utilities) · [StatusIndicatorAndConstructionTest](../src/gameTest/java/exora/energy/StatusIndicatorAndConstructionTest.java)

#### II-F1 — Fluid and Status Utilities

Buffer the boiler inlet with the Water Storage Tank. Place an Electrical Status Indicator to read local equipment. [WaterStorageTankEntity](../src/main/java/exora/energy/WaterStorageTankEntity.java) · [WaterStorageTankTest](../src/gameTest/java/exora/energy/WaterStorageTankTest.java) · [StatusIndicatorBlock](../src/main/java/exora/energy/StatusIndicatorBlock.java)

#### II-F2 — Industrial Building Materials

Use Ash and Tailings aggregates alongside Workshop stock for industrial construction. Keep Iron Casing, Copper Panel, Metal Grating and Industrial Flooring accessible. [IndustrialBlocks](../src/main/java/exora/materials/IndustrialBlocks.java) · [Building guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_industrial_construction.json)

#### II-F3 — Construction Guidance

**Planned.** Share [multiblock construction plans](CONSTRUCTION.md) across free holographic previews, material bills, layer navigation and manual diagnosis. Existing [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java) checks and book diagrams cover specific builds. Test rotations, both slag variants, unloaded cells and construction without any guide.

#### II-F4 — Assisted Construction

**Planned.** A rechargeable Level I Construction Setter assists placement and alignment. Keep its [first build](ROUTE.md#first-build-proofs-to-require) free of steel. Verify interruption, denied placement and retry against actual item and charge debits. **Open Decision** — cost and pace after comparing manual builds. The first Industrial Furnace must always be buildable by hand.

## Age III — Mechanized

*Metallurgy, Automation, Petroleum, and Transportation.* Build a steel shop, automate repeated work or take its products straight to an oil field.

**Archive key** — [original III](baseline/ages/03-mechanized.md) A stays A, D becomes B, B1–B6 become C1–C6, C becomes D and E stays E. The factory can be built before oil in the design. The playable oil line already works without a factory.

### III-A — Materials and Foundry

**Implemented** · Metallurgy, Mechanical Engineering. [Build a steel shop](baseline/ages/03-mechanized.md#a--materials-and-foundry) · [Machine orders](baseline/catalog/03-mechanized.md#machine-orders) · [FoundryMachines](../src/main/java/exora/industry/FoundryMachines.java) · [FoundryCraftingTest](../src/gameTest/java/exora/industry/FoundryCraftingTest.java) · [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) · [Models and animation](../art/foundry)

#### III-A1 — Industrial Metallurgy

Hand-build the Industrial Furnace with Refractory Casing, Furnace Controller, Fuel Hatch and Item Port. Check facing and overlap from the aisle before connecting power. [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java) · [FurnacePort](../src/main/java/exora/industry/FurnacePort.java)

#### III-A2 — Steel Production

Process iron with both coal inputs and earlier FE. A second port allows optional slag recovery. Check heat interruption, backpressure and dismantling. [Steel recipe](../src/main/resources/data/exora/recipe/steelmaking/steel_ingot.json) · [FoundryEntity](../src/main/java/exora/industry/FoundryEntity.java) · [FoundryRecipe](../src/main/java/exora/industry/FoundryRecipe.java)

#### III-A3 — Precision Machining

Turn steel into Steel Rod and Driven Axle stock on the Power Lathe. Check spindle motion with the native and optional renderers. [Turning](../src/main/resources/data/exora/recipe/turning) · [FoundryRenderer](../src/main/java/exora/industry/client/FoundryRenderer.java) · [GeckoLathe](../src/main/java/exora/industry/client/GeckoLathe.java)

#### III-A4 — Industrial Assembly

Use the Assembly Bench for Steel Frame, Linear Actuator, Control Assembly and Drivetrain Assembly orders. Preserve selected recipe identity and paid work through reload. [Recipes](../src/main/resources/data/exora/recipe/mechanized_assembly) · [AssemblyMenu](../src/main/java/exora/industry/AssemblyMenu.java) · [AssemblyView](../src/main/java/exora/industry/AssemblyView.java) · [AssemblySave](../src/main/java/exora/industry/AssemblySave.java) · [AssemblyContractTest](../src/gameTest/java/exora/industry/AssemblyContractTest.java)

#### III-A5 — Mechanical Logistics

Move visible items by Belt Conveyor through a Filter Gate to a Buffer Crate. Use the Industrial Controller for local hold. Keep hand feeding and independent operation. [Handling](../src/main/java/exora/logistics/Handling.java) · [ConveyorEntity](../src/main/java/exora/logistics/ConveyorEntity.java) · [BufferCrateEntity](../src/main/java/exora/logistics/BufferCrateEntity.java) · [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java)

### III-B — Factory Networks and Robotics

**Planned** · Industrial Automation, Computing, Robotics. Steel, electronics, ceramic and Level I power support all seven stages. [Factory](FACTORY.md) owns the stationary network. [Robotics](ROBOTICS.md) owns mobile work. The role names below map the [earlier digital proposal](baseline/systems/digital-storage.md) onto **one** desk-first system. They do not imply separate blocks for each role.

#### III-B1 — Local Factory Desk

The factory crafting desk includes the Network Controller role, searchable inventory and grid. Couple one chest to gain immediate local stock access. Prove insertion and withdrawal without tickets or digital media.

#### III-B2 — Digital Storage

Extend the same view over an item bus (Data Cable) to an Access Terminal. A rack fills the Storage Drive role and removable folios the Storage Module role. Preserve exact components and single custody on ejection. **Open Decision** — measure folio capacity, latency and recovery before adopting limits.

#### III-B3 — Crafting and Stock Control

Extend the built-in grid to a Crafting Terminal. Import Interface and Export Interface fittings apply filters and material reserve rules. Test two users taking the last available item and safe return of crafting remainders. [Inventory rules](FACTORY.md#one-inventory-view)

#### III-B4 — Automated Processing

A Processing Interface supplies machines for batch requests and recovers outputs. Settle actual receipts once. Test an interrupted actuator order on the existing bench. Keep FE and fluids on their own routes. [Job flow](FACTORY.md#production-and-logistics)

#### III-B5 — Factory Robotics

Use a Robot Dock, Utility Robot and interchangeable Farm Module or courier fitting. A local route can work without a desk. Preserve cargo, return charge and permissions if a path closes. A fixed arm remains a proposal. Test homeward charge, blocked return and recall before extending range.

#### III-B6 — Resource Expeditions

A prospector's Expedition Module uses surveyed mineral profiles and energy-funded, bounded resource collection. Verify one paid return across recall and reload. Preserve manual mining. [Off-screen limits](ROBOTICS.md#the-one-off-screen-exception)

#### III-B7 — Construction Automation

The builder fitting uses II-F3 plans and II-F4 placement checks. Resume around manually finished cells. Denial must leave materials and FE recoverable. [Placement rules](CONSTRUCTION.md#server-side-placement-and-recovery)

### III-C — Petroleum and Industrial Power

**Implemented** · Petrochemical Engineering, Electrical Engineering. Preserve [typed fluids, fuel grades and bills](baseline/catalog/petroleum.md) and the [six projects and startup constraints](ROUTE.md#commission-the-refinery-in-six-projects). Future factory supply is optional. Trace devices through [FieldWorks](../src/main/java/exora/industry/FieldWorks.java), shapes through [FieldPlan](../src/main/java/exora/industry/FieldPlan.java), state through [FieldUnit](../src/main/java/exora/industry/FieldUnit.java) and [FieldSave](../src/main/java/exora/industry/FieldSave.java), and grades through [Petroleum](../src/main/java/exora/materials/Petroleum.java). [Asset masters](../art/petroleum) · [Finite supply checks](../tools/check_petroleum.py)

#### III-C1 — First Oil

Use the [II-E4 Survey Kit](#ii-e4--field-surveying), manually staged steel assemblies and earlier FE. Run the [Pumpjack](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json) and charcoal-heated Field Still before fueling a Field Engine. Carry the first batch in a Service Can or fit Storage Tank and typed Line Pipe. No petroleum parts, robots or digital storage required. [Field setup](baseline/FIRST_OIL.md) · [StillRecipe](../src/main/java/exora/industry/StillRecipe.java) · [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java)

#### III-C2 — Gathering Lines

Feed Still Bottoms to the Grease Mill. Use grease for Journal Bearings and Bitumen for Asphalt. Add transfer lines, valves, metering and pumping to gather multiple sites. [Layout](baseline/GATHERING_LINES.md) · [Orders](../src/main/resources/data/exora/recipe/grease_mill) · [Gathering](../src/main/java/exora/industry/Gathering.java) · [GatheringTest](../src/gameTest/java/exora/industry/GatheringTest.java)

#### III-C3 — Gas House

Run the Separator and Gas Dresser for gas and condensate. Reserve heat before running a Gas Engine. Blend condensate with Field Oil in the Blend Drum. Make Polymer and Synthetic Rubber in the Materials Processor before tower seals. Header Pipe and Storage Silo handle larger flows. [Gas plant](baseline/GAS_HOUSE.md) · [Orders](../src/main/resources/data/exora/recipe/gas_house) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [GasHouseTest](../src/gameTest/java/exora/industry/GasHouseTest.java)

#### III-C4 — Tower Yard

Build the [Fractionating Tower](baseline/TOWER_YARD.md#build-a-working-column) with Tray Bundles, sealed fittings and heat. Split Settled Oil into Naphtha, Field Oil and Still Bottoms. Clear all three outlets. Blend Motor Fuel for the Fuel Service Port or Motor Generator, or divert the light cut to materials. Earlier power can start the tower.

- [Controller craft](../src/main/resources/data/exora/recipe/mechanized_assembly/fractionating_tower.json) · [Cuts, blends and liner](../src/main/resources/data/exora/recipe/tower_yard) · [GasRecipe](../src/main/java/exora/industry/GasRecipe.java) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [FuelService](../src/main/java/exora/industry/FuelService.java). Check the [industrial feeder](baseline/TOWER_YARD.md#commission-an-industrial-feeder), Industrial Trunk, Industrial Meter, Feeder Breaker and Level II batteries via [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) and [FieldPower](../src/main/java/exora/energy/FieldPower.java).
- Match the D outlet to [FieldScreen](../src/main/java/exora/industry/client/FieldScreen.java), [FieldRenderer](../src/main/java/exora/industry/client/FieldRenderer.java), [models](../src/main/resources/assets/exora/models/block/field), [master](../art/petroleum/tower_yard.py), [guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/tower_yard.json) and [FieldCategory](../src/main/java/exora/compat/jei/FieldCategory.java). Exercise rotations, obstructed descent, depot and cancellation in [TowerYardTest](../src/gameTest/java/exora/industry/TowerYardTest.java), power budgets in [IndustrialPowerTest](../src/gameTest/java/exora/energy/IndustrialPowerTest.java) and codec rejection in [GasContractTest](../src/gameTest/java/exora/industry/GasContractTest.java).

#### III-C5 — Conversion Works

Use liners before the Compression Block and Residue Converter. Convert residue to alternative products including Carbon Inserts. Fit a Bulk Head to blend Station Oil. Use the Load Governor to pair the Station Diesel with a Gas Engine. [Conversion and dispatch](baseline/CONVERSION_WORKS.md) · [Orders](../src/main/resources/data/exora/recipe/conversion_works) · [LoadGovernor](../src/main/java/exora/industry/LoadGovernor.java) · [ConversionWorksTest](../src/gameTest/java/exora/industry/ConversionWorksTest.java)

#### III-C6 — Power District

Use Carbon Inserts for the Turbine Rotor. Run the Gas Turbine Hall on independent feeders with Reserve Relay automatic standby. Check load management, black start and blocked byproducts. [District operation](baseline/POWER_DISTRICT.md) · [DistrictTest](../src/gameTest/java/exora/industry/DistrictTest.java) · [DistrictDutyTest](../src/gameTest/java/exora/industry/DistrictDutyTest.java)

### III-D — Road Mobility

**Planned** · Transportation. Use steel assemblies, controls, rubber and polymer with Motor Fuel or a compatible pack. Prove one recoverable vehicle before expanding the [fleet](baseline/catalog/vehicle-families.md). [Handling and service proposals](baseline/systems/vehicles.md)

#### III-D1 — Vehicle Engineering

Build chassis, drivetrain, wheel assemblies and controls at Vehicle Works. Keep physical clearance readable.

#### III-D2 — Vehicle Servicing

Plan repair, charging and refueling at a Charge Bay, Fuel Service Port and Loading Bay. The implemented C4 depot currently serves cans.

#### III-D3 — First Road Vehicle

Prove Juniper Hatchback driving, parking, persistence and recovery after depletion, blocked parking and restart.

#### III-D4 — Utility Vehicles

Compare the Facet electric pickup and Relay Cabover for cargo handling, range and load response.

#### III-D5 — Expanded Vehicle Families

Sports cars, luxury cars, SUVs, performance vehicles and collectible variants remain elective.

#### III-D6 — Industrial Vehicles

Optional loader, excavator and specialized service vehicles need distinct work and safe recovery.

**Open Decision** — owner review of driving feel, range, load behavior and fleet scope after the first playable vehicle.

### III-E — Field Systems

**Planned and wholly elective** · Applied Science, Transportation. Keep the [fictional field equipment](baseline/systems/combat.md) independently configurable. Civilian, industrial, scientific and aerospace play must work with combat disabled.

#### III-E1 — Field Equipment

Handheld utility equipment and range equipment with clear controls and feedback.

#### III-E2 — Projectile Systems

Fictional sidearm, carbine, scattergun and marksman roles for optional play.

#### III-E3 — Specialized Effects

Marker Bomb and Signal Missile with configurable area effects.

#### III-E4 — Armored Vehicles

Scout Tank with tracked chassis and independently operated turret. Reuse vehicle persistence and recovery.

#### III-E5 — Integration and Safeguards

Verify server configuration, protected areas, recovery and optional combat settings across reconnects.

**Open Decision** — owner sets the elective content and defaults. Keep industry independent and test the peaceful route.

## Ages IV to VIII

**Established direction, planned systems.** The specifications below retain their existing subdivisions, including elective projects. Catalog details are proposed unless adopted. Early Bauxite sampling and [aluminum stock](../src/main/resources/data/exora/recipe/aluminum_stock.json) already exist. [Cross-age supply and return checks](ROUTE.md#beyond-mechanized-industry) · [Additional equipment, locations and deferred options](SCOPE.md#vehicles-science-and-exploration)

| Age and specification | First useful capability and physical limits | Catalog and systems |
| --- | --- | --- |
| [IV — Aerospace](baseline/ages/04-aerospace.md) | Aluminum, composites and instruments support aircraft and flight, then rocketry, life support and a Moon return. Reserve return supplies before launch. | [Inventory](baseline/catalog/04-aerospace.md) · [Flight](baseline/systems/aerospace.md) |
| [V — Atomic](baseline/ages/05-atomic.md) | Advanced scientific processing and ceramics supply protective equipment for Cinder. Keep fictional atomic power elective and build first protection without Ferrite. | [Inventory](baseline/catalog/05-atomic.md) · [Science](baseline/systems/science.md) |
| [VI — Fusion](baseline/ages/06-fusion.md) | Ferrite and ceramics feed advanced coils, precision manufacturing, computing and nanofabrication. Use earlier power for fusion startup and prepare deep-range engineering. | [Inventory](baseline/catalog/06-fusion.md) · [Computing](baseline/systems/computing.md) |
| [VII — Orbital and Planetary](baseline/ages/07-orbital-and-planetary.md) | Orbital infrastructure, habitats and resource logistics sustain planetary exploration. Pack shelter locally for Nacre before fitting out for Prism. | [Inventory](baseline/catalog/07-orbital-and-planetary.md) · [Destinations](baseline/catalog/destinations.md) · [Worlds](baseline/systems/worlds.md) |
| [VIII — Cosmic Engineering](baseline/ages/08-cosmic-engineering.md) | Prism optics and advanced materials support the Field Lattice, phase technologies, large-scale engineering and the Exora Nexus. Prove safe local fallback at both sites. | [Inventory](baseline/catalog/08-cosmic-engineering.md) · [Frontiers](baseline/systems/frontiers.md) |
