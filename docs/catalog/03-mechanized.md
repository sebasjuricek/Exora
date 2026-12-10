# Age III · Mechanized and Applied Technology inventory

**Status: Proposed**, except explicitly reused Workshop and Electrical parts. The phases describe a build order. Stations, compatible components, and operating supplies determine what players can make. All costs and yields are tuning candidates. [Age specification](../ages/03-mechanized.md)

## A · Materials and Foundry

| Content | Status | Manufacture and use |
| --- | --- | --- |
| Workshop Pressed Plates and Shaft Assembly | Reuse · I | Light forming, mechanical fixtures and actuator stock. |
| Circuits, Copper Wire, Insulated Cable, Wound Coils, capacitors and contacts | Reuse · II | Control, electrical service and motor stock. Existing generator, cable, meter, dock and fuse recipes remain available. |
| Furnace Controller, Refractory Casing, Fuel Hatch, Item Port | Proposed · Core path | Common iron, fired brick, Pressed Plates, Basic Circuit and cable, deliberately obtainable before steel. |
| Industrial Furnace, Steel Ingot and Furnace Slag | Proposed · Core path | Supply solid fuel for heat and existing FE for control. Process common iron and carbon stock into Steel Ingots and optionally recover slag. |
| Power Lathe, Steel Rod, hubs and bearings | Proposed · Core path | Power a steel machine built with earlier shafts and control stock. Machine rods, wheel and track hardware, drive couplings and later airframe fittings. |
| Assembly Bench, Steel Frame, Linear Actuator | Proposed · Core path | Combine fabricated rods with plates, shafts and Copper Wire. Frames carry equipment. Actuators move braces, arm joints and vehicle implements. |
| Slag Aggregate, recovered stock and seal fittings | Proposed | Use the Recycling Mill to recover slag and accepted scrap. Combine compatible aggregate with Electrical Ash or Tailings stock for roadbeds. Use accessible fiber, leather and binder for seals and wheel fittings. |

## B · Works Power and Production

| Content | Status | Manufacture and use |
| --- | --- | --- |
| Belt Conveyor, Buffer Crate and Filter Gate | Proposed · Core path | Workshop shafts, plates and Circuit-based gates carry reserved material. Separate feeds, reject path and full-buffer signals support repeated work. |
| Industrial Controller and Data Cable | Proposed · Core path | Fabricated steel and Electrical control stock relay status and authorized scheduling. Material and FE still use physical paths. Optional splitters, Smart Hoppers, Batch Counters and status displays add control. |
| Works Generator, Industrial Trunk and meter | Proposed | Frame, actuator, drive, insulated bus and serviceable controls. Provisional 192 FE/t source and 256 FE/t shared trunk section. A dispatchable feed and byproduct handling remain visible. |
| Level II Battery Cell, Portable Battery, Battery Bank, Charging Dock | Proposed | Sealed industrial core, ceramic separation, steel housing, contacts and monitored interfaces. Target 16,000 / 64,000 / 256,000 FE with a 256 FE/t shared bank line. Rated dock and vehicle interfaces use separate charge and supply limits. [All levels](../systems/energy-storage.md) |
| Fuel Processor, Fuel Base and Process Residue | Proposed | Steel and circuit equipment batches charcoal and renewable plant stock with process water, heat and FE. A separate output recovers residue. Optional fictional Bitumen increases bulk feedstock choices. |
| Motor Fuel and Motor Cartridge | Proposed | Reserve Base, filter and processing energy for road grading. Fill a compatible vehicle tank or reusable cartridge using a Fuel Service Port. No battery or direct FE conversion. |
| Feed Tank, Fluid Pump, Fluid Pipe, grade filters and Mixing Vat | Proposed | Separate rated buffers and let authorized pipelines carry typed inputs, outputs or return streams. Shared fittings later support binder, coolants, Flight Fuel and Launch Propellant. |
| Stock Terminal, Storage Drive, Access Panel | Proposed · Expansion | Search or route physical inventories with matched permissions and quotas only after the transfer model is reliable. |

## Applied vehicles and worksites

| Phase | Content | Requirements and use |
| --- | --- | --- |
| C · Mobility | Vehicle Works, Loading Bay, Charge Bay and Fuel Service Port | Assemble serialized hulls from steel and motion, control and drive parts. Prepare an authorized, accessible berth and fit charge or fuel service to match the drivetrain. |
| C · Mobility | Runabout, Utility Wagon, Facet electric pickup | Regular electric and cartridge road vehicles. The original angular Facet uses a protected Level II pack, configurable bed and tow mount. |
| C · Mobility | Cargo Cart, Flatbed, Tanker, Recovery Truck | Carry crates, approved liquids, or an authorized stalled vehicle. Validate payload, return budget, and destination capacity. |
| C · Mobility | Excavator, Wheel Loader, Crawler Crane, shunter, skiff and later family variants | Use fitted mechanisms, surveyed roads or rail, or an authorized mooring. Only expand variant lists once their base service loop works. |
| D · Applied Automation | Workcell Arm and Robot Dock | Actuator, frame, matched control and power inputs. The arm does bounded fixed pick and place. The dock handles berths, charging, parts and authorized task assignment. |
| D · Applied Automation | Claim Miner, Yard Hauler, Service Rover | Install the job-specific head, cargo tray, or service kit. Validate work area, stock, destination, return charge, service interval and permission before dispatch. |
| D · Applied Automation | Programming Terminal, Server Rack, paired masts, controlled agriculture | Add bounded job templates, irrigation, probes and crop collection around live factories. Later worksite, airborne and station fleets share the operating contract. |
| E · Field Systems | Range Console and Range Bench | Build optional game-scenario equipment with shared industrial parts and generic effect modules. Enforce per-mode server rules and use a physical refill and service loop. |
| E · Field Systems | Scout Tank, handheld patterns, Marker Bomb, Signal Missile | A real drivable game vehicle with a controllable turret, four original handheld game roles, and two distinct bounded game effects. Respect authorized modes, ammo reserves, cooldowns, and cleanup. |
| E · Extension | Shield and recovery variants, aircraft fittings and later nuclear-themed scenario payloads | Share vehicle interfaces and opt-in scenario rules. Later payloads stay distinct from civilian propellant and mission budgets. |

[Vehicle families](vehicle-families.md#mechanized-fleets) · [Robotics](../systems/robotics.md) · [Combat](../systems/combat.md) · [Industrial products](industrial-products.md) · [Foundry Steel equipment](tool-and-armor-sets.md) · [Aerospace inventory](04-aerospace.md)
