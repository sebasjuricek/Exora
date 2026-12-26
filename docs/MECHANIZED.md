# Mechanized

Steel changes the scale of work. Make precision parts in a hand-fed shop. Use belts and local controls, or take the same parts directly to [First Oil](PETROLEUM.md#c1--first-oil). See [Age III stages](PROGRESSION.md#age-iii--mechanized) for individual features and their source.

![The first steel shop at work](images/mechanized-foundry.png)

## Phase boundaries

[Progression](PROGRESSION.md#age-iii--mechanized) gives the order of capabilities. The shop can split immediately into stationary manufacturing and a hand-served oil field. On a peaceful server, export the [flight manifest](PETROLEUM.md#independent-age-iv-manifest) from the tower yard. Neither driving nor combat gates flight.

| Phase | First installation and input | Repeat and expand | Failure, fallback and acceptance |
| --- | --- | --- | --- |
| III-A — Materials and Foundry | Earlier plate, refractory and circuit stock build a furnace. Iron, carbon, heat and Level I FE make steel. | Turn rods and axles. Assemble frames, drives, actuators and controls for all later phases. Add slag capture and local handling. | Restore missing cells and power, clear trays and resume paid work. Hand-feed two heats and build both a desk and a Pumpjack without either installation. |
| III-B — [Factory Networks](FACTORY.md) | Steel frame, controls, circuits and wire at the bench. Power a desk touching one chest. | Search, craft and stage orders. Add cables, folios and minimum stock to supply other shops. | Lose a cable or FE, then reopen or use the chest directly. Verify exact returns and real paid output. |
| III-C — [Petroleum and Industrial Power](PETROLEUM.md) | Survey a well, build the pump and still, and carry crude with earlier FE and charcoal. | Separate gas, mold stock and blend motor fuel. Route co-products to storage, conversion and district generation. Export rubber, polymer, fuel and feedstock. | Clear typed outlets, restore heat and restart on earlier power. Prove the manual flight supply trial. |
| III-D — [Road Mobility](VEHICLES.md) | Fabricate running gear and chassis from A and C. Supply Vehicle Works, fitting and FE. | Build and service a freight or passenger vehicle. Deliver parts and reuse the chassis in E. | Clear the bay, service by can or pack, unload and recover with a hammer. Test a loaded round trip and redeployment. |
| III-E — [Field Systems](FIELD_SYSTEMS.md) | Fit steel and controls to a gate. Add powered detection, local command and optional defense. | Resupply a defended yard. Export observation and protective equipment concepts to later ages. | Inhibit, disarm and repair locally. Verify denial and zero combat use in peaceful mode. No mandatory export. |

[Mobile robotics](ROBOTICS.md) serves field applications. A conveyor stays a local machine. The desk only handles stationary work. Phase names never enter recipes or saves.

## A · Materials and Foundry

### Form the Industrial Furnace

Stand facing a space three wide, two high and two deep. Place every fitting facing you. Use an iron pickaxe or better to recover the blocks. The controller's **Ports** diagram numbers the cells from your viewpoint and highlights a missing or misaligned block.

| Layer | Left | Center | Right |
| --- | --- | --- | --- |
| Front upper | 4 · casing | 5 · casing | 6 · casing or extra Item Port |
| Front lower | 1 · Fuel Hatch | 2 · Furnace Controller | 3 · Item Port |
| Back upper | 10 · casing | 11 · casing | 12 · casing |
| Back lower | 7 · casing | 8 · casing | 9 · casing |

Use nine Refractory Casings for a basic shop. Three crafts take 12 bricks and three Iron Pressed Plates. Give each furnace its own wall. Connect the controller to a Coal Generator through a Power Meter and Local Cable. Use the underside or the front for wiring. The controller accepts FE on any face.

Open the controller. Load four iron ingots into 01. Split two coal or charcoal between 02 for carbon and 03 for heat. The first fifth of the job heats the chamber. At 24 FE/t, four Steel Ingots settle in A in ten seconds. For slag, replace cell 6 with another Item Port before the first FE arrives. Tray B then collects one Furnace Slag per batch. Two slag, two gravel and an Iron Pressed Plate make four Industrial Flooring.

For automation, feed iron and carbon into the lower Item Port and extract steel there. The Fuel Hatch takes heat fuel only. The upper port exports slag. Each works from any side. The comparator on the controller reports the fuller output.

### Turn and assemble

Make two heats. Spend two of the eight ingots on the Power Lathe. Turn four ingots into eight rods. Craft the Assembly Bench with the two remaining ingots and two rods. Use four rods for a frame and one for an actuator. Keep the spare rod as a Filter Gate sample. See [parts and costs](#machine-orders).

The two heats, four cuts, frame and actuator total **24,000 FE** with earlier parts in hand. A full Level I bank with an 8,000 FE reserve can cover this work alone. Run one station at a time on a metered feeder. The lathe and bench take up to 48 FE/t each, so use a reinforced line and bank or steam Dynamo for full speed. A Coal Generator works at half speed for these two machines.

Choose an order with the arrows before loading. Faded stacks show quantities for the next batch. The menu reads actual and rated FE/t, progress and the first blocker. Click the progress bar to open JEI. Feed from the top, front or sides. Collect at the back or below. Supply power from any side.

### Run a local line

Place a belt behind a west-facing lathe and a gate one step farther east. Look east to place both. Put a crate east of the gate and an Assembly Bench to its south, facing west. Use a rod on the empty gate. Exact matches turn right into the bench. Other cargo, including axles, goes straight. Select frames and load plates. A belt pulls up to eight items from the rear and carries them one block in ten ticks. The line waits at a full destination. No handling device draws FE.

- Use a held stack to load a belt. Empty-hand use reports status. Sneak-use with both hands empty to retrieve cargo, then repeat on an empty gate to forget its sample. A hopper underneath can take stopped cargo.
- The 18-slot Buffer Crate serves every face. Sneak-use it empty-handed to toggle **Keep One**. Automatic extraction then leaves one of each stack as a place marker. Players may take the last item.
- Use an Industrial Controller for totals from immediately adjacent machines and crates. Sneak-use with empty hands to toggle a redstone hold on all sides. A lever also pauses work. Comparators read crate fullness and belt occupancy.

### Recover a stopped batch

A power cut, redstone hold, full tray or broken structure preserves progress. Clear the obstruction and restore the original footprint. A job started with recovery needs its upper port back. Removing the controller, lathe or bench ends that job. Pick up queued stock, reserved ingredients and completed products. Burned heat fuel and spent energy stay spent. The controller owns the furnace's contents, so a detached hatch drops no second inventory.

![Controller panel during a heat](images/mechanized-panel.png)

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

## First builds

Make the [Factory Desk](../src/main/resources/data/exora/recipe/mechanized_assembly/factory_desk.json) from a Steel Frame, Control Assembly, two Basic Circuits and four Copper Wire. Stage the [Pumpjack](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json) separately from a frame, actuator, controls and drivetrain. Both orders use existing bench trays. Further proposed builds such as local transfer clips, removable folios and autonomous service fittings must preserve these two independent starts.

The desk charges per successful transfer. At the bench 48 FE/t is a ceiling. Use a bank or accept slower processing on an earlier supply. An idle bench, lathe or furnace keeps its default recipe through restart. Check [two saves and external staging](../src/gameTest/java/exora/computing/FactoryTest.java) alongside the manual cases below.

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
