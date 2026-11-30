# Development roadmap

The repository has a Java 21 and NeoForge scaffold. The eight-age campaign is a proposed gameplay design. Build order follows the smallest working player experience and its technical dependencies. [Progression](PROGRESSION.md) describes what happens in a survival game. [Content catalog](CONTENT_CATALOG.md) describes the planned scope.

## Next implementation milestone

Workshop playable, from vanilla survival ingredients to verified mechanical manufacturing.

| Sequence | Deliverable | Exit check |
| --- | --- | --- |
| P0 · Implemented | Mod bootstrap, packaged JAR, build CI and repository structure. | Build and smoke-launch client and dedicated environment. |
| P1 · Implemented | Workshop Hammer, copper and iron Metal Blanks, survival recipes, original textures, names and ingredient tags. [Recipes and costs](catalog/01-workshop.md#manual-crafting-p1) | Crafted both blanks in a fresh survival world and verified hammer wear, breakage, and save/reload. [Playthrough](ages/01-workshop.md#p1-playthrough) |
| P2 · Implemented | Mounted Hand Crank drives the adjacent Mechanical Press. Copper and iron blanks each yield a matching plate. | GameTests cover base recipe loading, insertion and collection, sided work, interruption, a full output, hopper recovery, reload and dismantling. [Survival test](ages/01-workshop.md#p2-survival-test) |
| P3 · Implemented | Learn Mechanical Working at the Research Bench, earn pressing evidence and present a Workshop Shaft Assembly to open Age II. | The server tests cover crafting, cost retries, shared equipment, job reload, output commitment and commissioning. [Survival walkthrough](ages/01-workshop.md#p3-survival-walkthrough) |
| P4 · Next | Improve shop feedback, add basic shaft routing and a sustained drive. | Continue a P3 save. Use an earlier crank for a temporary job and a shaft for continuous work. Verify predictable disconnection and restarting. |
| P5 · Proposed | Mechanical Dynamo, Low-Voltage Cable, Power Meter and Circuit Bench. | Commission the Electrical grid using a real load and a Basic Circuit. Verify transfer, split/rejoin, overload feedback and the NeoForge energy adapter. |
| P6 · Proposed | Small electrical storage and control options with reliability and usability work. | Keep a compact grid viable, continue the earlier save, and transfer a stable Basic Circuit supply to the first Mechanized prototype. |

[Workshop details](ages/01-workshop.md) · [Electrical details](ages/02-electrical.md)

## Later vertical slices

Each row is an independently reviewable target. Build the first playable loop for an age, then deliver its full standard technology set in follow-up slices.

| Slice | Smallest replayable experience | Dependencies to prove and main risk |
| --- | --- | --- |
| Mechanized line | Build steel and actuators, then run a monitored two-stage line that waits for output space and resumes automatically. | Electrical supply, reusable job and item-transfer rules, topology invalidation, and restart without duplicates. |
| Aerospace field mission | Manufacture a composite and flight instrumentation, assemble a Survey Plane, fly a marked local route, recover its data and service it. | Stable parts and control network, distinct vehicle assembly and runtime state, ownership and server-authoritative movement. |
| Atomic research installation | Calibrate one instrument, record Verified Instrument Data, and make Field Ceramic using established power. | Research inputs and verification, bounded fluid/heat processing, fluid reservations, and supported alternatives before abstract generation. |
| Fusion launch qualification | Schedule a Nanofabricator with compute, fabricate launch hardware, and prove suit protection in the test chamber. | Field Ceramic and quality records, meaningful compute limits, suit persistence, exposure feedback and safe failure. |
| First off-world expedition | Build and visit one reachable Moon site, return safely, complete resupply and make Selenite Glass locally. | Clear launch and return state, vehicle and cargo persistence, isolated habitat and hazard handling, dimension and ticket budgets. |
| First interworld corridor | Pair two sites, store and route stellar power, and validate a trip and the receiving site's persistent service. | Cross-dimension authority, matched transfer records, reserves and idempotent recovery after either endpoint unloads. |
| Expansion and scale work | Expand automation, fabrication, vehicle families, settlements, late equipment and megaprojects around proved systems. | Large-factory tick and sync budgets, migration stability and worthwhile reasons for additional blocks and items. |

## Complete each age

A playable milestone proves the advancement loop. The age’s delivery scope also includes its inventory and survival unlocks. Group related technologies into follow-up changes that reuse the tested systems.

| Age | Standard content to deliver alongside its milestone |
| --- | --- |
| [I · Workshop](catalog/01-workshop.md) | Rotary drives and wind power, shaft couplers and load buffering, dies and forming, chutes, kiln salvage, and milling. |
| [II · Electrical](catalog/02-electrical.md) | Storage and charging, motor and winding work, steam and backup generation, ore washing and fluid handling, instrumentation, and powered hauling. |
| [III · Mechanized](catalog/03-mechanized.md) | Scrap and slag recovery, fluid networks and mixing, workcell robots, filters and batch control, stock terminals and permissions, and local freight. |
| [IV · Aerospace](catalog/04-aerospace.md) | Survey and cargo drones, cargo aviation, modular suits and fitting, and assisted mobility. |
| [V · Atomic](catalog/05-atomic.md) | The complete lab and materials processes, washwater recovery, durable sealant, and abstract atomic generation. |
| [VI · Fusion](catalog/06-fusion.md) | Fictional fusion generation, advanced robotic service and handling, and wear-resistant precision tools. |
| [VII · Orbital and Planetary](catalog/07-orbital-and-planetary.md) | Surface operations, scheduled freight, satellite surveys, stations and shipyards, asteroid nickel, and additional settlements and planetary engineering. |
| [VIII · Cosmic Engineering](catalog/08-cosmic-engineering.md) | Dimensional freight, gravity equipment, holographic planning, reclamation and replication, artificial habitats, orbital rings, and staged Dyson construction. |

Record progress against each age inventory. A standard unlock needs an attainable research or operating requirement and at least one documented use. Use the same recipes, power, ownership, and transfer rules proved by the first slice wherever they apply.

## Evidence needed for a playable release

- A fresh survival world can complete the slice using its documented starting stock and earlier content. A world saved partway through can finish after restarting.
- Focus automated tests on logic with repeated requests, state transitions, migrations or resource transactions. Add in-world tests when sided ports, blocks, dimensions or authorized ownership matter.
- Exercise two-player use of shared facilities and one-player progression on a dedicated server when the slice introduces multiplayer-relevant state. Record any unresolved mismatches between client presentation and server state.
- Check invalid, missing, or reordered definitions when the slice adds editable data. Measure workloads before introducing large routed factories, vehicle fleets or persistent cross-world services.
- Record actual delivered content, exact limitations and the next implemented step in the changelog, catalog and affected specifications.

[Architecture](ARCHITECTURE.md) · [Design review and open decisions](DESIGN_REVIEW.md)
