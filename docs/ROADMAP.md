# Development roadmap

The repository has a Java 21 and NeoForge scaffold. The eight-age campaign is a proposed gameplay design. Build order follows the smallest working player experience and its technical dependencies. [Progression](PROGRESSION.md) describes what happens in a survival game. [Content catalog](CONTENT_CATALOG.md) describes the planned scope.

## Next implementation milestone

Workshop playable, from vanilla survival ingredients to verified mechanical manufacturing.

| Sequence | Deliverable | Exit check |
| --- | --- | --- |
| P0 · Implemented | Mod bootstrap, packaged JAR, build CI and repository structure. | Build and smoke-launch client and dedicated environment. |
| P1 · Next | Register Workshop Hammer and Metal Blank. Provide starter recipes, original prototype textures, names and ingredient tags. | Craft the first items in a fresh survival world. Document provisional costs and the playthrough. |
| P2 · Proposed | Hand Crank drives an adjacent Mechanical Press to produce a Pressed Plate. | Test sided input, progress, full output, partial work and machine reload, including successful recovery without duplicate items. Use an isolated development scenario until the research step is playable. |
| P3 · Proposed | Enable Mechanical Working at the Research Bench. Credit a genuine press operation and commission the Workshop using a Workshop Shaft Assembly. | Play the full survival loop. Exercise cost retries, save/load, two players using shared equipment, and advancement through the bench. |
| P4 · Proposed | Improve shop feedback, add basic shaft routing and a sustained drive. | Continue a P3 save. Use an earlier crank for a temporary job and a shaft for continuous work. Verify predictable disconnection and restarting. |
| P5 · Proposed | Mechanical Dynamo, Low-Voltage Cable, Power Meter and Circuit Bench. | Commission the Electrical grid using a real load and a Basic Circuit. Verify transfer, split/rejoin, overload feedback and the NeoForge energy adapter. |
| P6 · Proposed | Small electrical storage and control options with reliability and usability work. | Keep a compact grid viable, continue the earlier save, and transfer a stable Basic Circuit supply to the first Mechanized prototype. |

[Workshop details](ages/01-workshop.md) · [Electrical details](ages/02-electrical.md)

## Later vertical slices

Each row is an independently reviewable target. Add optional content after its shared contracts and the nearest playable required path work.

| Slice | Smallest replayable experience | Dependencies to prove and main risk |
| --- | --- | --- |
| Mechanized line | Build steel and actuators, then run a monitored two-stage line that waits for output space and resumes automatically. | Electrical supply, reusable job and item-transfer rules, topology invalidation, and restart without duplicates. |
| Aerospace field mission | Manufacture a composite and flight instrumentation, assemble a Survey Plane, fly a marked local route, recover its data and service it. | Stable parts and control network, distinct vehicle assembly and runtime state, ownership and server-authoritative movement. |
| Atomic research installation | Calibrate one instrument, record Verified Instrument Data, and make Field Ceramic using established power. | Research inputs and verification, bounded fluid/heat processing, fluid reservations, and supported alternatives before optional abstract generation. |
| Fusion launch qualification | Schedule a Nanofabricator with compute, fabricate launch hardware, and prove suit protection in the test chamber. | Field Ceramic and quality records, meaningful compute limits, suit persistence, exposure feedback and safe failure. |
| First off-world expedition | Build and visit one reachable Moon site, return safely, complete resupply and make Selenite Glass locally. | Clear launch and return state, vehicle and cargo persistence, isolated habitat and hazard handling, dimension and ticket budgets. |
| First interworld corridor | Pair two sites, store and route stellar power, and validate a trip and the receiving site's persistent service. | Cross-dimension authority, matched transfer records, reserves and idempotent recovery after either endpoint unloads. |
| Branch and scale work | Expand automation, fabrication, vehicle families, settlements, late equipment and megaprojects around proved systems. | Large-factory tick and sync budgets, migration stability and worthwhile reasons for additional blocks and items. |

## Evidence needed for a playable release

- A fresh survival world can complete the slice using its documented starting stock and earlier content. A world saved partway through can finish after restarting.
- Focus automated tests on logic with repeated requests, state transitions, migrations or resource transactions. Add in-world tests when sided ports, blocks, dimensions or authorized ownership matter.
- Exercise two-player use of shared facilities and one-player progression on a dedicated server when the slice introduces multiplayer-relevant state. Record any unresolved mismatches between client presentation and server state.
- Check invalid, missing, or reordered definitions when the slice adds editable data. Measure workloads before introducing large routed factories, vehicle fleets or persistent cross-world services.
- Record actual delivered content, exact limitations and the next implemented step in the changelog, catalog and affected specifications.

[Architecture](ARCHITECTURE.md) · [Design review and open decisions](DESIGN_REVIEW.md)
