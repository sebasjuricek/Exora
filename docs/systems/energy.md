# Energy

**Status** — The Hand Crank supplies bounded work to an adjacent press. The Water Wheel supplies sustained work through straight shafts and corner couplers. Electrical and other energy forms are planned. Energy roles and electrical interoperability follow [confirmed decision EX-004](../DECISIONS.md).

Power starts with visible motion and develops into systems that can serve different loads across a factory. Every source shows what it turns into power, every route has visible headroom, and machines explain when a supply falls short. The same early machines can run isolated, auxiliary, or emergency circuits in later ages.

## Energy forms

| Form | Player decisions | Generation, transfer, and storage | Machine behavior |
| --- | --- | --- | --- |
| Mechanical work | Choose a short shaft run, a direct hand drive, or a sustained source. | A Hand Crank delivers discrete work. A Water Wheel and shaft connections sustain motion where available. A proposed Flywheel holds a limited reserve of mechanical work. | The Mechanical Press consumes delivered work. A Mechanical Dynamo converts work to electricity. A disconnected input pauses its consumer. |
| Electricity | Match the cable tier and transfer headroom to a cluster of loads. | Mechanical Dynamo first. Later storage buffers, breakers, and transformers serve separate segments. NeoForge Energy provides an interoperability boundary. | Each powered job declares demand. Rated load receives stable power. Constrained circuits serve priority loads first and display brownouts. |
| Thermal energy | Decide which machines share heat and whether waste heat can serve another job. | A local heater or a recipe's internal fuel input starts a thermal process. Later insulated ducts and thermal reservoirs carry and buffer heat. | A kiln, autoclave, or compatible process checks a heat band. Waiting for heat, an empty buffer, and blocked coolant returns have distinct status. |
| Fuel | Choose a local, stockpile-friendly input for intermittent work or an isolated site. | Vanilla furnace fuels may serve compatible early jobs. Later recipe-defined fuel cartridges or fluids can be moved in appropriate inventories and tanks. | A fuel-powered process declares its compatible fuel and burn work. It can buffer usable work and reports remaining fuel separately from electricity. |
| Exotic field charge | Build short, coordinated systems near high-tier equipment and plan reserve for discrete operations. | The Exotic Resonator charges Field Cells through a Field Lattice fixture. A cell retains charge until an authorized local device uses it. | A Phase Gate reserves a Field Cell pulse and verifies its electrical reserve before departure. Ordinary machines continue using electricity. |

## Workshop and Electrical

- Aim a Hand Crank at a Mechanical Press. Each valid action transfers bounded work to the selected output face. The press displays recipe progress and stalls when motion stops. Cranking a blocked machine leaves its inventory unchanged. The crank's arm and handle turn a quarter revolution on each accepted stroke while its mount and axle stay fixed; the angle is visual and starts at rest after a reload.
- The Water Wheel offers one work unit every eight ticks while flowing water is directly below it. One output uses at most 16 loaded straight or corner connectors and one machine port. The route carries no stored work. The wheel stops delivering when the flow or route breaks. Use the wheel to inspect flow and routing, and sneak-use a coupler with an empty hand to disconnect or reconnect it.
- Mount a Mechanical Dynamo on a known working drive. In the starter grid, charge its internal work buffer with a Hand Crank, then feed the Circuit Bench through Low-Voltage Cable with a fitted Power Meter. A directly driven, supervised run can meet the first meter test. A Water Wheel and shaft drive support longer runs without ongoing input from a player.
- Fit the Power Meter to the segment between the generator and the load. Its screen shows source rate, delivered rate, time under load, and the last outage reason. A usable circuit must deliver measured work to the active bench and produce an actual Basic Circuit. The demonstration requires an active job under measured load.
- Once a Battery Bank is available, fit it with Lead-Free Cells and place it beside intermittent loads. A player can instead keep a second mechanical drive as a backup. Buffers report stored energy and current transfer separately.

