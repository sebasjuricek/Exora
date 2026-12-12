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

## Validation targets

Try a short filter overflow, saturated output, simultaneous pickup requests, an inserted wrong fluid grade, and a visible isolated tank. Test unloading near a transfer boundary, cancelling before and after pickup, moving a storage module during a pending reservation, a contested receiving port, and retry after save/load. Confirm that every successfully routed item or fluid unit has exactly one owning location and that a rejected transfer preserves its inputs. [Industry](industry.md) · [Robotics](robotics.md) · [Architecture](../ARCHITECTURE.md)
