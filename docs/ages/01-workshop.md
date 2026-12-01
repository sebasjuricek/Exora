# Age I · Workshop

**Status** — P1–P4 are playable through Workshop Commissioned and the optional Rotary Drives discovery. Both plate recipes accept hand power and sustained rotary work. Buffering, wind power, forming, bulk processing and material recovery are planned Workshop discoveries.

## Identity and loop

Start with a vanilla mining and smelting setup. Turn copper and iron into parts by hand, then build a machine that uses mechanical work to shape metal. The first improvement is control over work and throughput. A crank is convenient for an occasional plate. A water-driven workshop can make repeated batches while the player runs the rest of the base.

The recurring loop is gather and smelt → shape a blank → research a useful process → supply mechanical work → assemble a part that expands the workshop. The [Workshop catalog](../catalog/01-workshop.md) records the recipes, unlocks, and downstream uses.

## Progression

| Checkpoint | What the player builds or does | Evidence and benefit |
| --- | --- | --- |
| I-1 · Hand Tooling | Obtain wood, stone, copper, and iron in survival. Craft a Workshop Hammer and make a Metal Blank at a crafting table. Build a Research Bench and Hand Crank from early materials. | The blank gives the player a material to work. The bench exposes Mechanical Working and reports which samples are needed. |
| I-2 · Mechanical Working | Use the Research Bench and submit a copper sample and an iron sample. Craft the unlocked Mechanical Press from a frame, metal stock, and basic fasteners. | The server records the learned process and makes the press and initial pressing recipes available. |
| I-3 · Powered Pressing | Mount the crank facing the press input. Load a Metal Blank, start the press as the operator, and turn the crank until the job finishes. | The press produces a Pressed Plate and credits completed mechanical work to the authorized operator. It displays missing input, missing work, or output blocked. |
| I-4 · Workshop Commissioned | Craft a Workshop Shaft Assembly from a Pressed Plate, an iron fastener, and a wooden spindle. Show it at the Research Bench after completing the powered job. | The server checks the learned process, the assembly, and the player's completed job. It awards the milestone once, preserves the assembly for reuse, and opens Age II. |

A player can complete all four checkpoints with an adjacent crank and press. Crank work advances a valid job in bounded contributions. The press locks its input into the job when it starts and keeps its work when power stops. A finished job waits for output space and deposits its results once. Opening the machine, moving its output, or lending an assembly to another player does not confer operating credit.

## Material and tool chains

| Chain | Inputs and processing | What it supports |
| --- | --- | --- |
| Workshop metal | Mine copper and iron with vanilla tools and smelt them in a vanilla Furnace. A Workshop Hammer shapes an ingot into a Metal Blank at a crafting table. | Iron is a structural choice. Copper becomes the conductor stock for Age II. Both fall under the Metal Blank family. |
| Pressed stock | Press an iron or copper Metal Blank, using one process matched to the material. | Iron Pressed Plates go into shaft assemblies, housings, and brackets. Copper Pressed Plates can become electrical contacts and Copper Wire. |
| Rotary hardware | Use Pressed Plates, fasteners such as vanilla iron nuggets, and wooden parts to create Workshop Shaft Assemblies. Fit them into Shaft Segments and couplers after learning Rotary Drives. | A shared component serves tools, power distribution, and the Mechanical Dynamo. The first proof part can enter the factory immediately after commissioning. |
| Shape and salvage | Fit a reusable Die Set to the Mechanical Press and choose a batch of shaped stock. Recover matching Metal Offcuts in a Workshop Kiln. | Alternate profiles give brackets and fittings for new builds. Recovered stock replaces some new mining and has a capped return. |
| Concentrate and ceramics | A rotary Millstone grinds ore into Ore Concentrate and also handles bulk dyes and mineral additives. A Workshop Kiln fires clay-based ceramics and remelts approved scrap. | Concentrate feeds a vanilla smelting fallback or a later Ore Washer. Fired Ceramic Tile remains available through the vanilla brick route in Age II. |

Manual shaping spends one hammer use when the player takes the blank. The returned hammer shows its remaining condition in the grid using the vanilla durability bar. A separate preview of the tool's post-craft condition is proposed. An iron hammer can be rebuilt entirely from gathered materials. The material variant is visible in the recipe and name so that a player can distinguish an iron bracket from copper wiring stock.

