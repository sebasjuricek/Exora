# Robotics

**Status: Proposed.** [Age III Phase D](../ages/03-mechanized.md) adds specialized machines that extend built infrastructure. A factory begins with belts, hoppers, and player service. Robots add bounded work where a fixed line has poor reach, irregular loads, or a changing endpoint.

## Age III jobs

An Assembly Bench makes the common fittings: Steel Frame, Linear Actuator, circuit-based Controller and a replaceable mount. A workcell mounts to its powered Dock Pedestal. Mobile units use a chassis, declared movement and job module, and a compatible Level II reserve serviced at a Robot Dock. The dock provides a berth, power, job queue, and stock for authorized service. A mobile robot does one configured job at a time, with charged reserve for both the job and return.

| Robot | What it does | Site and operating requirements | When to use it |
| --- | --- | --- | --- |
| Workcell Arm | Picks from one configured face and places into a nearby authorized inventory | Powered pedestal; declared reach, pickup and receiving faces; permitted item filter and destination space | Machines face different directions or a short branch cannot accommodate a belt. |
| Claim Miner | Harvests configured ore or stone inside a marked claim and drops the actual results into a buffer | Replaceable mining head, Robot Dock, explicit allowed blocks and zone, output buffer, access, work allowance and return reserve | A small extraction area with irregular stock and safe access. Attachments and output capacity constrain the batch. |
| Yard Hauler | Moves a reserved crate between two physical buffers via a short loaded route | Cargo tray, compatible source and destination manifests, loaded waypoints, required destination capacity, return berth and charge | Freight from an ore buffer to a truck bay or a temporary gap between belt segments. |
| Service Rover | Delivers spares or replenishes listed supplies. Services a marked device only if that device exposes an approved service action | Service tray, stocked depot, target allow-list, matching replacement parts, pilot or controller permission, dock and charge | Small maintenance loops where faults, low supplies or head wear can interrupt an unattended line. |

The stationary arm draws FE while it works and stops at a full destination. Mobile units meter travel, working draw, and reserve separately. A dock shares its configured branch allotment with charging units and reports replenishment estimates. Keep the existing Level I network useful for controls or trial setups when its available power is sufficient. Use the [storage tier](energy-storage.md) and [grid](energy.md) rules to decide whether the route needs its own branch. Show charge, claimed return reserve, head wear, queued jobs, and missing service parts. Give players a manual jog, cancel, home, and recovery control where appropriate.

## Setup and job lifecycle

1. The player places a dock, claims the work area, selects a compatible module, and marks both route endpoints. Setup previews the allowed faces or blocks, planned reach, estimated stock and energy needs, and the configured safe return point.
2. A player or Industrial Controller submits a job with an owner, action, allowed site, per-order maximum, and completion condition. The robot service checks permissions, media, berth, loaded route, condition, and a return budget before reservation. A test order runs one bounded action so the player can inspect its receipt.
3. Reserve source stock or a tagged claim step and destination capacity under a persistent order ID. Only take permissioned stock, harvest approved ordinary blocks, or service a supported component. Player builds, protected sites, inventories, and unsupported block entities are excluded by default.
4. Commit once at the owning world or inventory service. Remove a harvested block only as part of the real output settlement. If destination access or space changes after pickup, keep actual cargo on the unit and use its reserved return berth, or park and request manual recovery. Release unspent stock once on cancellation.
5. Save position and job cursor at a defined checkpoint. Record exactly what was delivered, spent, or rejected. Following completion, charge and fit available spares at the dock. Queue another job only if route, stock, permission, reserve and service conditions still pass.

Distinguish waiting for stock, charging, travelling, working, returning, blocked path, denied action, dock occupied, and service required. A route interruption or low reserve sends the unit home if reachable, otherwise it parks with its original cargo and a visible recovery location. Unloaded paths stop dispatch and suspend work. Limit search distance, retries, active units, and world operations per tick. A user can recover a blocked unit without reissuing an already settled job.

## Later roles and infrastructure

| First age | New role or capability | Reused foundations |
| --- | --- | --- |
| IV · Aerospace | Survey Drone maps bounded routes from a Flight Console. A fitted Cargo Pod trades sensing for short cargo legs. | Flight frame, sensor and Control Module, dock clearance, reserve and return checks, and permitted manifests. |
| V · Atomic | Hazard inspection or remote sample retrieval keeps a player out of qualifying tagged areas temporarily. | Protected chassis and approved sampler use earlier docks and report actual environment readings. Exposure rules still apply to the player. |
| VI · Fusion | Adaptive grippers, precision service, controlled excavation and placement increase throughput or accuracy. | The unit gains a replaceable head, measured power budget and bounded blueprint phases. Earlier robots keep routine freight jobs. |
| VII · Orbital and Planetary | Tethered service, surface survey and cargo support extend dock and berth rules to outposts. | Environmental authorization, local service and reserves, marked anchors, plus full or blocked shelter checks. |
| VIII · Cosmic Engineering | A planner delegates bounded construction tasks for facilities or Nexus expansions. | Blueprint phases reserve exact part manifests and site capacity. Each actual placement or delivery produces one settlement receipt. |

## Validation targets

Run an arm across misaligned faces, one filtered harvest with a full-buffer stop, one haul with cancelled delivery, and one service call with an incorrect spare. Check two owners sharing approved portions of a yard, blocked routes, missing tools, saturated workcells, a full return berth, unload and reload during work and travel, and duplicate or replaced requests. Verify that neither stock nor tool wear, charge, claim effects or job completion can be counted twice. [Logistics](logistics.md) · [Computing](computing.md) · [Aerospace](aerospace.md)
