# Design review and remaining decisions

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

**Review baseline:** `9945c7d` on `main`, including the first Age III proposal. The repository has since implemented Mechanized A and prepared the network and order foundations for B. The design below is for later work. Existing production reservations, side-specific ports, bounded FE and fluid graphs, diagnostics, model conventions and JEI/Patchouli adapters are the basis for the next slice.

| Previous weakness | Revision | Measure before expanding |
| --- | --- | --- |
| Age III separated factory, vehicles and fuel into weakly related branches. Biomass-to-Fuel Base did most of the work. | A connected petroleum plant supports road fuel, power, polymers, rubber and aerospace. Steel and earlier FE bootstrap the refinery without its own products. | First oil and steel in an existing world, actual plant power and throughput, and one closed bulk logistics loop. |
| Claim miners physically broke ore, creating pathfinding, loaded-chunk and protection problems. | Paid dock expedition, its saved regional profile, one result and no terrain changes. Real loaded crop tasks remain useful. | Save before and after dispatch and settlement, cancellation, replacing the dock, and overdue jobs after restart. |
| Stock control was an optional inventory index with many escalation concepts. | Make digital storage a real capacity and crafting system. Start with a powered wired network and one processing order. Wireless and larger scheduling extend it later. | One merge and split without new stock, full-drive behavior, and no duplicated result across a machine/network interruption. |
| Short packs and early transport administration made cars and flight potential chores. | Make dependable travel, a collectible car lineup, and compact air facilities part of the fun. Start with three ground hulls and one aircraft. | Real loaded driving and flying with a reserve and a failed recovery, then tune recharge dwell and field handling. |
| Some studies and route trials read as unlocks, and later settlement features overshadowed technology. | Discovery and measurements assist decisions. Components, facilities and environmental protection establish access. Focus later ages on unique science, exploration and engineering. | Reach the Moon on pre-Atomic stock, make the first later material without a missing station, and complete a peaceful campaign with field systems disabled. |
| A generic visual direction did not explain how to tell ages apart. | Give every age a palette, construction language and motion signature with readable shared controls. | Compare idle/active/stalled assets and GUI in mixed-age scenes. |

## Why these six projects

The [expanded B proposal](ages/03-mechanized.md#b--petroleum-and-industrial-power) keeps the original factory-to-vehicles direction under EX-015. It revises the provisional plant architecture. The study builds on the [pre-B engineering work](PRE_PHASE_B_REVIEW.md) at [d1d3da6](https://github.com/sebasjuricek/Exora/commit/d1d3da6). No change to a confirmed decision is requested.

| Choice | Benefit | Cost and decision |
| --- | --- | --- |
| One four-cut controller | Small build, one menu, easy first run | Bypasses most of the industrial development and ties the first useful fuel to four outlets. Keep a two-cut field job and let later machines specialize. |
| Separate crude grades and a second gas geology | More exploration | More searches and pipe variants for the same use. Let location affect shared rate. Keep a single crude type and collect gas in the Separator line. |
| One big adjustable column | Strong silhouette and internal optimization | Buries choices in settings. Use fixed plans, with the player choosing which cuts to run across the yard. Retain only streams that buy a service, manufacturing route or useful split. |
| Extend global pipe range or simulate distant pumping | Convenient supply for an existing base | Breaks loaded work assumptions or makes traversal expensive. Try paired pockets, local buffers and overlapping work areas. Test whether the added regional supply makes surveying too easy. |
| One dual-fuel generator | Simple fuel acceptance | One device erases the difference between outpost, depot and station. Give each stream a different physical home. A local Load Governor addresses unequal demand at the cost of another bounded pair of stores. |
| Require the entire district before mobility | Makes the skyline inevitable | Conflicts with practical progression. Let a compact works export useful stock and make the district attractive through sustained power, production volume and spare capacity. |

### Comparative references

These comparisons inform original design. No external code, models, recipes or dependency enter Exora.

- [Create's stated design goals](https://github.com/Creators-of-Create/Create/blob/mc1.21.1/dev/README.md) emphasize animated arrangements and in-world teaching. Give a builder a visible cause and effect from beam to tank. Keep Exora's metered FE and numbered fixed machines so restarting a well needs no shaft design.
- [Immersive Engineering's 1.21.1 refinery logic](https://github.com/BluSunrize/ImmersiveEngineering/blob/1.21.1/src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks/logic/RefineryLogic.java) distinguishes physical input positions, tanks and output handling. Apply that legibility to Exora's inlet pairs and separate catches. Keep the individual orders small and the routing choice outside each vessel.
- [GregTech CEu Modern's petroleum recipe families](https://github.com/GregTechCEu/GregTech-Modern/blob/9ae372613ba53ff033877647a6ddd2a6df0ab31e/src/main/java/com/gregtechceu/gtceu/data/recipe/serialized/chemistry/PetrochemRecipes.java) show how far successive separation and alternative feed routes can extend. Keep the payoff of returning residue to a useful blend. Avoid a full chemistry discipline, multiple oil species and chains of single-use treatment steps.

## Open balance and implementation questions

- Validate the [proposed region, range and rate targets](systems/resources.md#survey-and-throughput-targets) on several seeds and earlier worlds. Test a reachable crude fallback without making every site equivalent. Tune profile yields against manual mining and local needs.
- Measure how first crude production feels on coal and steam. Tune refinery yields, gas output, renewable siting and electric/fuel endurance together. Numbers in the system specs are prototype targets.
- Validate module counts, crafting limits and disk sizing with mixed stacks and two clients. Tune expedition duration and role overlap before adding more robot modules. Decide how much off-world remote activity to allow based on measured costs.
- Validate vehicle interpolation and control on actual dedicated clients. Tune engine and terrain differences with a small working fleet before committing to the collection. Art approval is per original model.
- Prototype one protected off-world encounter and one remotely linked service before adding more mobs, planets, or megaprojects. Keep optional combat, market systems, extensive rail/marine and administrative gameplay out of the core dependency path.

[Roadmap](ROADMAP.md) · [Save compatibility](SAVE_COMPATIBILITY.md) · [Architecture](ARCHITECTURE.md)
