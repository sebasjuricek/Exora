# Content catalog

The eight age inventories are the detailed catalog. Each lists planned blocks, machines, resources, components, tools or infrastructure by system and gives the unlock, recipe or dependencies, and uses. Content can be cross-listed as a reused input in later ages. Its first age is where it enters the production chain. [Machine behavior and system relationships](systems/README.md)

| Age | Detailed inventory by system | Examples of purpose and dependency |
| --- | --- | --- |
| I · Workshop | [Workshop inventory](catalog/01-workshop.md) | Workshop Hammer and Metal Blank bootstrapped with vanilla materials. Hand Crank and Mechanical Press make Pressed Plates for reusable shaft assemblies. |
| II · Electrical | [Electrical inventory](catalog/02-electrical.md) | Wire Jig and Mechanical Dynamo bootstrap Low-Voltage Cable and a metered grid. Circuit Bench consumes power and basic conductors to manufacture circuits. |
| III · Mechanized | [Mechanized inventory](catalog/03-mechanized.md) | Industrial Furnace and Power Lathe supply a controlled line. Belt Conveyors, Filter Gates and Linear Actuators make industrial automation practical. |
| IV · Aerospace | [Aerospace inventory](catalog/04-aerospace.md) | Composite Layup Table, Curing Autoclave, Sensor Bench and Flight Hangar convert prior materials and controls into a testable Survey Plane and equipment. |
| V · Atomic | [Atomic inventory](catalog/05-atomic.md) | Spectrum Analyzer verifies instrument traces. Wet Chemistry Vat and Ceramic Kiln turn game inputs into Field Ceramic. Abstract atomic power expands generation options. |
| VI · Fusion | [Fusion inventory](catalog/06-fusion.md) | Quantum Compute Rack and Nanofabricator enable high-precision parts. Life Support Test Chamber qualifies equipment and launch assemblies open spaceflight. |
| VII · Orbital and Planetary | [Orbital and Planetary inventory](catalog/07-orbital-and-planetary.md) | Ready launch hardware carries a player and supplies to a safe habitat. Field Furnace uses local regolith to produce Selenite Glass. |
| VIII · Cosmic Engineering | [Cosmic Engineering inventory](catalog/08-cosmic-engineering.md) | Exotic Resonator produces a Field Lattice for phase infrastructure. Collector, relay and buffer turn a paired transport circuit into a sustainable interworld network. |

## Browse by system

| System | First useful content and where to find later inventories |
| --- | --- |
| [Materials](systems/materials.md) and [Industry](systems/industry.md) | Manual plate line (I), wire and circuits (II), steel and actuators (III), composites and sensors (IV), field ceramic (V), precision fabrication (VI), lunar glass (VII), field lattices (VIII). |
| [Energy](systems/energy.md) | Cranks and rotary sources (I), dynamo, cables and storage (II), power controls (III), charging (IV), abstract atomic power and process heat (V), fictional fusion (VI), site, orbital and stellar power (VII–VIII). |
| [Logistics](systems/logistics.md), [Computing](systems/computing.md), and [Robotics](systems/robotics.md) | Chutes and buffers (I–II), conveyors, filters, controllers, digital storage and robotic arms (III), drones (IV), lab compute and advanced devices (V–VI), cross-world freight and control (VII–VIII). |
| [Science](systems/science.md) | Bench and material samples (I), grid instrumentation (II), line records (III), flight records (IV), calibrated instruments (V), life-support and precision process certification (VI), environment and phase trials (VII–VIII). |
| [Equipment](systems/equipment.md) and [Vehicles](systems/vehicles.md) | Hand tools (I), electric and local service equipment (II–III), suit, aircraft and drone platforms (IV), advanced equipment and sealing (V–VI), spacecraft servicing and hostile environments (VII), specialized gravity and expedition equipment (VIII). |
| [Aerospace](systems/aerospace.md), [Worlds](systems/worlds.md), and [Frontiers](systems/frontiers.md) | Local flight (IV), launch hardware and closed life support (VI), expeditions, safe habitats and orbital construction (VII), phase gates, stellar networks, artificial habitats and megastructures (VIII). |

## Availability and status

All Exora gameplay entries in these inventories are planned for the standard mod and earnable in survival through the documented age and unlock. Each age includes its entire inventory in its development scope.

- **Confirmed** applies to project requirements, such as eight ages, the hybrid energy architecture, suitable powersuits in hazardous environments and a campaign finale. See [confirmed decisions](DECISIONS.md).
- **Proposed** applies to concrete content, names, chains, unlocks and mechanics in this catalog. **Technology unlock** identifies a standard gameplay discovery in the age. **Route** or **Path** identifies items used by the listed advancement route. Reuse rows identify prior-age or vanilla content. Quantities and balancing are provisional.
- **Implemented** applies to the Java 21/NeoForge scaffold, build CI, and Workshop P1–P2 manufacturing. The hammer, blanks, crank and press are available in survival, and both plate processes load from base data. JEI, when installed, lists the press under crafting and the plate jobs under Mechanical Pressing. Mechanical Working research will gate these recipes in P3. [Development roadmap](ROADMAP.md)
