# Age VI · Fusion

**Status** — Proposed gameplay. Entry requires Research Complex Certified. Material quantities, machine sizes, and test budgets await playtesting.

## Identity and gameplay loop

Turn a laboratory and factory into an engineering program capable of preparing a safe first expedition. Qualify field components using the existing research complex, combine electrical storage and compute to run precision fabrication, then commission launch hardware and verify a wearable life-support system on the ground. The player learns to manage loads, certify a modular assembly, and budget consumables for a mission.

The loop is **qualify a component → reserve power and compute → fabricate and assemble → fit, test, and service**. A Fusion Cell supplies large factories with a new sustained generation option. Earlier grids can complete the required path with buffered power and scheduled jobs.

## Progression

| Checkpoint | Player action | Evidence or output | What opens next |
| --- | --- | --- | --- |
| **VI-1 · Field Coil Qualification** | Learn Field Engineering from Verified Instrument Data after Research Complex Certified. Make a Field Coil at the Assembly Bench from Field Ceramic, Copper Wire, and a steel mount. Fit the Spectrum Analyzer with a fixture made from existing parts, then test the coil under a powered curve selected by the researcher. | The Spectrum Analyzer issues a qualified coil record with scope and recipe version. A tested coil remains usable in machine construction. | Quantum facility and precision fabrication construction. |
| **VI-2 · Precision Fabrication** | Build and connect a Quantum Compute Rack and Nanofabricator using the qualified field process, Field Ceramic, Industrial Controller, and other existing parts. Supply buffered power and feedstock. Produce a Heat-Shield Tile and a Seal Kit in separate jobs. | Server records two successful fabrication recipes and releases finished parts through the output buffer. | Launch hardware recipe and the first sealed suit loadout. |
| **VI-3 · Life Support Qualification** | Fit an Exploration Suit with a Seal Kit, Life Support Module, charged suit battery, and filled Air Cartridge. Use a Life Support Test Chamber to complete a simulated vacuum test in the fitted suit, then refill and service it. | Server records elapsed test time and verified air, suit integrity, and power conditions for the wearer's scope. | Life Support Qualified and preflight equipment checks. |
| **VI-4 · Launch Readiness Certified** | At the Assembly Bench build a Launch Assembly from Heat-Shield Tiles, steel, Composite Panels, Control Modules, and a Field Coil. Present the successful assembly job and completed suit trial at the Research Bench. | Launch Readiness Certified. The usable Launch Assembly stays in inventory for first spacecraft construction. | Accessible launch construction in Age VII and authorized first missions. |

Fabrication and suit tracks can proceed in parallel after VI-2. An invalid or interrupted test gives progress feedback and allows a repeat after repair, recharge, or resupply. Consuming a component in one recipe leaves the prior engineering record intact, and retaining a record does not replenish or repair equipment.

## Field facilities and high-precision manufacture

The [content catalog](../catalog/06-fusion.md) lists structures, resources, components, and branches.

| Machine or infrastructure | Inputs, configuration, and operation | Output and subsequent work |
| --- | --- | --- |
| **Field Test Fixture** | Upgrade the existing Spectrum Analyzer with a small fixture assembled from a Sensor Module, iron or steel, and copper wiring. Feed it a newly produced Field Coil and connect stable grid power. | Verifies the game's field stability measurement. Qualifies the process for the operator's scope and keeps the Field Coil available as an item. The fixture can check assemblies returned for repair. |
| **Quantum Compute Rack** | Powered computing block uses Field Ceramic, Field Coils, wires, and Control Modules. Register it with a local Industrial Controller or attach it directly to the first fabrication cell. Allocate a compute slot to a job. | Supplies a capacity allocation while it has power, with a console view of usage and load. Additional racks can serve simultaneous recipes and later trajectory or habitat planning. |
| **Nanofabricator** | Small multiblock with a controller, Field Ceramic lining, Field Coil frame, feedstock port, electrical input, and compute reservation. Charge the pulse buffer before starting. Select a pattern and deliver its components and feedstock. | **Heat-Shield Tiles** from Field Ceramic and Composite Panel stock, **Seal Kits** from Composite Panel offcuts or intact panels and Process Binder, and later satellite, habitat, and robot servicing recipes. |
| **Assembly Bench** | Previous fabrication station assembles Field Coils, rack and chamber parts, Life Support Modules, and the Launch Assembly from earlier components and qualified precision parts. | Brings familiar workshop processes forward. The Launch Assembly is a standardized structural and control kit for the first ship and repeat ship construction. |
| **Suit Fitting Station and Charge Bay** | Earlier aerospace equipment fits the Seal Kit and Life Support Module to the Exploration Suit, checks the battery, and restores charge. The game shows atmosphere status independently from energy. | Produces a sealed suit configuration and prepares it for testing or launch. The VI catch-up recipe uses earlier parts and Flight System Certified so IV's optional suit branch does not obstruct the main route. |
| **Air Service Rack** | Service block with chamber air intake, charge line, and cartridge tray. Fill a reusable Air Cartridge in a breathable location. A supported off-world habitat can supply its own local intake after commissioning. | Holds a reserve supply of air for suits, chamber tests, and mission stock. A spent cartridge is refilled or exchanged; supplying air consumes available verified reserves where the environment requires them. |
| **Life Support Test Chamber** | Compact multiblock with a controller, Seal Kits, Sensor Modules, Composite Panels, and a manual exit into a safe area. Select the vacuum simulation and use the installed suit with one filled Air Cartridge and a charged battery. | Applies normal suit air and energy consumption while simulating exposure. A full pass issues Life Support Qualified. It can also verify repaired or refitted equipment after a mission. |
| **Fusion Cell** | Optional multiblock source, built from Field Coils, Field Ceramic, Heat-Shield Tiles, and Control Modules. Use an ordinary grid startup charge, a game-only thermal buffer, a fictional Fusion Capsule, and an electrical output bus. The Assembly Bench fills the reusable capsule housing using glowstone dust and conventional electricity. The game consumes that mineral feedstock per batch. | Sustained power with a warm-up and ramp-down cadence. The controls report reserve charge, output capacity, and predicted standby. Dedicated output storage can absorb brief supply changes. |

