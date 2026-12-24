# Age III · Mechanized and Applied Technology

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

**Phase A, [B1](../FIRST_OIL.md), [B2](../GATHERING_LINES.md) and [B3](../GAS_HOUSE.md) are implemented. [B4 Tower Yard](../TOWER_YARD.md) adds the tower, depot, Motor Generator and Level II distribution. [B5 Conversion Works](../CONVERSION_WORKS.md) adds residue conversion and matched dispatch. [B6 Power District](../POWER_DISTRICT.md) adds twin feeders and automatic standby.** Phases C–E remain proposed. Age III changes the player’s scale of work: build one steel shop, tap a permanent oil site, then use the output to make cars, supply machines from one terminal, and send a robot out for materials. The physical requirements below define access. Any part can be supplied by another player or made earlier if the station and ingredients are available.

| Phase | First useful result | What lets it start |
| --- | --- | --- |
| A · Materials and Foundry | Make steel, frames and actuators at a small hand-fed works. | Iron, charcoal, brick, Workshop tooling, Electrical circuits and a metered supply. |
| B · Petroleum and Industrial Power | Grow a well and still into a refinery district and power station. | A’s frames and motion parts, Electrical controls and old grid power. |
| C · Road Mobility | Build and service an everyday car. Expand into a collection and a few distinct work vehicles. | A’s parts, B’s rubber and polymers, plus charge or Motor Fuel. |
| D · Factory Networks and Robotics | Store and request stock in one place. Automate a batch and start recurring resource expeditions. | A’s machines, B’s materials and power. Uses no road vehicle. |
| E · Field Systems | Drive a tracked vehicle and try optional Minecraft combat roles and effects. | Common production and vehicle hardware, plus world/server policy. |

A and B are the manufacturing spine. C and D can develop in parallel. E, premium cars, renewables and construction machines are elective. Aerospace uses the materials and petroleum chain, with no mandatory car, robot, digital network, scenario or completion badge.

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

