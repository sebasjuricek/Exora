# Age II · Electrical

**Status** — Proposed. The catalog and phases below are a specification for approval. Workshop plates, the hammer, hand crank and shaft assembly provide the starting stock. The age describes a scale of equipment and production that players can build wherever the materials and infrastructure are available. [Catalog and recipe dependencies](../catalog/02-electrical.md) · [Machine interaction standard](../systems/machine-interaction.md)

## Survival route

1. **Build one useful circuit.** Hand-crank copper and iron plates in the Workshop. Shape early copper conductors from copper plate with the Workshop Hammer. Fire ordinary clay in a Furnace and shape the brick into ceramic insulators. Craft a small stack of local cable, a Dynamo and an Electric Press using Workshop parts and vanilla stock.
2. **Move the repetitive work off the handle.** Four to eight turns can charge enough energy for an introductory job. Build a Coal Generator for repeat batches, and use an inline Power Meter to see charge, demand and actual transfer. The Electric Press produces normal plates and the formed case parts used in storage and motors. The original Workshop remains a backup and a way to bootstrap at a second site.
3. **Build electronics with purpose.** A Wire Mill makes wire in volume. The Electronics Workbench uses wire, insulators, formed metal and redstone to manufacture contacts, coils, capacitors, Basic Circuits and Control Relays. Each result has a use in the local electrical workshop. Power short repeat jobs with stored charge and use a fuse to isolate a misconfigured branch.
4. **Choose projects that earn their footprint.** Use direct coal generation for a compact setup. A larger room can use an Electric Pump, Boiler, Steam Engine and the same Dynamo, with separate water, steam and FE connections. A Crusher trades electricity for recoverable ore byproducts. A battery, work light or meter can make a remote maintenance job easier.
5. **Grow toward Mechanized.** Use motors, formed cases, wire, controls and stronger FE supply to build a first powered foundry. Its steel extends the size and duty cycle of machines and handling equipment. An existing Electrical shop remains useful for local stock and small repairs.

## Generation and storage

| Equipment | Starting operating values | Operation and recovery |
| --- | --- | --- |
| Dynamo and Hand Crank | 80 FE per accepted stroke. Eight-tick cooldown. 1,600 FE local reserve and 16 FE/t rear output by hand. | Mount the crank at the front or couple an adjacent Steam Engine to that same face. Full reserve refuses extra work. Manual input and an attached engine share the same physical port. |
| Coal Generator | 24 FE/t, 400 loaded ticks per coal or charcoal, up to 9,600 FE per piece. 2,400 FE internal reserve. | Separate fuel and ash slots. Consume fuel from the slot when a burn starts. Pause burn time when the reserve is full or redstone pauses the generator. After one burn, settle one Ash in its output. Hopper input on top and output below. |
| Steam Boiler | Up to 20 mB steam/t from 5 mB water/t while hot. 2,000 mB water and 2,000 mB steam tanks. Starting balance: up to 400 loaded heating ticks per coal or charcoal. | Consume water only in a successful conversion. Stop converting when steam space or water is unavailable. Retain fuel and heat state across restarts. An explicit vent can empty steam; a Relief Valve releases excess to a safe game sink. |
| Steam Engine | 10 mB steam/t for up to 64 FE/t from a connected Dynamo. 1,000 mB input buffer. | Mount directly against the Dynamo's front. Consume steam in proportion to accepted work, with integer remainder accounting. No byproduct tank in the starter design. A closed outlet or full electrical reserve pauses steam consumption. |
| Battery Bank | 32,000 FE housing, with a shared 64 FE/t charge or discharge budget. | Separate configurable line faces for charging and discharge. A neutral reserve protects local use. Cell slots accept compatible portable packs in a selected charge or discharge mode. Every FE belongs to one buffer. |
| Battery Cell and Portable Battery | 4,000 FE per individually rechargeable Cell. A sealed two-cell Portable Battery provides 8,000 FE at up to 16 FE/t output. | Craft empty. The portable pack uses two empty cells and a case as ingredients. It retains charge on the item and is recovered as an assembly. The Bank is the high-capacity stationary option. |
| Charging Dock | Up to 32 FE/t, one battery or portable tool at a time. | Standard energy transactions and a visible cell slot. Top hopper inserts chargeable stock, bottom extracts only complete charge unless partial export is selected in the UI. Manual removal is always available. |

