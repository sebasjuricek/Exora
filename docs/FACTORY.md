# The dispatch desk

**III-B design.** Stand at the press and point to the bin that should always have blanks. Later, point to the empty pad beside the first well and ask for everything needed to build the still. The same idea scales from **keep this bin full** to **put this kit here**. Search tells the player *where* stock lives, what is already promised and how it will arrive.

The unit of work is a **delivery ticket**. Pin a destination and an exact list, a machine recipe or the unbuilt part of a plan. The desk lays out a row for each source, route and remaining quantity. Move a ticket from one work area to another before starting, split off a hand-carried portion or pin it to a local board. Walk up to a lit bin and collect the finished kit. A supervised factory is useful even with no digital storage installed.

## Three builds

| Stage | What the player connects | Limits that teach the next step |
| --- | --- | --- |
| II · Local stock | Snap a reader to a chest. Pair a source and destination clip over an insulated item line. Touch a sample, set “keep 8 here, leave 4 there” and inspect direction and last delivery at either end. | Trial one source, one sink, eight segments, four items per 20 ticks on paid FE. Loaded faces only. Show the two counts and a shortage lamp. No site graph, remote search, digital capacity or recursive crafting. A dark link still leaves both containers usable. |
| III-A · Moving parts | Add belts, a filtered branch and a reserve crate between machines. Retain a local controller for inspection and redstone hold. | Visible shared throughput with no desk upkeep. Let a belt cross the aisle while a dedicated clip supplies a quiet side bin. A gate never becomes a general programmable sorter. |
| III-B · Dispatch | Fit a powered desk, wired signal line, shelf couplers and a receiving tray. Name areas by touching a coupler. Attach an optional folio rack, another operator panel or machine interface. | One live desk per connected site. Discover by wiring and label, no numbered channels. Signals carry observations and tickets. Goods need a transport path, fluids a compatible pipe and energy an actual supply. |

**Movement.** Every inventory, rack or tray has a physical address and enabled faces. Direct neighbors can hand off. Longer trips use upgraded item lines with a source buffer and a receiving buffer, a belt with a dedicated landing tray or a courier. A terminal with no route can locate or earmark stock and guide a pickup at its source. It cannot withdraw goods across a broken line. A shared public belt counts as an ordinary export once released. Require an addressed route or handoff confirmation for guaranteed delivery. Show each segment and its bottleneck. Keep II pairs working as independent routes when disconnected.

## Physical shelves and digital folios

- **Shelves** index permitted slots in place. Preserve keep-one, side rules, ownership, charge, damage, names and all data components. Index external containers as estimates until extracted. Never count a double chest twice through two faces. Deduplicate by canonical owner and slot where known. When a handler cannot identify overlapping views, permit one enrolled face and no hard reservation until staging.
- **Folios** are removable ceramic plates with etched copper edges. At a rack, pack a stack into an exact digital entry or unpack it at that rack's physical tray. A sliding tab and notched fill indicator show the mounted plate and remaining capacity. Trial 512 item units and 16 distinct entries per plate. One hundred identical iron plates take one entry and 100 units. Two differently charged tools take two entries. Refuse nested inventories, other folios, unknown oversized data and live machine recovery seals with a reason and a physical shelf option. No fluids inside a folio.
- **Custody** lives in one server record per folio ID. Its one valid handle has a custody generation. Exchange a mounted handle for a sealed, non-stackable item under the same operation. Reject removal while a hard reservation is pending. Loss of power still permits manual isolation and ejection once commitments are settled. Invalidate old handles, quarantine simultaneous claims and provide an owner recovery view. Breaking a rack releases each valid module once. A stale index never holds a second inventory.
- **Working stock** stays on the floor. Set a minimum at the bench and spill excess to a rack, or pin a shelf as hand-pick only. Pull by matching explicit destination policy, then shortest valid route and stable ID. Give local reserves priority. Use separate low/high targets to prevent oscillation. Reject a refill rule feeding its own source. Charge for actual transport and rack operations. Trial the [starter power envelope](PROGRESSION.md) before setting final rates. Polymer and industrial supplies increase density and parallelism later.
- **Fluids** stay in typed tanks. Expose grade, volume, minimum, promised draw, available headroom, actual flow and last blocked port. A ticket may request a metered batch or branch priority. Hold input and output capacity at native process ports or buffer in a dedicated tank. Recheck grade, direction, rate and heat before each batch. Respect valves and local manual control. Neither a signal cable nor a search result moves liquid.

