# Vehicles

**Status** — Proposed. Controls and named campaign vehicles follow the age specifications. Additional platforms are standard age content and follow the shared assembly and service rules.

## Shared vehicle model

Vehicles carry a persistent hull identity, owner and permissions, build configuration, installed modules, cargo, energy or fuel reserve, and dock state. The driver uses the same basic mount, steer, brake, park, and exit verbs across ground and air vehicles. Flight adds climb, bank, and throttle. Interfaces display a clear return budget and condition. Vehicles park and remain serviced at built destinations, creating reasons for players to connect their roads, ports, and factories.

| Facility or part | Build inputs and dependencies | Gameplay |
| --- | --- | --- |
| Assembly Bench | Mechanized assembly and common fittings | Makes Linear Actuators and Control Modules that fit conveyor equipment, vehicle controls, and recovery infrastructure. |
| Cargo Cart and Loading Bay | Proposed Mechanized option using steel chassis, a reused Workshop Shaft Assembly, and basic controls | Shift crates between loaded yards over a player-built surface route. Lock the berth and expose authorized cargo for loading or unloading via filtered ports. |
| Flight Hangar | Steel framing, supported roof or frame markers, calibrated instruments and LV service power | Assemble Survey Plane subassemblies, inspect condition, secure cargo, take flight telemetry back to the lab, and service the same craft after landing. |
| Charge Bay | Grid power and configurable transfer allocation | Refill charge from the Electrical grid. Choose a capped draw so a charging craft does not stall an adjacent factory. |
| Dock and Mooring Port | Shore-side loading and service infrastructure with lockable cargo interfaces | Anchor later workboats or service craft, and interface with the same loading and controller rules as the ground yard. |

Interchangeable categories include structure, motion, control, payload, and safety. Workshop Shaft Assemblies and Linear Actuators support mechanisms. Conductors and Basic Circuits support power and low-level control. Composite Panels reduce carried mass and extend useful cargo range. Sensor Modules feed location and condition reporting. Control Modules wrap those instruments in reusable vehicle and drone control logic. Vehicle variants modify capacity, allowed terrain and response rather than invalidating the basic parts.

## Flight and operation

The Age IV Survey Plane is assembled at the Flight Hangar from practical subassemblies such as airframe, movement system, controls and power reserve. Its panel shows speed, altitude indication, power use, route markers and cargo load. First remove freight or charge at the bay if the required departure and return reserve is unavailable. Organize a survey route with local marks in the accessible area. The server credits an ordered controlled flight, return, and service using actual craft state. Flight Telemetry becomes a reusable research input. [Aerospace Age](../ages/04-aerospace.md)

Cargo uses slots and an abstract weight allowance with visible penalties. The aircraft needs enough range to turn back and reach a safe surface. When charge runs low, it warns the pilot, reduces power demand, and provides a controllable recovery mode where appropriate. A grounded, accessible craft can be returned on land through a recovery interaction or repaired locally with common service parts. Mode changes and hazards should give the rider readable feedback and space to decide. Vehicle technologies include long-range survey, cargo airframes, industrial land haulers, watercraft, utility walkers, and game-balanced defensive vehicles. A special chassis enters development when the route, terrain or payload problem calls for it. [Robotics](robotics.md)

## Yard and route automation

A loaded and authorized dock provides a berth lock, departure authorization, cargo view, and delivery completion event. A local controller can fill a load target, reserve return stock, stop when a destination is full, and repeat a known route with capable automation. Automation enters after a player can manually drive, dock, and recover the platform. Use scheduled crate transfers in controlled facilities when a moving vehicle would add no interesting decision. Spacecraft use the Aerospace mission layer while still sharing cargo, service and recovery conventions. [Logistics](logistics.md) · [Aerospace](aerospace.md)

## State, failure, and checks

The server owns input acceptance, motion, damage, cargo, permissions, and the parked-to-active transition. A client may predict steering visuals and reconcile with server position. Report limited motion updates to viewers and model parked craft as inactive records at their docks where practical. Keep active simulation on loaded routes. For a timed remote route, represent the cargo as a durable transfer and have the destination accept it once capacity and safety are available.

A craft can wait in a dock or safe hold when its route becomes inaccessible. If a pilot disconnects, retain the original vehicle, cargo, and parked or recoverable location. Validate that a player can act on the dock or pilot seat before opening cargo, applying inputs, or commissioning a run. Reservation and transfer behavior should survive restart without copying a crate or stranding it in an unknown dimension. Tests cover two drivers requesting the same seat, docking into a contested berth, blocked cargo transfer, low charge recovery, and save/reload with passengers or cargo. [Core](core.md) · [Dependency evaluation](../DEPENDENCIES.md)

## Chassis and configurations

Use approximately three predefined hulls per major family. Each shares build inputs and a service interface, with a distinct range, cargo, terrain or work advantage. Use compatible slots for drive, energy reserve, payload, mobility and protection. A Vehicle Works, Flight Hangar, Rail Yard, Mooring Port or Orbital Shipyard exposes its supported builds. Validate the loadout at the facility and test low reserve, saturation and incompatible components before enabling the variant. Use electricity or reusable fictional fuel cartridges with a purpose-built service port. [Ground, rail and water families](../catalog/03-mechanized.md#applied-vehicles-and-worksites) · [Aircraft and rockets](../catalog/04-aerospace.md#vehicle-families-and-advanced-flight-gear) · [Flying cars](../catalog/07-orbital-and-planetary.md#deep-routes-and-local-mobility)

Orbital lift cars use original wedge silhouettes, short hover loops and dockable work profiles. Fictional defense platforms are elective presets with abstract game effects. Keep team access and terrain effects server-configurable. Maintain service and transport progression when all defense content is disabled.

## Assembly and optional range play

The [vehicle catalog](../catalog/vehicle-families.md) defines model defaults and fitted slots. Hull ID stays stable through paint, module swaps, refuelling, recovery and dock transfer. A bay displays compatibility, reserved parts and the limits of the proposed loadout. Replace only the approved part and send the removed part to its owner or a bay buffer. Run towing, berth assignment and module replacement as separate transactions with a recoverable outcome.

Tanks, attack helicopters and fighter aircraft use ordinary manual driving or flight. Range payloads are virtual scenario actions with a temporary camera and game-only effects. Apply the same owner, seat, permission and reservation checks as for other vehicle actions. Server presets cover availability, practice props, hostile mobs and allowed game modes. Default play keeps effects bounded to the range and leaves terrain intact. [Fictional range equipment](../catalog/vehicle-families.md#fictional-range-vehicles-and-payloads)

## Powered flight on the Vector Lift Meridian

The Meridian adds an atmospheric flight mode to its road and hover states. The server checks mode, clearance, permissions, payload and reserve before switching. Wheel deployment and lift lights show which mode is active. At low charge, reserve power for a controlled descent and offer a safe landing indicator. Service returns removed modules and leaves the same hull, charge and cargo record at the berth. The optional Aurora Lens Pod uses separate scenario authorization and its own recharge reserve. [Meridian build](../catalog/07-orbital-and-planetary.md#signature-orbital-projects)
