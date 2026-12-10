# Age IV · Aerospace

**Status** — Proposed. Steel Frames, Linear Actuators and a working FE grid support construction. Flight equipment and suitable protection make the first lunar expedition practical. [Mechanized and Applied Technology](03-mechanized.md)

The central loop is to order parts from existing workcells, cure composite panels, assemble instruments and an aircraft, charge it, and bring back evidence from a local flight. That same fabrication and recovery equipment can then support exploration suits, survey drones, and a cargo route.

## Progression

| Project | Setup and materials | Useful result |
| --- | --- | --- |
| IV-1 · Composite Fabrication | Use a layup table, steel tooling and supporting materials. | Cure a Composite Panel. |
| IV-2 · Flight Instruments | Study **Flight Instrumentation** with a composite sample and Basic Circuit. | Manufacture a Sensor Module and a Control Module and verify their own diagnostics. |
| IV-3 · Flight-Ready Aircraft | Study **Flight Systems** after instrument validation. | Assemble a Survey Plane using the Flight Hangar, install and charge its Flight Battery, and pass the hangar preflight inspection. |
| IV-4 · Flight Telemetry | Configure a flight trial with a valid nearby Survey Beacon. | Fly one complete out-and-back course, recover the aircraft at the originating Flight Hangar, and inspect or service it to record Flight Telemetry. |
| IV-5 · First lunar round trip | Assemble launch equipment and fit a vacuum-ready suit. | Return with the craft and Selenite Regolith. |

### IV-1 · Composite Fabrication

Build a **Composite Layup Table** from Steel Frames, Pressed Plates, and ordinary hand tools. The table batches a **Resin Binder** using water and a slimeball or dried kelp. Its second recipe layers the binder with wool or string to make a **Composite Preform**. The table handles small batches by hand. A player who already built a Mixing Vat can run the same binder formulation in a continuous plant with water supplied by pipe. Dried kelp from survival foraging or farming keeps both routes accessible without searching for a particular ore or structure.

Install a **Curing Autoclave**, a thermal multiblock consisting of an Autoclave Controller, Reinforced Chamber blocks, Ceramic Insulation, and the foundry's Item Ports. Build the first chamber from steel, Fired Ceramic Tiles, Workshop metal parts, and a Basic Circuit. A low-voltage heater inside the chamber maintains process heat. The preform becomes a **Composite Panel** once the chamber reaches its heat band and completes the cure. The interface separates warmup, curing, and cooling, so players can plan batches or stagger power draw. If the heater loses power, the job pauses and reheats before resuming. The machine holds a finished batch until output is available. Composite Panels serve airframes, suit reinforcement, and later instrument housings.

### IV-2 · Flight Instruments

Build a **Sensor Bench** from a Pressed Plate, glass, a Basic Circuit, and a Steel Frame. The bench takes Glass, Redstone, Copper Wire, and a Fired Ceramic Tile and builds a **Sensor Module**. Its calibration step uses an item-independent built-in reference and verifies the sensor's readings in the same job. Reuse the module in survey equipment, industrial gauges, and later lab instruments.

Use the existing Assembly Bench to combine a Basic Circuit, Copper Wire, and Steel Rod into a **Control Module**. The bench performs a fixture check and reports a missing or incompatible part before finishing. The Control Module controls flight and supports programmable equipment, drones, and later instruments. A controller can queue requests from the flight shop while the main factory continues to fill its actuator stock.

### IV-3 · Flight-Ready Aircraft

Manufacture three reusable assemblies at the Assembly Bench.

- An **Aircraft Frame** combines Composite Panels, Steel Rods, and Steel Frames. It supplies the fuselage and landing supports used by the Survey Plane and its cargo variant.
- A **Flight Drive** combines a Linear Actuator, Workshop Shaft Assembly, Copper Wire, and a Steel Frame. It supplies powered flight and can replace a damaged drive on compatible vehicles.
- A **Flight Battery** is an application-rated Level III pack. Assemble empty Level III Battery Cells, a lightweight enclosure, insulation and monitored contacts at a powered station. Charge the finished pack from the grid. The existing Level I cell recipe and devices remain useful for ordinary tools and service.