Exhausted fuel, empty water, blocked ash, no electrical destination, and redstone pause are distinct states. Steam is a game fluid with fixed units and capacity. Boilers stall safely at full output, and there is no destructive overload simulation in this age.

## Distribution and diagnostics

- **Local Cable** transfers up to 32 FE/t through any cable block. **Reinforced Cable** transfers up to 128 FE/t per block. Both use the same FE system and can connect. A mixed route inherits its narrowest remaining capacity. Per-block budgets are shared by branches in a tick, even when multiple machines insert or extract. Corner and junction models show the actual connected faces.
- Cable runs carry no saved charge. Adjacent device ports provide sided NeoForge FE capability access with the same limits as native transfers. Unrestricted input from another FE mod can run an ordinary machine. Device readouts distinguish missing power from insufficient line capacity. External FE does not confer special campaign status.
- A **Power Meter** goes inline and displays last measured transfer, current average over a short visible window, active direction, and the local tier's limit. It shows zero on an idle segment and retains the last successful reading for diagnosis. Metered operation helps the player find constraints and is optional for production.
- A **Disconnect Switch** isolates one electrical face pair. A **Fuse Box** uses a replaceable fuse and detects sustained requested demand beyond its adjustable branch limit. Select a simple threshold and a delay. Ordinary capacity saturation continues to limit transfer without damaging equipment. A tripped box holds the line open until a player resets it. Ship a basic **Junction Box** only if ports need explicit manual isolation beyond an ordinary cable intersection.
- A shared budget is allocated on the server. Rebuild the affected loaded segment after topology or chunk changes. Bound server work by loaded segment and active demand, cap the first release at 256 conductors per connected segment, and show a clear capacity fault for growth beyond that limit. Resolve split/rejoin using block positions and durable device balances. Rotate service order among equivalent sources and consumers. Use no voltage drop or frequency simulation in Age II.
- Redstone pauses new jobs on a machine without clearing existing progress. Pumps and generators can pause work through their own local control. Comparators report an output slot, tank, or reserve where a machine has a clear primary quantity. Higher ages add routing, scheduling and remote policy.

## Manufacturing machines

The [catalog](../catalog/02-electrical.md) gives the material dependencies and proposed inventory. Each machine can be used with hand-fed slots, and the first recipe uses stock from the Workshop and vanilla world.

| Machine | Manufacturing role | Starting work budget and presentation |
| --- | --- | --- |
| Electric Press | Independently stamps blanks and forms housings and contact strip. Can take the same blank stock as the existing press. | 640 FE per single plate or 960 FE per more demanding forming job, up to 16 FE/t. Prominent ram, die preview, loaded blank, guarded linkage and stroke indicator. |
| Electric Furnace | Useful alternative to vanilla fuel smelting. Refines ordinary ores and fires ceramic in a visible heated chamber. | 800 FE per ordinary smelt, up to 20 FE/t. Dedicated feed and output. Displays heat and progress, with lighting tied to active work. Use vanilla smelting definitions where applicable. |
| Ore Crusher | Crushes raw iron or copper and yields predictable stone-like tailings with a construction or aggregate use. The basic ore-to-ingot fallback remains vanilla smelting. | 960 FE per raw ore, up to 24 FE/t. Separate primary and secondary outputs. Output space for both is reserved before commitment. Visible jaw and ore pocket. |
| Wire Mill | Draws plate into conductor wire and produces more useful stock per plate than the introductory hand pattern. | 480 FE per plate at up to 16 FE/t. Output starts at six wire from one copper plate versus two by hand. Rotating dies, visible guide roller and reeled wire. |
| Electric Pump | Routes local water into a tank, pipe or boiler circuit. Bucket filling remains a simple alternative. | 8 FE per 100 mB moved, limited to 100 mB every four ticks. Intake and output faces are labelled on the housing. Time and water are charged only for accepted transfer. |
| Electronics Workbench | Builds contacts, coils, capacitors, circuits and relays from consumable components. Can also build the replaceable Fuse Cartridge. | 320–1,280 FE by component, up to 16 FE/t. Labelled component tray, output slot, active recipe selector, actuator moving only on a powered job and a restrained status lamp. |

