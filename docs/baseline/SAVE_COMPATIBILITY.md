# Existing saves

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

### Power District

[B6](POWER_DISTRICT.md#ownership-and-packs) appends two field kinds and new plan roles. Schema 1 still reads earlier controllers and inventories. The hall stores an isolation mask, one gas balance, a common FE credit and a shaft phase. Recovery starts held. The Reserve Relay uses the saved switch latch and resamples its bank on load. No new world data or terrain generation is required. Back up the save before upgrading and use the same build on both sides. Older builds cannot read the new blocks.

### Conversion Works

[B5](CONVERSION_WORKS.md#ownership-and-packs) appends Station Oil, new roles and orders. Field schema 1 and process version 1 still read a one-slot drum. Its can stays at index 0 and its new fitting slot starts empty. A paid Station order requires its physical head. The converter seals both feeds separately on dismantle and preserves committed inserts. Diesel uses the existing generator credit. The governor stores dispatch version 1, two FE balances, mode, ratio and integer carry. A recovered controller starts under review. Update server and clients together and back up the world before upgrading.

### Tower Yard

[B4](TOWER_YARD.md#ownership-and-packs) retains Field schema 1. New grades and roles are additive. Existing drum and processor choices remain valid. The tower saves reserved feed, spent heat and paid FE. The depot saves its request and delivered volume with the inserted can. The Motor Generator keeps fractional credit and its floor. Use matching builds on both sides.

Level II items use the existing charge component and a transfer window to prevent repeated withdrawals during one server tick. Level II banks mark storage version 1 and retain Energy, Reserve, tray mode and inventory. Drain them before normal mining. Creative or destructive removal loses stationary FE. Tray contents return once. Level I rules are unchanged.

### Gas House

[B3](GAS_HOUSE.md#ownership-and-packs) retains field schema 1 and all B1/B2 identifiers. A pre-B3 still has an empty heater tank, charcoal mode and a Crude Oil inlet. A paid legacy order keeps its original yield, progress and spent charcoal. New orders save input grade and exactly one heat source. A sealed controller returns unfinished feed through the recovery tray. Heat and work already spent stay spent. Each blend input has a separate return. Gas Engine credit survives a reload, and a silo retains its grade and automatic floor. No world conversion or new terrain is required. Back up before upgrading, use the same build on both sides and avoid downgrading.

### Mechanized B preparation

No new registry entries, world data, required packs or inventory layouts. Existing water and steam pipe IDs, face properties, fixed tank amount keys, charges, reserve indices, meter records and saved order field names stay in place. The pipe definition codec accepts the former steam flag. Loaded routes and per-tick allowances remain transient. Do not assign new meaning to stored amounts when adding typed products later.

Use matching builds on both ends of a multiplayer connection. Menus now transport all logical integers as pairs of words. Existing default recipes are unchanged. A pack using costs above 32,767 must stay on the widened build until all such work finishes. Earlier builds can reject the definitions and discard unsupported in-flight orders on downgrade. Back up before changing versions. [Validation](PRE_PHASE_B_REVIEW.md#verification-and-remaining-work)


Make a backup before replacing a build that contained the old Electrical starter grid or research blocks. Existing Workshop IDs are retained, including the hammer, blanks, crank, press, plates and shaft assembly.

Presses keep their inventories, recipe snapshot, reserved blank, operator and work count. The old eligibility field is ignored when reading a job. The operator UUID still limits cancellation of a reserved blank. Anyone can craft Workshop recipes, use the machine or collect finished output.

The old Research Bench and Electrical starter grid have been removed from the registries. Removed blocks and items have no replacement. Existing placements, their inventories and FE buffers, and any copies of their items can be discarded by Minecraft when the world loads. Retrieve any recoverable stock with the previous build before updating a world you want to keep. Exora leaves the old exora_workshop.dat file alone. The refactor does not load it or rely on its contents.

Electrical Phase A adds new device IDs, `exora:dynamo` and `exora:electric_press`, and a new `exora:local_cable` implementation. Dynamo FE and Electric Press inventory, reserved stock, energy and progress are saved with the block entities. The earlier Workshop block IDs and stored fields are unchanged. The pre-Workshop-refactor Electrical world format is unsupported.

Phase B extends the Electric Press inventory with a fitting slot. Phase A input and output slot IDs and in-flight blank, output, energy and progress fields retain their meaning. The new slot loads empty for older presses. Coal burn time and reserve, manufacturing orders and workbench selection, and the meter’s last reading and peak are saved on their respective blocks. Cable transfer and recent meter averages reset on reload.

The long-term [electrical storage hierarchy](systems/energy-storage.md) classifies the shipped devices as Level I. Level II is additive and later tiers remain proposals. Keep existing IDs, charge fields, settings and limits when adding new profiles.

### Fixed machine inventories

The Electric Press, production machines, Coal Generator, Boiler and utility devices restore the slot count declared by their current layout. An older or inconsistent `Size` cannot shrink or enlarge a port. Existing in-range slot IDs keep their stacks. New slots start empty. Unknown out-of-range slots are skipped by the handler, so a future removal or reordering needs an explicit migration first. No IDs, item components or job fields changed in the pre-Age III review. The development meter contributes no save data.

### Mechanized Phase A

All IDs are additive. No terrain changes, generator replacement, world flags or player migration are needed. Keep matching Exora builds on both sides. The Furnace Controller stores iron, carbon and fuel in slots 0–2, steel in 3 and slag in 4. The lathe and bench store feeds in 0–3 and product in 4. Selection, buffer FE and batch count belong to the machine. A version 1 Job stores the recipe ID, exact refundable stacks, output, optional slag, cost and spent FE. Starting a heat consumes the heat fuel. Replacing a casing or hatch retains work. Dismantling the owner drops the remaining physical stock and ends the job.

A conveyor or gate saves cargo, entry side and travel. A gate also saves its comparison sample. Only cargo drops. A crate stores its stacks and Keep One preference. The Industrial Controller hold is a block state. Movement and computation stop outside loaded chunks. The client does not settle orders. Back up saves before upgrading. Opening a Phase A world with an older build can discard new blocks and their inventories.

### Future Age III additions

The proposed regional index reads a world seed, dimension and stable region keys. Old chunks can expose oil and scan results without placing new ore blocks in existing terrain. Persist discovered sites and rates through profile changes. New ore blocks may generate in fresh terrain, and the [legacy bootstrap](systems/resources.md) must offer reachable Bauxite without requiring a new world.

Add separate versioned records for paid robot trips, item modules and docked hulls. A paid expedition advances on server running time while its dock is unloaded. No new trip starts there and server downtime earns no progress. Reconcile the result once on return or reload. Buffered results and pending settlements load once. Test old Workshop and Phase F saves, profile changes, a dock broken mid-trip and a detached drive. These are proposed compatibility requirements. Detailed existing saves remain documented below.

Phase C adds FE to rechargeable item components and saves the Battery Bank's stationary reserve, tray contents and settings on the block entity. Charging Docks save their inserted item and mode. Fuse Boxes save the cartridge, timer, settings and latched trip. Terminal orientation lives in block state. Removing a charged bank returns the tray items with their charge. The fixed reserve belongs to the placed bank. Disconnects and cables store no FE. Phase A and B saves need no migration for these additions.

Phase D saves Boiler fuel, heating work and both tank volumes, Engine steam and fractional credit, Pump water and FE, and both Crusher outputs with any reserved order. The relief position is a block state. Pipes have no persistent buffers. New IDs are additive. The Dynamo's existing FE reserve and crank cooldown and the Battery Bank's FE, reserve selection and charge components keep their previous names and meanings. Removing a thermal machine returns queued fuel and item stock. Fluid reserves and the currently burning coal belong to the placed appliance.

Phase E adds equipment IDs and the synced `exora:service_wear` component. Older cells and field tools retain their original charge and capacity. An absent wear value reads as zero. The Electric Press retains the count on a reserved stack, including the single blank in an older job. A workbench reload keeps the reserved input, the exact serviced result and the FE already spent. Existing machine slots and selected recipe IDs keep their meanings. Use matching Exora builds on client and server for the updated recipe stream.

Phase F adds the tank, indicator and construction IDs. The tank saves water in its block entity. The indicator’s facing and mode live in its block state, and the lamp resamples its source after load. Recent throughput readings are transient. Recover tank water with buckets before moving the block. Existing inventory, work order and energy fields retain their meanings.

Patchouli is optional. A guidebook uses a Patchouli-owned item and needs Patchouli on both sides of a multiplayer game.

A disposable world from the old Electrical build opened with the new Workshop. The loader logged removed registry IDs and skipped the old Electrical blocks, block entities and circuit item. Keep a backup if your world uses that build. A saved legacy press job is also exercised by the server tests.

## Proposed petroleum saves

[B2](GATHERING_LINES.md#ownership-and-packs) keeps the B1 schema and grade names. New devices carry a nested version marker `gathering=1` in the Field record. The mill saves its selection, paid terms and settled serial. The station saves separate intake, paid delivery, lift and discharge counts and any isolated unexpected receipt. Crossings save both chambers, valves retain the selected floor and switches retain the low-level latch. Meter windows and route caches are transient. An invalid version or inconsistent grade quarantines the unit. Existing worlds need no terrain conversion.

[B1](FIRST_OIL.md#ownership-and-packs) adds per-dimension `exora_reserves.dat`, scanner and can state, stake data and versioned Field units. Bauxite ore appears only during generation. Existing machine IDs and data stay intact. Dismantling an occupied field machine converts an unfinished job to recoverable feed and seals remaining stock. On placement, review it before enabling automation. An unknown schema suspends the unit and preserves the raw record. Inspect server logs and restore a known-good backup before operating it. The following longer-term rules also apply to later builds. Back up and use matching builds. No downgrade guarantee. Leave existing recipes, machine fields, legacy steam flags, old tanks, batteries, charge components and ongoing A orders readable. Create [dimension reserve data](systems/resources.md#survey-and-throughput-targets) lazily. Pin placement version and discovered snapshots. An unopened area needs no scan or terrain rewrite. No four-cut refinery ever shipped, so there is no such migration.

Version controller, site, can, sealed block, order and generation credit separately. [Ownership and recovery](ARCHITECTURE.md#petroleum-ownership) defines what travels. Never refund a spent fuel charge.

On restart reconcile loaded claims from current block identities, discard transient routes and revalidate every fitting. A normal save/reopen must restore exactly one owner. Chunk files, player inventory and dimension SavedData do not constitute one atomic disk transaction. Test forced termination separately from a clean stop. Use idempotent serials and durable receipts for any future deferred handoff. If torn saves leave inconsistent ownership, suspend the affected operation and diagnose against backup or an operator log. Do not silently replay or claim arbitrary crash rollback across foreign inventories.
