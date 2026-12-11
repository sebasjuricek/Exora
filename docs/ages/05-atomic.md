# Age V · Atomic

**Status** — Proposed. Earlier sensors, controls, steel and stable FE supply the laboratory.

## Identity and gameplay loop

Build a scientific complex that observes materials and changes how the factory makes them. Reuse Aerospace Sensor Modules to build a calibratable instrument. Recorded flight telemetry is optional diagnostic data. Measure familiar samples, learn to formulate a process fluid, then manufacture a ceramic that insulates high-load equipment. Afterward the same complex can characterize new recipes and feed a steady supply of advanced materials into Fusion and off-world production.

The manufacturing loop is **collect samples → calibrate and measure → improve the process → manufacture the material**. Operators balance a measured power supply, an instrument schedule, and fluid buffers. Material analysis is optional; batch processing and physical protection support a Cinder expedition. Atomic generation is elective.

## Progression

| Project | Player action | Output | Where it helps |
| --- | --- | --- | --- |
| **V-1 · Instrument Calibration** | Power a Spectrum Analyzer and apply copper and steel references. | Stored instrument calibration. | Characterize samples. |
| **V-2 · Characterization** | Measure quartz in a calibrated analyzer. | Practical material profile. | Explain properties and later calibration options. |
| **V-3 · Field Ceramic Production** | Route Process Binder from a Wet Chemistry Vat to a Ceramic Kiln, load clay and quartz, and finish a batch of Field Ceramic. Manual transfer between machines works and a configured pipe route can repeat it. | Field Ceramic and an attributed successful Field Ceramic batch. | Access to insulating materials for later high-load components. |
| **V-4 · Shield Suit** | Fit a Shield Powersuit and install the Cinder kit on the Survey Rocket; optionally test the suit in the chamber. | Physical protection and a rated craft. | Cinder extraction. |
| **V-5 · Cinder expedition** | Fit a Shield suit and use a rated craft. | Return with Cinder Ferrite. | Supply Fusion field hardware. |

A failed scan reports whether the instrument needs calibration, an available sample, sustained power, or output room. Measurements are optional diagnostics and grant no recipe or travel permission. A relocated Analyzer must establish a new local calibration before issuing fresh data.

## Suit Engineering and Cinder

The Fitting Station shows compatible modules, air and charge. The Life Support Test Chamber verifies the fitted equipment's current environment profile. Routes check the protections and reserves used on the trip.

| Frame | Assembly and physical protection | Use and trade-off |
| --- | --- | --- |
| Shield Powersuit · V | Ceramic-lined steel, Control Module, charged cell and standard life support. Fit modules rated for Cinder heat and fictional exposure. | Cinder protection trades movement speed for shielding. A ceramic and composite route kit fits the existing Survey Rocket. |
| Expedition Powersuit · VII | Fit composites, Heat-Shield Tiles, Seal Kits and a precision sensor. Fit cold protection and sufficient air reserve. | Reach Nacre in the deep-range Survey Rocket. Extra reserve and a utility slot support long surveys at the cost of mobility modules. |
| Phase Powersuit · VII | Shape an alloy frame with Field Coil, precision board and Seal Kits at a Nanofabricator. Fit protection for Prism interference. | Stabilize the wearer on Prism at a high electrical draw. Fit an alloy and field-component route kit to the same deep-range craft. |

Cinder has a marked ferrite outcrop within reach of the starting beacon. Mine with a steel tool and return with the actual material. A receipt records the journey for later trips. Prior materials supply every fitting and the route kit. Rebuild lost frames with the same inputs. Air cartridges, standard cells and compatible service modules transfer between frames.

## Laboratory and chemical works

The [content catalog](../catalog/05-atomic.md) lists planned structures, components, fluids, and alternatives.

