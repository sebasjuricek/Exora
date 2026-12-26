# Development roadmap

The overhaul is complete through **Electrical B**, merged in [PR #35](https://github.com/sebasjuricek/Exora/pull/35). [Progression](PROGRESSION.md) tracks playable features individually, including earlier work through Power District. [Scope](SCOPE.md) distinguishes the civilian route from optional projects.

## Current priorities

| Work | Depends on | Done when |
| --- | --- | --- |
| Prepare the separate Age III design revision | Existing foundry and petroleum behavior, current design decisions and [phase boundaries](MECHANIZED.md#phase-boundaries) | The owner has reviewed the scope of B for Factory Networks alone, the proposed eight stages for Field Systems, the placement of robotics and cross-age dependencies. Each stage has an owner, physical inputs, fallback and acceptance case. No gameplay move is implied. |
| Continue the Electrical overhaul from C | A working hand-powered circuit and repeat production through II-B | C storage, protection and service survive interruption and reload. Validate proposed local logistics separately with two chests, reserves and a full destination. |
| Review Electrical D–F in focused changes | Stable power, charged equipment, existing byproducts and manual construction | Demonstrate boiler recovery, both crusher trays, depleted gear, manual sampling and utilities. Prove a manual furnace build before evaluating shared plans and the setter. |

A design review can proceed independently of Electrical implementation. The owner chooses new mechanics and balance. Follow the relevant [checks](../CONTRIBUTING.md) for the requested change.

## Subsequent delivery

- **Foundry and handling.** Retain hand-fed steel, optional slag, direct machine use and local routing. Compare a complete assembly through obstruction, competing viewers, recipe reload and restart before relying on automated orders.
- **Connected factory and mobile work.** Follow the approved Age III revision once available. Prove ordinary access at a powered desk with one chest before adding distributed stock or job scheduling. Account for exact items, FE and receipts during split, retry and reconnect. Demonstrate useful work without petroleum. Validate mobile custody separately.
- **Petroleum and mobility.** Keep all six projects usable manually. Check cold start, blocked co-products, dispatch and the independent Aerospace supply trial. Prove a recoverable vehicle before expanding the collection. Keep optional Field Systems independent of civilian completion.
- **Aerospace onward.** Verify a round trip with local return reserves, laboratory work on earlier power, then deep-range fabrication. Require independent recovery at each site before linking them for the Nexus. The [age specifications](README.md#which-specification-owns-my-change) own the individual experiments.

## Evidence still needed

Carry forward release checks for actual player experience, including a timed fresh survival route, sustained two-client play under chunk turnover, supported-world upgrades on copies and packaged clients with and without optional integrations. Scripted demonstrations and short performance samples answer narrower questions. Record the configuration, observed result and remaining limits in the relevant PR.