Make two heats. Spend two of the eight ingots on the Power Lathe. Turn four ingots into eight rods. Craft the Assembly Bench with the two remaining ingots and two rods. Use four rods for a frame and one for an actuator. Keep the spare rod as a Filter Gate sample. [Parts and costs](../catalog/03-mechanized.md#machine-orders)

The two heats, four cuts, frame and actuator total **24,000 FE** with earlier parts in hand. A full Level I bank with an 8,000 FE reserve can cover this work alone. Run one station at a time on a metered feeder. The lathe and bench take up to 48 FE/t each, so use a reinforced line and bank or steam Dynamo for full speed. A Coal Generator works at half speed for these two machines.

Choose an order with the arrows before loading. Faded stacks show quantities for the next batch. The menu reads actual and rated FE/t, progress and the first blocker. Click the progress bar to open JEI. Feed from the top, front or sides. Collect at the back or below. Supply power from any side.

### Run a local line

Place a belt behind a west-facing lathe and a gate one step farther east. Look east to place both. Put a crate east of the gate and an Assembly Bench to its south, facing west. Use a rod on the empty gate. Exact matches turn right into the bench. Other cargo, including axles, goes straight. Select frames and load plates. A belt pulls up to eight items from the rear and carries them one block in ten ticks. The line waits at a full destination. No handling device draws FE.

- Use a held stack to load a belt. Empty-hand use reports status. Sneak-use with both hands empty to retrieve cargo, then repeat on an empty gate to forget its sample. A hopper underneath can take stopped cargo.
- The 18-slot Buffer Crate serves every face. Sneak-use it empty-handed to toggle **Keep One**. Automatic extraction then leaves one of each stack as a place marker. Players may take the last item.
- Use an Industrial Controller for totals from immediately adjacent machines and crates. Sneak-use with empty hands to toggle a redstone hold on all sides. A lever also pauses work. Comparators read crate fullness and belt occupancy.

### Recover a stopped batch

A power cut, redstone hold, full tray or broken structure preserves progress. Clear the obstruction and restore the original footprint. A job started with recovery needs its upper port back. Removing the controller, lathe or bench ends that job. Pick up queued stock, reserved ingredients and completed products. Burned heat fuel and spent energy stay spent. The controller owns the furnace's contents, so a detached hatch drops no second inventory.

![Controller panel during a heat](../../images/mechanized-panel.png)

## B · Petroleum and Industrial Power

**[First oil](../FIRST_OIL.md), [Gathering lines](../GATHERING_LINES.md) and [Gas House](../GAS_HOUSE.md) are playable.** [Tower Yard](../TOWER_YARD.md), [Conversion Works](../CONVERSION_WORKS.md) and [Power District](../POWER_DISTRICT.md) complete the six playable builds. Start with a walking beam in a clearing. End with a field on either side of a valley, two lines meeting at a tank farm, a tower with a service gallery and a power hall that keeps running when the road depot fills. The satisfying change is what the player can leave running when they walk away to work elsewhere in the loaded yard.

This replaces the [preparation study's](../PRE_PHASE_B_REVIEW.md) direct four-product batch and interchangeable generator. **Petroleum Refinery** now names the connected works. Its central Fractionating Tower takes prepared oil and still needs other machines to make road fuel or gas. The first still, grease works and small engines have permanent jobs. Preserve [EX-003, 004 and 012–016](../DECISIONS.md), including earlier power, persistent regional resources, physical progression, Level II and a common base for aerospace. Neither reaching a stage nor building a showcase plant grants permission.

| For review | Authoritative proposal |
| --- | --- |
| What to fabricate and where to connect it | [Plant catalog and structure plans](../catalog/petroleum.md) |
| Where to build and how far to run a line | [Survey](../systems/resources.md#survey-and-throughput-targets) and [pipeline layouts](../systems/logistics.md#petroleum-corridors) |
| What each batch makes, how to choose a route | [Process diagrams and orders](../systems/fuel.md) |
| What can run together | [Power stations and budgets](../systems/energy.md#petroleum-power-budgets) and [storage](../systems/energy-storage.md) |
| What the player sees and hears | [Plant art and interaction brief](../systems/visual-language.md#the-petroleum-works) |
| What has to work before shipping | [Ownership and recovery](../ARCHITECTURE.md#petroleum-ownership) and [delivery and test plan](../ROADMAP.md#mechanized-b-delivery-plan) |

### Six builds in survival

Times are **active project estimates** from a working A shop, assuming ordinary survival movement, 20 TPS, no bulk imports and some interest in laying out a permanent facility. The 20–40 h total describes a developed district. It includes making stock, exploring, constructing, routing and testing. A player after just rubber or a flight supply can finish considerably sooner. No clock runs down to unlock the next project.

| Build | New capability and physical dependency | First useful test before expanding | Estimated hours |
| --- | --- | --- | ---: |
| B1 · First oil | Scan from the old shop. A's drivetrain lifts crude. Ceramic fittings and brick heat let the Field Still split it on earlier FE. | Take a can back or start a Field Engine beside the well. The little flywheel can run the pump and a lathe together. | 2–4 |
| B2 · Gathering lines | Turn Still Bottoms into grease and paving stock. Fit greased bearings in Transfer Stations and the next generation of rotors. | Bridge a ravine, watch the receiving float rise and close a branch without losing a drop. Buffer enough crude to build during a field outage. | 3–6 |
| B3 · Gas house | A bearing-mounted Separator intercepts crude before the still. Dry the Wet Gas, run a Gas Engine and use its liquid coproduct with Field Oil to mold the first seals and cases. | Switch a heater from charcoal to gas. Leave a reserve for the next heat and make both a resilient and a rigid part. | 3–5 |
| B4 · Tower yard | Rubber seats and Polymer liners make the tall column and new fuel service practical. Split Settled Oil for bulk blending, power a Motor Generator and lay a metered trunk. | Choose between a depot fill and three material orders with the same cut. Draw fuel at a marked bay before any car exists. | 4–8 |
| B5 · Conversion works | Naphtha makes the lined conversion core possible. Build a Residue Converter and a bulk mixer route. Add a second field to sustain simultaneous lines. | Stop the paving line and fill the road tank. Keep making power using the entire incoming barrel. Divert one batch for bearings or more Motor Fuel. | 4–8 |
| B6 · Power district | Fit recovered carbon parts into a turbine rotor. Add independent feeders, storage and automatic reserve service around the existing engines. | Disconnect a field, start the shop from the reserve, then restore the tower and measure real surplus with all branches connected. | 4–9 |

**The first afternoon.** Pack the charged scanner, two or three stakes, supplies for a pump and a can, a Coal Generator, meter and cable. Mark both a candidate and a sensible crossing before committing to the valley floor. A water site can take a built platform. Keep the pump near the edge overlooking the route. On an isolated line collect one bucket equivalent. Stop the pump, put that oil and one charcoal into the still, and listen for the outlet catches. Run the engine on Field Oil from A and store Bottoms from B for the B2 Grease Mill. An empty Level I installation can charge between steps. A [full bank](../systems/energy.md#petroleum-power-budgets) covers them in sequence with room for a mistake. No pipeline, second well, gas, powered gate, Level II pack or new metal is required.

**Choose a center.** Keeping stills at the wells gives each outpost a local restart supply but splits hauling across two products. Instead run crude downhill or uphill at the same game rate, put the heater where charcoal is available and use a remote engine only as backup. On a long ridge, place a break tank where the first pipe run ends. Walk the proposed line before spending steel. A loaded transfer test beats a distant waypoint. Bring pumps and the line midpoint into simulation range together if continuous flow matters.

**A plant that grows around the still.** Leave an aisle behind the still. At B3 cut the inlet, put the Separator there and change the drained still to Settled Oil. Route gas overhead to the Gas Dresser. Bring its Condensate down to the Blend Drum. One settled batch plus that condensate buys a Polymer order. Repeat for Synthetic Rubber. Keep a little grease in a crate before committing the last bottoms. Make a second drum only when two destinations compete. Earlier Field Oil remains useful at both ends of the line.

**Building upward.** At B4 erect the tower beside that aisle. Send the same Settled Oil to the tower instead, leaving the still on an isolated bypass. Keep the dresser and mill connected. Lay out the Naphtha takeoff facing two drum inlets so a lever can favor road stock or bulk feedstock. Route the service line along the front. On a hill, bring the catwalk from the high bank to the upper outlet gallery and put engines under the deck. A floor plan, distances and paint belong to the player. Internal trays and moving clearances come with the design.

**Changing the job of the yard.** At B5 give the converter the liquid that used to go to paving and the condensate previously sent to the small blend. Choose a richer liquid return for export or an additional gas stream for electricity. At B6 give utilities their own turbine feeder, put a bank by the production line and leave a small starter on an isolated switch. For a common load below one trunk rating, try the paired Load Governor instead of dividing the demand by hand. Keep engines near interruptible loads. Aim to hear the engine hall quiet down as the charging rack fills. An optional local priority valve can feed a waiting alternative. No remote recipe scheduler is needed.

### Playthroughs to compare

- **An old riverside Electrical world.** Run a low well alone on coal. Make the first bearings from one still batch. Run two separated batches for one mold of each kind. At this point the player can stop to build a quiet sealed pump shed, carry samples home or continue toward the tower. With the shop outside simulation range, build processing at the well, bring packed stock home and use local storage. Use the existing terrain throughout. Compare the walk against building a new lathe beside the river.
- **A solo builder on a ridge.** Pick the saddle halfway between neighboring heads. Use one pipe down each slope and a separate metered FE spur to each pump. Prime one train on steam. Start a second inlet as a large service order drains the crude reserve. Deliberately fill the Bitumen tank. Identify the first blocked machine, switch incoming bottoms to conversion and drain the remaining local batch. Measure how long the existing stock sustains the shop while laying the next span. Reuse the first still for field starts instead of rebuilding it.
- **Two players expanding a town.** One operates a standard well and tower, the other brings a second supply over a bridge. Give the depot first call on a Motor Fuel batch. When full, run a separate power drum and gas conversion branch. Share FE through two metered runs and let one player contest a can fill while the other pulls from the same tank. Disconnect the far player and check whether supply really stops at the simulation edge. Bring that section back and watch the same tanks refill. A single rich well can be a fine small factory. Parallel jobs and redundancy are the arguments for new sites.
- **An impatient pilot.** Use B3 Polymer and rubber, B4 Motor Fuel and bulk feedstock, plus manually sampled Bauxite for Aluminum Stock. Carry planned reserves to IV's fabrication and Fuel Finisher. Prove this route on old power with no second field, conversion, turbine, renewables, III-C/D/E, combat, computer or robot. In parallel, C can use the rubber and a compatible pack or Motor Fuel. D takes housings and real parts without a car. Keep composite layup, aviation grades, flight service and Level III in their later programs.

**What earns the time.** Ask players to locate the point where scaling out becomes more attractive than carrying a can, to explain the first stopped order from its face, and to show a project the extra power made easier. Record hands-on time separately from unattended production. If the hours mostly go to blanks, trips to unstick full outlets or waiting for a chunk, fix those before adding parts. If a well-stocked team builds everything in an evening, test whether it still made distinct siting, routing, product and restart decisions. Preserve the shortcut if it did.

## C · Road Mobility

Build a Vehicle Works around a powered assembly station and a clear bay. The preview lists the frame, drive, wheel set, controls, seats and compatible fittings. An empty bay and complete inputs produce one persistent hull. Add a Fuel Service Port or Charge Bay with matching power and fuel. Ordinary roads are optional. An existing yard, flatter field track or trail is enough to start.

- **First three**: Juniper Hatchback for everyday travel, Facet angular electric pickup for a charged utility platform, and Relay Cabover for moving bulk stock. The Facet has original bodywork, painted options and an exposed load bed. Its current load and actual draw determine range.
- **Collection**: expand after the shared chassis works into a luxury sedan, sports model, supercar, hypercar, trail SUV and luxury SUV. Distinguish steering, traction, ride, seats and drive layout, with plausible strengths at Minecraft scale. Some cars are simply enjoyable to collect. Two primary trucks and two useful construction vehicles are enough initially. Rail, marine, highly specialized freight and deep customization wait for a practical need.
- **Ownership and recovery**: place paint and wheel options at the same service station. Use a preview of compatible fittings. Parking, damage, a depleted reserve, docking and repair preserve the serial, inventory and fitted parts. Start with hand-loaded cargo and normal direct driving. A second driver or blocked berth cannot copy a hull. Aim for minutes of usable driving between services; tune a 64,000 FE Level II traction pack at roughly 8–10 FE/t cruise before adding variants. [Vehicle families](../catalog/vehicle-families.md#mechanized-fleets) · [Vehicle systems](../systems/vehicles.md)

## D · Factory Networks and Robotics

**Store and use real stock.** Place one powered Network Controller, a Storage Drive with an empty Storage Module, Data Cable and an Access Terminal. Deposit a mixed chest and search the shared inventory. Add one Import Interface and one Export Interface for a real machine loop. Their filters can be set from the item itself. The Crafting Terminal can draw ingredients and return leftovers to storage. A Processing Interface can stage inputs with a known machine and accept its result. Prove an explicit one-batch request before expanding to unattended patterns. Physical belts, hoppers and crates remain cheap, visible starts. [Digital storage](../systems/digital-storage.md)

**Automate distinct tasks.** A Workcell Arm moves items between reachable faces in a loaded workcell. A Utility Robot uses interchangeable Farm or Expedition Modules. The farm module works mature crops and replants only if it has seeds, using a bounded loaded plot. The expedition module visibly leaves a Robot Dock, enters a saved expedition state, and returns with a bounded profile-driven batch. Register the local regional mineral profile, charge the dock, fit a module, and provide output room. There are no blocks to break, tunnels to pathfind, route points to mark, or distant chunks to keep loaded. Profiles favor particular available resources, with vanilla mining still useful for fast targeted stock.

**Let it repeat.** A loaded dock can automatically buy another trip from its own verified FE when the buffer can accept the next result. A paid in-flight trip can reach its return time while you are on another planet. The result settles once, with no new trip while the dock is unloaded. Output, reservations and limitations are visible in the dock and, where connected, in the terminal. Routine service is recharge and reload; repairs or refits are occasional and explicit. [Robotics](../systems/robotics.md)

## E · Field Systems

Optional server-configurable Minecraft combat uses the same Vehicle Works, chassis, controls and service parts. A Scout Tank drives as a tracked platform and has a separately operated game turret. A range fixture assembles abstract handheld, projectile and area-effect items from invented stock. Sidearm, utility carbine, scattergun and marksman roles trade in-game handling and effect pacing. Marker Bomb and Signal Missile provide distinct authorized effects. Later aircraft and science-fiction equipment reuse the effect profiles and permissions. Give servers clear options for stance, allowed mobs or players, protected areas, expiry, and terrain effects. Practice leaves terrain intact. All civilian, scientific and space recipes work with combat disabled. [Combat](../systems/combat.md)

## Exit checks

- In a Workshop/Electrical save, hand-feed steel, find oil in old chunks and run the first Field Still batch on earlier power. Test wrong grade, blocked output, unload, shared ports and repeated inputs.
- Stock one drive, play with a split/rejoin, and trace a rod through storage, a processing request and finished assembly. Pause on missing FE, filters or space. Verify one settlement.
- Take the Juniper or Facet between ordinary service points, estimate usable range and recover the original depleted hull. Measure actual play before building the rest of the fleet.
- Dispatch one resource expedition, unload or travel away, restart and recover one batch. Test a blocked dock, a powered repeat and a scanned region with a different profile.
- Deliver Steel Frames, actuators, Polymer, rubber and Aluminum stock to a light fabrication cell. The conventional refinery supports aerospace through a later finisher, while the civilian base works with no optional field or vehicle required.

[Age III inventory](../catalog/03-mechanized.md) · [Aerospace](04-aerospace.md) · [Implementation roadmap](../ROADMAP.md) · [Presentation](../systems/visual-language.md) · [Technical references](../TECHNICAL_REFERENCES.md)
