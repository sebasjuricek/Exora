# Age V · Atomic

**Status** — Proposed gameplay. Entry requires Flight System Certified. Material quantities, throughput, and tuning await playtesting.

## Identity and gameplay loop

Build a scientific complex that observes materials and changes how the factory makes them. Use the flight program's sensors and telemetry to build a calibrated instrument. Measure familiar samples, learn to formulate a process fluid, then manufacture a ceramic that insulates high-load equipment. Afterward the same complex can characterize new recipes and feed a steady supply of advanced materials into Fusion and off-world production.

The manufacturing loop is **collect samples → calibrate and measure → improve the process → manufacture and qualify the material**. Operators balance a measured power supply, an instrument schedule, and fluid buffers. Material analysis, batch processing and a protected Cinder expedition form the required path. Atomic generation is elective.

## Progression

| Checkpoint | Player action | Evidence or output | What opens next |
| --- | --- | --- | --- |
| **V-1 · Instrument Calibration** | Use Flight Telemetry in a Research Bench to learn Instrument Fundamentals. Build a Spectrum Analyzer from an Industrial Controller, Sensor Module, steel structure, wiring, and vanilla glass. Connect steady power and calibrate the instrument with copper and steel reference samples. | Server records a successful calibration for this instrument and forwards the campaign checkpoint. | Materials characterization jobs. The same instrument can be recalibrated after relocation. |
| **V-2 · Verified Instrument Data** | Choose the characterization job and feed the calibrated Spectrum Analyzer a quartz specimen. Run the measurement through its complete powered sample and review the material profile at the Research Bench. | Verified Instrument Data is an attributed research record. The measured sample and any acquired data go to their respective output views. | Process Chemistry and Field Materials. The record remains available as a prerequisite for later research. |
| **V-3 · Field Ceramic Production** | Route Process Binder from a Wet Chemistry Vat to a Ceramic Kiln, load clay and quartz, and finish a batch of Field Ceramic. Manual transfer between machines works and a configured pipe route can repeat it. | Field Ceramic and an attributed successful Field Ceramic batch. | Access to insulating materials for later high-load components. |
| **V-4 · Shield Suit Qualified** | Fit a Shield Powersuit, verify the Cinder profile in the chamber and install the Cinder kit on the Survey Rocket. | Verified protection and the initial Cinder permit. | Cinder extraction. |
| **V-5 · Research Complex Certified** | Return from Cinder with the tagged Cinder Ferrite specimen. Review the expedition, verified data and ceramic batch at the Research Bench. | A certified complex and protected expedition for the same operator. | Age VI field qualification. |

A failed scan reports whether the instrument needs calibration, an available sample, sustained power, or output room. Output from jobs started under an authorized scope counts for that scope, including jobs served by shared pipes and power. Player-owned checkpoints persist when a block is moved. A relocated Analyzer must establish a new local calibration before issuing fresh data.

## Suit Engineering and Cinder

Suit Engineering opens after the first Field Ceramic batch and exposes all three frame plans. The Fitting Station shows the required research, compatible modules, charge and air. Each route requires its own qualified loadout, rated craft and reserve. The Life Support Test Chamber from Aerospace verifies the fitted environment profile and prompts a fresh check when a protection requirement changes.

| Frame | Assembly and qualification | Use and trade-off |
| --- | --- | --- |
| Shield Powersuit · V | Ceramic-lined steel, Control Module, charged cell and standard life support. Qualify Cinder's heat and fictional exposure profile. | Cinder protection trades movement speed for shielding. A ceramic and composite route kit fits the existing Survey Rocket. |
| Expedition Powersuit · VII | After Fusion Works Certified, fit composites, Heat-Shield Tiles, Seal Kits and a precision sensor. Qualify cold endurance and air reserve. | Reach Nacre in the deep-range Survey Rocket. Extra reserve and a utility slot support long surveys at the cost of mobility modules. |
| Phase Powersuit · VII | After Nacre return and the first Nacre Alloy batch, shape an alloy frame with Field Coil, precision board and Seal Kits at a Nanofabricator. Qualify the Prism interference profile. | Stabilize the wearer on Prism at a high electrical draw. Fit an alloy and field-component route kit to the same deep-range craft. |

Cinder has a marked ferrite outcrop within reach of the starting beacon. Mine with a steel tool and return with the expedition receipt. Prior materials supply every fitting and the route kit. Rebuild lost frames with the same inputs. Air cartridges, standard cells and compatible service modules transfer between frames.

