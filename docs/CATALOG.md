# Content catalog

Search by item or use the family links below. [Progression](PROGRESSION.md) owns status. Each specification owns operation, proposed variants and first uses. For installed quantities and tags, inspect the [recipe data](../src/main/resources/data/exora/recipe), [common tags](../src/main/resources/data/c/tags) and [Exora tags](../src/main/resources/data/exora/tags). Display names live in [English translations](../src/main/resources/assets/exora/lang/en_us.json).

## Shop and field stock

| Family | Find these here | Specification |
| --- | --- | --- |
| Manual manufacturing | Workshop Hammer, Metal Blanks, Hand Crank, Mechanical Press, Pressed Plates, Shaft Assembly, Copper Wire | [Workshop](WORKSHOP.md#operating-the-press) |
| First circuit | Ceramic Insulator, Insulated Cable, Local Cable, Dynamo, Electric Press | [Electrical A](ELECTRICAL.md#first-circuit) |
| Repeat manufacturing | Coal Generator, Power Meter, Reinforced Cable, Wire Mill, Electric Furnace, Electronics Workbench, Formed Case, Contact Strip, Electrical Contact, Basic Circuit, Capacitor, Wound Coil, Control Relay, Electric Motor | [Electrical B](ELECTRICAL.md#phase-b--manufacturing-and-components) |
| Storage and utility | Battery Cell, Portable Battery, Battery Bank, Charging Dock, Disconnect Switch, Fuse Box, Fuse Cartridge, Work Light, Field Meter | [Storage](ELECTRICAL.md#phase-c-local-utility-and-storage) and [levels](ELECTRICAL.md#storage-levels) |
| Thermal and ore processing | Boiler, Engine, Electric Pump, typed pipes, Relief Valve, Ore Crusher, crushed iron and copper | [Steam plant](ELECTRICAL.md#phase-d-steam-drive-and-ore-production) |
| Personal equipment and geological supply | Engineer Drive, heads, panels, tools and armor, Geological Scanner, Survey Stake, Sample Canister, Bauxite, Aluminum Stock | [Equipment](ELECTRICAL.md#engineers-equipment) and [survey](ELECTRICAL.md#field-surveying) |
| Utilities and buildings | Water Storage Tank, Electrical Status Indicator, Ash and Tailings aggregates, flooring, casing, panel and grating | [Utilities](ELECTRICAL.md#phase-f-workshop-utilities) |
| Steel and machining | Refractory Casing, Furnace Controller, Fuel Hatch, Item Port, steel and slag, Power Lathe, rods, axles, Assembly Bench, frames, actuators, controls and drivetrains | [Foundry](MECHANIZED.md#machine-orders) |
| Local handling | Belt Conveyor, Filter Gate, Buffer Crate, Industrial Controller | [Handling](MECHANIZED.md#run-a-local-line) |
| Field production | Pumpjack, Field Still, Service Can, Storage Tank, Field Engine, Grease Mill, bearings, Bitumen, Asphalt, lines, meters and valves | [C1–C2](PETROLEUM.md#commissioning) |
| Gas and tower products | Separator, dresser, drum, materials processing, polymer, rubber, lined cases, tower, Motor Fuel, depot, industrial wiring and Level II storage | [C3–C4](PETROLEUM.md#c3--gas-house) |
| Conversion and power | Liner, Bulk Head, Residue Converter, Carbon Insert, Station Oil, Diesel, Load Governor, Turbine Rotor, Hall and Reserve Relay | [C5–C6](PETROLEUM.md#c5--conversion-works) |
| Stationary factory | Factory Desk, Data Cable, Folio Rack, minimum-stock rule | [Factory Networks](FACTORY.md) |
| Road production | Running Gear, Road Chassis, Vehicle Works, Juniper, Kestrel, Facet, Relay and Vehicle Cradle | [Road Mobility](VEHICLES.md) |
| Security and supply | Security Gate, Watch Post, Pulse Sentry, Pulse Tile, Command Post, Guard Plate and Bastion | [Field Systems](FIELD_SYSTEMS.md) |
| Patrol | Patrol Dock and scout | [Robotics](ROBOTICS.md) |

## Future concepts

| Family | Examples | Design owner |
| --- | --- | --- |
| Local and connected storage | Reader, transfer clips, couplers, dedicated remote terminals, removable folios and chained requests | [Factory](FACTORY.md) |
| Building and mobile labor | Free plan, setter, builder, Robot Dock, Utility Robot, farming, courier and expedition fittings | [Construction](CONSTRUCTION.md) and [Robotics](ROBOTICS.md) |
| Ground transport | Expanded passenger and utility families, collector variants, loader and excavator | [Vehicles](VEHICLES.md#mechanized-fleets) |
| Elective scenarios | Handheld and range gear, fictional effects, Scout Tank and later variants | [Field Systems](FIELD_SYSTEMS.md) |
| Light fabrication and travel | Composites, instruments, aircraft, Launch Propellant, Exploration Suit, lander, Selenite | [Aerospace](AEROSPACE.md#products) |
| Laboratory and protection | Calibration, chemistry, Field Ceramic, Shield, Expedition and Phase frames, Cinder Ferrite, optional reactor | [Atomic](ATOMIC.md#products) |
| Precision production | Field Coil, advanced compute, Nanofabricator, fusion plant, deep-range refit | [Fusion](FUSION.md#products) |
| Outposts | Pressurized habitats, orbital freight, Nacre Alloy, Prism Crystal, Talus and Tessera | [Orbital and Planetary](ORBITAL_AND_PLANETARY.md#destinations) |
| Cross-world projects | Field Lattice, phase service, stellar supply, Exora Nexus and optional megastructures | [Cosmic Engineering](COSMIC_ENGINEERING.md#products) |
| Deferred collection | Five Valkron device and consumable families with separate identity and migration constraints | [Collection](COSMIC_ENGINEERING.md#valkron-collection) |

## Material families

Use common tags only for genuinely interchangeable stock. A finished component retains its identity, count, charge and wear. Keep byproducts useful without requiring an optional processing branch to bootstrap its own inputs. Reuse a part when its physical role remains the same.

### Component families

| Family | Reusable line | Typical reuse |
| --- | --- | --- |
| Sheet, rod and casing | Press plates or form housings at the appropriate press. Cut Steel Rods at the Power Lathe. Prepare aluminum panels where mass is part of a build. | Machine enclosures, body panels, aircraft ribs and service covers. Specify one stocked part family where a recipe would otherwise ask for several equivalent brackets. |
| Steel Frame and structural assembly | Combine rod and plate stock at the Assembly Bench. Change the completed frame profile only where size or environment makes it materially different. | Industrial skids, robot frames, vehicles, refinery equipment, racks and lighter aerospace structures. |
| Motion and drive families | Carry the Workshop Shaft Assembly forward into motors, drivetrain assemblies and the Linear Actuator. Package transmission and bearings inside a reusable gameplay assembly. | Powered workcells, steering, robot arms and mechanical joints. New drive profiles can support tracks, rotors or fixed wing craft without individual fastener inventories. |
| Controls, sensors and power | Use Basic Circuits, Control Relays and conductor stock as known inputs. The Assembly Bench fits controls. A proposed Sensor Bench would verify specialized instruments. Battery recipes use the relevant physical cell rating. | Machine controls, digital storage and networking, robotic modules and flight instrumentation. A diagnostics step measures a real result and carries no unlock currency. |
| Electrical and fluid fittings | Use ceramic separators, reusable seals, rated couplings and compatible port profiles. | Compatible refuel, charging, coolant and pressure services can share metal or gasket stock without swapping the fluids or FE across interfaces. |

Every new family needs an obtainable input path and a consumer worth building. A recipe may specify a compatible tag where the inputs perform the same function. Keep separate identities where an input changes a physical fit, thermal use or output. Start from one fully supported recipe before adding alternate yield or grade.

## Other goods

| Age | Representative goods | Reason |
| --- | --- | --- |
| II · Electrical (implemented) | Iron Casing, Copper Panel, Metal Grating, Ash Aggregate and Industrial Flooring | Build visually readable workshops using plate stock and existing waste products. |
| III · Mechanized | Steel service plates, safety rails, crates and workshop lighting | Make working factory floors easy to read. Avoid a sprawling architectural catalog. |
| IV · Aerospace | Replaceable fairings, launch pad markings and insulated equipment shells | Make servicing and routed flight zones legible. |
| V–VIII · Later science | Replaceable heat liners, pressure windows, worksite probes and field fixtures | Distinguish and service existing hardware or solve one defined environmental problem. |

The later goods are proposals. [Scope](SCOPE.md) governs deferred transport, specialist tools, renewables and optional branches.
