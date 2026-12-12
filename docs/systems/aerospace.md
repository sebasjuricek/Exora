# Aerospace

**Status: Proposed.** [Age IV](../ages/04-aerospace.md) introduces accessible regional aviation and a first lunar sortie. [Age V](../ages/05-atomic.md) adds Cinder protection and [Age VI](../ages/06-fusion.md) fabricates a deep-range refit for [Age VII](../ages/07-orbital-and-planetary.md). The Survey Plane and the Survey Rocket share materials and service ideas, but answer different needs.

## Fly nearby

The Composite Layup Table and Curing Autoclave provide light or heat-rated structure, the Sensor Bench supplies calibrated modules, and the Assembly Bench builds reusable controls. Flight frames and drive families fit compatible aircraft on one **Flight Hangar**. The first hangar needs a clear footprint, a powered assembly and service interface and room to exit. Optional adjacent pads, airfields, parts racks and beacons improve convenience. A basic airframe can depart or land on clear grass. Larger jets need a longer unobstructed approach and helicopters need local rotor clearance. Use model preview and an obvious blocked-path message so players can judge whether a site works.

Controls prioritize easy manual takeoff, turn, climb and safe landing: simple throttle and brakes, assisted pitch, landing assist, reserve warning, instrument and cargo weight readouts. Choose mouse and keyboard equivalents and a controllable descent to resolve low power. A damaged or landed aircraft can be recharged, serviced or towed with its own serial and cargo. The **Survey Plane** uses a removable Level III Flight Battery. At a provisional 14–28 FE/t mean draw from a 256,000 FE pack, 20% reserve gives about 6–12 active minutes at 20 TPS. Preview loaded conditions and tune the range by flight profile, not just inventory capacity. [Vehicle state](vehicles.md) · [Storage ratings](energy-storage.md)