## Laboratory and chemical works

The [content catalog](../catalog/05-atomic.md) lists planned structures, components, fluids, and alternatives.

| Machine or infrastructure | Placement, inputs, and work | Output and role |
| --- | --- | --- |
| **Spectrum Analyzer** | Powered block with sample tray, Sensor Module, Industrial Controller, and a glass observation face. Calibration reads copper and steel references. Characterization jobs spend an electrical budget and reserve the tray while sampling. | Builds a persistent material profile attached to the operator's research scope. Also tests field-coil stability in Age VI and characterizes samples from orbital prospecting. |
| **Research Bench** | The existing bench can read archived Flight Telemetry and validated profiles when powered lab instruments are nearby or report through an authorized industrial network. Operators can carry samples and claim results at the bench without a network. | Presents experiment selection, prerequisites, completed measurements, and commissioning checks. A measurement grants a capability or knowledge record at its own checkpoint. |
| **Wet Chemistry Vat** | Powered batch machine built at the Assembly Bench from a steel enclosure, Control Module, item ports, and fluid ports. Uses clay, water, and charcoal for a game recipe. Steel and Pressed Plates make its included fill and drain fittings. | **Process Binder** feeds Field Ceramic and a durable sealant recipe. **Washwater** goes to an output tank. Production pauses safely while an output is blocked. |
| **Ceramic Kiln** | Small multiblock with insulated walls made from vanilla bricks, a controller, electric heat input, an ingredient tray, and a Process Binder port. Pour binder over clay and quartz through a selected recipe. | **Field Ceramic** for field coils, heat shielding, chemical machine linings, and later environmental construction. It also fires ordinary bricks and other ceramic recipes with the same controller and heat path. |
| **Clarifier** | Powered utility block with Washwater inlet and physically separate water and solid outlets. Accessible after the player's first Vat batch. | Returns part of the water and produces **Mineral Fines**, a partial clay substitute in the Vat and a feedstock for bulk filler recipes. Buffer changes cause controllable pauses. |
| **Atomic Reactor** | Generator multiblock with fictional Token Core socket, coolant buffer, service socket, and electrical outlet. Standard manufactured parts and Field Ceramic form the bay. The electronics read game-only core charge and cooling meters. | Supplies sustained electrical power. Spent Token Cores can be rebuilt in the Assembly Bench using fresh material. Accessible earlier generators keep producing power while the bay is being built or serviced. |

Field Ceramic can be made entirely with inputs from the Overworld or Nether. Quartz is a vanilla ingredient and can be brought in by mining or vanilla trade. Clay, water, charcoal, glass, and copper give earlier extraction and farming a reason to keep running. The Vat and Kiln have independent capacities, so the player can add a second kiln for production or use a spare line for smaller chemical batches.

## Configurable Atomic Reactor

After a ceramic batch and a ceramic comparison at the Spectrum Analyzer, Core Engineering grants a controller built from an Industrial Controller, Field Ceramic and a Sensor Module. Build the minimum ceramic-lined casing with a fictional Token Core slot, heat port and rated electrical output. Add shielding banks, casing segments or heat ports to trade room and service capacity for output and reserve. The plant uses the existing industrial heat loop or a standalone buffer. The game recipe for catalyst uses redstone and quartz at the calibrated lab. Form reusable Token Cores with the catalyst and ceramic shells at the Kiln and Assembly Bench. Service spent shells with fresh catalyst and power.

The panel has Ready, Running, Cooling and Service states with Start, Pause and Safe Stop. A short checklist shows the current blocker. Fictional radiation uses readable local exposure bands. Contamination appears as tagged residue near a service fault. A Cleanup Station from a filter, ceramic housing and Basic Circuit collects residue into a service buffer. Server presets tune exposure and faults. The chamber qualifies equipment by its fitted profile and reserves even when local hazards are disabled.

## Energy and routing

The Spectrum Analyzer rewards consistent delivery across a scan. The Wet Chemistry Vat mostly draws during mixing and separation. The Ceramic Kiln charges an internal heat buffer, then runs jobs while it maintains a temperature band represented by a simple meter. Each machine displays its current throughput cap, storage level, and reason for a pause.

An expanded Age II grid with existing generation and electrical storage can power the whole required route. A battery buffer smooths overlapping jobs, and separate circuits let players keep scanning while scheduling kiln work around generation. A machine keeps completed work and earned evidence when the grid drops. A paused measurement stays provisional until it can collect its required uninterrupted sampling window. Research and fabrication each keep their own input reservations.

