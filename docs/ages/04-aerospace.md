# Age IV · Aerospace

**Status** — Proposed. Entry requires **Automated Line Certified**, a source of Steel Frames and Linear Actuators, and a working low-voltage grid. This age takes the player from local flight to a first lunar sortie. It teaches the player to design lighter structures, build instruments, and operate, recover, and service a vehicle. [Mechanized Age](03-mechanized.md)

The central loop is to order parts from existing workcells, cure composite panels, assemble instruments and an aircraft, charge it, and bring back evidence from a local flight. That same fabrication and recovery equipment can then support exploration suits, survey drones, and a cargo route.

## Progression

| Milestone | Knowledge and prerequisites | Engineering evidence |
| --- | --- | --- |
| IV-1 · Composite Fabrication | Study **Flight Materials** from the certified line, a Steel Rod, and a Pressed Plate. | Lay up and cure a Composite Panel through both required processes. |
| IV-2 · Flight Instruments | Study **Flight Instrumentation** with a composite sample and Basic Circuit. | Manufacture a Sensor Module and a Control Module and verify their own diagnostics. |
| IV-3 · Flight-Ready Aircraft | Study **Flight Systems** after instrument validation. | Assemble a Survey Plane using the Flight Hangar, install and charge its Flight Battery, and pass the hangar preflight inspection. |
| IV-4 · Flight Telemetry | Configure a flight trial with a valid nearby Survey Beacon. | Fly one complete out-and-back course, recover the aircraft at the originating Flight Hangar, and inspect or service it to record Flight Telemetry. |
| IV-5 · Flight System Certified | Learn Starter Spaceflight and qualify the Exploration Suit. | Land on the Moon, collect the marked Selenite Regolith and return for Research Bench review. |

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
- A **Flight Battery** combines empty Lead-Free Cells, a Pressed Plate housing, and Insulated Cable. Flight Systems brings the cell recipe to the Circuit Bench for players who skipped Stored Charge in the Electrical Age. Finished packs must acquire their charge from a grid. Pack assembly transfers existing charge only within the output capacity.

Build a **Flight Hangar** using a Hangar Controller, Steel Frames, Composite Panels, and a **Hangar Pad**. A free area above the pad and an aligned exit give the aircraft room for the introductory takeoff and return. The hangar owns aircraft assembly and docking. Load the Aircraft Frame, Flight Drive, Sensor Module, Control Module, and Flight Battery, then run the powered assembly job to produce a persistent **Survey Plane**. Wire a **Charge Bay** to the low-voltage bus to fill the pack before installation or while the hangar services the docked aircraft. The hangar checks pad clearance, safe launch charge, and installed modules before releasing the vehicle. Manual flying uses familiar movement and direction controls, a landing aid, and a visible return-charge reserve.

### IV-4 · Flight Telemetry

Place and register a low-cost **Survey Beacon** in open ground within a single battery's round-trip range. Register a route at the Flight Hangar from the pad to the beacon and back. Beacon validation checks distance, access, and a practical approach corridor. The trial measures takeoff from the registered hangar, a beacon pass in flight, and a landed return to that hangar. The player can retry the same route and adjust the marker if terrain makes the approach awkward.

The plane and its Sensor Module record **Flight Telemetry** for the trial. Land, dock, inspect the findings, and clear any service warnings. A successful return and inspection unlock Starter Spaceflight. When a warning requires repair, consume a **Service Kit** or the indicated replacement part. A successful inspection suffices for an undamaged aircraft. The Science record stores the survey's proven outcome for the authorized pilot and exposes the flight data to later instrument research. Trial evidence remains tied to that pilot and the aircraft used for the route.

If charge drops below the return reserve, the aircraft warns the pilot and maintains a controlled descent affordance. A field landing allows the owner to repair the drive and install a charged spare pack. A failed or aborted run leaves partial diagnostics for the player and can be retried after loading or retrieving the physical aircraft. Recovery uses its existing inventory and serial identity.

### IV-5 · Flight System Certified

Learn **Starter Spaceflight** from Flight Telemetry. This grants the Flight Console, Exploration Suit, Suit Fitting Station and basic pressure fittings, including their prerequisites for players who skipped drones or optional suit modules. Build the Launch Pad and Service Port from steel, Workshop Shaft Assemblies, Control Modules and Basic Circuits. At the Assembly Bench make a Starter Launch Frame with steel, composites and Fired Ceramic Tiles. The Flight Hangar combines that frame, a Flight Battery and a Control Module into a **Survey Rocket**. It assembles the **Pressurized Lander** from composites, steel and gaskets made from Resin Binder and wool.

Fit a basic seal and a Life Support Module to the Exploration Suit. Fill reusable Air Cartridges at a powered Air Service Rack in a breathable area. The Life Support Test Chamber verifies the fitted Moon profile and opens a safe exit on interruption. Starter fittings use composites, steel, gaskets, circuits, cells and sensors. The same service equipment supports later suit qualifications.

Book the surveyed Moon beacon at the Flight Console. Reserve separate outbound and return Launch Charges prepared from reusable steel casings, charcoal and power. Carry a charged pack and enough air for the sortie. Land, collect the marked Selenite Regolith with an iron pickaxe and return to the dispatch pad. Present the attributed flight and sample record for **Flight System Certified**. The cabin serves as the refuge, so surface construction can wait until Orbital. Test the round trip without any Atomic or Fusion stock and verify safe return after a blocked landing. [Mission lifecycle](../systems/aerospace.md)

## Technology unlocks