Build a **Flight Hangar** using a Hangar Controller, Steel Frames, Composite Panels, and a **Hangar Pad**. A free area above the pad and an aligned exit give the aircraft room for the introductory takeoff and return. The hangar owns aircraft assembly and docking. Load the Aircraft Frame, Flight Drive, Sensor Module, Control Module, and Flight Battery, then run the powered assembly job to produce a persistent **Survey Plane**. Fit a Level III charge interface at the **Charge Bay** and wire it to a metered plant branch to fill the pack before installation or while the hangar services the docked aircraft. The hangar checks pad clearance, safe launch charge, and installed modules before releasing the vehicle. Manual flying uses familiar movement and direction controls, a landing aid, and a visible return-charge reserve.

### IV-4 · Flight Telemetry

Place and register a low-cost **Survey Beacon** in open ground within a single battery's round-trip range. Register a route at the Flight Hangar from the pad to the beacon and back. Beacon validation checks distance, access, and a practical approach corridor. The trial measures takeoff from the registered hangar, a beacon pass in flight, and a landed return to that hangar. The player can retry the same route and adjust the marker if terrain makes the approach awkward.

The plane records Flight Telemetry for route planning. Land, dock and read current service warnings. Replace worn parts with a Service Kit as needed.

If charge drops below the return reserve, the aircraft warns the pilot and maintains a controlled descent affordance. A field landing allows the owner to repair the drive and install a charged spare pack. A failed or aborted run leaves partial diagnostics for the player and can be retried after loading or retrieving the physical aircraft. Recovery uses its existing inventory and serial identity.

### IV-5 · First lunar round trip

Build the Flight Console, Suit Fitting Station and vacuum fittings from their physical components. Build the Launch Pad and Service Port from steel, Workshop Shaft Assemblies, Control Modules and Basic Circuits. At the Assembly Bench make a Starter Launch Frame with steel, composites and Fired Ceramic Tiles. The Flight Hangar combines that frame, a Flight Battery and a Control Module into a **Survey Rocket**. It assembles the **Pressurized Lander** from composites, steel and gaskets made from Resin Binder and wool.

Fit a basic seal and a Life Support Module to the Exploration Suit. Fill reusable Air Cartridges at a powered Air Service Rack in a breathable area. The Life Support Test Chamber verifies the fitted Moon profile and opens a safe exit on interruption. Starter fittings use composites, steel, gaskets, circuits, cells and sensors. The same service equipment supports later suit diagnostics.

Book the surveyed Moon beacon at the Flight Console. Add a graded processing unit to the Mechanized Fuel Processor and refine Fuel Base into Launch Propellant. At the Service Port, fill separate outgoing and return Launch Charges from a rated tank. Preflight also requires measured pad FE and a charged Level III pack for control and cabin services. Carry enough air for the sortie and protect the reserved stock for the return leg. Land, collect the marked Selenite Regolith with an iron pickaxe and return to the dispatch pad. The cabin serves as the refuge, so surface construction can wait until Orbital. Test the round trip without any Atomic or Fusion stock and verify safe return after a blocked landing. [Mission lifecycle](../systems/aerospace.md)

## Additional equipment

| Application | Builds | Practical advantage |
| --- | --- | --- |
| Remote Survey | Survey Drone, Drone Dock, Flight Console | Fit composite panels, a Flight Battery, a Sensor Module, and a Control Module into a compact aircraft. Plan a round trip over loaded terrain. Export surveyed observations at the dock and recharge automatically. |
| Air Freight | Cargo Plane, Cargo Pod, Freight Pad | Use the same Aircraft Frame and Flight Drive to haul supply crates. Trade survey instrumentation for a cargo slot, manage payload against charge range, and reserve receiving space for routine transfers. |
| Exploration Systems | Exploration Suit, Suit Fitting Station, Diagnostic Scanner, Filter Unit, Fall Dampener | Build a suit chassis from Composite Panels, Steel Rods, wool, and cells. Fit modules that read machinery, handle airborne dust in industrial areas, or absorb part of a rough landing. |
| Assisted Mobility | Survey Jetpack | Fit a shared back-slot module with a Flight Drive, compact battery, and Control Module. Make short construction hops and controlled descents with a visible descent reserve. Use the Suit Fitting Station or compatible Charge Bay to recharge. |
| Batch composite production | Mixing Vat, Fluid Pipe, buffered Autoclave ports | Automate binder, layer preparation, and cured-panel extraction with item and fluid handling. Use Industrial Controller schedules to warm and run full batches when grid capacity is available. |

