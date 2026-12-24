# Digital storage and factory networks

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

**Status: Proposed.** Mechanized Phase D makes a powered item network a core factory tool. Start with one controller, one drive and one terminal. Add capacity or a machine interface when there is an actual reason to expand. Built manufacturing equipment still accepts its ordinary sided inputs and manual operation.

## First build and controls

| Build | First proposed inputs | Player-facing function |
| --- | --- | --- |
| Network Controller | Basic Circuit, board from the Electronics Workbench, steel enclosure and compatible FE supply | Owns one wired site, counts storage and connected devices, reports load or power, and offers simple sharing. Connect with Data Cable. |
| Storage Drive and Storage Module | Steel drive rack; polymer housing, conductive contacts and memory board in each removable module | Install modules to add a readable capacity in item units. A module has one inventory record even when disconnected. Upgrade or add modules through the drive rather than configuring a channel budget. |
| Access Terminal | Circuit board, display and housing | Search, sort, deposit and withdraw items on the powered bus. Show capacity, reserved amounts and distinct fault states. |
| Crafting Terminal | Access Terminal, Assembly Bench fittings and controller logic | Provides a real player crafting grid and can pull available ingredients for ordinary recipes. A later Phase D upgrade adds a pattern editor and a basic Request action using the same screen. |
| Import Interface | Board, actuator and sided connector | Pull accepted stacks from the attached inventory into the network at a modest rate. Use an optional filter or pause. |
| Export Interface | Same component family with configured output mode | Keep a connected machine or buffer supplied to a chosen amount, or send an enabled filter's stock. Stop at a full port, reserve threshold or unavailable input. |
| Processing Interface | A configurable interface with an industrial adapter fitting | In late D, feed an approved recipe portion to one paired machine and watch its output. It reserves the necessary input and expects the paired output. Machines use their own FE, recipe and sided checks. |

**First useful connection:** connect a controller, fitted drive and access terminal with a short Data Cable. Deposit manual stock and take out a full stack. Attach an Import Interface to an expedition dock, furnace or crusher buffer and an Export Interface to a compatible machine input. One setting, **Keep stocked**, covers common replenishment. A one-cable status overlay can show which side or destination is blocked. Data, FE and fluids have separate ports and service contracts; a data connection cannot supply machine power or move Motor Fuel.

Keep interaction consistent with the ordinary inventory UI: deposit all compatible items, search by name, pin common stock, and use a single filter or target quantity where needed. A readable controller power budget and rack capacity are sufficient progression for the first network. Cables have implicit bounded throughput from controller, device and server rules, with no numbered channels or required manual address allocation. Start with a single owner and optional **Use** access for a team. The owner changes configuration through one control panel. Terminal use, local recipe access and an isolated site retain conventional Minecraft behavior.

## Capacity, indexing, power and topology

Modules store exact item identities and data components. Count item units, and expose a visible per-module variant ceiling only if an implementation bound requires it. A drive never stores its own modules or recursively linked inventory proxies. Put tools, stacks with distinct charge or other unique data, and ordinary goods in the same search, while retaining exact per-stack identities when reserving or moving parts. A terminal shows total occupied capacity, accessible quantity and reserved quantity. It treats linked but unavailable stock as unavailable for transfers. Use exact persisted quantities with bounded sync pages, deltas and deterministic sorting.

Each module has a stable server identity and one authoritative storage record. One installed sleeve, inventory or recovery hook may carry the live module ID at a given checkpoint. Movement can preserve contents without creating a second inventory at the drive. A disputed or malformed duplicate handle is inactive and reports why; it never mirrors real stacks. Withdrawing or swapping a filled module disconnects it from the site, so its stored items become unavailable at that terminal. Disconnecting a drive, breaking a cable, a controller power failure and server reload all preserve contents. The controller's search index can always be rebuilt.

A connected data segment has one intended Network Controller. A second live controller connection displays a clear conflict and holds the join until it is separated or deliberately consolidated by the owner. Splitting a graph leaves each module with its actual side and no stock in the old index. Reconnection rebuilds membership from loaded nodes and rechecks pending jobs. Powered modules and active interfaces draw steady and operating FE respectively. Sketch a small 8 FE/t controller and 2 FE/t per occupied drive, plus a modest capped transfer budget to tune against the industrial bus. A depleted network pauses transactions and shows disconnected or unpowered stock; no items are lost on failure. Permanently optional read-only status may use its own low-power path later. Reuse the [electrical budget](energy.md) without coupling storage module capacities to the [seven-level battery hierarchy](energy-storage.md).

