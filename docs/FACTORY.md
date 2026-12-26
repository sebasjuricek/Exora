# Factory networks, storage and computing

[II-C4 local links](PROGRESSION.md#ii-c4--local-logistics) and [III-B networks](PROGRESSION.md#iii-b--factory-networks) are planned. Start with one powered desk and an ordinary chest. See [first-build constraints](MECHANIZED.md#first-builds). The desk, racks and terminals present one view of separately owned inventories.

**Design target.** Walk up to a powered dispatch desk, type “iron”, take a stack and craft a shaft. Put the leftovers back with shift-click. Later, ask the same desk to make two actuators and send a kit to a loading bay. The first interaction should feel as familiar as opening a chest. The second gives the factory a job.

## What a player builds

| Build | First useful action | What can wait |
| --- | --- | --- |
| II · Local stock | Put a reader on a chest to see its contents. Connect two clips with an insulated item line. Touch the source with a sample, then the destination. It supplies matching items while there is room and FE. | Optional “keep 8 here, leave 4 there”, redstone hold and last transfer. Trial four items per second over a short run, powered from the source clip. The chest still works with power off. |
| III-A · Moving parts | Feed a line with belts, a filter gate and a reserve crate. Inspect a jam or pause it at the local Industrial Controller. | No desk upkeep. A visible belt or dedicated clip can keep working independently of a later network. |
| III-B · First desk | Place the desk against a shelf coupler on an existing chest and supply FE. The desk includes a site controller, storage terminal and crafting grid. Attaching the coupler enrolls that allowed face. The desk opens to **Stock**. | Add more stores or access terminals anywhere on the same powered item bus. Add a rack for digital capacity. No tray, rule, ticket, channel arithmetic, rack or second cable is needed to use the chest from the desk. |

**Two kinds of movement.** The local bus carries commands and paid item transfers between enrolled faces, including rack, terminal and machine interfaces. An ordinary click settles directly against accessible stock in the same live site. No courier or manual route setup. Kits bound for another work area and high-volume production lines can use clips, belts, landing trays and couriers. Direct belt feeds also keep working without bus power. Fluids require compatible physical plumbing. The bus supplies neither process FE nor fluid transport. Having a status feed alone never grants item access.

## One inventory view

- **Find and take.** Search name, mod or tag. Sort by name, available count or recently used, pin favorites and toggle craftable results. Remember the player's view. Show a usable total across shelves and mounted folios. Click for a stack, take one or split, shift-click into free inventory space. Show differing charge, damage or components as selectable variants. Taking a named tool must return that exact tool. Reveal locations, holds and reasons for unavailable counts on demand.
- **Put away.** Click with a held stack, shift-click from inventory or use **Store matching** for items already present. Skip equipped gear, protected slots and the hotbar in bulk actions by default. Respect explicit store assignments, then top up matching entries, then use compatible free space in stable order. Deposit into a mounted folio directly. Leave rejected units on the cursor or in the original slot, with a short reason and alternatives. Never spill a remainder.
- **Craft here.** Pick a recipe from the built-in list or fill the grid by hand. Show the real result, highlight missing ingredients and offer to make supported shortages. Use permitted network stock and explicitly placed items. A local pattern never overrides recipe visibility. A preview is free. On taking output, validate ingredients, tool wear, result space and container returns together. Shift-craft to the requested quantity or until the next complete craft cannot fit. Return leftovers to their owners or an accessible recovery slot. On close or disconnect, clear previews and settle any actual held inputs once. JEI can populate the same grid when present.
- **Make for me.** Select an available recipe, choose a quantity and press **Make**. Default the result to network storage. Suggest one compatible idle machine and a safe recipe when there is a choice. Preview missing parts, outputs and approximate work. No hand-authored tickets for routine production. **Send to…**, **Keep stocked** and **Show steps** reveal the industrial controls.

Example — a shelf has 12 plates with four protected, a rack has 24 with six committed. Stock shows **26 available**. A manual request for 30 can take 26 and explain the shortfall. If a player takes two free shelf plates during the preview, the commit can deliver at most 24. Recheck the receiving slots too. A manual withdrawal may be partial. A craft must have its full ingredients and space for each complete result and return. A stale total cannot debit a protected slot or pay for a second withdrawal.

## Physical storage and digital folios

**Shelves** retain their inventory and local rules. Respect keep-one, sharing, sided access and slot limits. Deduplicate double chests and aliases by owner and slot. A third-party handler with ambiguous views gets a single enrolled face until identity is proven. Count observed third-party stock as an estimate and recheck on use. Hard commitments require native reservations or actual staging.

**Folios** are removable ceramic plates with etched copper edges. A sliding tab shows which plate is mounted. A physical notch and the rack screen show free space. An 18-slot crate can hold 1,152 ordinary 64-stack items. A 512-unit plate would lose on bulk storage unless portability or mixed stock justifies the cost. Trial **2,048 units** for the starter folio and compare cost per usable slot, space and retrieval time on a mixed mining trip, a tool collection and a production lot. Show a single capacity bar. A hundred plates cost 100 units. Two differently charged tools use two units and retain distinct components. Avoid an arbitrary type tax. Bound serialized bytes and work per operation independently. If an unusually rich stack cannot fit safely, explain why and suggest a shelf. Refuse recursive containers, live custody handles and recovery seals. Store fluids in tanks.

Add a plate or rack to grow. Trial denser polymer cases and faster parallel access in III-C. Preview upgrades and changes to pack limits against contents. A reduced rating may inhibit new deposits, never truncate stored goods. A filled module can move without unloading each stack. One authoritative record per folio ID recognizes one live custody generation. Eject into a sealed, non-stackable handle after resolving commitments. Allow manual isolation during a brownout and a slow hand-unpack at an isolated rack with an empty receiving slot. Use the same custody checks. On removal or destruction release each valid handle once and invalidate the old mount. Quarantine duplicate claims with an owner recovery path.

## Production and logistics

| Connection | Default behavior | Optional control |
| --- | --- | --- |
| Shelf | Expose allowed slots in place. | Choose read-only, priority or a local minimum. |
| Import | Attach an intake to an output face. Pull offered items when a store has space. | Filter by sample or tag, protect a reserve, use redstone. |
| Export | Touch a sample to an outlet. Refill a permitted receiving face to its target. | Choose low and high counts, alternatives or a schedule. Count deliveries already on the way. |
| Machine | Pair a process interface with a station. Discover supported recipes and valid ports. Quote one batch with all returns. | Save a preferred recipe, substitution or destination. Maintain stock or issue a one-time job. |
| Fluid monitor | Read tank grade, amount, flow and blocked port. | Request a metered batch, protect heat supply or set branch priority through existing valves and pipes. |

Start import and export only on deliberately fitted faces. Never feed a refill back into its source. Detect aliases, avoid immediately reimporting an export, and back off when full. A paired machine runs its own checks and spends its own FE. Shared public belts count as ordinary exports upon release. Use a confirmed landing tray or a courier receipt for guaranteed delivery. Local holds and safety controls always win.

**Computing starts with presets.** Offer a rule such as “when plates fall below 8, make up to 16” or “when D fills, alert and pause.” The desk shows the last action, first unmet condition and a pause control. No scripting, network addresses or permission setup for a solo player. Optional compute upgrades should buy useful concurrency, scheduling or diagnostics. A rule may request work only from an authorized owner.

### A delivery ticket in use

Pin the remaining bill of a construction plan, select the kit tray and choose **Send**. A delivery ticket is the visible promise to supply that destination. It can group stocked goods and new work. The player can pick up a portion in person or move an unstarted delivery. A desk working exclusively with physical chests can do this too.

~~~text
Assembly aisle     2 Linear Actuators → Kit tray             [Review]
Steel rod          0 free     Turn 1 ingot at Lathe 1       +2
Shaft assembly     2 ready    Bay A
Iron plate         3 on hand  1 protected for service        2 free
Copper wire        4 ready    Folio 2
Machine work       9,600 FE   plus handling                  1 turn, 2 fits
~~~

Using the installed [turning](../src/main/resources/data/exora/recipe/turning/01_steel_rod.json) and [assembly](../src/main/resources/data/exora/recipe/mechanized_assembly/02_linear_actuator.json) recipes, spend one ingot and 1,920 FE on two rods, then two shafts, two plates, four wire, both rods and 7,680 FE on two fits. If only one result fits after a concurrent change, show “1 delivered · 1 waiting at bench · clear Kit tray.” Resume the delivery without ordering another pair.

### What the server handles

1. **Quote.** Resolve current recipe IDs and eligible workstations. Expand only deficits after accounting for free stock, batch sizes, returns, tools and promises. Honor approved substitutions. Detect a cycle on the active path and try a valid alternative. Reject unsupported service effects with an explanation. Begin with deterministic grid recipes and the bench. Add the lathe and fluid processes under their own fixtures.
2. **Admit.** Recheck rights, revisions, power, endpoints and output capacity. Acquire native commitments in stable order or release this attempt. Stage actual items from ordinary handlers. Reserve only the next executable step and all its outputs. Replan unstarted steps when sources change. Bound planning per tick and per request. Resume long quotes or split a large order into fair batches. Report a blocking dependency instead of silently dropping a branch.
3. **Execute.** Apply the [custody rules](ARCHITECTURE.md). Each station owns its step, progress, paid work and co-products. An unrelated hopper output or a manual batch cannot satisfy that step. A blocked result stays in one machine or tray. Cancellation releases unused commitments and preserves paid results. The job advances on accepted quantities. A repeated action or reconnect reads the same receipt.
4. **Observe.** Show ready, running, held and complete with a remedy. Expose per-step receipts and promised, moving and unavailable quantities on demand. Give interactive inventory actions responsive service alongside fair progress for background work. Never require a player to resolve normal job bookkeeping.

## Site growth and failure tests

Discover loaded endpoints by wiring. Branch and loop freely, visiting each endpoint once. Start with one active authority per site and many terminals. Joining another desk on the same site can add an access point. A bridge between independently owned sites stays isolated until authorized reconciliation. Invalidate affected membership immediately on split, unload or permission change. Keep unrelated stores usable. Rebuild incrementally and reconcile receipts before retry. Loss of FE pauses powered actions and preserves stock. A disconnected chest remains usable locally outside commitments.

Compare a starter desk and a crowded works under simultaneous use. Profile incremental indexing, changed-slot updates, paged search, handler polling and response time before fixing any capacity, cable, machine or queue limit. Preserve the ability to partition a larger works or add authorized remote access later. A distant status view and a paid inter-site shipment are separate capabilities. See [scaling principles](ARCHITECTURE.md).

**Proof.** From a bare chest and desk, deposit, search, withdraw and craft without ever opening a logistics tab. Repeat with mixed storage, a full inventory and two users. Test competing claims on the last plate, changed recipes, stale screens, duplicate handles, partial returns, command replay and a split after the first actuator. Verify refill stops, blocked byproducts, heater priority and cold restart. Reconcile exact components and mB across each interruption.

## Connections to other systems

Local belts and redstone holds belong to [the steel shop](MECHANIZED.md#run-a-local-line). The factory can request work from a [dock](ROBOTICS.md) but the dock owns movement, charge and cargo. A petroleum order must account for actual heat, output grades and blocked co-products. An item receipt cannot substitute for a fluid transfer. Preserve the [manual commissioning path](PETROLEUM.md#commissioning).

### Proposed expansion

Keep ordinary stock access available locally. A later compute rack may assist several recipes, a lab or a telemetry dashboard. Charge an explicit service cost, expose busy or missing inputs and pause on disconnect. A wireless view must check identity, permissions and reach on every mutation. An inter-site shipment needs a destination reservation, durable receipt and exactly one owner during recovery. [Architecture](ARCHITECTURE.md#action-and-custody-rules) governs those invariants.

### Later applications

| Age | Capability | Purpose |
| --- | --- | --- |
| III · Factory Networks | Local Industrial Controller templates, readable alarms and the Crafting Terminal's first pattern | Steel and Electrical parts supply the desk before petroleum. One common design can replenish an Assembly Bench, request an actuator run and show the returned parts. |
| IV · Aerospace | Powered Wireless Access near a loaded site, repeated work requests and Flight Console | Check materials from a nearby fabrication floor. Run recurring spare-part batches. Flight Console reads real flight, crew, reserve and recovery state. |
| V · Atomic | Local instruments and alarm adapters | View exposure samples or reactor condition and request an approved pause. Keep protective limits and controls with the reactor and its explicitly allowed local interface. |
| VI · Fusion | Compute Rack for parallel fabrication, bounded planning and more advanced diagnostics | Trade sustained FE for more work queues or a meaningful scheduling or scientific capability. The rack does not manufacture evidence or output by itself. |
| VII · Orbital and Planetary | Paired relay endpoints, remote status and known request templates | View an established outpost and request a legitimate job. Distinguish unreachable, site offline, admission pending and expired. Physical inventory, power consumption and jobs remain local. |
| VIII · Cosmic Engineering | Nexus coordination and Phase Link freight service | Couple approved requests to local fabrication and funded transfer endpoints. Consolidate views while preserving separate buffers and owners. |

Radio range and line of sight may matter to optional field and flight instruments. Do not require calculating them before normal nearby Wireless Access can be used; the access point can show range and a clear link state. Outpost relays pair simple named site endpoints. They expose one common read/operate sharing model. A remote craft request targets exactly one owner and has a showable age. Physical item delivery uses its own route/transfer receipt and cannot be substituted with a remote command. [Storage](#physical-storage-and-digital-folios) · [Logistics](#production-and-logistics) · [Aerospace](AEROSPACE.md)

## Network engineering

[III-B1 Network Foundations](#iii-b1--network-foundations) · [III-B2 Unified Storage](#iii-b2--unified-storage) · [III-B3 Terminals & Interfaces](#iii-b3--terminals--interfaces) · [III-B4 Crafting & Automated Manufacturing](#iii-b4--crafting--automated-manufacturing) · [III-B5 Industrial Logistics](#iii-b5--industrial-logistics) · [III-B6 Industrial Computing & Management](#iii-b6--industrial-computing--management)

This is the proposed implementation contract. Read [player actions](#one-inventory-view) and the [actuator order](#a-delivery-ticket-in-use) first. Use [the delivery brief](ROADMAP.md#phase-b) to sequence the work. All costs, capacities and timing targets below are trials.

### III-B1 · Network Foundations

Mount a shelf coupler on the chest's permitted face, touch its socket with the desk and connect FE. The first desk creates a private site. Its backplane carries data and paid item moves. Snap cables between opposing sockets, wrench a face to isolate it, and identify the connected run from either end. Beveled sockets join, a white line shows discovered segments, a barred end means isolation. A desk includes the root, ordinary stock access and local crafting. A later desk joins in terminal mode by explicit invitation.

| Product | Hand-fed build at A4 unless stated | Duty and power trial |
| --- | --- | --- |
| Factory Desk | frame, control, glass, circuit · 3,840 FE | One authority, 4 FE/t. Start with 800 FE local buffer, charge at up to 32 FE/t. |
| Shelf coupler, 8 data cables | steel, contact and plate · 960 FE for coupler. Grid craft cable set from two Insulated Cables, contact strip and redstone. | One face per coupler. Passive cable. First 16 loaded faces collectively draw 1 FE/t, each additional group another 1. |
| Splice box and probe | Three cables + relay, or Field Meter + contact, grid | Branch or isolate sides. Probe displays accessible node count, route revision and nearest open break. Passive. |
| Rack, removable folio | 2 rods, motor and frame · 2,880 FE. Contact strip, circuit, glass and Ceramic Insulator · 1,920 FE | Four bays. 2 FE/t per rack and 1 FE/t per busy rack. |
| Access Terminal, process interface | Glass, two contacts, circuit · 1,920 FE. Actuator, relay, frame, circuit · 2,880 FE | 1 FE/t per open terminal or paired active machine. Interface admits work at one controller. |
| Intake or outlet, landing tray | Coupler + relay with opposite facing patterns, grid. Crate + coupler, grid | 1 FE/t active fitting. Tray reports accepted parcels. |
| Wireless point, hand terminal | Control, coil, glass, two rods · 2,880 FE. Terminal with empty Level I pack and contact · 1,920 FE | Point 4 FE/t, handheld 2 FE/t open. Local recharge. |
| Operations board, event recorder | Terminal + Industrial Controller, or relay + folio blank (unmounted empty folio), bench 2,880 FE each | Board 2 FE/t open. Recorder 2 FE/t logging. Adds trend retention, never command authority. |

The desk and one busy rack with one link draw 8 FE/t before moves. Charge an additional 2 FE per accepted group of up to eight items per transfer, including split residues only when actually moved. Reserve the maximum fee out of buffer for an intent. Release the unused amount at commit. Never consume machine FE via the data line. Cut optional graphs, then remote sessions, then new transfers on shortage. Reserve receipts and allow local recovery even at zero FE. Show draw, overhead, headroom and next fee separately.

~~~text
                            [folio rack]
                                 |
[chest]—coupler—[root desk]—data cable—[terminal]
                                 |
                            interface → lathe → real tray
FE source ─────→ desk            separate feeder ─→ lathe
~~~

A site's identity is dimension, site UUID and root generation. Each member has instance ID, location, permitted sides, owner and revision. On first bind, verify both faces, actor and root invitation. Maintain loaded adjacency and a reverse membership map. Enqueue affected edges on placement, wrench, unload, load, replacement or permission change. Visit loaded neighbors once per rebuild in stable position order. Immediately fence uncertain paths, recompute connectivity in slices, publish one new topology epoch and invalidate subscriptions to departed instances. A stale path fails even if cable returns to the same coordinates. An alternate loop may restore reach on the next publication.

Only the component containing the original live authority writes network state. Elsewhere report **Separated · open store locally**. Uncommitted physical stock remains available. A paid machine can complete locally. Its pickup lease stays identifiable. Two different roots meeting report **Bridge isolated** until both maintainers deliberately evacuate commitments and rebind selected faces to one site. Never union ownership implicitly. Removing a root freezes its queue in a recovery record. A maintainer binds a replacement with the retired root claim and bumps generation. On conflicting claims quarantine both for operator reconciliation. Reconnect by matching receipts first, refreshing actual slots second, then offering unpaid retries. No heartbeat timeout transfers title.

### III-B2 · Unified Storage

**Identity.** Key by registry ID plus lossless normalized component map. Compare full values after hash match. Quantity lives outside the key. Tags are filters. Durability, names, enchantments, contents and FE can distinguish stacks. A client sends a short-lived row handle scoped to viewer and revision. It cannot describe a replacement item. Resolve storage as owner ID, canonical slot and side permission. A double chest changing shape invalidates both views.

**Capacity.** Apply the [folio limits](#physical-storage-and-digital-folios) per bay. Start with 256 KiB encoded content per plate, 16 KiB per distinct encoded variant, checked wide totals and a bounded page decode. A full rack thus holds up to 8,192 ordinary units. Trial a C3 Polymer sleeve (two Polymer and a contact, 960 FE on the bench) doubling unit and byte budgets only after mixed-stock profiling. Mount, index changes, offer a transfer preview, isolate, eject, remount. A sealed handle refers to a single generation in saved custody. An empty hand-unpack transfers one stack to a free slot and decrements only that record. Test a cloned handle and a lowered pack limit with valuable tools.

**Routing.** Deduct disjoint local floors, active reservations and staged-out amounts once. Treat a native hold inside a slot as unavailable. A moved stack has left the slot. Exclude unreadable locations entirely. For withdrawal prefer explicit source preference, higher extraction priority, then smaller partial stacks and stable owner/slot. For insertion try assigned destinations, matching stacks and permitted free slots in priority order. Full means skip to the next legal store or retain the original remainder. A player may pin a shelf for bulky stone and keep named tools on ceramic. Never expose hidden shelf counts through aggregate totals, shortages or autocomplete.

**Design distinction from AE2.** Familiar search and crafting are intentional. Exora's organizing unit is a physical shop. The first desk works against an ordinary chest, a player can hand-unpack media during an outage, and a fabrication order shows the actual burner, tool, rejected co-product and route. Expand by duty, powered service and throughput. No channel puzzle, mandatory drive conversion or copied interface art.

### III-B3 · Terminals & Interfaces

~~~text
WEST WORKS · LIVE     7 / 24 FE/t      [scope: permitted stores]
[Stock]  Craft   Make   Machines   Rules   History     [?]
[rod_____________] [tag] [variants]  sort: free      1/3
                     free    held   location
Steel Rod             18       4   aisle 2 + rack       [take]
Blaze Rod              2       0   kit shelf            [one]
[Store matching] [details]       cursor: 3  room: 1
──────────────────── player inventory / protected hotbar ──────

MAKE  Linear Actuator   [−] 2 [+]   To: Kit tray  [change]
✓ stock   2 shafts    2 plates    4 wire
↳ 1 turn  Lathe 1     1 ingot → 2 rods          1,920 FE
  2 fits  Bench 2     all feed ready after turn  7,680 FE
! destination holds 1 more     [choose shelf] [recheck]
[Save preference]      [Confirm disabled]      [Back]
~~~

Stock opens with focused search, 36 results per page. Use tab, arrows, Enter, a quantity field and visible buttons for every shortcut. A row expands exact variants and accessible locations. A side sheet shows remaining capacity, face, last delta and priority. In **Craft**, real player grid slots have distinct borders from ghost suggestions. Validate one craft at a time. A full bucket return blocks the next craft. **Machines** groups each station by published role with recipe, status, input, output, paid FE and an authorized action drawer. A spectator sees no disabled private choices.

Pair wireless at the point while present. Trial 32 blocks within the same dimension, loaded and live, no line puzzle. Show edge warning at 28. Recheck each action, stop sending data on range exit, retire the session and return cursor stock through ordinary menu recovery. No position supplied by the client grants range. Wired use remains faster to provision. Expired grants clear cached pages, including on a shared computer. Communicate stale results with age and text. Preserve the query after refresh.

### III-B4 · Crafting & Automated Manufacturing

Start with deterministic crafting and [bench orders](MECHANIZED.md#machine-orders). A process port advertises allowed IDs, fixture, side layout, exact batch, returns, current bottleneck, cost and possible co-products. Stamp the catalog generation. A **pattern** is an output preference with approved recipe, substitutions, station class, destination and owner. Generate defaults from the server recipe book and exposed stations. Teach a preference by confirming one valid preview. No paid blank per recipe. Unknown custom side effects remain **manual only**. Revalidate patterns after reload or missing tags.

1. Expand requested deficits using a working copy of free stock. Track the active recipe path, branch-local allocations and predicted leftovers. Try pinned alternatives first, then compatible available machines, fewer missing inputs, lower FE and stable recipe ID. Reject a back-edge unless real starting stock breaks the cycle. Backtrack allocations on every failed alternative. Bound depth at 16, distinct expansion nodes at 512 and lots per request at 256 initially. Return the exact limiting path and **Split order** on exhaustion.
2. Round batches up. Credit excess to later steps of this plan only. Track tools with remaining durability per use and empty containers per output. A recipe needing a filled can must quote grade and actual amount. No arbitrary fluid abstraction. For a furnace include heat fuel and slag space if fitted. Match recipes again against exact proposed stacks before signing the quote. Forecasts and outputs never contribute to **free now**.
3. Confirm against catalog, site, endpoint, permission and inventory revisions. Allocate a job and per-step nonce. Sort reservations by owner, slot and purpose. Fail or release the whole attempted set on conflict. Reserve only runnable lots, destinations for returns and machine intake together. Native stock exposes holds to every extractor. Stage unsupported shelves into a real input buffer before promising them. If a shelf shrinks, release untouched claims and show staged returns. Never hold one resource while waiting indefinitely for a second.
4. Issue **admit** with expected order and lot. A station checks identity, load, hold, recipe, free tray, heat, mode and available startup power. Record the step token on accepted inputs. A full machine rejects without debit. Run with its own paid-work rules. **Collect** names a specific finished lot and count. Settle actual returned products, salvage and tool remainders against that lot. Only a matching accepted delivery reduces the unfilled promise. A planner marking a node complete creates zero items.
5. On cancellation, stop new starts. Return unpaid holds. Offer a running lot **finish to stock** by default. If the station permits abort, its ordinary recovery contract controls feed and spent costs. Show **waiting for recovery space** until receipts settle. An interrupted pickup retains its original token. Never redispatch on a timeout.

~~~text
quoted → confirmed → staged → machine accepted → paid → tray ready → delivered → acknowledged
   ↘ stale   ↘ release          ↘ station recovery       ↘ partial → wait for receiver ─┘
       blocked states retain owner + reason + retry event + allowed remedy
~~~

**Two jobs at once.** The [two-actuator bill](#a-delivery-ticket-in-use) starts with one steel ingot. A rival frame order also previews it. Only one reservation wins. If the actuator order wins and the cable breaks after turning, the two real rods remain with the lathe or its pickup owner. Show **Lathe 1 separated · reconnect or collect locally**. A hopper depositing identical rods elsewhere cannot close that receipt. On return, link the actual lot. After a manual collection close the dependent request as short and require a fresh authorization to replace it.

**A missing axle.** Request one Drivetrain Assembly from two ingots, a Workshop Shaft Assembly, Electric Motor and Wound Coil. Turn one axle and one pair of rods, then fit one drivetrain. Debit 2,880 + 1,920 + 4,800 = 9,600 machine FE. Store the spare rod. With no steel, prepend one four-ingot heat costing 4,800 FE and two fuel inputs. Reserve two surplus ingots, one rod and optional slag space. A locked slag tray explains the entire blockage before the first debit.

### III-B5 · Industrial Logistics

Use a process interface for recipe-sensitive supply and pickup. An outlet only feeds enabled slots with room. Sample exact components by default. Explicit item or tag broadening displays matched variants and exclusions. A deny list wins. Show **leave at source**, **start below**, **fill to**, priority, redstone mode and overflow destination. Validate low < high. A policy revision retires unpaid attempts. Let paid jobs finish. Protect local spare stock even from administrators using ordinary automation.

- **Maintain a bay.** Low 8, high 16, five delivered and three inbound. Trigger on physical count below eight, reserve only eight additional units. Count in-flight receipts once. Do not import from the same bay back into this rule. If only four fit, send four and wait for a slot change. Do not relaunch all eight.
- **Move fairly.** Trial eight items per fitting per five ticks. One shared face budget across aliases. Round-robin within priority. After four successful high-priority grants serve the oldest eligible lower class. Deduplicate by physical source/destination pair. Track last route and origin through the scheduling pass, reject direct reversals and flag repeated oscillation in a rolling window. Suspend the offending rule with an inspectable trace.
- **Failures.** Wake on changed slots, receipt, redstone edge or authorized manual retry. Back off empty third-party polling from 5 to 100 ticks. On an unexpected external partial accept, confirm accepted delta and expose held remainder. Quarantine ambiguous outcomes. A loose belt export ends at handoff. A named depot order ends at signed receipt.

### III-B6 · Industrial Computing & Management

~~~text
WEST / last 60 loaded seconds                [live] [shift] [profile]
FE received  14,400     spent 14,200      bank +200    lowest 1,420
Bench 2        2 fits    14 s starved     3 s held       [trace]
Tower          0 cuts    D full           0 free mB      [show face]
Work  #18      1/2 delivered   Kit tray full             [reroute]
[Pause new orders]  [Export preset]  [Members]           [audit]
~~~

Roll accepted deltas into sixty one-second buckets. A recorder keeps an additional 24 five-minute aggregates per authorized group. Compute projected depletion from free amount divided by positive mean net outflow over at least ten loaded samples. Display **stable**, **warming up** or **offline**, never a fabricated ETA. Separate observed, reserved and forecast. Drill from idle time to the last changing face. Record pause, route, policy author, timestamp and result. Keep 256 audit rows with a visible retention indicator.

Owners grant view, use and maintain independently per area. Bind unattended rules to a revocable operator and explicitly allowed endpoints. Initial automation requires that operator online in the dimension. On logout stop new admissions. Profiles export thresholds and semantic roles only. Import previews unresolved local bindings and permissions. Choose **production**, **reserve** or **quiet shift** to adjust queue weights and disable discretionary charging below a bank floor. Hysteresis and minimum dwell prevent flapping. A profile may request a hold. Safety interlocks and feeder limits remain local.

### Performance and integration trials

Dirty events update changed keys and invalidate affected queries. Never sync an entire rack on a keystroke. Cache only actor-filtered sorted row handles keyed by revision, expire on grant change. Trial 64 graph edges, 128 dirty slots, 32 plan expansions and 16 transfer commits per level tick with rotating site shares. Give interactive work first service while reserving a quarter for background work. Send one bounded result page, then deltas at most five times/s per viewer. Fall back to a new snapshot on gaps. Surface pending age at every limit.

| Consumer | What may cross | What cannot cross |
| --- | --- | --- |
| A and C | Exact kits, charcoal, supported receipts, tank and FE readings, governor hold request | Work credit, direct tank writes, forced heater source or reset |
| D and E | Body kits, real cargo, sealed field supplies and released service counts | Ownership, crew seat, unequipped weapon use, camera view or arming |
| IV–VIII | [Site requests](#later-applications), manifests, approved templates, paid deliveries | Free remote withdrawal, reserve override, discovery by unloaded scan or Nexus-wide implicit trust |

Prove a chest first, then two users, four desks, 64 machines, 256 faces and 10,000 variants. Measure p95 click latency, event backlog, worst rebuild and conserved totals over split/rejoin, full trays and simultaneous withdrawals. Apply [shared performance gates](ARCHITECTURE.md#mechanized-integration). A benchmark that hides a wrong balance fails regardless of speed.
