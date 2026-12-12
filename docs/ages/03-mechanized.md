# Age III · Mechanized and Applied Technology

**Phase A is implemented.** Phases B–E remain proposed. Age III changes the player’s scale of work: build one steel shop, tap a permanent oil site, then use the output to make cars, supply machines from one terminal, and send a robot out for materials. The physical requirements below define access. Any part can be supplied by another player or made earlier if the station and ingredients are available.

| Phase | First useful result | What lets it start |
| --- | --- | --- |
| A · Materials and Foundry | Make steel, frames and actuators at a small hand-fed works. | Iron, charcoal, brick, Workshop tooling, Electrical circuits and a metered supply. |
| B · Petroleum and Industrial Power | Locate and pump crude, run a refinery batch, and power a substantial factory. | A’s frames and motion parts, Electrical controls and old grid power. |
| C · Road Mobility | Build and service an everyday car. Expand into a collection and a few distinct work vehicles. | A’s parts, B’s rubber and polymers, plus charge or Motor Fuel. |
| D · Factory Networks and Robotics | Store and request stock in one place. Automate a batch and start recurring resource expeditions. | A’s machines, B’s materials and power. Uses no road vehicle. |
| E · Field Systems | Drive a tracked vehicle and try optional Minecraft combat roles and effects. | Common production and vehicle hardware, plus world/server policy. |

A and B are the manufacturing spine. C and D can develop in parallel. E, premium cars, renewables and construction machines are elective. Aerospace uses the materials and petroleum chain, with no mandatory car, robot, digital network, scenario or completion badge.

## A · Materials and Foundry

### Form the Industrial Furnace

Stand facing a space three wide, two high and two deep. Place every fitting facing you. Use an iron pickaxe or better to recover the blocks. The controller's **Ports** diagram numbers the cells from your viewpoint and highlights a missing or misaligned block.

| Layer | Left | Center | Right |
| --- | --- | --- | --- |
| Front upper | 4 · casing | 5 · casing | 6 · casing or extra Item Port |
| Front lower | 1 · Fuel Hatch | 2 · Furnace Controller | 3 · Item Port |
| Back upper | 10 · casing | 11 · casing | 12 · casing |
| Back lower | 7 · casing | 8 · casing | 9 · casing |

Use nine Refractory Casings for a basic shop. Three crafts take 12 bricks and three Iron Pressed Plates. Give each furnace its own wall. Connect the controller to a Coal Generator through a Power Meter and Local Cable. Use the underside or the front for wiring. The controller accepts FE on any face.

Open the controller. Load four iron ingots into 01. Split two coal or charcoal between 02 for carbon and 03 for heat. The first fifth of the job heats the chamber. At 24 FE/t, four Steel Ingots settle in A in ten seconds. For slag, replace cell 6 with another Item Port before the first FE arrives. Tray B then collects one Furnace Slag per batch. Two slag, two gravel and an Iron Pressed Plate make four Industrial Flooring.

For automation, feed iron and carbon into the lower Item Port and extract steel there. The Fuel Hatch takes heat fuel only. The upper port exports slag. Each works from any side. The comparator on the controller reports the fuller output.

### Turn and assemble

