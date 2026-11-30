# Game design

Exora is a survival engineering campaign. Its biggest factories grow from useful small machines. A player starts by shaping a metal plate by hand and ends by keeping a transport and power corridor open between worlds. The equipment along that path can continue serving small bases, backups, field repairs, and remote settlements. This specification proposes the play experience within the project's [confirmed decisions](DECISIONS.md).

## What changes as the player advances

| Age | Player interaction | Factory or outpost the player can build |
| --- | --- | --- |
| [Workshop](ages/01-workshop.md) | Shape blanks, learn a process from samples, connect and drive a press, commission working tooling. | A bench-and-press shop where a crank can later give way to a shaft and a sustained drive. |
| [Electrical](ages/02-electrical.md) | Generate power at one block, trace it to a load, read a meter, and choose where to buffer energy. | A small grid that powers circuit production and can serve a distant machine without a shaft line. |
| [Mechanized](ages/03-mechanized.md) | Assign inputs, route parts, set thresholds and watch a line stop and restart under backpressure. | A foundry and a self-feeding lathe-and-assembly line with a shared controller. |
| [Aerospace](ages/04-aerospace.md) | Build airframe materials, calibrate instruments, configure a vehicle, land it safely, and service it. | A composites shop and flight hangar. Optional docks dispatch survey and cargo drones. |
| [Atomic](ages/05-atomic.md) | Bring references into a powered lab, calibrate a run, use the result, and route material, heat and byproducts. | A research complex that produces Verified Instrument Data and Field Ceramic. |
| [Fusion](ages/06-fusion.md) | Allocate compute to fabrication, qualify components and prove a wearable system before relying on it. | A precision shop, environmental test chamber, and launch preparation area, with optional fictional fusion generation. |
| [Orbital and Planetary](ages/07-orbital-and-planetary.md) | Allocate cargo and return reserves, maintain a habitable base, deliver supplies and industrialize a local resource. | A lunar outpost that can shelter visitors, receive freight, and make Selenite Glass. |
| [Cosmic Engineering](ages/08-cosmic-engineering.md) | Prove a new material, connect remote sites, reserve power for a route, and commission a corridor. | An interworld grid with safe endpoints and enough power to sustain transport. Larger projects can grow from it. |

## Four ways to improve a factory

**Build capacity.** A second machine or a larger buffer raises output using the same ingredients. A multiblock earns its space when it adds a new process, accepts more useful connections, or makes a shortage easier to manage. Examples include the Curing Autoclave's heat control and staged curing and the Nanofabricator's scheduled compute. Staged layouts stay viable where the player has little room or power. [Industry](systems/industry.md)

**Recover resources.** Initial routes use predictable supplies available in survival. Later processes can reclaim scrap, treat byproducts, or substitute local materials. A byproduct should be valuable, disposable through an explicit safe game action, or clearly identified as needing storage before the job starts. Recovered or alternate ingredients retain tags where their properties are interchangeable. [Materials](systems/materials.md)

**Move work to the right place.** A workshop near the mine can form simple shapes and send bulk stock onward. An industrial line can make actuators in quantity while a small aviation shop keeps a local repair supply. Lunar processing saves a return trip when remote panels or optics consume local glass. Distant sites have a reason to exist and a visible cost when transport or power is interrupted. [Logistics](systems/logistics.md) · [Aerospace](systems/aerospace.md)

**Reduce manual work.** A crank teaches local work input. A shaft, electrical grid, machine buffer, controller, robotic arm, drone, and freight service each removes a different repetitive action. Physical routes reveal where goods go. Digital storage indexes inventory and accepts authorized requests. A robot serves a configured task such as delivering an item or loading a machine. Their roles can cooperate on one factory without requiring all three for a simple route. [Computing](systems/computing.md) · [Robotics](systems/robotics.md)

## Status, controls, and recovery

- A machine face and its menu communicate the current recipe, inputs, progress, power, output room and the main reason it is waiting. A probe, meter or terminal gives more detail for connected systems. Use text and icon shape to distinguish faults.
- Mechanics should be inspectable in place. A shaft shows which side accepts a drive. A filter shows matched items and route priority. A controller shows the named machines it can start or pause. A powered meter describes what it actually measured.
- A process that needs several supplies can predict what it will reserve and which output slots it expects to use. Defaults work for a single machine. Gradually expose sided ports, thresholds, filters, optional manual priorities and route schedules.
- Repair, recharge and return are part of operating advanced equipment. Make shortages visible before a trip starts. A nonessential module can shut off gracefully when energy is low. Established roads, original workshop tools, previous generators and cached spares remain practical recovery paths.
- Recommissioning a damaged facility restores operation. The successful engineering record stays in the player's progression. A terminal makes durable evidence and currently available services separately visible. [Progression and evidence](PROGRESSION.md) · [Core](systems/core.md)

## Ownership and ways to play

A solo player can create each milestone with ready ingredients, repeatable experiments and local resources. Players on the same server can share power, freight and facilities while keeping first-pass campaign evidence scoped to the player. Place and serve access controls without forcing an entire factory to use a complex permission scheme. Support a reasonable default network that accepts its local machines, then add finer controls for shared, remote and hazardous operations.

Optional paths reward the players who use them. A metallurgy-focused shop can improve material yield, a logistics player can build a dispatch yard, and a flight player can survey distant builds. A player can trade manufactured parts and still demonstrate the required operation with permissions. Research is earned by working with the relevant process. Earlier infrastructure remains a feasible path for the mandatory tests. [Research](RESEARCH.md) · [Progression](PROGRESSION.md)

## Equipment and expeditions

Powersuits have a frame, module slots, power storage, status display and service interface. Design modules around meaningful tradeoffs. Mobility spends energy needed for instruments or protection. An appropriately sealed and supplied suit is required when a player goes into unprotected space or a hazardous extraterrestrial environment. Pressurized habitats reduce exposure and give players a safe place to fit modules and recover. [Equipment](systems/equipment.md) · [Worlds](systems/worlds.md)

Local and off-world vehicles share a build, inspect, load, drive, land, unload and service lifecycle. Actual movement mechanics differ between road, water, flight and interworld travel. Offer lower-speed cargo platforms and clear controls before adding specialist vehicles. Aircraft derive usefulness from their sensor payloads, cargo, servicing and access to remote facilities. Rockets first make a deliberate expedition possible. Later ships and orbital facilities extend capacity and reach. Fictional combat remains abstract and outside required industrial advancement. [Vehicles](systems/vehicles.md) · [Aerospace](systems/aerospace.md)

## Finale and open-ended engineering

The first interworld corridor asks a player to sustain a route between the existing Overworld and off-world sites. Phase Gates perform controlled transit. The Stellar Collector and Stellar Relay provision power and a reserve so the destination remains safe. Commissioning proves the sites can operate together. The starting corridor can then support additional terminals, cargo schedules, replication with conserved feedstock, habitats, orbital rings, and increasingly large collector arrays that stress logistics and allocation. Each megaproject should improve a real service such as delivery, collection, environmental protection or local manufacturing capacity. [Cosmic Engineering](ages/08-cosmic-engineering.md) · [Frontiers](systems/frontiers.md)

## Presentation

Workshop equipment shows materials and motion. Electrical equipment adds recognizable connection sockets and meters. Later machines gain guarded frames, access panels, readouts, and moving parts where motion explains operation. Keep core interaction patterns recognizable across eras. Use prominent signals for missed inputs, stalled work, unsafe destinations and low reserves. Place decorative sound, particles and remote visualization behind sensible client limits. Use original art and record placeholder provenance. [Content catalog](CONTENT_CATALOG.md)