## Research and specializations

| Study | Acquisition | Practical grant |
| --- | --- | --- |
| **Field Engineering** | Research Complex Certified and Verified Instrument Data. | Field Coil and fixture recipes, then access to powered field measurements. |
| **Coherent Computation** | VI-1 and existing industrial control technology. | Quantum Compute Rack and compute job allocation. |
| **Precision Fabrication** | VI-1 and Coherent Computation. The first pattern plans require existing Field Ceramic stock. | Nanofabricator and starter patterns for Heat-Shield Tile and Seal Kit. |
| **Pressure Systems** | VI-2 and a Seal Kit for validation. The VI suit catch-up grants access to the existing Exploration Suit and its fitting infrastructure. | Life Support Module, Air Cartridge, Air Service Rack, Life Support Test Chamber, and verified seal fitting. |
| **Launch Integration** | VI-2 and Flight System Certified. | Launch Assembly recipe and a readiness checklist at the Research Bench. |
| **Fusion Engineering** | VI-2 and an optional repeatable field stability study using the earlier Analyzer. | Fusion Cell and game-only Fusion Capsule recipe. |
| **Adaptive Robotics** | VI-2 and the building or operation of a prior drone. | Replaceable precision gripper and sensor mounts for batch handling, repairs, and inventory inspection. |
| **Precision Tools** | VI-2 and an optional high-load equipment test. | Wear-resistant tool heads for material collection, excavation at resource sites, and later habitat construction. Existing power and equipment mounting rules apply. |

A research grant authorizes new production and test capabilities. It consumes no past certification. A controller shows whether a pattern is unavailable because of research, a missing coil qualification, or a current machine condition.

## Power, compute, and automation

A Nanofabricator job has a starting energy reserve, a running draw, an allocated compute slot, and two stages of physical input handling. The player loads feedstock and usable parts, reserves a pattern and compute allocation, and precharges the buffer from existing generators. At completion the machine exchanges reserved inputs for finished output once. Jobs pause safely if the compute rack loses power, a linked module unloads, or output storage becomes unavailable. A canceled job releases unspent components according to the operation's recorded stage.

The first fabrication cell runs one job at a time. A battery on a dedicated circuit can charge while the rest of the factory makes parts. Players can pair short runs with the outputs of the prior age or install Fusion Cells to keep multiple lines active. Electrical circuits carry general power. Thermal circuits absorb variable behavior through a bounded local buffer. The Cell stays in standby if it falls below its startup reserve or its output has nowhere to go. It can restart from a prior generator or charged storage.

Belts reserve Field Ceramic, Composite Panel, and Control Module stock for regular factory work before sending surplus to the fabrication line. Deliver Process Binder through the Nanofabricator feedstock port by container or pipe. A controller can dispatch one pattern at a time and schedule battery charge, reserve compute slots, and send tiles to the Assembly Bench stock buffer. An upgraded service drone can handle accessible batches and fetch spare parts; belts, pipes, and manual placement all remain usable. Air Service Rack input, chamber test consumables, and suit state belong to the facility or wearer that supplied them.

## Factory example

The player encloses part of their aerospace hangar and puts the Age V instrument on a bench beside it. A Field Coil test unlocks the fabrication recipes. They attach a Quantum Compute Rack without building a factory-wide computer network, charge the Nanofabricator over an existing battery line, and use quartz-derived ceramic and spare composite supply from the aircraft factory. While tiles cure through the precision cycle, they configure a sealed suit. A first chamber run stops early because the suit battery is low, so they restore charge at the Charge Bay and test again. They then stock replacement cartridges and assemble the Launch Assembly. A later Fusion Cell can support spare suit production and stock first orbital construction without altering the qualification steps.

## Survival checks

- Build the fixture, rack, Nanofabricator, chamber, and first Launch Assembly using Age V and earlier materials plus the first products from VI. Verify the first Nanofabricator has no precision-produced components in its construction.
- Reach Launch Readiness Certified using earlier electrical power and storage. Confirm that Atomic Generator Bay, Fusion Cell, adaptive robots, and orbital materials are optional.
- Verify that a player who skipped the optional Aerospace suit branch can make their first Exploration Suit, charge it, and fit it using the Pressure Systems catch-up grant.
- Pause fabrication during low energy, compute loss, full outputs, and a save or reload. Confirm machine and controller agree on the reserved inputs and the released output. Verify already qualified parts can be used even if their original test station is dismantled.
- Confirm the chamber aborts to safe conditions if the participant cancels, power fails, or the test environment unloads. Record credit only while the wearer, suit state, and test session are valid. A successful test is progression evidence; launch checks inspect the current loadout and consumables again.
- Craft and retain the first Launch Assembly. Build extra air supplies from Overworld resources. Verify that first launch construction opens in Age VII with no first-visit off-world input required.

**Carry forward** — Launch Assembly, Heat-Shield Tile, Seal Kit, Life Support Module, filled Air Cartridges, a sealed Exploration Suit, and working compute-backed precision fabrication. [Orbital and Planetary](07-orbital-and-planetary.md) · [Equipment](../systems/equipment.md) · [Aerospace](../systems/aerospace.md) · [Computing](../systems/computing.md)