Make two heats. Spend two of the eight ingots on the Power Lathe. Turn four ingots into eight rods. Craft the Assembly Bench with the two remaining ingots and two rods. Use four rods for a frame and one for an actuator. Keep the spare rod as a Filter Gate sample. [Parts and costs](../catalog/03-mechanized.md#machine-orders)

The two heats, four cuts, frame and actuator total **24,000 FE** with earlier parts in hand. A full Level I bank with an 8,000 FE reserve can cover this work alone. Run one station at a time on a metered feeder. The lathe and bench take up to 48 FE/t each, so use a reinforced line and bank or steam Dynamo for full speed. A Coal Generator works at half speed for these two machines.

Choose an order with the arrows before loading. Faded stacks show quantities for the next batch. The menu reads actual and rated FE/t, progress and the first blocker. Click the progress bar to open JEI. Feed from the top, front or sides. Collect at the back or below. Supply power from any side.

### Run a local line

Place a belt behind a west-facing lathe and a gate one step farther east. Look east to place both. Put a crate east of the gate and an Assembly Bench to its south, facing west. Use a rod on the empty gate. Exact matches turn right into the bench. Other cargo, including axles, goes straight. Select frames and load plates. A belt pulls up to eight items from the rear and carries them one block in ten ticks. The line waits at a full destination. No handling device draws FE.

- Use a held stack to load a belt. Empty-hand use reports status. Sneak-use with both hands empty to retrieve cargo, then repeat on an empty gate to forget its sample. A hopper underneath can take stopped cargo.
- The 18-slot Buffer Crate serves every face. Sneak-use it empty-handed to toggle **Keep One**. Automatic extraction then leaves one of each stack as a place marker. Players may take the last item.
- Use an Industrial Controller for totals from immediately adjacent machines and crates. Sneak-use with empty hands to toggle a redstone hold on all sides. A lever also pauses work. Comparators read crate fullness and belt occupancy.

### Recover a stopped batch

A power cut, redstone hold, full tray or broken structure preserves progress. Clear the obstruction and restore the original footprint. A job started with recovery needs its upper port back. Removing the controller, lathe or bench ends that job. Pick up queued stock, reserved ingredients and completed products. Burned heat fuel and spent energy stay spent. The controller owns the furnace's contents, so a detached hatch drops no second inventory.

![Controller panel during a heat](../images/mechanized-panel.png)

## B · Petroleum and Industrial Power

**Proposed.** Start with the [pre-B review](../PRE_PHASE_B_REVIEW.md). The first 1,000 mB at a low site takes 8,000 FE to pump and 14,400 FE plus one charcoal to refine. Run those stages separately on a reinforced line. A Level I bank can keep its 8,000 FE reserve. Sample Bauxite with the scanner, a common canister and a hammer on existing terrain.

1. **Survey.** Build a hand-held Geological Scanner from an earlier Basic Circuit, Copper Wire, glass and a Level I Battery Cell. Scan a surface area for an eligible Crude Oil reservoir. The reading gives a direction, grade or expected sustainable rate, and a marked extraction location. Crude is a saved regional resource, so the same process works in an old world. Scans and placeable markers aid setup. They do not confer an unlock.
2. **Extract.** Place a Pumpjack with a steel frame, motion assembly, controls and an output tank at a valid reservoir site. Run its first stroke from prior-generation FE. Supply a typed crude line to a storage tank and the Petroleum Refinery. Start with a local tank or manually move a rated container. Separate ports let the pump pause without losing already collected crude. The beam's visible strokes match accepted batches.
3. **Refine.** Connect a powered refinery controller, processing section, and labeled output ports. The first recipe yields Motor Fuel, Industrial Gas, Petrochemical Feedstock and Bitumen in calibrated fixed game quantities. There is no separate natural gas ore or alternate renewable refinery. Enable a recoverable overflow option only where there is an explicit output rule. Typed pipes and rated containers preserve each fluid's identity. The important controls are batch, flow, full output and the current blocker.
4. **Use the cuts.** Fill vehicle tanks at the Fuel Service Port. Keep existing solid-fuel backup or feed Industrial Gas to a Works Generator. Use an FE-powered compact Materials Processor and separate recipes to make Polymer and Synthetic Rubber from Petrochemical Feedstock. Polymer insulates electronics and protects cases. Rubber makes wheels, seals and dampers. Bitumen is optional road stock; ordinary routes still work. Bauxite can be acquired in III and yields lightweight Aluminum Stock for IV. The steel pump, first generator and refinery require no new resin, rubber, or aluminum.
5. **Size an industrial bus.** Supply a metered Industrial Trunk from a Works Generator and a Level II bank. Test about 192 FE/t on Motor Fuel or 256 FE/t on Industrial Gas, with a 256 FE/t shared trunk section. The three Phase A stations together draw up to 120 FE/t. Add the existing Wire Mill and Electronics Workbench at 16 FE/t each to test 152 FE/t. Schedule pumps, refining and charging or use a second metered segment when observed demand rises. Keep the old Coal Generator and 64 FE/t steam-driven Dynamo as low-cost starter and restart power. Initial startup and first fill must work before gas is available. Later solar, wind and hydro add site-dependent alternatives, with ordinary storage smoothing supply. [Resources](../systems/resources.md) · [Petroleum and fuel](../systems/fuel.md) · [Energy](../systems/energy.md) · [Storage levels](../systems/energy-storage.md)

## C · Road Mobility

Build a Vehicle Works around a powered assembly station and a clear bay. The preview lists the frame, drive, wheel set, controls, seats and compatible fittings. An empty bay and complete inputs produce one persistent hull. Add a Fuel Service Port or Charge Bay with matching power and fuel. Ordinary roads are optional. An existing yard, flatter field track or trail is enough to start.

- **First three**: Juniper Hatchback for everyday travel, Facet angular electric pickup for a charged utility platform, and Relay Cabover for moving bulk stock. The Facet has original bodywork, painted options and an exposed load bed. Its current load and actual draw determine range.
- **Collection**: expand after the shared chassis works into a luxury sedan, sports model, supercar, hypercar, trail SUV and luxury SUV. Distinguish steering, traction, ride, seats and drive layout, with plausible strengths at Minecraft scale. Some cars are simply enjoyable to collect. Two primary trucks and two useful construction vehicles are enough initially. Rail, marine, highly specialized freight and deep customization wait for a practical need.
- **Ownership and recovery**: place paint and wheel options at the same service station. Use a preview of compatible fittings. Parking, damage, a depleted reserve, docking and repair preserve the serial, inventory and fitted parts. Start with hand-loaded cargo and normal direct driving. A second driver or blocked berth cannot copy a hull. Aim for minutes of usable driving between services; tune a 64,000 FE Level II traction pack at roughly 8–10 FE/t cruise before adding variants. [Vehicle families](../catalog/vehicle-families.md#mechanized-fleets) · [Vehicle systems](../systems/vehicles.md)

## D · Factory Networks and Robotics

**Store and use real stock.** Place one powered Network Controller, a Storage Drive with an empty Storage Module, Data Cable and an Access Terminal. Deposit a mixed chest and search the shared inventory. Add one Import Interface and one Export Interface for a real machine loop. Their filters can be set from the item itself. The Crafting Terminal can draw ingredients and return leftovers to storage. A Processing Interface can stage inputs with a known machine and accept its result. Prove an explicit one-batch request before expanding to unattended patterns. Physical belts, hoppers and crates remain cheap, visible starts. [Digital storage](../systems/digital-storage.md)

**Automate distinct tasks.** A Workcell Arm moves items between reachable faces in a loaded workcell. A Utility Robot uses interchangeable Farm or Expedition Modules. The farm module works mature crops and replants only if it has seeds, using a bounded loaded plot. The expedition module visibly leaves a Robot Dock, enters a saved expedition state, and returns with a bounded profile-driven batch. Register the local regional mineral profile, charge the dock, fit a module, and provide output room. There are no blocks to break, tunnels to pathfind, route points to mark, or distant chunks to keep loaded. Profiles favor particular available resources, with vanilla mining still useful for fast targeted stock.

**Let it repeat.** A loaded dock can automatically buy another trip from its own verified FE when the buffer can accept the next result. A paid in-flight trip can reach its return time while you are on another planet. The result settles once, with no new trip while the dock is unloaded. Output, reservations and limitations are visible in the dock and, where connected, in the terminal. Routine service is recharge and reload; repairs or refits are occasional and explicit. [Robotics](../systems/robotics.md)

## E · Field Systems

Optional server-configurable Minecraft combat uses the same Vehicle Works, chassis, controls and service parts. A Scout Tank drives as a tracked platform and has a separately operated game turret. A range fixture assembles abstract handheld, projectile and area-effect items from invented stock. Sidearm, utility carbine, scattergun and marksman roles trade in-game handling and effect pacing. Marker Bomb and Signal Missile provide distinct authorized effects. Later aircraft and science-fiction equipment reuse the effect profiles and permissions. Give servers clear options for stance, allowed mobs or players, protected areas, expiry, and terrain effects. Practice leaves terrain intact. All civilian, scientific and space recipes work with combat disabled. [Combat](../systems/combat.md)

## Exit checks

- In a Workshop/Electrical save, hand-feed steel, find oil in old chunks and run the first refinery batch on earlier power. Test wrong grade, blocked output, unload, shared ports and repeated inputs.
- Stock one drive, play with a split/rejoin, and trace a rod through storage, a processing request and finished assembly. Pause on missing FE, filters or space. Verify one settlement.
- Take the Juniper or Facet between ordinary service points, estimate usable range and recover the original depleted hull. Measure actual play before building the rest of the fleet.
- Dispatch one resource expedition, unload or travel away, restart and recover one batch. Test a blocked dock, a powered repeat and a scanned region with a different profile.
- Deliver Steel Frames, actuators, Polymer, rubber and Aluminum stock to a light fabrication cell. The conventional refinery supports aerospace through a later finisher, while the civilian base works with no optional field or vehicle required.

[Age III inventory](../catalog/03-mechanized.md) · [Aerospace](04-aerospace.md) · [Implementation roadmap](../ROADMAP.md) · [Presentation](../systems/visual-language.md) · [Technical references](../TECHNICAL_REFERENCES.md)
