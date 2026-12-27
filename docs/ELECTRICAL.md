# Electrical

[Stages and implementation](PROGRESSION.md#age-ii--electrical) · [A · First circuit](#first-circuit) · [B · Manufacturing](#phase-b--manufacturing-and-components) · [C · Storage](#phase-c-local-utility-and-storage) · [D · Steam](#phase-d-steam-drive-and-ore-production) · [E · Equipment](#engineers-equipment) · [F · Utilities](#phase-f-workshop-utilities)

## Phase A — Fundamentals of electricity

[Age II · A1–A5](PROGRESSION.md#ii-a--fundamentals-of-electricity) · [Four seconds of crank and die motion](images/electrical/motion.mp4)

| Service faces | Rear connections |
| --- | --- |
| ![Hand Crank on the Dynamo and an ingot under the die](images/electrical/pair.png) | ![Three Local Cables join the ceramic terminals. The arrow points out of the Dynamo and into the press.](images/electrical/rear.png) |

### First circuit

1. Start with the [Workshop bill](WORKSHOP.md#balance). Press six iron and two copper plates by hand. Turn two iron plates into shafts. Hammer the copper plates into four wire and four fired bricks into four insulators. Split the parts evenly. Add a nugget to the Dynamo and cobblestone to the Electric Press.
2. Place the machines with the ceramic backs touching. Move the Hand Crank to the high copper socket. To separate them, wrap a wire with paper and string for two Insulated Cables. One insulated piece, an insulator and an iron nugget make four Local Cables.
3. Load an iron or copper ingot in **Feed**. Leave **Fit** empty. Use the crank eight times. Each accepted turn adds 80 FE, with eight ticks between turns and room for 1,600 FE. The rear supplies up to 16 FE/t by hand. The same socket accepts the existing Steam Engine.
4. Open either machine and click **Ports** or press **P**. Feed stock and fittings above, extract from the tray below. An empty hand on cable shows its connections and shared rating. A Local Cable stores nothing and carries up to 32 FE/t total. Keep each connected section within 256 loaded conductors.

### Powered feed

[Ingot and blank recipes](../src/main/resources/data/exora/recipe/electric_pressing) both turn one metal unit into one plate. The Mechanical Press makes the starting parts and still works with an empty grid. Direct feed removes the hammer and blank preparation from repeat orders.

| Sixteen iron plates | Blank preparation | Power spent | Elapsed ticks |
| --- | --- | --- | --- |
| Electric Press with blanks | 16 ingots and 16 hammer uses | 10,240 FE | 641 |
| Electric Press with ingots | 16 ingots and no hammer wear | 10,240 FE | 641 |

[Measured runs](../src/gameTest/java/exora/industry/RepeatProductionTest.java) start with the feed loaded and two coal at a directly connected generator. Both include one startup tick and 640 working ticks. Fuel left burning and FE still in storage are excluded from work spent. The [counted Workshop route](../src/gameTest/java/exora/industry/WorkshopRouteTest.java) instead crafts the pair from vanilla stock and spends eight hand turns on the next copper ingot. The hammer has 50 uses left.

| Three accepted turns, waiting for more | JEI from the progress bar |
| --- | --- |
| ![A paid job holds at 240 of 640 FE with no buffered power](images/electrical/panel.png) | ![Both ingot recipes show a 40 tick duration at full draw](images/electrical/recipes.png) |

### Stops and compatibility

- A full or incompatible tray stops intake and work. Clear the tray. A disconnected press finishes spending buffered FE and holds its stock and progress. Restore power to continue. Redstone holds the next job. Breaking returns queued and reserved stock, fittings and finished products. Paid FE is lost.
- The [press](../src/main/java/exora/industry/ElectricPressEntity.java) keeps the original slot order, job keys and recipe codec. The saved `Blank` is the actual reserved stack, including components. A paid job keeps its quoted cost and result through pack changes. The next job uses current recipes. Back up worlds and update both sides together. Menu preview fields follow the original fields.
- [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) still owns path budgets. The [terminal guard](../src/main/java/exora/energy/RearPort.java) rejects stale and recursive transfers. [Circuit tests](../src/gameTest/java/exora/industry/FirstLocalCircuitTest.java) exercise sided access, reload, competing menus, hoppers and backpressure.
- Static shells and cable fittings bake into chunks. Native rigid parts share the Workshop draw path. The armature turns on accepted work. The press extrapolates from server job and rate changes, reaching stock at three quarters of the cost. Set Distortion Effects to zero for static mechanisms. Up to eight nearby press motors can hum. JEI, Patchouli and GeckoLib remain optional.

## Phase B — Manufacturing and components

[Age II · B1–B5](PROGRESSION.md#ii-b--electrical-manufacturing-and-components) · [Six seconds of client footage](images/manufacturing/motion.mp4)

![Coal Generator, inline meter, Wire Mill, Electric Furnace and Electronics Workbench](images/manufacturing/shop.png)

### From the first plate to a circuit board

1. Build the [Workshop and hand-powered pair](ELECTRICAL.md#first-circuit). Keep the first powered copper plate. For sustained work, combine a furnace, four iron plates, a shaft, two insulators and one wire into a Coal Generator. Mate its rear socket to the press or use Local Cable. Keep the Dynamo for fuel-free single jobs.
2. Press two copper plates without fittings for four Contact Strips. Spend one strip each on the Wire Mill and Electronics Workbench. Draw a third copper plate into six wire. An iron plate with an iron nugget in **Fit** makes a Formed Case for 960 FE. Use cases for Reinforced Cable and motors.
3. On the bench, select **Electrical Contact**. Load a strip and a wire for two contacts. Choose **Basic Circuit** and fill the trays from left to right with an insulator, wire, one contact and redstone. Keep the other contact for a relay. Press **P** for ports. Feed machines above, take products below and supply FE at the rear.
4. Use a circuit, Wound Coil and contact for a Control Relay. Combine an insulator, contact and wire for a Capacitor. These are assembly parts. Run power through cables. Wind two wire around an iron nugget at the bench, then combine the coil, shaft and case on a crafting grid for an Electric Motor.

The [counted route](../src/gameTest/java/exora/industry/WorkshopRouteTest.java) spends 1,920 FE on strips, 480 on drawing, 320 on contacts and 800 on the board. That is **3,520 FE** after the first hand-powered plate. The [shared-line test](../src/gameTest/java/exora/industry/RepeatProductionTest.java) continues through smelting, reinforced distribution, the other components and a downstream fuse.

| Committed line load | A circuit in progress |
| --- | --- |
| ![24 of 32 FE per tick across the meter](images/manufacturing/meter.png) | ![Four inputs, locked selector and paid FE on the bench](images/manufacturing/bench.png) |

### Reading the line

- One coal or charcoal pays for 400 working ticks at 24 FE/t and leaves one Ash. A full 2,400 FE reserve or incompatible ash tray stops firing. Clear the tray below. Redstone pauses firing and export.
- Put the meter between its two side terminals and face the dial. The needle and percentage use the last complete tick and the lower adjacent rating. Local Cable carries 32 FE/t. Reinforced Cable and the meter carry 128 FE/t. Branches share each segment. A stricter limit farther along the route can still reduce delivery.
- Both directions count toward load. The average covers 20 ticks including idle ticks. Last transfer and peak survive reload. Check the live reading for current flow.
- The mill and bench spend up to 16 FE/t each. The furnace uses smelting recipes at 800 FE per item and up to 20 FE/t. Use a regular furnace for smelting experience. A single generator divides its 24 FE/t among competing loads.

![The assembly head over the reserved ceramic beside the heating chamber](images/manufacturing/assembly.png)

### Recovery and compatibility

Redstone prevents new production jobs. Loss of power or insufficient output space holds paid work. Restore supply or clear the tray to resume. Dismantling returns reserved ingredients and queued stock, with no refund for spent FE. A removed bench recipe requires an explicit new selection. A paid batch keeps its saved ingredients, result and price.

Back up the world and update both sides together. Registry names, inventory slots, save keys, menu fields and recipe formats are unchanged. Native rendering works without GeckoLib. JEI and Patchouli remain optional.

## Phase C local utility and storage

[II-C1–C4](PROGRESSION.md#ii-c--energy-storage-and-electrical-infrastructure) · [Reproduce the client captures](#utility-fixture)

![Battery Bank, closed disconnect, fitted Fuse Box and a pack charging through the rear cable](images/utility/live.png)

### C1 · Store a surplus

Make a Battery Bank and a Charging Dock using your Phase B shop. Mount the bank so its left and right ceramic sockets sit inline, with the front gauge facing the aisle. Send generator power to the indicated input and connect the separate output to a load. Swap the two ports in the bank menu. The bank holds 32,000 FE and shares 64 FE/t across the line and two pack trays. Set a reserve of 0, 1,600, 4,000 or 8,000 FE to keep a local supply for the trays, then select Charge packs or Drain packs. The comparator reads stationary charge. Redstone pauses all transfer.

Press **P** for ports. The bank shows actual movement into and out of stationary storage, including its trays. **Free** is the unused part of the shared allowance. The gauge notch marks the reserve. One bar means some charge, two mean at least half, three mean at least three quarters and all four mean full. The small lamp indicates recent transfer. Drain the bank before moving it.

| Bank supplying the branch | Service at the dock |
| --- | --- |
| ![32 FE/t out, 32 FE/t free and a 1,600 FE reserve](images/utility/bank-live.png) | ![Fitted pack, measured flow and hopper controls](images/utility/dock-live.png) |

### C2 · Service a portable load

At the Electronics Workbench, assemble a Formed Case, Capacitor, Ceramic Insulator and Electrical Contact into an empty 4,000 FE Battery Cell for 960 FE. Use two empty cells, a Formed Case and an Insulated Cable to craft a sealed 8,000 FE Portable Battery. Carry the pack to a Charging Dock with a powered rear port. The dock charges one compatible FE item at up to 32 FE/t. In Grid supply mode a battery can feed a remote machine from the same port at up to 16 FE/t. An upper hopper inserts, a lower hopper waits until full by default, and the panel allows partial export. Redstone pauses charging and supply. Manual retrieval keeps the exact charge.

The dock chimes on reaching full charge. The pack and cell sprites show empty, some charge, at least half and full. Use the tooltip for exact FE. Engineer gear and field tools accept charge but cannot feed the line. Use a cell or battery for supply. Moving one through another tray during a tick does not renew its socket allowance. See [storage levels](#storage-levels) for larger equipment.

### C3 · Protect one branch

A Disconnect Switch isolates its two side terminals. Lower its copper blade with an empty hand to connect the line. Install a Fuse Cartridge in a Fuse Box and set the supply side, threshold (16, 32, 64 or 128 FE/t) and consecutive delay (10, 20 or 40 ticks). The fuse caps traffic at the threshold. It monitors requested load on the other side before cable capacity is applied. The trip timer runs only while supply is available and demand exceeds the threshold. A trip consumes one cartridge, opens the line and sets the comparator to 15. Fit a replacement and press Reset. Choose an inline branch without a bypass when placing a control. Existing cable intersections are sufficient for Phase C.

| Raised blade, isolated branch | Cartridge consumed |
| --- | --- |
| ![The open switch leaves a visible gap between the contacts](images/utility/isolated.png) | ![The latched panel shows the demand limit, delay and empty cartridge seat](images/utility/trip.png) |

With the blade down, check the source side if the lamp stays dark. A fitted cartridge sits between the two clips. The timing flag rises on overload and a striped tab latches on trip. Correct the cause first. The panel enables **Reset** only after a replacement is fitted. The switch isolates its own path immediately, even while its handle is moving. Stored power on the load side can still run equipment.

Use the Work Light on a face next to air to set a level-12 beacon for 20 seconds for 200 FE. The light expires automatically. Sneak-use the Field Meter on an electrical port or conductor for a local reading at 20 FE. Both tools hold 4,000 FE and recharge at the dock. Ineffective tool actions leave charge intact. JEI exposes the cell, devices and equipment recipes. Patchouli documents wiring, battery handling, setup, reset and field use.

### C4 · Local logistics

![One short line between two ordinary chests, with a stock reader on the left](images/utility/links.png)

1. Sneak-place a [Local Stock Reader](../src/main/resources/data/exora/recipe/local_stock_reader.json) against the side of an ordinary chest. Open it to see the live slots and total without power. Take items at the chest. A double chest counts as one inventory.
2. Make a [pair of clips](../src/main/resources/data/exora/recipe/filtered_transfer_clip.json) and [eight links](../src/main/resources/data/exora/recipe/insulated_item_link.json) on a crafting grid. Sneak-place one clip per chest and connect them with **1–8** insulated links. A line may bend. A split, loop or extra clip stops the route.
3. Use a matching item on the source clip, then the same sample on the receiver. Keep the sample. The filter matches the item and its components, including names and charge. Feed FE above or below the source. Each delivery moves one item for **4 FE**. A continuously supplied run can deliver four per second.
4. Open the source empty-handed. **Keep 8** leaves eight matches at home. **To 4** fills the destination to four matches. **Fill** removes the target. Cycle through 0, 1, 4, 8, 16, 32 and 64. These rules govern this link only. Manual handling and hoppers stay available.
5. Redstone at either clip holds delivery. Keep both lids clear and the owner online in the same dimension. Locked, unopened loot, trapped and third-party chests are unsupported. Clear space, restore access or repair a cut to resume. For a new sample, replacement chest or changed double chest, use **Unpair** and set up again. Clear each end separately if disconnected.

| Exact filter and reserves | Stock without power |
| --- | --- |
| ![Copper Wire only, keep eight and fill to 32](images/utility/filter.png) | ![Read-only chest slots](images/utility/reader.png) |

The clip stores at most one delivery's FE. A cut can leave that credit in the source, with no items in transit. A busy level serves up to 24 routes per tick in queue order. Full destinations, missing links and unavailable inventories leave items in the source. [Factory networks](FACTORY.md) own the later desk, shared stock and order planning. The first steel shop still accepts hand loading.

## Phase D steam drive and ore production

[II-D1–D5](PROGRESSION.md#ii-d--steam-power-and-resource-processing) · [Watch the plant stop and restart](images/steam/motion.mp4) · [Reproduce the installation](#steam-fixture)

![One pump above a visible source, blue water return, boiler, ceramic steam header, engine, Dynamo, rear FE loop and crusher](images/steam/plant.png)

### Start the plant

Build the Boiler and Engine after forming cases in the Electric Press. Run a Steam Pipe from the Boiler's top outlet to the Engine's top inlet. The Engine's front shaft must face the front crank socket of an adjacent Dynamo. Wire the Dynamo rear to the workshop. Its output rises to 64 FE/t while the aligned Engine is attached. Use Reinforced Cable to deliver more than the 32 FE/t Local Cable ceiling.

Use a water bucket on the Boiler to add 1,000 mB at a time, or supply the rear blue port with Water Pipe. Burn coal or charcoal from the front service tray. A hopper can feed that face and leave the top clear for steam. The Boiler spends 5 mB of water for 20 mB of steam each working tick, with two 2,000 mB tanks. A piece of fuel supplies 400 working ticks. Redstone, empty water and a full steam tank pause the burn. The Engine draws up to 10 mB/t for 64 FE/t at full load. It retains its 1,000 mB buffer and credits partial accepted work against exact steam consumption.

For continuous water, place an Electric Pump above a water source. Connect FE at the rear and pipe from the top. The Pump draws a 100 mB batch for 8 FE every four ticks when there is room in its 400 mB inspection tank. The source stays in place. A blocked outlet fills the inspection tank and then pauses the intake. Water and steam use separate pipes with a shared 100 mB/t allowance on each connected pipe and a 128-pipe limit per loaded segment. A Relief Valve accepts steam at its rear after connected machinery has had first use. Use the valve to toggle it. Sneak-use reads its setting and recent discharge. Redstone locks it shut while retaining the lever position. Leave it closed to conserve fuel.

Feed raw iron or copper to the Ore Crusher above, or load it in the panel. Run FE into the rear. One raw ore makes two crushed pieces and one Tailings for 960 FE at up to 24 FE/t. Both trays need space before reservation and again at settlement. A lower hopper can extract both. Sort Tailings before feeding the crushed material to a Furnace. Smelt each piece into a matching ingot in a vanilla furnace or the Electric Furnace. Combine four Tailings with cobblestone to make four Tailings Aggregate blocks.

### Read a stopped line

Press **P** for the port map. The lamp on the pump includes delivery of stored water. Its impeller turns only on intake. The Boiler's blue glass reads water and its needle reads stored steam. Check exact values on the panel.

| Symptom | Check and recover |
| --- | --- |
| Pump idle | Check the source, rear power and redstone. Compare intake with delivery. Clear a blocked destination before adding power. |
| Boiler full | Follow the overhead line. Repair a missing connection, shorten an oversized run or return to the unloaded section. A full Dynamo can stop demand. Attach a load to save steam. |
| Surplus steam | A connected open valve takes the remainder after machines. **Vent** then **Confirm** instead discards the entire current Boiler steam balance. Each viewer has a separate three-second confirmation window. |
| Shaft still | Mate both front sockets, supply steam and check the Dynamo reserve. Each accepted FE costs 5/32 mB. The Engine debits whole mB and saves the fractional credit, even across restart. |
| Crusher held | Check both trays. Redstone delays new jobs. A power loss freezes the paid job. Restoring FE resumes it. Breaking the machine returns reserved stock and forfeits progress. |

| Engine and Dynamo | Combustion and discharge |
| --- | --- |
| ![Crank, connecting rod and flywheel](images/steam/shaft.png) | ![Open relief on the ceramic header](images/steam/fire.png) |
| ![Boiler service panel](images/steam/boiler.png) | ![Two output trays and paid work](images/steam/ore.png) |

JEI opens the full fuel exchange from the steam gauge, the shaft exchange from Engine output, the pump cycle from its batch readout and [both ore recipes](images/steam/crushing.png) from the progress bar. Patchouli shows the [adjacent sockets](images/steam/layout.png) and recovery steps. All four machines work without either integration. [Steam drive](images/steam/drive.png) · [Pumping](images/steam/pump.png)

### Plant connections and quantities

The Boiler uses two copper plates, four iron plates, a Ceramic Insulator, a furnace and a Water Pipe. The Engine uses three iron plates, a copper plate, a shaft assembly, a Formed Case and a Steam Pipe. Each pipe pattern produces eight blocks. The Pump needs two Formed Cases, an Electric Motor, Copper Wire and glass. The Crusher needs two iron plates, two shaft assemblies, a Formed Case, an Electric Motor, two cobblestone and one iron ingot.

For a self-supplied installation, branch the rear cable back to the Pump. Use a bucket to prime the Boiler before expecting the pump to start. Clear redstone from all three steam machines and leave room in both crusher trays.

## Engineer's equipment

[Age II · E1–E4](PROGRESSION.md#ii-e--engineer-equipment) · [Watch the drive and field survey](images/equipment/motion.mp4) · [Reproduce the session](#equipment-fixture)

| Work clothes and visor | Pickaxe at the bench |
| --- | --- |
| ![Engineer armor with a powered pickaxe](images/engineer-equipment.png) | ![First-person motor and gauge](images/equipment/pick.png) |

The Engineer's pickaxe, axe, shovel, hoe and sword, and helmet, chestplate, leggings and boots, use individual internal FE buffers and the Charging Dock. Their single-block and normal combat actions have the corresponding vanilla 1.21.1 netherite mining tier, speed, attack damage and speed. Charged armor has the matching armor points, toughness and knockback resistance. There is no set bonus, area or vein mining, extra combat effect, movement boost, backpack, drill or chainsaw. Each piece shows current FE, effective and original capacity, and service condition. Each drive has a sage case, copper winding, leather grip and moving collar. A powered swing advances the collar. The motor sounds only when the action commits. A descending click marks the last assisted action. Turn Screen Effects down to zero to skip drive and needle motion.

Read the lamp count on the icon or suit. Red means manual. One lit segment means assisted, two mean at least half and three mean at least 95% of the current maximum. The needle on the held tool follows the same bands. Hover for exact FE, whole assisted actions or hits and wear. The helmet visor, chest regulator, belt and boot lamps follow their own cells. A suit gives one bracing cue per hit even when all four drives engage.

| Piece | Original capacity | FE per successful action | Wear per successful powered action |
| --- | ---: | ---: | ---: |
| Pickaxe / axe / shovel / hoe | 4,000 each | 20 per block broken, successful block transformation or damaging melee hit | 1 |
| Sword | 4,000 | 20 per damaging hit or block broken | 1 |
| Helmet / chestplate / leggings / boots | 4,000 each | 20 per qualifying damage event, per equipped piece | 1 per event |

Each completed action samples the piece’s charge before spending 20 FE. Failed, cancelled and creative actions leave its charge and wear intact. Armor checks each piece independently before damage is calculated. A qualifying event is one for which vanilla armor applies, and a hit consumes at most once per piece regardless of damage amount. At less than 20 FE, tools use vanilla iron tier, speed and attack attributes, and armor supplies the corresponding iron armor points with no toughness or knockback resistance. They remain usable and never disappear from depletion or wear. A dock can charge any single piece at up to 32 FE/t to its current effective maximum. No worn capacity is restored by charging.

Each 100 wear units removes 100 FE of maximum capacity, down to a floor of 2,000 FE. Track residual wear below the next threshold. No fractional capacity is lost. When a threshold lowers capacity, clamp current charge to the new maximum and report the loss. At the floor, further successful powered actions do not accumulate wear. Service one piece in the Electronics Workbench with one Contact Strip and one Iron Pressed Plate and 640 FE. It clears all wear and restores its 4,000 FE maximum, retaining its current charge without adding FE. Servicing a full-condition piece is rejected without consuming inputs. A powered, blocked or interrupted job reserves inputs, preserves the item and commits once. Its name, enchantments and other item data survive. The workbench provides physical service. Anvils accept compatible enchanted books and names. Combining copies gives no repair. Enchanting tables, books and anvils support the equivalent vanilla tool or armor enchantments and vanilla incompatibility rules. Unbreaking rolls once for each otherwise eligible wear unit (not FE cost), Mending removes up to two stored wear units per XP point, including residual wear, consuming only XP actually needed. Recalculate capacity from the remaining complete 100-wear thresholds after each repair. Mending never adds charge. Tooltips expose these differences, and service and Mending clamp charge to the effective maximum. Use vanilla enchantability for the corresponding netherite item. Vanilla Mending on ordinary equipment uses orb XP first. An equipped Engineer’s piece can spend the remaining whole points. The last odd wear unit costs one XP.

A fresh charge covers 200 assisted actions. Each powered block break, strip, scrape, path, till or damaging melee attack spends one action. The sword retains vanilla sword interactions. A newly made piece starts empty. Carrying it to another player or putting it in a hopper preserves its exact condition.

| [Charge at the Dock](images/equipment/dock.png) | [Check a spent tool](images/equipment/inventory.png) | [Preview service](images/equipment/preview.png) |
| --- | --- | --- |
| Supply the rear terminal. Choose partial export for an early pickup. | A 4 FE remainder needs another 16 FE to engage. | Before paying, read how much wear will clear and how much charge will remain. |

The workbench reserves one piece. An interrupted job [keeps the paid progress](images/equipment/service.png). Restore power to finish, clear a blocked tray or dismantle to recover the original inputs. Dismantling forfeits the FE already spent. Service keeps trim and custom components. Build another drive to outfit another player.

### Manufacturing

All ingredients are consumed and all outputs start empty. At the Electric Press, form an Engineer Tool Head from two Iron Pressed Plates and one Contact Strip (960 FE). Form an Engineer Armor Panel from two Iron Pressed Plates and one Ceramic Insulator (960 FE). At the Electronics Workbench, assemble one Engineer Drive from one Electric Motor, one Basic Circuit, two Copper Wire and one Battery Cell (1,280 FE). The Wire Mill supplies six wire per copper plate. A crafting table combines a drive, a head and one Workshop Shaft Assembly for each pickaxe, axe, shovel, hoe or sword. The selected recipe specifies the resulting item. Each armor piece takes a drive, one leather and the required panels (helmet 2, chestplate 4, leggings 3, boots 2). Each piece requires its own drive, motor and empty cell. These are distinct data-driven recipes, with item selection explicit in the recipe interface. No Electrical Test Stand is required. Open the [JEI assembly list](images/equipment/jei-drive.png) from the workbench progress arrow. [Service](images/equipment/jei.png) links each example to the same piece with wear removed and the same stored FE. Check [installed inputs](#products) before changing a service recipe.

### Field surveying

1. Place glass above the center of a wire, circuit, wire row and an **empty** Battery Cell below it. Charge the Geological Scanner at the Dock. It holds 4,000 FE. Sneak-use air to cycle Nearest oil, Next oil, Paired pocket, Nearest Bauxite and Next Bauxite.
2. Use in the Overworld. A successful sweep spends 40 FE. The [brief reading](images/equipment/bearing.png) shows grade, a compass bearing with north up, horizontal range band and charge. Walk in that direction and scan again. Within 48 blocks a [brass latch and double tone](images/equipment/lock.png) mark a pin. Hover to distinguish the last sweep from the retained pin. A distant reading keeps the earlier pin.
3. Use Paired pocket after pinning oil to find its partner, or Next to cycle sites. A Survey Stake copies a known pin from your inventory. Follow its arrow and use the stake to read the distance. Copying the pin grants no rights.
4. For minerals, select Bauxite, pin and sneak-use the scanner on a block in the exact column. Carry a Workshop Hammer and a Sample Canister. Four Bauxite cost one hammer use and 160 FE. The site takes 200 server ticks to recover for everyone. Use the [sealed sample](images/equipment/sample.png) with room for four pieces. The empty canister returns. Smelt the four pieces individually for Aluminum Stock. New terrain also has small Bauxite deposits in stone at Y 16–88.

Each sweep visits at most 36 signed cells, with one mineral or up to two oil candidates per cell. It filters by the border and 608-block radius, with stable cell and pocket order for ties. No terrain queries or chunk tickets. Discovery still uses placement version 1. Sampling checks the held instrument, saved site, loaded target, permission, reach, charge, hammer and canister on the server. A competing sample reports the remaining wait. No additional resource or extraction rights are stored on the scanner.

Keep the [scanner and manual sample](../src/main/java/exora/equipment/ScannerItem.java) useful even without a Pumpjack or future expedition robot. Verify [contested samples and paired pockets](../src/gameTest/java/exora/equipment/SurveyTest.java). Continue to [First Oil](PETROLEUM.md#c1--first-oil) with hand-fed steel assemblies.

## Phase F workshop utilities

[Age II · F1–F4](PROGRESSION.md#ii-f--electrical-utilities-and-construction) · [Watch assisted placement](images/construction/motion.mp4) · [Reproduce the session](CONSTRUCTION.md#client-fixture)

[Tank, indicator and materials](images/construction/services.png) · [Tank instruments](images/construction/tank.png) · [Construction plans](CONSTRUCTION.md)

Raise a Water Storage Tank so a Water Pipe can leave from the bottom. Run a line from the Electric Pump’s top outlet to the Tank’s rear inlet. Run the bottom line to the blue rear inlet of the Boiler. Keep the water inlet and outlet runs separate. The sight glass shows fill level, a comparator reports it on a 0–15 scale, and the panel shows the stored volume up to 8,000 mB. Long glass divisions span two buckets, short ones a single bucket. The panel counts full buckets available and shows the last automatic batch. Check the bottom route for unloaded edges, the pipe limit or a blocked receiver. The automatic outlet offers 100 mB every four ticks. Sided fluid handlers accept or supply water within the available capacity. Redstone pauses automatic transfers. A Water Bucket fills 1,000 mB and an empty bucket draws 1,000 mB. Recover water before removing a tank.

Face the Electrical Status Indicator’s rear terminal toward the source to inspect. Use an empty hand to cycle FE Available, Machine Running and Redstone Input. The bolt, gear and torch identify the three modes. Sneak-use reads the setting and rear direction. FE Available checks a source or the loaded branch for available output without spending energy. Machine Running follows the active state of an adjacent supported Exora machine. Redstone Input follows the rear signal. Use the Power Meter for actual FE/t. [Cutting the redstone input](images/construction/running.png) lets the adjacent generator resume and lights the gear.

Use Iron Casing, Copper Panel and Metal Grating to build service rooms and machine surrounds. Turn Coal Generator Ash into Ash Aggregate. Turn Ore Crusher Tailings into Tailings Aggregate, then combine it with an Iron Pressed Plate to make Industrial Flooring. The Guidebook shows both utility installations and all construction recipes. JEI discovers their crafting recipes and describes the two utility blocks.

### Operating tradeoffs

- A full Coal Generator burn supplies 9,600 FE over 400 work ticks. Its output covers one 24 FE/t Crusher or one 20 FE/t Furnace at full speed. Run them in batches, buffer shorter peaks, or expand supply to run both together.
- One Boiler produces 20 mB/t when heating. A loaded Engine consumes 10 mB/t and supplies up to 64 FE/t to an aligned Dynamo. A second Engine and Dynamo can use the other half of that production if the electrical demand can absorb it. A single Engine can run from a Boiler that pauses under backpressure. A Relief Valve keeps the Boiler moving by spending surplus steam. Start an empty pumped installation with one or more buckets, the Coal Generator or a charged pack.
- Smelting doubled ore electrically takes 2,560 FE per raw ore across the Crusher and Furnace. Vanilla furnace smelting can cover the two smelts with fuel instead. The two routes give the same metal and keep Tailings separate.
- The equipment overhaul consumes 640 FE, one Contact Strip and one Iron Pressed Plate. A replacement tool alone needs at least a 1,280 FE drive and a 960 FE head, plus upstream components. Overhaul preserves the piece’s stored charge, name and enchantments.

### Industrial construction

| Block | Crafting ingredients | Yield |
| --- | --- | --- |
| Iron Casing | Four Iron Pressed Plates and one iron nugget. | 8 |
| Copper Panel | Four Copper Pressed Plates and one iron nugget. | 8 |
| Metal Grating | Two Iron Pressed Plates, two iron bars and one iron nugget. | 6 |
| Ash Aggregate | Four Ash and one cobblestone. | 4 |
| Tailings Aggregate · Phase D | Four Tailings and one cobblestone. | 4 |
| Industrial Flooring | Four Tailings Aggregate and one Iron Pressed Plate. | 4 |

Open [Plans](CONSTRUCTION.md) with **K** or from your inventory. Inspect or repair either furnace by hand. The optional [Construction Setter](../src/main/resources/data/exora/recipe/construction_setter.json) uses a motor, shaft assembly, Iron Pressed Plate, Basic Circuit and an empty Level I Battery Cell. Charge it in the ordinary dock. No steel required.

## Storage levels

The current Level I and II devices keep their IDs. Later levels describe proposed targets. Actual transfer also depends on the local cable, direction and shared allowance.

| Age | Level and status | Battery Cell | Portable Battery | Battery Bank | Bank shared transfer | Dock charge / pack supply |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| I · Workshop | None | — | — | — | — | — |
| II · Electrical | I · Implemented | 4,000 | 8,000 | 32,000 | 64 | 32 / 16 |
| III · Mechanized and Applied Technology | II · Implemented | 16,000 | 64,000 | 256,000 | 256 | 128 / 64 |
| IV · Aerospace | III · Proposed | 64,000 | 256,000 | 1,024,000 | 1,024 | 512 / 256 |
| V · Atomic | IV · Proposed | 256,000 | 1,024,000 | 4,096,000 | 4,096 | 2,048 / 1,024 |
| VI · Fusion | V · Proposed | 1,024,000 | 4,096,000 | 16,384,000 | 16,384 | 8,192 / 4,096 |
| VII · Orbital and Planetary | VI · Proposed | 4,096,000 | 16,384,000 | 65,536,000 | 32,768 | 16,384 / 8,192 |
| VIII · Cosmic Engineering | VII · Proposed | 16,384,000 | 65,536,000 | 262,144,000 | 65,536 | 32,768 / 16,384 |

Capacities are in FE and rates in FE/t. These are starting values for the standard forms. From Level II, a standard pack contains four cells' worth of capacity and a standard bank holds four packs' worth. Line rates grow with the first industrial and flight loads. The highest level emphasizes deeper reserves and parallel feeder branches. A fitted store or port may have a lower rating for its load, enclosure or thermal constraints. Before assigning a rating, measure the stage's representative source, load, charge dwell and reserve requirement.

### Forms and interchange

| Form | What it does | How its level applies |
| --- | --- | --- |
| Battery Cell | Replaceable electrical stock for tools, modules, small robots and manufacturing. | Carry its own level and charge. Use the cell capacity for the standard item. A recipe may specify an empty cell at an exact level. |
| Portable Battery | A reusable pack for swappable equipment, service loads and field backup. | Build from empty cells and a rated enclosure. The pack owns one charge balance and its output has a separate rate cap. Removing a pack transfers the same stack with its remaining charge. |
| Battery Bank | A stationary reserve with directional line ports and a shared total transfer budget. | Build with rated storage modules, controls and enclosure parts. Assign a level by the installed controller and rated modules. Show stored FE, reserved FE, in/out rate and available line headroom separately. |
| Charging Dock and Charge Bay | A service point for one or more compatible battery or equipment sockets. | The charger applies its own rate and the inserted item's limit. The charge still belongs to the item or vehicle. A controller cannot charge the same socket twice in one tick through separate entry points. |
| Energy Cell and application buffers | A fitted electrical store in a suit, robot, traction module, industrial machine or expedition kit. | A proposed Energy Cell is an application-rated electrical cell, with level, actual capacity, form and max draw shown. It can use a smaller capacity than a standard item. A Flight Battery is a Level III pack with flight fittings. Habitat banks and Reserve Buffers use Level VI and VII stationary profiles where the relevant facilities call for them. |

Legacy items keep their Electrical recipes and operating rules. III-C4 adds **Level II Battery Cell**, **Level II Portable Battery**, **Level II Battery Bank** and **Level II Charging Dock**, with the numbered rating shown. A new level needs a representative storage application where capacity or reserve matters. Add a new generic form only if it serves a use across multiple devices. A later expedition module can bring a higher rating while existing tools and ordinary cars keep their original battery sockets. The Level I bank's two pack trays share the 64 FE/t line budget. Its dock charges at up to 32 FE/t and can supply up to 16 FE/t from a compatible pack. Existing Engineer equipment, Field Meters and Work Lights retain their implemented charge and service behavior. Dynamo reserve remains a Level I integral machine buffer. Heat reservoirs, fluid tanks, process fuels and exotic Field Cells keep distinct media and ratings. [Current save behavior](ARCHITECTURE.md#save-support) · [Field engineering](COSMIC_ENGINEERING.md)

For future equipment, reserve high-drain sockets for approved packs and make adapters explicit. A Level I supply can feed a later compatible charging station slowly where a rated service port allows it. Throughput is limited by the least remaining capacity along the route, including the source, conductor, station and receiver. Keep low-rate branches useful for lighting, controls and backup. A storage label does not raise the rate of the cable it joins.

Level II recipes require four empty cells or four empty packs. Drain a placed Level II bank before taking it down. Use a separate supported transfer or discharge operation before upgrading a charged pack, and show the available destination and expected recovery. Recovering, installing or replacing a module updates one owner, with any discarded charge shown explicitly. An electronic record can reserve charge for a trip or job but does not copy it into its own balance. A receiving station gets energy once, after the authorized transfer commits.

### Manufacture, presentation, and role

These are design cues and example supply chains. Each level uses the materials and interface vocabulary of the age that introduces it. Age is visible in silhouette, lighting and panel organization as well as paint. Apply a readable level numeral or notch, icon and connector shape alongside hue. Use a common status vocabulary for readiness, charging, reserve, pause and faults. The Level I row describes the existing equipment. See [age identities](ART_AND_UX.md#a-family-resemblance-across-eight-ages).

| Level | Fabrication and feature | Visible form and operation |
| --- | --- | --- |
| I · Electrical | Existing formed cases, ceramic insulation, contacts and capacitors. Keep the installed cell, portable pack, bank and dock recipes. | Copper and ceramic fittings, local dial or needle, individual trays, simple reserve choices. |
| II · Mechanized | Steel, fired ceramic, contact stock, Polymer and controls. Make cells at the bench and assemble empty packs at the table. | Skid-mounted ribbed racks, replaceable modules, legible ports and separate state, load and reserve readings for workcells or a vehicle depot. |
| III · Aerospace | Lightweight Composite Panels, ceramic isolation, Sensor and Control Modules. Make a flight pack and verify its docking and reserve behavior at the Hangar. | Low-profile quick-swap housings, docking keys, sortie and return allocation shown together on the preflight panel. |
| IV · Atomic | Ceramic-lined steel, sensor-checked isolation and a monitored service rack. Stage a local reserve before handing sustained load to the reactor. | Shielded cabinets with service windows, clear isolation and cooling indicators, and a separately marked reserve channel. |
| V · Fusion | Precision housings, rated connectors and a measured startup reserve built using earlier industrial and laboratory fabrication. | Parallel bus modules and staged reserve readouts that show which startup loads are permitted next. |
| VI · Orbital and Planetary | Serviceable enclosure modules, environment-rated connectors and accessible local spares for off-world sites. | Sealed, swappable habitat racks and a panel that distinguishes critical utilities, solar charging and exportable surplus. |
| VII · Cosmic Engineering | Reserve Buffers use late field-era fabrication and stellar service fittings while storing ordinary FE. A Grid Coupler handles bounded electrical batches. | Segmented reserve stacks and separate local load, transit and export allocations. The exotic Field Cell is visibly distinct from an electrical Energy Cell. |

### Forge Energy limits and save behavior

On Minecraft 1.21.1 the NeoForge `IEnergyStorage` boundary takes and returns signed Java `int` quantities, including stored and maximum FE. Exora uses a nonnegative range up to 2,147,483,647 FE for each exposed store. The largest single bank in this sketch fits within that limit. Serve standard FE on configured sided capabilities. Keep the transaction within the available amount or space, remaining port and cable budgets, and the API range. Simulating consumes no budget or energy. Recheck at commit, debit and credit one transfer, and meter only the committed amount. [NeoForge 1.21.1 capabilities](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/) · [NeoForge energy interface](https://github.com/neoforged/NeoForge/blob/1.21.1/src/main/java/net/neoforged/neoforge/energy/IEnergyStorage.java)

Use wider arithmetic before summing capacities or multiplying values to render gauges. A future multi-bank or multi-site view can report exact aggregates with checked `long` bookkeeping and a server-synced readout. An aggregate display does not represent a second store. If one future controller exceeds the API limit, give it identifiable bounded storage segments with assigned port adapters. Each adapter reports its segment's exact capacity and charge and shares that segment's transfer budget. Never expose a facility-wide clipped capacity as though it represented one port's stored balance. A split, reload or reconnect must not refill the bank, its segment or the line. See [architecture](ARCHITECTURE.md#save-support).

Persist actual FE with the existing block entity, item or vehicle that owns it. Use a versioned record when introducing new controller state and reserve thresholds. Preserve the current Level I component and save fields. Resolve unloaded or disconnected state consistently with existing loaded networks, with no energy manufactured during time away. Verify clamping near the API limit, multi-port races, repeated simulations, exact totals across unload and rejoin, and charge recovery at a paused line or blocked destination.

## Products

Use the [installed recipes](../src/main/resources/data/exora/recipe) for ingredient tags, quantities and pack overrides. The [power grid](../src/main/java/exora/energy/LocalPowerGrid.java) enforces shared limits. Check the [utility tests](../src/gameTest/java/exora/energy/LocalUtilityTest.java) before changing cells, protection or charging.

- [Pressing](../src/main/resources/data/exora/recipe/electric_pressing) supplies plates, cases, contact strips and equipment fittings.
- [Drawing](../src/main/resources/data/exora/recipe/wire_drawing) and [electronics](../src/main/resources/data/exora/recipe/electronics_assembly) supply coils, circuits, relays, storage and drive parts.
- [Crushing](../src/main/resources/data/exora/recipe/crushing) feeds smelting and building stock.

## Reproduction

#### First circuit fixture

Use the [pinned tools](DEPENDENCIES.md) and a disposable `run/electrical` directory. The [client fixture](../src/gameTest/java/exora/client/ElectricalStudy.java) places an isolated circuit for camera checks. The survival accounting is exercised separately by the counted route above.

~~~sh
python -B art/electrical/generate.py --check
./gradlew runClient -PelectricalStudy=film -PwithoutGeckoLib
python -B art/electrical/encode.py
./gradlew runClient -PelectricalStudy=guide -PwithJei -PwithPatchouli
~~~

The first launch saves an order at 240 FE. The second checks that order, finishes it with five turns and opens the recipe and book pages. Frames and stills go to `run/electrical/studies`. The [encoder](../art/electrical/encode.py) combines 80 client frames at 20 fps with the original cues timed to the fixture, writing `build/electrical.mp4`. The [MIT master](../art/electrical/generate.py) uses sixteenths, Y up and north front. It synthesizes two one-shots and a one-second periodic motor loop at 44.1 kHz. No external samples or new runtime dependencies.

### Manufacturing fixture

Use the [pinned tools](DEPENDENCIES.md) and a disposable `run/manufacturing` directory. The [client fixture](../src/gameTest/java/exora/client/ManufacturingStudy.java) stages a camera setup separately from the survival tests. The film run moves drawn wire to the bench and saves a disconnected order. The guide run checks its balance, reconnects it, verifies further output and opens JEI and the book.

~~~sh
python -B art/manufacturing/generate.py --check
./gradlew runClient -PmanufacturingStudy=film -PwithoutGeckoLib
python -B art/electrical/encode.py --manufacturing
./gradlew runClient -PmanufacturingStudy=guide -PwithJei -PwithPatchouli
~~~

The [MIT master](../art/manufacturing/generate.py) uses sixteenths with north front and Y up. The [encoder](../art/electrical/encode.py) combines 120 client frames at 20 fps with a timed mix of original mono cues. Stills land in `run/manufacturing/studies` and the clip in `build/manufacturing.mp4`.

### Utility fixture

Run the [isolated study](../src/gameTest/java/exora/client/UtilityStudy.java) in order. It uses the marked disposable world under `run/utility`, including the player's inventory. Keep personal saves elsewhere. The [MIT master](../art/utility/generate.py) reuses Workshop and Electrical finishes in sixteenths, north front and Y up. The copper blade rotates about (4, 8, 5.5) around Z. Five baked poses keep the end states visible without an animation library. The three mono cues are synthesized with the foundation strike generator.

~~~sh
python -B art/utility/generate.py --check
./gradlew runClient -PutilityStudy=capture -PwithoutGeckoLib
./gradlew runClient -PutilityStudy=restore -PwithJei -PwithPatchouli
~~~

The rig stages a 24,600 FE bank and 4,132 FE pack. A 16 FE/t fuse trips after 20 ticks with a 32 FE/t dock. It saves the latched trip, cut item line and balances under `run/utility/studies`. The next launch checks stationary and portable FE and both wire counts, restores the protected branch at 32 FE/t, reconnects the item line and opens the book. Check [LocalUtilityTest](../src/gameTest/java/exora/energy/LocalUtilityTest.java) for survival production, remote power, competing extraction and exact transfer costs. [ExternalPowerTest](../src/gameTest/java/exora/energy/ExternalPowerTest.java) exercises callbacks during settlement.

### Steam fixture

Use [SteamStudy](../src/gameTest/java/exora/client/SteamStudy.java) only under the marked disposable `run/steam` directory. The rig places the equipment, provides stock, uses a water bucket, opens the relief branch, cuts the FE return and holds each steam machine. The second launch compares water, steam, remaining burn, fractional credit, FE, work and both products before restoring service. The bottom port collects both outputs. The [GameTests](../src/gameTest/java/exora/energy/SteamAndOreTest.java) also cover hopper extraction, two loaded engines, a cut during delivery and sixteen independent runs.

~~~sh
python -B art/steam/generate.py --check
./gradlew runClient -PsteamStudy=capture -PwithoutGeckoLib
./gradlew runClient -PsteamStudy=restore -PwithJei -PwithPatchouli
python -B art/electrical/encode.py --steam
~~~

To recheck the four JEI hit areas on the staged world, use `-PsteamStudy=recipes -PwithJei -PwithPatchouli`.

The [MIT master](../art/steam/generate.py) uses north-facing sixteenths. The rotor axis matches the Dynamo at (8, 7). A 1.5-unit throw drives a four-unit rod and vertical slide. The crusher makes four strokes per order. Native parts honor zero screen effects. The [review encoder](../art/electrical/encode.py) uses 234 of the 260 client frames at 20 fps with a timed mix of the four original mono effects. Stills land in `run/steam/studies` and the clip in `build/steam.mp4`.

### Equipment fixture

Use a fresh disposable `run/equipment` for the two [EquipmentStudy](../src/gameTest/java/exora/client/EquipmentStudy.java) launches. The fixture supplies parts, FE, display gear and the survey kit. It assembles a drive in the workbench, resolves the pickaxe grid recipe and charges the new piece through the dock. Four survival breaks leave 44, 24, 4 and 4 FE from 64. Service pauses after 16 FE. Reopening supplies the remaining 624 FE and checks the name, Efficiency II, wear and 4 FE remainder. The survey uses a real seed candidate, marks the flat surface at that column and checks two sweeps, a hammer use, one sample, four Bauxite and the returned shell.

~~~sh
python -B art/equipment/generate.py --check
./gradlew runClient -PequipmentStudy=capture -PwithoutGeckoLib
./gradlew runClient -PequipmentStudy=restore -PwithJei -PwithPatchouli
python -B art/electrical/encode.py --equipment
~~~

The [equipment master](../art/equipment/generate.py) exports original models, sprites, armor layers and mono cues. The [encoder](../art/electrical/encode.py) sequences 287 client frames at 20 fps and mixes the authored cues at the scripted actions. The audio is a timed mix. Stills go to `run/equipment/studies` and the reel to `build/equipment.mp4`. The release JAR excludes the fixture.
