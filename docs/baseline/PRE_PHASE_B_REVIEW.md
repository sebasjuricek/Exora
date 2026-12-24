# Before Mechanized B · Petroleum and Industrial Power

> **Historical engineering record.** The [six-build proposal](ages/03-mechanized.md#b--petroleum-and-industrial-power) replaces the B plant, bills, power budgets and next steps below. Retain the baseline measurements and shipped infrastructure findings. The four-cut calculation in [check_petroleum.py](../../tools/check_petroleum.py) models the former proposal only. See the [current test plan](ROADMAP.md#mechanized-b-delivery-plan).

**Recommendation** — prototype a survey and one hand-fed refinery next. Keep the first plant small enough to run beside a Phase A shop. Spend the early construction budget on motion, metering and independent product storage. Give the player a reason to build a distribution system when demand grows.

This review starts at [Phase A on main](https://github.com/sebasjuricek/Exora/commit/a3d08c1). It supersedes the provisional B calculations in the [pre-A review](PRE_AGE_III_REVIEW.md). No B content is registered. The following targets are proposals for Minecraft gameplay, subject to survival testing. [Confirmed decisions](DECISIONS.md) EX-003, EX-013–016 stand.

## Technical findings and changes

| Observation | Change in this preparation | Boundary to preserve |
| --- | --- | --- |
| Pipe media and destination rules depended on a steam flag. | [FluidPipeBlock](../../src/main/java/exora/energy/FluidPipeBlock.java) takes a fluid supplier and a rating. Its codec also reads legacy steam flags. Machines describe each face as input, output, overflow or disconnected for that exact medium. [Routes](../../src/main/java/exora/energy/FluidRoutes.java) join like fluids, account for each path's lowest remaining allowance and handle ordinary sinks before overflow. Steam vent behavior stays with Steam Works. | Water and steam keep their 100 mB/t nodes, four-tick dispatch cadence and registered IDs. External sided handlers decide actual acceptance. A pipe owns no liquid. The current plain-fluid contract rejects component-bearing variants. |
| Direct tank access, push and internal conversion can compete. | [MachineTank](../../src/main/java/exora/energy/MachineTank.java) supports a shared tick budget on rated tanks. Pushes reject reentrant stock changes. A local exchange verifies unique tanks and every signed delta before updating any balance, then publishes changes. The Boiler exercises this path. | Existing fixed tanks keep their old external behavior and saved amounts. The owner maps each recipe medium to the correct fixed tank. Never use a simulated pipe or a neighbor's tank as storage for an active job. |
| Grid detection, probe requests, saved readings and meter needles assumed Electrical was the ceiling. | [Conductors](../../src/main/java/exora/energy/LocalPowerGrid.java) supply their own rates and face rules. Meter limits follow the installed device and adjacent bottlenecks. A long accumulator protects the 20-tick reading. Dock intake and discharge can differ and the panel receives the selected rating. | Local 32, reinforced 128, switches and existing meter 128 FE/t. Fuses still enforce their settings. A Level I bank shares 64 across both directions and its trays. A dock allows 32 in or 16 out, subject to the actual item. No automatic upgrade. |
| Only the bank split wide values. A clamp overload also narrowed a gauge before multiplication. | [MenuFields](../../src/main/java/exora/core/MenuFields.java) splits signed ints for every machine menu. Large labels fit their controls. Recipe work, positive FE costs, snapshots and progress can reach 2,147,483,647. Scale and heat comparisons widen before multiplication. | Two words per value, sent on change. The authoritative server never takes quantities from the display. Use matching client and server builds. Keep individual FE ports inside the integer contract. |
| A Crusher could publish its first tray before the second and before clearing the job. | [BatchStock](../../src/main/java/exora/industry/BatchStock.java) checks components and available room by subtraction. Production rechecks counted inputs after requesting external power. Clear the paid job and settle both trays before notifying observers. | Hand press ownership, Electrical finish-on-hold and foundry pause-on-hold stay distinct. The next controller needs its own saved heat and product record. Avoid one base machine for unrelated work. |

### Next controller contract

Industry owns one versioned order. Reserve the exact input stacks and crude on the first paid work tick. Record the recipe ID, input identities and amounts, four products, total FE, paid FE, heat requirement, paid heat and phase. Compute eligibility independently for structure, redstone, ports, energy, heat and each output. One owner serves all menus and fittings. Expose extraction only for committed products. Refuse inlet fills into product space. Recheck all target capacities before final settlement and mark the job settled before sending neighbor notifications. One full branch pauses the whole order with its existing inputs.

Persist remaining stock in the controller, including its partly used generator fuel credit. Resume original terms across a recipe reload. An unknown medium, schema or removed profile must leave recoverable data unavailable for processing with a diagnostic. Avoid silently substituting water or the new recipe. Breaking a fitting pauses the owner. Dismantling it returns queued materials, reserved crude and stored products once, in typed recovery containers or a sealed recoverable controller inventory. Do not reimburse consumed heat or FE. Test survival breaking, simultaneous extraction, clogged ports, reload during final payment and restart before enabling automatic export.

## Construction and first fill

[Reproduce the calculations](../../tools/check_petroleum.py) with `python -B tools/check_petroleum.py`. These are construction envelopes for the **complete** named assemblies. Final recipes can split each envelope among components. The starting shop already has hand tools, an electrical component line, the three Phase A stations, old FE, a meter and wiring. Direct adjacency or one reusable canister avoids a remote pipeline on day one.

| Proposed assembly | Existing parts |
| --- | --- |
| Scanner | 1 empty Level I cell, 1 Basic Circuit, 2 Copper Wire, 1 glass |
| Pumpjack with head and crude buffer | 1 Steel Frame, 1 Linear Actuator, 1 Control Assembly, 1 Drivetrain Assembly, 2 iron plates |
| Refinery including heater, controller and tower | 2 frames, 1 Control Assembly, 1 Electric Motor, 4 Ceramic Insulators, 4 bricks, 4 iron plates |
| First fittings and reusable canister | 2 Steel Rods, 2 glass, 2 iron plates |
| Works Generator | 1 frame, 1 motor, 2 Wound Coils, 1 Basic Circuit, 2 iron plates |
| Materials Processor | 1 frame, 1 Basic Circuit, 1 motor, 2 iron plates |

The model expands the current recipes for these parts, uses electric pressing and wire drawing, pools leftovers within each row below and rounds up to whole crafts. Iron nuggets are additional. Coal includes both carbon and foundry heat. Count hammer **uses**, with 64 per fresh hammer. Exclude vanilla smelting, gathering, travel, hammer fabrication, station placement, scanner charging and any additional pipe, storage or trunk runs. The proposed final builds use ordinary crafting or placement with no extra FE.

| Starting project | Iron ingots + nuggets | Copper | Bricks | Coal | Redstone | Hammer uses | Manufacturing FE |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| A shop from Electrical, including first frame and actuator | 30 + 7 | 3 | 21 | 4 | 3 | 28 | 46,400 |
| B first four cuts, construction from existing A shop | 34 + 12 | 8 | 15 | 6 | 5 | 41 | 95,200 |
| B including generator and processor, cumulative from A | 50 + 20 | 10 | 17 | 8 | 7 | 57 | 129,120 |

A also takes 4 sticks, 2 paper, 2 string, 2 iron bars, a furnace and a crafting table. B takes 3 glass and 4 or 6 sticks respectively. The difference between A's 24,000 FE walkthrough and 46,400 FE here is earlier component fabrication. The full B line takes 13.45 Coal Generator burns or at least 269 seconds on one uninterrupted 24 FE/t supply. With all components run sequentially at station caps, budget 35,840/16 + 3,360/16 + 16,000/16 + 19,200/24 + (28,800 + 25,920)/48 = 5,390 work ticks. Check tray handling and furnace feeding in survival before increasing counts. If the 57 hammer actions dominate, trial an optional powered blank recipe after first steel. Keep manual blanks and the two-wire hand recipe.

### Start from cold

Charge the scanner at the old dock. Put one charcoal in the heater. Leave at least 1,000 mB of crude intake space and one batch free at every outlet. On an isolated reinforced branch fed by a full 32,000 FE Level I bank, set aside 8,000 FE. Pump first, stop, transfer locally and run controls second. No line booster, gas heat, polymer seal, aluminum casing, Level II device or vehicle is needed. A 24 FE/t generator can recharge between operations. Allow the proposed refinery to slow on a scarce supply by metering actual FE and preserving heat credit. The 300-tick rating assumes 48 FE/t.

| Site | Shared cap | Draw | Loaded pump ticks | Pump FE | First batch FE including controls | Above reserve after startup |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Low | 2 mB/t | 16 | 500 | 8,000 | 22,400 | 1,600 |
| Standard | 4 mB/t | 20 | 250 | 5,000 | 19,400 | 4,600 |
| Rich | 6 mB/t | 24 | 167 | 4,008 | 18,408 | 5,592 |

Last partial strokes at full tick price make these conservative single-pump costs. No FE on refused volume. Give each reservoir a fair rotating allocation across loaded requests. Never charge several pumps full price for the same stroke. Pool fractional costs per participating pump or time-slice whole strokes. The old high-cost suggestion of 12,000 + 19,200 FE would miss the protected budget by 7,200 FE.

## Petroleum operating budget

**Keep the four cuts.** A 1,000 mB batch gives 350 Motor Fuel, 250 Industrial Gas, 300 Petrochemical Feedstock and 100 Bitumen. Run controls for 300 loaded ticks at 48 FE/t (14,400 FE). One unit of process heat costs **one charcoal or 25 mB of gas**. At the first batch use charcoal. Recurring operation below reserves 25 mB for the next batch, so only 225 mB goes to generation. One charcoal could instead make 9,600 FE in the simple generator or as much as 51,200 gross FE through a fully utilized two-engine steam plant. Gas heat avoids continued charcoal handling at an opportunity cost of 12,800 FE per batch.

| Fuel assigned to one Works Generator | Output ceiling | At full output | FE/mB | FE from 1,000 mB | Per refinery batch |
| --- | ---: | ---: | ---: | ---: | ---: |
| Industrial Gas after heat | 256 FE/t | 1 mB per 2 ticks | 512 | 512,000 | 115,200 over 450 ticks |
| Motor Fuel | 192 FE/t | 1 mB per 2 ticks | 384 | 384,000 | 134,400 over 700 ticks |

Debit one mB into a saved conversion credit when supply is requested. Spend that credit on actual accepted FE and preserve the remainder through idle, disconnect and save. Debit fuel once. Enforce one selected grade while credit remains. A road tank takes Motor Fuel. Keep gas for stationary heat and generation. A single generator using both streams in sequence cannot sum their peak ratings.

### Sustained output

Allow 4 FE/t for a powered transfer stage during 300 ticks (1,200 FE), plus an optional full processor workload. Three 100 mB feedstock jobs at 16 FE/t for 40 ticks and one 100 mB Bitumen job at 16 FE/t for 20 ticks use 2,240 FE. These scenarios include all four jobs. Additional pumps, long lines, charge bays, vehicles and further manufacturing are loads on the remaining budget. Figures assume loaded operation at 20 ticks/s, clear outputs and enough storage to overlap stages.

Per batch, subtract pump FE + 14,400 + 1,200 + 2,240 from generation. For one gas generator, divide by the longest of pump time, 300 processing ticks and 450 generator ticks. For one generator alternating both streams, replace 450 by 1,150. Gas heat already reduced the usable gas quantity.

| Site | Total running cost per batch | Net FE from gas, all Motor Fuel retained | Gas-only net FE/t | Alternating both fuels, net FE/t |
| --- | ---: | ---: | ---: | ---: |
| Low | 25,840 | 89,360 | 178.72 | 194.57 |
| Standard | 22,840 | 92,360 | 205.24 | 197.18 |
| Rich | 21,848 | 93,352 | 207.45 | 198.05 |

**Design consequence.** Rich sites save startup time and favor materials production. Upgrading a site alone barely changes a gas-limited works. At a standard site one generator burning both fuels gets more energy per batch but less average power than gas alone. A material-first refinery can run every 300 ticks on standard or rich sites if downstream outlets keep up. At that speed it supplies 225 mB of usable gas every 300 ticks, exceeding one generator's consumption by 75 mB. Throttle, store or add a separately fed consumer. Avoid promising unlimited service from a single trunk.

| Example | Load and constraint | Result |
| --- | --- | --- |
| Starter | 24 FE/t coal, or 64 FE/t gross from one steam Dynamo. Feeding the boiler's 5 mB/t draw costs about 0.4 FE/t on average at 8 FE per 100 mB. | A single coal branch runs a furnace or half-speed lathe. Steam can run the 48 FE/t refinery alone. Retain the restart circuit. |
| First works | One furnace, lathe and bench draw 120 FE/t. A Wire Mill and Electronics Workbench add 32. | Five production stations at 152 FE/t fit every modeled gas site. Even overlapping the standard pump, refinery, transfer and processor draws 152 + 20 + 48 + 4 + 16 = 240 FE/t. A low site needs a buffer over the 50-tick gap between gas batches. |
| Expanded shop | Add a 24 FE/t Crusher and 16 FE/t press for seven stations at 192 FE/t. | Standard gas has 13.24 FE/t average margin. Peak overlap reaches 280 FE/t. Run the processor in the 150 ticks between refinery batches and align 150 pump ticks with that gap. Cover the other 100 overlapping pump ticks with 8 FE/t from a local bank. Limit the overlapping loads or discharge storage on the load side of the bottleneck. At a low site, the average deficit of 13.28 FE/t eventually empties storage. |
| Split works | Standard site, one dedicated gas set and one dedicated Motor Fuel set, separate trunk branches. One batch per 700 ticks uses both streams. | (115,200 + 134,400 − 22,840) / 700 = 323.94 FE/t net across both branches. Two 120 FE/t shops leave 83.94 on average. Preserve fuel for transport by throttling the second line. |

**Testable schedule.** Once primed with a batch of crude and a preceding batch of gas and materials, run one cycle every 580 ticks. Start pumping the next batch, refining the held crude, transferring and processing previous outputs together. Stop each independently when finished. The offline model ran 100 cycles at each grade with a continuous 152 FE/t load, drawing only previously produced gas, retaining fractional fuel credit and exporting any spare whole mB. Peak demand was 236, 240 and 244 FE/t. The remaining margin was 1,200, 4,200 and 5,192 FE per cycle respectively. This assumes outlets are emptied. For cold startup, pay for the first crude and refinery run on old FE, then prime the next crude buffer before attaching the full factory.

**Payback.** At full use, 129,120 / 92,360 = 1.40 standard gas batches, so two settled batches cover modeled manufacturing FE. At a useful 152 FE/t export the equivalent is about 42.5 loaded seconds after startup. Against one continuously available 64 FE/t steam drive at the same demand the incremental 88 FE/t takes about 73 seconds. This is an energy comparison. It excludes construction labor, the opportunity cost of stock, pipeline distance, distributor upgrades and unused output. Treat the short return as a playtest risk. If fuel becomes trivial, first test 384 FE/mB gas at unchanged output. On standard oil that gives (225 × 384 − 22,840) / 337.5 = 188.33 FE/t over multiple batches. Avoid increasing hand crafting.

### Flow and production constraints

- Give the pump a 2,000 mB crude buffer, the refinery a 2,000 mB inlet and each product a separate 4,000 mB tank. Fit 16,000 mB external tanks, a 1,000 mB refillable canister and initial 32 mB/t rated pipes. At four-tick dispatch an isolated line still delivers 8 mB/t, sufficient for rich crude. Use a distinct face per cut. A 4,000 mB motor outlet stalls before batch 12 unless emptied. Give the player a visible forecast and comparator before that point.
- An empty canister adopts one supported medium on first fill and releases the type when emptied. Cap a stack at one while filled. Accept a partial amount with exact remainder. Simulate first, then debit only committed stock. Reject grade changes while occupied. Any pressure or grade rule must be explicit on the item and port. Fixed pipes never retag themselves. No generic vent for petroleum.
- One 100 mB feedstock job makes two Polymer **or** two Synthetic Rubber. Test optional Polymer-insulated cable bundles and resistant controller housings. Give rubber a use in reusable pump seals for upgraded flow fittings and vibration mounts for quieter production. Preserve all earlier paper, string and steel recipes. Neither material is needed for its own processor.
- One Bitumen job plus two gravel makes four road blocks. Offer an explicit reversible, automatic alternative that packs 1,000 mB into one stackable sealed unit for storage. Unpack to exactly the original quantity in a compatible tank. No disposal by default. A full recovery output must stop the next batch. Service tooling should show the blocking product, amount missing and remaining held stock. Check actual storage time over a long unattended run.
- Keep the Fuel Service Port testable with canisters before a car exists. Refill from the designated outlet, display actual delivered volume and reject gas or an unsupported fitting. Later, a Finisher reserves Motor Fuel for independent flight and launch recipes. Count each unit once across service, refining and dispatch.

## Regional supply

Use [the regional contract](systems/resources.md#survey-and-throughput-targets) for the scanner, oil and Bauxite. A 256-block cell belongs to a 512-block square with a guaranteed oil candidate. The farthest horizontal coordinate difference to that candidate is 408, so even the diagonal is below 578. A 608-block search allows margin. This guarantee assumes a normal Overworld border and a viable point near the candidate. A query considers at most 6 × 6 cells, independent of chunk density.

The [offline experiment](../../tools/check_petroleum.py) sampled 256 positions on each of 16 synthetic layouts, including negative coordinates. The nearest planar distances rounded to 167 blocks at the median, 292 at the 95th percentile and 414 at maximum. The sample tests density and spacing. It does not simulate Minecraft terrain, world borders, water, claims or pathfinding. Start with this density. Test cost of moving the first canisters back to an established base before shortening range or increasing pipe limits. A standard player can move one batch by hand, construct a plant at the well or later invest in relay tanks.

## Progression and storage review

Keep EX-013 and the current [seven rating proposals](systems/energy-storage.md). A bank's capacity sets usable duration, its shared terminal budget sets simultaneous transfer, and its actual supply sets recharge time. A full Level II bank cannot send 256 FE/t through a 128 FE/t meter. A 192 FE/t discharge leaves at most 64 FE/t for simultaneous charging under its 256 FE/t **shared** budget. Put storage on a side branch, route ordinary load directly and measure net changes. Give each socket explicit form, direction and charge limits. Retain compatible slow charging where supported and reject the wrong physical fit before moving stock. A meter reading cannot assert a vehicle is safe for a route.

The proposed outage tests use one bank with 25% protected and constant load at 20 ticks/s. Later figures are sizing probes. They do not set future generator outputs or recipes.

| Age | Supply or service case | Usable FE / test draw | Time before reserve | Decision |
| --- | --- | ---: | ---: | --- |
| I | Manual forming | No FE | — | Retain independent fallback plates and shafts. |
| II · I | Isolated machinery | 24,000 / 48 | 25 s | First oil fits when staged. Keep coal or steam for a cold restart. |
| III · II | Five-station line | 192,000 / 152 | 63.2 s | A standard 64,000 FE road pack charges in 25 s at 128 FE/t. Stagger it against production. |
| IV · III | Pad service | 768,000 / 512 | 75 s | Reserve return energy separately. A 256,000 FE flight pack at 20 FE/t with 20% held gives 512 seconds. Flight and launch grades remain separate. |
| V · IV | Laboratory during service | 3,072,000 / 1,024 | 150 s | Keep instruments and containment on a dedicated branch. Prior industrial power must make the first Field Ceramic. |
| VI · V | Precision plant restart | 12,288,000 / 8,192 | 75 s | Accumulate startup charge on earlier supply. Require a repeatable restart without running the idle plant. |
| VII · VI | Shelter overnight | 49,152,000 / 4,096 | 600 s | Exactly 12,000 loaded ticks. Allow extra local supply for poor sky or extended darkness and shed fabrication first. |
| VIII · VII | Reserve during a receiver outage | 196,608,000 / 32,768 | 300 s | Keep both Nexus sites viable independently. Use checked long totals for groups, segmented integer FE ports and separate exotic pulses. |

**Reduce repeated work where it matters.** One raw iron or copper through the Crusher gives two smeltable pieces at 960 FE, plus two smelts at 800 FE each in the Electric Furnace. A loaded coal burn covers three such runs with 1,920 FE left. Retain raw smelting for the first supply. Mill wire in lots of six once the workshop is powered. The 64-use hammer covers the 57-use B bill but likely needs replacement after A. Supply an estimate of remaining hammer uses in the guide. A fresh 4,000 FE Engineer tool supports 200 powered actions at 20 FE each. At the 2,000 FE floor it supports 100. Servicing for a Contact Strip, iron plate and 640 FE preserves item identity and remaining charge. No upgraded tool, overhaul or armor is mandatory for surveying.

**Industrial payoff.** A connects physical stock. B adds three competing decisions about where to build, how to allocate gas and which side of a bottleneck to charge. In C a road hull takes rubber and Motor Fuel or a fitted pack. In D polymer cases and a hand-built first module enable digital storage. Store actual stacks once, then index them. Dispatch expeditions from a supplied dock using the same reserve identity. Do not make a car a prerequisite for a dock or require digital storage for a processor. The route to IV needs a manual Aluminum supply, polymers, a steel shop and a gradeable product. Verify with C, D and elective E absent. Keep Moon optics, Cinder materials, Field Coils, Nacre Alloy and Prism optics obtainable via scientific travel. Require viable local shelter and return supplies before remote production. No combat, collection completion, research score or Nexus status grants production permission.

## Verification and remaining work

- Clean Gradle build on Java 21, Minecraft 1.21.1 and NeoForge 21.1.268. All 73 required dedicated-server GameTests passed in each of eight combinations of GeckoLib, JEI and Patchouli. [Infrastructure checks](../../src/gameTest/java/exora/energy/InfrastructureTest.java) cover signed words, wide arithmetic, incompatible pipes, an unregistered tank configuration using vanilla lava, simulation, shared limits and blocked conversion. [Large work orders](../../src/gameTest/java/exora/industry/WideOrderTest.java) cover four recipe codecs and a removed-recipe snapshot finishing its last seven FE exactly once.
- The [default check](../../tools/check_progression.py) reached 89 recipes and 37 handoff items. It reports a prerequisite trace for cycles, excluded resources and missing producers. Four disposable recipe mutations requiring steel, rods, slag or a frame too early failed as intended. The design-only check rejects five additional invalid starting assumptions and exercises separate fluid, heat and power names. Its symbolic first-batch rules test proposed dependencies. An actual B implementation still needs data extraction, tags, quantities, station capabilities and byproduct settlement tests against its real serializers.
- Two local Minecraft clients connected to a loopback integrated server on a disposable copy of an earlier shop. The controller reopened with five completed heats. A temporary data pack set a frame to 120,000 FE. The fixture seeded 117,600 paid FE and both clients saw that amount and a 120,000 FE target. The panel rendered 98%. After the remaining 2,400 FE, both survival players tried to shift-click the same result. The server counted one frame and an empty tray. This exercise used test-only setup and direct power. The existing [Patchouli keybinding warning](DEPENDENCIES.md) persisted. Both art checks passed.
- A large-gauge assertion initially failed because a Java clamp overload returned an int before multiplication. The corrected test now checks values through the integer limit. Two old reservation tests failed during the first combined timing trial. The [load fixture](../../src/gameTest/java/exora/energy/RouteLoadTest.java) runs in a separate GameTest batch now. All final configurations passed. No test tolerance was relaxed. The local JAR contained 213 classes traceable to main sources and 533 parseable JSON entries.

### Routing measurements

Set `EXORA_PROFILE_ROUTES=1` for `./gradlew runGameTestServer -PwithoutGeckoLib`. Compare one root with four receivers on 4 × 4 and 16 × 8 loaded planes. Three warm-up windows, then the median of seven windows of 200 simulated offers on the server thread. Rebuild explicitly invalidates the cached fluid routes on every offer. The ordinary test also commits transfers against the same shared limits. Times are microseconds per simulation on one development machine, before and after routing changes.

| Loaded nodes | Electrical search | Cached water | Water with rebuild |
| --- | ---: | ---: | ---: |
| 16 | 7.15 → 4.16 | 1.94 → 1.62 | 5.59 → 5.33 |
| 128 | 44.66 → 24.25 | 2.47 → 2.25 | 26.89 → 29.12 |

The FE walk skips already discovered nodes before another loaded-state lookup. Keep the 256-conductor limit and avoid a second topology cache. Fluid rebuild at 128 was slightly slower with rated nodes. Retain the 128-pipe and 256-root bounds. These short JVM samples measure neither full tick time nor sustained topology churn. Repeat on a spread-out plant with many active inlets, saturation, chunk movement and third-party handlers before increasing limits or changing invalidation scope.

### Entry criteria for the next PR

1. Start with deterministic regional records, the scanner and a manual Bauxite sample. Test old terrain, negative coordinates, inaccessible sites and two claims on one reservoir before adding more profiles.
2. Prove one staged low-site fill on old power and charcoal, then interruption, actual save/restart, partial transfers, four blocked outputs, controller dismantling and incompatible grades. Verify that no registered B product is needed for this run.
3. Measure net gas export over repeated full cycles, including auxiliary loads, recovery and stored balances. Check the five-station line before larger trunks. Exercise real JEI and Patchouli B entries only once those recipes exist.
4. Before locking balance, time fresh survival acquisition and a long two-player dedicated run with chunk turnover. Repeat with a retained Electrical F world, old and new terrain, a constrained world border and a pack override. No full survival playthrough, real reservoir, petroleum operation, long dedicated multiplayer soak or terrain survey was performed in this preparation.
