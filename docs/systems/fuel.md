# Fuel processing and service

**Status: Proposed from Age III.** The existing Electrical Coal Generator and Steam Boiler still use their implemented coal or charcoal recipes. The water and steam lines, FE cables, and electrical storage are separate systems.

## Supply chain

| Stage | Input and equipment | Output and consumers |
| --- | --- | --- |
| Age III · Feedstock and base | Accessible charcoal, plant stock and process water. A powered Fuel Processor uses a heat band, visible input buffer and a physical byproduct slot. Optional fictional Bitumen deposits can expand production after the renewable bootstrap. | Fuel Base for grading and Process Residue for approved recovery. Reuse only through an explicit recipe whose outputs and accepted inputs are visible. |
| Age III · Road service | A processor grade job reserves Fuel Base, a filter, FE, and output tank space. A Fuel Service Port transfers Motor Fuel into a compatible vehicle tank or reusable Motor Cartridge. | Motor Fuel for fitted road and yard engines and the optional fuel-fed Works Generator. Traction packs at a Charge Bay remain an alternative. |
| Age IV · Air service | An upgraded grading unit draws from the same bulk Base tank. Add controlled processing, compatible fittings and separately rated storage. | Flight Fuel and reusable Flight Cartridges for suitable craft. Electric survey aircraft can use Level III Flight Batteries. |
| Age IV · Launch service | The same graded plant adds a dedicated Propellant line. An authorized Service Port meters it into reusable Launch Charge casings and commits reservation to a route leg. | Launch Propellant for the Survey Rocket. Pad handling and vehicle controls require separate FE. Allocate outbound and return consumables separately. |
| Ages V–VIII · Expansion | Add bulk tanks, quality checks, licensed route permits where a server requires them, and rated distribution and service interfaces. Higher plant power pays for throughput and longer service. | Field recovery, regional reserves, depots, specialized carriers and longer expedition legs. Future fictional reactor, phase, and scenario media use their own ports and profiles. |

An initial balance sketch uses 1,600 FE and set amounts of ordinary inputs for 1,000 mB Fuel Base, then about 1,000 mB of Base per 800 mB Motor Fuel, 600 mB Flight Fuel, or 400 mB Launch Propellant. The aircraft grade and propellant jobs require more FE and time than road grading. These are game recipes to test. They describe no real fuel or chemical process.

## Budgets players can read

- **Factory:** show reserved inputs, batch FE/heat readiness, actual flow, output capacity and a separate blocked residue reason. A higher-rated pipe only helps if the processor and destination accept that rate.
- **Road route:** show draw or fuel burn under current terrain, cargo and drivetrain state, estimated loaded distance, and a return allocation. A starter electric route should fit a 64,000 FE Level II pack and a 128 FE/t Charge Bay with margin. Benchmark a 48–64 FE/t light-duty load on one standard pack, roughly 50–67 loaded seconds before reserve. A sustained heavier load needs a rated multi-pack drivetrain or a cartridge engine. A full charge at 128 FE/t needs 25 seconds if the source and receiver sustain the rate. Measure actual driving distance before tuning range or grade yield.
- **First launch:** prototype a 1,000 mB Launch Charge and an independently staged charge for return. As an initial pad-sizing case, budget 64,000 FE for route preparation, plus a separately charged Level III pack for controls, cabin and contingency. Size each leg from route, declared payload and reserve. A short electric flight, a fueled aircraft, and a rocket each have a distinct useful budget. A rocket cannot depart on a full battery alone.
- **Later supply:** reserve both a receiving bay and usable return stock before sending fuel by bulk ground, air or orbital freight. Favor infrastructure and planning upgrades over a new grade for every age.

## Ports, saves and extensions

Give water, Fuel Base, each grade and any waste their own unmistakable names and markings. Type checks belong to the server and apply to pipes, hatches, portable containers, cargo bays, recipes and player actions. No silent grade substitution, automatic mixing, or conversion between FE, fluid, or thermal storage. Match the physical mode and quota of each port.

Keep source ownership until a valid receiving reservation and transfer commit. Track exact amounts on reload and release an expired reservation once. A detached or unloaded pipe cannot move stock. Preserve partially filled containers, settled process output, and fuel removed from a parked vehicle as appropriate. Use the same rules at a Charge Bay but track FE in its own ledger. Show condition, safety margin, missing facility and blocked output as separate reasons.

The mission layer consumes virtual route reserves from a supplied craft and reconciles arrival, interruption and recovery. Optional payloads and Atomic scenario effects use a separate fictional item system. A vehicle's fuel affects movement and service; the range controls its effects independently. [Energy storage](energy-storage.md) · [Logistics](logistics.md) · [Aerospace systems](aerospace.md) · [Combat systems](combat.md)
