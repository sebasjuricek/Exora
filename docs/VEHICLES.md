# Vehicles and road mobility

[III-D stages](PROGRESSION.md#iii-d--road-mobility) · [Serviceable fuel](PETROLEUM.md#choose-a-product) · [Flight](AEROSPACE.md) · [Elective platforms](FIELD_SYSTEMS.md)

## Drive the installed fleet

[Vehicle Works](../src/main/java/exora/vehicles/VehicleWorks.java) · [RoadVehicle](../src/main/java/exora/vehicles/RoadVehicle.java) · [Driving profiles](../src/main/resources/data/exora/vehicle) · [FleetTest](../src/gameTest/java/exora/vehicles/FleetTest.java)

![Juniper, Kestrel, Facet, Relay and Bastion outside the shop](images/age-iii-fleet.png)

At the Assembly Bench, make [Running Gear](../src/main/resources/data/exora/recipe/mechanized_assembly/running_gear.json) and a [Road Chassis](../src/main/resources/data/exora/recipe/mechanized_assembly/road_chassis.json). Power [Vehicle Works](../src/main/resources/data/exora/recipe/mechanized_assembly/vehicle_works.json) with 2,400 FE. Leave a clear 3×3 pad two blocks high centered three blocks in front of the open lift. Support the center. Use an empty hand for the bill and crouch-use to cycle. Hold a chassis and keep the whole fitting in one inventory slot. Use the Works. A blocked bay retains parts and FE.

| Design | Additional fitting | Reserve and cargo | Driving decision |
| --- | --- | --- | --- |
| Juniper Hatchback | 1 Driven Axle | 1,000 mB, 9 slots | Economical first car. |
| Kestrel RS | 2 Drivetrain Assemblies | 1,000 mB, 9 slots | Fastest on paving. Low clearance and poor dirt grip. |
| Facet Pickup | 2 Electric Motors | 32,000 FE, 18 slots | Use a charged Portable Battery, including Level II. Good dirt traction. |
| Relay Cabover | 2 Steel Frames | 1,000 mB, 27 slots | Largest hold. Allow braking space and a broad turning circle. |
| Bastion Guard Carrier | 4 Guard Plates | 1,000 mB, 18 slots | Optional armored transport. Reduced impact wear. No targeting system. |

1. Use a Motor Fuel Service Can on a parked combustion vehicle, or a portable pack on Facet. Only the accepted quantity transfers. Drive with empty-hand use. W and S accelerate, brake against motion and reverse. A and D steer. Dismount to park. The action bar shows speed, reserve, hull and occupied slots.
2. Crouch-use empty-handed to load or unload. Each occupied slot lowers acceleration and top speed. Apply dye to paint. Use a Steel Ingot to restore up to 40 hull points. A broken-down vehicle can still be repaired or recovered.
3. Empty the hold and use the Workshop Hammer on the parked body. The Vehicle Cradle carries the model, finish, damage and energy. Use it at a clear Vehicle Works to redeploy without another build fee. Treat a cradle as valuable transferable stock. Deployment assigns the operator. A live vehicle accepts its owner and server operators.
4. The server integrates one driver, terrain, grade-specific fuel, collisions and steering. The vehicle stops at unloaded boundaries. No new ore, road designation, factory or combat milestone is required. Tune movement via the pack profiles. Seats, cargo dimensions and reserve types are stable code contracts.

## Expansion targets

**Planned and proposed** below. Passenger seats, automated bays, extensive service networks and collector variants are outside the installed fleet. Descriptions of named vehicles below include future options.

## Build, drive and own

1. **Build.** Use the Vehicle Works and an adjacent cleared footprint. Supply a chassis, driven axle or tracked assembly, controls, finished panels, wheels or tracks and an appropriate drive. The panel previews part compatibility, seats, rated load and service requirements. Manufacturing holds parts and output placement once, then yields one durable vehicle.
2. **Service.** Fit the specified Motor Fuel tank, reusable grade-specific container or electrical traction pack. Use a Fuel Service Port or Charge Bay with the suitable connector. Service or fill in a reachable setting using a field pack or approved container when a full depot is unavailable. The vehicle reports actual fuel and FE separately, plus current reserve and the reason driving or service is blocked.
3. **Drive.** Use familiar steering, throttle and braking. Physical traction and clearance make surface and vehicle choice observable. Ordinary clear Minecraft terrain supports the route. Asphalt can help durability of a built route's surface and predictable handling. No specific road or garage registration is required. The vehicle stays useful with automatic logistics disabled.
4. **Park, customize and recover.** Use one logical vehicle identity in motion, parked, at the bay or under recovery. Offer paint, wheel appearance and a small set of reviewed functional options. A charged spare, compatible cartridge, maintenance kit or authorized tow saves the same hull and cargo. Avoid constant service timers. Reserve wear for observable heavy operation or damage, rather than a daily reset chore.

Start with the Juniper Hatchback for passenger transport. Compare the Facet electric pickup and Relay Cabover for utility and freight after proving the first road vehicle. Offer representative sedans, sports coupes, collector cars and SUVs after these share assembly, road handling, cargo and service. A small construction branch adds a loaded-area loader and excavator. Rail and marine expansion require their own compelling use case. A later exotic ground or flying craft fills a new capability, leaving regular automobiles useful.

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

The proposed Level II traction pack stores **64,000 FE**. At **8–10 FE/t** average on a light-duty electric road route, leaving a 20% warning and recovery margin gives about **4.3–5.3 loaded driving minutes** at 20 TPS. The Charge Bay needs about 25 seconds for a full refill given an unobstructed 128 FE/t source and receiving connector, with actual refill time displayed. Acceleration, grades and towing can draw more or lower speed. Use loaded road routes to tune actual useful distance before committing those numbers.

Tune a routine light Motor Fuel fill for roughly **4–8 loaded driving minutes**, varying by model, carried mass and terrain. Short fill and long actual use should feel worthwhile. A large truck spends more per loaded tick but carries more. Fuel, charge, peak outlet and average consumption are separate figures. Airframes display flight time under load and descent reserve. A high-rated interconnect cannot make a low-rated pack supply more FE/t. Match attachment, pack and bay ratings and offer earlier power as useful slow charging where compatible. [Fuel](PETROLEUM.md) · [Energy storage](ELECTRICAL.md#storage-levels)

Age IV frame, power, controls and sensors reuse the same configuration and service contracts. A clear field gives basic propeller planes room to take off and land. Rotorcraft use a cleared approach around the rotor volume. A larger airframe checks its actual departure clearance and approach length. The Flight Hangar supports construction and service, and rockets have a launch and return mission record with physical service readiness. No airport registration is required. See [Aerospace](AEROSPACE.md).

## Applied and advanced use

Construction work is scoped to a local, visibly marked, owner-authorized site with a reachable collection buffer. A loader can move a reserved pallet or loose stock. An excavator can modify approved ordinary terrain and obey protection. Use Robotics expedition logic for mineral extraction rather than construction equipment. Later flight adaptations can share cargo and servicing with vehicles. Vector Lift Meridian adds a real new road, hover and atmospheric flight transition that checks clearance, compatible parts and remaining power. Optional game-only range builds use the same durable ordinary hull service and removal behavior. [Robotics](ROBOTICS.md) · [Field Systems](FIELD_SYSTEMS.md)

Validate one routine drive-load-unload-recover loop with two players, one drive-controller test per movement class, one failed attach with full output, and one parked or disconnected restart. Test blocked route and scarce reserve with the source inventory and vehicle intact. Show performance under representative cargo and ordinary traversable terrain, including a low-TPS case. See [architecture](ARCHITECTURE.md).

## Mechanized fleets

### The first three

All three use the **Vehicle Works** and an adjacent clear footprint. Steel and an interchangeable drivetrain family keep their recipes approachable. Phase III-D builds these first, tests their actual handling and service loops, then adds the rest of the collection from shared tooling.

| Model | Role and silhouette | Shared build and differentiator | Why drive it |
| --- | --- | --- | --- |
| **Juniper Hatchback** | Economy passenger compact with a rounded five-door body, inset rectangular lamps and upright rear glass. | Light steel frame, compact Motor Fuel drive, common axles and rubber tires. Optional electric fitting once the shared tray works. | Low running cost, two player seats, a small trunk and easy turns. Limited acceleration and off-road traction. |
| **Facet** | Electric utility pickup with a clipped nose, stepped cab, faceted side panels and an open or covered cargo bed. | Reinforced frame, industrial motor, Level II traction pack tray and cargo rails. | Good towing launch, useful bed and distinctive look. Grades or heavy trailers reduce return range. |
| **Relay Cabover** | Commercial flatbed with an upright forward cab, exposed chassis behind it and short loading deck. | Truck frame, high-torque Motor Fuel drive, locking bed rails and heavy tires. | Hauls more than the Facet and loads easily at a depot. Seats two, corners slowly and uses more fuel loaded. |

### Collectible road cars

Use the same driven entity and role profiles. Established sports car, executive saloon and luxury off-road categories inform proportion and character, with original body panels, glazing, lights, grille motifs, trim, sound and names. Maintain asset provenance. The Facet belongs to the recognizable angular electric pickup category and has its own proportions, fascia and cab plan. Paint, wheel style and one or two compatible options are enough for ownership and collecting. Cosmetic work leaves the underlying stats unchanged. Rated tires or a tow point carry the stated tradeoff.

| Model | Category | Distinct model and assembly choice | Handling and reason to own it |
| --- | --- | --- | --- |
| **Halcyon Grand** | Luxury sedan | Long four-door profile with a stepped rear deck, stacked horizontal lamps and adjustable touring suspension. | Four seats, steady cruising and a smooth ride. Less nimble than the Juniper. |
| **Kestrel RS** | Sports coupe | Compact fastback with rounded quarter panels and a separate lower intake. Tuned Motor Fuel drive and balanced axle kit. | Agile, easy to recover from a slide, seats two. Small trunk and modest top speed among performance cars. |
| **Aureline S** | Supercar | Low mid-cabin profile with split flying buttresses and swept side intakes. Lightweight panels and a precision gearbox. | Fast acceleration and high paved-road pace. Stiff setup and limited rough-ground grip. |
| **Vanta R** | Hypercar | Long-tail double canopy, flat front winglets and recessed tail lamps. Precision Hybrid Drivetrain and lightweight body fittings from the same age's line. | Strong launch and high speed under good traction. Increased servicing and reserve demand. Poor cargo and rough-terrain utility. |
| **Flint Trek** | Off-road SUV | Tall three-box body, short ends, external spare carrier and split square lamps. Reinforced suspension and terrain tires. | Climbs and crosses uneven ground confidently. Heavier steering and lower paved-road speed. |
| **Aster Court** | Luxury SUV | Upright long cabin with stepped beltline, wide slab door skins and a blade-shaped grille. Four-seat comfort package and tuned all-terrain suspension. | Passenger and light expedition loadout with good visibility. Larger turning circle, higher cost and less rock clearance than the Flint. |

### Commercial and construction

Two primary commercial chassis suffice at first. Offer only modules with a clear role. The **Relay Cabover** prioritizes boxed stock and yard maneuvering. The **Breakwater Service Truck** uses a longer Motor Fuel chassis, reinforced mounts and low-gear drive. Choose a rated tank, supply body or recovery winch on that one frame instead of adding three nearly identical truck models. A tanker carries a single declared compatible grade in its own tank with exact transfer accounting.

| Model | Build | Useful work and limit |
| --- | --- | --- |
| **Pioneer Loader** | Relay-derived wheeled base, fork or bucket coupler and Linear Actuators. | Moves pallets and loose stock between authorized staging points. Useful on prepared ground. Output blockage holds loads safely. |
| **Terrace Excavator** | Dedicated low-speed tracks, steel boom and reinforced actuator group. | Shapes a player-authorized quarry footprint in loaded chunks or moves aggregated stock into an adjacent dump buffer. Check permissions and avoid ore generation or probing arbitrary chunks. |

Postpone a crawler crane, extensive rail and marine catalogs, remote vehicle fleets and road networks. A later niche depends on a tested player problem. Side roads and clear yards start as ordinary Minecraft terrain, with optional Asphalt from refinery Bitumen and marked cargo or service pads for convenience.

## Later fleets

Aircraft and spacecraft use [flight and launch services](AEROSPACE.md). Orbital configurations also require [site support](ORBITAL_AND_PLANETARY.md). Keep vehicle identity and recovery consistent across modes.

| Model | Category and first materials | Distinct flight or collection role |
| --- | --- | --- |
| **Survey Plane** | IV electric propeller starter. Aircraft Frame, Flight Drive, controls, sensor and Level III Flight Battery. | Accessible two-seat flight, optional survey sample, room for a spare battery or probe rack. Its reserve warns and supports a descent. |
| **Reedwing** | IV bush propeller plane. Reinforced low-speed kit and Flight Fuel drive option. | Shorter safe approach and a sturdy gear set for rough fields. Less speed and payload than the Survey Plane's larger relatives. |
| **Tern Utility** | IV civilian helicopter. Rotor Hub, compact airframe, controls, Level III Flight Battery or compatible Flight Fuel drive. | Point landings, tower inspection and a light sling or passenger fit. Hover draws more reserve than forward travel. |
| **Cirrusline** | IV private jet. Lightweight panels, heat-rated jet drive, controls, rated Flight Fuel tank. | Fast travel for a small group and a distinct cabin finish. Clear approach needed, with little freight room. |
| **Cloudbridge Airliner** | IV commercial passenger aircraft. Reinforced floor, heat-rated drive, multi-seat cabin and Flight Fuel service. | Carry players on longer routes. No NPC administration or fares. More space for takeoff and higher cost than the private jet. |
| **Cairn Freighter** | IV cargo aircraft. Reinforced floor, cargo rails and large Flight Fuel tank. | Hauls crates from one real inventory to another. Load weight limits runway flexibility, climb and endurance. |
| **Survey Drone** | IV light electric rotorcraft. Drone Dock, small Level III pack, sensor and controller. | Site observation or small supply run over loaded waypoints. Returns to recharge and export observations. |
| **Survey Rocket and Pressurized Lander** | IV lunar program. Launch Propellant, Starter Launch Frame, Level III service pack, seals and controls. | Take a protected first Moon round trip. Keep return propellant, pad FE and air separate. Fit Cinder and later deep-range kits on the same reusable craft. |
| **Cargo Launcher** | VII freight configuration with a deep-range Launch Assembly and pressure-safe cargo collar. | Resupply an established destination. Trades cabin volume for freight. |
| **Crew Shuttle** | VII orbital configuration with a Docking Collar, pressurized cabin and backup air tray. | Carries additional crew and emergency spares. Consumes more service capacity. |
| **Vector Lift Meridian** | VII signature road, hover and atmospheric-flight build. Nacre frame, composites, Field Coils, retracting wheels and matched Level VI packs. | Switch mobility modes at service points, fit a light survey rack or locker and customize paint and wheels. A distinct changing mode earns the project, with no conventional car tier ladder. |

## Other transport

Deferred design space. If future playtests find a real transport problem remaining after road vehicles, pipes and spacecraft, prove one local rail or marine role. Keep the work optional and reuse the existing cargo and service contracts. See [vehicle families](#mechanized-fleets).
