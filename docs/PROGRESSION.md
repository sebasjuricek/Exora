# Technological progression

The campaign follows eight ages. Each age admits the player to a set of related technologies, then asks them to demonstrate an engineering capability in survival. The names, checkpoint rules, and advancement signals below are proposals. The owning age specification gives the working sequence and the catalog records which content makes it possible. [Confirmed decisions](DECISIONS.md) · [Age specifications](ages/README.md) · [Content catalog](CONTENT_CATALOG.md)

## Campaign map

```mermaid
flowchart LR
    Start[Vanilla survival] --> I[Workshop]
    I -->|Workshop Commissioned| II[Electrical]
    II -->|Grid Commissioned| III[Mechanized]
    III -->|Automated Line Certified| IV[Aerospace]
    IV -->|Flight System Certified| V[Atomic]
    V -->|Research Complex Certified| VI[Fusion]
    VI -->|Launch Readiness Certified| VII[Orbital and Planetary]
    VII -->|Off-World Industry Certified| VIII[Cosmic Engineering]
    VIII -->|Interworld Network Commissioned| End[Open-ended engineering]
```

| Age | Entry and earliest operating infrastructure | Required demonstrations | Advancement and exported capability |
| --- | --- | --- | --- |
| [I · Workshop](ages/01-workshop.md) | Vanilla survival, smelting, crafting and gathering | Make starter tooling and a Metal Blank. Learn Mechanical Working using samples. Run a Hand Crank against a Mechanical Press, make a Pressed Plate, and form a Workshop Shaft Assembly. | **Workshop Commissioned** · Manual fabrication and verifiable mechanical work. |
| [II · Electrical](ages/02-electrical.md) | Workshop Commissioned; Crank, plates and shaft assembly | Wind or drive a Mechanical Dynamo. Connect a real load through Low-Voltage Cable and a Power Meter. Make a Basic Circuit in the supplied Circuit Bench and sustain the metered run. | **Grid Commissioned** · Usable electrical grid, copper wiring, circuit production and metering. |
| [III · Mechanized](ages/03-mechanized.md) | Grid Commissioned; low-voltage supply, circuits and workshop parts | Make steel, turn Steel Rods, assemble Linear Actuators and connect an Industrial Controller. Run the linked line unattended, then block and drain the output to demonstrate recovery. | **Automated Line Certified** · Reusable precision motion components and supervised production. |
| [IV · Aerospace](ages/04-aerospace.md) | Automated Line Certified; steel, actuators, controls and early electrical infrastructure | Lay up and cure Composite Panels, build Sensor and Control Modules, and assemble the Survey Plane at the Flight Hangar. Complete a local survey, return and service the vehicle. | **Flight System Certified** · Flight Telemetry, composites, instrumentation, and serviceable flight and suit platforms. |
| [V · Atomic](ages/05-atomic.md) | Flight System Certified; telemetry, precision components, sensors and scalable earlier power | Calibrate powered scientific instruments using local references. Record Verified Instrument Data. Process a binder and manufacture Field Ceramic in the research complex. | **Research Complex Certified** · Verified data and specialty materials for field engineering, insulation and seals. |
| [VI · Fusion](ages/06-fusion.md) | Research Complex Certified; Field Ceramic, instrumentation and existing electrical generation | Qualify a field coil, fabricate with a Nanofabricator and Quantum Compute Rack, and validate a sealed Exploration Suit with a Life Support Module. Fabricate the Launch Assembly. | **Launch Readiness Certified** · Qualified life support, thermal shielding, precision fabrication and launch hardware. |
| [VII · Orbital and Planetary](ages/07-orbital-and-planetary.md) | Launch Readiness Certified; surface-built launch hardware, suit and life support | Launch and retain a way home. Deploy habitable shelter, verify a separate resupply, and process locally gathered Selenite Regolith into Selenite Glass off-world. | **Off-World Industry Certified** · A supplied off-world base, extraterrestrial optical material and two viable logistics endpoints. |
| [VIII · Cosmic Engineering](ages/08-cosmic-engineering.md) | Off-World Industry Certified; two stocked sites, qualified off-world access and Selenite Glass | Produce a Field Lattice. Pair Phase Gates, supply the destination using a Stellar Collector and Stellar Relay, sustain an imported electrical load, and prove transit on the same route. | **Interworld Network Commissioned** · A working cross-world transport and power corridor and access to open-ended megaprojects. |

## Major production chains

| Chain | Transfer between ages | Continued use |
| --- | --- | --- |
| Shaping and motion | Metal Blank → Pressed Plate → Workshop Shaft Assembly → Linear Actuator | Shafts still power shops and isolated Dynamos. Actuators become factory, flight and handling hardware. |
| Electrical and control | Copper Wire → Insulated Cable and Low-Voltage Cable → Basic Circuit → Industrial Controller or Control Module | Power meters and low-voltage feeders retain a role at remote sites. The control line serves instruments, machines and aircraft. |
| Structure and protection | Steel Ingot → Steel Rod and frame parts → Composite Panel or assemblies → exploration equipment and reinforced off-world builds | Steel remains useful for frames and motion. Composite Panels serve vehicles and light structures, and Field Ceramic adds specialized protection. |
| Discovery and precision | Survey Plane → Flight Telemetry → calibrated instrument run → Verified Instrument Data and Field Ceramic → field coil qualification → precision fabrication | Existing labs calibrate later instruments. Ceramic enters shielding, life support and fictional field hardware. |
| Off-world supply | Heat-Shield Tile, Seal Kit and Launch Assembly → first expedition → safe shelter and verified deliveries → local Selenite Glass | Keep material freight and service routes operating as the phase network grows. |
| Dimensional infrastructure | Selenite Glass and precision parts → Exotic Resonator → Field Lattice → paired Phase Gates and Stellar Relay | Existing grids, buffers, power generation and safe terminals become nodes of larger networks. |

Recipes describe physical flow. Knowledge and milestones describe authorization and verified work. For example, a Basic Circuit can be moved between inventories but crafting or receiving it alone does not establish a certified electrical grid. Age specifications state which operations require authorization and which evidence the server records. [Research](RESEARCH.md) · [Science](systems/science.md)

## Checkpoints, verification, and branch choice

- Each age defines checkpoints in order of earliest availability. Independent checkpoints can be completed in either order when their prerequisites are met. Its final checkpoint verifies the required evidence and exposes the next age entry in the research view.
- Within an age, spend representative materials on a practical research unlock, then use the unlocked recipe, facility, or operating mode. Earned knowledge survives dismantling. Machines can only operate while their physical requirements are valid.
- Milestone evidence comes from completed server-observed operations, such as a logged loaded meter run, controlled production line, recovered survey flight, separate supply delivery, or received interworld transfer. A bench or terminal displays the scope and missing requirements before commissioning.
- Scope starts per player. Shared infrastructure and tradable components support cooperation. Work is credited according to the operation's authorized ownership at start and confirmed completion. Shared campaign membership, guest access and migration require later design approval.
- Each age exposes its full set of standard technologies. Unlocks have their own prerequisites and play a practical role in survival, including atomic generation, higher-output fusion generation, and orbital settlements. Advancement verifies the documented milestone and can use existing infrastructure where it meets the requirements.
- Failures should include a recovery action. Paused processes report the blocking input or capacity, aborted flights preserve outstanding transit state, and late routes keep a reserve before accepting external loads. Evidence is recorded after success and remains durable after ordinary failures.

The [design review](DESIGN_REVIEW.md) walks the main path for ordering errors, circular dependencies and open choices. Implementation stages and test gates live in the [development roadmap](ROADMAP.md).