Drone operators place a physical Drone Dock, link it to a powered Flight Console, select tasks, and dispatch to reachable loaded waypoints. The dock reserves a landing space and charges installed flight batteries. An operator can later attach a Cargo Pod to move small batches between authorized buffers. The console estimates round-trip charge before dispatch and reports blocked destinations or missing modules. Losing access or a loaded route pauses dispatch and turns the drone back toward its dock when a path remains available. A field landing stores the assigned work and cargo with the aircraft and makes recovery visible to its owner. Replace serviceable drives or sensor modules at the dock instead of discarding a whole drone.

The Suit Fitting Station gives the **Exploration Suit** power, utility, mobility, environment, and back-slot options. The Diagnostic Scanner highlights blocked ports on nearby authorized machines. The Filter Unit consumes a replaceable wool-based filter and lowers exposure to applicable industrial dust. The Fall Dampener spends suit charge to reduce a hard landing. Players choose a useful loadout for inspection, construction, or regional exploration. Vacuum protection comes from compatible fitted modules. The Atomic plan proposes specialized frames.

## Energy, production, and recovery

- The autoclave, graded plant, pad and Charge Bay compete for electricity. Schedule heavy jobs and use a Level III bank or separate metered feeders. An earlier source may refill a compatible buffer slowly through a rate-limited interface. The buffer must meet the required delivery rate when the pad runs, and launch propellant is a separate consumable. [Fuel and launch budget](../systems/fuel.md) · [Storage](../systems/energy-storage.md)
- Flight batteries store movable energy and retain their actual charge when packed away. A charged spare from a second Charge Bay can extend a field expedition or recover an aircraft. The Charge Bay extends the Electrical Charging Dock's charging behavior to full flight packs and docked aircraft. The same electrical accounting applies to drone docking, suit charging, and jetpack operation.
- Reserve heat-sensitive inputs and output space at the correct point in each cure. Incomplete structures show the missing block or port. Unloading pauses jobs and releases transient predictions. Recheck a complete structure and valid inventories before resuming.
- Gate flight controls, docking, service, and dispatch on server-owned permissions and states. Persist the occupied pad or flight entity as the aircraft's current location, and restore each serial in only one location after a save.
- Players can keep the Workshop press and simple generator at a remote landing field to make and use spares. Mechanized lines keep supplying frames, actuators and Fuel Base. Aircraft engines fitted for Flight Fuel use Flight Cartridges or rated tanks. An electric Survey Plane remains a separate charge-only application.

Optional aircraft range fittings use the shared game payload and server rules from Age III. The rocket, Survey Plane program and all campaign destinations work with field systems disabled. [Combat](../systems/combat.md)

## Factory example

A player links a wool farm to the Layup Table, then notices the autoclave competes with the main actuator line. They run two curing batches in the morning and let the Charge Bay fill the Survey Plane over the rest of the day. The plane flies out to a beacon on a nearby plain and returns with telemetry. The player builds a Survey Drone so the same sensors can report distance and terrain data for their next outpost. In later ages, that factory can send Composite Panels to a laboratory and keep supplying portable tooling for remote installations.

The Age V handoff supplies Composite Panels, Sensor Modules, Control Modules, verified Flight Telemetry and an attributed lunar specimen. The Flight Hangar, Charge Bay, and reusable survey tools continue to serve remote operations as the scientific base expands.

## Survival checks

- Craft the first layup table, autoclave, and sensor bench from earlier-age materials. Use the dried kelp binder route and first-age plate and shaft recipes with hand-fed inputs instead of fluid routing.
- Charge a Flight Battery through the Charge Bay before dispatch using a local or shared FE grid.
- Verify that assembling, charging, and piloting the Survey Plane can earn Flight Telemetry with a player-placed marker in reachable Overworld terrain. Try an interrupted flight, a rejected route, another player's plane, and a successfully recovered run.
- Reload during heating and curing, during hangar assembly, and after recovery. Check single output, exactly one persistent aircraft, no copied charge, and uninterrupted evidence attribution.
- Verify that a drone keeps its cargo after a destination fills, that another player cannot claim an assigned flight, and that a serviced suit or aircraft retains its installed modules.

[Aerospace content catalog](../catalog/04-aerospace.md) · [Aerospace](../systems/aerospace.md) · [Equipment](../systems/equipment.md) · [Vehicles](../systems/vehicles.md) · [Robotics](../systems/robotics.md) · [Atomic Age](05-atomic.md)
