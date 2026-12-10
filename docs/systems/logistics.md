# Logistics

**Status** — Proposed. The aim is letting players build visible local routes, then add inventory and transport coordination as volume and distance increase.

The first storage is the chest, hopper, and machine inventory. Mechanized factories need to sort, stage, and interrupt work without spilling items. Later networks add a terminal for searching, vehicle docks for site-to-site movement, and robot jobs for places a fixed route cannot conveniently reach.

## Transport and storage

| Method | Earliest target | Player-facing controls and use |
| --- | --- | --- |
| Manual handling and vanilla containers | Workshop | Pick up materials, maintain local stock, and feed a machine. A chest or hopper can remain a sensible local buffer where the respective machine supports it. |
| Belt Conveyor and Filter Gate | Mechanized | Show direction on the belt. Route a matching item to a chosen output and give unmatched material a declared direction or waiting buffer. Set filters by item, tag, or a recipe slot that accepts a documented group. |
| Fluid Pump, Fluid Pipe, Feed Tank, and valves | Mechanized expansion | Configure a valid fluid path from a bounded source to a valid machine port. A valve controls direction or closes a leg. Separate process inputs and returns where machine definitions require it. |
| Buffer Crate and configured stock thresholds | Mechanized expansion | Set a lower reorder threshold and a higher stop threshold. Keep a small reserve before feeding discretionary jobs or shipping material to a different factory. |
| Storage Drive and Stock Terminal | Mechanized specialization and beyond | Store supported stacks in a drive inventory and request withdrawal or sorting from a terminal. Set read/withdraw/deposit rights and per-route quotas. Starter lines use physical output. |
| Robotics, vehicle cargo, and service ports | Mechanized through Orbital | Reserve a pickup, destination capacity, and, where relevant, a berth or dock. Haul jobs and stocked stops bridge gaps where a fixed route would be inconvenient. |
| Orbital and later phase freight | Orbital and Cosmic | Configure manifests, itinerary, departure budget, and receiving capacity. A cargo service acknowledges a receipt and keeps ownership and return policy visible. Destination energy and handling requirements remain local. |

### Graded supply and service

Age III gives the Fuel Processor, Feed Tanks, and Fuel Service Ports explicit grade filters and service reservations. A road depot can deliver Motor Fuel or charge a fitted pack. Later depots add Flight Fuel and Launch Propellant without joining unlike grades to one pipe. A launch or freight order ties outbound and return stock to separate uses. [Fuel system](fuel.md)

## Routing behavior

A belt circuit has named stock and machine ports accessible to autonomous handlers. Keep exit rules explicit. If a selected destination cannot accept an item, wait within a small staging area, route to a configured overflow, or signal a stop upstream. A Filter Gate should never discard items on a blocked route. Avoid loose world item entities for belt movement. Render a representation of the committed transfer, bounded by the length and rate of visible routes.

Use short direct connections for high-frequency internal lanes and machines with at least one local output slot. A port advertises the item or fluid and quantity it can accept. Simulate destination capacity, commit the accepted move once, and adjust the source by exactly the moved amount. Define stable arbitration for many producers and prevent a single fast source from starving other equal-priority inputs. Use numeric transfer limits as budgets that can be inspected with a route overlay or meter.

Digital storage addresses existing machines and drives behind a network graph. The Stock Terminal aggregates inventory from permitted loaded endpoints and distinguishes available, reserved, and unreachable stock. Real inventories remain the owners of their contents. Moving a drive or splitting the route makes those items unavailable at the former terminal and preserves them on their physical drive or buffer. Wireless or ship access uses explicit ranges/links, permission, and power. A remote request can be queued with a visible reason if its destination is unloaded.

## Reservations and failure

For long-lived jobs, record resource identity, amount, source, requested destination, owner, and expiry or cancellation rules. A reservation indicates intent. The machine, depot, or carrier committing a transfer records the real inventory ownership. Help players find rather than duplicate stranded goods. Inspect the job to see where it is waiting and settle expired reservations without creating resources. Route ownership needs permission at each transfer endpoint. A carrier that loses access keeps its committed cargo and returns it to an authorized fallback or presents the cargo for supervised recovery.

Pipes obey a bounded network throughput. Report wrong fluid, isolated tank, full tank, and closed valve separately. A buffered return tank makes occasional congestion visible. It can pause a Wet Chemistry Vat or Thermal plant until a Clarifier or coolant return line is restored. For process fluid with a normal disposal route, provide a deliberate in-world action and display its cost.

When topology changes, invalidate only affected loaded routes. Rebuild or rescan a bounded segment. Capturing an intermediate origin/destination transfer for an entity, another dimension, or a remote batch requires a matching commit record, so a retry settles to a single recorded result. Cross-world service checks departure and arrival on the server. Logistics cannot rely on automatic chunk loading. Transfer units at a loaded boundary wait, and the affected job reports a disconnected or sleeping route.

### Factory examples

- In the Mechanized factory, a Filter Gate sends Steel Rod from the Power Lathe to an Assembly Bench. A full actuator buffer signals the Industrial Controller and pauses replenishment until space returns. A separate port keeps imported Workshop Shaft Assemblies available.
- In an Atomic process, the Wet Chemistry Vat sends Washwater into a labeled tank. The Clarifier returns recoverable water to appropriate feeders and leaves mineral fines in a separate outlet. The player can isolate either leg to service it.
- Off-world, set minimum reserves at a shelter and provision it before partial shipments for a furnace. Use a manual capsule manifest initially, then adopt automated hauling or relays when the equipment is available. The shelter keeps a local reserve for the time between deliveries.

## Validation targets

Test valid and mismatched filters, saturated outputs, partial accepts, multiple concurrent sources, load boundaries, valve changes, blocked fluid return, and transfer recovery after save and reload. Split a storage network, remove a drive while a request is pending, cancel a remote job, and confirm that the measured change in real inventory equals the committed transfer. Validate authorization for route configuration, withdrawal, and delivery. [Industry](industry.md) · [Computing](computing.md) · [Robotics](robotics.md)

## Dispatch from worksites to planets

Loading bays, rail yards and mooring ports share berth locks and cargo receipts. Road trucks serve flexible local routes, rail carries dense predictable loads, and barges move bulk material along rivers. Payload and loading space determine trip margins. A routine route can hold an approved program or manual schedule to fill a production quota.

Orbital freight adds departure and receiving reserves across worlds. A Nexus service groups the site, route and authorization for a freight request, then calls the same manifest flow. A delivery is complete when actual stock is credited to the registered receiver. A computing request or a reservation alone never creates cargo. [Nexus](../ages/08-cosmic-engineering.md#viii-4--operate-the-exora-nexus)

## Rail and water traffic

Register track blocks, junctions, dock approaches and cargo bays with explicit capacities. A train holds its current section and waits before an occupied block. A boat waits at the marked holding point until its berth or lock chamber opens. An unloaded segment keeps its last reservation with the manifest until reconciliation. Match the destination, authorized cargo and physical unloading space before departing. [Rail and marine products](../catalog/industrial-products.md#rail-and-marine-products)
