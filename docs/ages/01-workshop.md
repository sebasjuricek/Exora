# Age I · Workshop

**Status** — P1 manual crafting is implemented. The Hand Crank and Mechanical Press come next. The planned hand-powered route continues through Workshop Commissioned. The age also includes rotary power, buffering, forming, bulk processing, and material recovery through standard Research Bench discoveries.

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
| Hand Crank | A player turns a crank mounted on the input face of a press. The assembled world later also supports local shaft-driven work. | An interaction supplies bounded work. The player can stop and resume without losing progress. A redstone signal alone cannot generate work. |
| Water Wheel and Windmill | The Water Wheel checks nearby usable flow. The Windmill checks clearance around its sails and sky exposure. Both drive a Shaft Segment. | The output is governed to a workshop-scale budget. The placement preview shows useful flow or blocked sail clearance. A dry or blocked rotor pauses its loads. |
| Shaft Segment and Shaft Coupler | Carry work along connected faces. A coupler turns a corner or disengages a branch, with redstone control from Load Buffering. | Rotation and load can be seen at the coupler. A split shares available work. A stalled or over-subscribed branch slows down without destroying the line. |
| Flywheel | Absorbs excess work through a shaft and returns it when work falls below demand. | Holds a short reserve. A raised flag indicates that a station is charged even when the source has stopped. |
| Hoppers and Chute | Use vanilla hoppers for input and output. A gravity-fed Chute sends parts into a lower buffer or a loading point. | Slot rules separate valid inputs and outputs. A full buffer turns the line idle. Manual output access remains available. |

The first workshop works with as few as one crank and one press. After Rotary Drives, a player can route one source to a press and Millstone. A coupler lets the player dedicate output to the station in use. Hoppers or chutes reduce the handling of repeated batches. Later electrical motors can reuse this shaft line and its machines. [Energy](../systems/energy.md) · [Industry](../systems/industry.md) · [Logistics](../systems/logistics.md)

## Workshop research and unlocks

| Discovery | How the player learns it | Practical effect |
| --- | --- | --- |
| **Mechanical Working** | Submit copper and iron samples at the Research Bench. | Unlock the Mechanical Press, its initial recipes, and the shaft assembly recipe. |
| Rotary Drives | Show a Workshop Shaft Assembly and recorded pressing work. | Unlock Shaft Segments, couplers, a Water Wheel, and the mounting rules for continuous power. Age II Electrical Fundamentals also makes that basic line available. |
| Load Buffering | Run a shaft from a sustained source to a working station and inspect the connection at a coupler. | Unlock Flywheels, redstone-controlled clutches, and sensible pause behavior for a shared line. |
| Workshop Forming | Show a finished Pressed Plate and submit metal stock for the first dies. | Unlock the Die Set, shaped bracket recipes, and the Chute for vertical item transfer. Later fabrication recipes can accept the brackets. |
| Material Recovery | Examine Metal Offcuts from a forming batch or contribute ordinary ore to study the lower-yield route. | Unlock the Kiln's salvage recipe and the Millstone's concentrating recipes. A player specializing in a compact hand workshop can finish the required route without either machine. |
| Wind Power | Show a running shaft connection and supply cloth and wooden stock for the sail pattern. | Unlock a Windmill for dry or elevated bases. Wind competes with water on placement rather than supporting a separate equipment tier. |

## Factory example

A player starts with a furnace, a crafting table, and a Research Bench near the mine entrance. They shape copper and iron blanks together, crank out iron plates for the press attachments, then use a copper blank for a trial plate. They commission the Workshop and keep the assembly to build a drive for the Age II dynamo.

A riverside player can instead fit an axle under a floor, put a clutch beside the press, and direct spare work to a Millstone. One chest takes feedstock from the mine and a second receives plates or concentrate. The crank stays in a side room to make emergency parts when the water line is being rebuilt. The same design works at a cliff base with a Windmill on the roof.

## P1 playthrough

In a fresh Minecraft 1.21.1 survival world on NeoForge 21.1.268, commands supplied a crafting table, sticks, and vanilla ingots. Crafting the hammer and taking one blank of each metal left 62 of 64 uses. Closing the table returned the tool to the inventory. Saving, quitting, and reopening the world preserved both blanks and the wear. Shift-clicking with 64 iron ingots then made 62 more iron blanks, broke the hammer, and left two ingots in the grid.

The server GameTest (`./gradlew runGameTestServer`) also exercises the crafting menu, including the final use and the return of a named hammer. Gathering and smelting the starting stock and two-player use on a dedicated server remain playtest targets.

## Survival checks

- Start in standard survival using vanilla wood, stone, copper ore, iron ore, vanilla smelting fuel, and normal tools. Finish the required route without a custom ore, continuous source, advancement command, or decorative structure.
- Verify that research consumes samples once and that the press explains a missing unlock. Try to commission with a traded assembly and no pressing result, then confirm the legitimate owner can commission with the same assembly after operating the machine.
- Fill the output, reopen the machine, unload its chunk during work, and reload the world. Verify that progress, accepted inputs, outputs, research, and milestone records survive without extra awards or changed job ownership.
- Run the same sequence on a dedicated server with two players sharing a bench and press. Credit the operator who starts the valid work order. Allow a stalled job to be cancelled safely under permission rules and return any uncommitted input once.
- Learn Rotary Drives, Wind Power, Load Buffering, Workshop Forming, and Material Recovery in survival. Verify the Water Wheel and Windmill can each drive a load, the buffer and clutch handle changing demand, and the press, Chute, Kiln, and Millstone form a working production line. Repeat research access after opening Age II.
- Exercise recovery with a harvestable press, rebuildable crank, and replaceable bench. Earned evidence persists when a workshop is moved. Restore equipment from the same starter ingredients before retrying a failed run.

Workshop Commissioned leads directly to [Electrical Fundamentals](02-electrical.md). The [development roadmap](../ROADMAP.md) keeps the hand-powered slice ahead of shaft networks, recovery, and sustained sources.
