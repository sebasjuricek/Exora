# Vehicles

**Status: Proposed.** The [Age III progression](../ages/03-mechanized.md) introduces manual ground vehicles in Phase C, dispatch in Phase D, and optional field equipment in Phase E. Every vehicle should solve a hauling, service, terrain, or crew problem that the preceding shop could not solve cheaply. A build requires compatible parts, power or fuel, and a physical worksite. A trial can teach or measure a vehicle's limits. It grants no recipe access.

## Vehicle Works and service

A first road vehicle uses Steel Frames and turned axles from the foundry line, wheels and suspension fitted at the Assembly Bench, a drivetrain, and a control unit built from Workshop and Electrical stock. A Vehicle Works assembles these subassemblies onto a cleared Loading Bay. The bay preview shows clearance, seats, module fit, cargo allowance, and reserve at a representative load. Refit, paint, repair, and towing preserve the same commissioned hull.

| Facility | Requirements | Job |
| --- | --- | --- |
| Vehicle Works and Loading Bay | Steel framing, Assembly Bench output, controls, power, and an unobstructed berth | Combine chassis, running gear, drive, body, controls, and reserve. Fit role modules and exchange actual crates through authorized bay ports. |
| Charge Bay | Electrical branch, compatible reserve pack, and capped FE transfer | Recharge road packs and mobile shop equipment. The panel reports requested and delivered FE/t, estimated recharge time, and the live branch cap. |
| Fuel Service Port | Sealed input from the Motor Fuel buffer, reusable Motor Cartridges, and processing power | Fill or exchange the road cartridge and return empty casings. Check fluid identity, berth authorization, and destination capacity. |
| Recovery and Service Bay | Tow point, service stock, and an accessible berth | Recover an authorized vehicle that is disabled, unloaded, or out of fuel. Replace one module, restock spares, and check condition. |
| Rail Yard or Mooring Port | An owned route, suitable platform, rated berth, clear approach, and stock interfaces | Extend the same cargo and berth contracts to larger loads once short road deliveries are reliable. |
| Flight Hangar and Launch Pad | Aerospace composites, controls, environment checks, and separate fuel or electrical service | Reuse subassembly, manifests and service rules for aircraft and spacecraft. Respect the launch system's departure and return checks. |

Use four persistent model slots at first: drivetrain, reserve, cargo fixture, and work module. Paint and trim have no operating effect. Data describes allowed slots, footprint, terrain response, seats, tow allowances, operating media, and service parts. Vehicle controls use mount, drive, brake, park and recover. Aircraft add climb, bank and flight reserve, while rail and water use their own clearance and berth checks.

## Reserve and transport choices

- A Runabout can demonstrate a short paved loop on a Level I pack at reduced range. An intended Level II route uses a larger compatible pack and the bay allocation described in [Energy storage](energy-storage.md). The Facet electric pickup uses a Level II tray and consumes the same reserve for towing, with higher draw on slopes and rough terrain. Its standard bay can charge a pack only at the selected power cap.
- A Utility Wagon and heavy freight variants use filled Motor Cartridges. Motor Fuel comes from the powered and supplied Age III processing line. A cartridge is a reusable container whose saved contents remain with it through removal and service. An adapter cannot convert travel fuel into FE for free or accept Flight Fuel and Launch Propellant as substitute media.
- Phase C ships manual drive, park, service, cargo exchange and recovery before automation. Compare a small loaded loop at low reserve against the same route with a heavier truck or a tow rig. Loads and work attachments should change the trip enough to justify a short electric shuttle, a slower fueled delivery, or a rail service. Simulate these costs in FE and abstract fuel units against normal play times before tuning numeric ranges.

Flatbeds move pallets, tankers move one declared fluid grade, and recovery trucks carry spares or tow an authorized stranded hull. Work vehicles only act inside marked work areas with explicit stock or dump capacity and access checks. Rails and marine freight are elective branches that reuse the same frame line, cargo exchange, permits, and recovery. See individual [vehicle families](../catalog/vehicle-families.md#mechanized-fleets).

## Applied Automation

Phase D links marked routes and authorized berths via the Industrial Controller. The bay can fill a load target, reserve return stock and receiving capacity, and stop dispatch when a destination becomes full or unavailable. Parked vehicles can be represented as one durable hull record at their assigned berth. A loaded route uses an active hull and real cargo. Later scheduled freight may carry a durable manifest across an unloaded route and settle it once, after rechecking destination access and capacity. [Logistics](logistics.md) · [Robotics](robotics.md)

The original hull and committed cargo survive disconnect, blocked berth, unloaded route, and restart. A failed route stops safely and points to a recovery location. The server owns motion, charge or fuel spent, hull condition, seats, cargo, mount permissions, and docking. Clients predict presentation from validated inputs. Check owner, seat and current state on every request, cap movement and route work to loaded areas, and use a stable identity so retries cannot duplicate a vehicle or crate.

## Flight and later age reuse

Age IV reuses the same definitions for a Survey Plane, drones and aircraft freight. The Flight Hangar adds airframe fittings, sensors, runway or pad clearance, and a return reserve. A flight pack handles electrical service; a compatible airframe drive uses Flight Fuel from the graded Age IV line. A Survey Rocket uses its own compatible Launch Propellant in the launch facility and needs separately reserved service power, crew and safety stock. A filled road cartridge, a full electrical pack and a flight cartridge cannot satisfy a propellant manifest. A launch trial can verify the fuel and return budget before progression branches into scheduled cargo routes. [Aerospace Age](../ages/04-aerospace.md) · [Aerospace](aerospace.md) · [Fuel processing and mission supply](fuel.md)

Later vehicles reuse berth and mission state while extending fitted technology: Age V uses environmental and protection fittings, Age VI adds precision work and launch refits, Age VII adds orbital service hulls and Vector Lift mobility, and Age VIII uses authorized fleets to service Nexus projects. Vector Lift's original wedge body adds road, hover, and, on a Meridian, powered flight modes with different reserve costs. The same hull persists through all modes; mode changes require local clearance, sufficient landing reserve, and authorized service access. [Orbital vehicle catalog](../catalog/07-orbital-and-planetary.md#deep-routes-and-local-mobility)

## Optional range use

Phase E adds a Scout Tank with a driver, traversing game turret, replaceable payload fixture, and serviced reserve. It drives as a normal manned hull, with tread, mass, visibility, wear, and towing tradeoffs. The Range Console admits authorized payload requests for marked scenarios. Later aircraft fixtures and fictional advanced effects use the same policy and presentation. All ordinary industrial, vehicle, and aerospace projects remain playable with the combat module disabled. [Combat and range operations](combat.md)

## Validation targets

Demonstrate manual cargo delivery, capped charging while a nearby line is working, fueled travel from the Motor Fuel chain, low-reserve recovery, and correct rejection of incompatible media. Exercise two drivers requesting one seat, contested docking, oversized loads, protected work zones, stuck or unloaded routes, cargo full at delivery, refit during service, and save/reload with cargo or passengers. Verify that each recovery and refill preserves one hull, one reserve, and one set of items.
