# Machine interaction standard

Give each machine a clear operating face, visible port roles and a recovery path. Match control depth to the job. A tool or simple actuator can use direct interaction and an action-bar reading. A machine with several slots or a durable job should expose its actual inventory and progress in a menu.

| Concern | Standard | Workshop example |
| --- | --- | --- |
| Input and output | Give fuel, components and byproducts distinct slots when the recipe uses them. Filter input before inserting, and keep output extraction-only. | Press menu has one queued stack and one result stack. The first crank stroke reserves one blank. |
| Status and motion | Show missing stock, supply and output space where they matter. Pair indicators with readable text. Animate only meaningful work and show representative inserted material where geometry permits. | A turning crank advances one stroke. The ram moves and the press shows representative stock on its die. |
| Direct controls | Use vanilla interaction conventions. Keep the main action discoverable and document shortcuts. Expose comparator or redstone controls when they have a useful local role. | Empty-hand use opens the press. A held blank loads it directly. Neighboring power pauses new strokes. A comparator reports output fill. |
| Recovery | State what cancellation returns. Persist reserved inputs and work. Commit complete outputs once. Dismantling returns recoverable stock. | Only the person who starts the job can cancel its reservation. A second operator can still turn the crank or take committed output. |
| Automation | Route through configured faces. Simulated moves leave real state intact. Keep input and output rules the same for menus and automation. | A hopper above feeds pressing inputs. A hopper below extracts only finished product. |
| Networking and persistence | The server owns recipe, inventory, progress and access. Send bounded menu values, representative render state and animation events. Check that the same block and menu still exist before applying a button action. | Press uses vanilla menu sync, a displayed item snapshot and a block event per accepted stroke. |
| Discoverability | Use the guide for setup and troubleshooting. Put exact recipe inputs, byproducts and operating cost in data and JEI. | Both standard pressing recipes appear under Mechanical Pressing. The progress indicator opens that viewer when JEI is installed. |

The Electrical service bench previews one worn Engineer’s piece, a Contact Strip and an Iron Pressed Plate. Its existing progress bar links to the JEI assembly category. The Dock’s gauge follows the inserted item’s effective capacity. Its lower hopper releases fully charged stock at that capacity.

Workshop and Electrical panels use shared recessed gauges, grouped quantities with units, and a text state paired with an indicator lamp. The slot rim and tooltip identify input, fuel, fitting, service, output and byproduct trays. The Ports tooltip describes the connections relative to the machine’s front. A working rate, last batch, or transfer window is shown separately from a capacity or limit. The Pump reports intake and outlet batches separately, the Boiler reports generation and pipe delivery, and the Engine shows electricity delivered to the coupled Dynamo’s reserve.

Give later interfaces their own palette, materials, casing silhouettes and panel styling while keeping shared units and status text. Mechanized uses green enamel, slate, ivory and amber, with numbered ports and a compact route view. Apply the same level marking and readable status vocabulary to electrical storage. [Visual language](visual-language.md) · [Storage levels](energy-storage.md)

For future machines, cover a normal job, wrong input, empty supply, blocked output, cancellation, extraction, reload, and two players using one machine. Test action feedback in a real client, especially when a menu changes during a shared job.
