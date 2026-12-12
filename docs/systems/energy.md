# Energy

**Status** — The Hand Crank drives the Workshop press or a Dynamo. Electrical Phases A–F include sided FE ports, bufferless cable, coal and steam generation, diagnostics, batteries, branch protection and individually rechargeable Engineer equipment. Age I has no electrical storage. The existing devices establish Level I in Age II. Levels II–VII and all later sources remain proposed. Energy roles and electrical interoperability follow [confirmed decision EX-004](../DECISIONS.md). [Storage levels and ratings](energy-storage.md)

Power starts with visible motion and develops into systems that can serve different loads across a factory. Every source shows what it turns into power, every route has visible headroom, and machines explain when a supply falls short. The same early machines can run isolated, auxiliary, or emergency circuits in later ages.

## Energy forms

| Form | Player decisions | Generation, transfer, and storage | Machine behavior |
| --- | --- | --- | --- |
| Mechanical work | Choose where to use the Hand Crank and where to build an electrical line. | A Hand Crank delivers discrete work. An assembled Dynamo in Age II stores generated electricity. | The Mechanical Press consumes delivered work. The Dynamo converts work to electricity. A disconnected input pauses its consumer. |
| Electricity | Match cables and transfer headroom to a cluster of loads. | Start with the hand Dynamo and grow into coal and steam generation. Later storage buffers, breakers and transformers serve separate segments. NeoForge Energy provides an interoperability boundary. | Each powered job declares demand. Rated load receives stable power. A proposed controller can serve designated priority loads first and display brownouts. |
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

Phase A runs on Electrical supply. The Furnace Controller draws up to 24 FE/t plus separate heat fuel. The Power Lathe and Assembly Bench draw up to 48 FE/t each. A smaller delivery advances the same job more slowly. Local item handling is passive. The following larger generators and trunk are proposed. Test a shared 256 FE/t Industrial Trunk against 128–192 FE/t works demand and brief overlapping starts. One Works Generator can cover that representative load with fuel available. A Level II Battery Bank buffers a surge or a stoppage. A Level I branch can remain useful for controls and diagnostics. [Age III projects](../ages/03-mechanized.md)

| Age III supply | Provisional output | Reasons to build it | Service and balance |
| --- | ---: | --- | --- |
| Works Generator on Motor Fuel | 192 FE/t | A compact dispatchable plant for a factory, quarry or mixed load. Uses fuel shared with road transport. | Connect a typed fuel buffer and rated feeder. Count only consumed fuel and accepted FE. Keep a starter grid for initial pump and refinery work. |
| Works Generator on Industrial Gas | 256 FE/t | Refinery coproduct turns into substantial on-site supply. A later staged generator installation could share a controller and two capped feeders at up to 384 FE/t if ordinary factories demonstrate demand. | Route gas first into storage or direct compatible heat service, then generate on an explicit gas outlet. Do not require a large generator farm. A disconnected or full FE destination preserves unspent fuel. |
| Solar Array | 48–64 FE/t per small array in good daylight | Quiet, simple daytime electrical service for depots or underused worksites. | Use a coarse sky and daylight check with obvious reasons for shadow and night. A stationary bank makes the intermittent source useful. Off-world Solar Masts adapt the same principle to darkness and local sky conditions. |
| Wind Turbine | 64–128 FE/t under usable conditions | An elevated source that can run at night and complements day supply. | Validate tower clearance and space around the rotor by cached site checks. Use a readable wind band or forecast and a reserve. More rotors cannot all claim the same space. |
| Hydroelectric Turbine | 96–160 FE/t on a valid course | Steadier supply where terrain supports a bounded intake and discharge. | Teach a simple placement preview for a valid watercourse and drop. Cache the source and head class, explain a stalled outlet, and disallow powered recirculation as a source of net FE. |

The refinery and Works Generator form the first dispatchable industrial path. Add renewables as elective late Age III sources once industrial fabrication can supply their frames, conductors, bearings or control parts. Biomass stays useful as vanilla charcoal and as a fallback heat source. A bad renewable site should steer the player toward another layout or generator without blocking vehicle or factory recipes.

**Segmentation.** FE remains a common unit and energy contract. Use feeder sections rated for different throughput, separate from the storage level of the attached bank. A future transformer or feeder coupler transfers FE between defined segments with a declared cap and any explicit loss. A breaker controls one segment boundary and can be reset after demand or wiring is corrected. Use visible reasons for a refused port or an undersized run. Early Industrial Trunk work needs a metered branch and rated endpoints before it needs a full voltage model.

**Allocation.** Consumers request operating power only when they have work. Within a segment, issue bounded transfers fairly among available sources and equal-priority loads. A proposed grid controller may reserve explicit battery capacity for critical loads like lighting or air service. Demand spikes should be solvable with short buffers, staged jobs or an adequately rated line.

**Heat and fuel.** Track process heat, compatible fuel inventory and FE as separate balances. A steel Pumpjack feeds Crude Oil to the Petroleum Refinery. A charcoal-fired starter heater works with an Electrical control feed before any petroleum stock exists. Use Motor Fuel or Industrial Gas in supported generation and keep each road, flight and launch fuel grade distinct. A generator consumes only its declared fuels and exports FE. A later plant can move reusable heat and return coolant through rated service ports. Waste heat or coolant return gets a downstream use where it saves enough work to justify the connection. [Petroleum](fuel.md) · [Industry](industry.md)

