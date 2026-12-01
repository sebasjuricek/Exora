# Development roadmap

Workshop P0–P4 ship on Java 21 and NeoForge. The next implementation slice is P5, the first Electrical grid. The applied technologies and later milestones below are proposed. Build order follows the smallest working player experience and its technical dependencies. [Progression](PROGRESSION.md) describes what happens in a survival game. [Content catalog](CONTENT_CATALOG.md) describes the planned scope.

## Next implementation milestone

Workshop playable, from vanilla survival ingredients to verified mechanical manufacturing.

| Sequence | Deliverable | Exit check |
| --- | --- | --- |
| P0 · Implemented | Mod bootstrap, packaged JAR, build CI and repository structure. | Build and smoke-launch client and dedicated environment. |
| P1 · Implemented | Workshop Hammer, copper and iron Metal Blanks, survival recipes, original textures, names and ingredient tags. [Recipes and costs](catalog/01-workshop.md#manual-crafting-p1) | Crafted both blanks in a fresh survival world and verified hammer wear, breakage, and save/reload. [Playthrough](ages/01-workshop.md#p1-playthrough) |
| P2 · Implemented | Mounted Hand Crank drives the adjacent Mechanical Press. Copper and iron blanks each yield a matching plate. | GameTests cover base recipe loading, insertion and collection, sided work, interruption, a full output, hopper recovery, reload and dismantling. [Survival test](ages/01-workshop.md#p2-survival-test) |
| P3 · Implemented | Learn Mechanical Working at the Research Bench, earn pressing evidence and present a Workshop Shaft Assembly to open Age II. | The server tests cover crafting, cost retries, shared equipment, job reload, output commitment and commissioning. [Survival walkthrough](ages/01-workshop.md#p3-survival-walkthrough) |
| P4 · Implemented | Learn Rotary Drives, route a Water Wheel through Shaft Segments and a Shaft Coupler, and batch plates with press and drive feedback. | GameTests read P3 progression, reuse the crank, and resume routed work after disconnection, water loss, a machine reload, and output pressure. [Survival walkthrough](ages/01-workshop.md#p4-survival-walkthrough) |
| P5 · Next | Mechanical Dynamo, Low-Voltage Cable, Power Meter and Circuit Bench. | Commission the Electrical grid using a real load and a Basic Circuit. Verify transfer, split/rejoin, overload feedback and the NeoForge energy adapter. |
| P6 · Proposed | Small electrical storage and control options with reliability and usability work. | Keep a compact grid viable, continue the earlier save, and transfer a stable Basic Circuit supply to the first Mechanized prototype. |

[Workshop details](ages/01-workshop.md) · [Electrical details](ages/02-electrical.md)

## Later vertical slices

Exercise the smallest usable subsystem before introducing content variants. P3 saves and P4 drives anchor the Workshop-to-grid transition.

| Slice | Prototype and exit check | Expand after the check |
| --- | --- | --- |
| II · Portable Power | Charge, remove and refit one cell through the same storage path. Confirm a tool's active mode and low-charge fallback. | Full tool and armor sets, diagnostics, portable pumps and backup supply. |
| III · Applied factory | Build the controlled steel line and prove backpressure recovery. Assemble one utility vehicle and one autonomous dock job using shared parts. | Family variants, heavy worksites, rail, marine, crop service, Server Rack and wireless. Verify bounded programs and access revocation. |
| IV · First aerospace expedition | Recover a Survey Plane trial, then complete a Moon round trip with earlier materials, a sealed cabin and a separate return reserve. Restart during travel and verify one vehicle and sample receipt. | Rotorcraft, jets, drones, advanced flight gear and specialist jobs. |
| V · Materials, suits and atomic heat | Produce verified ceramic on an existing grid. Qualify the Shield frame and return Cinder Ferrite without later parts. Separately test a modular Atomic Reactor through safe stop and restart. | Exposure tuning, residue cleanup, alternative plant configurations and all three frame definitions. |
| VI · Productive fusion | Qualify a coil, bootstrap a Nanofabricator on earlier power and meter a useful reactor-powered batch. | Deep-range refit, rights-aware chunk excavation and blueprint placement with stock settlement. |
| VII · Supplied planetary industry | Test Nacre then Prism with a steel tool and prior equipment. Prove operated pressure, a local glass batch and later resupply on the Moon. | Station variants, shipyard fabrication, satellites, flying cars, asteroid supply and local terraforming. After station reservations and shared vehicle modes work, prototype the signature Orbital projects. |
| VIII · Nexus corridor | Prove energy, safe transit, authorized remote work and separate freight on one corridor with a solo player. Unload either site and reconcile each service exactly once. | Multi-site power and freight, Dyson Swarm, Space Elevator, settlements and the conditional Valkron collection. |

Prototype one civilian chassis and one serviced work order before adding more variants. Validate a complete set's shared socket, repair path and individual item modes before tuning the later material sets. Add one optional planetary deposit with a working use in local production before expanding side expeditions. Verify the range controls and server presets separately from civilian vehicle work. Test Valkron conversion on an expendable copy after source and asset terms are agreed. [Applied inventories](CONTENT_CATALOG.md#applied-product-catalogs)

Add prototype acceptance cases for the default solo route, an existing save, shared permissions and the advertised fallback. Before adding variants, check whether the original family has distinct cargo, terrain or work roles. Design constraints and unresolved choices live in the [design review](DESIGN_REVIEW.md).

## Evidence needed for a playable release

- A fresh survival world can complete the slice using its documented starting stock and earlier content. A world saved partway through can finish after restarting.
- Focus automated tests on logic with repeated requests, state transitions, migrations or resource transactions. Add in-world tests when sided ports, blocks, dimensions or authorized ownership matter.
- Exercise two-player use of shared facilities and one-player progression on a dedicated server when the slice introduces multiplayer-relevant state. Record any unresolved mismatches between client presentation and server state.
- Check invalid, missing, or reordered definitions when the slice adds editable data. Measure workloads before introducing large routed factories, vehicle fleets or persistent cross-world services.
- Record actual delivered content, exact limitations and the next implemented step in the changelog, catalog and affected specifications.

[Architecture](ARCHITECTURE.md) · [Design review and open decisions](DESIGN_REVIEW.md)