The Atomic Reactor supplies a bulk load through a separate circuit. Its controls choose a game output setting, forecast core charge, and announce maintenance. Low cooling, blocked servicing, or saturated electrical storage throttles the machine into standby. Existing steam and combustion sources remain available for startup and backup. The design uses invented cores and abstract machine meters.

## Research and specializations

| Study | Acquisition | Practical grant |
| --- | --- | --- |
| **Instrument Fundamentals** | Flight System Certified, accessible Flight Telemetry, and an earlier Sensor Module presented as an example. | Spectrum Analyzer construction and calibration. |
| **Materials Characterization** | Achieve V-1 and run a quartz measurement. Later recipes can use profiles from steel, composites, or other deposits. | Verified Instrument Data and visible material suitability for later recipes. |
| **Process Chemistry** | V-2 plus a clay and charcoal sample submitted at the Research Bench. | Wet Chemistry Vat, Process Binder, and Washwater collection. |
| **Field Materials** | V-2 and Process Chemistry. | Ceramic Kiln's Field Ceramic process and first material qualification. |
| **Water Reclamation** | First completed Wet Chemistry Vat batch. | Clarifier, water return loop, and Mineral Fines substitution. |
| **Core Engineering** | Field Ceramic capability and a comparison between Field Ceramic and steel with the Spectrum Analyzer. | Game-only Atomic Reactor and Token Core recipes. |

Researchers can specialize in analytical work and recipe discovery, chemical throughput and water recovery, or bulk electrical generation. Calibration, characterization, binder and ceramic production lead into the required Shield qualification and Cinder sortie. Operators with a large factory can distribute these roles across authorized users and use shared machines with individually attributed jobs.

## Automation and logistics

- Put separate tanks on the Process Binder and Washwater outlets. Belts can supply clay, quartz, and charcoal while pipes deliver water and binder. The Vat and Kiln include manual fittings with their research unlocks. Use the local tank buffers and container slots to fill or drain them. Convert to a piped loop when demand grows.
- Assign the Industrial Controller to pause the Vat when its Washwater tank reaches a reserve limit. Route Washwater through a Clarifier or move the stored byproduct to another buffer. Use a comparator or the established control interface for full status.
- Keep a small finished stock of Field Ceramic near the Assembly Bench. An industrial network can reserve a buffer for maintenance and send surplus to fabrication.
- Schedule a scan after its samples arrive. Calibration and data attribution remain jobs of the instrument, with no unattended transfer of research ownership. A second authorized player can submit a separately attributed job.
- If piping gets disconnected or chunks unload, stop transfers at the first unloaded or unavailable boundary. Reserved inputs and energy already spent stay with the machine job until it resumes, completes, or is safely canceled.

## Factory example

A player adds an enclosed laboratory above the existing workshop. The first circuit powers the Spectrum Analyzer and a battery. A ladder down leads to the Wet Chemistry Vat and Ceramic Kiln on a separately metered branch. Clay and quartz arrive from the same chest line that supplies structural materials. The player measures quartz using the flight program's Sensor Module, commissions the first ceramic run by manually moving binder, then installs a pair of tank buffers and a return pipe. Later the same lab can stay online while the rest of the factory pauses for maintenance.

## Survival checks

- Starting at Flight System Certified, verify Instrument Fundamentals using Flight Telemetry retained by the campaign. An authorized repeat flight can reproduce a missing prerequisite flight record.
- Power each required machine from prior generation and storage. Verify that the first Vat and Kiln can be built entirely with earlier parts and accessible vanilla materials. Verify there is no dependency on Field Ceramic in the first Kiln build.
- Complete a successful scan and a ceramic batch. Pause both with power loss, full outputs, chunk unload, or save and reload, then resume without duplicated items or evidence. Confirm a previously complete measurement stays available.
- Move Process Binder with a manual container and store Washwater separately. Verify the mission can finish with no network automation, Clarifier, or Atomic Reactor.
- Submit shared-machine jobs from two players. Confirm attributed data and production records remain distinct. A traded ceramic block alone carries no commissioning evidence.

**Carry forward** — Cinder Ferrite, Field Ceramic, Verified Instrument Data, Process Binder, dense thermal and electrical buffers, and a lab that can test later materials and components. The first Fusion machine can build on these capabilities and ordinary grid power. [Fusion](06-fusion.md) · [Science](../systems/science.md) · [Energy](../systems/energy.md) · [Industry](../systems/industry.md)
