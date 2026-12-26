# Age VII · Orbital and Planetary

[Progression and dependencies](PROGRESSION.md#ages-iv-to-viii) · [Products](#products) · [Scope](SCOPE.md#vehicles-science-and-exploration)

**Planned age.** The following build details, ratings, variants and operating trials are **proposed**. Carry forward earlier items at their actual capabilities. No completion flag grants access.

Deep-range parts, sealed transport and carried reserves support these expeditions.

The player becomes an expedition engineer. The first industrial expedition leaves a known home grid, carries a finite manifest, and turns a dangerous site into a dependable second factory. The repeatable loop is plan a route, pack supplies, travel, establish protection, process local resources, and ship the parts or supplies that each site makes best. Orbit, asteroids, stations, and other planets add choices once this loop works on the Moon.

## Progression

### VII-1 · Deep routes and habitat preparation

Mount the VI Launch Assembly on the IV Survey Rocket and reuse the Pressurized Lander. Fit the Expedition Powersuit for Nacre’s cold environment. Use a steel tool on its first marked Nacre Mineral deposit, then carry it home. Process it with steel and Field Ceramic at the Industrial Furnace to make **Nacre Alloy**. The Phase Powersuit and Prism route kit use the alloy. Both routes use marked beacons and independent return reserves.

Manufacture Pressure Hull, Airlock, Atmosphere Controller, Survey Instrument and Solar Mast from their physical ingredients. Return to the established lunar beacon with the starter Exploration Suit or a physically rated higher frame, charged Flight Batteries, air and the shelter kit. Pack steel, Field Ceramic and Basic Circuits for the Field Furnace. The console keeps return and emergency reserves separate. Carried charge can finish the first habitat trial and furnace batch in darkness.

### VII-2 · Safe Shelter

The hand-held Survey Instrument, made from a Sensor Module and a Basic Circuit and powered by a rechargeable Battery Cell, reports pressure, temperature risk, gravity class, and sky exposure. Each reading offers a practical building cue. Low pressure requires a sealed boundary, difficult thermal bands increase suit or habitat demand, and reduced gravity changes movement and vehicle handling.

1. Enter the Lander to recover energy and replace Air Cartridges. Its small cabin supplies a safe staging room while building. Set a distinct outdoor route to the Airlock and keep a charged reserve in the cabin.
2. Enclose a room with Pressure Hull and Airlock blocks. Use Field Ceramic and Composite Panels for the pressure shell and a Seal Kit for replaceable door seals. The Atmosphere Controller uses power and installed Air Cartridges to fill a bounded room. It displays room capacity, leaks, pressure, and backup time. A charge or air shortage drops the warning level before automatic safe shutdown.
3. Unpack the Solar Mast, made from Age II electrical parts and Age IV sensors, and connect it through earlier wiring and storage. The Atmosphere Controller accepts the carried Flight Battery in its service slot and can start in the shade or during darkness. The Aerospace design supplies that battery and its charger. Solar output depends on sky access and the destination's daylight cycle. A second mast or a stock of charged Flight Batteries keeps the habitat operating through longer interruptions. A Battery Bank may replace manual battery exchanges.
4. Demonstrate one stable occupied pressure cycle and a successful Airlock operation at the same site. Safe interior rooms support normal player movement and suit servicing. An Exploration Suit with fitted life support is required outside the pressure boundary.

Habitat volume is a build constraint the controller can explain. Larger settlements connect independent sections with Airlocks. Opening an internal service door or detaching a cable reports the affected section. The sealed Lander remains the first fallback shelter.

Level VI expedition banks, carried packs and habitat reserves let a settled site ride through weak solar windows and receive measured power. Keep the first shelter capable of starting on the carried Aerospace Flight Battery. Use a rated bridge with older sources, and prioritize environmental services before freight or charging. [Storage](ELECTRICAL.md#storage-levels)

### VII-3 · Local Industry

The starter biome exposes a guaranteed accessible selenite deposit within the landing area's exploration range. Mark a route on the map, collect regolith with a standard iron pickaxe or an Age VI tool, and bring it back to the shelter.

- Install a powered **Field Furnace** consisting of a Steel frame, a Field Ceramic lining, and a Basic Circuit. Feed it Selenite Regolith to make **Selenite Glass**. The furnace accepts standard electrical service delivered from the habitat grid or a dedicated circuit and can run in an unpressurized machine bay. Its recipes also fuse cracked Selenite Glass back into usable glass and perform a subset of earlier heat processes at remote sites. Confirm the glass recipe ran at the Moon site.
- Make a **Pressure Window** from Selenite Glass and Seal Kits. Its sealed transparent face works in a habitat or vehicle. Fit a **Lens Stack** made from Selenite Glass and a Sensor Module to improve survey arrays, relay optics, and flight beacons.
- Upgrade the **Air Service Rack** with a Pressure Window and an Aerospace Life Support Module. Supply carried water or melt locally gathered ice in the Field Furnace's attached fluid port. Use electricity and recovered empties to fill Air Cartridges. The first shelter can operate on its carried stock. This upgrade extends operations and lowers resupply weight.

Power the furnace on a separate branch with circuit priority where protection is needed. A factory outage should stall the furnace while the habitat stays on its reserved service. Keep furnace output chests accessible and use earlier filtered belts or robotic jobs to take fresh glass to the window and optics benches. Store intermediate stocks locally so mined regolith remains useful even when no launch is scheduled.

### VII-4 · Off-world restock

Use a **Supply Beacon** from a Sensor Module, Lens Stack, and Basic Circuit to designate the habitat's receiving inventory and display route availability. Establish a documented subsequent Overworld-to-Moon delivery with the same site. Dock with enough empty receiving capacity and complete the unload. A piloted round trip satisfies this step. Scheduled Freight automates the delivery with a Cargo Capsule.

A safe shelter, local glass production and a restock make a usable off-world site. The Prism expedition supplies Prism Crystal. The same habitat, power and docks can support a stellar exporter.

## Infrastructure and constraints

| Facility or route | Inputs, operation, and use |
| --- | --- |
| Launch Pad, Flight Console, and Service Port | Earlier industrial parts form a pad with route status, discrete load operations, refuelling, charging, and maintenance. Fitting uses the same shared component families as aircraft. Travel readiness reports each missing service. |
| Survey Rocket and Pressurized Lander | The IV starter vehicles take VI deep-range launch and service parts for a reusable vehicle with limited payload, separate return reserve, passengers, and a cabin. Service with power and Seal Kits after the indicated service interval. |
| Habitat and Air Service Rack | Hull, doors, powered Atmosphere Controller, and Air Cartridges manage the safe boundary. Windows, local water, and pressure monitoring expand jobs longer than the starter trip. |
| Solar Mast and grid | Local sky supplies generation, previous battery and converter designs buffer it, and circuit priority protects life support. Power Meters show supply and demand even when there is no network link home. |
| Field Furnace and surface survey | Local ore surveying exposes resources by terrain category. Iron hand tools work from the start. Powered remote smelting converts selenite into pressure and optical parts. |
| Supply Beacon and route manifests | Local queues store known shipment and capacity state. Drivers or ordered freight unload consignments through authorized ports. Receiving a crate acknowledges it once and resumes only under the expected site and owner. |

The flight lifecycle runs from packing to a committed departure, then arrival and unload. Before departure cancellation releases reserved cargo and charge. After commitment a server-owned manifest holds the exact items and vehicle state until delivery or recovery. A blocked dock holds the manifest for retry and preserves receiving inventory. The same rule applies when a player disconnects or logs in to a different server tick. When the destination is unloaded, unattended freight waits in transit for a receiving dock to become available. First piloted trips can use the explicit travel transition to load the destination landing area.

A stranded pilot can use a clearly marked recovery service at the Lander or Supply Beacon after destination safety checks. The rescue returns eligible players to a previously authorized safe shelter. The stranded vehicle and cargo remain tied to one salvage or pending shipment record. Expired Air Cartridges give staged visual and audio warnings, and the cabin or habitat gives a reliable re-entry target.

## Additional equipment

One receiving berth, one power buffer and one local production line suffice for an initial outpost. Add optional infrastructure where it helps the expedition. Introduce survey drones and remote service after landing, shelter and return work independently.

| Application | What the player builds |
| --- | --- |
| **Orbital Surveying** | Fit Lens Stacks, a Control Module, and charged batteries into a Survey Satellite. The Flight Console uses its pass windows to reveal orbit transfer routes and scan asteroid targets. A Station Hub with Pressure Hull, an Airlock, a Docking Collar, and arrays becomes a pressurized transfer point. The first transfer brings a pressurized starter cabin and its reserve from a prior surveyed site. |
| **Asteroid Prospecting** | A satellite survey helps locate safe approaches to the **Talus Belt**. Bring a Survey Instrument and portable shelter to an anchored transit point. Hand-mine exposed nickel-bearing stone or use an approved expedition profile from a supplied site. The latter draws from an enduring regional resource at a capped rate. There is no ground path or forced chunk loading. Process it in the Field Furnace to recover **Nickel Concentrate**. An Industrial Furnace combines the concentrate with Steel to make **Nickel Alloy**, a durable substitute in heavy drive housings and cold-zone machine casings. |
| **Scheduled Freight** | Pair Supply Beacons, build a Cargo Capsule from pressure-safe framing and a cargo module, and configure cargo reserves and landing schedules. A request fills only the available receiving quota. Freight frees players to keep one base supplied while operating another. |
| **Surface Operations** | Assemble a Cargo Rover at the Flight Hangar from a vehicle frame, Linear Actuators, Steel, and Flight Batteries. Fit Survey or Cargo Modules. A Dock charges it and gives robots a bounded extraction or stocking area. |
| **Orbital Fabrication** | Install an Orbital Fabricator on a supplied Station Hub. Use earlier Control Modules and ceramic heat equipment to make correctly shaped lightweight frames and large station panels from transported metal or asteroid ore. An Orbital Shipyard assembles modular spacecraft from those panels, surveyed route data, hab modules, drive assemblies, and cargo frames. |
| **Planetary Engineering** | Use a Survey Satellite to chart **Tessera**, a cold destination with accessible local ice and limited solar windows. Establish buffered thermal service and an Atmosphere Controller. An Environment Station combines Survey Instrument readings and a registered district outline. A Terraforming Array spends power, water and Field Ceramic panels to condition a covered work zone. Suit or habitat protection still covers work outside verified safe areas. |

In orbit, dock a Station Hub to the registered rendezvous marker and use independent habitat modules for crew and freight. The shipyard takes stocked shipping orders rather than pulling from a crew reserve. The Tessera starter study uses the Environment Station to compare a conditioned zone with ambient readings. The array has service ports for the existing V thermal plant, so players can schedule work around periods of generation and cover interruptions with batteries. Later cosmic projects can link several operating zones.

The industrial expedition reuses VI precision fabrication, IV launch hardware and hangars, Flight Batteries and control electronics, III routes and actuators, and II circuits. A possible long-lived layout keeps high-volume Steel and circuits in the Overworld, builds pressure and optical products on the Moon, and adds orbital stages for heavy cargo and deep-space plans.

Orbital Mobility adds the **Vector Lift** family after Nacre Alloy and a powered berth trial. Commuter, courier and survey variants use the same rechargeable flight system and original road-to-hover chassis. The craft stays useful for short work between habitats, while spacecraft handle the interplanetary leg. [Configurations and manufacturing](VEHICLES.md#later-fleets)

Introduce serviceable pressure volumes, low-gravity fabrication, deep-range craft and optional remote stock access one at a time. Register a short list of addressable facilities. Remote readouts reveal loaded state and queued orders. They do not promise a global instantaneous inventory. [Digital storage](FACTORY.md)

## Signature Orbital projects

These two elective projects reward players who turn their first station into a supplied fabrication and service hub. They use Age VII materials and equipment and have their own operating trials.

### Orbital Strike Gun

With the physical facilities, demonstrate a harmless light display from the Flight Console using a service satellite, a supplied Station Hub and a marked practice arena. Bring a Lens Stack and a precision control board to fit the station optics module before the demonstration. The **Orbital Strike Gun** is a hand-held sci-fi instrument paired to the station's service channel at a Flight Console. Build its Nacre Alloy housing at the Assembly Bench, finish the Selenite Lens Stack at the Sensor Bench, and use a powered Orbital Fabricator to fit a precision control board and buffered cell socket. The finished hand-held instrument requests the station's existing display service from the practice arena.

Use the device at an approved arena beacon during a visible satellite service window. The station reserves a charge and shows the player a preview of the pending game effect. On confirmation, a pillar of color and concentric light rings can clear multiple virtual shield layers or light a team objective in one event. Each confirmed event draws one station allocation. Power loss, an expired window or a suspended arena cancels pending work and releases unspent charge. Server presets control availability, visuals and practice effects. The default scenario uses arena props, and the effect leaves terrain intact.

The optional [Atomic strategic trial](ATOMIC.md#optional-defense) may share the same late range facilities. Its authored effect has a fictional reserve and a declared protected boundary. Normal vehicles, flight and freight remain available with the scenario disabled. [Combat rules](FIELD_SYSTEMS.md)

### Vector Lift Meridian

At a supplied Orbital Shipyard, build the **Vector Lift Meridian**. Its original silhouette uses a split glass canopy, swept fenders, retracting wheels and a luminous tail. Start with a Nacre Alloy road frame. Add cured composite body panels, a matched Field Coil lift assembly, a precision flight controller and two removable Level VI vehicle packs. Machine the light frame fittings at the Orbital Fabricator, then fit the vehicle at the Shipyard. A Charge Bay with a Level VI interface services the packs after delivery.

Drive on wheels for efficient travel, switch to hover for gaps or ground work, and engage powered atmospheric flight for sustained travel between registered landing sites. Road, hover and flight share the same charge meter. Flight draws the most and reserves enough energy for a controlled descent. Fit a survey rack, courier locker or rescue cradle in the interchangeable utility bay. Paint, accent lighting and wheel finish use separate cosmetic slots.

An optional **Aurora Lens Pod** gives the Meridian a bright violet-white laser sweep with a shimmering wake. Fabricate it from a Lens Stack, Field Coil and precision control board. In an enabled range scenario, one surge can clear a row of virtual shield props and light the arena. The pod uses a separate effect buffer with a visible recharge window. The player fires it manually from the cockpit, and the server can disable the pod independently of vehicle travel and utility modules. [Builds and configurations](VEHICLES.md#later-fleets)

## Factory example

Build an Overworld maintenance hangar beside a Steel, component, and circuit line. Set its dispatch buffer to hold Air Cartridges, Seal Kits, and spare batteries. Land with a Survey Rocket and a basic shelter pallet. Route one Solar Mast circuit to the Atmosphere Controller and an air refill bay, and route the workshop branch to the Field Furnace and optics bench. Dig a short selenite trench near the marked return beacon and carry the first batch by hand. Use its glass to add sightlines and beacon optics, then return home and fly a restock through the verified receiving inventory. Once the receiving bay works, freight capsules and a rover can take over that route.

## Survival checks

- Complete Nacre and Prism in order with the IV craft, VI refit and appropriately rated suits. Test blocked arrival, inadequate protection and reserve return.
- Confirm that inventory, reserve charge, Lander, and crew appear at one valid location across disconnects or server restarts during flight. Check blocked and originally unloaded destinations.
- Vary solar access and breach a pressure hull. Verify clear warnings, reserve-backed recovery, bounded room validation, safe Airlock operation, and suit requirements outside the boundary.
- Complete the Field Furnace batch using nearby resources, then deliver a subsequent cargo manifest in a piloted craft. Local glass is useful for local construction. Imported glass and shared machinery remain valid alternatives.
- Follow the Talus Belt and Tessera routes using rated flight and pressure equipment. Verify asteroid nickel can be harvested by hand and Tessera's first stable work zone can be supplied from an earlier thermal plant.
- Test a local glass run and restock without a satellite, station, Cargo Capsule, Rover, or other specialized facilities. Test shared read access and explicit permission for shared import and operation.

- Prove the station service window and arena checks, then close the window during a pending request and verify that charge settles once. Run the Meridian through all three modes with a loaded utility bay and low charge. Verify that a disabled Aurora Lens Pod leaves road, hover and flight service available.

## Environmental profile

An environmental profile describes ambient breathability, pressure class, local hazard tags, temperature band, gravity behavior, available resources, protected spawn or arrival sites, and eligible routes. Data packs can declare profiles and deposit rules. The server treats an unspecified environment according to its configured compatibility default. Operators can see missing location references and choose a compatible override. Built-in destinations define valid arrivals and recovery locations with their assets.

| Query | Who uses it | Gameplay effect |
| --- | --- | --- |
| Atmosphere and pressure | Equipment, habitat controls, craft | An equipped and rated powersuit with its required supply is needed in exposed hazardous locations. A protected cabin or pressurized room can be entered to recover. |
| Temperature and exposure | Equipment, machinery, generation | Specific profiles limit habitat equipment, suit service interval, or generator output. Heat-Shield Tile and Field Ceramic carry forward from advanced fabrication to suitable locations and devices. |
| Gravity and movement | Vehicles, Equipment, Frontier devices | A local movement profile affects jumps, drops, and traction. The HUD and machine readouts display controlled field boundaries. |
| Deposit and recovery site | Players, survey tools, missions | Survey a site before deployment. Establish a marked landing or servicing area and connect local extraction and storage. |

Worlds reports state and surface profiles to other modules. Each consumer decides how it handles them within its own contract. Habitat readiness is a local operating state. Losing habitat operation updates the current safety reading.

## Habitation and pressure recovery

Place the enclosure and mark the proposed room in the Atmosphere Controller. The controller validates enclosure and bounded size and indicates boundary faults. When powered and supplied, the enclosed protected room charges its atmosphere and activates the connected Airlock. Its status appears on local controls, the player HUD, and available monitoring interfaces. The player can grow the settlement with separate modules and shared stores. Monitoring reports air, power, and access independently.

Changes to casing, doors, power or supply invalidate part of the verified state. The controller updates local exposure and presents visible warnings. Sealing faults or restoring service recovers the room without moving all supplies. A closing airlock can finish in a safe state, or a configured manual procedure can let a protected player retrieve supplies. Small backup stores of Air Cartridges and power help life support recover. The lander is a fallback shelter on the first expedition.

Use capped, queued boundary validation. Cache enclosure and habitat membership and invalidate them on relevant block or chunk changes. A habitat spanning unloaded boundaries cannot claim new valid space or silently recharge that space. Give staff a readable degraded status and the reason an area could not be checked. On chunk reload, sample the profile and actual local state before opening a protected transition. Persist stable volumes, settlement links, profile version, and controller state. Unknown or migrated dimension IDs must leave routes recoverable from a known control location. [Equipment](ATOMIC.md#suit-engineering-and-cinder) · [Core](ARCHITECTURE.md)

## Planetary engineering

A protected settlement is the smallest example of planetary engineering. Planetary Engineering adds artificial habitat modules, temperature-rated industrial plots, containment and recovery around small enclosed biomes, a limited local environmental conditioner, and support for routing energy or air to distant work zones. Environmental changes apply to measured volumes or registered districts with visible resource needs. Several independent districts can be restored or expanded in parallel. Terraforming is a standard Planetary Engineering project requiring established power, ongoing maintenance and manufactured environmental infrastructure, with boundaries and measurable effects. It can support future settlement play after the campaign.

Test the first landing and safe habitat from prior-age items, losing and restoring service, relog at airlock transition, chunk unload and shape changes, protected players outside a deactivated enclosure, and receiving supplies when the local manufacturing chain is full. Check that waiting, protected return, and bounded recovery work under failure. [Aerospace](AEROSPACE.md) · [Frontiers](COSMIC_ENGINEERING.md#starter-field-physics)

## Resource routes and outpost services

Cinder's heat and exposure, Nacre's cold endurance and Prism's field interference each require a physically rated fitted suit, a rated vehicle and a viable return leg. Each starter beacon has an accessible deposit and can be visited repeatedly. Later branches add the Talus Belt and Tessera. A surveyed arrival marker exposes local hazards and nearby expected materials before dispatch. [Expedition order](PROGRESSION.md)

Environmental services operate within surveyed, bounded districts. An irrigation or treatment plant meters available water. A Terraforming Array consumes supplied water and electrical service to condition a zone. Its Environment Station reports which blocks receive coverage and whether the refuge still has reserves. Optional construction uses specific physical deliveries of power, air, water and parts. It needs neither civilian populations nor a managed economy. Add larger projects only when a small useful volume is already reliable.

## Encounters and optional deposits

Begin with one distinct optional encounter per supported environment, such as a Cinder ember crawler attracted to vent shelves or a Prism echo grazer that reacts visibly to active fields. Use original silhouettes, environmental behavior and escape alternatives. Protected arrivals and required specimens stay accessible on peaceful settings. No core material depends on a mob drop. A destination profile can offer a survey route, shelter or research equipment instead of a fight. [Fictional combat](FIELD_SYSTEMS.md)

The [destination catalog](ORBITAL_AND_PLANETARY.md#destinations) identifies optional surface and underground deposits, processing options and useful reasons to revisit each body. Keep guaranteed first specimens independent of optional survey outcomes. Environmental snapshots are advisory until a receiver, suit or site confirms its real operating conditions. A survey returns a locator and service forecast from observations, with distinct records for the landing route and each elective exploration result.

## Destinations

The [expedition order](PROGRESSION.md) governs access to each required route. Optional deposits and sites offer lower hauling costs, better service fittings and projects. The initial landmark and required specimen remain accessible with earlier equipment. Make optional discoveries repeatable where feasible and avoid making key inputs depend on finding one unique structure.

| Destination and access | Environment and first specimen | Optional resource and manufacturing | Optional exploration and payoff |
| --- | --- | --- | --- |
| **Moon · IV Starter Spaceflight** | Airless ridges, low gravity and contrasting sunlit and shadowed sites. The iron-tool starter outcrop provides Selenite Regolith. | **Crater Ice** feeds water service and later Air Service Rack refill. **Basalt Glass Fragments** from exposed lava tubes remelt at the Field Furnace into inspection windows and reflector backing with ordinary glass as a substitute. | Mark a sheltered lava-tube cavity for a later habitat. Survey ridge sunlight to choose a Solar Mast and beacon site. |
| **Cinder · V Shield protection** | Heat bands, sheltered basalt shelves and fictional exposure pockets. The required steel-tool outcrop yields Cinder Ferrite. | **Ember Clay** fires into optional heat duct liners at the Ceramic Kiln. **Cinder Glass** becomes rugged sight ports and probe covers after kiln finishing. | Survey a sheltered ravine for a thermal service site. Map the edge of an exposure pocket and recover an optional materials profile for longer-lasting cleanup filters. |
| **Nacre · VII Expedition protection** | Cold dark shelves, ice canyons and short solar windows. The first exposed Nacre Mineral deposit supports Nacre Alloy. | **Pearlstone** cures into reflective panel skins for cold-zone chargers. **Blue Ice Nodules** melt into an optional local utility water stock and can be formed into coolant cartridges using Field Ceramic shells. | Use the survey line to chart safe passage along a frozen ridge. Locate an insulated cave district for an optional depot and a local battery test. |
| **Prism · VII Phase protection** | Glowing mineral shelves, sheltered valleys and periods of fictional field interference. A marked steel-tool outcrop yields Prism Crystal. | **Opaline Sand** fires into low-loss optical covers. **Dusk Mica** is pressed into field instrument insulation and can reduce service wear on Relay optics when fitted with a Lens Stack. | Trace changing beacon coverage across an interference valley. Bring a portable relay and record a stable service window for a better maintenance forecast. |
| **Talus Belt · VII Asteroid Prospecting** | Anchored fragments, darkness and low gravity. Nickel-bearing stone processes into Nickel Concentrate and Nickel Alloy. | **Carbon Chondrite** replaces part of the bulk carbon feed for composite reinforcement. **Pumice Aggregate** grades into low-mass panels at the Orbital Fabricator. | Use a satellite survey to find a new fragment, anchor a Survey Instrument and return with a mapped extraction order. |
| **Tessera · VII Planetary Engineering** | Cold basins and intermittent sunlight. Surveyed ice and covered terrain support a terraforming trial. | **Frost Silt** is washed and graded at an Ore Washer for soil beds. **Tessera Salt** can be recovered from utility brine at a Clarifier to supply greenhouse nutrient cartridges. | Compare a sheltered basin with a windswept site. Open a small crop district with water, heat and conditioned soil, then supply its local inventory through a beacon. |

Prioritize Moon, Cinder, Nacre and Prism in that order. Their discoveries serve optics, field science, cold-rated construction and exotic control respectively. Talus and Tessera remain optional after this four-destination chain works. Off-world extraction may use fixed regional profiles with rate and infrastructure limits in addition to exposed deposits. Recovery stock does not depend on encountering a unique structure or hostile mob. [Regional resource rules](ELECTRICAL.md#field-surveying)

Survey records name the landing point, hazard profile, deposit class and expected service benefit. A site remains useful after its first specimen. Reapply a route kit during recovery, then use repeat missions, surveyed side deposits or local processing for ongoing demand. Optional profiles use the existing instruments and offer recipe efficiency or service savings without changing physical protection requirements. [World environments](ORBITAL_AND_PLANETARY.md#environmental-profile) · [Launch and recovery](AEROSPACE.md)

## Products

### Travel and logistics

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Lunar Route and surveyed landing beacon | Reused · IV | Select an available surveyed Moon point at the Flight Console. The starter beacon provides an authorized landing and return departure point with no player-built destination pad. |
| Launch Pad | Reused · IV | Workshop Shaft Assemblies, Steel, Industrial Controller → staging and qualified departure position. The pad supports all same-class routes. |
| Flight Console | Proposed reuse | Control Module and Sensor Module → the existing console handles aerospace routes, warnings, readiness checks, and manifest booking at the pad. |
| Service Port | Reused · IV | Steel and Basic Circuits → cargo intake and return reserve, Flight Battery charging and local grid connection, and Launch Charge preparation. |
| Launch Charge | Reused · IV | Fill reusable casings with Launch Propellant at a rated Service Port. Reserve distinct amounts for outbound and return transitions, plus separate pad FE. |
| Survey Rocket | Reused · IV | Refit the IV rocket with a VI Launch Assembly and a rated route kit. |
| Pressurized Lander | Reused · IV | Reuse the IV staging cabin. Larger refits use Pressure Hull and VI Seal Kits. |
| Supply Beacon | Proposed | Sensor Module, Lens Stack, Basic Circuit → registered receiving inventory, route authorization, and delivery receipts. |
| Cargo Capsule | Proposed | Pressure-safe frame, cargo module, and scheduled booking → repeatable cargo delivery between registered Supply Beacons. |
| Cargo Rover, Survey and Cargo Modules, and Dock | Proposed | Steel, older actuators, vehicle framing, Flight Batteries, and fitted module → bounded local extraction or freight support. A powered Dock charges and services the platform. |
| Survey Satellite | Proposed | Lens Stacks, Control Module, batteries at the Flight Hangar → orbital route scans and asteroid survey reports. |
| Talus Belt route | Proposed | Survey instrumentation and suitable mission equipment → locate anchored asteroid staging and nickel-bearing deposits. A survey receipt is descriptive. |
| Tessera route | Proposed | Valid cold-site survey, thermal equipment, and an authorized destination → a surveyed settlement with ice collection and climate-service challenges. |
| Docking Collar and Station Hub | Proposed | Pressure Hull, Airlock, fitted Collar, and arrays → pressurized way station and new payload docking points. |
| Orbital Shipyard and modular spacecraft | Proposed | Lightweight station panels, hab sections, drive assemblies, and cargo frames at the Shipyard → modular craft for specialized routes. |

### Environment and power

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Survey Instrument | Proposed | Sensor Module, Basic Circuit, Battery Cell → survey material sites and check exposure before habitat setup. |
| Pressure Hull and Airlock | Proposed | Field Ceramic and Composite Panels form the enclosure. Seal Kits fit controlled entrances. |
| Level VI expedition and habitat storage | Proposed | Pressure-rated fittings, local insulation and monitored reserves → sustain critical loads between supply windows. [Storage levels](ELECTRICAL.md#storage-levels) |
| Atmosphere Controller | Proposed | Control Module, Life Support Module, and sealed chassis → monitor and pressurize supported rooms with electricity and Air Cartridges. A charged Flight Battery fits the starter service slot. |
| Solar Mast | Proposed | Electrical generation components, Sensor Module, and Composite Panel mount → skylight-fed local supply. Build on unobstructed land and buffer with earlier batteries. |
| Pressure Window | Proposed | Selenite Glass and Seal Kits → transparent sealed wall for habitation, vehicle cabins, or air service fixtures. |
| Local Air Service Rack upgrade | Proposed | Pressure Window and Life Support Module upgrade an existing Rack. Given water, empties, and power, it provides a local source of filled Air Cartridges. |
| Environment Station and Terraforming Array | Proposed | Survey Instrument and Control Modules form the Station. Powered field fixtures, water, and construction feedstock support gradual regional changes after surveying. |

### Extraction and construction

| Content | Status | Production chain and applications |
| --- | --- | --- |
| Selenite Regolith | Proposed | Mine an initial marked deposit using an iron pickaxe or advanced tools → feedstock for the Field Furnace. |
| Local ice | Proposed deposit | Gather ice from an explored Moon site and melt it at a fitted Field Furnace → water for local Air Service Rack refill. Carried water supports the same process. |
| Field Furnace | Proposed | Steel, Field Ceramic lining, Basic Circuit, and electricity → fuse regolith into glass and process selected earlier recipes at remote sites. |
| Selenite Glass | Proposed | Selenite Regolith and electricity in the Field Furnace → sealed windows, optical assemblies, and Age VIII field fixtures. |
| Lens Stack | Proposed | Selenite Glass and Sensor Module → optical unit for Supply Beacons, satellite survey, and later stellar collection. |
| Nickel-bearing stone, Nickel Concentrate, and Nickel Alloy | Proposed | Hand-mine exposed stock or use a supported regional expedition profile from a supplied outpost. Field Furnace makes Nickel Concentrate. Industrial Furnace combines it with Steel → heavy drive housings and cold-zone casings. |
| Mining Head | Proposed | Steel, Linear Actuator, Sensor Module, power, and an anchored ore buffer → unattended extraction at a surveyed face while local stock needs material. |
| Orbital Fabricator and lightweight station panels | Proposed | Control Modules and ceramic heat fixtures plus metal feedstock → lightweight frames and large panels for stations and shipyards. |

### Deep routes and local mobility

See the [planetary resources and side expeditions](ORBITAL_AND_PLANETARY.md#destinations), [individual Vector Lift builds](VEHICLES.md) and [Nacre Alloy equipment](CATALOG.md).

| Entry | Manufacturing and purpose |
| --- | --- |
| Nacre and Prism | Return Nacre Mineral using the Expedition Powersuit. Refine it with steel and Field Ceramic into Nacre Alloy. Use the alloy in the Phase Powersuit and Prism route kit, then return Prism Crystal. |
| Vector Lift car · commuter, courier, survey | Fit an original wedge-shaped chassis with alloy frame, composite hull, Field Coils, Flight Batteries and controls at the Flight Hangar. Road wheels and hover drive share a power reserve. The commuter carries passengers, the courier manages crate docks and the survey variant carries instruments. Near-surface hover gives local mobility at a higher draw than road mode. |
| Satellite · survey, relay, service | Lens Stacks, Control Modules and charged packs fit survey sensors, telecom transceivers or repair fixtures. Reveal mapped deposits, link authorized receiving sites or inspect orbital project modules. |
| Station · transfer hub, fabrication hub, habitat hub | Pressure Hull and Docking Collars form the starter frame. Add powered berths, fabrication arms or protected living districts. Swap service modules with a safe reserve on hand. |
| Far-world gear | Cold-rated pickaxe, axe, shovel, hoe and sword use the same service grip. Helmet, chestplate, leggings and boots can fit field tools or protection, with higher draw and heavier modules. Each expedition frame has its own physical protection profile. |

## Optional equipment

Proposed set. Ordinary equipment remains usable. A material upgrade alone does not provide rated life support.

| Age and set | Manufacturing and inputs | Trade-off and upkeep |
| --- | --- | --- |
| VII · Nacre Alloy | Industrial Furnace refines Nacre Mineral with steel and Field Ceramic. Form cold-rated heads and panels at the Nanofabricator and fit standard cells and seals. End Stone and Chorus Fruit can make an elective damping liner at the Ceramic Kiln. | Reliable in cold and low gravity. Heavy plates reduce flight agility and heaters draw charge. |

| Set | Pickaxe | Axe | Shovel | Hoe | Sword |
| --- | --- | --- | --- | --- | --- |
| Nacre Alloy | Work frozen ores without a slow start | Cut ice-bound wood and service supports | Clear packed frost along surveyed edges | Break surface frost and prepare insulated plots | Steady handling on cold and slippery terrain |

| Set | Helmet | Chestplate | Leggings | Boots |
| --- | --- | --- | --- | --- |
| Nacre Alloy | Heated optics | Insulated reserve tray | Cold-work assistance | Ice and low-gravity grip |

## Optional defense

[Field policy and inherited limits](FIELD_SYSTEMS.md#rules-that-protect-multiplayer-worlds) · Proposed elective extension

Place an independent security module on a supplied Station Hub after civilian docking and pressure recovery work. A military station adds a service berth, orbital surveillance platform and a local E6 console. A planetary defense post publishes only authorized sector warnings. Use real service stock, Nacre Alloy hull fittings, deep-range propulsion and rated return reserves. Reuse D serials, IV crew and E role leases.

| Hull | Service niche | Limiting choice |
| --- | --- | --- |
| Wisp interceptor | Fast orbital practice response on a local platform | Single intercept reserve or escort sensors |
| Spindle corvette | Convoy escort with inspection drone cradle | Lose cargo to the drone |
| Wake frigate | Mobile repair berth, layered practice defense and relief cargo | Berth servicing competes with shields |
| Hearthline capital ship | Fleet command, multiple docked craft and planetary security exercises | Requires supplied shipyard and dedicated logistics support |

Interplanetary command sends expiring requests to an authorized local station. A fleet manifest reserves actual spares and return supplies at each berth. No offline battle simulation or loading remote terrain. Test a severed link, full repair berth and denied surface service. The [orbital exhibition](#orbital-strike-gun) stays harmless and isolated. Habitat air, cargo restock and crew return always have priority.
