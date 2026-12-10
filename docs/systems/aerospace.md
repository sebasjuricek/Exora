# Aerospace

**Status** — Proposed. Age IV introduces flight and lunar launch. Age V adds Cinder protection and Age VI fabricates the deep-range refit for Age VII.

## Atmospheric flight and development chain

Aircraft provide a player-controlled way to survey and link distant facilities. The Composite Layup Table and Curing Autoclave make lightweight Composite Panels. The Sensor Bench produces Sensor Modules for navigation and inspection. The Assembly Bench uses Basic Circuits, Copper Wire and Steel Rods for Control Modules. The flight assembly uses control hardware and calibrated sensors as separate inputs. In the Flight Hangar, a player fits the Survey Plane with its airframe, drive, controls, sensor and Flight Battery. The nearby Charge Bay uses a Level III interface. Airframes rated for Flight Fuel can use a separate service port and reusable Flight Cartridges. [Storage](energy-storage.md) · [Fuel grading](fuel.md)

A player may fly a Survey Plane past a beacon and return for a voluntary handling test. Telemetry provides diagnostics and never grants recipes or operating permissions. Survey Drones cover loaded waypoint routes with the Drone Dock and Flight Console. They reuse sensors and control hardware. [Aerospace Age](../ages/04-aerospace.md) · [Vehicles](vehicles.md) · [Robotics](robotics.md)

## From production to launch

| Facility or craft | Requirements | Purpose and handoff |
| --- | --- | --- |
| Life Support Test Chamber | Powered station, safe entrance, fitted Exploration Suit, charged cell and Air Cartridge | Tests a real suit in a simulated exposure profile. An abort or power interruption opens the safe exit and records a failed or incomplete run. |
| Air Service Rack | Air Cartridges, accessible breathable air source, power and a compatible service port | Refills portable supply for the suit and first settlement. A local refill upgrade in Age VII installs a Pressure Window made from Selenite Glass and reuses a Life Support Module. It processes water from accessible ice or carried supplies and gives the site a second supply route. |
| Launch Pad, Flight Console and Service Port | Earlier Steel framing, Workshop Shaft Assemblies, an Industrial Controller, and a clear launch and recovery zone | Join the Hangar-built Rocket and Lander, check readiness, load the craft, and reserve return supplies. The Service Port meters Launch Propellant into reusable casings and exposes separately rated electrical charging and servicing. |
| Survey Rocket and Pressurized Lander | Starter Launch Frame, Fired Ceramic Tiles, Composite Panels, steel, gaskets and controls from Ages I–IV | Carry the player and supplies straight from the Overworld to the first lunar site. The lander provides protected accommodation, a recovery point and a return capability. |
| Habitat and Supply Beacon | Pressure Hull, Airlock, Atmosphere Controller, stock and a local power source. After local manufacture, Lens Stack, Sensor Module and Basic Circuit provide the Beacon. | Establish independent habitation and designate a receiving inventory for distinct resupply. Later docks and freight automation coordinate repeated deliveries. |
| Orbital Shipyard | Serviced orbital facility, serviced berths, fabrication and supply contracts | Assemble larger craft from existing fabrication processes and stage cargo for more distant destinations. |

The first launch uses the Mechanized Fuel Base line with an Aerospace grading unit. Fill fictional Launch Charges with Launch Propellant. Track a committed outbound amount and a protected return allocation as distinct leg budgets. Meter pad FE separately from propulsion and fit a charged Level III pack for controls and cabin service. A mission status shows propellant, facility power, charge, air and berth availability separately. Fusion Reactors, orbital solar, automation, or lunar fabrication can improve later routes from a working bootstrap. [Sizing example](fuel.md#budgets-players-can-read) · [Fusion Age](../ages/06-fusion.md) · [Orbital and Planetary Age](../ages/07-orbital-and-planetary.md)

## Mission lifecycle

1. **Stage** the craft in a compatible berth. Verify authority and seats, payload capacity, resource reserves, available destination, and the actual suit fit. Check the landed cargo manifest for the airlock and first shelter or ensure the protected cabin will support the planned survey. Show all missing requirements at the pad.
2. **Commit** departure by binding the player, craft, manifest, recipe costs and return reserve to one server-owned mission record. Closed cabins and airlocks keep the craft in the correct environment profile. Disconnect before commitment leaves the craft at the source berth.
3. **Transit** along a proposed route using a bounded mission timer and loading sequence. Orbit is a destination option rather than a required intermediate flight. The camera and particles show travel. The mission record owns the passenger and cargo outcomes.
4. **Arrive** at an available reserved berth or a validated landing site. Assign resources and passengers exactly once. If a site becomes blocked, wait in protected transit or follow the mission's valid fallback rather than creating a second craft.
5. **Explore and return** using a suit with the required fitted protection outside the lander. The player can use the preserved return charge and original landing system before constructing local infrastructure. Loaded service and transfer points may replenish later missions.
6. **Expand** with resupply schedules, cargo docks and visible delivery confirmations after a manual run works. Routine missions compare slot capacity, cargo weight, power and destination access. Workers can load manifests from filtered inventories.

A vertically integrated Age VII settlement keeps the original pad and lander. It uses an existing Electrical grid and Solar Mast to run a Field Furnace, producing Selenite Glass for local air service, optics and later exotic fabrication. The original Overworld control and fabrication lines supply spares and parts until the settlement is stable. A returning delivery that could not unload holds its cargo or heads to its designated safe fallback. [Worlds](worlds.md) · [Logistics](logistics.md)

## Longer-range operations

A Survey Satellite supports remote survey or relay services backed by power allocation. They publish route or survey data from their assigned mission and a limited service area. They use existing navigation and cargo contracts where applicable. Orbital construction combines berth modules, supplies and controller-defined facility capacity. Orbital shipyards provide sheltered fabrication and accommodation for specialized high-capacity craft. Sparse routes may work best with larger cargo buffers and scheduled departures rather than dense networks of ships.

## Authority and verification

Aerospace owns mission records and the transition from docked vehicle to active transfer. Equipment provides fit and reserve queries. Worlds provides destination validity and local habitat or exposure state. Use bounded launch-site, berth and destination checks and stable location references. Handle pre-commit abort, crash after departure commitment, unavailable destination, blocked arrival, duplicate arrival delivery, and passenger relog. Concurrent routes compete for visible reservations. Use timed jobs and loaded active locations to avoid simulating long flights or remote entities in unloaded chunks.

Test a complete first Moon round trip with Age I–IV resources. Test a blocked landing zone, protected wait, cabin evacuation or reserve return, disconnect in transit, restart during arrival, two pilots reserving one pad, and local processing fed by a distinct resupply. Verify that the duplicate or aborted deliveries cannot advance the campaign. [Architecture](../ARCHITECTURE.md) · [Progression](../PROGRESSION.md)

## Orbital exhibition service

A supplied Station Hub can advertise a timed exhibition service through a registered service satellite. The Flight Console lists an available window, authorized operators, approved arena beacon and required reserve. Use the normal station electricity buffer with a separate service allocation so demonstrations cannot draw on habitat reserves. Keep one request and one settlement receipt, and expire pending requests when the site unloads or the scenario ends. [Signature Orbital projects](../ages/07-orbital-and-planetary.md#signature-orbital-projects)
