# Confirmed decisions

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

This record reflects the master specification, the owner's scope clarification, and the MIT license selected in the original public GitHub repository. Feature details in other documents are proposals where labeled. Amend this record when the owner confirms a design change.

| ID | Confirmed decision |
| --- | --- |
| EX-001 | Exora targets Minecraft Java Edition 1.21.1, NeoForge, and Java 21. Its mod ID is `exora`. |
| EX-002 | Ship one mod JAR with 13 internal development modules. Separate client presentation from server simulation. Support dedicated-server multiplayer and modpack customization. |
| EX-003 | Organize Exora's standard content into eight technological ages. Players build using available ingredients, equipment and infrastructure. Ages, research, certification and mandatory project records confer no crafting or operating permission. Preserve the utility of earlier technologies. |
| EX-004 | Use a hybrid energy architecture. Electrical energy is the primary general-purpose system and exposes NeoForge energy interoperability. Mechanical and thermal energy, fuel, and fictional exotic energy serve distinct uses. |
| EX-005 | Own foundational gameplay systems internally. Evaluate optional external integrations by exact version compatibility, license, maintenance, necessity, and performance. |
| EX-006 | Build functional vertical slices and validate them before expanding content. Prefer data-driven definitions and document known limitations alongside shipped changes. |
| EX-007 | Develop original presentation, mechanics, assets, and progression. Use abstract atomic mechanics and game-balanced fictional combat. |
| EX-008 | Provide eight ages, a major campaign finale, and continued open-ended engineering. Qualified sealed suits are required in unprotected space and hazardous extraterrestrial environments. Aerospace introduces the first sortie and starter suit. Atomic introduces the three-frame program for later routes. |
| EX-009 | The initial repository task establishes the repository and designs the Workshop vertical slice. Gameplay implementation belongs to future development. |
| EX-010 | Exora uses the MIT License selected in the original GitHub repository. |
| EX-011 | Applied technologies use earlier manufacturing and expand what players can build and operate. The Exora Nexus is the campaign finale and supports continued expansion. Military-themed content and the planned Valkron collection are elective, abstract and server-configurable. |
| EX-012 | Age III is Mechanized and Applied Technology. Its civilian industry, power and fuel chains support later aerospace. Ground combat and payloads are elective game systems under EX-011. |
| EX-013 | Age I has no electrical storage. Ages II–VIII introduce Levels I–VII in order. Age II's implemented storage is Level I. Later ratings and compatibility details remain proposals. Each age has a distinct visual and interface identity with shared readable control conventions. |
| EX-014 | Keep the Overworld expansion to crude petroleum and a small number of useful minerals. Seeded, persistent regional reserves supplement physical ore. Established industrial extraction is limited by rate and inputs, without mandatory relocation from depletion. |
| EX-015 | The first petroleum plant serves fuels, industrial feedstock and later aerospace. Age III includes an original digital stock system, drones or robots for distinct jobs, and a car collection. Mining robots bring resources back from abstract paid expeditions. |
| EX-016 | Prioritize useful machines, vehicles, exploration and playable experiments. NPC administration, economic simulation and mandatory transport bureaucracy are outside the core design. |

## Gameplay scope clarification

The owner confirmed that technological ages guide discovery and development. Practical manufacturing chains, physical requirements and shared infrastructure provide survival progression. The Guidebook describes a suggested order. Third-party integrations follow EX-005.

## Superseded proposals

The first Age III outline's renewable Fuel Base, optional Bitumen geology and terrain-mining robot are replaced by crude refining, refinery Bitumen and dock expeditions. Digital storage is a first-class item system now. Extensive rail and marine fleets and settlement management are outside the initial scope. See the [design review](DESIGN_REVIEW.md) for consequences and remaining choices.

## Open decisions

- Concrete content, physical dependencies, alternatives, and the proposed finale are specified in the [age designs](ages/README.md) and [catalog](CONTENT_CATALOG.md). Their status remains proposed until approved.
- Recipe costs, throughput, feedback thresholds, and alternative routes need playtesting. The [design review](DESIGN_REVIEW.md) records the remaining choices.
- Shared machine and network permissions, and public integration APIs remain open. The [architecture](ARCHITECTURE.md) describes proposed seams for these decisions.