## Mechanical power and practical automation

| Equipment | Operation | Limits and feedback |
| --- | --- | --- |
| Hand Crank | Turn a crank mounted on the input face of a press. | An interaction supplies bounded work. Stop and resume without losing progress. |
| Water Wheel | Place the wheel above flowing water with its copper hub facing the shaft line. | One work unit per eight ticks. Empty-hand use reports flow and the condition of the route or machine. |
| Shaft Segment and Shaft Coupler | Align straight shafts along the clicked face. A coupler turns a corner and can disengage with sneak-use and an empty hand. | A line carries work up to 16 connectors to one machine. Misalignment, disconnection or lost flow pauses the job. |
| Windmill and Flywheel · proposed | The Windmill would support dry sites. The Flywheel would absorb excess work and return it as demand changes. | Wind placement, split loads, redstone clutches and stored mechanical work belong to later slices. |
| Hoppers and Chute | Use vanilla hoppers for input and output. A gravity-fed Chute sends parts into a lower buffer or a loading point. | Slot rules separate valid inputs and outputs. A full buffer turns the line idle. Manual output access remains available. |

The first workshop works with as few as one crank and one press. After Rotary Drives, route a wheel to the existing press and use vanilla hoppers to feed blanks and take plates. The same shafts can serve later mechanical receivers such as the planned Age II Dynamo. [Energy](../systems/energy.md) · [Industry](../systems/industry.md) · [Logistics](../systems/logistics.md)

## Workshop research and unlocks

| Discovery | How the player learns it | Practical effect |
| --- | --- | --- |
| **Mechanical Working** | Submit copper and iron samples at the Research Bench. | Unlock the Mechanical Press, its initial recipes, and the shaft assembly recipe. |
| **Rotary Drives** | Select the discovery while carrying a Workshop Shaft Assembly after a press job delivers a plate. The bench keeps the proof intact. | Unlock the Shaft Segment, Shaft Coupler and Water Wheel recipes. The planned Age II Electrical Fundamentals provides a second route to the recipes. |
| Load Buffering | Run a shaft from a sustained source to a working station and inspect the connection at a coupler. | Unlock Flywheels, redstone-controlled clutches, and sensible pause behavior for a shared line. |
| Workshop Forming | Show a finished Pressed Plate and submit metal stock for the first dies. | Unlock the Die Set, shaped bracket recipes, and the Chute for vertical item transfer. Later fabrication recipes can accept the brackets. |
| Material Recovery | Examine Metal Offcuts from a forming batch or contribute ordinary ore to study the lower-yield route. | Unlock the Kiln's salvage recipe and the Millstone's concentrating recipes. A player specializing in a compact hand workshop can finish the required route without either machine. |
| Wind Power | Show a running shaft connection and supply cloth and wooden stock for the sail pattern. | Unlock a Windmill for dry or elevated bases. Wind competes with water on placement rather than supporting a separate equipment tier. |

## Factory example

A player starts with a furnace, a crafting table, and a Research Bench near the mine entrance. They shape copper and iron blanks together, crank out iron plates for the press attachments, then use a copper blank for a trial plate. They commission the Workshop and keep the assembly to build a drive for the Age II dynamo.

A riverside player can route an axle around a corner to the press and feed the shop from a chest above it. A second chest receives plates from the bottom hopper. The player can disconnect the line at the coupler or swap the shaft next to the press for the original crank during repairs. Future equipment extends that layout to dry sites and additional machines.

## P1 playthrough

In a fresh Minecraft 1.21.1 survival world on NeoForge 21.1.268, commands supplied a crafting table, sticks, and vanilla ingots. Crafting the hammer and taking one blank of each metal left 62 of 64 uses. Closing the table returned the tool to the inventory. Saving, quitting, and reopening the world preserved both blanks and the wear. Shift-clicking with 64 iron ingots then made 62 more iron blanks, broke the hammer, and left two ingots in the grid.

The server GameTest (`./gradlew runGameTestServer`) also exercises the crafting menu, including the final use and the return of a named hammer. Gathering and smelting the starting stock and two-player use on a dedicated server remain playtest targets.

## P2 survival test

