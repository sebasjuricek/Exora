# Logistics

Workshop and Electrical sided inventories, hoppers and chests work with the [Mechanized Phase A handling line](../ages/03-mechanized.md#run-a-local-line). Belts, gates, crates and local controls are implemented. Digital stock, advanced fluids and remote operations remain proposed. The goal is to spend less time carrying repeated materials and more time operating the shop, vehicles and exploration equipment.

## Physical paths and digital convenience

| Method | First useful build | Player-facing job |
| --- | --- | --- |
| Manual handling, containers and hoppers | Workshop and Electrical | Feed the first stock and take a finished product. Keep useful low-cost buffers at each machine. |
| Belt Conveyor, Filter Gate and Buffer Crate | III · Industrial production | Move visible stacks through a short factory route and separate matching items. Keep a local waiting or overflow buffer and stop upstream on backpressure. |
| Rated fluid pipe, transfer pump, tank and valve | III · Petroleum and Industrial Power | Deliver typed Crude Oil to a refinery, route finished grades and meter actual flow. A valve isolates or directs a branch. Later pipes feed compatible aviation and launch services. |
| Workcell Arm and Robot Dock | III · Factory Networks and Robotics | Transfer between configured machine faces or expose expedition and farm results. Give each job a real output buffer accessible to an ordinary side/face. |
| Controller, Storage Drive and Access Terminal | III · Factory Networks and Robotics | Store and search large amounts of real items. Refill or withdraw through interfaces while retaining exact inventories, filters and process output ownership. |
| Vehicle cargo and service | III · Road Mobility and beyond | Load goods, drive or tow them, then unload at an authorized destination. A cargo fixture or powered Loading Bay can make repeated handling faster. |
| Freight capsules and phase endpoints | VII–VIII | Pay a mission or link budget and move a known batch to one available receiving port. Remote stock search works independently of a delivery. |

To route physical products, set a filter and attach a physically navigable destination. If acceptance fails, wait in a modest staging buffer, use an optional overflow or stop. Draw belt motion from committed work or its staging slot rather than scattering loose entities. Devices have a visible input/output direction and report disposed, blocked or paused stock. A fluid port keeps an explicit material type, and a valve prevents unintended backflow into the wrong buffer. Water, Crude Oil, Motor Fuel, Industrial Gas, Flight Fuel and Launch Propellant use eligible tanks and cannot be silently substituted. [Fuel system](fuel.md)

The [digital network](digital-storage.md) is the convenience layer for item stock, powering one searchable storage service and supplying configured machines directly. A plant can keep its busiest production chain visible on a belt even with one shared access terminal. A Workcell Arm is useful across misaligned ports. A farm or expedition deposit enters storage only through a real completed buffer result. Use one keep-stocked rule instead of a new transport administration layer. The first network needs just a controller, fitted drive, data cable and an access terminal; occasional work remains possible at the original machine.

## Settlement and bounded work

A local routing service predicts destination acceptance, commits an allowed transfer and debits the source by the actual transfer size. A long-lived reservation names concrete available stock, a destination, permission, and expiry or cancellation behavior, and reflects actual ownership. A buffer or carrier retains items already handed over. Progress and output ownership remain visible if a job pauses between stages. Settlement records bound to stable operation IDs prevent retries and reconnects from committing the same inbound delivery twice. Test external component compatibility before automating it under failures.

Cache loaded topology with bounded invalidation after a cable, valve, block, or chunk changes. Machines and vehicles on physical routes stop advancing through unloaded sections. They never reserve phantom stock, void remaining cargo, or load chunks merely to run. A completed paid Resource Expedition is a special durable timer with no routed entity and belongs to the Robot Dock. A physical delivery to an unloaded digital interface still waits. The remote console may display the last known value as stale, but the player cannot use it as live withdrawable stock. [Robotics](robotics.md)

## Examples along the progression

- The first powered factory belts Steel Rods from a Lathe to a Buffer Crate. A full actuator output stops new work. Behind it, an Arm loads an inconvenient side port with circuit stock. Import the completed actuator stack for a vehicle or robot chassis.
- A Pumpjack loads its Crude Oil buffer. The refinery shares products with Motor Fuel service, Industrial Gas generation and polymer or rubber production. Keep fluid storage and pipes typed. Send solid stock to the digital line for cable jackets, sealed electronics and vehicle parts.
- A Research Lab can observe actual isolated storage and instrument readings. Its instruments report sample runs and failures, while the protected reactor and associated coolant loops retain local control.
- Ship bulk off-world freight as a real cargo manifest to a powered, accessible habitat or shop. Choose one receiving endpoint and account for return stock separately. Leave enough shelter reserve for a late delivery. VII relay access lets players inspect stock and request work locally at that outpost. VIII Phase Link endpoints add direct, powered movement with a checked receiving buffer and one settlement. [Aerospace](aerospace.md) · [Computing](computing.md)

Large rail networks and marine freight are deferred. Road vehicles, fixed pipes, and later freight capsules handle the first transport problems. Add a specialized carrier only when its distinct route, cargo or play role makes it worthwhile. [Vehicle families](../catalog/vehicle-families.md)

## Petroleum corridors

**[B1](../FIRST_OIL.md) ships Service Cans, Storage Tanks and the first three fixed lines.** [B2](../GATHERING_LINES.md) adds Bitumen Lines, valves, crossings, metering, switches and powered transfer. [B3](../GAS_HOUSE.md) adds five grades, 64 mB/t Header Pipe and the Storage Silo. [B4](../TOWER_YARD.md) adds Naphtha and Motor Fuel on both pipe tiers, tower downpipes and metered can service. [B5](../CONVERSION_WORKS.md) adds Station Oil lines and headers, the converter’s grade-selective A and a downward insert chute. [B6](../POWER_DISTRICT.md) uses these same headers to combine two fields and supplies the hall from one rear gas inlet. [Inventory and fittings](../catalog/petroleum.md#field-pipe-and-station-fittings) · [Regional siting](resources.md#survey-and-throughput-targets) · [Conservation](../ARCHITECTURE.md#petroleum-ownership). Build a useful line by connecting a source arrow to a matching intake. No pressure model, incline penalty, pipe inventory, leaky joints, rhythmic clicking or upkeep. Stake the bends first. A player can recover and reroute every dry pipe.

### Local service

| Owner | Stock, mB | External allowance per tank per tick | Service |
| --- | ---: | ---: | --- |
| Pumpjack | 2,000 Crude Oil | 32 | Automatic export, pause when full |
| Process controller | 2,000 per inlet, 4,000 per outlet | 64 | Dedicated tanks. Automatic output if connected. Individual cap across all access to that tank |
| Heater Box on controller | 250 gas + one charcoal slot | 32 | Intake only. A local order debits one heat choice |
| Storage Tank | 16,000 | 64 | Rear in, front out. Passive collection or automatic send |
| Storage Silo | 128,000 | 128 | Numbered inlet and outlet. Select hold floor 0, ¼, ½ or ¾ for automatic send |
| Transfer Station | 2,000 intake and 2,000 delivery | 64 each | 16 FE/t max, 1 FE per mB lifted once between own tanks |
| Generator or Fuel Service Port | 4,000 per device | 32 | Supply from rear or marked fuel inlet. Manual service through the tray |
| Service Can | 1,000 | Host allowance | Single, unstackable, empty or partly full. Tray holds it through repeated ticks until done or removed |

Choose the medium on an empty general tank, valve, station or crossing channel. Show compatible icons at the port and retain the selection after draining. Preset to crude for a new field tank. A **can** instead adopts its first accepted plain grade and clears on empty. Report amount moved and remaining. On direct use transfer one permitted increment, or use the tray for hands-free filling. A service stop can draw only committed stock. Provide a local drain-to-can control on isolated inlets to recover mistakes. No product inlet or overwrite on grade change. Keep the void-free rule even when unplugging a partial can. Gas ratings are categorical (latched can and marked petroleum fittings), never a pressure puzzle. Water and steam stay on their legacy devices.

**Pipe allowance.** Use fixed Line Pipe at 32 and Header Pipe at 64 mB per tick, shared across offers. A single native sender tries once per four ticks at its existing staggered phase. Through one path it can therefore deliver at most **8 or 16 mB/t on average**, possibly less with other traffic. These are sustained single-sender examples. Never multiply a live allowance by four on a dispatch tick. A tank receiving and sending on the same tick shares its budget, so a full header on each side of a small tank may contend. Offset, separate buffers or use the silo. Direct neighbor push uses the same cadence. Player and capability access spend the same external allowance. Local conversion uses its own recipe cap.

**Junctions.** A same-grade tee shares one pipe budget. Prefer normal destinations before any explicit recovery target. Keep the existing rotating offer order. Multiple inlets do not promise an exact ratio. Crossings are two isolated straight buffered paths, locked to perpendicular horizontal axes. A check valve accepts only at its tail. A stop valve closes both directions when shut, retaining contents. The flow meter is directional and reads actual discharge over 20 and 200 ticks. Use a zero to distinguish lack of movement from the nominal rating. Inspect for empty inlet, full local chamber, closed outlet or no accepting route.

Each inline instrument, valve or crossing channel is a **terminal** with a 250 mB chamber, 128 combined mB/t access and 64 maximum per push. It ends discovery on one side and starts a fresh push at the other. No recursive forwarding during a fill. Arrow sides are independent of pipe arms. A Priority Valve offers up to one shared push to the primary, then offers leftover above the local floor (0, 25 or 100 mB) to the secondary. Preserve the floor for primary use only. Give the heater primary access and set 25 to protect one further heat when its own inlet is full. Prevent automation draining the floor via the secondary capability. A Tank Switch turns on at or below 25% and off at or above 75%, invertible, retaining the last state between. Compare actual stored quantity, with a disconnected indication and no call on a missing tank. Other tank comparators report 0 empty, 1–15 by fill. A redstone hold on a machine pauses work, leaving committed stock available. On generators the default signal stops export. Select Call mode to run only while signaled by a Reserve Relay.

**Why power a Transfer Station?** It collects from a neighboring passive tank's permitted output as well as taking pushes, then pays to move up to 16 mB each tick to delivery. Only this device actively draws from a passive endpoint. Prefer a push if already supplied. A full delivery side costs nothing. On restore never bill stored delivery twice. Use at a distant passive reserve, a buried intake or to meter a known quantity (1,000, 4,000 or continuous) from a silo. Count actual lift toward the selection. Leave discharge running to finish the parcel. No station required just to join two functioning senders and receivers. Passive break tanks are a valid cheaper alternative.

### Route examples

~~~text
   96 Line Pipe           80 Line Pipe
well ─────────► tank ─► Transfer Station ───────► crude silo ─► Separator
                hold    one paid lift              float
second head ───────────── independent pipe ────► separate intake tank ─► second train
~~~

- A 176-pipe run in two spans takes eleven lots of Line Pipe (22 plates and eleven rods) plus fittings. Count bends, vertical runs and branches toward the **128 connected pipe nodes** allowed per discovered segment. A single unbroken 129 fails even with a bigger motor. Mark 96 as a comfortable design length, with room to branch. Never rejoin both sides around the break. A valve, tank or station gives a real boundary. Invalid or oversized routes should say where to split. Limit discovered roots as today. Route only within a loaded dimension.
- Standard plus rich can offer 10 mB/t. A common simple outlet pulsing 32 every four ticks falls short by 2. Give each its own pipe or fit the common outlet and run for 64, checking the inlet, buffer and drain too. An empty 16,000 tank with no drain fills in 200 s at a standard well. A full 128,000 silo covers 1,600 s at 4 mB/t with no incoming stock, less any floor. The number on the float is time to go build, not a promise of production elsewhere.
- **Simulation distance matters more than pipe length.** At 6 chunks simulation distance, two heads about 96 blocks apart with the operator near the midpoint are good candidates. Verify actual ticking chunks, dimension rules and the whole path, especially on diagonals. A 176-block line may need two players, a higher simulation distance or deliberate staged buffers. Place intermediate tanks where two successive work areas overlap. Fill upstream while building there, then draw the real saved stock from a loaded break tank farther along. A pipe with a missing middle cannot deliver. A sender on an inactive edge never catches up. For a distant established base, move processing toward the wells or carry filled cans. No tickets, virtual underground links, remote drain or global stock.
- Use a local route inspection on a meter to display grade, measured rate, discovered node count, first boundary, and "edge unavailable" at an unloaded continuation. Distinguish an unloaded branch from proof that a whole route failed. Never imply a remote destination exists beyond a discovery limit. Include one short loaded test leg in the guide. Provide a corrective action before encouraging a player to place another hundred pipes.

## Validation targets

Try a short filter overflow, saturated output, simultaneous pickup requests, an inserted wrong fluid grade, and a visible isolated tank. Test unloading near a transfer boundary, cancelling before and after pickup, moving a storage module during a pending reservation, a contested receiving port, and retry after save/load. Confirm that every successfully routed item or fluid unit has exactly one owning location and that a rejected transfer preserves its inputs. [Industry](industry.md) · [Robotics](robotics.md) · [Architecture](../ARCHITECTURE.md)