## A ticket in use

A compact view might read as follows. Each row opens the actual cabinet or route, subject to permission.

~~~text
Assembly aisle    Deliver 2 Linear Actuators to Kit tray    [Review]
Steel rod         0 free     Turn 1 ingot at Lathe 1        +2
Shaft assembly    2 ready    Bay A → bench feeder
Iron plate        3 on hand 1 protected for service          2 free
Copper wire       4 ready    Folio 2 → rack tray → feeder
Machine work      9,600 FE  plus handling                    1 turn, 2 fits
~~~

This example uses the baseline [turning](../src/main/resources/data/exora/recipe/turning/01_steel_rod.json) and [assembly](../src/main/resources/data/exora/recipe/mechanized_assembly/02_linear_actuator.json) recipes. Assume the ingot and indicated supplies exist. Spend one ingot and 1,920 FE for two rods, then two shafts, two plates, four wire, both rods and 7,680 FE at the bench. The request finishes on two **accepted deliveries**. If only one fits, show “1 delivered · 1 waiting at bench · clear Kit tray.” Resume that delivery without ordering another pair.

1. **Teach.** At a real station pick a known recipe from its current list. Save its ID, approved substitutions, input and output faces and destination as a reusable ticket. Preview returns, secondary stock and energy. Provide a manual crafting grid with returning leftovers. Start automatic grid work with explicitly supported deterministic recipes, an attached crafting surface and slots for container returns. Reject dynamic or service recipes until an adapter proves all effects.
2. **Quote.** Expand deficits from free stock, accounting for batches, leftovers and other promises. Match tags only to available allowed components. Pick a fixed recipe when alternatives exist, show alternatives on conflict and detect cycles on the active dependency path. Treat reusable tools and returning containers explicitly. Trial depth eight, 64 steps and 16 batches per step. Reject excess with the first unresolved dependency and offer a smaller request. Never reserve energy indefinitely while waiting for a missing part.
3. **Admit.** Recheck permissions, recipe revision, route and receiving capacity. Acquire native commitments in stable order or release the attempt. Hard-reserve only the next executable step and its outputs. Use staged inventory for ordinary handlers. Replan *unstarted* steps on changed availability. Accept a unique ticket ID once. Round-robin runnable tickets with aging. A stalled consumer cannot monopolize the queue.
4. **Execute.** Follow the [custody rules](ARCHITECTURE.md). Each machine acknowledges one step and owns its staged inputs, FE, progress, co-products and completion record. Expose the receipt to the ticket. A hopper's unrelated output, a manual batch or an incrementing batch counter never pays the request. Hold blocked output in the actual machine or a dedicated tray. A partial delivery leaves the balance there.
5. **Repeat.** Add “maintain stock” only after single orders survive interruption. Include in-flight commitments in the target. Offer preview, pause, cancel unstarted, redirect undelivered and inspect last transfer. Completed parts belong to the recipient or remain recoverable. Canceling a parent never refunds finished child work.

## Failure cases to demonstrate

Split the cable after the first rod. Invalidate route permissions and grey stale rows. The side without a desk remains locally usable outside committed slots. A second desk on join isolates the conflicting bridge until an owner selects a controller. Rebuild from loaded owners and reconcile outstanding receipts before resuming. On brownout stop admissions, preserve cargo and offer a local recovery path. On reload reject changed patterns and finish accepted snapshots under the documented policy. Page and filter results server-side. Show available, protected, promised, moving and unreachable separately.

Commission the same kit from chests alone, with a mounted folio and then with a courier. Race two users for the last plate. Eject and remount after delivery, replay a ticket and reload with a full tray. At the refinery fill the bottoms outlet, reserve heater gas and drain just enough for one batch. Reconcile exact components and mB across every break. See [acceptance gates](ROADMAP.md).
