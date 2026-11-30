# Age I · Workshop

**Status** — Proposed first playable slice. Names, values, and recipe costs are open to playtesting.

The player advances from hand tools to a mechanically powered manufacturing process and demonstrates a working workshop. This slice uses vanilla resource generation and a local power connection so the first playthrough can exercise the complete loop.

## Proposed playthrough

1. Gather wood and stone, mine vanilla copper and iron, and smelt the ores. Use those materials to craft the Workshop Hammer, a manual metal blank, a Research Bench, and a Hand Crank using the starter recipes.
2. Use the Research Bench to learn **Mechanical Working** with a copper sample and an iron sample. The bench shows the cost and available recipes. This research unlocks the Mechanical Press and its pressing process.
3. Craft the Mechanical Press and place the Hand Crank against its mechanical input. Insert a metal blank and turn the crank. The press advances while it receives mechanical work and produces a **Pressed Plate** when the job completes.
4. Use the plate and starter parts to craft a **Workshop Shaft Assembly**. Commission the workshop at the Research Bench. The server checks the assembly, learned research, and a completed pressing job credited to the same player. Commissioning records the milestone once and reveals the entry point for future Electrical research.

The initial crank serves one adjacent machine and has a bounded work contribution per interaction. The press pauses when power is interrupted. A blocked output prevents the next completed job from overwriting inventory or producing duplicates. The assembly is retained after commissioning and can become part of the first shaft line in the follow-up.

## Acceptance criteria for implementation

- Complete the playthrough in survival mode from a new world without cheats or paid research through experience points.
- Withhold press access and commissioning until the corresponding requirements are met. The bench or machine reports missing research, materials, mechanical input, or output room.
- Validate research costs on the server and charge them once, including repeated requests. Commissioning requires actual powered work beyond possession of a traded or otherwise transferred assembly.
- Save and reload during pressing. Persist progress, contents, learned research, and earned milestones without duplicate costs, outputs, or awards.
- Verify a dedicated server with two players sharing a physical workshop. Job attribution goes to the player who starts the authorized operation. A second player using the same bench or machine cannot accidentally claim the first player's work.
- Complete the milestone without optional research, custom world generation, decorative assets, or later-age machinery.

## Following the slice

Prototype shaft routing and one sustained source, likely a water wheel or windmill. Add a small number of reusable parts and one optional process branch after the simple loop feels good. Preserve the hand crank for compact, emergency, and remote setups. [Workshop and Electrical roadmap](../ROADMAP.md)
