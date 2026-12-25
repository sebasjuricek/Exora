# Exora 2.0 · Design guide

**Start by making one part by hand. Finish by designing the factory that can make it while you are away at the next workbench.** The reward for a new machine should be a new project, a decision about layout or relief from a task the player already understands. A good early factory is worth keeping when the player comes home from the Moon.

**Status** · The game runs through Power District. [M1 and M2](FOUNDATIONS.md) landed in PR #31. [M3 Workshop](WORKSHOP.md) implements 04a for review. Preserve the cost of the first tools. Let players prepare stock on the frame and finish one blank per hold, keeping the power-free route for repairs. The first production family uses enamel, a visible stock path and a panel that explains the next action. [Roadmap](ROADMAP.md) · [Asset census](ASSET_CENSUS.md) · [Assignment format](ASSIGNMENTS.md)

## Where decisions live

| Question | Owner |
| --- | --- |
| What actually exists, what hurts and how do we know? | [Audit of main at 1e3ce30](AUDIT.md) and subsequent [changelog](../CHANGELOG.md) entries |
| Which features carry forward, including elective and deferred families? | [Feature scope register](SCOPE.md) |
| What can I make next, and from what? | [Survival route and bootstrap tests](PROGRESSION.md) |
| Who owns a part, a transfer or a job? | [Architecture, persistence and budgets](ARCHITECTURE.md) |
| How do I find, learn and operate a machine? | [Art, sound and interaction standard](ART_AND_UX.md) |
| How do I build, supply and automate a factory? | [Construction](CONSTRUCTION.md) · [Factory and storage](FACTORY.md) · [Robots](ROBOTICS.md) |
| What should change in this PR? | [Roadmap and status](ROADMAP.md) · [agent instructions](../AGENTS.md) · [validation](../CONTRIBUTING.md) |

The [baseline library](baseline/README.md) preserves operating instructions, reviews, catalogs and earlier designs in their original vocabulary. Archived specifications remain historical evidence. Their feature families keep their recorded status. Consult [feature scope](SCOPE.md) before dropping or replacing a family. Where no change is recorded, retain the original intent for later review. In particular, old B1–B6 are today's playable oil projects, assigned to **III-C** in 2.0. Old C becomes III-D and old D becomes III-B. Test names, screenshots, IDs and saved games have not been relabeled.

Use source and reproducible tests for current behavior. Use this decision log and the owning page above for the target. Record a departure here with reason, affected owners and proof required. Keep proposed tuning values on their owning page until measured. A design target is never a shipped feature.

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
| 2.0-07 | Preserve recoverable work without forcing every earlier schema into the redesign. | 2.0 may require a fresh world. Declare the first break before use, protect the original save and test restart within every supported version. |
| 2.0-08 | Make useful civilian projects the route to the Nexus. | Road collections, field systems, military themes and extra destinations remain elective. Keep combat and exotic processes fictional, configurable and playable on peaceful servers. |
| 2.0-09 | Authorize a meaningful milestone and keep smaller checks traceable. | Codex can complete related work, fix failures and adapt details without new conversations. Respect the user’s boundaries and never merge without explicit authorization. |
| 2.0-10 | Keep the factory safe today and extensible tomorrow. | Preserve authority, bounded work, recovery and conservation. Tune numerical limits and storage density from evidence without hard-coding the first site size as the final one. |

These decisions supersede conflicting phase order, preservation requirements and preliminary recipes in the [original record](baseline/DECISIONS.md). The precise game names, budgets, costs and art samples in active pages are working choices for testing.
