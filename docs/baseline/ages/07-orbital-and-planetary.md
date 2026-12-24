# Age VII · Orbital and Planetary

**Status** — Proposed. Deep-range parts, sealed transport and carried reserves support these expeditions.

The player becomes an expedition engineer. The first industrial expedition leaves a known home grid, carries a finite manifest, and turns a dangerous site into a dependable second factory. The repeatable loop is plan a route, pack supplies, travel, establish protection, process local resources, and ship the parts or supplies that each site makes best. Orbit, asteroids, stations, and other planets add choices once this loop works on the Moon.

## Progression

### VII-1 · Deep routes and habitat preparation

Mount the VI Launch Assembly on the IV Survey Rocket and reuse the Pressurized Lander. Fit the Expedition Powersuit for Nacre’s cold environment. Use a steel tool on its first marked Nacre Mineral deposit, then carry it home. Process it with steel and Field Ceramic at the Industrial Furnace to make **Nacre Alloy**. The Phase Powersuit and Prism route kit use the alloy. Both routes use marked beacons and independent return reserves.

Manufacture Pressure Hull, Airlock, Atmosphere Controller, Survey Instrument and Solar Mast from their physical ingredients. Return to the established lunar beacon with the starter Exploration Suit or a physically rated higher frame, charged Flight Batteries, air and the shelter kit. Pack steel, Field Ceramic and Basic Circuits for the Field Furnace. The console keeps return and emergency reserves separate. Carried charge can finish the first habitat trial and furnace batch in darkness.

### VII-2 · Safe Shelter

The hand-held Survey Instrument, made from a Sensor Module and a Basic Circuit and powered by a rechargeable Battery Cell, reports pressure, temperature risk, gravity class, and sky exposure. Each reading offers a practical building cue. Low pressure requires a sealed boundary, difficult thermal bands increase suit or habitat demand, and reduced gravity changes movement and vehicle handling.

1. Enter the Lander to recover energy and replace Air Cartridges. Its small cabin supplies a safe staging room while building. Set a distinct outdoor route to the Airlock and keep a charged reserve in the cabin.
2. Enclose a room with Pressure Hull and Airlock blocks. Use Field Ceramic and Composite Panels for the pressure shell and a Seal Kit for replaceable door seals. The Atmosphere Controller uses power and installed Air Cartridges to fill a bounded room. It displays room capacity, leaks, pressure, and backup time. A charge or air shortage drops the warning level before automatic safe shutdown.
3. Unpack the Solar Mast, made from Age II electrical parts and Age IV sensors, and connect it through earlier wiring and storage. The Atmosphere Controller accepts the carried Flight Battery in its service slot and can start in the shade or during darkness. Age IV Flight Systems already supplies that battery and its charger. Solar output depends on sky access and the destination's daylight cycle. A second mast or a stock of charged Flight Batteries keeps the habitat operating through longer interruptions. A Battery Bank may replace manual battery exchanges.
4. Demonstrate one stable occupied pressure cycle and a successful Airlock operation at the same site. Safe interior rooms support normal player movement and suit servicing. An Exploration Suit with fitted life support is required outside the pressure boundary.

Habitat volume is a build constraint the controller can explain. Larger settlements connect independent sections with Airlocks. Opening an internal service door or detaching a cable reports the affected section. The sealed Lander remains the first fallback shelter.

Level VI expedition banks, carried packs and habitat reserves let a settled site ride through weak solar windows and receive measured power. Keep the first shelter capable of starting on the carried Aerospace Flight Battery. Use a rated bridge with older sources, and prioritize environmental services before freight or charging. [Storage](../systems/energy-storage.md)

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

Build optional infrastructure only where it serves the expedition: one receiving berth, one power buffer and one local production line are enough for an initial outpost. Introduce survey drones and remote service after landing, shelter and return work independently.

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

