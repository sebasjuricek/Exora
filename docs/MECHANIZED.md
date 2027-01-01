# Mechanized

Steel changes the scale of work. Make precision parts in a hand-fed shop. Use belts and local controls, or take the same parts directly to [First Oil](PETROLEUM.md#c1--first-oil). See [Age III stages](PROGRESSION.md#age-iii--mechanized) for individual features and their source.

![Four lengths of steel in the refractory furnace with the slag port fitted](images/foundry/refining.png)

[Phase A audit](#phase-a-audit) · [Visual review](ART_AND_UX.md#phase-a-visual-review) · [Implementation plan](#engineering-the-shop) · [Release evidence](#release-evidence)

## Phase boundaries

| Phase | Job worth doing | Owner |
| --- | --- | --- |
| III-A · Materials and Foundry | Light a hand-fed steel shop, turn parts, route the output. | [Line](#a--materials-and-foundry) and [tooling](#engineering-the-shop) |
| III-B · Factory Networks | Find stock across stores, request a real batch, explain any shortfall. | [Factory](FACTORY.md) |
| III-C · Petroleum and Industrial Power | Survey, pump, refine and run a district. | [Six projects](PETROLEUM.md) |
| III-D · Road Mobility | Build, drive, haul, service and recover a fleet. | [Vehicles](VEHICLES.md) |
| III-E · Field Systems | Secure the yard, train a crew or supply optional defense. | [Eight stages](FIELD_SYSTEMS.md) |

Take the parts directly to C, or wire a pre-oil site in B. Operate a [robot dock](ROBOTICS.md) independently of either. A civilian can skip networks, roads, robots and all field equipment on the way to the [flight manifest](PETROLEUM.md#independent-age-iv-manifest). See the [stage dependencies](PROGRESSION.md#age-iii--mechanized) and [delivery sequence](ROADMAP.md).

The [installed Guidebook](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_overview.json) describes manual oil, labels B, D and E as planned, and gives the shared robot dock its own project. Keep registry names, recipe identities and saves independent of phase labels. [PR #37](https://github.com/sebasjuricek/Exora/pull/37) closed without merging. Its experiments inform this design and supply no installed prerequisites.

## A · Materials and Foundry

### Trace industrial materials

Press **J** in the world with a part in hand, or open **Materials** beside **Plans** in survival inventory. The shortcut can be rebound in Controls. Use the top arrows to browse steel, workshop, electrical, foundry and supply parts. Choose **Make** or **Used by**. Use left and right to page through orders grouped by station. Select an input or output to follow it, Backspace to retrace and Esc to return.

A gold corner marks several listed choices. Hover or focus the slot to see examples and component restrictions. The bottom line checks your main inventory and hotbar for one batch. It cannot see machines, offhand stock, power or tanks. The guide never spends an item, changes a selection or places an order. No book or recipe viewer is required.

For example, select a Steel Frame. With two plates and one rod the [next shortage](images/materials/frame.png) is three rods. A pack can add [another accepted rod](images/materials/substitute.png) to the frame order. Four matching rods fit one feed. Two unmatched pairs cannot share it. A Service Can still needs Exora rods. Choose Used by on a Workshop Shaft Assembly to find the dry path to an axle. Greased bearings come later.

### Form the Industrial Furnace

Stand facing a space three wide, two high and two deep. Place every fitting facing you. Use an iron pickaxe or better to recover the blocks. Press **P** in the controller or click **Map** to highlight the first problem by cell. Press P or Esc to return. Open **Plans** above the panel for a [bill and pin](CONSTRUCTION.md). The drawing uses this controller even when you opened a fitting. **K** opens the planner in the world. The Construction Setter is optional.

| Layer | Left | Center | Right |
| --- | --- | --- | --- |
| Front upper | 4 · casing | 5 · casing | 6 · casing or extra Item Port |
| Front lower | 1 · Fuel Hatch | 2 · Furnace Controller | 3 · Item Port |
| Back upper | 10 · casing | 11 · casing | 12 · casing |
| Back lower | 7 · casing | 8 · casing | 9 · casing |

Use nine Refractory Casings for a basic shop. Three crafts take 12 bricks and three Iron Pressed Plates. Give each furnace its own wall. Connect the controller to a Coal Generator through a Power Meter and Local Cable. Use the underside to leave the shield visible. The controller accepts FE on any face.

Load four ingots in **Iron**. Put one coal or charcoal in **Carbon** and a second in **Heat**. Only the last is burned on the first paid tick. Watch the shield lift as the chamber heats through 960 FE. The white notch marks the transition to refining. **A** delivers four Steel Ingots at 4,800 FE, ten seconds at 24 FE/t. Slower supply takes longer. No external heat, oil or fluid is required.

For recovery, fit an outward Item Port at cell 6 before the batch starts. **B** then delivers one Furnace Slag. Two slag, two gravel and an Iron Pressed Plate make four Industrial Flooring. Adding the port mid-heat only benefits the next batch. If a paid batch needs B, replace a missing port to resume. An empty roller bed or chute means no corresponding standard stock is available there.

For automation, feed iron and carbon into the lower Item Port and extract steel there. The Fuel Hatch takes heat fuel only. The upper port exports slag. Each works from any side. The comparator on the controller reports the fuller output.

### Turn and assemble

Make two heats. Spend two of the eight ingots on the Power Lathe. Turn four ingots into eight rods. Craft the Assembly Bench with the two remaining ingots and two rods. Use four rods for a frame and one for an actuator. Keep the spare rod as a Filter Gate sample. See [parts and costs](#machine-orders).

On the **Power Lathe**, choose the result before loading. Put steel in 01. For an axle add a Workshop Shaft Assembly in 02. The diagram below the stock follows the cutter. Hover over it for the operation or over Ports for routing. A dark lamp with a clamped part means work stopped. Check the status line, clear A for the entire result and restore power. The tool resumes at the paid position. Recheck the selected result after a pack reload or another player's change.

The two heats, four cuts, frame and actuator total **24,000 FE** with earlier parts in hand. A full Level I bank with an 8,000 FE reserve can cover this work alone. Run one station at a time on a metered feeder. The lathe and bench take up to 48 FE/t each, so use a reinforced line and bank or steam Dynamo for full speed. A Coal Generator works at half speed for these two machines.

On the **Assembly Bench**, empty your cursor and open **Orders** or press **Ctrl+F** before loading. Search for `relay` to see the Control Assembly, its four feed counts and the time at full power. Type a product name, ingredient or ID. Use ↑/↓, Page Up/Down or the wheel, then Enter or click a row. Esc backs out. The original arrows still step through orders. Another operator or a pack reload can close an obsolete list. Check the selection again.

Fill the numbered lanes in order. Faded stacks show one batch. The heading follows the reserved result and **Next** describes the current recipe. The jig holds on a power cut or redstone stop. Check the status line and actual FE/t. Leave enough room in A for the whole batch. The pickup line counts how much of the last collected lot left by hand and by port. Hover for recovery help. A is shared with other players and hoppers.

Both machines take items from above, in front or at the sides. Collect by hand, behind or below. Supply power from any side. With JEI installed, click the progress bar to open its recipes.

### Run a local line

Place a belt behind a west-facing lathe and a gate one step farther east. Look east to place both. Put a crate east of the gate and an Assembly Bench to its south, facing west. Use a rod on the empty gate. Exact matches turn right into the bench. Other cargo, including axles, goes straight. Select frames and load plates. A belt pulls up to eight items from the rear and carries them one block in ten ticks. The line waits at a full destination. No handling device draws FE.

The short arrow points downstream. The strip behind each parcel shows how many of eight places are in use. A matching gate swings its tongue toward the side roller. A **raised cross** means a stop on that route. Aim at the deck to read the count, item, direction and next action. This works without add-ons.

| Display | What to do |
| --- | --- |
| Set a sample | Use one example on the empty gate. It stays in hand. Names and components matter. |
| Full or partial | Free space at the indicated exit. An exact match still waits on its right turn. Only the remainder stays on the deck. |
| Rejected or no input | Check item, recipe and port direction. A plain wall or outward-facing port cannot receive cargo. |
| Waiting, unset or hold | Clear the next belt, set the next gate's sample or release the redstone stop. |
| Unloaded | Approach the outlet to load the other end of the route. A belt cannot load it for you. |

- Use a held stack to load a belt. Empty-hand use reports status. Sneak-use with both hands empty to retrieve cargo, then repeat on an empty gate to forget its sample. A hopper underneath can take stopped cargo.
- The 18-slot Buffer Crate serves every face. Sneak-use it empty-handed to toggle **Keep One**. The catch marked **1** is independent of the full lamp. Automatic extraction leaves one of each stack as a place marker. Players may take the last item.
- Use an Industrial Controller for totals from immediately adjacent machines and crates. Sneak-use with empty hands to toggle a redstone hold on all sides. The stop paddle latches down and the flag rises. A lever also pauses work. Comparators read crate fullness and belt occupancy.

### Recover a stopped batch

A power cut, redstone hold, full tray or broken structure preserves progress. Clear the obstruction and restore the original footprint. A job started with recovery needs its upper port back. Removing the controller, lathe or bench ends that job. Pick up queued stock, reserved ingredients and completed products. Burned heat fuel and spent energy stay spent. The controller owns the furnace's contents, so a detached hatch drops no second inventory.

![Controller panel with 2,400 FE paid and supply interrupted](images/foundry/panel.png)

**Auto** follows the first loaded recipe until a selection or reservation. A missing named recipe stays missing. Hover over the heading to see its ID, restore the pack or choose again with an arrow. **Paid** shows the locked result and energy. Faded inputs suggest the next load. Take solid items out of the trays. The panel always lists the current blocker, including when the furnace stops glowing.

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

Use the [steelmaking](../src/main/resources/data/exora/recipe/steelmaking), [turning](../src/main/resources/data/exora/recipe/turning) and [assembly orders](../src/main/resources/data/exora/recipe/mechanized_assembly) to check exact inputs. Steel can be made without the second port. The additional upper port is required to recover slag. See the [bench contract](ARCHITECTURE.md#assembly-bench-contract) before changing selection or persistence.

## Phase A audit

**Recommendation.** Keep the five stages and the hand-fed route. Make the furnace and assembly station the two major visual rebuilds. Give the lathe a credible cut under partial power and make the gate show where a parcel is stuck. Resolve two reproduced order defects before using the server state to drive new animation. No new machine is needed to get to First Oil.

Reviewed [main at 8c3add4](https://github.com/sebasjuricek/Exora/tree/8c3add4e4a77bc7481049e4a1c5ed32edf100e5b), including Electrical F. The [stage record](PROGRESSION.md#iii-a--materials-and-foundry) separates installed work from proposals. This baseline predates [A1](#iii-a1--industrial-materials) and [A2](#iii-a2--metallurgy--foundry). Visual judgments use the [shop](images/mechanized-foundry.png), [panel](images/mechanized-panel.png), source masters and shipped exports. Captures are historical. Fresh client comparisons, sound evaluation and performance measurements remain delivery gates.

[Inventory](#installed-inventory) · [Batches and integration](#material-and-power-map) · [Reproductions](#order-integrity) · [Art direction](ART_AND_UX.md#phase-a-visual-review) · [Stage plans](#engineering-the-shop) · [Release evidence](#release-evidence)

### Installed inventory

[FoundryMachines](../src/main/java/exora/industry/FoundryMachines.java) registers six blocks, one shared block entity, three menus and three process types with serializers. [Handling](../src/main/java/exora/logistics/Handling.java) adds four blocks and two entity types. Each of the ten blocks has a block item, [loot table](../src/main/resources/data/exora/loot_table/blocks), [pickaxe](../src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json) and [iron tool](../src/main/resources/data/minecraft/tags/block/needs_iron_tool.json) entry. [FoundryMaterials](../src/main/java/exora/materials/FoundryMaterials.java) adds eight simple items. The Industrial Furnace is the formed structure. There is no separate furnace item to craft.

[Grid bills](../src/main/resources/data/exora/recipe) below count occupied cells. Follow each recipe for shape. Bare IDs use Exora unless vanilla. A hash marks a tag. The last two bills share [Industrial Flooring](../src/main/java/exora/materials/IndustrialBlocks.java) with Electrical construction.

| Recipe | Grid inputs | Output |
| --- | --- | --- |
| [refractory_casing](../src/main/resources/data/exora/recipe/refractory_casing.json) | 4× brick, iron_pressed_plate | 3× refractory_casing |
| [furnace_controller](../src/main/resources/data/exora/recipe/furnace_controller.json) | 2× iron_pressed_plate, basic_circuit, 2× insulated_cable, furnace, 3× brick | furnace_controller |
| [fuel_hatch](../src/main/resources/data/exora/recipe/fuel_hatch.json) | 2× brick, iron_pressed_plate, metal_grating | fuel_hatch |
| [item_port](../src/main/resources/data/exora/recipe/item_port.json) | metal_grating, 2× iron_pressed_plate, brick | item_port |
| [power_lathe](../src/main/resources/data/exora/recipe/power_lathe.json) | 2× workshop_shaft_assembly, electric_motor, basic_circuit, 2× #c:ingots/steel, insulated_cable, 2× iron_pressed_plate | power_lathe |
| [assembly_bench](../src/main/resources/data/exora/recipe/assembly_bench.json) | 2× #c:rods/steel, crafting_table, 2× #c:ingots/steel, basic_circuit, 2× iron_pressed_plate, insulated_cable | assembly_bench |
| [belt_conveyor](../src/main/resources/data/exora/recipe/belt_conveyor.json) | 3× metal_grating, 2× #c:rods/steel, drivetrain_assembly, steel_frame | 6× belt_conveyor |
| [filter_gate](../src/main/resources/data/exora/recipe/filter_gate.json) | linear_actuator, 2× metal_grating, control_assembly | 2× filter_gate |
| [buffer_crate](../src/main/resources/data/exora/recipe/buffer_crate.json) | 2× chest, steel_frame | 2× buffer_crate |
| [industrial_controller](../src/main/resources/data/exora/recipe/industrial_controller.json) | control_assembly, 2× insulated_cable, control_relay, iron_pressed_plate | industrial_controller |
| [industrial_flooring](../src/main/resources/data/exora/recipe/industrial_flooring.json) | 4× tailings_aggregate, iron_pressed_plate | 4× industrial_flooring |
| [slag_flooring](../src/main/resources/data/exora/recipe/slag_flooring.json) | 2× gravel, 2× furnace_slag, iron_pressed_plate | 4× industrial_flooring |

The [seven core orders](#machine-orders) produce the eight items, including conditional slag. [FoundryKind](../src/main/java/exora/industry/FoundryKind.java) assigns 24/48/48 FE/t. [FoundryRecipe](../src/main/java/exora/industry/FoundryRecipe.java) sorts by full ID. Preserve `steelmaking/steel_ingot`, `turning/01_steel_rod`, `turning/02_driven_axle` and the four numbered `mechanized_assembly` IDs ending in `01_steel_frame`, `02_linear_actuator`, `03_control_assembly` and `04_drivetrain_assembly`. New IDs can change the default order. Test sorted selection after pack replacement.

| Stock | Installed role and boundary |
| --- | --- |
| `steel_ingot`, `furnace_slag` | Four iron from `#c:ingots/iron` and two separate `#minecraft:coals` charges. Only slag uses recovery. Two slag plus two gravel and one plate substitute for the tailings route to the same floor. Neither floor is a steel prerequisite. |
| `steel_rod`, `driven_axle` | A short cut yields a pair of rods. A separate cut fits a Workshop shaft for a driven part. Both use [tagged steel](../src/main/resources/data/c/tags/item/ingots/steel.json). The shaft distinguishes an axle from another rod. |
| `steel_frame`, `linear_actuator` | Load path and linear travel. Both take [tagged rods](../src/main/resources/data/c/tags/item/rods/steel.json). An actuator has a shaft, plate and wire. A frame needs plates but no motor. |
| `control_assembly`, `drivetrain_assembly` | Relay logic on a tagged ingot versus powered rotation from an axle, motor, coil and tagged rod. Both enter the Pumpjack and have distinct local uses. |

**Installed process contract.** The [layouts](../src/main/java/exora/core/MachineMenu.java) each hold five slots. Steelmaking needs three ordered parts and a secondary output in data. Turning and assembly accept one to four parts and one output. Default turning uses at most two feeds. The diagram takes the lower row only when those two lanes are unused and empty. Keep [BatchStock](../src/main/java/exora/industry/BatchStock.java) count and component checks. The [shared entity](../src/main/java/exora/industry/FoundryEntity.java) accepts FE from any face up to live demand with one tick of buffer and no energy export. Separate input and output access follows [AssemblyView](../src/main/java/exora/industry/AssemblyView.java) on lathe and bench. Reservations separate queued stock from paid inputs. A redstone hold stops processing while players retain physical recovery.

**Shared capacity.** The installed catalog contains one steelmaking, two turning and **29 assembly** JSON orders. The four core bench orders and the following 25 orders use the same menu, slots, reload path and output. Even a dry change to A4 has this test surface. Each link below is relative to [mechanized_assembly](../src/main/resources/data/exora/recipe/mechanized_assembly). Inputs retain slot order. Counts of one are implicit.

| Result and recipe | Load in order | FE |
| --- | --- | ---: |
| [blend_drum](../src/main/resources/data/exora/recipe/mechanized_assembly/blend_drum.json) | journal_bearing, steel_frame, electric_motor, control_assembly | 2,880 |
| [bulk_head](../src/main/resources/data/exora/recipe/mechanized_assembly/bulk_head.json) | conversion_liner, journal_bearing, linear_actuator | 2,880 |
| [compression_block](../src/main/resources/data/exora/recipe/mechanized_assembly/compression_block.json) | 2× conversion_liner, drivetrain_assembly, 2× seal_ring, steel_frame | 4,800 |
| [field_engine](../src/main/resources/data/exora/recipe/mechanized_assembly/field_engine.json) | steel_frame, electric_motor, 2× wound_coil, basic_circuit | 2,880 |
| [field_still](../src/main/resources/data/exora/recipe/mechanized_assembly/field_still.json) | 2× steel_frame, control_assembly, electric_motor, 3× iron_pressed_plate | 2,880 |
| [fractionating_tower](../src/main/resources/data/exora/recipe/mechanized_assembly/fractionating_tower.json) | 3× steel_frame, 2× seal_ring, control_assembly, 2× lined_case | 5,760 |
| [fuel_service_port](../src/main/resources/data/exora/recipe/mechanized_assembly/fuel_service_port.json) | seal_ring, lined_case, basic_circuit, glass | 2,880 |
| [gas_dresser](../src/main/resources/data/exora/recipe/mechanized_assembly/gas_dresser.json) | journal_bearing, electric_motor, 2× ceramic_insulator, control_assembly | 2,880 |
| [gas_engine](../src/main/resources/data/exora/recipe/mechanized_assembly/gas_engine.json) | 2× journal_bearing, drivetrain_assembly, control_assembly, 3× wound_coil | 2,880 |
| [gas_turbine_hall](../src/main/resources/data/exora/recipe/mechanized_assembly/gas_turbine_hall.json) | 4× steel_frame, 2× control_assembly, 6× wound_coil, 2× lined_case | 5,760 |
| [grease_mill](../src/main/resources/data/exora/recipe/mechanized_assembly/grease_mill.json) | steel_frame, electric_motor, 2× iron_pressed_plate, basic_circuit | 2,880 |
| [16× header_pipe](../src/main/resources/data/exora/recipe/mechanized_assembly/header_pipe.json) | 16× line_pipe, 2× seal_ring, iron_pressed_plate | 1,920 |
| [2× journal_bearing](../src/main/resources/data/exora/recipe/mechanized_assembly/journal_bearing.json) | 2× bearing_grease, 2× steel_rod, formed_case | 1,920 |
| [level_ii_battery_cell](../src/main/resources/data/exora/recipe/mechanized_assembly/level_ii_battery_cell.json) | formed_case, ceramic_insulator, 2× electrical_contact, polymer | 1,920 |
| [load_governor](../src/main/resources/data/exora/recipe/mechanized_assembly/load_governor.json) | 2× industrial_meter, control_assembly, 2× capacitor, lined_case | 2,880 |
| [materials_processor](../src/main/resources/data/exora/recipe/mechanized_assembly/materials_processor.json) | steel_frame, basic_circuit, electric_motor, 2× iron_pressed_plate | 2,880 |
| [motor_generator](../src/main/resources/data/exora/recipe/mechanized_assembly/motor_generator.json) | drivetrain_assembly, lined_case, control_assembly, 3× wound_coil | 2,880 |
| [pumpjack](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json) | steel_frame, linear_actuator, control_assembly, drivetrain_assembly | 2,880 |
| [residue_converter](../src/main/resources/data/exora/recipe/mechanized_assembly/residue_converter.json) | compression_block, 2× steel_frame, control_assembly, 2× lined_case | 5,760 |
| [separator](../src/main/resources/data/exora/recipe/mechanized_assembly/separator.json) | 2× journal_bearing, drivetrain_assembly, steel_frame, control_assembly | 2,880 |
| [station_diesel](../src/main/resources/data/exora/recipe/mechanized_assembly/station_diesel.json) | compression_block, 2× steel_frame, control_assembly, 4× wound_coil | 5,760 |
| [storage_silo](../src/main/resources/data/exora/recipe/mechanized_assembly/storage_silo.json) | 2× steel_frame, 2× seal_ring, glass, control_assembly | 2,880 |
| [transfer_station](../src/main/resources/data/exora/recipe/mechanized_assembly/transfer_station.json) | journal_bearing, electric_motor, basic_circuit, 2× iron_pressed_plate | 2,880 |
| [2× tray_bundle](../src/main/resources/data/exora/recipe/mechanized_assembly/tray_bundle.json) | 2× metal_grating, 2× seal_ring, 2× lined_case | 2,880 |
| [turbine_rotor](../src/main/resources/data/exora/recipe/mechanized_assembly/turbine_rotor.json) | 2× carbon_insert, 2× driven_axle, 2× journal_bearing, 4× steel_rod | 5,760 |

**Other direct consumers.** These nine grid recipes outside the shop use A stock. The distinction between a literal `steel_rod` and a tag matters to packs. Do not broaden downstream inputs as a side effect of changing A1.

| Recipe | Grid inputs | Output |
| --- | --- | --- |
| [industrial_trunk](../src/main/resources/data/exora/recipe/industrial_trunk.json) | 4× reinforced_cable, 2× steel_rod, 2× polymer | 8× industrial_trunk |
| [level_ii_battery_bank](../src/main/resources/data/exora/recipe/level_ii_battery_bank.json) | 4× level_ii_portable_battery (zero charge), control_assembly, steel_frame, 2× industrial_trunk | level_ii_battery_bank |
| [line_pipe](../src/main/resources/data/exora/recipe/line_pipe.json) | 2× iron_pressed_plate, steel_rod | 16× line_pipe |
| [seal_ring](../src/main/resources/data/exora/recipe/seal_ring.json) | 2× synthetic_rubber, steel_rod | 4× seal_ring |
| [service_can](../src/main/resources/data/exora/recipe/service_can.json) | 2× steel_rod, 2× glass, 2× iron_pressed_plate | service_can |
| [stop_valve](../src/main/resources/data/exora/recipe/stop_valve.json) | 2× line_pipe, steel_rod, redstone | 2× stop_valve |
| [storage_tank](../src/main/resources/data/exora/recipe/storage_tank.json) | 2× iron_pressed_plate, glass, steel_rod | storage_tank |
| [tank_switch](../src/main/resources/data/exora/recipe/tank_switch.json) | steel_rod, control_relay, glass | tank_switch |
| [works_section](../src/main/resources/data/exora/recipe/works_section.json) | 2× iron_pressed_plate, steel_rod | 12× works_section |

### Material and power map

~~~text
iron or copper → ingot → I hand plates or II electric forming → shafts, cases, wire and controls
    ↳ II optional crushing → smelt crushed stock → ingot     ↳ tailings → aggregate → flooring
I + II parts and power → A2 heat → A3 turn → A4 assemble → C1 well and still ← II survey
                           ↳ slag → flooring     ↳ A5 local handling, elective
A1 defines these materials across the line. No work order consumes a stage unlock.
C1 bottoms → C2 grease → A4 journal bearings → C3 machinery → C4 tower → IV supply
A4 → proposed B desk or independent robot dock       C4 → elective C5 conversion → C6 district
A4 + proposed heavy A3 profiles → proposed D bodies and E fixtures
~~~

| Boundary | Installed evidence and design consequence |
| --- | --- |
| Acquisition and forming | [Crushing](../src/main/resources/data/exora/recipe/crushing) takes one raw iron or copper to two crushed units and one Tailings for 960 FE. [Smelt](../src/main/resources/data/exora/recipe/smelting) each to an ingot. Direct acquisition still works. Keep both the hammer → blank → [four-work press](../src/main/resources/data/exora/recipe/pressing/iron_plate.json) and [640 FE electric plate](../src/main/resources/data/exora/recipe/electric_pressing) paths. A2 upgrades ingots. A second ore multiplier or mandatory crusher would duplicate II. |
| Fabrication | A [shaft](../src/main/resources/data/exora/recipe/workshop_shaft_assembly.json) combines iron plate, nugget and wood rod. Formed Case uses a plate and nugget. [Wire Mill](../src/main/resources/data/exora/recipe/wire_drawing/copper_wire.json) draws six wires per copper plate. [Electronics](../src/main/resources/data/exora/recipe/electronics_assembly) combines strips and wire into contacts, then circuits, coils and relays. [Motor](../src/main/resources/data/exora/recipe/electric_motor.json) uses coil, shaft and Formed Case. Keep the construction Iron Casing distinct from this part and from a petroleum Lined Case. |
| Supply and return | [Coal](../src/main/java/exora/energy/CoalGeneratorEntity.java) supplies up to 24 FE/t. [Local / reinforced / industrial routes](../src/main/java/exora/energy/LocalPowerGrid.java) rate 32 / 128 / 256. [Level I](../src/main/java/exora/energy/BatteryBankEntity.java) stores 32,000 FE at up to 64 FE/t. Respect reserves, fuse settings, shared segments, rear terminals on sources and real meter readings. Three simultaneous full draws total 120 FE/t. One 64 FE/t source cannot sustain them even on reinforced cable. Stage loads or add supply. |
| Steam and heat | Water pump → boiler → steam pipe → [engine](../src/main/java/exora/energy/SteamEngineEntity.java) → aligned [Dynamo](../src/main/java/exora/energy/DynamoEntity.java) can supply up to 64 FE/t. Hand-driven output has a separate 16 FE/t limit. Preserve steam accounting upstream. A uses item and FE capabilities only. Carbon, spent solid heat and electric work have different roles. A pipe, molten tank, coolant or petroleum burner would add startup cost without a current second use. |
| Construction | [FurnacePlan](../src/main/java/exora/industry/FurnacePlan.java) revision 1 supplies cells, rotation and placement order to [ConstructionWork](../src/main/java/exora/industry/ConstructionWork.java) and [FurnaceStructure](../src/main/java/exora/industry/FurnaceStructure.java). Keep identically numbered manual, pin, setter and panel views. The setter is installed and optional. [Status Indicator](../src/main/java/exora/energy/StatusIndicatorBlock.java) reads the machine's lit bit. Never reuse it for residual warmth or an idle warning. |

**Worked example from recipe costs.** Two heats, four rod cuts, a frame and an actuator cost 2 × 4,800 + 4 × 1,920 + 2,880 + 3,840 = 24,000 FE with earlier parts ready. Serial work at rated draw takes 700 ticks (35 s), or 1,000 ticks (50 s) at steady 24 FE/t, ignoring loading and transfer. On the next heat spend one ingot on controls and one on an axle. Combine the axle with the spare rod, coil and motor for the drive. All four assemblies now make one Pumpjack. This adds 4,800 + 2,880 + 2,880 + 4,800 + 2,880 = **18,240 FE** and leaves two ingots, assuming no handling diversion. Reserve two more frames, a control, a motor and three plates for the still. Avoid spending the only frame on belts when teaching this route.

[check_petroleum.py](../tools/check_petroleum.py) instead reports **46,400 FE** including earlier electrical fabrication from blanks for the shop through frame and actuator, and **104,160 FE** for its separate First Oil kit with scanner, Pumpjack, 22 Works Sections requested, heater, still and can. These are different shopping lists. Do not add them as a minimum or present either as operating power.

### Petroleum and later users

- **Preserve C1 independence.** The [survey](ELECTRICAL.md#field-surveying) and ordinary FE precede oil. A4 delivers the controllers. Two grid batches yield 24 sections. Carry a can and use charcoal. [Raw distillation](../src/main/resources/data/exora/recipe/raw_field_oil.json) pays 5,760 FE at 24 FE/t for 1,000 mB crude → 400 Field Oil + 600 Still Bottoms. At the [default profile](../src/main/resources/data/exora/exora_profiles/overworld.json) 400 mB can return 32,000 FE through the Field Engine. It cannot bootstrap its own first batch.
- **Keep processing in C.** [FieldWorks](../src/main/java/exora/industry/FieldWorks.java), [FieldUnit](../src/main/java/exora/industry/FieldUnit.java), [FieldSave](../src/main/java/exora/industry/FieldSave.java) and [Petroleum](../src/main/java/exora/materials/Petroleum.java) own vessels, grades, routes, credits and recovery. C2 Grease Mill uses bottoms before any bearing. Two grease, two literal rods and one Formed Case buy two bearings on A4. Typed pipes, storage and Transfer Station can follow. A3 basic turning cannot require a bearing made on its downstream bench.
- **Protect C3–C6.** Separator and Gas Dresser lead to gas heat, generation and feedstock. Polymer and rubber support Level II equipment, lined cases and seals. The [tower](PETROLEUM.md#c4--tower-yard) adds motor fuel, service and the independent IV supply route. [Conversion](PETROLEUM.md#c5--conversion-works) and [district](PETROLEUM.md#c6--power-district) reuse drives, compression blocks and rotors. Their dispatch and reserve logic stays local. The [service kit and brush](ROADMAP.md#iii-c-conv-03) and [shift display](ROADMAP.md#iii-c6) remain proposals. Neither should become a dry shop dependency.
- **Future interfaces.** [Factory](FACTORY.md) may request one admitted lot or read a stationary crate. [Robotics](ROBOTICS.md) can start separately. [Vehicles](VEHICLES.md) need a panel and drivetrain application before expensive profiling tools earn their place. [Field Systems](FIELD_SYSTEMS.md) can consume fitted panels and service jigs later. These are design consumers. No remote authority, mobile tasks, vehicle builds or field gate belong in the manual acceptance route.

### Order integrity

The following are historical reproductions on NeoForge 21.1.268. [A2](#iii-a2--metallurgy--foundry) repairs both paths. They describe specific paths, not arbitrary save loss or item duplication. The diagnostic used real entities, `saveWithoutMetadata` and `loadWithComponents` in one server process. The external supply followed the fixture pattern in [ExternalPowerTest](../src/gameTest/java/exora/energy/ExternalPowerTest.java).

1. **Unset becomes named.** Place each kind untouched, inspect `read(5)`, save, load and repeat. All three start at index 0 without `Selection`. After the first load each reports −1. The next save contains `minecraft:` and reloading retains −1. Lathe and bench report `NO_RECIPE`. The unformed furnace reports `INCOMPLETE` first. [FoundryEntity.loadAdditional](../src/main/java/exora/industry/FoundryEntity.java) parses the absent string, while `selected()` defaults only on null. Include the bench in HEAT-01. Preserve absent state on read and write. Test explicit missing pack IDs independently. Decide how to recover an already persisted empty path without erasing pack intent. Offer deliberate reselection for ambiguous records.
2. **Selection changed during FE pull.** Put one ingot into an untouched lathe with rods selected. Supply 48 FE via a neighboring test capability. During actual extraction call `stepRecipe(1, 1)` once. Run one server work step. Saved `Job.Recipe` was `exora:turning/02_driven_axle` with **two rods**, 1,920 FE cost, 48 spent and just the ingot reserved. The general start check uses the prior recipe. The extra post-pull identity check is bench-only. A changed furnace order needs a custom two-order pack to exercise this path. No furnace callback failure was demonstrated.

**Required repair design.** In `FoundryEntity.work` bind resolved ID, recipe generation, current owner, facing, recovery choice and job before calling external handlers. After return recheck these, holds, structure, counted inputs and both output capacities before reserving or advancing. Pass the bound ID into reservation. Record legitimately received FE once in the surviving buffer, never as payment for a rejected start. Exercise removal and recursive push separately. Keep paid [FoundryOrder](../src/main/java/exora/industry/FoundryOrder.java) v1 terms authoritative. Never infer a more valuable output from an inconsistent label. Show paid result separately from the next recipe. Preserve unsupported records for review.

The furnace keeps index steps with [MachineMenu](../src/main/java/exora/core/MachineMenu.java) identity checks. Since TOOL-01 the lathe and bench both require a [session, instance and revision](../src/main/java/exora/industry/AssemblyMenu.java). See the A2 and A3 results below for the callback and recovery coverage.

## First builds

The installed shop must reach the existing Pumpjack and Field Still with no network, robots or petroleum-derived parts. The [Setter](../src/main/resources/data/exora/recipe/construction_setter.json), steel shop and oil installation already have recipes. The desk, network fittings and mobile dock below are trials for proposed systems.

| Make first | Obtain without the product being made | Deliberately excluded |
| --- | --- | --- |
| Local reader, pair of transfer clips, insulated line | Electrical bench or grid with iron, basic circuits, wire, redstone, paper, string and ceramic. Connect existing chests. | Steel crate, software, robot, motor fuel |
| [Construction Setter](CONSTRUCTION.md) | Grid with Electric Motor, Iron Pressed Plate, Workshop Shaft Assembly, Basic Circuit and empty Level I Battery Cell. Charge on a normal dock. | Building a multiblock, a powered setter or a high-tier charger |
| Furnace, lathe and bench | Reserve two four-steel heats. Two ingots for the lathe, one for the bench’s two rods and two for its body leave three. Turn those into six rods. Spend four on a frame and one on an actuator. A third heat provides steel for controls and an axle. Reuse the spare rod in the drivetrain after sampling. | Automated delivery, journal bearing, alloy from off-world |
| Desk, shelf coupler and item bus | Frame and Control Assembly for the desk with built-in crafting. Use the [dry bills](FACTORY.md#iii-b1--network-foundations) for the coupler and data cable. Use an ordinary chest for immediate stock access. | Folio, remote terminal or powered transport route |
| Rack, folio, access terminal and transfer fittings | Rods and motor for a rack. Contact strips, circuit, glass and ceramic for a folio. Reuse glass, circuit and contacts for a terminal. Use the same coupler in transfer fittings and landing trays. Hand-feed all first builds. | Storage module, digital-only template, petroleum plastic or rubber |
| Recipe interface, simple workcell, dock and robot | Actuator, relay, steel frame, dry shaft, circuit and motor. Fit Level I pack and charge locally. Farm, courier, prospector and builder fittings use seeds or ordinary tools, crate, scanner or setter respectively. | Autocrafting, expedition loot, Level II, road chassis, flight sensors |
| First oil installation | Use the [installed bills](PETROLEUM.md#c1--first-oil), electrical controls and hand-fed steel assemblies. Optional future staging may use clips and couplers. | Oil-derived grease, wet seals, new power source, factory hardware or successful robot mission |

Use a read-only process face for optional telemetry. No network fittings enter the [Pumpjack recipe](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json). Keep the same independence in reverse. A working desk and a basic dock should need neither oil nor successful automated production.

**Energy.** Trial the minimal desk with one rack and one active link at up to 8 FE/t combined before transfer fees. A 24 FE/t coal source leaves 16 FE/t for a bench on a 32 FE/t run. A 3,840 FE order at that sustained remainder takes at least 240 ticks. Machine ratings are ceilings. Test partial supply and time-sliced charging without a perpetual brownout. A Level I bank can charge between jobs. A 48 FE/t bench at full rate needs stronger supply and wiring. Keep II's batteries at Level I. III-C introduces Level II from molded stock, then IV–VIII introduce III–VII. A battery level does not guarantee a route rate.

## Verify the shop

Run [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) for rotation, unloaded ports, heat and output pressure. Use [AssemblyContractTest](../src/gameTest/java/exora/industry/AssemblyContractTest.java) for viewer, reload and recovery and [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java) for gate cargo and crate reserves. Exercise the same build manually before adding [construction assistance](CONSTRUCTION.md).

## Optional equipment

Proposed set. Ordinary equipment remains usable. A material upgrade alone does not provide rated life support.

| Age and set | Manufacturing and inputs | Trade-off and upkeep |
| --- | --- | --- |
| III · Foundry Steel | Use the Power Lathe for forged heads, the Mechanical Press for armor panels and the Assembly Bench for Workshop fittings and straps. | Passive durability and work stability. Weight costs sprint and climbing agility. Service at the Assembly Bench with steel stock. |

| Set | Pickaxe | Axe | Shovel | Hoe | Sword |
| --- | --- | --- | --- | --- | --- |
| Foundry Steel | Longer wear life in stone | Durable timber and beam work | Shift more aggregate per service interval | Work packed soil with low wear | Stable guard while walking |

| Set | Helmet | Chestplate | Leggings | Boots |
| --- | --- | --- | --- | --- |
| Foundry Steel | Wear-resistant visor | Passive bump protection | Stable lifting stance | Traction on factory floors |

## Engineering the shop

[III-A1 Industrial Materials](#iii-a1--industrial-materials) · [III-A2 Metallurgy & Foundry](#iii-a2--metallurgy--foundry) · [III-A3 Precision Machining](#iii-a3--precision-machining) · [III-A4 Industrial Assembly](#iii-a4--industrial-assembly) · [III-A5 Mechanical Handling](#iii-a5--mechanical-handling)

**Why five stages.** A1 owns material meaning and substitutions across the shop. A2 owns one thermal batch, A3 the shape of a part, A4 the fit of several parts, and A5 custody during movement. Each has a different failure and recovery test. Merging A3 and A4 would hide the dry lathe bootstrap. Making A5 mandatory would force players to spend their first drive on transport. Keep the stage boundaries, package IDs and [dependencies](ROADMAP.md#phase-a). The order below prioritizes the installed line. Apply the [visual review](ART_AND_UX.md#phase-a-visual-review) and [release evidence](#release-evidence) to every stage. **Required** means required for this proposed overhaul. **Optional** proposals need a demonstrated use and an owner decision before production.

### III-A1 · Industrial Materials

**MAT-01 · implemented in this change.** The [native guide](#trace-industrial-materials) connects the [eight stocks](#installed-inventory) to Workshop, Electrical and the hand-fed shop. [MaterialOrders](../src/main/java/exora/industry/MaterialOrders.java) reads the synchronized recipes. It covers shaped and shapeless crafting, smelting, both presses, Electrical production, foundry work, bearing grease and the Materials Processor. It omits service operations that return a particular supplied tool. Fluid amounts are supplied requirements. No tank is queried. The [screen](../src/main/java/exora/industry/client/MaterialsScreen.java) refreshes when recipes are replaced. Examples come from the loaded ingredients. A single listed example need not imply a literal recipe.

The guide tests actual ingredient predicates. A grid can match independent variants in separate cells. Machine feeds combine only stacks with identical components, capped at one stack per lane. The assignment counts carbon and heat separately. The frame uses `#c:rods/steel`, the lathe uses `#c:ingots/steel` and the Level II bank needs four zero-charge packs. Existing costs, tags, recipes and machine acceptance stay authoritative.

[Stock models and machine poses](ART_AND_UX.md#industrial-materials) share the same art. The bench reports a transient stock profile from a paid order. An unrecognized output has no display part. The five slots, stored orders and selection messages stay unchanged. Use matching client and server builds to see the profile.

**Regression coverage.** [WorkshopRouteTest](../src/gameTest/java/exora/industry/WorkshopRouteTest.java), [FoundryCraftingTest](../src/gameTest/java/exora/industry/FoundryCraftingTest.java) and [reachability](../tools/check_progression.py) exercise the dry route, first consumers, both flooring bills, counted feeds, grid counts and invalid bearings, cells and packs. [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) runs the powered orders. [MaterialsStudy](../src/gameTest/java/exora/client/MaterialsStudy.java) adds and removes substitutes with the guide open, checks both sides and restarts with an interrupted frame. See [fixture commands](ART_AND_UX.md#industrial-materials).

**Optional · MAT-02.** Defer [workwear](#optional-equipment) until TOOL-02 has an actual use. Decide which press makes its panels before adding recipes. The earlier Mechanical Press proposal would duplicate forming responsibilities if these are heavy sheets. Keep ordinary tools and II Engineer equipment useful. Do not add fastener intermediates.

Organize by duty. Iron Pressed Plates skin equipment. Copper connects it. Brick and Refractory Casing bound furnace heat. An Iron Casing houses dry machinery. Lined Cases serve petroleum. A Steel Frame carries either housing. Use bill inputs directly unless a player can independently store, fit or service the result.

| Need | Source and substitution rule | First consumer |
| --- | --- | --- |
| Shafts and gears | Workshop Shaft Assembly includes ordinary journals. Add steel at the lathe for a Driven Axle. The Drivetrain Assembly packages gearing and a motor. | First pumps and cutters run dry. Avoid inventories of pins and generic gear tiers. |
| Continuous rotation | [Journal Bearings](PETROLEUM.md#fabrication-stock) use C2 grease. A fitted drive below adds precision gearing. | Truck, rotary equipment and rotor service. Never gate the first mill on grease. |
| Motion and control | Linear Actuator for travel, Control Assembly for logic. Accept tagged bulk metals. Match rating, wear and charge on installed parts. | Bed lift, steering, gates and consoles. |
| Flat stock | Form heavy sheets and cut fitted panels in A3. | Road skins, garage, range and pressure test tooling. Later Hangar jigs can reuse the cutter with light stock. |

In native help, **Used by** lists stations and first unmet ingredients. Return worn tools with exact components. Keep optional Foundry Steel workwear separate from [field armor](FIELD_SYSTEMS.md).

### III-A2 · Metallurgy & Foundry

**HEAT-01 and HEAT-02 implemented.** The [original review](#order-integrity) found two distinct risks. Loading an unselected station could convert absence into a named order. Changing a selection during external extraction could attach a different name to the old terms. The new tests reproduced both before the repair. They cover the shared station code and a second steelmaking order installed only during the test.

**Admission and recovery.** [FoundryEntity](../src/main/java/exora/industry/FoundryEntity.java) keeps absence through save and reload. Even a previously saved `minecraft:` remains an explicit selection until the player chooses again. A pull binds the catalogue, recipe, controller, facing, revision, input changes and recovery choice. A recursive push is refused. After an external callback, recheck the structure, hold, output room and stock. A rejected start leaves legitimately delivered FE in the surviving one-tick buffer. A replacement controller inherits nothing. The first accepted payment reserves iron and carbon, burns the separate heat item and fixes the two returns. A full output stalls the entire batch.

**What changed at the wall.** The old narrow lit strip and identical port arrows obscured the difference between a working furnace and a stopped or disconnected one. A [rising shield, lined throat, roller return and raised chute](ART_AND_UX.md#industrial-furnace) now show where the work happens. The first fifth remains paid progress. A stopped charge shows dim stock. Opening the native map locates a fault, and the full drawing can be pinned for a repair. Neither inspection consumes stock.

#### A2 cross-stage dependencies

| Connected system | Contract and consequence |
| --- | --- |
| I and II shop, acquisition and steam | Ordinary smelted iron or crusher-assisted iron, pressed plates, brick, circuit and cable still bootstrap [the four blocks](#installed-inventory). Steelmaking upgrades ingots. Ore doubling stays in II. Coal Generator, bank or steam Dynamo can supply the controller. The furnace draws up to 24 FE/t on any face. No steam line enters the wall. |
| II-F construction | Same [revision 1](../src/main/java/exora/industry/FurnacePlan.java), two bills, all four facings and 12 full cells. One physical hatch, one controller, one or two ports. The controller owns the only stock. The Setter spends 40 FE per placed fitting, independently of furnace FE. A repair drawing remembers the promised upper port even while it is absent. |
| A1 materials | Preserve the counted iron tag and two independent coal ingredients, steel, optional slag and both flooring routes. J still traces first uses. The tray renderer borrows the A1 stock models and exposes no item handler. |
| A3 and A4 | Leave the dry rod pair, Driven Axle, bench bootstrap and all 29 assembly orders in place. They share the corrected load and payment checks. The new paid preview follows the saved result even if a pack changes. Existing bench session, instance and revision checks remain in force. |
| A5 handling | [Stateless fittings](../src/main/java/exora/industry/FurnacePort.java) still expose lower lanes 0 and 1 for charge and 2 for steel, upper lane 0 for slag, and a heat-only hatch. Use any side. A comparator reads the fuller tray after both returns commit. Hand collection remains possible. |
| C and later manufacturing | Frames, controls and drives still feed the [manual oil route](PETROLEUM.md#c1--first-oil). No diesel, lubricant or molten prerequisite. Existing steel parts remain available to later consumers. Vehicle bodies and new alloys stay outside this stage. |

**Compatibility.** Keep block, item, tag, recipe, menu and block entity IDs, existing job v1 terms and energy costs. No rebuild or world conversion. Never recalculate a paid result from its name. Newly registered subtitled sounds and the public face need matching installations for the full presentation. [FoundryMenu](../src/main/java/exora/industry/FoundryMenu.java) adds an optional, viewer-only return message. Old wide fields and assembly and Setter actions retain their formats. The client sends no new authority. The diagram cannot bypass placement checks. Back up existing worlds before changing builds.

**Evidence.** [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) covers 936 and 960 FE, an interrupted metered burn, late or lost recovery, output pressure, rotation, load boundaries and teardown. [ExternalPowerTest](../src/gameTest/java/exora/energy/ExternalPowerTest.java) changes selection, removes a port and replaces a controller inside extraction. [ConstructionTest](../src/gameTest/java/exora/industry/ConstructionTest.java) compares all eight layouts and runs one complete heat with each Setter bill. [FoundryStudy](../src/gameTest/java/exora/client/FoundryStudy.java) repairs a half-paid heat in game and finishes it after process restart.

**Equipment decision.** A dry steel heat has one standard feedstock and one optional byproduct. An extra blast furnace, molten transport or casting station would repeat the same operation or force an oil detour before the first lathe. Keep solid returns and the current throughput. Revisit casting when several distinct shapes need it.

Use the [aisle diagram](#form-the-industrial-furnace) as preview and fault map. Before committing, bind rotation, loaded fittings, upper port choice, inputs and output space. Recheck after an external FE callback. Consume heat once at first progress. A late port cannot add slag. Show carbon and heat separately even when both take charcoal.

~~~text
incomplete → fitted → ready → heating (first 960 FE) → working → settle both trays
                  ↑             ↘ hold at paid amount ↗              ↓
                  └────────────── next charge ←──────────────────────┘
~~~

The work-only ceiling is six heats or 24 ingots/minute before transfer delays. Compare parallel shells with dedicating one to slag. An auxiliary port buys flooring at the cost of another outlet. Show **B full · clear upper output**, **missing 6 · refit port** or **waiting for loaded wall**. Never skip a blocked recovery output. An optional service view would show order, paid/total FE, last ten batch durations and full tray time using a bounded ring of loaded work. Retain present teardown rules.

### III-A3 · Precision Machining

**TOOL-01 · Power Lathe.** The old tool loop ran on time whenever lit, carried a permanent bar and used the same travel for both cuts. The picker could address a position in a list after the list changed. The [new mechanism](ART_AND_UX.md#precision-machining) takes its profile from the reserved result and its travel from the fraction of the bill actually spent. A [keyed request](ARCHITECTURE.md#assembly-bench-contract) binds the operator, open menu and live lathe to the current catalog. An obsolete choice leaves the order alone. The furnace retains its own panel and plan.

| Dry order | Stock and operation | Return A | FE | Paid ticks at 48 / 24 FE/t |
| --- | --- | --- | --- | --- |
| [Size and part](../src/main/resources/data/exora/recipe/turning/01_steel_rod.json) | 1 × `#c:ingots/steel` across the whole bed, retract and part at center | 2 Steel Rods together | 1,920 | 40 / 80 |
| [Fit axle](../src/main/resources/data/exora/recipe/turning/02_driven_axle.json) | 1 × `#c:ingots/steel` and 1 Workshop Shaft Assembly, turn the two lands clear of the central hub | 1 Driven Axle | 2,880 | 60 / 120 |

A clamped blank represents the real reservation. No collectible billet, scrap roll or tool fee intervenes. Each operation finishes once. A return with space for only one rod blocks admission and also stops a cut already in progress. Removing the block refunds the reserved ingredients under the existing rules. An outage, signal or obstruction preserves the job. The machine stays a single block in all four orientations.

#### A3 cross-stage dependencies

| System | Contract and reason |
| --- | --- |
| Workshop, Electrical and steam | Keep the early presses for plate and shaped fittings. The lathe needs a motor, circuit, cable, two shafts, two pressed plates and two steel. It accepts FE from any face up to 48 per tick. A 24 FE/t source doubles paid time. Stored power and the Dynamo work through the same interface. No direct steam, heat or liquid connection. |
| A1 and A2 | Tagged ingots keep pack substitutions and the Materials guide useful. One heat gives four steel. Two build the lathe, leaving stock for both cuts with other parts on hand. A separate mill or a required bench fixture here would add a step or break startup. The [two-heat bill](#turn-and-assemble) instead prioritizes the bench and first frame. The Construction Setter still builds or repairs the furnace. A single-place lathe has no multiblock plan. |
| A4 and A5 | Rods build the first bench and go into frames, actuators and drives. The [drive](../src/main/resources/data/exora/recipe/mechanized_assembly/04_drivetrain_assembly.json) takes an axle, motor, coil and rod. One drive supplies a run of six belts with the remaining ingredients. Feed the lathe from above, the front or either side. A blocked rear belt leaves the bottom available. Handling stays optional. |
| Petroleum and later work | Rods also go into pipes, seals and journal bearings. The [turbine rotor](../src/main/resources/data/exora/recipe/mechanized_assembly/turbine_rotor.json) uses the axle and rods. Drives supply the pumpjack, separator, compression block, motor generator and gas engine. Gating turning on lubricant would put oil behind itself. Keep these working consumers and defer vehicle-specific stock until vehicle bills exist. |

**Evidence.** [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) exercises both rates, an identical replacement, recipe reload and replay, redstone at contact, blocked returns, recovery and actual handoffs. Its furnace → rods → axle → drive sequence spends 14,400 FE for one drive, leaving two steel and one rod, with the machines and other parts supplied. [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java) covers an occupied belt and collection below. [Client studies](ART_AND_UX.md#precision-machining) exercise a real menu and a process restart during withdrawal. See the separate [stage exit](#release-evidence) for full-line release work.

**Optional · TOOL-02/03.** Review paired heavy forming only after JOB-01 and a concrete panel order. Compare a guarded heavy die on the Electric Press against a separate high-force frame. Choose the latter only if paired capacity, tooling and visible load justify another station. Leave thin stock with II. Prefer one changeable bed to three nearly identical machines. C2 bearings enter finishing alone. Defer rough stock unless it can be stored or routed independently. If approved, exercise insufficient output space, wrong head, paid head lock, and once-only recovery before enabling JOB-03.

If approved, trial orders run at up to 48 FE/t on delivered FE. Hand-build the tooling at the ordinary bench. A head fits the machining bed only while idle and changes the available operations, tool path and sound.

| Tool and first build | Paid operation → outputs | Purpose and cue |
| --- | --- | --- |
| Existing Power Lathe | [Round stock](#machine-orders), unchanged | Turn for length and rotation. Stop spindle on power loss. |
| Industrial Press, frame + actuator + Iron Casing + control at 4,800 FE | 2 steel → 2 heavy sheets at 2,880 FE | Paired deep forming. Leave thin plate, case and Engineer orders with II. Hold ram if both sheets cannot fit. |
| Machining bed, frame + drivetrain + control + plate at 4,800 FE. Cutter head from shaft + plate at 960 FE | 1 sheet → 2 fitted panels at 1,440 FE | Cut nested shapes for enclosures. Preview both panels. Highlight a wrong tool socket. |
| Milling head from Driven Axle + circuit at 1,920 FE | 1 sheet + 1 Driven Axle → 1 rough cassette at 2,880 FE | Cut keyed flats for heavy loads. Lock head on clamped stock. |
| Finishing head from shaft + gravel + plate at 960 FE | 1 rough cassette + 1 Journal Bearing → 1 matched drive at 1,920 FE | Continuous service. Gauge settles into a marked band. |

Heads stay mounted. Yield includes offcuts. No coolant, free scrap or random rejects. Keep paid stock on power loss. A detached bed returns inputs and head once. Compare two dedicated beds with a changeover line. Validate tool family, input and complete output vectors, FE and rate against the layout.

### III-A4 · Industrial Assembly

**JOB-01 · Assembly Bench.** The cabinet and stamp repeated the press silhouette. Timed travel could continue independently of useful work. The [clamping table](ART_AND_UX.md#industrial-assembly) seats A1 stock and fastens two points in order. The jaws and driver move with actual FE spent. Larger builds use a mounting rail. One table still fits the entire bill range. Another press, wet stage or dedicated machine for each part would add work without changing the operation.

**Local orders.** The longest trip through the original 29 choices took 14 arrow presses. [Search](#turn-and-assemble) also works from an ingredient and shows counts before selection. One keyed selection, four feeds and A remain shared. The [bench contract](ARCHITECTURE.md#assembly-bench-contract) keeps the original paid terms on reload and distinguishes settlement in the tray from collection. Two operators and a hopper may split a lot. Existing stock earns no credit. Breaking the bench returns the physical stock and reserved ingredients once. Spent FE stays spent.

#### A4 cross-stage dependencies

| Connection | Delivered behavior and reason |
| --- | --- |
| A1 materials, A2 steel and A3 turning | Reuse the four solid profiles and their item IDs. Keep steel, rods and axles in [the original bills](#machine-orders). Frames cost 2,880 FE, actuators 3,840, controls 2,880 and drives 4,800. The bench is a single block crafted from earlier stock. Construction Setter plans still apply to the upstream furnace. No bench plan or new multiblock is needed. |
| Workshop, Electrical and steam | Shafts, pressed plates, relay, circuit, wire, coil and motor still have distinct jobs. A 24 FE/t source takes twice the rated time. The Dynamo and stored FE feed the same 48 FE/t interface. No heat, fluid, fuel or lubricant requirement. |
| A5 handling | Frames support crates and belts, drives power belt construction, actuators and controls feed the gate bill. Keep the existing ports, redstone hold and completed batch counter. A hopper pull earns only its extracted quantity. The controller still observes production, independent of collection. |
| First Oil and later machinery | The dry route uses three frames, two controls, one actuator and one drive plus earlier stock for a Pumpjack and Field Still. These nine bench jobs cost **28,800 FE** with ingredients in hand. This is a subset of the First Oil bill. Retain all 25 shared orders, including petroleum equipment, power machines and the Level II Battery Cell. Later vehicle or service plans gain no new gate. |

**Acceptance evidence.** [AssemblyContractTest](../src/gameTest/java/exora/industry/AssemblyContractTest.java) checks installed IDs, ingredient or tag order, quantities, products and a combined **99,840 FE** for one run of every bill. It exercises identical-key reload, recipe removal, station replacement, stale choices, hopper and menu contention, split and stacked lots, legacy and suspended saves. [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java) moves actual parts through manual menus into both machines. The [client study](ART_AND_UX.md#industrial-assembly) searches for relay and reopens the world one FE before settlement. Keep exclusive pickup and remote control separate from the public tray.

**Optional · JOB-02/03.** Queueing needs observed repeat-order friction after search. Test two controls with missing wire before committing to scheduling. Fixtures wait for actual TOOL-03 panels and a service or vehicle return. Existing four-input jobs must still work without fixtures. The following queue, rail and remote examples are design trials.

For the fixture trial, extend **Orders** with a jig and return view outside the feed slots. Keep single local selection as default. **Run N** queues up to eight entries of 1–64 lots by recipe, count, author and revision. Only an admitted lot owns stock. Start the oldest runnable row, show skipped blockers and let an operator pin a strict sequence.

Make a fixture rail (frame, actuator, relay and two panels at 3,840 FE). Fit one idle fixture outside the feed grid. Use a service jig for module exchange, a body jig for chassis assemblies and the E4 range fixture for game equipment. Build either civilian jig from a frame, shaft and circuit at 1,920 FE. Keep complex jobs within four inputs by staging subassemblies. Block swaps on a full return. Show actual wear and charge before acceptance.

- **Local first.** Hand-load a frame. Queue two controls, pause after one and remove wire. Show the shortage. Reinsert or cancel. Keep manual trays usable without a desk.
- **Shared work.** Alternate waiting local and authorized remote orders at batch boundaries. Local hold blocks both. A [process interface](FACTORY.md#production-and-logistics) leases one lot. Keep its result in an exclusive pickup slot. A local withdrawal must settle that receipt as collected locally.
- **Interruption.** Persist paid terms independently of queue rows. On reload invalidate changed quotes and suspend missing fixtures. Finish paid terms under the [bench contract](ARCHITECTURE.md#assembly-bench-contract). A full result or recovery tray names its owner and waits.

### III-A5 · Mechanical Handling

**FLOW-01 · Local routing.** The former gate used a fork graphic and a turn lamp. A turn could stay lit through a blockage, and the old status grouped a missing input, incompatible item and full crate together. The [new line](ART_AND_UX.md#mechanical-handling) shows the selected path on the deck, a separate cross on a stopped route and an inspection strip with the remedy. The crate's numbered catch and the controller's guarded stop communicate two different operations. [Player controls](#run-a-local-line) work without JEI or a desk.

**Transport and recovery.** Keep one actual parcel, a comparison-only sample, exact item components and a maximum of eight items per trip. A belt pulls behind and accepts insertion from other non-output faces except below. A gate reserves its clockwise face for matches. It waits without a sample. A partial transfer retains only the remainder. A hopper underneath can recover stopped cargo. Occupancy reads 15. Keep One retains one unit per occupied stack in the 18-slot crate for manual pickup. Controller totals count adjacent loaded machines, completed batches and used crate slots. The hold supplies redstone 15 on six faces. There is no new controller inventory or energy requirement.

**Measured merge fix.** Two synchronized upstream decks offered iron and copper every 12 ticks into the same belt. Before the fix, the first feeder took all 24 admissions. The original cursor only rotated slots within a handler. [Receiver priority](ARCHITECTURE.md#mechanical-handling-contract) now advances after an actual conveyor admission. The same test alternates **12 / 12**. A request lives through the four-tick retry. Each continuously retrying conveyor gets an opportunity within a rotation while openings continue. This applies to conveyor merges, with no promises about a hopper or player taking every opportunity. Scans remain bounded at 27 slots. A full matching branch never selects another exit.

#### A5 cross-stage dependencies

| System | Behavior and evidence |
| --- | --- |
| A1–A3 | Keep the Industrial Materials solids, steel and dry machining orders. [HandlingTest](../src/gameTest/java/exora/logistics/HandlingTest.java) feeds named rods, plain rods and an axle through all four orientations. With 64 rods in the bench, a real lathe pair waits until a frame order frees space. The frame consumes four rods, 62 remain, zero spill into the axle crate. Cutting and assembly use 4,800 FE together. |
| A4 and handling construction | Keep the [crafting bills](#phase-a-audit). One craft each yields six belts, two gates, two crates and a controller. Together they need two frames, a drive, an actuator, two controls and earlier fittings. The [cost check](../tools/check_petroleum.py) totals 77,920 FE from raw stocks with powered plates and wire. This is a separate construction expense. |
| Electrical, steam and control | Machines retain their existing FE inputs, including the Dynamo route. The controller only reads neighbors on interaction and signals an ordinary hold. Cargo movement, inspection and recovery cost zero FE. No direct steam port, heat, grease or fuel. |
| Petroleum and later work | [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java) repeats nine orders through Pumpjack and Field Still by hand and with rear belt and crate. Both spend 28,800 FE on assembly, with receipts on the correct channel. First Oil remains 104,160 FE to manufacture. Building it plus the four handling crafts totals 182,080 FE. These four devices place individually. No changes to the Construction Setter or its multiblock plans. Keep future network adapters on stationary storage. |
| Saves and interruption | The [client study](ART_AND_UX.md#mechanical-handling) closes and reopens an integrated server with four rods at entry, six named rods halfway and five left after a three-unit acceptance. Verify crate reserve, hold, straight axle and manual recovery. Existing cargo, sample, entry, travel, reserve, orientation and drop rules remain valid. Upgrade both sides together for indicators. |

**Additional checks.** The server suite exercises an unset gate, both blocked exits, redstone, an unloaded boundary, simulation and commit removal, a 55-slot target, bottom hoppers and two crate viewers. Compare delivered + retained + recovered against input by exact components. The sample contributes zero. Replacing a crate invalidates the old view.

**Optional · FLOW-02.** Only add overflow on explicit opt-in and a valid loaded return. Test the four-rod stop below before adding another device. A full bench must never divert a matched load by default.

[Place the demonstration line](#run-a-local-line) before installing a desk. Eight items over ten ticks give a travel ceiling of 16 items/s at 20 TPS. Pull, handoff and retry ticks can reduce sustained throughput. Keep the component-exact gate rule if its branch fills. Add **Overflow straight** for a full valid branch with an explicitly fitted return crate. Missing or unloaded destinations hold. Persist mode, travel and remainder per segment. Keep the measured merge fix and the 27-slot scan limit when testing any new return path.

Trial a weigh stop (gate, comparator and relay on the bench, 1,920 FE). Count accepted units toward a local batch of 1–64, then inhibit until reset. A painted notch advances with acceptance. Compare feeding four rods for a frame with continuous supply. Hold, manual removal and restart must leave an honest counter. Recover jams by hand or hopper. A desk may see a crate or a landing tray. Moving belts own their cargo and do no planning.

## Release evidence

**Integration scope.** Required changes stay in the three order paths, their views, local logistics and bridge tests. Preserve the grid, steam plant, survey and optional setter interfaces, petroleum recipes and typed fluid system. A localized help link or instrument label in II or C is worthwhile when its own screen disagrees with a changed face. Leave alternative fuels, new ore families and remote planning to their owners. The two flooring recipes give different wastes a use. The two lathe renderers provide a native fallback. Keep both pairs. No obsolete registered A machine was established by this review.

**Before changing production.** Save a stopped disposable world with configs, packs and mod versions. Record idle, running, interrupted and full examples. Keep IDs, state keys, orientations, collision envelopes, drop rules, capability sides, station layouts, wide words, `exora:assembly` v1 and plan revision stable. Do not persist animation clocks as gameplay. Recompute visuals from the authoritative lot and cargo. Require a migration, copy upgrade, rollback rehearsal and owner agreement for any incompatible change.

| Record under test | Pass condition on a copy |
| --- | --- |
| Furnace and lathe inventory, energy, completed count, selection and v1 job | Unset stays default through two saves and process restart. Explicit missing names remain inspectable. Heat, slag opt-in and exact reserved components settle or return once. A forced callback cannot spend against stale terms. |
| [AssemblySave](../src/main/java/exora/industry/AssemblySave.java) legacy and schema 1, BenchId and menu nonce | Supported loads keep five slots, paid cost and UUID where present. A fresh viewer binding is required. Unsupported bench data stays suspended and recoverable. Verify the dropped record on a copy. Do not assume the bench validator covers other kinds. |
| Cargo, Sample, Travel, Entry, KeepOne and controller block state | Save at start, mid-route and partial accept. Reload and then fully restart. Reconcile item components, count, gate turn, crate reserve and hold. Fall back to exact routing if an optional mode is absent. |
| Cross-system regression | Preserve unloaded checks, no phantom FE, one heat debit, intentional item loss only for consumed inputs and no route from outputs back to free fuel. Rerun [SteamAndOreTest](../src/gameTest/java/exora/energy/SteamAndOreTest.java), [GatheringTest](../src/gameTest/java/exora/industry/GatheringTest.java), [GasHouseTest](../src/gameTest/java/exora/industry/GasHouseTest.java), [TowerYardTest](../src/gameTest/java/exora/industry/TowerYardTest.java), [ConversionWorksTest](../src/gameTest/java/exora/industry/ConversionWorksTest.java), [DistrictTest](../src/gameTest/java/exora/industry/DistrictTest.java) and [IndustrialPowerTest](../src/gameTest/java/exora/energy/IndustrialPowerTest.java) for shared changes. |

**Baseline evidence.** [Validation commands](../CONTRIBUTING.md#choose-evidence-for-the-change) on 8c3add4 passed for progression (214 recipes, 37 industrial prerequisites), petroleum bills, the 91 foundry exports and the asset census. The dedicated suite with JEI, Patchouli and GeckoLib passed 177 required tests. Without optional integrations 178 passed including one temporary observation fixture for the [two traces](#order-integrity). It logged the observed states and did not assert corrected behavior. A passing suite therefore does not close HEAT-01. No game code or test fixture shipped in this review.

**Stage exit.** Repeat documentation, generator and graph checks after the relevant edits. Build and run the dedicated variants, capture the [visual comparisons](ART_AND_UX.md#phase-a-visual-review), record a real server restart and repeat shared operations with two clients including denial and disconnect. Prove hand-fed steel → first assemblies → manual oil. Repeat the build with a jammed gate on the rod line and account for the separate handling bill. If heavy tooling proceeds, separately prove one formed panel and one bearing-fitted drive through changeover and removal. Leave the manual route independently releasable.

**A2 verification.** The [client study](ART_AND_UX.md#industrial-furnace) exercised the same wall without optional mods and with GeckoLib, JEI and Patchouli. The repaired save reopened at 2,400 paid FE in a separate client launch. The stock returned after exactly 2,400 more FE. The metered Level I test stops after 64 FE at a 1,600 FE reserve and finishes on a 16 FE/t feed. The existing material and petroleum checks still reach 214 recipes and 37 industrial prerequisites, with 104,160 FE of manufacturing for First Oil.

**Open decisions.** Review model silhouettes in a dense shop, decide whether measured demand supports a separate heavy press and bed, and establish the first fixture and queue consumers. Separate live clients, mixed-factory frame cost, arbitrary third-party contention and audible overlap still need review. Preserve existing prices until a timed playthrough shows where labor, power or material cost actually dominates.
