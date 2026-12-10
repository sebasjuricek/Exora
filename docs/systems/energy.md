# Energy

**Status** — The Hand Crank drives the Workshop press or a Dynamo. Electrical Phases A–F include sided FE ports, bufferless cable, coal and steam generation, diagnostics, batteries, branch protection and individually rechargeable Engineer equipment. Later sources remain proposed. Energy roles and electrical interoperability follow [confirmed decision EX-004](../DECISIONS.md).

Power starts with visible motion and develops into systems that can serve different loads across a factory. Every source shows what it turns into power, every route has visible headroom, and machines explain when a supply falls short. The same early machines can run isolated, auxiliary, or emergency circuits in later ages.

## Energy forms

| Form | Player decisions | Generation, transfer, and storage | Machine behavior |
| --- | --- | --- | --- |
| Mechanical work | Choose where to use the Hand Crank and where to build an electrical line. | A Hand Crank delivers discrete work. The assembled Dynamo stores generated electricity. | The Mechanical Press consumes delivered work. A Mechanical Dynamo converts work to electricity. A disconnected input pauses its consumer. |
| Electricity | Match the cable tier and transfer headroom to a cluster of loads. | Mechanical Dynamo first. Later storage buffers, breakers, and transformers serve separate segments. NeoForge Energy provides an interoperability boundary. | Each powered job declares demand. Rated load receives stable power. Constrained circuits serve priority loads first and display brownouts. |
| Thermal energy | Decide which machines share heat and whether waste heat can serve another job. | A local heater or a recipe's internal fuel input starts a thermal process. Later insulated ducts and thermal reservoirs carry and buffer heat. | A kiln, autoclave, or compatible process checks a heat band. Waiting for heat, an empty buffer, and blocked coolant returns have distinct status. |
| Fuel | Choose a local, stockpile-friendly input for intermittent work or an isolated site. | Vanilla furnace fuels may serve compatible early jobs. Later recipe-defined fuel cartridges or fluids can be moved in appropriate inventories and tanks. | A fuel-powered process declares its compatible fuel and burn work. It can buffer usable work and reports remaining fuel separately from electricity. |
| Exotic field charge | Build short, coordinated systems near high-tier equipment and plan reserve for discrete operations. | The Exotic Resonator charges Field Cells through a Field Lattice fixture. A cell retains charge until an authorized local device uses it. | A Phase Gate reserves a Field Cell pulse and verifies its electrical reserve before departure. Ordinary machines continue using electricity. |

## Workshop and Electrical