| Machine or infrastructure | Placement, inputs, and work | Output and role |
| --- | --- | --- |
| **Spectrum Analyzer** | Powered block with sample tray, Sensor Module, Industrial Controller, and a glass observation face. Calibration reads copper and steel references. Characterization jobs spend an electrical budget and reserve the tray while sampling. | Builds a persistent material profile attached to the operator's instrument. Also tests field-coil stability in Age VI and characterizes samples from orbital prospecting. |
| **Wet Chemistry Vat** | Powered batch machine built at the Assembly Bench from a steel enclosure, Control Module, item ports, and fluid ports. Uses clay, water, and charcoal for a game recipe. Steel and Pressed Plates make its included fill and drain fittings. | **Process Binder** feeds Field Ceramic and a durable sealant recipe. **Washwater** goes to an output tank. Production pauses safely while an output is blocked. |
| **Ceramic Kiln** | Small multiblock with insulated walls made from vanilla bricks, a controller, electric heat input, an ingredient tray, and a Process Binder port. Pour binder over clay and quartz through a selected recipe. | **Field Ceramic** for field coils, heat shielding, chemical machine linings, and later environmental construction. It also fires ordinary bricks and other ceramic recipes with the same controller and heat path. |
| **Clarifier** | Powered utility block with Washwater inlet and physically separate water and solid outlets. Uses the same rated ports as the earlier plant, with no required trial. | Returns part of the water and produces **Mineral Fines**, a partial clay substitute in the Vat and a feedstock for bulk filler recipes. Buffer changes cause controllable pauses. |
| **Atomic Reactor** | Generator multiblock with fictional Token Core socket, coolant buffer, service socket, and electrical outlet. Standard manufactured parts and Field Ceramic form the bay. The electronics read game-only core charge and cooling meters. | Supplies sustained electrical power. Spent Token Cores can be rebuilt in the Assembly Bench using fresh material. Accessible earlier generators keep producing power while the bay is being built or serviced. |

Field Ceramic can be made entirely with inputs from the Overworld or Nether. Quartz is a vanilla ingredient and can be brought in by mining or vanilla trade. Clay, water, charcoal, glass, and copper give earlier extraction and farming a reason to keep running. The Vat and Kiln have independent capacities, so the player can add a second kiln for production or use a spare line for smaller chemical batches.

## Configurable Atomic Reactor

Build a reactor controller from an Industrial Controller, Field Ceramic and a Sensor Module. Build the minimum ceramic-lined casing with a fictional Token Core slot, heat port and rated electrical output. Add shielding banks, casing segments or heat ports to trade room and service capacity for output and reserve. The plant uses the existing industrial heat loop or a standalone buffer. Make a sealed fictional Token Core from Uranium stock and ceramic hardware at the Assembly Bench using an abstract game recipe. No core or reactor output is needed to manufacture Field Ceramic or fit the first Cinder mission. Service the chamber locally and use replaceable contained modules. [Terrestrial resources](../systems/resources.md)

The panel has Ready, Running, Cooling and Service states with Start, Pause and Safe Stop. A short checklist shows the current blocker. Fictional radiation uses readable local exposure bands. Contamination appears as tagged residue near a service fault. A Cleanup Station from a filter, ceramic housing and Basic Circuit collects residue into a service buffer. Server presets tune exposure and faults. The chamber optionally reports the fitted profile and reserves even when local hazards are disabled.

## Energy and routing

The Spectrum Analyzer rewards consistent delivery across a scan. The Wet Chemistry Vat mostly draws during mixing and separation. The Ceramic Kiln charges an internal heat buffer, then runs jobs while it maintains a temperature band represented by a simple meter. Each machine displays its current throughput cap, storage level, and reason for a pause.

An expanded Age II grid with existing generation and electrical storage can power the whole required route. A battery buffer smooths overlapping jobs, and separate circuits let players keep scanning while scheduling kiln work around generation. A machine keeps completed work and readings when the grid drops. A paused measurement stays provisional until it can collect its required uninterrupted sampling window. Measurements and fabrication each keep their own input reservations.

The Atomic Reactor supplies a bulk load through a separate circuit. Its controls choose a game output setting, forecast core charge, and announce maintenance. Low cooling, blocked servicing, or saturated electrical storage throttles the machine into standby. Existing steam and combustion sources remain available for startup and backup. The design uses invented cores and abstract machine meters.

Atomic introduces proposed Level IV storage with ceramic-lined cells, sealed fittings and a startup reserve. An earlier bank can still run isolated lab loads or supply startup through a rated bridge. Keep thermal and electrical reserves distinct. [Energy storage](../systems/energy-storage.md)

## Laboratory applications

Operate the analyzer, vat, kiln and clarifier as independent facilities. The analyzer compares physical samples. The vat supplies binder, and a clarifier recovers water. The optional reactor uses Field Ceramic, earlier controls and sealed game cores. The core workflow reuses ports, tanks and batch controls instead of adding an unrelated chemical chain.

An elective range extension adds fictional containment support and temporary scenario effects to the Age III Range Console contract. It prepares a later nuclear-themed missile option. The reactor, lab and expedition routes never require field systems. [Combat](../systems/combat.md)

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

**Carry forward** — Cinder Ferrite, Field Ceramic, optional Material Profiles, Process Binder, dense thermal and electrical buffers, and a lab that can test later materials and components. The first Fusion machine can build on these capabilities and ordinary grid power. [Fusion](06-fusion.md) · [Science](../systems/science.md) · [Energy](../systems/energy.md) · [Industry](../systems/industry.md)
