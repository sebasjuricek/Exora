# Age V · Atomic

[Progression and dependencies](PROGRESSION.md#ages-iv-to-viii) · [Products](#products) · [Scope](SCOPE.md#vehicles-science-and-exploration)

**Planned age.** The following build details, ratings, variants and operating trials are **proposed**. Carry forward earlier items at their actual capabilities. No completion flag grants access.

Earlier sensors, controls, steel and stable FE supply the laboratory.

## Identity and gameplay loop

Build a scientific complex that observes materials and changes how the factory makes them. Reuse Aerospace Sensor Modules to build a calibratable instrument. Recorded flight telemetry is optional diagnostic data. Measure familiar samples, learn to formulate a process fluid, then manufacture a ceramic that insulates high-load equipment. Afterward the same complex can characterize new recipes and feed a steady supply of advanced materials into Fusion and off-world production.

The manufacturing loop is **collect samples → calibrate and measure → improve the process → manufacture the material**. Operators balance a measured power supply, an instrument schedule, and fluid buffers. Material analysis is optional. Batch processing and physical protection support a Cinder expedition. Atomic generation is elective.

## Progression

| Project | Player action | Output | Where it helps |
| --- | --- | --- | --- |
| **V-1 · Instrument Calibration** | Power a Spectrum Analyzer and apply copper and steel references. | Stored instrument calibration. | Characterize samples. |
| **V-2 · Characterization** | Measure quartz in a calibrated analyzer. | Practical material profile. | Explain properties and later calibration options. |
| **V-3 · Field Ceramic Production** | Route Process Binder from a Wet Chemistry Vat to a Ceramic Kiln, load clay and quartz, and finish a batch of Field Ceramic. Manual transfer between machines works and a configured pipe route can repeat it. | Field Ceramic and an attributed successful Field Ceramic batch. | Access to insulating materials for later high-load components. |
| **V-4 · Shield Suit** | Fit a Shield Powersuit and install the Cinder kit on the Survey Rocket. Optionally test the suit in the chamber. | Physical protection and a rated craft. | Cinder extraction. |
| **V-5 · Cinder expedition** | Fit a Shield suit and use a rated craft. | Return with Cinder Ferrite. | Supply Fusion field hardware. |

A failed scan reports whether the instrument needs calibration, an available sample, sustained power, or output room. Measurements are optional diagnostics and grant no recipe or travel permission. A relocated Analyzer must establish a new local calibration before issuing fresh data.

## Suit Engineering and Cinder

The Fitting Station shows compatible modules, air and charge. The Life Support Test Chamber verifies the fitted equipment's current environment profile. Routes check the protections and reserves used on the trip.

| Frame | Assembly and physical protection | Use and trade-off |
| --- | --- | --- |
| Shield Powersuit · V | Ceramic-lined steel, Control Module, charged cell and standard life support. Fit modules rated for Cinder heat and fictional exposure. | Cinder protection trades movement speed for shielding. A ceramic and composite route kit fits the proposed Aerospace Survey Rocket. |
| Expedition Powersuit · VII | Fit composites, Heat-Shield Tiles, Seal Kits and a precision sensor. Fit cold protection and sufficient air reserve. | Reach Nacre in the deep-range Survey Rocket. Extra reserve and a utility slot support long surveys at the cost of mobility modules. |
| Phase Powersuit · VII | Shape an alloy frame with Field Coil, precision board and Seal Kits at a Nanofabricator. Fit protection for Prism interference. | Stabilize the wearer on Prism at a high electrical draw. Fit an alloy and field-component route kit to the same deep-range craft. |

Cinder has a marked ferrite outcrop within reach of the starting beacon. Mine with a steel tool and return with the actual material. A receipt records the journey for later trips. Prior materials supply every fitting and the route kit. Rebuild lost frames with the same inputs. Air cartridges, standard cells and compatible service modules transfer between frames.

## Laboratory and chemical works

See [products](#products) for planned structures, components, fluids, and alternatives.

| Machine or infrastructure | Placement, inputs, and work | Output and role |
| --- | --- | --- |
| **Spectrum Analyzer** | Powered block with sample tray, Sensor Module, Industrial Controller, and a glass observation face. Calibration reads copper and steel references. Characterization jobs spend an electrical budget and reserve the tray while sampling. | Builds a persistent material profile attached to the operator's instrument. Also tests field-coil stability in Age VI and characterizes samples from orbital prospecting. |
| **Wet Chemistry Vat** | Powered batch machine built at the Assembly Bench from a steel enclosure, Control Module, item ports, and fluid ports. Uses clay, water, and charcoal for a game recipe. Steel and Pressed Plates make its included fill and drain fittings. | **Process Binder** feeds Field Ceramic and a durable sealant recipe. **Washwater** goes to an output tank. Production pauses safely while an output is blocked. |
| **Ceramic Kiln** | Small multiblock with insulated walls made from vanilla bricks, a controller, electric heat input, an ingredient tray, and a Process Binder port. Pour binder over clay and quartz through a selected recipe. | **Field Ceramic** for field coils, heat shielding, chemical machine linings, and later environmental construction. It also fires ordinary bricks and other ceramic recipes with the same controller and heat path. |
| **Clarifier** | Powered utility block with Washwater inlet and physically separate water and solid outlets. Uses the same rated ports as the earlier plant, with no required trial. | Returns part of the water and produces **Mineral Fines**, a partial clay substitute in the Vat and a feedstock for bulk filler recipes. Buffer changes cause controllable pauses. |
| **Atomic Reactor** | Generator multiblock with fictional Token Core socket, coolant buffer, service socket, and electrical outlet. Standard manufactured parts and Field Ceramic form the bay. The electronics read game-only core charge and cooling meters. | Supplies sustained electrical power. Spent Token Cores can be rebuilt in the Assembly Bench using fresh material. Accessible earlier generators keep producing power while the bay is being built or serviced. |

Field Ceramic can be made entirely with inputs from the Overworld or Nether. Quartz is a vanilla ingredient and can be brought in by mining or vanilla trade. Clay, water, charcoal, glass, and copper give earlier extraction and farming a reason to keep running. The Vat and Kiln have independent capacities, so the player can add a second kiln for production or use a spare line for smaller chemical batches.

## Configurable Atomic Reactor

Build a reactor controller from an Industrial Controller, Field Ceramic and a Sensor Module. Build the minimum ceramic-lined casing with a fictional Token Core slot, heat port and rated electrical output. Add shielding banks, casing segments or heat ports to trade room and service capacity for output and reserve. The plant uses a standalone buffer or a future shared heat loop. Make a sealed fictional Token Core from Uranium stock and ceramic hardware at the Assembly Bench using an abstract game recipe. No core or reactor output is needed to manufacture Field Ceramic or fit the first Cinder mission. Service the chamber locally and use replaceable contained modules. Uranium is a proposed resource for this optional route. Its sourcing remains [deferred](SCOPE.md#workshop-through-the-industrial-district).

The panel has Ready, Running, Cooling and Service states with Start, Pause and Safe Stop. A short checklist shows the current blocker. Fictional radiation uses readable local exposure bands. Contamination appears as tagged residue near a service fault. A Cleanup Station from a filter, ceramic housing and Basic Circuit collects residue into a service buffer. Server presets tune exposure and faults. The chamber optionally reports the fitted profile and reserves even when local hazards are disabled.

## Energy and routing

The Spectrum Analyzer rewards consistent delivery across a scan. The Wet Chemistry Vat mostly draws during mixing and separation. The Ceramic Kiln charges an internal heat buffer, then runs jobs while it maintains a temperature band represented by a simple meter. Each machine displays its current throughput cap, storage level, and reason for a pause.

An expanded Age II grid with existing generation and electrical storage can power the whole required route. A battery buffer smooths overlapping jobs, and separate circuits let players keep scanning while scheduling kiln work around generation. A machine keeps completed work and readings when the grid drops. A paused measurement stays provisional until it can collect its required uninterrupted sampling window. Measurements and fabrication each keep their own input reservations.

The Atomic Reactor supplies a bulk load through a separate circuit. Its controls choose a game output setting, forecast core charge, and announce maintenance. Low cooling, blocked servicing, or saturated electrical storage throttles the machine into standby. Existing steam and combustion sources remain available for startup and backup. The design uses invented cores and abstract machine meters.

Atomic introduces proposed Level IV storage with ceramic-lined cells, sealed fittings and a startup reserve. An earlier bank can still run isolated lab loads or supply startup through a rated bridge. Keep thermal and electrical reserves distinct. [Energy storage](ELECTRICAL.md#storage-levels)

## Laboratory applications

Operate the analyzer, vat, kiln and clarifier as independent facilities. The analyzer compares physical samples. The vat supplies binder, and a clarifier recovers water. The optional reactor uses Field Ceramic, earlier controls and sealed game cores. The core workflow reuses ports, tanks and batch controls instead of adding an unrelated chemical chain.

An elective range extension adds fictional containment support and temporary scenario effects to the Age III Range Console contract. The [strategic trial](#optional-defense) stays inside a marked arena. The reactor, lab and expedition routes never require field systems. [Combat](FIELD_SYSTEMS.md)

## Automation and logistics

- Put separate tanks on the Process Binder and Washwater outlets. Belts can supply clay, quartz, and charcoal while pipes deliver water and binder. The Vat and Kiln include manual fittings. Use the local tank buffers and container slots to fill or drain them. Convert to a piped loop when demand grows.
- Assign the Industrial Controller to pause the Vat when its Washwater tank reaches a reserve limit. Route Washwater through a Clarifier or move the stored byproduct to another buffer. Use a comparator or the established control interface for full status.
- Keep a small finished stock of Field Ceramic near the Assembly Bench. An industrial network can reserve a buffer for maintenance and send surplus to fabrication.
- Schedule a scan after its samples arrive. Calibration and data attribution remain jobs of the instrument. A second authorized player can submit a separately attributed job.
- If piping gets disconnected or chunks unload, stop transfers at the first unloaded or unavailable boundary. Reserved inputs and energy already spent stay with the machine job until it resumes, completes, or is safely canceled.

## Factory example

A player adds an enclosed laboratory above the existing workshop. The first circuit powers the Spectrum Analyzer and a battery. A ladder down leads to the Wet Chemistry Vat and Ceramic Kiln on a separately metered branch. Clay and quartz arrive from the same chest line that supplies structural materials. The player measures quartz using the flight program's Sensor Module, starts the first ceramic run by manually moving binder, then installs a pair of tank buffers and a return pipe. Later the same lab can stay online while the rest of the factory pauses for maintenance.

## Survival checks

- Calibrate the analyzer from earlier stock, then repeat a measurement after relocation.
- Power each required machine from prior generation and storage. Verify that the first Vat and Kiln can be built entirely with earlier parts and accessible vanilla materials. Verify there is no dependency on Field Ceramic in the first Kiln build.
- Complete a successful scan and a ceramic batch. Pause both with power loss, full outputs, chunk unload, or save and reload, then resume without duplicated items or evidence. Confirm a previously complete measurement stays available.
- Move Process Binder with a manual container and store Washwater separately. Verify the mission can finish with no network automation, Clarifier, Atomic Reactor or resource expedition.
- Submit work in a shared instrument and verify current permissions and sample ownership.

**Carry forward** — Cinder Ferrite, Field Ceramic, optional Material Profiles, Process Binder, dense thermal and electrical buffers, and a lab that can test later materials and components. The first Fusion machine can build on these capabilities and ordinary grid power. [Fusion](FUSION.md) · [Instruments](#instruments-and-servicing) · [Energy](ELECTRICAL.md#storage-levels) · [Industry](MECHANIZED.md)

## Instruments and servicing

The [Power Meter and Field Meter](ELECTRICAL.md) already read actual supply. Later measurements should live on the instrument, sample, suit or site that produced them. A reading identifies the measured property, uncertainty or relevant conditions and an action. A player with suitable stock can use an existing process without earning a research flag.

## Loadouts and resources

The suit has a reusable frame with environment, mobility, utility, power, and back-slot roles. Modules in the same role can compete for a slot. Compatibility is data-defined by platform, interface, and hazard rating. The environmental role has a dedicated seal and life support interface so a utility tool can be removed without disassembling protection. The fitting preview shows the resulting ratings and expected service needs before applying changes.

| Loadout | Typical work | Tradeoff and dependency |
| --- | --- | --- |
| Industrial | Inspect machinery, perform service, place or recover heavy components | Service and handling modules share carried charge. Routine operation is possible with Workshop tools. |
| Survey | Locate deposits, tag routes, and read environmental conditions | Sensor sweeps spend charge. Waypoints remain useful when a scanner has no charge. |
| Flight utility | Short controlled movement bursts from a Survey Jetpack fitted at the back-slot interface | Travel uses charge or an approved pack resource and leaves room for a mobility reserve rather than large utility storage. The Survey Plane remains the campaign flight path. |
| Extraterrestrial | Suit seals, rated environmental protection, charged Life Support Module, and supply reserve | Exposure consumes resources based on site conditions. The Air Service Rack and dedicated test chamber support safe refilling and preparation. |
| Frontier service | Gravity assistance, survey overlays, or higher reserves in late-game builds | Controlled fields and installed equipment improve the rate and reach of work. A basic physically rated off-world loadout can operate inside rated environments. |

Charge, life-support supply, and seal condition are distinct readouts. Environmental equipment should display its expected duration for the selected environment and the reserve that persists after the planned excursion. Consumption responds to exposure and enabled functions. Flight or utility mode can throttle when reserve is reached. Life support keeps its priority under the proposed default power policy.

## Service and failure

The [Engineer equipment service route](ELECTRICAL.md#engineers-equipment) is the reference for preserving item data through a blocked or interrupted job.

A player leaves a safe room through an airlock after checking the local rating, protection, supply, and return reserve. Stations reuse compatible inventory and energy ports so a factory can stock seals and cartridges. Equipped alterations require the player to be in a safe fitting context. The server checks compatibility, bench access and available output before replacing anything. Ordinary servicing restores usable equipment while preserving installed components and supported reserves. Intentionally venting a proposed pressurized room follows the protective rules in Worlds.

Chamber tests are optional diagnostics and grant no player permission. Each actual suit needs a valid fit and resource reserve in a hazardous environment. Damage, lost charge, low supply and unsuitable protection report separate causes. Low-resource and boundary alerts precede exposure penalties wherever possible. After loading or dimension transfer, inspect protection and local conditions before applying an effect. Required protective gear must be equipped in dangerous areas, including unprotected space. A safe airlock interior or protected vehicle cabin lets the player recover supplies and check faults. [Worlds](ORBITAL_AND_PLANETARY.md#environmental-profile) · [Aerospace](AEROSPACE.md)

## Authority and verification

Worlds reports the local environment. Equipment evaluates actual fitted modules, active configuration, charge, and supply on the server. Guidance, HUD animations, and range overlays are client presentation. Equipment records persist across relog and dimension transfers. Station changes and refills commit once, including when a player disconnects at confirmation. Passive readouts use bounded polling or dirty-state updates.

Tests should exercise safe and hazardous zones, loss of power during fitting, an interrupted diagnostic, two players sharing a bench, a suit removed at a boundary, and emergency return with low supplies. Check that swapping modules cannot copy a charge or report an invalid configuration as safe. Track exact slot and resource tuning in playtests. [Aerospace Age](AEROSPACE.md) · [Fusion Age](FUSION.md) · [Dependency evaluation](DEPENDENCIES.md)

## Modular Atomic Reactor service

Use the same controller interfaces for compact, heat-service and high-output configurations. The plant owns its fictional Token Core, service state and heat allocation. Keep reactor supervision and reserve checks local to the controller. A remote system can read status or request a safe pause through the approved action list. Compare actual heat delivered to a receiver and keep residue handling in the plant's local service buffer. [Reactor configurations](CATALOG.md)

## Products

### Materials characterization

| Content | Status | Access | Inputs, output, and later use |
| --- | --- | --- | --- |
| Flight Telemetry | Reused · IV | Optional flight measurement | Instrument readings for diagnostics. Calibration uses accessible reference samples. |
| Spectrum Analyzer | Proposed | Earlier controls and instrumentation | Industrial Controller, Sensor Module, steel, wiring, and vanilla glass → calibrated sample instrument. Reused for aging industrial lines, field testing in VI, and sample analysis in VII. |
| Reference copper and steel | Reused · I–III | V-1 calibration | Accessible copper and steel samples establish the instrument's baseline. Uses existing material forms. |
| Material Profile | Proposed | Powered characterization | Read calibrated measurements at the analyzer and use them in equipment diagnostics. |

### Processing and chemistry

| Content | Status | Access | Inputs, output, and later use |
| --- | --- | --- | --- |
| Wet Chemistry Vat | Proposed | Steel, controls and ordinary power | Steel enclosure, Control Module, ordinary electricity, and included manual fluid fittings made from Steel and Pressed Plates. Clay, water, and charcoal → Process Binder and Washwater. |
| Process Binder | Proposed | First Vat batch | Stored industrial fluid → Field Ceramic and sealant production. |
| Washwater | Proposed | First Vat batch | Wet Chemistry Vat byproduct → output tank, Clarifier. |
| Ceramic Kiln | Proposed | Brick, controls, heat and appropriate ports | Vanilla brick walls, Control Module, powered heat, and product and feed ports with manual fluid input → ordinary ceramic production and Field Ceramic. |
| Field Ceramic | Proposed | V-3 ceramic production | Clay, quartz, and Process Binder processed at the Ceramic Kiln → Atomic Reactor insulation, Field Coils, Heat-Shield Tiles, and high-load fabrication surfaces. |
| Clarifier | Proposed | Washwater supply | Washwater and power → recovered water and Mineral Fines for reuse. |
| Mineral Fines | Proposed | Clarifier operation | Clarification solids → partial clay substitute or bulk filler stock. |
| Durable sealant | Proposed | Compatible binder recipe | Process Binder in a compatible production recipe → maintenance lining and extended wet-facility servicing intervals. |

### Power and distribution

| Content | Status | Access | Inputs, output, and later use |
| --- | --- | --- | --- |
| Existing generators and storage | Reused · II–IV | A working FE grid | Ordinary grid equipment supports required lab and kiln loads. Can start and back up the Atomic Reactor. |
| Level IV electrical storage | Proposed | Ceramic-lined rated cores, isolated interfaces and prior control stock | Separate startup and laboratory reserves. Heat remains separately metered. [Storage levels](ELECTRICAL.md#storage-levels) |
| Powered heat buffer | Proposed · built into Kiln | Ceramic Kiln frame | Electrical input → buffered heat for scheduled ceramic jobs. Ordinary thermal diagnostics and control rules apply. |
| Item and fluid ports, tanks, pipes | Reused · III | Mechanized logistics | Handle binder, Washwater, water, feedstock, and output without mandatory bespoke transport blocks. |
| Atomic Reactor | Proposed | Field Ceramic, controls and sealed core | Steel structure, Field Ceramic, Control Module, electrical outlet, service socket, and abstract cooling buffer → sustained electrical generation from Token Cores. |
| Token Core | Proposed | Ceramic and game Uranium stock | The Assembly Bench produces a sealed fictional core. |
| Spent Token Core | Proposed | Core charge exhausted | Returned by the Atomic Reactor → Assembly Bench rebuild using fresh game Uranium stock and metered power. Recovers the reusable housing. |

### Atomic power and suit engineering

See the [reactor configurations and products](CATALOG.md), [Field Ceramic equipment set](CATALOG.md) and [Cinder side expeditions](ORBITAL_AND_PLANETARY.md#destinations).

| Entry | Production and use |
| --- | --- |
| Modular Atomic Reactor and Cleanup Station | Configure ceramic casing, controller, temperature service and output. Token Cores use sealed ceramic housings and abstract Uranium stock. A filter, ceramic housing and circuit collect fictional site residue. |
| Shield Powersuit and Cinder route kit | Fit ceramic-lined steel, standard life support and controls. Fit a ceramic/composite kit to the Survey Rocket. Cinder's ferrite outcrop supplies VI field components. |
| Expedition Powersuit | Heat-Shield Tiles, composites, precision sensor and Seal Kits. Fit protection for the Nacre cold profile. |
| Phase Powersuit | Shape alloy with Field Coil, precision control board and Seal Kits at the Nanofabricator. Fit protection for Prism interference. |

## Optional equipment

Proposed set. Ordinary equipment remains usable. A material upgrade alone does not provide rated life support.

| Age and set | Manufacturing and inputs | Trade-off and upkeep |
| --- | --- | --- |
| V · Field Ceramic | The Ceramic Kiln makes liners and edges, the Press and Assembly Bench make steel cores, and the Fitting Station attaches seals and power sockets. | Works around heat and fictional residue. Ceramic needs repair after repeated heavy impacts. Offers hazard assistance for industry and can supply parts for the specialized Shield frame. |

| Set | Pickaxe | Axe | Shovel | Hoe | Sword |
| --- | --- | --- | --- | --- | --- |
| Field Ceramic | Retain work speed in hot zones | Cut hardened fiber stock | Collect fictional residue into a tagged cleanup bag | Service treated soil without mixing residue into it | Wear-resistant guard around hot-biome mobs |

| Set | Helmet | Chestplate | Leggings | Boots |
| --- | --- | --- | --- | --- |
| Field Ceramic | Replaceable dust and residue filter | Thermal lining | Insulated kneeling and handling panels | Heat-resistant soles |

## Optional defense

[Field policy and inherited limits](FIELD_SYSTEMS.md#rules-that-protect-multiplayer-worlds) · Proposed elective extension

Build a **Stillwater** response post after Field Ceramic and calibrated detectors. Line E1 shutters and service lockers for a hardened facility. Fit an insulated inspection robot with an environmental dosimeter and route permitted readings through E2 warnings. A Shield suit responder can designate a safe return point, isolate the affected bay and bring a replacement sampler. Alarm and route capacity remain useful at a civilian lab.

The optional **Pale Sun** strategic missile is an authored E4 scenario token. Fit a ceramic card sleeve with a fictional eclipse or aurora payload to challenge shield props in one registered arena. A warning interval offers evacuation scoring or a strategic defense intercept. Require two distinct authorized confirmations at strategic command. Expiry, revocation or missed heartbeat cancels the pending action. No real nuclear modeling, persistent fallout, terrain alteration or conversion of reactor inventory. Test the radiation response drill with simulated readings, an unavailable detector and strategic effects disabled. Never gate Cinder or reactor service on the drill.
