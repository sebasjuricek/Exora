# Vehicles and road mobility

[III-D stages](PROGRESSION.md#iii-d--road-mobility) · [Serviceable fuel](PETROLEUM.md#choose-a-product) · [Flight](AEROSPACE.md) · [Elective platforms](FIELD_SYSTEMS.md)

**Planned.** Prove a recoverable Juniper Hatchback first. The existing Fuel Service Port dispenses into cans. Driving, parking claims, vehicle charging and the named models below are proposed. Use the [engineering trials](#road-engineering) to tune handling and range.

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

The proposed traction tray accepts a Level II pack storing **64,000 FE**. At **8–10 FE/t** average on a light-duty electric road route, leaving a 20% warning and recovery margin gives about **4.3–5.3 loaded driving minutes** at 20 TPS. The Charge Bay needs about 25 seconds for a full refill given an unobstructed 128 FE/t source and receiving connector, with actual refill time displayed. Acceleration, grades and towing can draw more or lower speed. Use loaded road routes to tune actual useful distance before committing those numbers.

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

The first commercial builds share two frame sizes. Offer only modules with a clear role. The **Relay Cabover** prioritizes boxed stock and yard maneuvering. The **Breakwater Service Truck** uses a longer Motor Fuel chassis, reinforced mounts and low-gear drive. Choose a rated tank, supply body or recovery winch on that one frame instead of adding three nearly identical truck models. A tanker carries a single declared compatible grade in its own tank with exact transfer accounting.

| Model | Build | Useful work and limit |
| --- | --- | --- |
| **Pioneer Loader** | Relay-derived wheeled base, fork or bucket coupler and Linear Actuators. | Moves pallets and loose stock between authorized staging points. Useful on prepared ground. Output blockage holds loads safely. |
| **Terrace Excavator** | Dedicated low-speed tracks, steel boom and reinforced actuator group. | Shapes a player-authorized quarry footprint in loaded chunks or moves aggregated stock into an adjacent dump buffer. Check permissions and avoid ore generation or probing arbitrary chunks. |

Postpone a crawler crane, extensive rail and marine catalogs, remote vehicle fleets and road networks. A later niche depends on a tested player problem. Side roads and clear yards start as ordinary Minecraft terrain, with optional Asphalt from refinery Bitumen and marked cargo or service pads for convenience.

## Road engineering

[III-D1 Vehicle Catalog & Identity](#iii-d1--vehicle-catalog--identity) · [III-D2 Vehicle Manufacturing](#iii-d2--vehicle-manufacturing) · [III-D3 Shared Vehicle Architecture](#iii-d3--shared-vehicle-architecture) · [III-D4 Service Infrastructure](#iii-d4--service-infrastructure) · [III-D5 Graphical & Audio Standards](#iii-d5--graphical--audio-standards) · [III-D6 Driving, Ownership & Fleet Gameplay](#iii-d6--driving-ownership--fleet-gameplay)

Proposed profiles and tuning below share the [fleet silhouettes](#mechanized-fleets). Build one complete Juniper before filling the catalog. One road framework, many reasons to take a particular key.

### III-D1 · Vehicle Catalog & Identity

**Marrow Vale** stamps twin oval lamp recesses into practical town cars. **Orra** wraps a single dark glass band around premium cabins. **Skyrill** uses paired fins and low scalloped sills on performance bodies. **Keld Forge** exposes replaceable corner rails and high fenders for utility. **Dovetail Works** paints an offset vertical stripe across square commercial cabs. Build original meshes, badges and audio. Compare a loaded market trip, muddy quarry run and smooth test circuit.

Tier 1 uses the light road line, 2 adds reinforced, electric or commercial service, 3 adds matched performance or industrial tooling. These are component groups. The numeric columns propose seats including driver / ordinary cargo slots, then top speed in blocks/s / loaded ticks to 80% on a dry level road **with empty cargo**. Test at 20 TPS. **L/M/H/T** mean light, medium, heavy and tracked chassis. **F/E/X** mean Motor Fuel, electric and assisted hybrid. Fit the named option in the utility slot unless cosmetic. Each row inherits the specified service and replacement bill in D2 and D4.

| Wave, maker and model | Class and drive | Seats / slots | Pace / ticks | Handling, fit, distinction and cost |
| --- | --- | ---: | ---: | --- |
| Launch · Marrow Vale Juniper | compact hatchback · 1 LF front | 2/6 | 11/48 | Tight town turns, short tail, roof basket. Cheapest runner, weak in mud. |
| Launch · Keld Forge Facet | angular EV pickup · 2 ME dual | 2/16 | 12/36 | Stepped wedge, strong grade launch, covered bed. Towing eats charge faster than Flint. |
| Launch · Dovetail Relay | cabover delivery · 2 HF rear | 2/27 | 9/75 | Flat deck, rail clamps, short nose. Best depot access, long stop. |
| Launch · Skyrill Kestrel RS | sports coupe · 2 LF rear | 2/3 | 16/34 | Balanced fastback, sport wheel set. Quick on asphalt, loose on gravel. |
| Expansion · Marrow Vale Belden | sedan · 1 LF front | 4/6 | 12/52 | Split trunk, bench trim. Stable commuting, wider turn than Juniper. |
| Expansion · Marrow Vale Reed | wagon · 2 MF front | 4/12 | 11/58 | Long roof, folding bins. Family freight, rear swing in alleys. |
| Expansion · Marrow Vale Thicket | crossover · 2 ME dual | 4/8 | 11/46 | Arched roof, gravel tires. Better field access than Reed, shorter laden range. |
| Expansion · Orra Halcyon Grand | luxury sedan · 2 MF rear | 4/8 | 14/54 | Long deck, touring suspension. Gentle cruising, slow steering response. |
| Expansion · Keld Forge Flint Trek | trail SUV · 2 MF dual | 4/9 | 10/52 | Short ends, terrain wheels and spare. Better climbs than Aster, noisier on road. |
| Expansion · Orra Aster Court | luxury SUV · 2 MX dual | 4/10 | 12/50 | Upright cabin, quiet trim. Smooth grades, large turning circle and two service systems. |
| Expansion · Skyrill Aureline S | supercar · 3 LF rear | 2/2 | 19/29 | Split buttresses, matched gearbox. High grip, low clearance. |
| Expansion · Skyrill Vanta R | hypercar · 3 LX dual | 2/1 | 21/25 | Double canopy, boost meter. Strong paved launch, expensive heat service. |
| Expansion · Marrow Vale Sedge | city EV · 2 LE front | 2/4 | 10/38 | Upright bubble, charge display. Quiet, nimble, little luggage. |
| Expansion · Keld Forge Bracken | work pickup · 2 MF dual | 2/14 | 11/54 | Exposed bed, tow eye. Field refills beat Facet far from a bay, lower launch pull. |
| Expansion · Dovetail Parcel | delivery van · 2 ME rear | 2/18 | 10/48 | Sliding slab doors, sorted bins. Enclosed routes, less bulk than Relay. |
| Expansion · Dovetail Causeway | heavy-duty cargo hauler · 3 HF dual | 2/45 | 8/95 | Long tandem body, pallet clamps. Slow turnaround, highest dry load. |
| Expansion · Keld Forge Breakwater | utility and maintenance · 3 HF dual | 2/18 | 8/74 | High cowl, tank, service locker or winch. Trades deck for specialized work. |
| Expansion · Dovetail Pioneer | construction loader · 3 HE dual | 1/6 | 6/38 | Fork mast or bucket, tight yard steering. Slow and nose-heavy when raised. |
| Expansion · Keld Forge Terrace | industrial excavator · 3 TF | 1/9 | 4/48 | Tracked, tall boom and articulated bucket. Rough ground, limited slew near walls. |

For the field fleet use the same class codes, with T on the heavy service budget. An electric Juniper fits the same L tray after its baseline trial. Collectors can order paint chips, wheel faces, fabric and trim separately. Cosmetic selection never changes collision or handling. Grade tires, tow points and loaded rails are visible and alter service cost. The [field variants](FIELD_SYSTEMS.md) inherit road anchors and wear.

### III-D2 · Vehicle Manufacturing

Set the Vehicle Works controller on the long edge of a cleared service floor. Trial a 5×8 clear pad, four corner stands and an overhead gantry at height four. A truck extension adds four cells of length. Place the controller immediately outside the midpoint of the left edge facing into the pad. Stand posts mark the four exterior corners. Center the gantry above the transverse middle row with clear air beneath. Give the driver door one extra clear cell on exit. A ghost plan marks left from the operator’s view and rotates with the controller. Check facing, unobstructed box, loaded footprint and operator rights. An aisle checklist projects missing stands and door clearance. No setter, desk, robot, special road or district required.

| Make one unless marked | Manual route and proposed direct FE | Function or return |
| --- | --- | --- |
| Controller, four stands, gantry | Bench frame + control + motor + relay, 4,800. Grid four rods + four plates for stands. Bench two frames + two actuators + drivetrain, 4,800. | Controller holds input and output custody. Stands and gantry contain no inventory. |
| Roller set, suspension pair | Two rods + four Synthetic Rubber + two plates, 2,880. Two shafts + two rods + actuator, 2,880. | Four wheels or a tracked bogie core. Suspension determines travel. |
| Axle group, track shoes | Driven Axle + suspension pair + roller set, 3,840. Four sheets + two bearings, 3,840. | Standard rolling module. T adds shoes. Heavy models add a second group. |
| Steering and brake module | Actuator + control + two panels + two Rubber, 2,880. | Steering limit, hydraulic feel and stopping rating in one service slot. |
| Road engine, electric unit | Iron Casing + Drivetrain Assembly + Bearing + two panels, 4,800. Electric Motor + coil + control + casing, 3,840. | F accepts only Motor Fuel, E needs traction pack. X fits both at a drive cradle, 4,800 FE plus a matched drive. |
| Transmission, traction tray, tank module | Driven Axle + shaft + bearing, 2,880. Lined Case + contacts + relay, 1,920. Storage Tank + two rings + two panels, 2,880. | Replace transmission with a matched drive for tier 3. Tray accepts compatible charged pack separately. Tank starts empty. |
| Shell set, passenger cabin, cargo bed | Four panels + glass + two Polymer, 3,840. Two wool + glass + circuit + Control Assembly, 2,880. Frame + grating + two rods, 2,880. | Body jig selects homologous shell profile. Cabin includes interior, harness, lights and gauges. Freight frames take a bed. |

Use A4/body jig with the same 48 FE/t ceiling. Bearing means Journal Bearing. Keep each input type on its own feed. For a hybrid cradle, combine the two finished drives and a matched drive at the bench. For H electric, use the ordinary tray and enforce the pack output limit even when requested demand doubles.

A **rolling chassis** binds a Steel Frame, axle group, steering/brake module and transmission at 4,800 FE. Add a second frame for M/H/T, second axle group for H, and shoes for T through separate 2,880 FE reinforcement passes. Dual drive adds a Driven Axle at the reinforcement pass. Tier 2/3 require a second shell set. The Works has independent chassis, shell, drive, service, cabin, bed and optional utility trays. Supply two service slots for X. Standard fit uses one cabin and no separate bed for passenger bodies. Pickups, vans, haulers and tool carriers add one bed. The second cabin on Longhouse replaces the freight extension. All fittings use the model row as a compatibility allowlist.

For the steering and cargo fixtures use these trial class defaults. Each cargo slot has a full-stack mass cap. Count occupied fraction times the profile's mass factor, with nonstackable kits counting as one slot. A fluid body adds its tank fill fraction against its rated capacity. Reject any transfer beyond the class limit. No nested loaded carriers. Empty and full field tests use the same ground and drive settings.

| Default | Front / rear axle spacing | Lock at crawl | Rated load behavior |
| --- | ---: | ---: | --- |
| L | 2.1 blocks | 32° | Softest springs. Little tolerance for towing. |
| M | 2.6 | 30° | Towing permitted with eye fitted. Reduce maximum speed by one quarter when linked. |
| H | 3.6 | 26° | Stronger braking at empty weight. Lower tilt warning threshold with a raised body. |
| T | Track contact 3.8 | Pivot at rest | Zero pivot with a deployed tool. Brake before slewing. |

Use a rear socket for a tow eye (two rods + plate), side rails (two rods + grating), or basket (grating + wool) at the bench for 960 FE each. The eye enables one rated tow. Rails secure one pallet against ordinary unloading. A basket exposes two extra slots within the same mass cap. Fit graded tires from one roller set plus two Rubber at 1,920 FE. Cosmetic trim, seat cloth and paint consume one dye or wool per change. Removed functional fittings return to a clear bay slot.

Validate variant and socket counts before first payment. Supply F tank or E tray, both for X. No charged consumable in a production recipe. Deliver at 96 FE/t maximum, 9,600/14,400/19,200 FE per tier. Earlier feeders work slowly.

**Example.** Juniper uses one standard L chassis, one shell, one cabin, one road engine and one empty tank. Select paint, preview sight lines, run fit and inspection, then fill from a can. Facet adds frame reinforcement, dual axle, second shell, electric unit, tray and cargo bed. Bring a charged Level II pack. If the preview space fills during inspection, retain **Ready · clear pad** with paid serial and parts. Recheck at placement. Cancel before binding returns escrow. After binding resolve the same serial into a hull or bay record, never both. A network may stage kits and receive a handoff receipt. Only an authorized person deploys.

### III-D3 · Shared Vehicle Architecture

Versioned profile fields include ID, chassis, collision boxes, axle and seat anchors, egress positions, service ports, module allowlist and limits, dry mass, cargo weights, surface response, curve samples, battery and fuel ratings, camera, sound and model keys. Reject impossible sizes, unknown sockets, nonpositive braking or costs and seats outside the cabin. Pin a built hull's profile revision. Apply compatible tune changes at rest. On missing definitions park in inspection mode with accessible service custody and a restore path.

~~~text
parts held → bound at Works → parked → occupied → driving → brake → parked
                                ↕                 ↓ fault
                              service ← tow / local recovery → sealed custody
~~~

- **Motion.** Integrate per loaded server tick. Consume only signed throttle, brake, steering and action edges from the current driver, with monotonic seat sequence and bounded rate. Resolve brakes before reverse. Approach target steering over six ticks, center over eight. Limit lock from the class lock at crawl to 10° near top speed. Use axle spacing and steering for turn radius, separate left/right track demand for T. Cap slope assist at low speed. No real-time catch-up on slow servers.
- **Traction.** Use tire contact samples for height, grip and spring travel. Trial friction scale 1.0 paved, .8 ordinary solid, .55 loose and .35 wet loose. Terrain wheels raise loose grip by .2 at a 10% pavement speed cost. Divide acceleration and braking by 1 + 0.5 × load fraction. Apply coast drag, slope projection, lateral grip and limited yaw. Tune dry stop from 10 blocks/s to 6 blocks on standard tires. Limit step assist to .5 blocks for low cars, 1 for utility at crawl. Airborne vehicles get no drive force.
- **Collision.** Sweep the class hull at substeps ≤ .25 block with a hard travel cap of 1.25 blocks/tick. Resolve the earliest contact, remove inward velocity, keep safe tangential motion. Treat unknown chunks as a stop before the boundary. Brake ahead of streaming limits. Deny crushing, block damage, riders in solids and automatic entity attacks. Shock above a tuned threshold adds wear once per impact with cooldown. Test corners, stairs, narrow bridges and unloaded downhill edges.
- **Consumption.** Trial L/M/H tanks at 1,000/2,000/4,000 mB and level draws .15/.30/.60 mB per active tick. T uses H service. Integrate integer thousandths, carry residual with the hull. Torque, cargo and incline scale demand. No charge while parked. E uses [traction targets](#range-and-infrastructure), H doubles draw. X uses paid FE for launch assist then runs as F at reduced acceleration if empty. Never refill by toggling modes. Insufficient reserve limits torque before movement. Coasting and braking remain.
- **Sync.** Server confirms seats, transforms, velocity, steering, surface, reserve band, wear flags and acknowledged input. Trial 10 Hz to driver, 5 Hz nearby, 2 Hz distant and parked on change. Predict steering and camera locally, reconcile from acknowledged state, interpolate observers two samples behind. Snap to authoritative safe pose after teleport or large error. After ten missing ticks cut drive and brake. Seat loss bumps session. No physics for empty parked hulls. Save pose, last safe ground, role revision and outstanding operation with the durable instance.

### III-D4 · Service Infrastructure

| Facility | First fit and use | Blocker and fallback |
| --- | --- | --- |
| Parking post and garage | Grid rod + plate + dye, label a berth. Build a roof from local stock. Pair a serial, display clearance and set handbrake. | Occupied bay offers another marker. Ordinary ground works. |
| Liquid island | Add a hose coupler (Seal Ring, contact, Service Can at 1,920 FE) to a Fuel Service Port. Lock stopped hull and transfer at the lesser allowance, trial 16 mB/t. | Wrong grade or departure closes both valves. Carry a can. |
| Charge Bay | Level II Charging Dock + relay + contacts at 2,880 FE. Lock pack, meter min(source, route, receiver). | Show limiting segment and time remaining. Swap a rated spare at rest. |
| Repair and trim bay | Two stands, service jig and a bench. Choose fault or swatch, stage replacement and confirm removed module slot. | Preserve contents, paint and energy on rejection. Patch a light impact with steel and a shaft in a hand kit. |
| Recovery skid | Frame, two actuators and drivetrain, 4,800 FE. Attach only to an authorized, stationary, unoccupied vehicle. | Loaded path, one tow, low speed. Park both at last safe poses on separation. No remote summon. |
| Loading dock and fleet depot | Buffer Crate + two rods + relay at 1,920 FE for a dock. Pair posts and one Control Assembly with a dock for a depot, 3,840 FE. | Hold brakes through actual transfer. Close after acceptance or retain balance. Manual trunk access stays available. |

A stopped, empty-crew hull permits repair. At 50% condition warn and identify the affected module. Below 20% limit torque. At zero disable drive and preserve braking. Replacement restores only that part. Never reroll fitted wear by packing. Breakwater can take the skid, a service bed or a 4,000 mB single-grade sealed tank made with the ordinary tank module. Its carried fluid remains separate from fuel. Match actual paid movement at both ports.

Use a bed and two actuators for a Pioneer fork or bucket. A Terrace boom adds two frames, two actuators and a matched drive. Fit at Works for 4,800 FE each. Preview one licensed cell or pallet and destination. Immobilize the base while working. Debit a service action (trial 200 FE or 4 mB) on accepted move. For terrain work require ordinary dig rights, permitted block, actual drop capacity and loaded reach. Skip containers, ores, claims and living occupants. Stop before a full bin. No automatic resource search.

### III-D5 · Graphical & Audio Standards

Set wheels under actual contact points, leave turning and compression clearance, paint the underside at visible angles. Trial L envelope 1.7×3.4 blocks, M 2×4, H/T 2.6×5.6. Adjust to measured cabin occupancy before authoring detail. Show mirrors, both lamp clusters, readable wheel wells, driver wheel, passenger space, functional bed and latch. Brake lamps follow accepted braking. Separate paint mask, exposed frame, rubber, opaque cabin and one sorted glass pass. Dents are replaceable panels keyed to condition bands. Use [production budgets](ART_AND_UX.md#mechanized-production) for the fleet.

~~~text
[Seat 1 · Drive]    8.4 blocks/s     D     traction ▰▰▱
Motor Fuel 264/1000 mB      Return low at 20%     bed 4/6
[Brake] [Park] [Look back]                   left tire worn
~~~

Interior, chase and stationary inspection views share a swept camera boom. Retract at walls, fade near roof geometry, offer fixed horizon, reduced shake, remappable controls and text equivalents for sound. Blend F idle, load and coast by demand, E inverter and tire roll by speed. Crossfade surfaces. Suppress startup repeats on join. Test a rear passenger, dark garage, reversing, muted indicators and narrow FOV.

### III-D6 · Driving, Ownership & Fleet Gameplay

Inspect the plate at Works, claim, fuel, board and choose driver or passenger. Hold brake to start, release park, steer, stop at a depot and shift cargo. Park, dismount to a checked side, then share or service. If both exits fail, offer safe alternate positions and a supervised recovery. Never strand a disconnected player inside geometry.

A key references serial, grant ID and role revision. Server checks owner, driver, passenger, cargo, service and dispatch separately. A shared driver cannot sell, withdraw or pack the vehicle. Grant temporary use at the post, revoke at hull or depot, brake on lost rights. First valid driver wins. Transfer title only parked, unoccupied, unreserved and accepted by both parties. Revoke keys, recheck claims and keep an audit receipt. For loss, display last permitted loaded position. Recover at the actual hull with Workshop Hammer once cargo, active links and riders clear. Fuel, installed modules and condition travel with one sealed record.

Fleet view lists permitted hulls by post, last report age, charge or fuel, load and next service. Send a load list to a berth, confirm actual loading and let a player drive. An offline truck remains parked. Retry only undelivered quantities. Compare two short van trips with one Causeway run including turnaround, reserve and unloading time. Retain distinct niches after testing rather than making the most expensive key universally best.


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