## Requests and machine contracts

The first terminal fills an ordinary crafting grid for existing recipe outputs. For patterns, a player selects a known recipe and count, writes a pattern from the Crafting Terminal, and binds one supported assembly machine or dedicated crafting fixture. Show exact ingredients, expected repeat count, optional intermediate and estimated demand. A request for a batch of Linear Actuators is a good probe: reserve rods, shafts and wire; commit accepted stock to the Assembly Bench once; match its committed output; move results back to the network; report enough, missing stock, blocked return or power wait. No duplication or mandatory crafting tree before the single pattern is reliable.

Complex requests later use a bounded dependency graph, with a cycle check, configured batch maximum, substations and a clear breakdown of missing items. Stock reservations honor the player's minimum hold amount and each exact output slot. Plans make no material changes; dispatch revalidates on the server. Cancellation returns unspent reservations once. Ingredients already transferred to a machine remain under its existing saved-job and cancellation rules. A blocked return stays in that machine or a reserved interface buffer until it can be accepted. Give partial output a stable receipt and account for it before attempting a retry.

Network-owned moves and persistent jobs need recoverable commit checkpoints and stable operation IDs, including the module move itself. For ordinary external inventories, use supported sided simulation plus real accepted amount, with a saved staging buffer where a long job spans multiple owners. Define crash recovery and fail closed on ambiguous acknowledgement before offering external autonomous work, rather than treating arbitrary mod capabilities as distributed transactions. Reserve actual item units in one owning service, verify actual input and output against the registered recipe, and bound path search, recipe previews and messages. Inactive UI windows do not poll every inventory. A second viewer cannot consume the first viewer's reserved stock.

## Convenience over the ages

| Phase or age | New convenience | Natural limit |
| --- | --- | --- |
| III D · Wired stock | One local drive, Access Terminal and filtered machine ports, then Crafting Terminal and one patterned batch | Local powered data bus and loaded interfaces. Arm, farm and expedition outputs reach it through actual inventories. |
| IV · Wireless Access and repeat requests | Local wireless terminal via a powered access point, and multi-step repeat requests for composites, spares or flight parts | Same loaded site and permission, with a visible radius. Repeat processing still uses live manufacturing equipment. |
| V · Instrument networks | Link samples and report operating state to the lab through approved interfaces | Instruments and dashboards observe real samples, jobs and readings. They do not award research unlocks or share dangerous local control by default. |
| VI · Parallel fabrication | Add a Compute Rack once larger pattern planning or concurrent fabricators justify a separate machine | Reach follows the existing site network. Reserve measurable compute, inventory, energy and destination capacity. |
| VII · Remote site networks | Paired relays give named remote views and authorized job requests to separate established factories | Each site owns its actual stock and local power. An interplanetary item move still uses freight, with a departure and receiving record. |
| VIII · Phase Link access | Authorized Nexus work can request stock from another site over a funded, physically built Phase Link | Committed item transfer debits one site and credits the other once through endpoints. Read-only links do not teleport goods. A missing or unloaded endpoint holds the request and preserves local access. |

The screen, data sockets and modules follow Mechanized industrial orange and brushed housings; indicator symbols and text distinguish connected, reserved, missing stock, blocked and powered-off states. Later interfaces keep the same item search and advice while changing enclosure, controls and specialty functions. [Visual language](visual-language.md) · [Computing](computing.md)

## Validation targets

Demonstrate deposit and withdrawal, module removal/reinstall, drive capacity and item variants, reconnect after a split, conflicting controllers, permission withdrawal during an open session, concurrent requests for the last stack, a full output buffer, accepted partial transfer and restart at each ownership checkpoint. Test one manual crafting refill, one same-site pattern, and one broken or offline remote link. Confirm that displayed stock and committed receipts agree. [Logistics](logistics.md) · [Architecture](../ARCHITECTURE.md)
