# Development roadmap

The current scope is the repository and design foundation. The next implementation task is the smallest testable Workshop production loop.

| Priority | Milestone | Depends on | Exit criteria |
| --- | --- | --- | --- |
| P0 | Repository scaffold | Java 21 JDK and upstream NeoForge toolchain | One development JAR, expanded mod metadata, build CI, module boundaries, and the design documents. |
| P1 | Workshop manual manufacturing | Scaffold | From a fresh world, gather vanilla materials and use recipes to make a tool and metal blank. Document ingredient tags, original placeholder assets, and the test playthrough. |
| P2 | Mechanical processing | Manual blanks | Hand Crank drives a neighboring Mechanical Press. Verify progress, blocked outputs, chunk unload, and save/reload with no duplicated work or items. |
| P3 | Research and commissioning | Manual manufacturing and mechanical processing | Research Bench buys Mechanical Working once, the press produces capability evidence, and the finished assembly commissions the Workshop. Verify persistence, invalid graphs, invalid requests, and two players using the infrastructure. |
| P4 | Workshop follow-up | Playable Workshop slice | Refine balance and feedback. Prototype shaft routing and one sustained source. Decide which extra early processes and automatic inputs earn a place in the Workshop release. |
| P5 | Electrical slice | Workshop commissioning | Generate power, transfer it through a low-voltage connection, inspect it with a meter, and manufacture a basic circuit with an electrical machine. Exercise NeoForge energy interoperability and network split or merge behavior. |
| P6 | Electrical completion | Electrical slice | Add early storage, protection, improved generation, lab instrumentation, and the grid milestone in small tested increments. Define the handoff to industrial automation. |

P1–P3 are the first proposed gameplay milestone. Keep the campaign path playable at each release boundary. Start advanced systems after the Workshop and Electrical foundations earn their place in playtests. [Workshop scenario and acceptance criteria](ages/01-workshop.md) · [Electrical priorities](ages/02-electrical.md)
