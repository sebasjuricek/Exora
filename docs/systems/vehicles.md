# Vehicles

**Status: Proposed.** Age III introduces useful driving, manufacture and collecting. Age IV adds accessible flight. Later ages add genuinely different operating environments and propulsion rather than model-wide tier replacements. [Vehicle catalog](../catalog/vehicle-families.md) · [Reference review](../TECHNICAL_REFERENCES.md)

## Build, drive and own

1. **Build.** Use the Vehicle Works and an adjacent cleared footprint. Supply a chassis, driven axle or tracked assembly, controls, finished panels, wheels or tracks and an appropriate drive. The panel previews part compatibility, seats, rated load and service requirements. Manufacturing holds parts and output placement once, then yields one durable vehicle.
2. **Service.** Fit the specified Motor Fuel tank, reusable grade-specific container or electrical traction pack. Use a Fuel Service Port or Charge Bay with the suitable connector. Service or fill in a reachable setting using a field pack or approved container when a full depot is unavailable. The vehicle reports actual fuel and FE separately, plus current reserve and the reason driving or service is blocked.
3. **Drive.** Use familiar steering, throttle and braking. Physical traction and clearance make surface and vehicle choice observable. Ordinary clear Minecraft terrain supports the route. Asphalt can help durability of a built route's surface and predictable handling; no prescribed roads or garage registrations. The vehicle stays useful with automatic logistics disabled.
4. **Park, customize and recover.** Use one logical vehicle identity in motion, parked, at the bay or under recovery. Offer paint, wheel appearance and a small set of reviewed functional options. A charged spare, compatible cartridge, maintenance kit or authorized tow saves the same hull and cargo. Avoid constant service timers. Reserve wear for observable heavy operation or damage, rather than a daily reset chore.

The first road slice is the Juniper Hatchback, Facet electric pickup and Relay Cabover. That gives three meaningful distinctions up front: efficient passenger transport, electric utility and true freight. Offer representative sedans, sports coupes, collector cars and SUVs after these share assembly, road handling, cargo and service. A small construction branch adds a loaded-area loader and excavator. Rail and marine expansion require their own compelling use case. A later exotic ground or flying craft fills a new capability, leaving regular automobiles useful.

## Durable state and motion

| Layer | Responsibility |
| --- | --- |
| Vehicle definition | Stable ID, original presentation reference, approved equipment slots, seat anchors, size/clearance envelope, drive category, game handling parameters and rated reservations. Typed data drives differences. An unavailable definition moves the existing record to a recoverable state. |
| Vehicle instance | Serial, inventory, fitted item identities, charge, fuel, service state, owner, allowed roles and the authoritative placement or berth. Packing or retrieving the hull moves this state once. |
| Motion and input | Begin with a wheeled controller. Add tracked, propeller-fixed-wing, rotorcraft and jet movement only when their distinct situations need them. Server interprets bounded input from a currently occupied authorized seat and owns collision and motion. The client interpolates approved snapshots, renders instruments, sound and steering feedback, and respects safety caps. |
| Assembly and service | Preview compatible recipe and physically staged inputs. Use one durable reservation/settlement per hull transfer or module exchange. A removed module preserves its charge and condition when placed into output or recovery storage. |
| Auxiliaries | Docks, storage and machines exchange cargo by ordinary authorized transfers. Flight and unloading do not generate stock. Optional field effects use separate rules, actor and effect state. |

Handle multiple players claiming a seat or bay, outdated input, loss of connection, blocked deposit, damaged hull and a restart with cargo reserved. Keep any moving entity on loaded terrain and provide a safe hold or validated finish if a required chunk unloads. Ordinary parked vehicles need no physics tick. Manual travel works without automated delivery contracts. Repeated routes can request simple destination stock and protected return reserves from powered depots once the manual transfer is proven. Remote freight in later ages uses digital manifests for real stock and settles once at a valid receiving inventory.

## Range and infrastructure

A baseline Level II traction pack stores a proposed **64,000 FE**. At **8–10 FE/t** average on a light-duty electric road route, leaving a 20% warning and recovery margin gives about **4.3–5.3 loaded driving minutes** at 20 TPS. The Charge Bay needs about 25 seconds for a full refill given an unobstructed 128 FE/t source and receiving connector, with actual refill time displayed. Acceleration, grades and towing can draw more or lower speed. Use loaded road routes to tune actual useful distance before committing those numbers.

Tune a routine light Motor Fuel fill for roughly **4–8 loaded driving minutes**, varying by model, carried mass and terrain. Short fill and long actual use should feel worthwhile. A large truck spends more per loaded tick but carries more. Fuel, charge, peak outlet and average consumption are separate figures. Airframes display flight time under load and descent reserve. A high-rated interconnect cannot make a low-rated pack supply more FE/t; match attachment, pack and bay ratings and offer earlier power as useful slow charging where compatible. [Fuel](fuel.md) · [Energy storage](energy-storage.md)

Age IV frame, power, controls and sensors reuse the same configuration and service contracts. A clear field gives basic propeller planes room to take off and land. Rotorcraft use a cleared approach around the rotor volume. A larger airframe checks its actual departure clearance and approach length. The Flight Hangar supports construction and service, and rockets have a launch and return mission record with physical service readiness. No airport registration is required. [Aerospace](aerospace.md)

## Applied and advanced use

Construction work is scoped to a local, visibly marked, owner-authorized site with a reachable collection buffer. A loader can move a reserved pallet or loose stock; an excavator can modify approved ordinary terrain and obey protection. Use Robotics expedition logic for mineral extraction rather than construction equipment. Later flight adaptations can share cargo and servicing with vehicles. Vector Lift Meridian adds a real new road, hover and atmospheric flight transition that checks clearance, compatible parts and remaining power. Optional game-only range builds use the same durable ordinary hull service and removal behavior. [Robotics](robotics.md) · [Combat](combat.md)

Validate one routine drive-load-unload-recover loop with two players, one drive-controller test per movement class, one failed attach with full output, and one parked or disconnected restart. Test blocked route and scarce reserve with the source inventory and vehicle intact. Show performance under representative cargo and ordinary traversable terrain, including a low-TPS case. [Architecture](../ARCHITECTURE.md)
