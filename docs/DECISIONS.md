# Confirmed decisions

This record reflects the master specification, the owner's scope clarification, and the MIT license selected in the original public GitHub repository. Feature details in other documents are proposals where labeled. Amend this record when the owner confirms a design change.

| ID | Confirmed decision |
| --- | --- |
| EX-001 | Exora targets Minecraft Java Edition 1.21.1, NeoForge, and Java 21. Its mod ID is `exora`. |
| EX-002 | Ship one mod JAR with 13 internal development modules. Separate client presentation from server simulation. Support dedicated-server multiplayer and modpack customization. |
| EX-003 | Advance through eight linear technology ages. Include all documented gameplay technologies, upgrades, destinations and projects in the standard Exora mod. Age milestones measure specific research and engineering achievements. Preserve the utility of earlier technologies. Selected projects advance the campaign. Other applications remain elective research unlocks. |
| EX-004 | Use a hybrid energy architecture. Electrical energy is the primary general-purpose system and exposes NeoForge energy interoperability. Mechanical and thermal energy, fuel, and fictional exotic energy serve distinct uses. |
| EX-005 | Own foundational gameplay systems internally. Evaluate optional external integrations by exact version compatibility, license, maintenance, necessity, and performance. |
| EX-006 | Build functional vertical slices and validate them before expanding content. Prefer data-driven definitions and document known limitations alongside shipped changes. |
| EX-007 | Develop original presentation, mechanics, assets, and progression. Use abstract atomic mechanics and game-balanced fictional combat. |
| EX-008 | Provide eight ages, a major campaign finale, and continued open-ended engineering. Qualified sealed suits are required in unprotected space and hazardous extraterrestrial environments. Aerospace introduces the first sortie and starter suit. Atomic introduces the three-frame program for later routes. |
| EX-009 | The initial repository task establishes the repository and designs the Workshop vertical slice. Gameplay implementation belongs to future development. |
| EX-010 | Exora uses the MIT License selected in the original GitHub repository. |
| EX-011 | Applied technologies use earlier manufacturing and expand what players can build and operate. The Exora Nexus is the campaign finale and supports continued expansion. Military-themed content and the planned Valkron collection are elective, abstract and server-configurable. |

## Gameplay scope clarification

The owner updated EX-003 to include the previously labeled branches in standard Exora gameplay. Players discover their technologies through normal survival progression at the age and prerequisites documented for each unlock. The milestone criteria measure an engineering achievement, while the age catalog describes the full scope of gameplay content. Release slices stage implementation of that scope. Third-party integrations are governed by EX-005.

## Open decisions

- Concrete content, research nodes, age gates, alternatives, and the proposed finale are specified in the [age designs](ages/README.md) and [catalog](CONTENT_CATALOG.md). Their status remains proposed until approved.
- Recipe costs, throughput, feedback thresholds, and alternative routes need playtesting. The [design review](DESIGN_REVIEW.md) records the remaining choices.
- Team membership, progression sharing, and public integration APIs remain open. The [architecture](ARCHITECTURE.md) describes proposed seams for these decisions.
