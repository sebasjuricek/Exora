# Factory Networks

[III-B stages](PROGRESSION.md#iii-b--factory-networks) · [Manufacture](MECHANIZED.md#first-builds) · [Server and menu](../src/main/java/exora/computing) · [Regression cases](../src/gameTest/java/exora/computing/FactoryTest.java)

## What a player builds

1. Power a Factory Desk from a Level I line. Place one unlocked single chest touching it. No coupler is needed. The green screen means the desk has the 8 FE needed for a transfer. It accepts 48 FE/t into an 8,000 FE buffer.
2. Put oak logs in the chest. Search for `#logs`. Right-click one into the cursor, place it in the personal grid and take planks. Shift-click the planks from your inventory to send them back. The grid uses ordinary recipe matching and remainders. Closing returns any loose ingredients.
3. Use Data Cable to reach a barrel, a Buffer Crate or a Folio Rack. Connect another separately powered desk to use the same physical stock. Place all nodes as one owner. Crouch-use an empty hand on a desk to allow its owner's online team to use that desk. Only the owner controls its stock rule.
4. Connect a Power Lathe. Select Steel Rod on the machine, supply a steel ingot in storage and choose the lathe with **›**. Check ingredients, result and processing cost. **Stage** sends one batch to its trays. Supply the lathe's own FE. **Collect** moves an entire finished tray if it fits. Other operators and belts can still collect first.

![Factory Desk and lathe order](images/age-iii-desk.png)

## One inventory view

Search display name, registry ID or `#tag`. Sort by name or count, pin an item type with middle-click and scroll over stock to page. Pins last for the session. Left-click takes up to a stack, right-click one. Select matching variants by tooltip. Exact components stay with the stack. The orange underline flags a shortage for one order. The total counts items handled by this desk.

The desk shows one combined quantity per exact variant. Slots are authoritative in their containers. A successful transfer costs 8 FE for the operation regardless of size, including a whole batch or output tray. A full destination leaves the remainder at source. Chest use, existing belts and local machine controls still work without desk power.

## Physical storage and digital folios

A fixed rack owns 54 saved stack slots. It drops its contents on removal. Single chests, barrels and Buffer Crates remain physical stores. Crate reserves stay unavailable to the desk. Keep chests unobstructed. Double chests, unopened loot, locked or denied stores and arbitrary third-party handlers are outside the supported set. Connect a belt through a crate. Stock flows to compatible stacks before free slots in traversal order.

A site traversal follows face adjacency on the owner's loaded network. The local view admits at most 32 desk/cable nodes, 162 inventory slots and 16 machines. Split a large site into cells when **Bus full** appears. A partition may leave different desks with different reachable inventories. There is no copied stock to reconcile.

## Production and logistics

**Keep 8** saves one minimum-stock rule per desk for the selected foundry machine. It services one step per second while the owner is online in that dimension, the site is loaded and permissions allow. Use a dedicated machine. The rule collects finished trays, including any old product or slag, and then stages one batch if available output stock is below eight. A batch can cross that threshold. Redstone pauses machine intake. Hover the button for a reason. **Stop rule** cancels future work. Recover already staged stock locally or let its paid order finish.

The rule records the exact endpoint, position and encoded recipe terms. Machine replacement or a change to those terms needs reselection. A rule owns no materials. The machine owns its tray queue, recipe escrow, FE progress and both outputs. If the store fills after staging, the tray holds the result. An interrupted process can finish without a network. A disconnected desk cannot mint a replacement result.

A [petroleum controller](PETROLEUM.md#desk-service) exposes a narrower set of operations. Use ordinary inventory and assembly requests for chassis stock, service parts and Pulse Tiles. Hand the parts to the operator at the destination. Inventory rights never include vehicle controls, arming or target selection.

## Planned extensions

The following are design targets. [II-C4](PROGRESSION.md#ii-c4--local-logistics) introduces local readers and filtered clips. Later sites may opt into explicit couplers, removable and denser media, favorite persistence, recipe availability filters, prioritized import and export, multi-step scheduling, delivery receipts and specialized terminals. Require competing withdrawals and interrupted receipts to conserve exact components before connecting these to a live shop.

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

## Proposed site growth and failure tests

Discover loaded endpoints by wiring. Branch and loop freely, visiting each endpoint once. Start with one active authority per site and many terminals. Joining another desk on the same site can add an access point. A bridge between independently owned sites stays isolated until authorized reconciliation. Invalidate affected membership immediately on split, unload or permission change. Keep unrelated stores usable. Rebuild incrementally and reconcile receipts before retry. Loss of FE pauses powered actions and preserves stock. A disconnected chest remains usable locally outside commitments.

Compare a starter desk and a crowded works under simultaneous use. Profile incremental indexing, changed-slot updates, paged search, handler polling and response time before fixing any capacity, cable, machine or queue limit. Preserve the ability to partition a larger works or add authorized remote access later. A distant status view and a paid inter-site shipment are separate capabilities. See [scaling principles](ARCHITECTURE.md).

**Proof.** From a bare chest and desk, deposit, search, withdraw and craft without ever opening a logistics tab. Repeat with mixed storage, a full inventory and two users. Test competing claims on the last plate, changed recipes, stale screens, duplicate handles, partial returns, command replay and a split after the first actuator. Verify refill stops, blocked byproducts, heater priority and cold restart. Reconcile exact components and mB across each interruption.

## Connections to other systems

Proposed integrations beyond the installed wired desk.

Local belts and redstone holds belong to [the steel shop](MECHANIZED.md#run-a-local-line). A future [dock](ROBOTICS.md) can accept a supply request while retaining movement, charge and cargo authority. A petroleum order must account for actual heat, output grades and blocked co-products. An item receipt cannot substitute for a fluid transfer. Preserve the [manual commissioning path](PETROLEUM.md#commissioning).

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