Orbital Mobility adds the **Vector Lift** family after Nacre Alloy and a powered berth trial. Commuter, courier and survey variants use the same rechargeable flight system and original road-to-hover chassis. The craft stays useful for short work between habitats, while spacecraft handle the interplanetary leg. [Configurations and manufacturing](../catalog/07-orbital-and-planetary.md#deep-routes-and-local-mobility)

An orbital outpost offers one new capability at a time: serviceable pressure volumes, low-gravity fabrication, deep-range craft and opt-in remote access to a local stock network. Register a short list of addressable facilities. Remote readouts reveal loaded state and queued orders; they do not promise a global instantaneous inventory. [Digital storage](../systems/digital-storage.md)

## Signature Orbital projects

These two elective projects reward players who turn their first station into a supplied fabrication and service hub. They use Age VII materials and equipment and have their own operating trials.

### Orbital Strike Gun

With the physical facilities, demonstrate a harmless light display from the Flight Console using a service satellite, a supplied Station Hub and a marked practice arena. Bring a Lens Stack and a precision control board to fit the station optics module before the demonstration. The **Orbital Strike Gun** is a hand-held sci-fi instrument paired to the station's service channel at a Flight Console. Build its Nacre Alloy housing at the Assembly Bench, finish the Selenite Lens Stack at the Sensor Bench, and use a powered Orbital Fabricator to fit a precision control board and buffered cell socket. The finished hand-held instrument requests the station's existing display service from the practice arena.

Use the device at an approved arena beacon during a visible satellite service window. The station reserves a charge and shows the player a preview of the pending game effect. On confirmation, a pillar of color and concentric light rings can clear multiple virtual shield layers or light a team objective in one event. Each confirmed event draws one station allocation. Power loss, an expired window or a suspended arena cancels pending work and releases unspent charge. Server presets control availability, visuals and practice effects. The default scenario uses arena props, and the effect leaves terrain intact.

A separately enabled nuclear-themed missile scenario may share the same late range facilities. Its authored effect has a fictional reserve and a declared protected boundary. Normal vehicles, flight and freight remain available with the scenario disabled. [Combat rules](../systems/combat.md#advanced-branches)

### Vector Lift Meridian

At a supplied Orbital Shipyard, build the **Vector Lift Meridian**. Its original silhouette uses a split glass canopy, swept fenders, retracting wheels and a luminous tail. Start with a Nacre Alloy road frame. Add cured composite body panels, a matched Field Coil lift assembly, a precision flight controller and two removable Level VI vehicle packs. Machine the light frame fittings at the Orbital Fabricator, then fit the vehicle at the Shipyard. A Charge Bay with a Level VI interface services the packs after delivery.

Drive on wheels for efficient travel, switch to hover for gaps or ground work, and engage powered atmospheric flight for sustained travel between registered landing sites. Road, hover and flight share the same charge meter. Flight draws the most and reserves enough energy for a controlled descent. Fit a survey rack, courier locker or rescue cradle in the interchangeable utility bay. Paint, accent lighting and wheel finish use separate cosmetic slots.

An optional **Aurora Lens Pod** gives the Meridian a bright violet-white laser sweep with a shimmering wake. Fabricate it from a Lens Stack, Field Coil and precision control board. In an enabled range scenario, one surge can clear a row of virtual shield props and light the arena. The pod uses a separate effect buffer with a visible recharge window. The player fires it manually from the cockpit, and the server can disable the pod independently of vehicle travel and utility modules. [Builds and configurations](../catalog/07-orbital-and-planetary.md#signature-orbital-projects)

## Factory example

Build an Overworld maintenance hangar beside a Steel, component, and circuit line. Set its dispatch buffer to hold Air Cartridges, Seal Kits, and spare batteries. Land with a Survey Rocket and a basic shelter pallet. Route one Solar Mast circuit to the Atmosphere Controller and an air refill bay, and route the workshop branch to the Field Furnace and optics bench. Dig a short selenite trench near the marked return beacon and carry the first batch by hand. Use its glass to add sightlines and beacon optics, then return home and fly a restock through the verified receiving inventory. Once the receiving bay works, freight capsules and a rover can take over that route.

## Survival checks

- Complete Nacre and Prism in order with the IV craft, VI refit and appropriately rated suits. Test blocked arrival, inadequate protection and reserve return.
- Confirm that inventory, reserve charge, Lander, and crew appear at one valid location across disconnects or server restarts during flight. Check blocked and originally unloaded destinations.
- Vary solar access and breach a pressure hull. Verify clear warnings, reserve-backed recovery, bounded room validation, safe Airlock operation, and suit requirements outside the boundary.
- Complete the Field Furnace batch using nearby resources, then deliver a subsequent cargo manifest in a piloted craft. Local glass is useful for local construction; imported glass and shared machinery remain valid alternatives.
- Follow the Talus Belt and Tessera routes using rated flight and pressure equipment. Verify asteroid nickel can be harvested by hand and Tessera's first stable work zone can be supplied from an earlier thermal plant.
- Test a local glass run and restock without a satellite, station, Cargo Capsule, Rover, or other specialized facilities. Test shared read access and explicit permission for shared import and operation.

- Prove the station service window and arena checks, then close the window during a pending request and verify that charge settles once. Run the Meridian through all three modes with a loaded utility bay and low charge. Verify that a disabled Aurora Lens Pod leaves road, hover and flight service available.

[Content inventory](../catalog/07-orbital-and-planetary.md) · [Aerospace](../systems/aerospace.md) · [Worlds](../systems/worlds.md) · [Equipment](../systems/equipment.md) · [Cosmic Engineering](08-cosmic-engineering.md)
