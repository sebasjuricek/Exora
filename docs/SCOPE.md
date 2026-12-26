# Feature scope

Read [progression](PROGRESSION.md) for implementation status and [decisions](DECISIONS.md) for rationale. A feature can be included in the design long before it works in game.

**Included** families belong to the standard design. **Optional** projects can be skipped on the civilian route. **Deferred** work requires a specific future need or decision. **Excluded** concepts are outside the design. Proposed tuning and catalog variants need separate review.

## Workshop through the industrial district

| Family | Design boundary |
| --- | --- |
| [I · Workshop](WORKSHOP.md) | **Included** · Preserve grid recipes, individual strokes, offhand batch forming, one-blank holds and manual recovery. Powered ingot feed saves hammer wear later. |
| II · Electrical and industrial goods | **Included** · Keep local utilities and useful byproducts. Add basic stock links before steel so the first automated line can maintain a bin. Keep ordinary containers and hoppers useful. |
| II–III-C · Survey and resources | **Included** · Keep electrical surveying, manual samples and shared extraction rates. **Deferred** · Add minerals only for a distinct use such as fictional Atomic stock. **Excluded** · Omit separate gas geology and a broad Overworld ore ladder. Refining already supplies gas. |
| II onward · Machine operation and industry | **Included** · Combine shape, free previews, manual instructions and paid placement in construction. Bring the rechargeable setter forward to II. Later constructors and holographic planners can expand project size without gating basic guidance. |
| III-A · Foundry and handling | **Included** · Keep hand-fed steel and visible handling. A local hold stays useful with the network down. |
| III-B · Factory Networks | **Included** · Build the first connected factory on steel and electronics. Keep physical and digital stock, immediate ordinary wired terminal access, crafting, machine supply, monitoring and automatic orders. Reserve delivery tickets for remote delivery and projects. **Deferred** · Introduce wireless access, compute expansion and linked sites when a working service needs them. |
| Robotics | **Included** · Share docks and task custody across C inspection, D logistics, farming, paid mineral expeditions and building, and E patrol. Allow dry civilian builds before oil. **Deferred** · Revisit a fixed arm and specialized attachments when they improve a measured task. **Excluded** · Omit unattended terrain mining to avoid destructive work and distant simulation. |
| III-C · Petroleum works and fuel | **Included** · Keep typed fluids, grades, storage, petrochemicals, service, generation and standby. **Optional** kit supply and monitoring through the factory. Keep a manual start. **Optional** yard fittings, signage, paving and trim help players read a plant. |
| II onward · Energy and storage | **Included** · Keep distinct services and seven electrical storage levels across II–VIII. **Optional** solar, wind and hydro remain planned options for sites with distinct supply needs. **Deferred** · Revisit shared heat recovery when measured demand justifies it. Size power budgets from measured loads. |

## Vehicles, science and exploration

| Family | Design boundary |
| --- | --- |
| III-D · Vehicles and fleets | **Included** · Keep drivable, serviceable vehicles with cargo, parking and recovery. Use shared chassis and service for Juniper, Kestrel, Facet and Relay. **Optional** collectible cars, commercial variants, loader and excavator. **Deferred** · Revisit rail and marine transport when roads and freight leave a clear gap. |
| III-E onward · Field systems | **Optional** secured yards, sensors, command, fictional ordnance, patrol, armored vehicles and later aerospace through cosmic defense. Keep effects fictional and server-controlled. **Excluded** · Omit autonomous targeting by industrial systems and mandatory combat rewards so peaceful worlds keep the full route. |
| III–VIII · Tools, armor and suits | **Optional** Foundry Steel, Composite Weave, Field Ceramic, Ferrite Precision, Nacre Alloy and Prism-Lattice sets extend the implemented Engineer gear. **Included** · Keep fitted life support, seal tests and air service as distinct safety functions. A material set alone cannot qualify a suit. |
| IV · Aerospace and flight | **Included** · Keep composites, instruments, flight and launch grades, survey aircraft, rocket, lander, starter suit and a protected Moon return. **Optional** passenger, rotor, jet, freight and drone families reuse flight service. No collection or flight merit requirement. |
| V · Atomic and instrumentation | **Included** · Keep calibrated samples, processing, coolant recovery, ceramics, Shield, Expedition and Phase frames and Cinder access. **Optional** modular fictional reactor and cleanup equipment. Earlier power must run the laboratory. |
| VI · Fusion | **Included** · Keep coils, precision computing, nanofabrication, productive fusion and deep-range refits. Combine precision attachments, extraction and stocked blueprint work with the planned docks and construction tools so they upgrade installed facilities. |
| VII · Orbital and Planetary, worlds and destinations | **Included** · Keep the Moon → Cinder → Nacre → Prism route, distinctive hazards and stock, sheltered habitats, orbital fabrication, local production and resupply. **Optional** satellites, rovers, expanded stations, shipyards, modular craft, Vector Lift Meridian, Talus Belt prospecting, Tessera climate trials, side deposits and encounters give reasons to revisit sites. Keep required specimens accessible on peaceful settings. |
| VIII · Cosmic Engineering and frontiers | **Included** · Keep Field Lattice, phase transport, stellar supply and the two-site Exora Nexus finale. **Optional** gravity tools, reclamation, replication, habitat and orbital rings, elevators, terraforming and Dyson projects extend play without delaying the finale. |
| VIII · Valkron collection | **Optional and deferred** pending rights, separate identities, coexistence, server controls and verified recovery for any migration. The five device and consumable families remain candidates. No standalone ownership requirement for the campaign. |

## Shared obligations

- **Included** · Keep core server authority, multiplayer, configurable data and recoverable work under the architecture. **Excluded** · Omit research permissions, NPC administration, market simulation and mandatory freight paperwork. Physical equipment and operating conditions determine access.
- **Included** · Keep implemented optional JEI, Patchouli and GeckoLib support with native operation. **Deferred** · Revisit alternate viewers, overlays, equipment slots, scripting, configuration, physics and loader bridges after identifying a need and checking dependencies. Reference projects confer no asset rights.
- **Included** · Apply the art and interaction standard across all ages. Include runtime effects, audio, help and asset masters. Existing assets remain in use until their family is reviewed.

Follow the [catalog](CATALOG.md) to the specification for each retained family. [Mechanized](MECHANIZED.md#phase-boundaries) distinguishes current and forthcoming phase assignments.