| Research or production method | Study using | Builds | Practical advantage |
| --- | --- | --- | --- |
| Remote Survey | Flight Instruments and Flight Systems, plus a Sensor Module | Survey Drone, Drone Dock, Flight Console | Fit composite panels, a Flight Battery, a Sensor Module, and a Control Module into a compact aircraft. Plan a round trip over loaded terrain. Export surveyed observations at the dock and recharge automatically. |
| Air Freight | Flight-Ready Aircraft and a Steel Frame | Cargo Plane, Cargo Pod, Freight Pad | Use the same Aircraft Frame and Flight Drive to haul supply crates. Trade survey instrumentation for a cargo slot, manage payload against charge range, and reserve receiving space for routine transfers. |
| Exploration Systems | Flight Instruments, a Composite Panel, and a Lead-Free Cell | Exploration Suit, Suit Fitting Station, Diagnostic Scanner, Filter Unit, Fall Dampener | Build a suit chassis from Composite Panels, Steel Rods, wool, and cells. Fit modules that read machinery, handle airborne dust in industrial areas, or absorb part of a rough landing. |
| Assisted Mobility | Exploration Systems, Flight-Ready Aircraft, and a Control Module | Survey Jetpack | Fit a shared back-slot module with a Flight Drive, compact battery, and Control Module. Make short construction hops and controlled descents with a visible descent reserve. Use the Suit Fitting Station or compatible Charge Bay to recharge. |
| Batch composite production | Existing Fluid Handling and Flight Materials research | Mixing Vat, Fluid Pipe, buffered Autoclave ports | Automate binder, layer preparation, and cured-panel extraction with item and fluid handling. Use Industrial Controller schedules to warm and run full batches when grid capacity is available. |

Drone operators place a physical Drone Dock, link it to a powered Flight Console, select tasks, and dispatch to reachable loaded waypoints. The dock reserves a landing space and charges installed flight batteries. An operator can later attach a Cargo Pod to move small batches between authorized buffers. The console estimates round-trip charge before dispatch and reports blocked destinations or missing modules. Losing access or a loaded route pauses dispatch and turns the drone back toward its dock when a path remains available. A field landing stores the assigned work and cargo with the aircraft and makes recovery visible to its owner. Replace serviceable drives or sensor modules at the dock instead of discarding a whole drone.

The Suit Fitting Station gives the **Exploration Suit** power, utility, mobility, environment, and back-slot options. The Diagnostic Scanner highlights blocked ports on nearby authorized machines. The Filter Unit consumes a replaceable wool-based filter and lowers exposure to applicable industrial dust. The Fall Dampener spends suit charge to reduce a hard landing. Players choose a useful loadout for inspection, construction, or regional exploration. Starter Spaceflight supplies vacuum protection. Atomic Suit Engineering extends the fitting interface with three specialized frames.

## Energy, production, and recovery

- The autoclave heater, benches, hangar assembly, and Charge Bay compete for electricity. Set a charging priority and time autoclave jobs, or use a Battery Bank to smooth overlapping loads. The required route works with adequately sized low-voltage generation and scheduling.
- Flight batteries store movable energy and retain their actual charge when packed away. A charged spare from a second Charge Bay can extend a field expedition or recover an aircraft. The Charge Bay extends the Electrical Charging Dock's charging behavior to full flight packs and docked aircraft. The same electrical accounting applies to drone docking, suit charging, and jetpack operation.
- Reserve heat-sensitive inputs and output space at the correct point in each cure. Incomplete structures show the missing block or port. Unloading pauses jobs and releases transient predictions. Recheck a complete structure and valid inventories before resuming.
- Gate flight controls, docking, service, and dispatch on server-owned permissions and states. Persist the occupied pad or flight entity as the aircraft's current location, and restore each serial in only one location after a save.
- Players can keep the Workshop press and simple generator at a remote landing field to make and use spares. Mechanized lines keep supplying steel and actuators as new voltage tiers and aviation tools arrive.

## Factory example

A player links a wool farm to the Layup Table, then notices the autoclave competes with the main actuator line. They run two curing batches in the morning and let the Charge Bay fill the Survey Plane over the rest of the day. The plane flies out to a beacon on a nearby plain and returns with telemetry. After certification the player adds a Survey Drone so the same sensors can report distance and terrain data for their next outpost. In later ages, that factory can send Composite Panels to a laboratory and keep supplying portable tooling for remote installations.

The Age V handoff supplies Composite Panels, Sensor Modules, Control Modules, verified Flight Telemetry and an attributed lunar specimen. The Flight Hangar, Charge Bay, and reusable survey tools continue to serve remote operations as the scientific base expands.

## Survival checks

- Craft the first layup table, autoclave, and sensor bench from earlier-age materials. Use the dried kelp binder route and first-age plate and shaft recipes with hand-fed inputs instead of fluid routing.
- Test the flight-only catch-up route for Lead-Free Cells with Electrical storage research incomplete. Check that the Charge Bay can fill the pack on an adequately sized low-voltage grid before the plane is dispatched.
- Verify that assembling, charging, and piloting the Survey Plane can earn Flight Telemetry with a player-placed marker in reachable Overworld terrain. Try an interrupted flight, a rejected route, another player's plane, and a successfully recovered run.
- Reload during heating and curing, during hangar assembly, and after recovery. Check single output, exactly one persistent aircraft, no copied charge, and uninterrupted evidence attribution.
- Verify that a drone keeps its cargo after a destination fills, that another player cannot claim an assigned flight, and that a serviced suit or aircraft retains its installed modules.

[Aerospace content catalog](../catalog/04-aerospace.md) · [Aerospace](../systems/aerospace.md) · [Equipment](../systems/equipment.md) · [Vehicles](../systems/vehicles.md) · [Robotics](../systems/robotics.md) · [Atomic Age](05-atomic.md)
