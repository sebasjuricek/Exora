# Machine interaction standard

Give each machine a clear operating face, visible port roles and a recovery path. Match control depth to the job. A tool or simple actuator can use direct interaction and an action-bar reading. A machine with several slots or a durable job should expose its actual inventory and progress in a menu.

| Concern | Standard | Workshop example |
| --- | --- | --- |
| Input and output | Give fuel, components and byproducts distinct slots when the recipe uses them. Filter input before inserting, and keep output extraction-only. | Press menu has one queued stack, one fitting slot and one result stack. The first crank stroke reserves one blank. |
| Status and motion | Show missing stock, supply and output space where they matter. Pair indicators with readable text. Animate only meaningful work and show representative inserted material where geometry permits. | A turning crank advances one stroke. The ram moves and the press shows representative stock on its die. |
| Direct controls | Use vanilla interaction conventions. Keep the main action discoverable and document shortcuts. Expose comparator or redstone controls when they have a useful local role. | Empty-hand use opens the press. A held blank loads it directly. Neighboring power pauses new strokes. A comparator reports output fill. |
| Recovery | State what cancellation returns. Persist reserved inputs and work. Commit complete outputs once. Dismantling returns recoverable stock. | Only the person who starts the job can cancel its reservation. A second operator can still turn the crank or take committed output. |
| Automation | Route through configured faces. Simulated moves leave real state intact. Keep input and output rules the same for menus and automation. | A hopper above feeds pressing inputs. A hopper below extracts only finished product. |
| Networking and persistence | The server owns recipe, inventory, progress and access. Send bounded menu values, representative render state and animation events. Check that the same block and menu still exist before applying a button action. | Press uses vanilla menu sync, a displayed item snapshot and a block event per accepted stroke. |
| Discoverability | Use the guide for setup and troubleshooting. Put exact recipe inputs, byproducts and operating cost in data and JEI. | Both standard pressing recipes appear under Mechanical Pressing. The progress indicator opens that viewer when JEI is installed. |

## Electrical repeat production

The Coal Generator separates fuel and ash. Its top item face accepts fuel, its bottom face extracts ash, and the rear ceramic terminal exports FE. Redstone pauses the burn, as does a reserve with room for fewer than 24 FE. The remaining burn and pending ash survive a reload. A full ash slot holds the next burn until the ash is removed. A comparator reports reserve fill.

Electric Furnace, Wire Mill and Electronics Workbench use the same face contract: FE only at the rear, item insertion only from the top, and extraction only from the bottom. Their menus expose the same inventory slots as those ports, and the output slot stays extraction-only for players. Output is committed once. A full output blocks job start and stops accepting work energy; clearing it resumes without consuming another input. Breaking the machine returns committed output and the inputs reserved by an active job.

The Electronics Workbench has four component trays. Matching counts the occupied trays and requires one occupied tray per recipe ingredient; extra occupied trays produce no match. A selector cycles the recipes that match the current trays. The panel shows stored FE, progress, selected recipe and a status that distinguishes empty input, invalid tray contents, missing power, paused redstone, full output and a circuit over its conductor limit.

An inline Power Meter is a cable, not a machine inventory. It reports the last accepted transfer, a short rolling average, the supplying direction and comparator output. It has no buffer to duplicate across a cable split. Reinforced Cable and Local Cable can meet in one segment; the segment remains limited by its available per-block budget and reports when the loaded circuit exceeds 256 conductors.

For future machines, cover a normal job, wrong input, empty supply, blocked output, cancellation, extraction, reload, and two players using one machine. Test action feedback in a real client, especially when a menu changes during a shared job.
