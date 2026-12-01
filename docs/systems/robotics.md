# Robotics

**Status** — Proposed. Robots let players extend automation to equipment their existing belts, pipes, and routes cannot conveniently reach. First campaign factories use ordinary machines, conveyors, and human servicing.

## Deployment by capability

| Device or specialization | First opportunity and requirements | Player task |
| --- | --- | --- |
| Workcell Arm and Dock Pedestal | Mechanized Workcell Handling, manufactured motion parts, controller access, and compatible local energy | Move items between marked inventories within a workcell. Demonstrate a pickup and a deposit before enabling repeat jobs. |
| Survey Drone, Drone Dock, and Flight Console | Aerospace Remote Survey, lightweight panels, sensor/control parts, charge, and a dock | Mark a bounded survey route, charge and queue a sortie, view a result, and recover the unit. |
| Cargo Pod and delivery work | Aerospace and beyond, suitable mount, reserve charge, storage endpoints, and rights | Trade survey sensor capability for a defined cargo capacity. Schedule short deliveries between loaded stations. |
| Extraction or builder module | Surface Operations in Age VII or Gravity and Construction in Age VIII, compatible tool head, attachment, job authorization, and explicit zone | Harvest or place only in marked sites with declared limits and manifests. Use local buffers and material accounting. |
| Service module and fleet logistics | Fusion Adaptive Robotics and later fleet logistics, with compatible diagnostics and supplies | Deliver spares and perform documented allowed service tasks. Group units by work area and schedule jobs at loaded facilities. |

## Assembly, setup, and controls

Start with a reusable Linear Actuator and a registered job mount. A workcell uses a stationary mechanism and predictable reach. The Dock Pedestal supplies the fixed unit with power and a service point, and a controller can submit orders. A Survey Drone uses lightweight structure, a flight control assembly, power storage, and sensor or cargo equipment from Aerospace fabrication. Fit it to a dedicated dock with a visible charge connection. A player can access its physical inventory or service interface in the normal authorized area.

A station setup exposes an area, valid pickup or target, return point, per-job maximum, and a short test mode that displays the planned action. Select a job and a completion or stop condition. A power indicator distinguishes full charge, available work allowance, recharge reserve, and disabled docking. A maintenance menu shows serviceable modules and expected inputs when wear is part of an unlocked design. Service extends availability or recovers degraded performance through accessible parts. Deferred maintenance should trigger an understandable controlled stop.

### Life of a job

1. The player or Industrial Controller selects a mission, owner, area, permissions, and source/target. The scheduler checks availability, battery and return budget, route limit, destination, and any required inventory.
2. The source or target service creates a reservation with a unique ID. Mining or placing additionally checks the allowed area, available tools, input manifest, and ownership. An authorized request can wait in a queue before the payload is taken.
3. A workcell runs a bounded reach action. A drone flies a known route between valid waypoints. A unit's local behavior shows waiting, navigating, working, returning, charging, or service needed. Limit retries and give the player a reason on congestion or lost connectivity.
4. Perform one commit with the owning inventory or world service, using a persistent job identity. If a destination becomes unavailable after pickup, keep the committed cargo on the unit and use the configured return point or ask for recovery. Unload safely and release reservations on completion or confirmed cancellation.
5. Record a job result and the service state. Autonomy level, number of simultaneous jobs, and range can grow with the infrastructure. Any certified result must come from its underlying action, using the advancement rules for that job.

## Reusing infrastructure and coping with failure

A player can run the Workcell Arm across a line of differently oriented machine faces where a belt cannot fit. A belt remains useful on a long predictable run. Fit a Survey Drone for resource scouting, then move its charge and parts supply to a cargo dock. Later service machines use the same materials line for spares. Dispatch remains explicit and bounded. An early drone report is reusable for mapping and localization. Required flight certification uses the age's dedicated flight process.

On a route interruption, low operating reserve, lost ownership, or invalid instructions, return if possible or park in a recoverable state. Save cargo, charge state, operator, and job phase. If a batch cannot resume until the destination loads, stop further dispatch and keep the appropriate reservation or fall back to a safe depot. Route planning uses bounded loaded areas, station graphs, and physical waypoints. Limit pathfinding/jobs per site and prioritize units already in motion. Server configuration can cap active units to match a world's performance needs.

## Validation targets

Test assignment, normal completion, insufficient charge, missing/replaced module, unreachable dock, workcell saturation, repeated completion, cancellation before and after pickup, and player logout. Reload a carrying drone and confirm it has exactly the committed cargo. Use two players in a shared station and verify placement, movement, and inventory access for their roles. Verify that paused or unloaded units neither transfer items nor complete their work by replay. [Logistics](logistics.md) · [Computing](computing.md) · [Aerospace](aerospace.md)

## Autonomous worksites

The first Mechanized mining robot requires a legal marked claim, a replaceable head, a dock and an output buffer. The haulage robot reserves stock and a receiving slot before dispatch. A dock charges a returning robot and services a low-wear threshold with stocked parts. A blocked path holds position or uses a reachable depot. Normal operation needs a configured route and reserves, with wear serviced in batches. An empty claim, capped stock or an unloaded path pauses jobs.

A work order lists area, permitted actions and an owner. A committed harvest must match an actual removal and checked output. A placement requires the exact reserved block. Disallow inventories, valuable player structures and unsupported block entities by default. Fusion scales these shared operations through capped chunk layers and blueprint phases. Jobs retain one cursor and repeat safely after interruption. [Fusion worksites](../ages/06-fusion.md#applied-fabrication)

## Service and specialist jobs

A common dock and charge interface serves miners, haulers and service rovers. Their tool slots govern the allowed work order. Fit air frames for survey and inspection, or tethered space frames for station work. Distinguish a charged spare, tool wear and missing repair stock in the fleet display. A stocked dock services routine wear at a threshold. Include a manual reschedule and a recovery location when the originating berth is full. [Worksite equipment](../catalog/industrial-products.md#robotics-extraction-and-construction)
