# Design review and remaining decisions

**Review baseline:** `9945c7d` on `main`, including the first Age III proposal. The current code and resources implement the Workshop and Electrical Phases A–F. The design below is for later work. Existing production reservations, side-specific ports, bounded FE and fluid graphs, diagnostics, model conventions and JEI/Patchouli adapters are the basis for the next slice.

| Previous weakness | Revision | Measure before expanding |
| --- | --- | --- |
| Age III separated factory, vehicles and fuel into weakly related branches. Biomass-to-Fuel Base did most of the work. | Crude supplies one refinery that supports road fuel, power, polymers, rubber and aerospace. Steel and earlier FE bootstrap the refinery without its own products. | First oil and steel in an existing world, actual plant power and throughput, and one closed bulk logistics loop. |
| Claim miners physically broke ore, creating pathfinding, loaded-chunk and protection problems. | Paid dock expedition, its saved regional profile, one result and no terrain changes. Real loaded crop tasks remain useful. | Save before and after dispatch and settlement, cancellation, replacing the dock, and overdue jobs after restart. |
| Stock control was an optional inventory index with many escalation concepts. | Make digital storage a real capacity and crafting system. Start with a powered wired network and one processing order. Wireless and larger scheduling extend it later. | One merge and split without new stock, full-drive behavior, and no duplicated result across a machine/network interruption. |
| Short packs and early transport administration made cars and flight potential chores. | Make dependable travel, a collectible car lineup, and compact air facilities part of the fun. Start with three ground hulls and one aircraft. | Real loaded driving and flying with a reserve and a failed recovery, then tune recharge dwell and field handling. |
| Some studies and route trials read as unlocks, and later settlement features overshadowed technology. | Discovery and measurements assist decisions. Components, facilities and environmental protection establish access. Focus later ages on unique science, exploration and engineering. | Reach the Moon on pre-Atomic stock, make the first later material without a missing station, and complete a peaceful campaign with field systems disabled. |
| A generic visual direction did not explain how to tell ages apart. | Give every age a palette, construction language and motion signature with readable shared controls. | Compare idle/active/stalled assets and GUI in mixed-age scenes. |

## Open balance and implementation questions

- Validate the [pre-B region, range and rate targets](systems/resources.md#survey-and-throughput-targets) on several seeds and earlier worlds. Guarantee a reachable low-rate crude option without making every site equivalent. Tune profile yields against manual mining and local needs.
- Measure how first crude production feels on coal and steam. Tune refinery yields, gas output, renewable siting and electric/fuel endurance together. Numbers in the system specs are prototype targets.
- Validate module counts, crafting limits and disk sizing with mixed stacks and two clients. Tune expedition duration and role overlap before adding more robot modules. Decide how much off-world remote activity to allow based on measured costs.
- Validate vehicle interpolation and control on actual dedicated clients. Tune engine and terrain differences with a small working fleet before committing to the collection. Art approval is per original model.
- Prototype one protected off-world encounter and one remotely linked service before adding more mobs, planets, or megaprojects. Keep optional combat, market systems, extensive rail/marine and administrative gameplay out of the core dependency path.

[Roadmap](ROADMAP.md) · [Save compatibility](SAVE_COMPATIBILITY.md) · [Architecture](ARCHITECTURE.md)
