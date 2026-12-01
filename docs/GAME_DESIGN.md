# Game design

Exora is a survival engineering campaign. Its biggest factories grow from useful small machines. A player starts by shaping a metal plate by hand and ends by keeping a transport and power corridor open between worlds. The equipment along that path can continue serving small bases, backups, field repairs, and remote settlements. This specification proposes the play experience within the project's [confirmed decisions](DECISIONS.md).

## What changes as the player advances

| Age | Player interaction | Factory or outpost the player can build |
| --- | --- | --- |
| [Workshop](ages/01-workshop.md) | Shape blanks, learn a process from samples, connect and drive a press, commission working tooling. | A bench-and-press shop where a crank can later give way to a shaft and a sustained drive. |
| [Electrical](ages/02-electrical.md) | Commission a metered grid and charge equipment. | A circuit shop and dock for tools, armor, lights and pumps. |
| [Mechanized](ages/03-mechanized.md) | Restore a blocked production line and automate physical work. | A foundry, vehicle yard, server rack and worksites for mining, construction and farm supply. |
| [Aerospace](ages/04-aerospace.md) | Recover a survey flight, qualify a suit and return from the Moon. | A composites shop, flight hangar and launch service. |
| [Atomic](ages/05-atomic.md) | Verify instrument data, make ceramic and recover a Cinder sample. | A lab, optional modular Atomic Reactor and powersuit program. |
| [Fusion](ages/06-fusion.md) | Run a precision job on metered reactor power. | A reactor and compute-backed shop with optional mining and blueprint worksites. |
| [Orbital and Planetary](ages/07-orbital-and-planetary.md) | Qualify Nacre and Prism, operate a Moon factory and resupply it. | A pressurized outpost, stations, orbital assembly and scheduled routes. |
| [Cosmic Engineering](ages/08-cosmic-engineering.md) | Commission all four services of the Exora Nexus. | A cross-world utility network that grows into planetary settlements and megaprojects. |

## Four ways to improve a factory

**Build capacity.** A second machine or a larger buffer raises output using the same ingredients. A multiblock earns its space when it adds a new process, accepts more useful connections, or makes a shortage easier to manage. Examples include the Curing Autoclave's heat control and staged curing and the Nanofabricator's scheduled compute. Staged layouts stay viable where the player has little room or power. [Industry](systems/industry.md)

**Recover resources.** Initial routes use predictable supplies available in survival. Later processes can reclaim scrap, treat byproducts, or substitute local materials. A byproduct should be valuable, disposable through an explicit safe game action, or clearly identified as needing storage before the job starts. Recovered or alternate ingredients retain tags where their properties are interchangeable. [Materials](systems/materials.md)

**Move work to the right place.** A workshop near the mine can form simple shapes and send bulk stock onward. An industrial line can make actuators in quantity while a small aviation shop keeps a local repair supply. Lunar processing saves a return trip when remote panels or optics consume local glass. Distant sites have a reason to exist and a visible cost when transport or power is interrupted. [Logistics](systems/logistics.md) · [Aerospace](systems/aerospace.md)

**Reduce manual work.** A crank teaches local work input. A shaft, electrical grid, machine buffer, controller, robotic arm, drone, and freight service each removes a different repetitive action. Physical routes reveal where goods go. Digital storage indexes inventory and accepts authorized requests. A robot serves a configured task such as delivering an item or loading a machine. Their roles can cooperate on one factory without requiring all three for a simple route. [Computing](systems/computing.md) · [Robotics](systems/robotics.md)

## Status, controls, and recovery

- A machine face and its menu communicate the current recipe, inputs, progress, power, output room and the main reason it is waiting. A probe, meter or terminal gives more detail for connected systems. Use text and icon shape to distinguish faults.
- Mechanics should be inspectable in place. A shaft shows which side accepts a drive. A filter shows matched items and route priority. A controller shows the named machines it can start or pause. A powered meter describes what it actually measured.
- A process that needs several supplies can predict what it will reserve and which output slots it expects to use. Defaults work for a single machine. Gradually expose sided ports, thresholds, filters, manual priorities and route schedules.
- Repair, recharge and return are part of operating advanced equipment. Make shortages visible before a trip starts. A nonessential module can shut off gracefully when energy is low. Established roads, original workshop tools, previous generators and cached spares remain practical recovery paths.
- Recommissioning a damaged facility restores operation. The successful engineering record stays in the player's progression. A terminal makes durable evidence and currently available services separately visible. [Progression and evidence](PROGRESSION.md) · [Core](systems/core.md)

## Ownership and ways to play

A solo player can create each milestone with ready ingredients, repeatable experiments and local resources. Players on the same server can share power, freight and facilities while keeping first-pass campaign evidence scoped to the player. Place and serve access controls without forcing an entire factory to use a complex permission scheme. Support a reasonable default network that accepts its local machines, then add finer controls for shared, remote and hazardous operations.

Every age includes technologies for different ways to build and play. A metallurgy-focused shop can improve material yield, a logistics player can build a dispatch yard, and a flight player can survey distant builds. A player can trade manufactured parts and still demonstrate the required operation with permissions. Research is earned by working with the relevant process. Earlier infrastructure remains a feasible path for the mandatory tests. [Research](RESEARCH.md) · [Progression](PROGRESSION.md)

## Equipment and expeditions

Powersuits have a frame, module slots, power storage, status display and service interface. Design modules around meaningful tradeoffs. Mobility spends energy needed for instruments or protection. An appropriately sealed and supplied suit is required when a player goes into unprotected space or a hazardous extraterrestrial environment. Pressurized habitats reduce exposure and give players a safe place to fit modules and recover. [Equipment](systems/equipment.md) · [Worlds](systems/worlds.md)

Local and off-world vehicles share a build, inspect, load, drive, land, unload and service lifecycle. Actual movement mechanics differ between road, water, flight and interworld travel. Offer lower-speed cargo platforms and clear controls before adding specialist vehicles. Aircraft derive usefulness from their sensor payloads, cargo, servicing and access to remote facilities. Rockets first make a deliberate expedition possible. Later ships and orbital facilities extend capacity and reach. Fictional combat remains abstract and outside required industrial advancement. [Vehicles](systems/vehicles.md) · [Aerospace](systems/aerospace.md)

## Finale and open-ended engineering

The Exora Nexus begins with a two-site corridor. Players commission actual electricity delivery, safe transport, remote work and automated material delivery. Later they add routes with different capacity, fallback plans and service priorities. Orbital shipyards, space elevators, terraforming districts and Dyson swarms supply new work for the network. [Cosmic Engineering](ages/08-cosmic-engineering.md) · [Frontiers](systems/frontiers.md)

## Presentation

Workshop equipment shows materials and motion. Electrical equipment adds recognizable connection sockets and meters. Later machines gain guarded frames, access panels, readouts, and moving parts where motion explains operation. Keep core interaction patterns recognizable across eras. Use prominent signals for missed inputs, stalled work, unsafe destinations and low reserves. Place decorative sound, particles and remote visualization behind sensible client limits. Use original art and record placeholder provenance. [Content catalog](CONTENT_CATALOG.md)
