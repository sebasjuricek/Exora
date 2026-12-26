# Robotics

**Planned** · [Shared subsystem](MECHANIZED.md#phase-boundaries) · [Field fittings](FIELD_SYSTEMS.md) · [Delivery](ROADMAP.md#shared-robotics). Build one field chassis with interchangeable fittings, a dock and a Level I pack from [dry shop parts](MECHANIZED.md#first-builds). Consider a stationary arm only where two facing machines need a fast local handoff. A belt should win at continuous flow. A robot earns its space by crossing an irregular yard, changing destination or acting on the world.

## Teach by doing

Place a dock beside a supply crate. Fit the farm tool, tap two corners of a plot and touch the output chest. The preview walks the boundary, marks reachable mature plants, reserves seed and shows one sample trip including the charge to get home. Press **Run once**. After its return choose **Repeat while room remains**. A second player should be able to inspect the dock and understand the job without reading a script.

All fittings use **Task · Area or stops · Supplies · Run when · Return**. Default to one trip, dock inventory, nearest valid work and automatic return. Teach stops by touching enabled faces in order, undo the last stop, reverse a route or save the template without copying owner rights. Optional conditions are a stock threshold with hysteresis, redstone enable, sufficient charge and a work window. Show the first false condition. Manual controls are pause after the current safe action, return, unload and clear assignment.

| Role | Setup and work | Stop or recovery |
| --- | --- | --- |
| Courier | Fit a cargo tray, mark an ordered loop of bins and sample the item. Move up to the request, respecting minimums. Deliver a kit by a back route around an existing shop. | Recheck the receiving face. A closed gate or full tray keeps cargo aboard. Wait, take the approved alternate stop or return to dock. Never drop a package into the world by default. |
| Farm tender | Fit a hoe, mark a rectangle and reserve seed. Visit mature allow-listed crops only. Check soil, maturity, expected loot bounds and replant ability before acting. | If output, planting stock or rights are missing, skip and mark that cell. Handle normal drops once. On a denied replant, keep the seed, flag the empty plot and never replay the harvest. No background growth. |
| Prospector | Fit a scanner and sampling tool. Select a local common mineral profile and review its possible yields, cost, duration and largest return. Pay for one abstract mining trip. | No tunnels, chunk tickets, oil extraction or future-age loot. Block repeat until output clears. Keep vanilla mining and manual Bauxite sampling viable. |
| Builder | Fit a setter, confirm a pinned plan, layer bounds and material bin. Carry a small load and follow the [ordinary placement sequence](CONSTRUCTION.md). | Skip existing correct work, refuse demolition and stop on a disputed cell. Return unused blocks and unused charge. No arbitrary structure copying or chunk loading. |
| Fixed arm | Bind two neighboring faces and optionally a filter. Transfer one timed load on a machine-ready signal. | A blocked hand remains one real inventory. Defer this role if side-by-side testing shows a clip already does the job just as well. |

## Dock and travel

A dock owns one serialized chassis identity, fitting, operator, task revision, pack, bounded cargo, cursor, current action and any ticket receipt. The visible local robot represents that identity. Never save a second usable inventory on the visual entity. Trial four cargo slots, a 16 × 16 plot, eight stops, a 32-block home radius and one active job per dock. Authorize all source, destination and affected cells at execution. A template cannot target another dimension.

**Ready → collect → travel → work → return → unload → charge.** Trial a 4,000 FE usable reserve, 2 FE per traversed block, 20 FE per pickup or delivery, and the setter tariff for a placed cell. Do not double-charge the setter and the robot for the same placement. Reserve a traversable way home plus a detour margin before leaving. A 12-block one-way courier with one pickup and one drop needs 88 FE before margin. Trial a 25% margin, so a 110 FE reserve can depart. Debit actual travel and actions. Undelivered cargo is never counted as free stock. Recharge through bounded FE input or exchange a compatible pack at rest. No routine repair clicks.

Use loaded waypoints and a bounded local path search with a saved cursor. Trial 128 expansions per attempt within a rotating per-level budget. Replan on obstruction, then park after three failures and mark the last safe position. Stop before an unloaded or forbidden step. If the return path fails, show **Bring pack** or **Clear path**. Allow authorized recovery at the stranded position into a single sealed chassis after retiring its old representation. Never teleport cargo via the recall button. On dock loss, keep custody with the recovery record and resolve the old ID before a new pairing.

## The one off-screen exception

At departure the loaded dock admits one bounded profile job through Worlds. Limit initial trips to local iron, copper and common stone. Share a regional dispatch allowance between docks. Manual samples remain independent. Avoid making a unique material renewable by accident through data packs.

- Check permission, profile, loaded dock, empty return berth and full payment. Freeze the result or its deterministic inputs, due tick, cost and profile version with a unique trip ID. Store the paid trip and chassis custody together. The traveling chassis cannot also be picked up.
- Measure elapsed **server running ticks**. A paid trip can become due while its chunk is absent. Server downtime and setting the time of day grant no work. Compare the due value when loaded again. No global trip scan, simulated travel or automatic departure while unloaded.
- Materialize the fixed result once into the reserved berth. A full or missing dock holds a single recoverable return. Cancellation after departure stops repeat and keeps the paid trip's original outcome. Removing a dock never rerolls or duplicates rewards. Reconcile same-ID receipts on restart.
- Compare yield per active minute, FE and micromanagement with manual mining and ordinary ore doubling. Tune common supply for tending a small workshop. Keep targeted exploration faster for a specific scarce material.

**Demonstrate** a power loss midway through a delivery, two tenders targeting one crop, a newly protected cell, a blocked return path, partial manual construction, a duplicated trip message, a full berth on reload and a removed dock. Every case must show where the chassis, charge, goods and next legal action are. Run a dock without a desk and then with a desk observing the same job.

## Later roles and reuse

| First age | Capability | Dependency and reason |
| --- | --- | --- |
| IV · Aerospace | Survey Drone and flight dock | Lightweight Flight Frame, sensors and flight reserve add bounded overhead survey, terrain or hazard reporting and short loaded paths. Return to the same dock with recorded observations. |
| V · Atomic | Protected inspection attachment | Insulated sampler and exposure detector return a real reading from an approved loaded site. A specialized extraction profile is optional only with suitable later fittings and a defined material need. |
| VI · Fusion | Precision grippers and expedition fittings | Replace a workcell head for accurate handling or fit a more focused extraction profile. Read physical fixtures and fed stock for bounded fabrication. Existing farms and arms remain useful. |
| VII · Orbital and Planetary | Environment-rated expedition and orbital service attachments | A surface dock works an identified local reserve. A tethered attachment inspects an authorized station fixture. Output is determined by the actual destination's profiles and local power. |
| VIII · Cosmic Engineering | Planner-controlled prototype placement | A compatible mechanism may place approved components from a supplied blueprint, with explicit scope and one stored receipt for each committed operation. Nexus-scale factory control shares queues and budgets. |

## Shared manufacturing and commands

Use a hand-fed A4 bench before petroleum. Trial one ground chassis from frame, drivetrain, actuator and control at 4,800 FE, one dock from frame, relay, contact and motor at 3,840 FE. The 4,000 FE dispatch example is an operating allowance within the ordinary Level I pack. Reserve capacity and actual charge separately. A cargo chassis is the ground body with a removable crate. A scout cradle replaces the tray with a coil and two rods. Fit one tool at rest for 960 FE. The ordinary dock is sufficient for every civilian route.

| First available | Fit and first useful instruction | Boundary |
| --- | --- | --- |
| A4 | Crate for courier, hoe for farm, Field Meter for inspection. Read a jam or deliver two rods. | No desk required. A visual work order carries no credentials. |
| A4 plus survey or setter | Scanner for paid common prospecting or powered setter for construction. | Defer builder assignment until the setter contract exists. Keep manual placement and samples free of dock requirements. |
| C2–C5 | Gauge for a pump. Add the C5 lubricant kit for service. Visit, compare reading with threshold, deliver approved spare. | Report only on unsupported ports. No extraction grant, autonomous restart or fluid transfer by observation. |
| D4 | Service tray from cargo crate and relay. Bring a charged pack to a stopped bay, return the spent pack after confirmed exchange. | No driver seat, key or automatic vehicle recovery. |
| E5 | [Patrol fitting](FIELD_SYSTEMS.md#iii-e5--reconnaissance--military-robotics) and separate field grant. | Revocation drops the feed and returns the robot without revealing retained private data. |

A task identifies chassis generation, dock, role, module, operator, bounded stops, cargo predicate and assignment revision. Commands compare revision, loaded range and active lease. Priority is emergency stop, safe recall, valid manual pilot, then route. Never accept both pilot and autonomous steps in one tick. A remote dashboard may request a run with the same worker rights. Render last acknowledged motion only. A lost pilot stops before route resumption.

Reserve the next destination and return charge before collecting. Save the accepted count and next step after each move. At obstruction avoid breaking blocks. At unload suspend local progress. If a dock disappears, freeze its last recoverable task under that identity before replacing the representation. Trial a relay handoff from an A5 crate to a D4 bay interrupted by an E1 gate. A newly assigned civilian dock must complete the same delivery via an open route with E absent.