## Industrial grids and local conversion

**Segmentation.** Start with low-voltage segments. Subsequent rated segments support higher transfer rates or longer distribution according to tuning. A transformer transfers power between two specified voltage tiers with a declared cap and loss. A breaker controls one segment boundary and can be manually reset once demand or wiring is corrected. Placing an incompatible device produces an actionable diagnostic and keeps it disconnected. An ordinary wiring mistake should be recoverable with visible feedback.

**Allocation.** Consumers request operating power only when they have work. Within a segment, issue bounded transfers fairly among available sources and equal-priority loads. A player may opt into an explicit priority class for lighting, air service, or critical machinery. Reserve explicit battery capacity for critical loads if the grid controller supports that mode. Demand spikes should be solvable through short buffers, staging jobs, or a clearer run of cable.

**Heat and fuel.** A furnace can start with self-contained fuel/heat and a thermal recipe. A later plant can move reusable heat through simple connectors, share a thermal reservoir between batch jobs, and return coolant through a separate route. Keep state coarse and explicit. A player routes fuel or coolant with ordinary inventories and pipes, and the energy machine owns the conversion. A waste heat or coolant return can have an downstream use with a safe, declared handling route.

**Atomic and fusion.** The Atomic Reactor uses game-only Token Cores and a visible cooling/status loop. The bay reduces output or idles when cooling is unavailable. The Fusion Reactor uses fictional Fusion Capsules. A startup buffer supplies its first cycle, and it can sustain a larger facility once stable. Conventional generation and buffers cover the first precision batches and startup. Fusion commissioning meters a useful job supplied by the reactor. Both power branches supply standard electrical power to the existing grid. [Atomic](../ages/05-atomic.md) · [Fusion](../ages/06-fusion.md)

**Off-world and exotic.** Carry a charged buffer or a validated source on the first trip. Reserve shore power for a shelter, air refill, and the return route before enabling ore processing. An off-world base can operate ordinary LV subnetworks. Later, a Stellar Collector feeds electricity into a dedicated Reserve Buffer. A Stellar Relay exports reserved electrical batches to a paired Grid Coupler. A Phase Gate route separately uses local electrical power and a Field Cell pulse. Keep independent fallback reserves at both endpoints so an interruption pauses dispatch and can be diagnosed from either side. [Orbital and Planetary](../ages/07-orbital-and-planetary.md) · [Cosmic Engineering](../ages/08-cosmic-engineering.md)

## Interfaces, persistence, and tests

The logical server owns energy balances. A connection declares form, direction, compatible tier, and throughput. Query or simulate transfer first, then commit the accepted amount once. Clamp NeoForge Energy exchanges to the endpoint API range and expose them only on configured compatible electrical faces. External Energy can contribute supply wherever expressly allowed. Campaign evidence records Exora facilities and their successful work separately from generic energy insertion.

On topology changes, rebuild the affected loaded segment and carry balances with their actual storage owners. Avoid transferring through unloaded boundary nodes. Unloaded stores keep their own persisted balances. No catch-up tick manufactures input energy while machines are unloaded. Show disconnected, paused, empty, overloaded, and nonfunctional states with the affected port or segment.

Verify direct work and simulated requests, loss accounting, input/output caps, equivalent meter totals through save and reload, battery priority on brownout, incompatible wiring recovery, segment split and merge, and interruption of a high-tier reservation. Keep the first two ages playable with local connections and simple visual diagnostics. [Architecture](../ARCHITECTURE.md) · [Industry](industry.md)

## Modular Atomic Reactor service

Use the same controller interfaces for compact, heat-service and high-output configurations. The plant owns its fictional Token Core, service state and heat allocation. Keep reactor supervision and reserve checks local to the controller. A remote system can read status or request a safe pause through the approved action list. Compare actual heat delivered to a receiver and keep residue handling in the plant's local service buffer. [Reactor configurations](../catalog/industrial-products.md#power-and-thermal-service)
