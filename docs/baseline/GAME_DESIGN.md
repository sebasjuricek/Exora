# Game design

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

Exora is a survival engineering campaign. Its biggest factories grow from useful small machines. A player starts by shaping a metal plate by hand and ends by keeping a transport and power corridor open between worlds. The equipment along that path can continue serving small bases, backups, field repairs, and remote settlements. This specification proposes the play experience within the project's [confirmed decisions](DECISIONS.md).

## What changes as the player advances

| Age | Player interaction | Factory or outpost the player can build |
| --- | --- | --- |
| [Workshop](ages/01-workshop.md) | Shape blanks, mount a crank, stamp plates and build shaft assemblies. | A hand-fed shop with a press, tool stock and optional hoppers. |
| [Electrical](ages/02-electrical.md) | Supply a local grid and manufacture electronic components. | A compact FE shop that supplies rechargeable tools, armor and workbench servicing. |
| [Mechanized and Applied Technology](ages/03-mechanized.md) | Build a petroleum works, make cars, and automate stock and resource acquisition. | Foundry, refinery, metered plant, Vehicle Works, digital terminal, production interfaces and expedition dock. |
| [Aerospace](ages/04-aerospace.md) | Recover a survey flight, fit a protective suit and return from the Moon. | A composites shop, flight hangar and launch service. |
| [Atomic](ages/05-atomic.md) | Verify instrument data, make ceramic and recover a Cinder sample. | A lab, optional modular Atomic Reactor and powersuit program. |
| [Fusion](ages/06-fusion.md) | Run a precision job on metered reactor power. | A reactor and compute-backed shop with optional mining and blueprint worksites. |
| [Orbital and Planetary](ages/07-orbital-and-planetary.md) | Explore Nacre and Prism, operate a Moon factory and resupply it. | A pressurized outpost, stations, orbital assembly and scheduled routes. |
| [Cosmic Engineering](ages/08-cosmic-engineering.md) | Operate all four services of the Exora Nexus. | A cross-world utility network that grows into planetary settlements and megaprojects. |

## Four ways to improve a factory

**Build capacity.** A second machine or a larger buffer raises output using the same ingredients. A multiblock earns its space when it adds a new process, accepts more useful connections, or makes a shortage easier to manage. Examples include the Curing Autoclave's heat control and staged curing and the Nanofabricator's scheduled compute. Staged layouts stay viable where the player has little room or power. [Industry](systems/industry.md)

**Recover resources.** Initial routes use predictable supplies available in survival. Later processes can reclaim scrap, treat byproducts, or substitute local materials. A byproduct should be valuable, disposable through an explicit safe game action, or clearly identified as needing storage before the job starts. Recovered or alternate ingredients retain tags where their properties are interchangeable. [Materials](systems/materials.md)

**Move work to the right place.** A workshop near the mine can form simple shapes and send bulk stock onward. An industrial line can make actuators in quantity while a small aviation shop keeps a local repair supply. Lunar processing saves a return trip when remote panels or optics consume local glass. Distant sites have a reason to exist and a visible cost when transport or power is interrupted. [Logistics](systems/logistics.md) · [Aerospace](systems/aerospace.md)

**Reduce manual work.** A crank teaches local work input. An electrical grid, machine buffer, controller, robotic arm, drone, and freight service each removes a different repetitive action. Physical routes reveal where goods go. Digital storage owns stacks in fitted modules and supplies crafting and process requests. Arms move actual stock in loaded workcells, farm modules tend live crops, and mining robots return a single paid resource expedition result. Their roles can cooperate on one factory without requiring all three for a simple route. [Computing](systems/computing.md) · [Robotics](systems/robotics.md)

## Status, controls, and recovery

- A machine face and its menu communicate the current recipe, inputs, progress, power, output room and the main reason it is waiting. A probe, meter or terminal gives more detail for connected systems. Use text and icon shape to distinguish faults.
- Mechanics should be inspectable in place. A shaft shows which side accepts a drive. A filter shows matched items and route priority. A controller shows the named machines it can start or pause. A powered meter describes what it actually measured.
- A process that needs several supplies can predict what it will reserve and which output slots it expects to use. Defaults work for a single machine. Gradually expose sided ports, thresholds, filters, manual priorities and route schedules.
- Repair, recharge and return are part of operating advanced equipment. Make shortages visible before a trip starts. A nonessential module can shut off gracefully when energy is low. Established roads, original workshop tools, previous generators and cached spares remain practical recovery paths.
- Restore damaged hardware through repairs, stocked reservations and safe restart. A terminal should distinguish actual services from historical readings. [Progression](PROGRESSION.md) · [Core](systems/core.md)

## Ownership and ways to play

A solo player can build with available ingredients and equipment. Multiplayer can share power, freight and facilities and assign useful control permissions locally or remotely.

Every age supports several ways to build and play. Players can improve yields, deliver freight, build equipment or survey distant sites. Traded parts can supply any normal manufacturing recipe. [Progression](PROGRESSION.md)

## Equipment and expeditions

Powersuits have a frame, module slots, power storage, status display and service interface. Design modules around meaningful tradeoffs. Mobility spends energy needed for instruments or protection. An appropriately sealed and supplied suit is required when a player goes into unprotected space or a hazardous extraterrestrial environment. Pressurized habitats reduce exposure and give players a safe place to fit modules and recover. [Equipment](systems/equipment.md) · [Worlds](systems/worlds.md)

Local and off-world vehicles share a build, inspect, load, drive, land, unload and service lifecycle. Actual movement mechanics differ between road, water, flight and interworld travel. Ship a small ground and flight prototype before the larger catalogs. A sports car can be desirable for its handling and style. Aircraft need clear liftoff space, understandable inputs and practical endurance. Sensors, cargo and regional access add uses. Elaborate freight infrastructure is elective. Rockets first make a deliberate expedition possible. Later ships and orbital facilities extend capacity and reach. Fictional combat remains abstract and outside required industrial advancement. [Vehicles](systems/vehicles.md) · [Aerospace](systems/aerospace.md)

## Finale and open-ended engineering

The Exora Nexus begins with a two-site corridor. Players operate electricity delivery, safe transport, remote work and automated material delivery. Later they add routes with different capacity, fallback plans and service priorities. Orbital shipyards and later bounded matter, habitat and stellar projects give the network useful work. Large builds are optional engineering projects. [Cosmic Engineering](ages/08-cosmic-engineering.md) · [Frontiers](systems/frontiers.md)

## Presentation

The [visual standard](systems/visual-language.md) defines the exact palette roles, materials, and interface and animation vocabulary for all eight ages. Vehicles can have their own original paint and shapes.

Workshop equipment shows materials and motion. Electrical equipment adds recognizable connection sockets and meters. Later machines gain guarded frames, access panels, readouts, and moving parts where motion explains operation. Keep core interaction patterns recognizable across eras. Use prominent signals for missed inputs, stalled work, unsafe destinations and low reserves. Place decorative sound, particles and remote visualization behind sensible client limits. Use original art and record placeholder provenance. [Content catalog](CONTENT_CATALOG.md)
