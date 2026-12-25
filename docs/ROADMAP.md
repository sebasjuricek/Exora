# Archived implementation roadmap

> **Historical record through the review of [PR #32](https://github.com/sebasjuricek/Exora/pull/32), now merged.** The instructions, statuses and ordering below are retired. Use [Age → Phase → Stage](PROGRESSION.md) to choose work and [the contributor guide](../CONTRIBUTING.md) for validation. Original identifiers and acceptance cases remain here for earlier review links.

**01** landed in [PR #30](https://github.com/sebasjuricek/Exora/pull/30) and **M1–M2** landed in [PR #31](https://github.com/sebasjuricek/Exora/pull/31) at `d35c08a`. [M3 Workshop](WORKSHOP.md) is implemented for review on `codex/exora-2-workshop-overhaul`. The next milestone, M4, awaits separate authorization. The [audit](AUDIT.md) retains its original baseline.

## How to use this roadmap

The user’s [milestone assignment](ASSIGNMENTS.md) defines the authorized outcome and related work. Row IDs keep evidence traceable across commits and sessions. **Needs** denotes a technical dependency, satisfied by verified existing work or an earlier change in the same milestone. A passing row allows work to continue. It needs no separate chat, approval or PR. Default to the order below. Independent work can overlap within the authorized scope.

Adapt internal order, split or combine steps and add necessary supporting work when justified. Preserve the acceptance cases and update the dependency map and rationale. Seek direction for consequential departures from the vision or work beyond authorization. Apply [validation](../CONTRIBUTING.md) proportionately, including recovery, presentation and in-game help for each changed family. Numerical fixtures below test a specific case. The [architecture](ARCHITECTURE.md) separates invariants from tuning choices.

## M1 · Engineering foundation

**02a–02c implemented.** [Parity, identity, interruption and restart evidence](FOUNDATIONS.md#engineering-evidence) · [save support and recovery](ARCHITECTURE.md#supported-saves-and-recovery).

Make offline and runtime recipe checks agree and prove one trustworthy machine interaction. Own the necessary fixtures, narrow adapters, fixes and documentation. Preserve installed recipe balance and saved work. Leave art rollout, general frameworks and player-facing overhauls for later.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 02a | 01 | [Recipe parity](AUDIT.md) for gas processing and slag, with negative fixtures | Default reachability and petroleum bills stay reproducible. The offline and Java checks accept valid controls and reject dress at 25 FE/t and rigid at 17. A furnace without the extra port still makes steel but cannot supply slag. Show one actionable failure trace. |
| 02b | 02a | [Named machine view](ARCHITECTURE.md) for one Assembly Bench | Compare named and current readings for a wide job. Select by ID. Reject stale selection after reload. Preserve hopper use, queued work and restart. Keep client classes off the server. |
| 02c | 02b | Server action guard, instance identity and supported-save boundary on that bench | Replace the block, issue competing commands from two viewers, replay and deny access. No extra operation. Reopen after restart. Document supported schemas, rejection and backup procedure. |

**Milestone proof.** Build on Java 21, run the progression and petroleum scripts, focused recipe and bench regressions, a dedicated-server run and the client interaction and restart checks. Show the failed cases before and after, plus the save support decision.

## M2 · Art and interface foundation

**03a–03b prototyped.** [Inventory and material trials](ASSET_CENSUS.md) · [in-game comparisons](FOUNDATIONS.md#art-and-interaction) · [measurements](FOUNDATIONS.md#cost). Workshop is the first production rollout. Other families await their own milestones.

Set an original industrial and scientific direction through representative comparisons. The census is independent of M1 and can overlap it when authorized. Use the named view for the interactive prototype.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 03a | 01 | [Asset census](ART_AND_UX.md) and material trials | Map every baseline family and runtime effect to a master or explicit gap. Reproduce current exports. Compare two finish studies on the same press and dock. Record a choice and why. |
| 03b | 03a, 02b | Interface principles and prototype set | Compare press, dock, lathe, utility crossing and tower D fault in context. Match world and panel. Test long text, grayscale, optional rendering, effects off and specialized layouts. Record frame and loop costs and reasons for the chosen direction. |

**Milestone proof.** Reproduce the masters and demonstrate legibility and measured cost. Document principles and justified exceptions before production rollout.

## M3 · Workshop overhaul

**04a implemented.** [Survival bill and measured comparison](WORKSHOP.md#balance) · [controls and captures](WORKSHOP.md#operating-the-press) · [acceptance evidence and limits](WORKSHOP.md#verification). The assisted hold removes three separate taps per standard plate. The older continuous auto-repeat could also consume the whole queue. The new stop at each blank trades some throughput for control.

Keep the satisfying first press cycle while reducing repeated work. Bring the hand tools, components, sound and help along with the press.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 04a | 02c, 03b | [Workshop](PROGRESSION.md) forming, assisted crank and early asset family | Complete a fresh first plate and shaft. Compare 16 plates. Fewer repeated inputs, no work after release or unload, correct blocked and canceled jobs. |

**Milestone proof.** Complete a clean survival start with and without optional help. Record action counts and a successful player-led recovery.

## M4 · Electrical overhaul

Make power, local distribution and assisted construction useful before steel. Use the existing furnace as a construction fixture so the setter can ship with its first practical use.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 04b | 04a | First FE, powered feed, wire, electronics and first storage | Start independently with crank or coal. Feed ingots without manual blanks. Charge and recover Level I equipment. Measure 16 plates and prove no material gain. |
| 04c | 04b | [Local stock](FACTORY.md) reader and one filtered route | Pair two chests with no steel or rule editor. Then maintain eight plates while protecting four at source. Full destination, power loss, cut line and competing extraction preserve counts. |
| 04d | 04b | Stationary utilities and instrumentation | Cover steam, water, crushing, byproducts, meters and protection. Prove cold restart, a full byproduct tray and corrected wiring. Close family art and guide gaps. |
| 04e | 04b | Portable equipment, lighting, scanner and sample kit | Charge and service worn gear, test light recovery and take a manual mineral sample using only Electrical supplies. Check armor, tools, inventory art and guide entries. |
| 05a | 04b | [Furnace plan](CONSTRUCTION.md) and manual diagnosis using the existing machine | Match all rotations and both slag choices against the old validator. Reject overlap and distinguish wrong facing from unloaded. Prove the manual path without a preview or tool. |
| 05b | 05a | Free hologram, material bill and layer navigation | From a clean client without JEI or Patchouli, find and manually finish the furnace. A denied or unknown cell reveals no private data. Recount after a variant change. |
| 05c | 05b, 04e | Level I setter and alignment mode | Place nine casings with nine items and the quoted charge. Interrupt, retry and deny the last step. Match the manual result with no duplicate debit. |

**Milestone proof.** One player builds the first circuit, transfers stock, charges a tool and follows the free plan. Prove the same build by hand, with no mandatory guide mod or steel prerequisite for the tool.

## M5 · Foundry and manufacturing overhaul

Make steel, assembly and visible handling reliable both by hand and under automation.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 06a | 04c, 05c | [Foundry](PROGRESSION.md) heat, turning and searchable assembly | Hand-feed the two-heat lathe, bench, frame and actuator path without handling. Prove the next heat supplies controls. Test the extra port, searchable recipes and a pack reload. |
| 06b | 06a | Local belts, gate, reserve crate, hold and bench receipt | A single staged actuator settles once through full output and restart. Unrelated work cannot satisfy its receipt. Preserve the hand-fed route and finish foundry art. |

**Milestone proof.** Compare both routes on real stock. Reconcile the recipe and output through obstruction and restart before connecting a scheduler.

## M6 · Factory networks and computing

Make ordinary storage and crafting effortless, then earn the dispatch controls with one useful production order. Move the crafting grid earlier within the milestone if it helps the first usable desk.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 07a | 06b | [Desk](FACTORY.md), item bus, coupled storage and direct use | Connect one chest and FE. Search, sort, insert and withdraw at the desk and a second terminal without a ticket or item route. Count aliases once. Test protected units, split, reconnect, loop and conflicting owners. |
| 07b | 07a | Transfer commitments, intake, outlet and tray | Two users request the last plate. One succeeds. Demonstrate a partial return, changed external count, canceled promise, filter, reserve, full tray and no refill loop on restart. |
| 07c | 07b | Rack, digital folio and recovery | Round-trip exact charged and named stacks through the unified view. Compare capacity with crates. Test bounded data, overflow, recursion, ejection, duplicate custody, power loss and reload on a broken site. |
| 07d | 07b | Terminal crafting and first automatic order | Craft from the grid without dispatch. Test missing ingredients, full inventory, tool wear, container returns and close. Make one supported grid recipe and one bench actuator on request. Reject stale recipes and unrelated manual results. |
| 07e | 07c, 07d | Lathe receipts, multistep jobs, stock presets and project tickets | Deliver two actuators with one turn and two assemblies. Verify FE, surplus, interrupted delivery, changed recipe, cycle handling and repeat. Keep the desk responsive during a large quote. |
| 07f | 07e, 04d | Metered fluid requests and site status | Move water through real pipes into a bounded tank. Reject wrong grades and preserve headroom on split. The item bus cannot transfer FE or fluids. Show one alert and a local hold. |

**Milestone proof.** Observe a new player at a powered desk with a single chest. Repeat with mixed shelves and folios, a machine order and a dispatched kit. Demonstrate conservation under contention. Profile indexing, query response and queued work under load.

## M7 · Robotics

Apply the existing [robot specification](ROBOTICS.md). Keep local operation independent of a desk and verify the four pre-oil roles.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 08a | 07e, 05c | [Dock and courier](ROBOTICS.md), local route and charging | Run the same round trip standalone and on a ticket. Block the way home, remove a dock and recover one chassis and cargo. No forced chunk loads. |
| 08b | 08a | Farm task | Two units contest one crop. Verify bounded loaded area, seed reserve, denied replant, full inventory and a return for charge. |
| 08c | 08a, 04e | Paid regional prospector | Build with ordinary mining. Prove one paid yield through unload, save, recall, changed loot and missing berth. No repeat while dormant. |
| 08d | 08a, 07e | Builder and plan-to-kit delivery | Order a variant, place part by hand, let the builder finish. Deny one cell and reload. Match manual material and actual FE ledgers. |
| 08e | 08b, 08c, 08d, 07f | Pre-oil survival trial and robot review | Remove every oil input, including bearings and Level II. Build the desk, rack, all four roles and a staged furnace kit with Level I. Demonstrate recovery from low charge and decide whether an arm beats a clip. |

**Milestone proof.** Run the pre-oil survival trial. Account for chassis, charge, inputs and output after interruption.

## M8 · Petroleum and industrial power

Refit the existing six projects around factory supply and plans. Preserve an affordable manual start.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 09a | 08e | [Field start and gathering](PROGRESSION.md), second plan family | Stage a kit with surplus and hand jobs visible. Reprice the pump fittings. Compare portable packs and local generation on a low site. Reach grease and bearings with charcoal and hand supply. Compare true travel and build time. |
| 09b | 09a | Gas House, molding and automatic grade staging | Receive first polymer and rubber with no tower. Reserve heater gas. Block each outlet and recover without losing a batch. Prove the manual bypass. |
| 09c | 09b | Tower, depot, industrial FE and Level II | Compare all plan rotations. Resolve D from the world and the panel. Produce the IV manifest on earlier power with no converter, car or fleet. |
| 09d | 09c | Conversion, paired dispatch, turbine and standby | Run actual pipes from cold beside the scripted duty test. Compare independent and shared feeds. Force liquid backup, edited profiles and black start. Close remaining works assets. |

**Milestone proof.** Demonstrate an actual cold start, correct shutdown and recovery, co-product handling, dispatch and the independent flight stock list.

## M9 · Mechanized Age completion

Integrate and balance the works before committing to vehicles. Keep the existing road and elective checkpoints visible. Confirm the vehicle and field slice against the scope register when this milestone approaches.

| ID | Needs | Deliver | Accept when |
| --- | --- | --- | --- |
| 10a | 09d | Integration and performance | Run the full build and three server configurations. Exercise two players, server restart, topology churn, pack changes, supported saves and measured idle/active budgets. Publish reproducible conditions and failures. |
| 10b | 10a | Balance, current art closure and readiness for roads | Compare fresh solo manual and automated routes and a shared yard. Count actions, waits, setup, recovery errors and time to first output. Review every implemented asset family, guides and licenses. Record readiness, blockers and the IV supply proof. |
| 11a | 10b | Road Mobility foundation | Prove one civilian hull, driving, cargo, service and recovery through parking, depletion, blocked berth and reload. Reconcile identity and fuel. Record the remaining [fleet scope](SCOPE.md). |
| 11b | 11a | Elective Field Systems boundary and Mechanized review | Check the agreed elective slice and server policy. Prove the civilian route with field systems disabled. Record unbuilt variants and known limits explicitly. Recheck the IV supply proof and outstanding player-facing work. |

**Milestone proof.** Report readiness before roads, then repeat affected integration, art, accessibility and balance checks after vehicle and elective work. Separate remaining optional variants from unresolved civilian blockers.

## M10 · Aerospace and subsequent ages

**12 · Aerospace feasibility** starts from the independent IV supply proof in 10b. M9 precedes it in the preferred development sequence. A car or field system is never a survival prerequisite for flight. When authorized, verify outbound and return costs and sealed protection before world production. Scope later work from the retained [feature families](SCOPE.md) and [high-level route](PROGRESSION.md) as each age approaches. This horizon does not authorize all later ages together.

## Open decisions and completion record

| Decide by | Evidence required |
| --- | --- |
| 02c | Which schemas can safely load and which protection policies can authorize automation? Test deny by default for unknown protected actions. |
| 03b / 04b | Which finishes, pixel density, audio mix and crank pacing stay readable and save effort at actual GUI scales? Compare controlled captures and action counts. |
| 07c / 07e | Can custody and acknowledgments survive mismatched record saves? What folio capacity and planner limits fit measured latency? Treat third-party counts as estimates until stock is staged. |
| 08e / 09d | Are mining yield, travel range, energy overhead, crude rates and co-product sinks enjoyable and stable? Use real throughput and stopped-time evidence. |
| 10b | What world sizes, clients, saves and packs can be supported? Publish limits and remaining regressions before roads. |

For each milestone, record its status, covered IDs, revision or PR, evidence and open cases here. Distinguish verified, blocked and deferred work. Update the next pointer when the milestone is complete. Keep player impact in the [changelog](../CHANGELOG.md) and detailed logs with the relevant review.
