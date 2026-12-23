# Exora 2.0 · Design guide

**Start by making one part by hand. Finish by designing the factory that can make it while you are away at the next workbench.** The reward for a new machine should be a new project, a decision about layout or relief from a task the player already understands. A good early factory is worth keeping when the player comes home from the Moon.

**Status** · The code still plays through Power District. This branch establishes the redesign and its evidence. It adds no game content. See the [roadmap](ROADMAP.md) for the current assignment and [copyable prompts](ASSIGNMENTS.md) for a fresh Codex session.

## Where decisions live

| Question | Owner |
| --- | --- |
| What actually exists, what hurts and how do we know? | [Audit of main at 1e3ce30](AUDIT.md) and subsequent [changelog](../CHANGELOG.md) entries |
| What can I make next, and from what? | [Survival route and bootstrap tests](PROGRESSION.md) |
| Who owns a part, a transfer or a job? | [Architecture, persistence and budgets](ARCHITECTURE.md) |
| How do I find, learn and operate a machine? | [Art, sound and interaction standard](ART_AND_UX.md) |
| How do I build, supply and automate a works? | [Construction](CONSTRUCTION.md) · [Factory and storage](FACTORY.md) · [Robots](ROBOTICS.md) |
| What should change in this PR? | [Roadmap and status](ROADMAP.md) · [agent instructions](../AGENTS.md) · [validation](../CONTRIBUTING.md) |

The [baseline library](baseline/README.md) preserves operating instructions, old reviews, catalogs, reference studies and **retired proposals**. Everything under `baseline/` uses its original vocabulary. Read it for evidence or ideas only. In particular, old B1–B6 are today's playable oil projects, assigned to **III-C** in 2.0. Old C becomes III-D and old D becomes III-B. Test names, screenshots, IDs and saved games have not been relabeled.

Use source and reproducible tests for current behavior. Use this decision log and the owning page above for the target. Record a departure here with reason, affected owners and proof required. Keep proposed tuning values on their owning page until measured. A design target is never a shipped feature.

## Decision log

| ID | Direction and reason | Consequence |
| --- | --- | --- |
| 2.0-01 | Keep Minecraft Java 1.21.1, Java 21, NeoForge, `exora`, MIT and one JAR. A package can own a capability without adding a dependency. | Retain dedicated servers, pack overrides and optional integration paths. Preserve original work and third-party notices. |
| 2.0-02 | Infrastructure determines access. Players can trade parts and share shops. | Eight ages are guidance. No research currency, mandatory tour, tracked achievement or previous-machine check. Retain early repair and manual paths. |
| 2.0-03 | Let players automate an actuator **before** they need a yard full of them. | Basic physical distribution in II. Steel, ceramics and Level I power can supply the entire first connected shop in III-B. III-C scales it and supplies vehicles. |
| 2.0-04 | Physical location should matter even when search is convenient. | A shelf, removable digital store or tank owns its contents. The factory plans delivery to a named work area. Separate item, pipe and FE routes keep layout meaningful. |
| 2.0-05 | Teach the build in the world. Spend resources on labor, never on finding out how to build. | One plan drives free previews, manual repair, the powered setter and a supervised builder. Robots reuse ordinary operating rights. Mining uses paid regional expeditions. |
| 2.0-06 | Give every age its own recognizable workshop while retaining the same controls. | Reconsider every asset family, including Workshop and Electrical. Replace in tested families after the prototype comparison. |
| 2.0-07 | Preserve recoverable work without forcing every earlier schema into the redesign. | 2.0 may require a fresh world. Declare the first break before use, protect the original save and test restart within every supported version. |
| 2.0-08 | Make useful civilian projects the route to the Nexus. | Road collections, field systems, military themes and extra destinations remain elective. Keep combat and exotic processes fictional, configurable and playable on peaceful servers. |

These decisions supersede conflicting phase order, preservation requirements and preliminary recipes in the [original record](baseline/DECISIONS.md). The precise game names, budgets, costs and art samples in active pages are working choices for testing.
