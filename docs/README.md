# Exora · Developer guide

**Start by making one part by hand. Finish by designing the factory that can make it while you are away at the next workbench.** The reward for a new machine should be a new project, a decision about layout or relief from a task the player already understands. A good early factory is worth keeping when the player comes home from the Moon.

**[Find a technology](PROGRESSION.md)** → follow its stage to the owning spec, Java classes, recipes and tests → [validate the change](../CONTRIBUTING.md). For example, jump to [II-D2 · Steam Generation](PROGRESSION.md#ii-d2--steam-generation) or [III-C4 · Tower Yard](PROGRESSION.md#iii-c4--tower-yard). One requested behavior can be a complete PR.

**Current baseline.** [PR #31](https://github.com/sebasjuricek/Exora/pull/31) established [bench and recipe contracts](FOUNDATIONS.md). [PR #32](https://github.com/sebasjuricek/Exora/pull/32) merged the [Workshop overhaul](WORKSHOP.md). [PR #34](https://github.com/sebasjuricek/Exora/pull/34) merged [Electrical A](ELECTRICAL.md). Continue through [Electrical B](MANUFACTURING.md). Electrical, foundry and all six petroleum stages are playable with the exceptions marked in the index. Local stock links, the shared plan and setter, networks, robots and vehicles are design targets.

## Where decisions live

| Question | Start here |
| --- | --- |
| What exists and what can I build first? | [Stages and implementation](PROGRESSION.md) · [Supply paths and proposals](ROUTE.md) · [Retained and elective families](SCOPE.md) |
| How do I change, build and test one feature? | [Source map](ARCHITECTURE.md#find-a-feature) · [Dependencies and optional mods](DEPENDENCIES.md) · [Contributor checks](../CONTRIBUTING.md) |
| What must survive a change? | [Authority, saves and performance](ARCHITECTURE.md) · [Art, sound and interaction](ART_AND_UX.md) · [Asset census](ASSET_CENSUS.md) |
| How will automation fit together? | [Construction](CONSTRUCTION.md) · [Factory and storage](FACTORY.md) · [Robots](ROBOTICS.md) |
| Where do I resume? | [Examples and handoff](ASSIGNMENTS.md) · [Agent rules](../AGENTS.md) · [Changelog](../CHANGELOG.md) |
| Where is older evidence? | [Audit at 1e3ce30](AUDIT.md) · [Retired roadmap](ROADMAP.md) · [Baseline library](baseline/README.md) |

The [baseline library](baseline/README.md) preserves operating instructions, reviews, catalogs and earlier designs in their original vocabulary. Archived specifications remain historical evidence. Their feature families keep their recorded status. Consult [feature scope](SCOPE.md) before dropping or replacing a family. Where no change is recorded, retain the original intent for later review. In particular, old B1–B6 are today's playable oil projects, assigned to **III-C** in 2.0. Old C becomes III-D and old D becomes III-B. Test names, screenshots, IDs and saved games have not been relabeled.

Use source and reproducible tests for current behavior. Use this decision log and the owning page above for the target. Record significant decisions here with the reason, affected systems, alternatives where useful and compatibility implications. The owner decides consequential mechanics, balance, dependencies between technologies and creative direction. Keep proposed tuning values on their owning page until measured. A design target is never a shipped feature.

## Design for a survival player

**Teach the action first.** A player can form a plate, connect a chest, inspect a machine or preview a structure without naming a route or reading a wiki. Use useful defaults, remember choices, show actual costs and give the next corrective action in the world or menu. Keep manual fallbacks. Offer automation as relief when the player repeats a task.

**Reveal detail on demand.** A player asking for two actuators sees availability, destination and a remedy for missing stock. A factory designer can inspect component choices, priorities, transfer rates and co-products. Permissions, indexing, receipts, queue limits and reconciliation are engineering responsibilities. Keep them out of the ordinary setup flow.

**Test the difference.** Compare a fresh player and a returning builder on the same starter setup. Count repeated inputs, configuration screens, help lookups, stalled time and useful choices. Watch one mistake and recovery. If a required control merely restates an obvious default, remove it or infer it safely. Do not hide costs, irreversible choices or permission denials.

## Decision log

| ID | Direction and reason | Consequence |
| --- | --- | --- |
| 2.0-01 | Keep Minecraft Java 1.21.1, Java 21, NeoForge, `exora`, MIT and one JAR. A package can own a capability without adding a dependency. | Retain dedicated servers, pack overrides and optional integration paths. Preserve original work and third-party notices. |
| 2.0-02 | Infrastructure determines access. Players can trade parts and share shops. | Eight ages are guidance. No research currency, mandatory tour, tracked achievement or previous-machine check. Retain early repair and manual paths. |
| 2.0-03 | Let players automate an actuator **before** they need a yard full of them. | Basic physical distribution in II. Steel, ceramics and Level I power can supply the entire first connected shop in III-B. III-C scales it and supplies vehicles. |
| 2.0-04 | Make a connected inventory as easy to use as a chest. Keep industrial layout meaningful. | The powered item bus supports ordinary inventory and crafting at any authorized local terminal. Physical stores and digital folios own stock. Delivery tickets serve kits and destinations. Fluids and FE have their own routes. |
| 2.0-05 | Teach the build in the world. Spend resources on labor, never on finding out how to build. | One plan drives free previews, manual repair, the powered setter and a supervised builder. Robots reuse ordinary operating rights. Mining uses paid regional expeditions. |
| 2.0-06 | Give each age a recognizable character. Keep actions and warnings understandable across different interfaces. | Reconsider every asset family, including Workshop and Electrical. Use evidence from representative prototypes. Presentation choices remain open across all families. |
| 2.0-07 | Preserve recoverable work without forcing every earlier schema into the redesign. | The original design allowed a fresh world. Preserve supported saves. A future incompatible change requires an explicit owner decision, a migration strategy, protected backups and compatibility tests before adoption. |
| 2.0-08 | Make useful civilian projects the route to the Nexus. | Road collections, field systems, military themes and extra destinations remain elective. Keep combat and exotic processes fictional, configurable and playable on peaceful servers. |
| 2.0-09 | Historical delivery model, superseded by 2.0-11. Related steps were grouped to reduce handoffs. | Codex can complete related work, fix failures and adapt details without new conversations. Respect the user’s boundaries and never merge without explicit authorization. |
| 2.0-10 | Keep the factory safe today and extensible tomorrow. | Preserve authority, bounded work, recovery and conservation. Tune numerical limits and storage density from evidence without hard-coding the first site size as the final one. |
| 2.0-11 | Scope work to an age, phase, stage or individual technology so a focused change can be reviewed on its own. Technical dependencies determine what else needs attention. | Replaces the old delivery sequence. Keep its evidence. All 27 named Electrical stages are retained. Stage references are editorial, with no change to player access, registry or save IDs. |
| 2.0-12 | Preserve a hand-supplied first oil route alongside the planned factory. An earlier proposal called for a clip and coupler on the pump for readout. | Keep the existing Pumpjack recipe and early power route. Leave a future readout fitting for owner review. The desk and robots need no petroleum, and oil needs neither. |
| 2.0-13 | Let the [Electric Press](ELECTRICAL.md) form ingots directly to save repeated blank preparation. | Keep the Workshop startup bill, blank recipes, metal yield and power rates. The original press remains the unpowered route. |

These decisions supersede conflicting phase order, preservation requirements and preliminary recipes in the [original record](baseline/DECISIONS.md). Treat trial values and art samples as proposals. Preserve live recipes, equipment, costs and behavior until an approved change replaces them.
