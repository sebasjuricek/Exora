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

*Electricity, Manufacturing, and Applied Engineering.* Spend FE to replace repeated work, power a small shop and take equipment into the field. [Electrical operations and service](ELECTRICAL.md). This revision covers the Electrical overhaul through F, including free furnace plans and optional assisted placement.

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

**Implemented** · C1–C4 · Electrical Engineering, Industrial Automation. [Storage, service and local links](ELECTRICAL.md#phase-c-local-utility-and-storage). Buffer variable supply and service a branch without shutting down the shop. [UtilityBlocks](../src/main/java/exora/energy/UtilityBlocks.java) · [ElectricalEquipment](../src/main/java/exora/equipment/ElectricalEquipment.java) · [LocalUtilityTest](../src/gameTest/java/exora/energy/LocalUtilityTest.java) · [InfrastructureTest](../src/gameTest/java/exora/energy/InfrastructureTest.java)

#### II-C1 — Energy Storage

Build a Battery Cell, Portable Battery and Battery Bank for Level I storage. Check reserves and charge components across reload. [BatteryBankEntity](../src/main/java/exora/energy/BatteryBankEntity.java) · [ItemCharge](../src/main/java/exora/equipment/ItemCharge.java)

#### II-C2 — Charging and Service

Use the Charging Dock for charging and discharging compatible portable stock. Test each direction and worn equipment capacity. [ChargingDockEntity](../src/main/java/exora/energy/ChargingDockEntity.java) · [Field service](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_field_service.json)

#### II-C3 — Circuit Protection

Protect a branch with a Fuse Box and Fuse Cartridge. Isolate it with a Disconnect Switch before servicing. Check overload and reconnection. [FuseBoxEntity](../src/main/java/exora/energy/FuseBoxEntity.java) · [UtilityBlock](../src/main/java/exora/energy/UtilityBlock.java)

#### II-C4 — Local Logistics

Inspect ordinary chests without power. Pair two clips by sample, keep a minimum and refill a nearby chest over insulated links. [Build and recovery](ELECTRICAL.md#c4--local-logistics) · [LocalStockEntity](../src/main/java/exora/energy/LocalStockEntity.java) · [LocalUtilityTest](../src/gameTest/java/exora/energy/LocalUtilityTest.java) covers a full destination, competing extraction, double chests, line cuts and replacement.

### II-D — Steam Power and Resource Processing

**Implemented** · D1–D5 · Steam Power, Mechanical Engineering. Start the plant with one bucket, return power to the pump and recover both crusher products. [Client restart and motion](ELECTRICAL.md#steam-fixture) · [Plant layout and rates](ELECTRICAL.md#phase-d-steam-drive-and-ore-production) · [SteamWorks](../src/main/java/exora/energy/SteamWorks.java) · [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java)

#### II-D1 — Water Handling

Supply FE to the Electric Pump over a water source. Run Water Pipe from its top to the boiler's rear. The rotor shows a paid intake. Check delivery separately in the panel. [ElectricPumpEntity](../src/main/java/exora/energy/ElectricPumpEntity.java) · [MachineTank](../src/main/java/exora/energy/MachineTank.java)

#### II-D2 — Steam Generation

Feed the Steam Boiler coal or charcoal from the front, supply water from D1 and send steam upward to D3. Stop the engine, restore flow and verify remaining burn after reload with `boilerStopsFuelAtBackpressureAndRemembersHeat` in [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java). Check water starvation and redstone pause as well.

- [BoilerEntity](../src/main/java/exora/energy/BoilerEntity.java) owns conversion and saved heat. [SteamMachineEntity](../src/main/java/exora/energy/SteamMachineEntity.java) supplies shared machine behavior. [Craft](../src/main/resources/data/exora/recipe/steam_boiler.json) · [Block states](../src/main/resources/assets/exora/blockstates/steam_boiler.json) · [Model](../src/main/resources/assets/exora/models/block/steam_boiler.json) · [SteamScreen](../src/main/java/exora/energy/client/SteamScreen.java)
- Keep the fuel, tank and vent readings consistent with [JEI](../src/main/java/exora/compat/jei/ThermalRecipeCategory.java) and the [water and venting guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_water_and_venting.json).

#### II-D3 — Mechanical Power Conversion

Face the Steam Engine's shaft into the Dynamo socket. The [drive train](../src/main/java/exora/energy/client/SteamMotionRenderer.java) follows accepted FE. Check partial work with `driveAccountsForPartialConversionAndSavedCredit`. [SteamEngineEntity](../src/main/java/exora/energy/SteamEngineEntity.java) · [DynamoEntity](../src/main/java/exora/energy/DynamoEntity.java)

#### II-D4 — Steam Distribution and Safety

Keep Steam Pipe separate from water. Verify engine priority, redstone lock and partial acceptance during a cut with `valveTakesOnlyResidualSteamAndHonorsLock` and `severedPipeSettlesOnlyTheAcceptedPrefix`. [FluidPipeBlock](../src/main/java/exora/energy/FluidPipeBlock.java) · [FluidRoutes](../src/main/java/exora/energy/FluidRoutes.java)

#### II-D5 — Ore Processing

Power the Ore Crusher to double raw copper or iron into crushed ore. Smelt the crushed stock and recover Tailings for F2. Check the blocked tray and resume a paid job with `starvedCrusherResumesOnePaidOrder`. [OreMaterials](../src/main/java/exora/materials/OreMaterials.java) · [ProductionEntity](../src/main/java/exora/industry/ProductionEntity.java) · [Crushing](../src/main/resources/data/exora/recipe/crushing) · [Smelting](../src/main/resources/data/exora/recipe/smelting)

### II-E — Engineer Equipment

**Implemented** · E1–E4 · Electrical Engineering, Applied Science. [Client capture and restart](ELECTRICAL.md#equipment-fixture) · [Equipment master](../art/equipment/generate.py). Press heads and panels, assemble a drive, then fit the piece in the grid. Keep the [equipment inventory and recipes](ELECTRICAL.md#engineers-equipment). [EngineerEquipment](../src/main/java/exora/equipment/EngineerEquipment.java) · [EngineerEquipmentTest](../src/gameTest/java/exora/equipment/EngineerEquipmentTest.java)

#### II-E1 — Powered Tools

Engineer pickaxe, axe, shovel, hoe and sword use charge for powered performance. The drive moves on a powered swing. Successful actions spend 20 FE and the last stroke still gets full performance. [EngineerTool](../src/main/java/exora/equipment/EngineerTool.java) · [Equipment hooks](../src/main/java/exora/equipment/mixin)

#### II-E2 — Protective Equipment

Helmet, chestplate, leggings and boots provide charge-dependent protection. Each piece shows its own reserve. Below 20 FE only that piece drops to iron protection. [EngineerArmor](../src/main/java/exora/equipment/EngineerArmor.java) · [Panel](../src/main/resources/data/exora/recipe/electric_pressing/engineer_armor_panel.json)

#### II-E3 — Maintenance

Recharge at the Dock. Read remaining actions on the piece and preview retained FE before workbench service. Preserve the original stack, name and enchantments through Mending repair and [bench overhaul](../src/main/resources/data/exora/recipe/electronics_assembly/equipment_service.json). Test blocked output and reload with [RepeatProductionTest](../src/gameTest/java/exora/industry/RepeatProductionTest.java).

#### II-E4 — Field Surveying

Use an empty cell to craft the [Geological Scanner](../src/main/resources/data/exora/recipe/geological_scanner.json). Charge, read the [survey panel](../src/main/java/exora/equipment/client/SurveyReadout.java), pin a site and stake it. Bring a hammer and sample canister for manual Bauxite samples. The same survey kit supports III-C1. Expedition profiles remain planned. [SurveyKit](../src/main/java/exora/equipment/SurveyKit.java) · [ScannerItem](../src/main/java/exora/equipment/ScannerItem.java) · [Reserves](../src/main/java/exora/worlds/Reserves.java) · [SurveyTest](../src/gameTest/java/exora/equipment/SurveyTest.java) · [Guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/field_survey.json)

### II-F — Electrical Utilities and Construction

**Implemented** · F1–F4 · Electrical Engineering, Industrial Automation. Make plant state readable and reuse byproducts. [Utilities](ELECTRICAL.md#phase-f-workshop-utilities) · [StatusIndicatorAndConstructionTest](../src/gameTest/java/exora/energy/StatusIndicatorAndConstructionTest.java)

#### II-F1 — Fluid and Status Utilities

Buffer the boiler inlet with the Water Storage Tank. Place an Electrical Status Indicator to read local equipment. [WaterStorageTankEntity](../src/main/java/exora/energy/WaterStorageTankEntity.java) · [WaterStorageTankTest](../src/gameTest/java/exora/energy/WaterStorageTankTest.java) · [StatusIndicatorBlock](../src/main/java/exora/energy/StatusIndicatorBlock.java)

#### II-F2 — Industrial Building Materials

Use Ash and Tailings aggregates alongside Workshop stock for industrial construction. Keep Iron Casing, Copper Panel, Metal Grating and Industrial Flooring accessible. [IndustrialBlocks](../src/main/java/exora/materials/IndustrialBlocks.java) · [Building guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/electrical_industrial_construction.json)

#### II-F3 — Construction Guidance

**Implemented.** Open [Plans](CONSTRUCTION.md) from the inventory or with K. Inspect the standard or slag furnace in four orientations, review the bill and build by hand. [FurnacePlan](../src/main/java/exora/industry/FurnacePlan.java) also drives the installed controller.

#### II-F4 — Assisted Construction

**Implemented.** A steel-free [Construction Setter](../src/main/resources/data/exora/recipe/construction_setter.json) charges on a Level I dock. [ConstructionTest](../src/gameTest/java/exora/industry/ConstructionTest.java) checks both variants, costs, competing requests, denial and retry. [Client restart](CONSTRUCTION.md#client-fixture) covers interrupted work. **Balance review** — the documented prices and repeat interval are trial values.

## Age III — Mechanized

[Choose a route](MECHANIZED.md#phase-boundaries) · [Work packages and release gates](ROADMAP.md) · [Shared robotics](ROBOTICS.md) · [Common contracts](ARCHITECTURE.md#mechanized-integration)

**Reading the audit.** Baseline [main at 89d6f9f](https://github.com/sebasjuricek/Exora/tree/89d6f9fde153eacf63445675849eabd12be8e0a5). Each stage gives a minimum physical route, optional connections and the gap against the design. Sub-stage codes describe capabilities. Some describe parts of the same product, so an engineering dependency need not be a separate player action. Imported parts satisfy the same checks. A1 starts with dry stock and gains steel after A2. All new bills, limits and balance numbers are tuning proposals. Only documented installed behavior is current. Partial means a subset exists. Needs quality means installed with remaining release evidence. No whole stage is certified here.

[Closed #37](https://github.com/sebasjuricek/Exora/pull/37) added [experimental code](https://github.com/sebasjuricek/Exora/tree/63a2c721ae3f12b2644a684ac460cd4ea550cda7/src/main/java/exora) beyond this baseline. Treat its B, D and E slices as **prototypes** and its A/C changes as candidate fixes or adapters. None shipped on this base. On this main commit, the [computing](../src/main/java/exora/computing), [robotics](../src/main/java/exora/robotics) and [vehicles](../src/main/java/exora/vehicles) directories contain only `.gitkeep` placeholders. There is no installed security implementation in the [Java packages](../src/main/java/exora). Fixed folios, shared collision envelopes and chat-only controls need replacement before scaling. Treat unbound displays, study renders and unimplemented names as design aids, never functional placeholders or verified features. This revision changes documentation alone.

~~~text
I press → II electrical shop → A2 → A3 lathe → A4 → C1 → C2 → C3 → C4 → IV
            II survey ───────────────────────────────↗          │    ├→ C5 → C6
                              A4 → B1 → B2 → B3 → B4           │    └→ D → E7 hulls
                              A4 → local dock → optional E5    └→ field stock
                              A4 → E1 → E2 → E6
~~~

### III-A — Materials and Foundry

**[Phase A audit at 8c3add4](MECHANIZED.md#phase-a-audit)** · [Observed order failures](MECHANIZED.md#order-integrity) · [Visual assessment](ART_AND_UX.md#phase-a-visual-review) · [Stage acceptance](MECHANIZED.md#engineering-the-shop). This evidence updates III-A against the merged II-F handoff. The older cross-age baseline above still describes the design review.

**Installed core** · Metallurgy, Mechanical Engineering. [Build a steel shop](MECHANIZED.md#a--materials-and-foundry) · [Machine orders](MECHANIZED.md#machine-orders) · [FoundryMachines](../src/main/java/exora/industry/FoundryMachines.java) · [FoundryCraftingTest](../src/gameTest/java/exora/industry/FoundryCraftingTest.java) · [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) · [Models and animation](../art/foundry)

#### III-A1 — Industrial Materials

**MAT-01 implemented · optional equipment deferred** · [Specification](MECHANIZED.md#iii-a1--industrial-materials) · [Packages](ROADMAP.md#iii-a1)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| I plates and shaft, II coils and contacts for serviced parts | A2 steel feeds advanced profiles → B1, C1, D2, E1 | [FoundryMaterials](../src/main/java/exora/materials/FoundryMaterials.java) and installed assembly bills cover eight stocks. [Materials](MECHANIZED.md#trace-industrial-materials) follows loaded alternatives, exact components and first shortages. [A1 visuals](ART_AND_UX.md#industrial-materials) cover all eight. Heavy sheet and precision cassettes remain proposals. |

Trace [frame, control and motion bills](../src/main/resources/data/exora/recipe/mechanized_assembly) back to existing [shaft stock](../src/main/resources/data/exora/recipe/workshop_shaft_assembly.json).

#### III-A2 — Metallurgy & Foundry

**HEAT-01 and HEAT-02 implemented** · [Specification](MECHANIZED.md#iii-a2--metallurgy--foundry) · [Packages](ROADMAP.md#iii-a2)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| I plates, brick, II circuit shop and FE | Optional upper recovery → paving, steel → A3, B1 | [Paid work and port checks](MECHANIZED.md#a2-cross-stage-dependencies) cover reload, external selection, loss of power and recovery. [The wall](ART_AND_UX.md#industrial-furnace) shows the hot bed and both trays. A Setter can build or repair either bill. Dense-shop profiling remains open. |

Hand-build the Industrial Furnace with Refractory Casing, Furnace Controller, Fuel Hatch and Item Port. Check facing and overlap from the aisle before connecting power. [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java) · [FurnacePort](../src/main/java/exora/industry/FurnacePort.java)

Process iron with both coal inputs and earlier FE. A second port allows optional slag recovery. Check heat interruption, backpressure and dismantling. [Steel recipe](../src/main/resources/data/exora/recipe/steelmaking/steel_ingot.json) · [FoundryEntity](../src/main/java/exora/industry/FoundryEntity.java) · [FoundryRecipe](../src/main/java/exora/industry/FoundryRecipe.java)

#### III-A3 — Precision Machining

**Partial** · [Specification](MECHANIZED.md#iii-a3--precision-machining) · [Packages](ROADMAP.md#iii-a3)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A2 steel and I shafts for turning. Add A4 for tool beds and C2 for final bearing fits | Lathe → A4, bearings and rotors. Proposed sheet and milled parts → D2, E7 | The dry lathe binds each selection to its station and recipe revision. [Both renderers](ART_AND_UX.md#precision-machining) follow paid work through holds. Electric Press handles early shapes. Heavy sheet, milling and finishing remain optional proposals pending consumers. |

Turn steel into Steel Rod and Driven Axle stock on the Power Lathe. Check spindle motion with the native and optional renderers. [Turning](../src/main/resources/data/exora/recipe/turning) · [FoundryRenderer](../src/main/java/exora/industry/client/FoundryRenderer.java) · [GeckoLathe](../src/main/java/exora/industry/client/GeckoLathe.java)

#### III-A4 — Industrial Assembly

**Partial** · [Specification](MECHANIZED.md#iii-a4--industrial-assembly) · [Packages](ROADMAP.md#iii-a4)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A2 steel, A3 rods and axles, I shafts, II electrical parts and FE | Manual assemblies → A5, B1 and C1. Proposed service and vehicle work would reuse the bench | JOB-01 covers all 29 orders, [search and paid tool travel](ART_AND_UX.md#industrial-assembly), [local lot receipts](ARCHITECTURE.md#assembly-bench-contract) and split pickup under hopper contention. Queues and interchangeable fixtures remain proposals. |

Use the Assembly Bench for Steel Frame, Linear Actuator, Control Assembly and Drivetrain Assembly orders. Preserve selected recipe identity and paid work through reload. [Recipes](../src/main/resources/data/exora/recipe/mechanized_assembly) · [AssemblyMenu](../src/main/java/exora/industry/AssemblyMenu.java) · [AssemblyView](../src/main/java/exora/industry/AssemblyView.java) · [AssemblySave](../src/main/java/exora/industry/AssemblySave.java) · [AssemblyContractTest](../src/gameTest/java/exora/industry/AssemblyContractTest.java)

#### III-A5 — Mechanical Handling

**Implemented · needs quality** · [Specification](MECHANIZED.md#iii-a5--mechanical-handling) · [Packages](ROADMAP.md#iii-a5)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 frames and drives, ordinary crates and samples | B5 can exchange at a tray. All A4 and C1 jobs remain hand-fed | [FLOW-01](MECHANIZED.md#iii-a5--mechanical-handling) shows exit, load, stop and remedy. Exact gates and Keep One retain local custody. Two synchronized feeders split 24 admissions evenly. Verify mixed belt and bus custody when B arrives. |

Move visible items by Belt Conveyor through a Filter Gate to a Buffer Crate. Use the Industrial Controller for local hold. Keep hand feeding and independent operation. [Handling](../src/main/java/exora/logistics/Handling.java) · [ConveyorEntity](../src/main/java/exora/logistics/ConveyorEntity.java) · [BufferCrateEntity](../src/main/java/exora/logistics/BufferCrateEntity.java) · [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java)

### III-B — Factory Networks

[Factory Networks specification](FACTORY.md) · [Implementation brief](ROADMAP.md#phase-b)

#### III-B1 — Network Foundations

**Planned** · [Specification](FACTORY.md#iii-b1--network-foundations) · [Packages](ROADMAP.md#iii-b1)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 frame and controls, earlier FE, hand-built coupler | A2 steel suffices for extensions. Site → B2, B3 | LoadedBlocks and LocalPowerGrid supply guards and power only. #37 FactorySite surveyed a small footprint. Replace view-local discovery with incremental membership and epoch fencing. |

#### III-B2 — Unified Storage

**Planned** · [Specification](FACTORY.md#iii-b2--unified-storage) · [Packages](ROADMAP.md#iii-b2)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| B1 and one permitted chest | Ceramic folios optional. Counts → B3, B4, B5 | BufferCrateEntity owns real stock. #37 FactoryNode used fixed slots. Need removable custody, component-aware limits and alias tests before portable media. |

#### III-B3 — Terminals & Interfaces

**Planned** · [Specification](FACTORY.md#iii-b3--terminals--interfaces) · [Packages](ROADMAP.md#iii-b3)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| B1 desk with B2 stock | Wired access first. B4 enables Make and B6 adds dashboards | AssemblyMenu demonstrates revision checks. #37 FactoryMenu tried stock and crafting. Add paged grants, wireless loss and full remainder handling. |

#### III-B4 — Crafting & Automated Manufacturing

**Planned** · [Specification](FACTORY.md#iii-b4--crafting--automated-manufacturing) · [Packages](ROADMAP.md#iii-b4)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| B2, B3 and a compatible real station for process jobs | A4 and A3 first, C4 adapters later. Runs without B5 rules | FoundryOrder freezes terms. #37 staged real trays but lacked recursive planning, producer receipts and durable step reconciliation. Separate deposits from job completion. |

#### III-B5 — Industrial Logistics

**Planned** · [Specification](FACTORY.md#iii-b5--industrial-logistics) · [Packages](ROADMAP.md#iii-b5)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| B1 and B2 with explicit fitted faces | Basic exports independent of B4. Jobs can bind a destination | Handling provides local movement. #37 StockRule tried one minimum. Need distributed reservations, fair scheduling and filter loop protection. |

#### III-B6 — Industrial Computing & Management

**Proposed** · [Specification](FACTORY.md#iii-b6--industrial-computing--management) · [Packages](ROADMAP.md#iii-b6)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| B3 plus monitored endpoints | B4 and B5 supply optional events. C6 governor retains veto | Industrial Controller and meters show local state. #37 reports lack durable profile revisions, forecasting, privacy filtering and site-scale evidence. |

### III-C — Petroleum and Industrial Power

**Installed core** · Petrochemical Engineering, Electrical Engineering. Preserve [typed fluids, fuel grades and bills](PETROLEUM.md#fabrication-stock) and the [six projects and startup constraints](PETROLEUM.md#commissioning). Future factory supply is optional. Trace devices through [FieldWorks](../src/main/java/exora/industry/FieldWorks.java), shapes through [FieldPlan](../src/main/java/exora/industry/FieldPlan.java), state through [FieldUnit](../src/main/java/exora/industry/FieldUnit.java) and [FieldSave](../src/main/java/exora/industry/FieldSave.java), and grades through [Petroleum](../src/main/java/exora/materials/Petroleum.java). [Asset masters](../art/petroleum) · [Finite supply checks](../tools/check_petroleum.py)

#### III-C1 — First Oil

**Implemented · needs quality** · [Specification](PETROLEUM.md#c1--first-oil) · [Packages](ROADMAP.md#iii-c1)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 assemblies, II-E4 survey, earlier FE and charcoal | Hand cans → C2, C3. No desk or engine required | Reserves and FirstOilTest cover the local lot. Check contested wells, survey legibility and sealed-start recovery through a world upgrade. |

Use the [II-E4 Survey Kit](#ii-e4--field-surveying), manually staged steel assemblies and earlier FE. Run the [Pumpjack](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json) and charcoal-heated Field Still before fueling a Field Engine. Carry the first batch in a Service Can or fit Storage Tank and typed Line Pipe. No petroleum parts, robots or digital storage required. [Field setup](PETROLEUM.md#c1--first-oil) · [StillRecipe](../src/main/java/exora/industry/StillRecipe.java) · [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java)

#### III-C2 — Gathering Lines

**Implemented · needs quality** · [Specification](PETROLEUM.md#c2--gathering-lines) · [Packages](ROADMAP.md#iii-c2)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| C1 Bottoms, mill, dry pipe blanks | Grease → C3 bearings. C3 seals upgrade headers later | Gathering and FluidRoutes support typed transport. Profile churn near search bounds and prove trapped-grade diagnosis across reload. |

Feed Still Bottoms to the Grease Mill. Use grease for Journal Bearings and Bitumen for Asphalt. Add transfer lines, valves, metering and pumping to gather multiple sites. [Layout](PETROLEUM.md#c2--gathering-lines) · [Orders](../src/main/resources/data/exora/recipe/grease_mill) · [Gathering](../src/main/java/exora/industry/Gathering.java) · [GatheringTest](../src/gameTest/java/exora/industry/GatheringTest.java)

#### III-C3 — Gas House

**Implemented · needs quality** · [Specification](PETROLEUM.md#c3--gas-house) · [Packages](ROADMAP.md#iii-c3)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| C2 bearings, C1 crude and still | Hand-run small blends → C4 seals, E3 tiles. Gas power elective | GasProcess and GasHouseTest cover the split and molds. Recheck heat priority, two return trays and grade switching against automated service. |

Run the Separator and Gas Dresser for gas and condensate. Reserve heat before running a Gas Engine. Blend condensate with Field Oil in the Blend Drum. Make Polymer and Synthetic Rubber in the Materials Processor before tower seals. Header Pipe and Storage Silo handle larger flows. [Gas plant](PETROLEUM.md#c3--gas-house) · [Orders](../src/main/resources/data/exora/recipe/gas_house) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [GasHouseTest](../src/gameTest/java/exora/industry/GasHouseTest.java)

#### III-C4 — Tower Yard

**Implemented · needs quality** · [Specification](PETROLEUM.md#c4--tower-yard) · [Packages](ROADMAP.md#iii-c4)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| C3 seals, trays, settled feed and earlier FE | Motor Fuel or Level II → D2, liner → C5, independent IV manifest | FieldPlan and TowerYardTest cover cuts and depot. D outlet needs cross-view regression. FuelService serves cans. No vehicle docking or durable remote order proof. |

Build the [Fractionating Tower](PETROLEUM.md#build-a-working-column) with Tray Bundles, sealed fittings and heat. Split Settled Oil into Naphtha, Field Oil and Still Bottoms. Clear all three outlets. Blend Motor Fuel for the Fuel Service Port or Motor Generator, or divert the light cut to materials. Earlier power can start the tower.

- [Controller craft](../src/main/resources/data/exora/recipe/mechanized_assembly/fractionating_tower.json) · [Cuts, blends and liner](../src/main/resources/data/exora/recipe/tower_yard) · [GasRecipe](../src/main/java/exora/industry/GasRecipe.java) · [GasProcess](../src/main/java/exora/industry/GasProcess.java) · [FuelService](../src/main/java/exora/industry/FuelService.java). Check the [industrial feeder](PETROLEUM.md#commission-an-industrial-feeder), Industrial Trunk, Industrial Meter, Feeder Breaker and Level II batteries via [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) and [FieldPower](../src/main/java/exora/energy/FieldPower.java).
- Match the D outlet to [FieldScreen](../src/main/java/exora/industry/client/FieldScreen.java), [FieldRenderer](../src/main/java/exora/industry/client/FieldRenderer.java), [models](../src/main/resources/assets/exora/models/block/field), [master](../art/petroleum/tower_yard.py), [guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/tower_yard.json) and [FieldCategory](../src/main/java/exora/compat/jei/FieldCategory.java). Exercise rotations, obstructed descent, depot and cancellation in [TowerYardTest](../src/gameTest/java/exora/industry/TowerYardTest.java), power budgets in [IndustrialPowerTest](../src/gameTest/java/exora/energy/IndustrialPowerTest.java) and codec rejection in [GasContractTest](../src/gameTest/java/exora/industry/GasContractTest.java).

#### III-C5 — Conversion Works

**Implemented · needs quality** · [Specification](PETROLEUM.md#c5--conversion-works) · [Packages](ROADMAP.md#iii-c5)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| C4 liners, C3 condensate, Bottoms | Carbon → C6. Station Oil and dispatch optional for IV | ConversionWorksTest and LoadGovernor cover conversion and paired supply. Stress alternate outputs, cancellation and inventory floors during demand changes. |

Use liners before the Compression Block and Residue Converter. Convert residue to alternative products including Carbon Inserts. Fit a Bulk Head to blend Station Oil. Use the Load Governor to pair the Station Diesel with a Gas Engine. [Conversion and dispatch](PETROLEUM.md#c5--conversion-works) · [Orders](../src/main/resources/data/exora/recipe/conversion_works) · [LoadGovernor](../src/main/java/exora/industry/LoadGovernor.java) · [ConversionWorksTest](../src/gameTest/java/exora/industry/ConversionWorksTest.java)

#### III-C6 — Power District

**Implemented · needs quality** · [Specification](PETROLEUM.md#c6--power-district) · [Packages](ROADMAP.md#iii-c6)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| C5 carbon rotor, C3 gas, rated distribution and starter supply | Scales D2, B6, E3, IV–VI. Earlier FE remains legal | DistrictDutyTest covers defined rigs. Need prolonged feeder isolation, competing loads, save skew, hall rendering and audible alarm tests. |

Use Carbon Inserts for the Turbine Rotor. Run the Gas Turbine Hall on independent feeders with Reserve Relay automatic standby. Check load management, black start and blocked byproducts. [District operation](PETROLEUM.md#c6--power-district) · [DistrictTest](../src/gameTest/java/exora/industry/DistrictTest.java) · [DistrictDutyTest](../src/gameTest/java/exora/industry/DistrictDutyTest.java)

### III-D — Road Mobility

[Road Mobility specification](VEHICLES.md) · [Implementation brief](ROADMAP.md#phase-d)

#### III-D1 — Vehicle Catalog & Identity

**Planned** · [Specification](VEHICLES.md#iii-d1--vehicle-catalog--identity) · [Packages](ROADMAP.md#iii-d1)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 families and C3 materials for bills | Profiles → D2, D3. Catalog breadth independent of E | FuelService identifies a grade. #37 Fleet sampled five hulls including Bastion. Missing class overlaps, variant validation and tuning comparisons. |

#### III-D2 — Vehicle Manufacturing

**Planned** · [Specification](VEHICLES.md#iii-d2--vehicle-manufacturing) · [Packages](ROADMAP.md#iii-d2)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4, advanced A3 tooling, C3 tires and C4 service for fuel or C3 molded stock for electric packs | C6 speeds work. B4 kits optional. Works → D6 | Assembly Bench provides order precedent. #37 VehicleWorks used common bills. Need socket checks, physical clearance and one-time placement. |

#### III-D3 — Shared Vehicle Architecture

**Planned** · [Specification](VEHICLES.md#iii-d3--shared-vehicle-architecture) · [Packages](ROADMAP.md#iii-d3)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| D1 definition and compatible deployed hull for use | Motion and custody → D4, E7, IV. Test independently of Works | LoadedBlocks guards boundaries. #37 RoadVehicle used one driver and common envelope. Replace those constraints before multiple seats, class collision or tracked motion. |

#### III-D4 — Service Infrastructure

**Planned** · [Specification](VEHICLES.md#iii-d4--service-infrastructure) · [Packages](ROADMAP.md#iii-d4)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| D3 vehicle, C4 can or charged pack | D2 provides spares. Public pumps and fleet depots optional | FuelService and charging docks support carried items. #37 field repairs do not provide bay arbitration, safe towing or live cargo settlement. |

#### III-D5 — Graphical & Audio Standards

**Proposed** · [Specification](VEHICLES.md#iii-d5--graphical--audio-standards) · [Packages](ROADMAP.md#iii-d5)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| D1 anchors and D3 state samples | Applies to each shipped D6 model and E7 derivative | DriveMotor and the yard study establish cues. #37 FleetRenderer is a reference only. Need cabin fit, material passes, suspension and camera evidence per class. |

#### III-D6 — Driving, Ownership & Fleet Gameplay

**Planned** · [Specification](VEHICLES.md#iii-d6--driving-ownership--fleet-gameplay) · [Packages](ROADMAP.md#iii-d6)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| D2 hull, D3 motion, portable D4 service | D5 feedback ships with hulls. Fleet sharing elective | #37 owner packing explored recovery. Main lacks vehicle seats, credential revocation, two-driver contention and fleet audit. Use server menu validation conventions. |

### III-E — Field Systems

[Field Systems specification](FIELD_SYSTEMS.md) · [Implementation brief](ROADMAP.md#phase-e)

#### III-E1 — Fortification & Access Security

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e1--fortification--access-security) · [Packages](ROADMAP.md#iii-e1)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 frames, actuators and relays for the gate. Add A3 panels and C3 Polymer for shutters | Passive wall independent. Powered access → E2, E6 | AssemblyMenu guards local use. #37 Outpost tried one gate. Need revocable credentials, private locker custody and safe exit. |

#### III-E2 — Surveillance, Detection & Early Warning

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e2--surveillance-detection--early-warning) · [Packages](ROADMAP.md#iii-e2)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| E1 site grants, A4 controls and FE | Reports → E3, E5, E6. No weapon needed | #37 Watch Post sampled nearby mobs. Main lacks surveillance. Need masked feeds, stale alarms and shared scan budgets. |

#### III-E3 — Automated Defensive Platforms

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e3--automated-defensive-platforms) · [Packages](ROADMAP.md#iii-e3)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| E2 sensing, A4, C3 protection stock, local policy | E4 supply for use. C6 sustains clusters. Inert tests independent | #37 Pulse Sentry tested a narrow candidate set. No main defense policy. Require safe inhibit, allowed loadouts and protection checks at resolution. |

#### III-E4 — Conventional Ordnance & Missile Systems

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e4--conventional-ordnance--missile-systems) · [Packages](ROADMAP.md#iii-e4)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A4 fixture, C3 molded goods, E1 site and operator | Hand practice independent of E3. Payloads → E3, E7, IV | #37 Pulse Tiles explored direct effects only. Missing projectile lifetime, interception, artillery scoring and cross-save settlement. |

#### III-E5 — Reconnaissance & Military Robotics

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e5--reconnaissance--military-robotics) · [Packages](ROADMAP.md#iii-e5)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| Shared local dock, E2 sensor and observer grant | E6 optional supervision. Flight-rated survey waits for IV | #37 Scout used a straight lane. Replace independent pilot inventory assumptions with dock custody, multi-stop obstruction and role checks. |

#### III-E6 — Command, Control & Defense Networking

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e6--command-control--defense-networking) · [Packages](ROADMAP.md#iii-e6)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| E1 roles, E2 reports, local FE | Add E3 inhibit and E5 recall when present. B6 only sees released telemetry | #37 Command Post polled adjacent units. Need scoped zones, command expiry, revocation and isolated audit streams. |

#### III-E7 — Ground Combat Equipment & Armored Warfare

**Planned** · [Specification](FIELD_SYSTEMS.md#iii-e7--ground-combat-equipment--armored-warfare) · [Packages](ROADMAP.md#iii-e7)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| A3 fittings, A4, C3 materials. D2–D4 for vehicles only | E4 for active fittings. Hand gear and armor need no car | Engineer equipment supplies service patterns. #37 Bastion tested wear. Missing wearable profiles, handheld families, crew arbitration, tracked service and recovery. |

#### III-E8 — Military Infrastructure & Field Operations

**Proposed** · [Specification](FIELD_SYSTEMS.md#iii-e8--military-infrastructure--field-operations) · [Packages](ROADMAP.md#iii-e8)

| Entry | Options and consumers | Evidence and next gap |
| --- | --- | --- |
| E1 security, E2 warning, supplied service yard | Combine E3–E7 for full exercise. B5 and C6 scale resupply | #37 composed a manual yard. No range controller, depot exercise, sustained resupply or peaceful fallback proof on main. |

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
