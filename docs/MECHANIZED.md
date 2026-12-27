# Mechanized

Steel changes the scale of work. Make precision parts in a hand-fed shop. Use belts and local controls, or take the same parts directly to [First Oil](PETROLEUM.md#c1--first-oil). See [Age III stages](PROGRESSION.md#age-iii--mechanized) for individual features and their source.

![The first steel shop at work](images/mechanized-foundry.png)

## Phase boundaries

| Phase | Job worth doing | Owner |
| --- | --- | --- |
| III-A · Materials and Foundry | Light a hand-fed steel shop, turn parts, route the output. | [Line](#a--materials-and-foundry) and [tooling](#engineering-the-shop) |
| III-B · Factory Networks | Find stock across stores, request a real batch, explain any shortfall. | [Factory](FACTORY.md) |
| III-C · Petroleum and Industrial Power | Survey, pump, refine and run a district. | [Six projects](PETROLEUM.md) |
| III-D · Road Mobility | Build, drive, haul, service and recover a fleet. | [Vehicles](VEHICLES.md) |
| III-E · Field Systems | Secure the yard, train a crew or supply optional defense. | [Eight stages](FIELD_SYSTEMS.md) |

Take the parts directly to C, or wire a pre-oil site in B. Operate a [robot dock](ROBOTICS.md) independently of either. A civilian can skip networks, roads, robots and all field equipment on the way to the [flight manifest](PETROLEUM.md#independent-age-iv-manifest). See the [stage dependencies](PROGRESSION.md#age-iii--mechanized) and [delivery sequence](ROADMAP.md).

The [installed Guidebook](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_overview.json) still groups mobile work with B. Correct that text during implementation. Keep registry names, recipe identities and saves independent of phase labels. [PR #37](https://github.com/sebasjuricek/Exora/pull/37) closed without merging. Its experiments inform this design and supply no installed prerequisites.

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

The operating instructions above describe the installed line. These proposed extensions keep every First Oil order intact and give the heavier tools a purpose in road and field production.

### III-A1 · Industrial Materials

Organize by duty. Iron Pressed Plates skin equipment. Copper connects it. Brick and Refractory Casing bound furnace heat. An Iron Casing houses dry machinery. Lined Cases serve petroleum. A Steel Frame carries either housing. Use bill inputs directly unless a player can independently store, fit or service the result.

| Need | Source and substitution rule | First consumer |
| --- | --- | --- |
| Shafts and gears | Workshop Shaft Assembly includes ordinary journals. Add steel at the lathe for a Driven Axle. The Drivetrain Assembly packages gearing and a motor. | First pumps and cutters run dry. Avoid inventories of pins and generic gear tiers. |
| Continuous rotation | [Journal Bearings](PETROLEUM.md#fabrication-stock) use C2 grease. A fitted drive below adds precision gearing. | Truck, rotary equipment and rotor service. Never gate the first mill on grease. |
| Motion and control | Linear Actuator for travel, Control Assembly for logic. Accept tagged bulk metals. Match rating, wear and charge on installed parts. | Bed lift, steering, gates and consoles. |
| Flat stock | Form heavy sheets and cut fitted panels in A3. | Road skins, garage, range and pressure test tooling. Later Hangar jigs can reuse the cutter with light stock. |

At a bin, **Used by** lists stations and first unmet ingredients. Return worn tools with exact components. Keep optional Foundry Steel workwear separate from [field armor](FIELD_SYSTEMS.md).

### III-A2 · Metallurgy & Foundry

Use the [aisle diagram](#form-the-industrial-furnace) as preview and fault map. Before committing, bind rotation, loaded fittings, upper port choice, inputs and output space. Recheck after an external FE callback. Consume heat once at first progress. A late port cannot add slag. Show carbon and heat separately even when both take charcoal.

~~~text
incomplete → fitted → ready → heating (first 960 FE) → working → settle both trays
                  ↑             ↘ hold at paid amount ↗              ↓
                  └────────────── next charge ←──────────────────────┘
~~~

The ceiling is six heats or 24 ingots/minute before transfer delays. Compare parallel shells with dedicating one to slag. An auxiliary port buys flooring at the cost of another outlet. Show **B full · clear upper output**, **missing 6 · refit port** or **waiting for loaded wall**. Never skip a blocked recovery output. A service view shows order, paid/total FE, last ten batch durations and full tray time using a bounded ring of loaded work. Retain present teardown rules.

Review [selection and power callbacks](../src/main/java/exora/industry/FoundryEntity.java) against the [unmerged changes](https://github.com/sebasjuricek/Exora/pull/37/files). Reproduce an absent selection becoming an empty resource path after two saves and the bench-only post-pull selection guard before patching. Preserve genuinely missing named recipes for review. Restore defaults only for unset selections.

### III-A3 · Precision Machining

Trial orders run at up to 48 FE/t on delivered FE. Hand-build the tooling at the ordinary bench. A head fits the machining bed only while idle and changes the available operations, tool path and sound.

| Tool and first build | Paid operation → outputs | Purpose and cue |
| --- | --- | --- |
| Existing Power Lathe | [Round stock](#machine-orders), unchanged | Turn for length and rotation. Stop spindle on power loss. |
| Industrial Press, frame + actuator + Iron Casing + control at 4,800 FE | 2 steel → 2 heavy sheets at 2,880 FE | Paired deep forming. Leave thin plate, case and Engineer orders with II. Hold ram if both sheets cannot fit. |
| Machining bed, frame + drivetrain + control + plate at 4,800 FE. Cutter head from shaft + plate at 960 FE | 1 sheet → 2 fitted panels at 1,440 FE | Cut nested shapes for enclosures. Preview both panels. Highlight a wrong tool socket. |
| Milling head from Driven Axle + circuit at 1,920 FE | 1 sheet + 1 Driven Axle → 1 rough cassette at 2,880 FE | Cut keyed flats for heavy loads. Lock head on clamped stock. |
| Finishing head from shaft + gravel + plate at 960 FE | 1 rough cassette + 1 Journal Bearing → 1 matched drive at 1,920 FE | Continuous service. Gauge settles into a marked band. |

Heads stay mounted. Yield includes offcuts. No coolant, free scrap or random rejects. Keep paid stock on power loss. A detached bed returns inputs and head once. Compare two dedicated beds with a changeover line. Validate tool family, input and complete output vectors, FE and rate against the layout.

### III-A4 · Industrial Assembly

Search **Orders** by result or ingredient. Show four numbered feed ghosts, fixture, product, return, paid work, blocker and **Why** link to the missing station. Keep single local selection as default. **Run N** queues up to eight entries of 1–64 lots by recipe, count, author and revision. Only an admitted lot owns stock. Start the oldest runnable row, show skipped blockers and let an operator pin a strict sequence.

Make a fixture rail (frame, actuator, relay and two panels at 3,840 FE). Fit one idle fixture outside the feed grid. Use a service jig for module exchange, a body jig for chassis assemblies and the E4 range fixture for game equipment. Build either civilian jig from a frame, shaft and circuit at 1,920 FE. Keep complex jobs within four inputs by staging subassemblies. Block swaps on a full return. Show actual wear and charge before acceptance.

- **Local first.** Hand-load a frame. Queue two controls, pause after one and remove wire. Show the shortage. Reinsert or cancel. Keep manual trays usable without a desk.
- **Shared work.** Alternate waiting local and authorized remote orders at batch boundaries. Local hold blocks both. A [process interface](FACTORY.md#production-and-logistics) leases one lot. Keep its result in an exclusive pickup slot. A local withdrawal must settle that receipt as collected locally.
- **Interruption.** Persist paid terms independently of queue rows. On reload invalidate changed quotes and suspend missing fixtures. Finish paid terms under the [bench contract](ARCHITECTURE.md#assembly-bench-contract). A full result or recovery tray names its owner and waits.

### III-A5 · Mechanical Handling

[Place the demonstration line](#run-a-local-line) before installing a desk. A single step tops out at 16 items/s at 20 TPS. Keep the component-exact gate rule if its branch fills. Add **Overflow straight** for a full valid branch with an explicitly fitted return crate. Missing or unloaded destinations hold. Persist mode, travel and remainder per segment. Round-robin a busy merge by last successful face. Bound probes and wake stalled segments on change or staggered retry.

Trial a weigh stop (gate, comparator and relay on the bench, 1,920 FE). Count accepted units toward a local batch of 1–64, then inhibit until reset. A painted notch advances with acceptance. Compare feeding four rods for a frame with continuous supply. Hold, manual removal and restart must leave an honest counter. Recover jams by hand or hopper. A desk may see a crate or a landing tray. Moving belts own their cargo and do no planning.
