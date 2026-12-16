# Petroleum, fuel and service

**[B1](../FIRST_OIL.md) includes raw distillation with charcoal and Field Oil generation.** [B2](../GATHERING_LINES.md) includes all five Grease Mill jobs. [B3](../GAS_HOUSE.md) adds separation, dressing, the settled still order, gas heat, small blends and both molds. [B4](../TOWER_YARD.md) adds the three-cut tower, both Naphtha blends, liner molding, depot cans and Motor Generator. [B5](../CONVERSION_WORKS.md) adds all three converter orders and the Station blend. [B6](../POWER_DISTRICT.md) puts Carbon Inserts into the rotor and supplies both feeders from the same Industrial Gas inlet. Later orders remain proposed. Electrical Coal Generators and Steam Boilers keep their implemented fuels, operating rates and recipes. Petroleum uses invented Minecraft products and equipment with separate fuel, heat and FE accounting. [Industrial reserves](resources.md) · [Energy](energy.md)

## From a reservoir to useful stock

[Six builds](../ages/03-mechanized.md#six-builds-in-survival) · [Catalog and ports](../catalog/petroleum.md) · [Power budgets](energy.md#petroleum-power-budgets) · [Delivery](logistics.md#petroleum-corridors)

The player handles a succession of visible splits. Each order has a fixed result. Choose what to do with a cut by connecting a different consumer or selecting a different order before it starts. No temperatures, pressure settings, fractional chemistry, decay timers or waste disposal. Gas exists only downstream of oil. These are **fictional, provisional game balances**. mB is a stock unit shared by liquids and gases. Totals are intentional accounting identities, independent of real density or fuel properties.

### First oil and gas recovery

~~~text
B1 Pumpjack ──1,000 Crude Oil──► Field Still + heat
                                  ├─400 Field Oil ──► Field Engine
                                  └─600 Still Bottoms ──► Grease Mill (B2)
                                                           ├─ Bearing Grease
                                                           └─ Bitumen ──► roads / packs

B3 reroute one pump batch
1,000 Crude Oil ──► Separator ─┬─800 Settled Oil ─► old Field Still + heat
                               │                      ├─400 Field Oil ──┐ use 50
                               │                      └─400 Bottoms     │
                               └─200 Wet Gas ─► Gas Dresser             │
                                                  ├─150 Industrial Gas │
                                                  │   └─► heat / FE    │
                                                  └─ 50 Condensate ────┴─► Blend Drum
                                                                            └─100 Feedstock
                                                                                 └─► molding
~~~

Here and below **Bottoms** means Still Bottoms and **Feedstock** means Petrochemical Feedstock. Wet Gas cannot run engines. The dresser makes a dry stationary fuel and the first small liquid input for polymers. Settled Oil can wait in storage while the gas house runs. The old shop assembles bearings for the new machines. Only the oil line supplies the new grease.

### Tower and conversion

~~~text
B4 keep Separator and Gas Dresser above
800 Settled Oil + heat ─► Fractionating Tower
                           A 250 Naphtha ───┬─ with 50 Field Oil ─► 300 Motor Fuel OR 300 Feedstock
                           B 350 Field Oil ─┘  remaining 300 goes to local engines or other orders
                           D 200 Bottoms ─────► grease / paving OR converter below
     50 Condensate from dresser ──────────────► small blend OR converter below

B5 pair D + Condensate ─► Residue Converter (choose ONE)
                           ├─ 250 Naphtha ─► second bulk blend
                           ├─ 250 Industrial Gas ─► add to dresser gas
                           └─ 200 Industrial Gas + one Carbon Insert ─► turbine parts

B5 bulk power order instead of the first bulk blend
     250 Naphtha + 350 Field Oil ─► 600 Station Oil ─► Station Diesel
B6   dresser gas + converter gas ─► reserve heat first ─► turbine / Gas Engine
~~~

### Order sheet

One operation per row or stated alternative. Amounts in mB unless counted as items. Time in loaded ticks at full FE/t. FE is the exact job cost. Lower delivery advances by actual paid FE. Split and mix jobs need all inputs and room in every output. Order numbers here are guide references. Give data stable descriptive IDs independent of sort order.

| Build and station | Inputs | Committed result | FE/t × ticks | FE |
| --- | --- | --- | ---: | ---: |
| B1 Field Still, raw | 1,000 Crude Oil + heat | 400 Field Oil + 600 Bottoms | 24 × 240 | 5,760 |
| B2 Grease Mill, bearings | 200 Bottoms | 2 Bearing Grease + 100 Bitumen | 16 × 40 | 640 |
| B2 Grease Mill, paving | 100 Bottoms | 100 Bitumen | 16 × 20 | 320 |
| B2 Grease Mill, road | 100 Bitumen + 2 gravel | 4 Asphalt | 16 × 20 | 320 |
| B2 Grease Mill, pack or unpack | 1,000 Bitumen or 1 Bitumen Bale | 1 Bale or 1,000 Bitumen respectively | 16 × 20 | 320 |
| B3 Separator | 1,000 Crude Oil | 800 Settled Oil + 200 Wet Gas | 32 × 80 | 2,560 |
| B3 Gas Dresser | 200 Wet Gas | 150 Industrial Gas + 50 Condensate | 24 × 60 | 1,440 |
| B3 Field Still, settled | 800 Settled Oil + heat | 400 Field Oil + 400 Bottoms | 24 × 200 | 4,800 |
| B3 Blend Drum, small | 50 Condensate + 50 Field Oil | 100 Feedstock | 32 × 40 | 1,280 |
| B3 Materials Processor, rigid or resilient | 100 Feedstock | 2 Polymer **or** 2 Synthetic Rubber | 16 × 40 | 640 |
| B4 Fractionating Tower | 800 Settled Oil + heat | 250 Naphtha + 350 Field Oil + 200 Bottoms | 64 × 100 | 6,400 |
| B4 Blend Drum, road or materials | 250 Naphtha + 50 Field Oil | 300 Motor Fuel **or** 300 Feedstock | 32 × 80 | 2,560 |
| B4 Materials Processor, liner | 250 Naphtha + 2 Polymer | 2 Conversion Liners | 16 × 80 | 1,280 |
| B5 Residue Converter, return or gas | 200 Bottoms + 50 Condensate | 250 Naphtha **or** 250 Industrial Gas | 48 × 100 | 4,800 |
| B5 Residue Converter, carbon | 200 Bottoms + 50 Condensate | 200 Industrial Gas + 1 Carbon Insert | 48 × 100 | 4,800 |
| B5 Blend Drum with bulk head | 250 Naphtha + 350 Field Oil | 600 Station Oil | 32 × 80 | 2,560 |

**Heat** spends exactly one charcoal or 25 mB Industrial Gas per heated order. Select charcoal, gas or gas first with charcoal fallback. Default charcoal for first use. Latch and spend one source at first payment. No gas from that controller's uncommitted work, free heater by adjacency or FE rebate. Gas first checks local stock only. A B3 dresser can actually finish before the still. Divert 25 from its 150 before enabling generation. Old Coal Generators and Boilers retain their own rules.

A pair of grease items embodies 100 mB, a Carbon Insert 50, a molded pair 100, a liner pair the added 250 plus its Polymer, and four road blocks 100 plus gravel. These are irreversible sinks. The stackable Bale (16 per stack) is the sole reversible solid oil store. Packing adds no fluid. A dedicated mill in pack mode saves a player from unloading the road line. To unpack, clear the fluid output and select the reverse order. Never unpack a partial unit. Leave the can as the answer to a small remainder. No potential chain back from items or FE to crude.

### Four useful settings for the same yard

Each row starts with one fresh 1,000 mB. Figures assume gas heat once, with primed stock, and no generator draw yet. Columns show **remaining** stock after intermediates are spent. All rows sum to 975 plus the 25 heat debit. The player can sketch the plan by following the arrows. These are layouts, with independent orders and local stops. There is no factory-wide transaction.

| Job | Drum and converter choices | Gas | Motor Fuel | Field Oil | Feedstock | Bottoms | Station Oil |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| First seals, B3 | Settled still and small blend | 125 | 0 | 350 | 100 | 400 | 0 |
| Builder, B4 | Tower, materials and small blend | 125 | 0 | 250 | 400 | 200 | 0 |
| Depot, B5 | Return, two road blends | 125 | 600 | 250 | 0 | 0 | 0 |
| Base load, B5–6 | Gas conversion and bulk head | 375 | 0 | 0 | 0 | 0 | 600 |

The builder gets eight molded parts if all feed goes to molding. For a mixed delivery replace its materials order with road and retain the small blend. For a rotor run substitute carbon for gas conversion, losing 50 gas. Two road orders take 160 drum ticks. Use two drums if provisioning more often than that. Field Oil and Motor Fuel cannot stand in for Station Oil. The station trades portable stock and the output of a whole drum for simple sustained operation.

**Handling a full branch.** Give the tower fixed local tanks. At 4,000 mB each without drains, B holds eleven lots of Field Oil (3,850). The next order needs another 200 mB of space there. Report this even if A has room. A single connection to the road drum removes only 50 per order. Feed the engine, open an alternate takeoff to a receiving tank or dedicate another branch to power. A running order never changes outputs because a downstream tank filled. A completed upstream batch can sit locally. Limit new starts when the local outlet cannot hold one whole next lot. Closing the asphalt line need never void a product.

**A dependable power layout.** Dedicate a bulk drum and a gas converter. Keep both after the split, with one tank per output. Use a Priority Valve set to reserve the heater supply before gas dispatch. One tank serves the Station Diesel, another the turbine. For automatic sharing, connect the [Load Governor](energy.md#petroleum-power-budgets) to both sets and use one common output for production and utilities. Otherwise match long-run draws to production or allow a full store to pause its producer. For variable demand keep engines on separate loads with bank headroom. When one load is permanently absent, use the return route and store service stock, or stop. No disposal valve, automatic deletion, gas vent or infinite sink. For unattended mixed use, put a second drum on a priority branch with bounded inputs. When its Motor Fuel outlet backs up, it can still hold some feed. Prime both sides or isolate and drain that branch when changing allocations. A selector does not promise exact ratios across machines.

**Service.** The Fuel Service Port accepts Motor Fuel at the rear. Insert an empty or matching can, select a measured amount or Fill, and take the same container with its actual new balance. Stop at destination capacity. Later C adds one parked hull claim and its own approved nozzle. Reject gas, Field Oil, Station Oil, an electric socket or a second claimant before spending. IV attaches a Fuel Finisher to a Motor Fuel line for the two separate higher grades. Keep Feedstock accessible independently for Resin Binder. An early car, digital module, graded cartridge or new world deposit is never required by any order above.

## Flight, launch and later routes

| Application | Input and service | Operating requirement |
| --- | --- | --- |
| Age III road and yard | Motor Fuel goes into a compatible tank or Service Can. A vehicle-specific cartridge can follow in C. Electric drivetrains use rated Level II packs. | Tune a light road vehicle for roughly 4–8 loaded minutes per routine fill, with a visible reserve warning. Compare cargo weight, terrain and vehicle class. A small battery, a full fuel tank and a high-power drivetrain are three distinct specs. |
| Age IV aviation | Add a **Fuel Finisher** to the refinery to grade a compatible stock stream into **Flight Fuel**. Use the same typed distribution and a flight-rated nozzle or cartridge interface. | Fuel aircraft at a service point of appropriate size. Aircraft power instruments and auxiliaries separately where the design uses a battery. An electric Survey Plane relies on its own Level III Flight Battery and has a distinct flight envelope. |
| Age IV launch | A dedicated Finisher recipe produces **Launch Propellant**. Reserve it in typed tanks or reusable Launch Charge casings. | A rocket checks propellant for the actual outbound and return legs and requires separately supplied pad operations, vehicle FE and emergency reserve. A motor or flight fuel fill cannot substitute. [Aerospace](aerospace.md) |
| Later sites | Reuse rated service ports, conduits, tanks, batch reservations and logistics. New route fuels or fictional media appear only where a specific engine or environment needs them. | A pad or field carrier can deliver compatible stock. Remote sites retain fallback inventory and may reserve receiving space ahead of a shipment. |

Choose the aviation and launch grades from simple, game-defined refinery recipe IDs and distinct output profiles. There is no separate fuel finishing multiblock or new fluid network for each grade. Launch tuning should measure payload class and useful route length before fixing a recipe cost. Compare propellant availability, preparation FE and the vehicle's usable reserve independently rather than requiring a long generic charge wait. [Storage tuning](energy-storage.md)

## Interfaces, handling and recovery

- **Facility:** Pumpjack beams cycle as oil moves, the tower and still use distinct input, heater and output geometry, and the panel gives actual throughput. Show blocked gas, full feedstock, missing heat, insufficient FE and a disconnected pipe as separate statuses.
- **Service:** a placed pipe has a fixed medium and an empty supported canister adopts the first accepted contents. Show the medium by stable label and socket marking as well as color. Keep water and steam fittings distinct from petroleum. Prevent incompatible grades from silently mixing and use typed filters and valves to partition a branch.
- **Ownership:** the controller holds FE, heat, reserved inputs and output headroom independently. Commit each batch once. A partial transfer leaves exact stock with the correct tank, vehicle or canister. One dock or network order holds a claim against stock and succeeds only after a valid receiving space exists. Ordinary extraction and production pause when unloaded; generic pipe routes never move stock through unloaded chunks.
- **Overflow:** offer small reusable product containers and enough visible space for the first run. A player can enable a supported byproduct outlet where the recipe explicitly allows it. Future bulk handling should save trips and prevent unexpected stalls. It should not require queues, fuel permits or transport administration to refill an ordinary car.

Verify first oil without any petroleum input, two users sharing a site, wrong grade and nozzle, a blocked output during a batch, distinct gas assignments to heat versus FE, refuel interruption and reloading a partly full vehicle. Prove a flight and one complete initial mission with usable reserves before adjusting yield. [Industry](industry.md) · [Logistics](logistics.md)
