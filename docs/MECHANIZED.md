# Mechanized

Steel changes the scale of work. Make precision parts in a hand-fed shop. Use belts and local controls, or take the same parts directly to [First Oil](PETROLEUM.md#c1--first-oil). See [Age III stages](PROGRESSION.md#age-iii--mechanized) for individual features and their source.

![The first steel shop at work](images/mechanized-foundry.png)

## Phase boundaries

The current progression and [in-game guide](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_overview.json) group Factory Networks and Robotics in B. These are design targets. The foundry and local handling in A and the six petroleum projects in C are playable. Road vehicles and field scenarios are design work.

Older release discussions called today's oil projects B1–B6, roads C and the connected factory D. Those references correspond to III-C1–C6, III-D and III-B respectively. Phase letters are editorial. Keep registry names, recipes, test identities and save records independent of them.

**Forthcoming revision** · The requested organization keeps A Materials and Foundry here, gives B exclusively to [Factory Networks](FACTORY.md), and assigns C [Petroleum and Industrial Power](PETROLEUM.md), D [Road Mobility](VEHICLES.md) and E [Field Systems](FIELD_SYSTEMS.md). The eight Field Systems stages and the future placement of [Robotics](ROBOTICS.md) await separate design work. Keep the current stage references until that revision is adopted.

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

The installed shop must reach the existing Pumpjack and Field Still with no network, robots or petroleum-derived parts. The trials below constrain the **proposed** pre-oil factory. Their bills remain adjustable.

| Make first | Obtain without the product being made | Deliberately excluded |
| --- | --- | --- |
| Local reader, pair of transfer clips, insulated line | Electrical bench or grid with iron, basic circuits, wire, redstone, paper, string and ceramic. Connect existing chests. | Steel crate, software, robot, motor fuel |
| Rechargeable setter | Grid with motor, iron plate, shaft, basic circuit and empty Level I cell. Charge on a normal dock. | Building a multiblock, a powered setter or a high-tier charger |
| Furnace, lathe and bench | Reserve two four-steel heats. Two ingots for the lathe, one for the bench’s two rods and two for its body leave three. Turn those into six rods. Spend four on a frame and one on an actuator. A third heat provides steel for controls and an axle. The spare rod goes into the drivetrain. | Automated delivery, journal bearing, alloy from off-world |
| Desk, shelf coupler and item bus | Frame and Control Assembly for the desk with built-in crafting. Clip and steel for a coupler. Insulated wire and contacts extend the bus. Use an ordinary chest for immediate stock access. | Folio, remote terminal or powered transport route |
| Rack, folio, access terminal and transfer fittings | Rods and motor for a rack. Contact strips, circuit, glass and ceramic for a folio. Reuse glass, circuit and contacts for a terminal. A clip and relay make an import or export fitting. Use a crate and clip for a landing tray. Hand-feed all first builds. | Storage module, digital-only template, petroleum plastic or rubber |
| Recipe interface, simple workcell, dock and robot | Actuator, relay, steel frame, dry shaft, circuit and motor. Fit Level I pack and charge locally. Farm, courier, prospector and builder fittings use seeds or ordinary tools, crate, scanner or setter respectively. | Autocrafting, expedition loot, Level II, road chassis, flight sensors |
| First oil installation | Use the [installed bills](PETROLEUM.md#c1--first-oil), electrical controls and hand-fed steel assemblies. Optional future staging may use clips and couplers. | Oil-derived grease, wet seals, new power source, factory hardware or successful robot mission |

A clip and coupler are proposed for an optional readout. They are absent from the [Pumpjack recipe](../src/main/resources/data/exora/recipe/mechanized_assembly/pumpjack.json). Keep the same independence in reverse. A working desk and a basic dock should need neither oil nor successful automated production.

**Energy.** Trial the minimal desk with one rack and one active link at up to 8 FE/t combined. A 24 FE/t coal source leaves 16 FE/t for a bench on a 32 FE/t run. A 3,840 FE order at that sustained remainder takes at least 240 ticks. Machine ratings are ceilings. Test partial supply and time-sliced charging without a perpetual brownout. A Level I bank can charge between jobs. A 48 FE/t bench at full rate needs stronger supply and wiring. Keep II's batteries at Level I. III-C introduces Level II from molded stock, then IV–VIII introduce III–VII. A battery level does not guarantee a route rate.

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