- Aim a Hand Crank at a Mechanical Press. Each valid action transfers bounded work to the selected output face. The press displays recipe progress and stalls when motion stops. Cranking a blocked machine leaves its inventory unchanged. The crank's arm and handle turn a quarter revolution on each accepted stroke while its mount and axle stay fixed; the angle is visual and starts at rest after a reload.
- The Dynamo converts 80 FE per accepted Hand Crank stroke, with an eight-tick cooldown, 1,600 FE reserve and up to 16 FE/t from the rear port. The Electric Press receives up to 16 FE/t at its rear. Local Cable transports up to 32 FE/t per block across all branches and refuses routes in loaded components larger than 256 cables. [Electrical specification](../ages/02-electrical.md)
- Steam pushes through ceramic-banded pipes from a Boiler to the Steam Engine. An aligned Engine drives the Dynamo up to 64 FE/t using the same rear FE terminal and reserve as the Hand Crank. Blue-banded Water Pipes feed the Boiler from a Pump or another sided fluid handler. A ready tank with no downstream steam space stalls safely. [Electrical steam line](../ages/02-electrical.md#phase-d-steam-drive-and-ore-production)
- An inline meter measures actual electrical transfer. The Electrical Status Indicator samples availability, operation or redstone from its rear face. External FE pulls can draw from more than one supply per tick and account for each shared cable section on every committed transfer.
- Fit a Battery Bank with Battery Cells or Portable Batteries and place it beside intermittent loads. Configure its separate input and output, then set a reserve for local charging. A fuse isolates sustained requested load above its selected threshold, and a disconnect isolates a line by hand. A player can instead keep a second mechanical drive as a backup. Buffers report stored energy and current transfer separately.

## Industrial grids and local conversion

**Segmentation.** Start with low-voltage segments. Subsequent rated segments support higher transfer rates or longer distribution according to tuning. A transformer transfers power between two specified voltage tiers with a declared cap and loss. A breaker controls one segment boundary and can be manually reset once demand or wiring is corrected. Placing an incompatible device produces an actionable diagnostic and keeps it disconnected. An ordinary wiring mistake should be recoverable with visible feedback.

**Allocation.** Consumers request operating power only when they have work. Within a segment, issue bounded transfers fairly among available sources and equal-priority loads. A player may opt into an explicit priority class for lighting, air service, or critical machinery. Reserve explicit battery capacity for critical loads if the grid controller supports that mode. Demand spikes should be solvable through short buffers, staging jobs, or a clearer run of cable.

**Heat and fuel.** A furnace can start with self-contained fuel/heat and a thermal recipe. A later plant can move reusable heat through simple connectors, share a thermal reservoir between batch jobs, and return coolant through a separate route. Keep state coarse and explicit. A player routes fuel or coolant with ordinary inventories and pipes, and the energy machine owns the conversion. A waste heat or coolant return can have an downstream use with a safe, declared handling route.

**Atomic and fusion.** The Atomic Reactor uses game-only Token Cores and a visible cooling/status loop. The bay reduces output or idles when cooling is unavailable. The Fusion Reactor uses fictional Fusion Capsules. A startup buffer supplies its first cycle, and it can sustain a larger facility once stable. Conventional generation and buffers cover the first precision batches and startup. A meter can measure a useful job supplied by the reactor. Both power branches supply standard electrical power to the existing grid. [Atomic](../ages/05-atomic.md) · [Fusion](../ages/06-fusion.md)

**Off-world and exotic.** Carry a charged buffer or a validated source on the first trip. Reserve shore power for a shelter, air refill, and the return route before enabling ore processing. An off-world base can operate ordinary LV subnetworks. Later, a Stellar Collector feeds electricity into a dedicated Reserve Buffer. A Stellar Relay exports reserved electrical batches to a paired Grid Coupler. A Phase Gate route separately uses local electrical power and a Field Cell pulse. Keep independent fallback reserves at both endpoints so an interruption pauses dispatch and can be diagnosed from either side. [Orbital and Planetary](../ages/07-orbital-and-planetary.md) · [Cosmic Engineering](../ages/08-cosmic-engineering.md)

## Generation and storage across the eight ages

| Age | Supply and storage direction |
| --- | --- |
| I · Workshop | Direct hand-driven work and mechanical fixtures. |
| II · Electrical | Hand Dynamo, Coal Generator and a modular steam drive. Local 32,000 FE banks and rechargeable 4,000 and 8,000 FE items buffer short jobs. |
| III · Mechanized | Expand Electrical supply through parallel circuits and buffered duty cycles for process heat, steel and controls. Rate future stationary housings for longer industrial jobs. |
| IV · Aerospace | Flight Batteries and Charge Bays supply short sorties and dedicated return reserves. Starter grids remain useful at landing sites. |
| V · Atomic | Sustained output comes from the in-game modular reactor. Dedicated reserves supply laboratory and site loads during service. |
| VI · Fusion | A precharged reserve starts the high-output fictional Fusion Reactor. High-throughput local buffers can support precision batches. |
| VII · Orbital and Planetary | Solar Masts use local sky and daylight. Flight Batteries and habitat banks cover darkness and reserve critical utilities. |
| VIII · Cosmic Engineering | Stellar branches feed allocation-aware Reserve Buffers and audited export links. Field Cells remain a separate service medium. |

A placed bank owns its balance and its rating. Portable units define capacity and throughput per registered item and expose the same FE capability. Larger endpoints use the existing integer FE contract and wide menu values. An eventual multi-site ledger may use a wider aggregate with bounded FE transactions at each port. Rates for later ages remain design work until a representative load is playable and measured.

## Interfaces, persistence, and tests

The logical server owns energy balances. A connection declares form, direction, compatible tier, and throughput. Query or simulate transfer first, then commit the accepted amount once. Clamp NeoForge Energy exchanges to the endpoint API range and expose them only on configured compatible electrical faces. External Energy can contribute supply wherever expressly allowed. Campaign evidence records Exora facilities and their successful work separately from generic energy insertion.

On topology changes, rebuild the affected loaded segment and carry balances with their actual storage owners. Avoid transferring through unloaded boundary nodes. Unloaded stores keep their own persisted balances. No catch-up tick manufactures input energy while machines are unloaded. Show disconnected, paused, empty, overloaded, and nonfunctional states with the affected port or segment.

Verify direct work and simulated requests, loss accounting, input/output caps, equivalent meter totals through save and reload, battery priority on brownout, incompatible wiring recovery, segment split and merge, and interruption of a high-tier reservation. Keep the first two ages playable with local connections and simple visual diagnostics. [Architecture](../ARCHITECTURE.md) · [Industry](industry.md)

## Modular Atomic Reactor service

Use the same controller interfaces for compact, heat-service and high-output configurations. The plant owns its fictional Token Core, service state and heat allocation. Keep reactor supervision and reserve checks local to the controller. A remote system can read status or request a safe pause through the approved action list. Compare actual heat delivered to a receiver and keep residue handling in the plant's local service buffer. [Reactor configurations](../catalog/industrial-products.md#power-and-thermal-service)
