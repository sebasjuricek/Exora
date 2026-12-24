# Robotics

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

**Status: Proposed.** [Age III Phase D](../ages/03-mechanized.md#d--factory-networks-and-robotics) adds a Workcell Arm and one Utility Robot platform. The arm acts on reachable machine ports. The mobile frame takes an Expedition Module or Farm Module at a Robot Dock. These builds feed the same physical buffers and digital factory network. Their parts reuse the steel, actuators, controls, polymer housings and electrical supply already used to build conventional machinery.

## Workcell and farm

| Build | Setup | Operating loop |
| --- | --- | --- |
| Workcell Arm | Attach the powered arm to a fixture near two inventories. Select a pickup face, a drop-off face and an optional item filter. Preview actual reach. | Pick a supported stack, visibly swing it to the receiving face and deposit once. Wait or return it to the source when the receiving face is blocked. Its head and parked arm make the route legible. Use it around corners, across a small height change, or where a machine face is awkward for a belt. |
| Utility Robot with Farm Module | Fit the module at a Robot Dock, mark a small loaded plot, and supply seeds or supported planting stock. Leave output space at the dock. | Plant eligible seeds on valid soil, collect mature supported crops, and reserve a seed for replanting where appropriate. Vanilla crop growth and irrigation still matter. Arm and robot can feed a local buffer or a connected Import Interface. |
| Utility Robot with Expedition Module | Fit an extraction module and a Level II reserve, place a Robot Dock with room to return, and scan a compatible region. Choose a locally available material profile and set Repeat if desired. | Pay power before departure, play a short launch animation and run one abstract expedition. The robot returns a bounded randomized material batch at the dock. It recharges between trips. |

The common Utility Robot has a frame, motor, controller, pack slot and interchangeable working module. It has a detachable module for one current job, a charge meter, and a visible fault reason. Most pauses should be for energy, stock or output, and routine operation has no random breakdowns. High-use upgrades may add serviceable modules where replacement changes a useful performance tradeoff. A station can import or export with normal ports, so this never requires building separate electronic inventory management for a robot.

Farm work happens on the actual loaded plot and consumes real planting stock. Default actions use an allow-list of crop definitions and permitted plot bounds, with no access to unrelated plants, trees, building blocks or inventories. Pause for unloaded plot cells, immature plants, full output or missing seeds. Give the robot a small approach path and a bounded local search; park visibly when that approach fails. Recheck permission and maturity at the actual action. On a successful harvest, consume one existing crop state and commit the seeded replacement or harvest result once. Keep enough capacity up front for both products and replant stock. A farm mode never generates crops in the background.

## Resource expeditions

The [Geological Scanner and regional resource system](resources.md) supply a small list of available profile names for the local dock. Geology can weight iron, copper or compatible bauxite stock, and provide fallback stone or common ore in weak regions. Profiles describe a plausible output pool with minimum and maximum yields. The player chooses a profile at the dock without configuring a route or targeting ore blocks. Crude Oil uses the Pumpjack line. Uranium remains outside Age III expedition loot. The first scanner, dock and steel line can all be built using ordinary mining and existing power.

An expedition is a paid recipe-like job, with a departure and return animation near the dock. While away the robot exists as a durable job state. No robot entity routes underground, changes terrain, or loads another chunk. Regional reserves persist; balance repeated work with FE, time, specialized modules for later regions where appropriate, output space and server throughput limits rather than depleted geology.

| Checkpoint | Authoritative change |
| --- | --- |
| Ready | Resolve dock and robot identity, module, owner use, profile, configured return berth and loaded output buffer. Preview a power cost, duration, possible yields, and the largest output the job may return. Leave one accessible temporary result buffer per dock, sized for the bounded output. |
| Departed | Consume the whole declared FE cost from the dock/robot reserve and any explicitly required expedition stock. Reserve the output buffer for that job. Persist one job ID, a fixed region/profile revision, recorded deterministic result or seed and snapshotted result inputs, paid amount and due time. A completed seed or generated stack list is fixed by the time the operation becomes paid. |
| Away | Advance against monotonically tracked server running time, independent of day/night. A paid trip may finish while its site is unloaded; server downtime grants no fresh time and no fresh trip can depart without the site powered and loaded. Limit outstanding work per dock, player, region and server, and never scan chunks to advance due jobs. |
| Returned | Settle the paid trip once into its dock-owned result record, using the original snapshot even after a data reload. A loaded dock materializes or exposes the result through its sided output. Output congestion or dormancy retains a single pending result until it can be delivered. The dock can recharge and request the next eligible trip only after settlement. |
| Cancelled or missing dock | A recalled unit returns through the same job record without rolling a second result. Mark the old operation cancelled; charge that was committed to departure stays spent. Dismantle only at a resolved checkpoint or move the settled contents to a single sealed recovery record. An absent dock cannot spawn a replacement robot or credit the same output twice. |

Use a durable ordered due queue and cap processing to a small per-tick budget. A minimal first implementation can reconcile paid due jobs when their docks next load, using the same running-time definition and durable output, and can defer unloaded settlement dispatch until real need. Both paths allow a player to travel to another planet and come back to the one trip they paid for. **Repeat** is a convenience for loaded, powered work. The station should show the next completion or pause reason and how many trips are pending, without promises of continuous away-site production.

Initial playtest sketch: one basic expedition takes about 60–120 loaded-server seconds and a moderate chunk of a Level II reserve. It produces a modest batch of heavy industrial stock with small variation; hand mining should remain faster for an urgent stack, while a connected dock reliably tops up a steel or wire line over time. Use ordinary fuel and measured FE to test that the dock's yield is useful while running a lathe, refinery and terminal. Share physics-free expedition data with later specialty modules instead of inventing a new miner platform for each age.

## Later roles and reuse

| First age | Capability | Dependency and reason |
| --- | --- | --- |
| IV · Aerospace | Survey Drone and flight dock | Lightweight Flight Frame, sensors and flight reserve add bounded overhead survey, terrain or hazard reporting and short loaded paths. Return to the same dock with recorded observations. |
| V · Atomic | Protected inspection attachment | Insulated sampler and exposure detector return a real reading from an approved loaded site. A specialized extraction profile is optional only with suitable later fittings and a defined material need. |
| VI · Fusion | Precision grippers and expedition fittings | Replace a workcell head for accurate handling or fit a more focused extraction profile. Read physical fixtures and fed stock for bounded fabrication. Existing farms and arms remain useful. |
| VII · Orbital and Planetary | Environment-rated expedition and orbital service attachments | A surface dock works an identified local reserve; a tethered attachment inspects an authorized station fixture. Output is determined by the actual destination's profiles and local power. |
| VIII · Cosmic Engineering | Planner-controlled prototype placement | A compatible mechanism may place approved components from a supplied blueprint, with explicit scope and one stored receipt for each committed operation. Nexus-scale factory control shares queues and budgets. |

## Validation targets

Open one networked factory that accepts farm crops and expedition stock at its own import faces. Check arm filters, a denied pickup, no output room, a seed shortage, and unloading halfway through plot work. Check unloaded dock time, server stop and restart, geology or loot-table reload after payment, multiple docks over one region, serialization at each departure or return checkpoint, dock dismantling during a paid trip, and replay at output commit. Confirm one FE charge, one original robot and one result per completed job. [Digital storage](digital-storage.md) · [Logistics](logistics.md) · [Aerospace](aerospace.md)