**Aerospace service.** Reuse the Mechanized fuel interfaces, tank handling, logged batch orders and electrical controls to produce and load compatible higher-grade fictional propellant. Feed the launch site, checkout instruments and charging bays from a metered FE branch. The launch check reserves propellant, support FE and vehicle energy separately. A departure may fail inspection because any one of them is short. Earlier road fuel, a charged battery and steady shore power each have a different job. [Aerospace](aerospace.md)

**Atomic and fusion.** The Atomic Reactor uses game-only Token Cores and a visible cooling/status loop. The bay reduces output or idles when cooling is unavailable. The Fusion Reactor uses fictional Fusion Capsules. A startup buffer supplies its first cycle, and it can sustain a larger facility once stable. Conventional generation and buffers cover the first precision batches and startup. A meter can measure a useful job supplied by the reactor. Both power branches supply standard electrical power to the existing grid. [Atomic](../ages/05-atomic.md) · [Fusion](../ages/06-fusion.md)

**Off-world and exotic.** Carry a charged buffer or a validated source on the first trip. Reserve shore power for shelter, air refill and the return route before enabling ore processing. An off-world base can operate ordinary low-rate subnetworks within a Level VI habitat reserve. Later, a Stellar Collector feeds electricity into a Level VII Reserve Buffer. A Stellar Relay exports reserved electrical batches to a paired Grid Coupler. A Phase Gate route separately uses local electrical power and an exotic Field Cell pulse. Keep independent fallback reserves at both endpoints so an interruption pauses dispatch and can be diagnosed from either side. [Orbital and Planetary](../ages/07-orbital-and-planetary.md) · [Cosmic Engineering](../ages/08-cosmic-engineering.md)

## Generation and storage across the eight ages

| Age | Storage level | Supply and storage direction |
| --- | --- | --- |
| I · Workshop | None | Direct hand-driven work and mechanical fixtures. |
| II · Electrical | I · Implemented | Hand Dynamo, Coal Generator and modular steam drive. Local 32,000 FE banks and rechargeable 4,000 and 8,000 FE items buffer short jobs. |
| III · Mechanized and Applied Technology | II · Proposed | Petroleum generation and metered feeders support the factory. Solar, wind and hydro add elective alternatives, and Level II storage handles pauses and peaks. |
| IV · Aerospace | III · Proposed | Flight Batteries and Charge Bays support short sorties with dedicated return reserves. A separate line powers launch services and propellant handling. |
| V · Atomic | IV · Proposed | Sustained output comes from the in-game modular reactor. Dedicated reserves supply laboratory and site loads during service. |
| VI · Fusion | V · Proposed | A precharged reserve starts the high-output fictional Fusion Reactor. High-throughput local buffers support precision batches. |
| VII · Orbital and Planetary | VI · Proposed | Solar Masts use local sky and daylight. Expedition packs and habitat banks cover darkness and reserve critical utilities. |
| VIII · Cosmic Engineering | VII · Proposed | Stellar branches feed allocation-aware Reserve Buffers and audited export links. Exotic Field Cells remain a separate service medium. |

[Electrical storage levels](energy-storage.md) defines the ratings, device forms, fabrication and visual cues, and how larger facilities stay within the signed integer Forge Energy port contract.

## Interfaces, persistence, and tests

The logical server owns energy balances. A connection declares form, direction, compatibility and throughput. Query or simulate transfer first, then commit the accepted amount once. Clamp NeoForge Energy exchanges to the endpoint API range and expose them only on configured compatible electrical faces. Use checked wide arithmetic for a facility's aggregate while its physical ports keep bounded FE transactions. External FE can contribute at compatible ports. Workshop, vehicle and plant recipes resolve real requirements at the point of use.

On topology changes, rebuild the affected loaded segment and carry balances with their actual storage owners. Avoid transferring through unloaded boundary nodes. Unloaded stores keep their own persisted balances. No catch-up tick manufactures input energy while machines are unloaded. Show disconnected, paused, empty, overloaded, and nonfunctional states with the affected port or segment.

Verify direct work and simulated requests, input/output caps, equivalent meter totals through save and reload, reserve priority on brownout, incompatible wiring recovery, segment split and merge, and interruption of a high-tier reservation. Benchmark an ordinary works and a branch with charging, storage, refinery and expedition loads. Exercise weather, darkness, a blocked stream outlet and a shared gas branch. Keep older circuits useful with local connections and simple diagnostics. [Architecture](../ARCHITECTURE.md) · [Industry](industry.md)

## Modular Atomic Reactor service

Use the same controller interfaces for compact, heat-service and high-output configurations. The plant owns its fictional Token Core, service state and heat allocation. Keep reactor supervision and reserve checks local to the controller. A remote system can read status or request a safe pause through the approved action list. Compare actual heat delivered to a receiver and keep residue handling in the plant's local service buffer. [Reactor configurations](../catalog/industrial-products.md#power-and-thermal-service)
