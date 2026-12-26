# Factory networks, storage and computing

[II-C4 local links](PROGRESSION.md#ii-c4--local-logistics) and [III-B networks](PROGRESSION.md#iii-b--factory-networks-and-robotics) are planned. Start with one powered desk and an ordinary chest. See [first-build constraints](MECHANIZED.md#first-builds). The desk, racks and terminals share one inventory.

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
- **Craft here.** Pick a recipe from the built-in list or fill the grid by hand. Show the real result, highlight missing ingredients and offer to make supported shortages. Use permitted network stock and explicitly placed items. A preview is free. On taking output, validate ingredients, tool wear, result space and container returns together. Shift-craft to the requested quantity or until the next complete craft cannot fit. Return leftovers to their owners or an accessible recovery slot. On close or disconnect, clear previews and settle any actual held inputs once. JEI can populate the same grid when present.
- **Make for me.** Select an available recipe, choose a quantity and press **Make**. Default the result to network storage. Suggest one compatible idle machine and a safe recipe when there is a choice. Preview missing parts, outputs and approximate work. No hand-authored tickets for routine production. **Send to…**, **Keep stocked** and **Show steps** reveal the industrial controls.

Example — a shelf has 12 plates with four protected, a rack has 24 with six committed. Stock shows **26 available**. A request for 30 can take 26 and explain the shortfall. If a player takes two free shelf plates during the preview, the commit can deliver at most 24. Recheck the receiving slots too. A manual withdrawal may be partial. A craft must have its full ingredients and space for each complete result and return. A stale total cannot debit a protected slot or pay for a second withdrawal.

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
| III · Factory Networks and Robotics | Local Industrial Controller templates, readable alarms and the Crafting Terminal's first pattern | Steel and Electrical parts supply the desk before petroleum. One common design can replenish an Assembly Bench, request an actuator run and show the returned parts. |
| IV · Aerospace | Powered Wireless Access near a loaded site, repeated work requests and Flight Console | Check materials from a nearby fabrication floor. Run recurring spare-part batches. Flight Console reads real flight, crew, reserve and recovery state. |
| V · Atomic | Local instruments and alarm adapters | View exposure samples or reactor condition and request an approved pause. Keep protective limits and controls with the reactor and its explicitly allowed local interface. |
| VI · Fusion | Compute Rack for parallel fabrication, bounded planning and more advanced diagnostics | Trade sustained FE for more work queues or a meaningful scheduling or scientific capability. The rack does not manufacture evidence or output by itself. |
| VII · Orbital and Planetary | Paired relay endpoints, remote status and known request templates | View an established outpost and request a legitimate job. Distinguish unreachable, site offline, admission pending and expired. Physical inventory, power consumption and jobs remain local. |
| VIII · Cosmic Engineering | Nexus coordination and Phase Link freight service | Couple approved requests to local fabrication and funded transfer endpoints. Consolidate views while preserving separate buffers and owners. |

Radio range and line of sight may matter to optional field and flight instruments. Do not require calculating them before normal nearby Wireless Access can be used; the access point can show range and a clear link state. Outpost relays pair simple named site endpoints. They expose one common read/operate sharing model. A remote craft request targets exactly one owner and has a showable age. Physical item delivery uses its own route/transfer receipt and cannot be substituted with a remote command. [Storage](#physical-storage-and-digital-folios) · [Logistics](#production-and-logistics) · [Aerospace](AEROSPACE.md)