Use a fixed visible input and output layout where practical. Support actual inventories backed by block entities, recipe IDs and explicit amounts referenced in data. A work order snapshots the accepted ingredients, selected FE cost and outputs. Persist work and reserved inputs across power interruptions and world reloads. Commit all outputs together or wait for space. Closing a menu leaves the job in the machine. Market trading and shared infrastructure preserve the value of specialist workshops.

## Portable equipment and visual identity

- Keep the initial portable kit small. A **Rechargeable Work Light** gives a player a placeable light for maintenance. A **Field Meter** reads sided FE balance, limit and recent delivery. Its diagnostic mode uses a Battery Cell and a depleted meter still labels the port. Both use the same Charger and cell format. Specialized armor and broader tools are later-age work.
- Carry over Workshop iron housing, warm timber accents and recognizable front faces. Show exposed copper winding where it performs a function. Use cream ceramic terminals, broad mechanical shapes and dark iron casing. Use amber for paused or limited and green for active, with text or icon shape to carry the same meaning.
- Analog gauges should use limited needle movement. Fans, rams, jaws, shafts and reels move only during genuine work. Prefer familiar block shapes, original textures, short animations, and sparse particles. Labels, sockets and item slots should let a player diagnose the system without memorizing a diagram.
- Guidebook entries explain placement, startup, troubleshooting and recovery. JEI displays actual data-driven inputs, outputs, FE, and machine catalysts. Vanilla recipe-book discoveries are discoverability aids.

## Development phases and acceptance

| Phase | Candidate deliverables | Exit checks before starting the next phase |
| --- | --- | --- |
| A · First local circuit | Copper Wire, Ceramic Insulator, Local Cable, Dynamo, Electric Press, low-voltage FE transfers. | Start from existing Workshop stock. Make a plate through fuel-free manual generation, inspect ports, disconnect and reload mid-job, resume once, and verify NeoForge simulation and one-sided limits. Test an unchanged Workshop save and two players using the same machine. |
| B · Repeat production | Coal Generator, Electric Furnace, Wire Mill, Power Meter, Reinforced Cable, Electronics Workbench and the component recipes. | Run a useful repeat batch; measure fuel, line and machine rates; branch and reconnect; assert losses, retry safety, sided capability and input/output backpressure. Play the survival route with new recipes without granting technology states. |
| C · Local utility and storage | Battery Bank, Battery Cells, Portable Battery, Charging Dock, switch and Fuse Box, work light and field meter. | Establish empty and full behaviours, external FE compatibility, battery item transfer across machines and players, clean world reload, redstone pause, fuse reset and no duplicated storage when a network splits. |
| D · Mechanical alternative and ore line | Boiler, Steam Engine, hoses, Relief Valve, Electric Pump and Ore Crusher. | Run a coal and a steam workshop from the same stock. Confirm downtime, controlled restart, pump and fluid accounting, stopped generation on blocked output, ore and tailings recovery, hoppers and a full dedicated-server soak. |
| E · Balance and next-age handoff | Recipe yield/cost tuning, texture and GUI polish, updated Guidebook, JEI categories and validation. | Test from spawn, from Workshop saves, and with two live dedicated clients. Profile a compact grid and the largest supported segment. Use actual Electrical stock for a representative future foundry recipe plan at the documentation level. |

No Electrical phase in this plan contains shipped gameplay. Numerical rates and costs are first playtest targets. Compare startup effort, sustained production, and making duplicate machines before splitting cable tiers further. Keep the shared job and endpoint contracts independent of the individual generator and recipe. [Development roadmap](../ROADMAP.md)

## Electrical versus Mechanized

Electrical gives an individual player several independent machines connected by a room-scale FE grid. Hoppers, comparators and levers handle local stock and simple pauses. Mechanized adds steel structures, process heat, dedicated fluid and bulk routing, conveyors, task equipment, and controllers coordinating several production stages. Basic Circuits, Control Relays, motors and measured supplies feed that infrastructure directly. Players can build a small foundry while keeping their original wiring and use starter machines for reliable backup or outposts.