Piston aircraft, rotorcraft and jets use their relevant movement profile, models, seats and payload limits. The fueled variants use typed **Flight Fuel** from the Age IV Fuel Finisher, plus auxiliary electrical service where specified. A player can choose passenger transport, short landing strips, hovering, or travel with a heavy load. Land and approach requirements are physical gameplay limits, with no runway licenses or airport administration. Stage aircraft collection after one complete propeller, rotor and jet loop proves the shared framework. [Fleet catalog](../catalog/vehicle-families.md#aerospace-and-orbital-fleets) · [Fuel system](fuel.md)

A Survey Beacon is optional guidance. Sensor observations and a flight log can report height band, rate, condition, actual reserve and environmental information to an authorized terminal or later instrument. Survey Drones reuse these controls on bounded loaded routes. They schedule an energy reserve and receiving capacity, can return on cancellation if the loaded airspace permits, and can recover after a safe landing. Sensors and observations enable practical comparison and processing; a flight log does not unlock assembly or destinations. No space hardware is needed to begin atmospheric flight.

## Stage a first launch

| Facility or craft | Requirements | Purpose and handoff |
| --- | --- | --- |
| Life Support Test Chamber | Powered station, accessible entrance, fitted suit and relevant live air and energy readings. | Optional guided equipment test. Opens the safe exit on abort or power interruption and reports what failed. |
| Air Service Rack | Breathable air, energy, reusable Air Cartridges and compatible service port. | Refills the starter suit. A later lunar refill upgrade uses a Pressure Window made from Selenite Glass and a Life Support Module to process accessible ice or carried water. |
| Launch Pad, Flight Console and Service Port | Steel frames, shafts, Control Modules, metered FE, a clear local site and rated grade connectors. | Stage the craft and verify exact propellant by leg, fit, air, handling FE, cabin reserve and available destination. |
| Survey Rocket and Pressurized Lander | Earlier steel and ceramics, composites, seals, controls, rated service pack and reusable Launch Charge casings or tank. | Travel to the Moon and back with a refuge cabin and protected return amount. Later kits reuse the original control and hull record. |
| Habitat and Supply Beacon | Pressure Hull, Airlock, Atmosphere Controller and a local power source. A later beacon uses glass optics, a Sensor Module and a circuit. | Add stable habitation and a receiving buffer for genuine resupply once a manual return works. |
| Orbital Shipyard | Serviced berth, fabrication hardware and stocked construction inventory. | Assemble larger craft and stage cargo for more distant destinations where the project needs it. |

The Age III refinery routes Motor Fuel to the Age IV Fuel Finisher that makes **Launch Propellant** in a separate recipe from Flight Fuel. Rate declared route, payload and reserve in game terms. Stage the outbound amount independently from the protected return amount, meter staging FE separately and require a compatible Level III service pack for controls, cabin and recovery. Each constraint gets its own displayed readiness item. Prototype a light starter manifest with a 64,000 FE pad budget and 1,000 mB of Launch Propellant allocated to each leg. These game quantities are provisional. Verify one equipped player can depart and return while keeping the emergency reserve untouched during routine staging. [Launch sizing](fuel.md)

## Mission lifecycle

1. **Stage.** Bind a protected craft and passenger fit at a compatible berth. Check current destination and compatible capacity. The first mission requires a safe cabin and fitted vacuum protection for time outside.
2. **Commit.** The server owns one record for passengers, actual craft, amounts, payload and protected return. A pre-commit abort returns stock. A committed departure reserves its outcome even if a player disconnects.
3. **Transit.** A bounded game timer and audiovisual sequence represent travel. Spaceflight does not require continuously simulated movement through unloaded chunks or an intermediate orbital achievement.
4. **Arrive.** Assign the same hull, inventory and passenger state to one validated landing location. If the arrival site becomes blocked, retain the intact craft in safe transit, select a verified fallback or offer protected return.
5. **Explore and return.** Sample Selenite Regolith and optional readings near the cabin. Return with the existing paid reserve. Later runs add receiving buffers and new destinations. The original craft remains serviceable.
6. **Expand.** Grow from the Moon cabin to protected industry: a Field Furnace, Selenite Glass for optics and air service, and isolated habitat loads. Fusion and orbital infrastructure support longer legs and larger manifests; imports and local manufacturing remain complementary.

A larger launch fleet may include crew and cargo variants once protected transfers settle exactly once. Orbital satellites supply measurements or relay functions within a defined service envelope, rather than unlocking routes. A prepared destination can hold freight safely or direct it to a declared fallback if receiving storage becomes full. [Worlds](worlds.md) · [Logistics](logistics.md) · [Science](science.md)

## Authority and verification

Aerospace owns aircraft dispatch and mission records; Vehicles owns atmospheric driving state, Equipment provides fit and air services, Worlds supplies environment and destination checks, and Energy and Logistics settle their actual reserves. The client renders controls and launch effects from accepted state. Expose snapshots for instruments and automation without letting a read-only preview mutate stock. Headroom, flight time under load and air are separate measurements. Ship a working first lunar round trip before adding satellites, automatic freight, deep-range variants or optional armed aviation.

Check ordinary field takeoff and landing, closed versus blocked Hangar, capped charging with prior-age generation, wrong fuel grade, reserve descent, blocked landing fallback, flight and transit reconnect, permission refusal, two dispatches claiming one pad, and restart during arrival. Check that the first mission reaches the Moon on Ages I–IV materials and settles each passenger, hull and cargo manifest exactly once. [Architecture](../ARCHITECTURE.md)

## Orbital exhibition service

A supplied Station Hub can offer a timed exhibition service through a service satellite. The Flight Console displays an eligible window, authorized operators and the reserve of the optional scenario fixture. Keep that reserve separate from habitat and civilian mission budgets. A pending request expires with site policy, unload, or scenario close and has a single settlement receipt. [Optional combat and exhibition](combat.md#advanced-branches)