1. Install the Exora JAR in the instance’s `mods` folder and launch Minecraft 1.21.1 on NeoForge 21.1.268 with Java 21. Create a fresh Survival world; no development pack or command is needed. With JEI installed, the press should appear in the crafting category and both plate jobs under **Mechanical Pressing**. On P3, first learn Mechanical Working using the walkthrough below.
2. Gather five cobblestone, two planks, three sticks, five iron ingots, and two copper ingots. Convert one iron ingot into nuggets. Craft the hammer, crank and press, then shape one iron blank and one copper blank with the hammer. Picking up iron reveals the hammer and crank recipes. Mechanical Working reveals the press in P3. [Crafting patterns and costs](../catalog/01-workshop.md#hand-pressing-p2)
3. Place the press. The copper socket faces you. Use the crank item on that face to mount it. Try the back first to check mounting. Use a stack of blanks on the press frame to load it. A hopper above can feed the same slot. The first accepted turn reserves one blank and identifies the operator.
4. Turn the crank twice. Stop, read the work count, save and quit to the title, then reopen the world. Two more turns should produce one matching plate. The handle turns a quarter revolution smoothly and the press sounds on each accepted stroke; the mount and axle stay still. Use the frame with an empty hand to take output. Sneak-use with an empty hand to recover any queued input. Mining the press with a pickaxe returns its contents and the reserved blank and detaches the crank.
5. Leave a copper plate in the output, then finish an iron blank. The press should report a blocked output. Extra turns should leave the same job waiting. Collect the copper, then collect exactly one iron plate. For a full-stack check, process 64 blanks of a single metal without collecting and process one more. A hopper below should release space for exactly the 65th plate. Reopen while blocked and repeat collection.
6. Repeat with a second player turning the crank after the first stroke. The original operator should stay with the job. This P2 slice awards no research or milestone. Iron plates are future shaft-assembly stock, and copper plates are future wiring stock.

### P2 playthrough results

On Minecraft 1.21.1 and NeoForge 21.1.268, a fresh single-player Survival world previously enabled the P2 test pack from the Data Packs screen. Commands supplied the machine items and blanks. The player placed the press, mounted the crank and loaded two copper blanks. Saving to title at 2/4 and reopening preserved the work count. Two further turns produced one copper plate and left one queued blank. With the output set to 64 copper plates by command, the next job stopped at 4/4. Repeated turns and collection yielded exactly 65 plates and left the machine empty. A separate iron job produced one iron plate.

After moving the recipes into base data, the six server GameTests assert that the press and both pressing recipe IDs load and cover P1 crafting, valid and invalid insertion, end-to-end collection, sided work and item ports, two operators on one job, hopper recovery, block-entity reload and dismantling. A fresh client launch, the JEI display, and two live clients on a dedicated server remain manual test targets.

## P3 survival walkthrough

1. Start with a crafting table, furnace and ordinary mining tools. For the shortest iron-plate route, gather eight cobblestone, six planks, four sticks, six iron ingots and three copper ingots. Convert one iron ingot into nuggets.
2. Craft the Workshop Hammer and shape one iron ingot into an Iron Metal Blank. Craft the Research Bench and Hand Crank. Use the bench to see Hand Tooling and the two sample requirements. Learning **Mechanical Working** spends one copper ingot and one iron ingot and reveals the press and shaft assembly recipes. [Crafting patterns](../catalog/01-workshop.md)
3. Craft and place the press, mount the crank on its copper socket and load the blank. Start the job yourself. Another player may supply the remaining strokes. Credit arrives when the plate fits in the output, even if you logged out. If you need to cancel, sneak-use the frame with an empty hand to unload queued blanks, then repeat as the starting operator to recover the reserved blank.
4. Collect the iron plate and craft it with a stick and an iron nugget. Carry the Workshop Shaft Assembly to any Research Bench and select **Commission Workshop**. The bench shows **Age II · Electrical** and the assembly stays in your inventory. Electrical machinery is a later slice.
5. Share an assembly with a second researcher. Their bench still asks them to start a job that delivers a plate. Repeat after a world restart or after rebuilding the bench to check each player's own record.

P2 worlds keep their worn hammers, press inventories and saved jobs. A previously crafted blank counts through the player's vanilla crafting statistics. Jobs already underway can finish with their original recipe and operator. Earn the first pressing record by starting a new researched job. Existing recipe-book discoveries, stockpiled plates and received components confer no research credit.

### P3 verification

The nine headless GameTests include the P1 crafting and P2 recovery checks, a P2-format job, owner-only cancellation, and commissioning from vanilla crafting ingredients. An automated Survival client also used the bench's research and commissioning buttons, saved at two of four strokes, reopened to finish the job, and reopened again after commissioning. Both the Age II record and the retained assembly survived. The client run supplied materials and equipment fixtures. Gathering everything from spawn remains a pacing playtest.

Two Survival clients also connected to a separate headless NeoForge test server and researched at the same bench. One started a job, the other finished it and collected the plate. Both submitted commissioning requests with an assembly. Only the starting operator reached Age II, and both players kept their assemblies. One client ran with JEI 19.64.0.455 and the other ran with Exora alone.

## Survival checks

### P4 survival walkthrough

1. Open a P3 world and bring your existing Workshop Shaft Assembly to the Research Bench. If you have delivered a plate through a job you started after Mechanical Working, select **Learn Rotary Drives**. The bench leaves your assembly and commissioning record intact. Commissioning and Rotary Drives are separate choices.
2. Use the original Hand Crank for a few iron plates. Craft a Water Wheel, Shaft Segments and a Shaft Coupler. Keep a Workshop Shaft Assembly for enabling rotary feed. [Recipes and placement rules](../catalog/01-workshop.md#rotary-drives-p4)
3. Give water room to flow under the wheel. A water source next to an open channel with a solid floor makes a flowing block. Put the wheel directly above that flowing block with its copper hub facing the shaft. Route the line to the copper face of the press. Empty-hand use on the wheel reports flow, routing and press status.
4. Use the spare assembly on an exposed face of the press to enable rotary feed. Supply multiple copper or iron blanks by hand or through a hopper above. Take plates by hand or with a hopper below. Another player with Mechanical Working can turn the shared setting off and back on. The authorizing player owns new automatic jobs, and each active job keeps its original operator.
5. During a run, sneak-use the coupler with an empty hand to disengage it or remove a shaft. Check that the press retains its work, then reconnect it and watch the batch continue. Block or restore the water below the wheel to check the same recovery. Use the assembly on the press again to disable automatic feed. Swap the nearest connector back to a crank for hand work.

The P4 GameTests cover version-one P3 progression data, P3 crank jobs, two player identities, routing limits and unloaded boundaries, a press block-entity reload, flow and coupling interruptions, backpressure and exactly-once output. The NeoForge client loaded a scratch Survival world with progression written by the P3 build. A complete live Survival run and a two-client dedicated-server session remain playtest targets.

### Continued and proposed checks

- Start in standard survival using vanilla wood, stone, copper ore, iron ore, vanilla smelting fuel, and normal tools. Finish the required route without a custom ore, continuous source, advancement command, development data pack, or decorative structure.
- Verify that research consumes samples once and that the press explains a missing unlock. Try to commission with a traded assembly and no pressing result, then confirm the legitimate owner can commission with the same assembly after operating the machine.
- Fill the output, reopen the machine, unload its chunk during work, and reload the world. Verify that progress, accepted inputs, outputs, research, and milestone records survive without extra awards or changed job ownership.
- Run the same sequence on a dedicated server with two players sharing a bench and press. Credit the operator who starts the valid work order. Allow a stalled job to be cancelled safely under permission rules and return any uncommitted input once.
- When their slices are available, learn Wind Power, Load Buffering, Workshop Forming, and Material Recovery in survival. Exercise a Windmill, buffered branch, and the press, Chute, Kiln, and Millstone on a working line. Repeat research access after opening Age II.
- Exercise recovery with a harvestable press, rebuildable crank, and replaceable bench. Earned evidence persists when a workshop is moved. Restore equipment from the same starter ingredients before retrying a failed run.

Workshop Commissioned opens the planned [Electrical Fundamentals](02-electrical.md). The next slice pairs an existing crank or routed drive with a Mechanical Dynamo so the Workshop's copper plates and shaft assemblies can help bootstrap the first grid. [Development roadmap](../ROADMAP.md)
