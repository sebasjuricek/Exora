# Petroleum and industrial power

[III-C stages and GameTests](PROGRESSION.md#iii-c--petroleum-and-industrial-power) · [Bills](#fabrication-stock) · [Plans](#fixed-plans) · [Orders](#order-sheet) · [Flow](#local-service) · [Power](#petroleum-power-budgets) · [Recovery](ARCHITECTURE.md#save-support)

## Commissioning

| Project | First useful result | Check before expanding |
| --- | --- | --- |
| [C1 · First Oil](#c1--first-oil) | Field Oil and Still Bottoms | Cold start by hand on a Level I bank |
| [C2 · Gathering Lines](#c2--gathering-lines) | Bearings, road stock and longer runs | Isolate a branch and account for trapped stock |
| [C3 · Gas House](#c3--gas-house) | Gas, feedstock, polymer and rubber | Keep heat available before exporting generator fuel |
| [C4 · Tower Yard](#c4--tower-yard) | Motor Fuel, liner stock, industrial feeders and Level II | Clear every outlet and verify the independent flight supply |
| [C5 · Conversion Works](#c5--conversion-works) | Carbon Inserts and paired Station Diesel dispatch | Make liners before the first converter |
| [C6 · Power District](#c6--power-district) | Turbine, independent feeders and automatic standby | Check demand, cold restart and recovery with one feeder isolated |

Manufacture the kit in the [steel shop](MECHANIZED.md#machine-orders). Distinguish the fabrication cost from the FE to run a batch. For a portable start, carry two full 8,000 FE packs and an empty bank. Drain packs at the site, with reserve off. The low-flow batch costs 13,760 FE, leaving 2,240 before other loads. Charge the scanner separately. Mining a bank loses its stationary reserve.

## C1 — First Oil

Start from a steel shop with earlier power and a [surveyed oil column](ELECTRICAL.md#field-surveying). The Pumpjack, charcoal-fired Field Still and a Service Can work without pipes, bearings, factory fittings or robots.

![The field line in the development client](images/first-oil.png)

### Walk the line without add-ons

1. For oil, bring two crafts of Works Sections, one Heater Box, a Service Can and both controllers. The [first shopping list](#the-first-shopping-list) costs 104,160 FE in manufacturing at default rates. Use a separate charged bank for operation. Bring cable and one charcoal.
2. Build from the front with all notches facing you. **Pumpjack** needs a five-wide row with the controller in the middle, three upright sections above the ends and center, then five sections across the top. Support the ground cell on your right within 24 horizontal blocks of the pinned oil coordinates in the same 256-block cell. A platform over water works. Feed FE below the controller. Oil exits the outer left face.
3. Open the controller empty-handed. Check **Ports** to find missing or misaligned parts. Use One can and set the tray to Fill A. Leave an empty can in the tray. The goal counts oil lifted even while the tank drains. Again starts the next can. Fill stops on a full buffer. Repeat runs whenever room returns.
4. **Field Still** has two rows of three. Place section, controller, heater in front and three sections behind. Fit six more across the top. Use Deposit for the crude can. Insert charcoal in Heat or feed the heater from the front. Feed the controller from below. The raw order takes 5,760 FE at up to 24 FE/t. The heater spends one charcoal at the first payment. Rear A on the operator's left gets 400 mB of Field Oil. Rear B gets 600 mB of Still Bottoms.
5. Use Fill A, carry the product to the **Field Engine** and select Deposit. Or connect a Field Oil line to the engine's left. Run Reinforced Cable below the engine to supply up to 80 FE/t. The first 400 mB supplies 32,000 FE by default. Stop mode pauses on a signal. Call mode waits for one.
6. Use Fill B and keep the residue in a **Storage Tank**. Select the grade while empty. Feed the back and collect at the front. Passive permits extraction. Send also pushes. Hold isolates the tank. A stonecutter turns each blank into a fixed line for one grade or returns a loose pipe to a blank. A line carries up to 32 mB per tick across all branches. An automatic sender offers once every four ticks. Keep the run loaded and within 128 pipes.

![The Field Still during a paid heat](images/field-panel.png)

Direct can use on a marked face moves one increment only. Leave a partly full can in the tray for repeated transfers. A grade clears on empty. Hold before using Drain on an inlet. Hold and Return on a running still move its reserved crude to Recover. Collect it before starting another job. A second operator can use trays. The placer and server operators control the machine and can dismantle it. Redstone and the panel hold are independent.

[Pumpjack assembly view](images/field-ports.png) · [Field Still in JEI](images/field-jei.png)

### First Oil pack rules

* `data/exora/exora_profiles/overworld.json` controls discovery switches, revision, grade percentages and Field Oil value. The two percentages must sum to at most 100. Standard takes the balance. Set a new revision when tuning. Saved sites keep their original grade and position. The fuel price applies to subsequent mB. Stored FE credit survives a price change.
* Placement version 1 hashes the seed, Java string hash of the dimension and family, signed square coordinates and independent roll salts with the SplitMix64 finalizer. Floor shifts define cells and squares. A scan tests at most 36 cells without querying terrain. A narrow border with no ordinary candidate gets a shared center point on first survey. A pocket can have several physical head positions under the same limit. The server saves anchors and controller identities per dimension. A loaded head must request and accept a fresh synchronous grant on each tick. No stock or banked work lives in the site.
* The raw order is `data/exora/recipe/raw_field_oil.json`. Override this ID. Its five positive integer fields name the exact input and two outputs, total FE and per-tick cap. The two cuts must equal the input, which fits 2,000 mB. The rate cannot exceed 24. The station and three ports are fixed. The initial heat uses one charcoal. Gas heat becomes available at C3. Removing the recipe stops new heats. A paid job retains its original amounts, rate, heat receipt and cost through reloads. Controller fabrication uses ordinary Mechanized Assembly recipes.
* Fluid and FE transfers share per-tick limits with direct service. A still reserves feed privately and settles its products together. The Field Engine spends whole mB for accepted demand, retaining the remainder as credit. Breaking a section leaves the controller in place. Occupied controllers drop a single sealed block on normal removal. Placing it issues a new identity and requires review before automation resumes. Grade IDs must match the saved medium. An unknown grade suspends the unit and preserves the record. An unfinished heat returns its feed to recovery, with no refund of heat or paid FE. See [save notes](ARCHITECTURE.md#save-support).
* [Geometry, textures and mechanism masters](ART_AND_UX.md#petroleum-masters) use the original foundry finishes. One native renderer solves the four-bar linkage and drives the vertical rod from the accepted stroke. The same path runs with or without GeckoLib. Set Screen Effects to zero for fixed mechanism poses. The gauge, status, port marks and coordinates remain available.

## C2 — Gathering Lines

The mill starts with the 600 mB of Still Bottoms left by [First oil](#c1--first-oil). The first can pays for six tins of Bearing Grease and leaves enough Bitumen for twelve blocks of road. Build a pipeline to a second yard, isolate a branch and keep a reserve at the far end.

![Transfer Station, Stop Valve and Flow Meter operating alongside the first oil works](images/gathering-lines.png)

### Make the first pair without add-ons

1. At the Assembly Bench combine a Steel Frame, Electric Motor, two Iron Pressed Plates and a Basic Circuit for **2,880 FE**. Place the Grease Mill over an FE connection. Stand at the roller ends. Left and right below are yours when looking at this face.
2. Select **Bearings**, **Repeat** and **Deposit**. Put a can of Still Bottoms in the orange slot. Alternatively pipe Bottoms into the left side. The top accepts item feed. Clear the chute at lower left by hand or extract from the right side. Bitumen goes to A at the back. Use **Fill A** to collect it in the emptied can.
3. Run three lots. Take two grease, two Steel Rods and one Formed Case to the Assembly Bench for **two Journal Bearings at 1,920 FE**. The bearings stay installed. There is no recurring grease bill.
4. Stop after the current order. Select **Road** with the inlet empty, deposit the Bitumen and put six gravel in the upper right slot. Switch back to Repeat. Lay the twelve Asphalt blocks along the service aisle. For longer trips use Pack and Unpack instead. Sixteen bales carry a full Storage Tank.

![Grease Mill with twin rolls, left Bottoms line and right chute](images/grease-mill.png)

| Order | Feed | Chute | Rear A | Default cost at 16 FE/t |
| --- | --- | --- | --- | --- |
| Bearings | 200 mB Bottoms | 2 Bearing Grease | 100 mB Bitumen | 640 FE in 40 ticks |
| Paving | 100 mB Bottoms | — | 100 mB Bitumen | 320 FE in 20 ticks |
| Road | 100 mB Bitumen and 2 gravel | 4 Asphalt | — | 320 FE in 20 ticks |
| Pack | 1,000 mB Bitumen | 1 Bitumen Bale | — | 320 FE in 20 ticks |
| Unpack | 1 Bitumen Bale | — | 1,000 mB Bitumen | 320 FE in 20 ticks |

The inlet holds 2,000 mB and A holds 4,000 mB. Both outputs need room for the selected lot. Open **Ports** for quantities and connections. JEI opens from the progress bar when installed. Patchouli adds *Grease and paving*, *Span a valley* and *Valves and crossings* to the Mechanized chapter.

![Bearing order in progress with fourteen tins already collected in the chute](images/grease-mill-panel.png)

### Span a valley

Make sixteen Line Pipe blanks from two Iron Pressed Plates flanking a Steel Rod. Mark each at a stonecutter for Crude Oil, Field Oil, Still Bottoms or Bitumen. The cutter can strip a detached length back to a blank. The cream band and four paving tiles mark Bitumen. See [fitting bills](#field-pipe-and-station-fittings).

- **Free transfer.** Eleven batches supply 176 lengths. Run 96 to the back of a Storage Tank. Set it to **Send**. Run the other 80 from the front to a receiver. Keep the runs physically separate. Count every connected pipe including rises and tees. The limit is 128 per span. A fitting or tank ends a span. A standard well at 4 mB/t takes 200 seconds to fill an empty 16,000 mB tank with no drain.
- **Paid pull.** Assemble one Journal Bearing, Electric Motor, Basic Circuit and two Iron Pressed Plates for 2,880 FE. Switch the tank to **Passive** and attach the Transfer Station directly to its outlet. The station faces downstream, takes FE underneath and also accepts pushes at the back. It cannot draw through dry pipe. Choose continuous, 1,000 or 4,000 mB. Use **Again** when a parcel finishes.
- **Cost.** Each mB lifted from intake to delivery costs 1 FE. At most 16 mB move per tick between the two 2,000 mB tanks. Each tank allows 64 mB of external access per tick. A full delivery tank stops lift. Paid stock can keep leaving through a hold or after restart. Lift counts the current run. Out counts actual discharge since selecting this grade. In the panel below, 4,576 lifted minus 2,592 delivered leaves 1,984 mB ready.
- **Rate.** One native sender offers once in four ticks. Each Line Pipe allows 32 mB per tick shared across paths, so the single-sender ceiling through pipe is 8 mB/t. A larger buffer buys time. Separate runs can relieve a shared bottleneck.

![Transfer Station showing the intake, delivery balance and lift ledger](images/transfer-station-panel.png)

### Isolate and diagnose

Face the orange arrow downstream. Choose **Grade** while empty. Each inline chamber holds 250 mB, shares 128 mB/t of combined external access and offers at most 64 mB per push. A fill never forwards fluid recursively.

| Device | Field check |
| --- | --- |
| Stop Valve | Empty-hand use closes both ports. Redstone forces closure. Sneak-use opens settings. Hold and Drain recovers trapped stock into a can. |
| Check Valve | Only the rear admits fluid. The front permits collection. |
| Priority Valve | Feed the rear. Left receives first by default. Swap hands in the panel. The second outlet can use only surplus above 0, 25 or 100 mB. Close the primary receiver to test this. |
| Line Crossing | Rear to front and right to left have independent chambers, grades and budgets. Select the axis before changing grade or servicing a chamber. |
| Tank Switch | Place against a Storage Tank facing away. Call low emits 15 at the front at or below 4,000 mB and clears at or above 12,000. It remembers its state in between. Call high inverts the output. A missing tank gives no signal. |
| Flow Meter | Read actual discharge over the last 20 and 200 completed ticks. Check the downstream pipe count and X, Y, Z offset to the first boundary. With no intervening pipe the next fitting is one block away. |

![Flow Meter discharging eight mB per tick into the adjacent fitting](images/flow-meter-panel.png)

If flow stops, inspect the first meter with stock. Open the next valve, check the grade and inlet direction, or make room at the receiver. Split long runs before node 129. Load the whole route together. A gap leaves fluid with its last owner. A still-loaded side branch may continue receiving.

### Gathering Lines pack rules

The server owns orders and all balances. The placer or a server operator sets controls. **Hold** pauses work. **Stop after** finishes the paid job. **Return** while held moves reserved feed once to **Recover** and the lower right drawer. Paid FE stays spent. Drain a held inlet before changing grade. Occupied machines drop sealed under normal survival drops. Place one, inspect it and press **Run** before automation resumes. [Save rules](ARCHITECTURE.md#save-support)

[Mill recipes](../src/main/resources/data/exora/recipe/grease_mill) declare the fixed conversion, positive energy and rate from 1 to 16. The stable order ID fixes quantities and products, including both directions of packing. Changes apply to future orders. A paid order keeps its saved terms. A station holds an unexpected external drain receipt separately and stops intake. Disconnect the provider and extract the receipt from above while held. An external handler that lies about its own mutations cannot be rolled back.

## C3 — Gas House

The Gas House adds a second route through the [first still](#c1--first-oil). Keep the starter plant working while you add a Separator, a Gas Dresser and a pair of molding machines. Gas can replace charcoal at the Heater Box or run the new engine. Two separated barrels give enough feedstock for one order of each material.

![Separator and Gas Dresser behind a working Blend Drum and Materials Processor](images/gas-house.png)

### Build around the still

Use the [Gathering lines](#c2--gathering-lines) Grease Mill to make the first six grease from 600 mB of Still Bottoms. Fit Journal Bearings at the Assembly Bench. With the Transfer Station, Separator, dresser and drum built, one of those six bearings remains. Mill another 200 mB of the first settled run's Bottoms for the last pair. The Gas Engine needs two. The [catalog](#fixed-plans) lists the full section plans and bills. The five new production controllers each cost 2,880 FE to assemble in addition to their components.

Stand facing the controller. Open **Ports** for the footprint of each layer, starting at +0. In each diagram the front row appears first. Use Works Sections at every occupied cell except C and the still's H. Supply FE below each consuming controller. The Separator and dresser each take nine sections. The engine takes five. The drum and processor work as single blocks.

| Machine | Supply | Collect | Work |
| --- | --- | --- | --- |
| Separator | 1,000 mB Crude Oil at front left | 800 Settled Oil at rear A and 200 Wet Gas at rear B | 32 FE/t × 80 |
| Gas Dresser | 200 Wet Gas at front left | 150 Industrial Gas at A and 50 Condensate at B | 24 FE/t × 60 |
| Field Still on Settled | 800 Settled Oil at front left and 25 Industrial Gas at H | 400 Field Oil at A and 400 Still Bottoms at B | 24 FE/t × 200 |
| Blend Drum | 50 Condensate on the left and 50 Field Oil on the right | 100 Petrochemical Feedstock at the back | 32 FE/t × 40 |
| Materials Processor | 100 Feedstock on the left | Two Polymer with Rigid or two Synthetic Rubber with Resilient, at the rear or Out | 16 FE/t × 40 |

All fluid amounts are mB. Empty the old inlet and any recovery stock before switching the still. Both grades can use charcoal, gas or gas first with charcoal fallback. Set the heat source before paying. Supply charcoal in front of H, gas on its right or use the can tray. Gas first leaves partial gas untouched when it spends charcoal. An order stalled after payment keeps its heat.

**Save the first 25 mB before running the engine.** Fit a Priority Valve with its primary outlet facing the heater. Its 25 mB floor protects another heat once H fills. Connect gas to the engine's front left. Draw up to 160 FE/t from E at front right. The default redstone signal stops export. Call reverses that rule. Fit an adjacent Isolation Pad for quieter operation. A single Reinforced Cable still limits delivery to 128 FE/t.

![Gas Engine rocker, grade-marked Header Pipe and Storage Silo](images/gas-engine.png)

### First seals

After one mold order the yard holds 125 mB Industrial Gas, 350 Field Oil, 400 Still Bottoms and two molded parts. Gas alone buys 20,000 FE. Processing took 10,720 FE after lifting. With the [energy budget](#petroleum-power-budgets)'s 6,000 FE allowance for lifting, the gas covers all work with 3,280 FE left. Burning the remaining Field Oil separately would add 28,000 FE.

Collect the first product before changing dies. Two rubber and a Steel Rod make four Seal Rings. Two Polymer and two Formed Cases give two Lined Cases. Polymer also offers a second insulation recipe for eight cables. Keep paper and string available until the first mold completes.

**Move and store the surplus.** At the Assembly Bench combine 16 Line Pipe blanks with two Seal Rings and a pressed plate for 16 Header blanks. Mark or strip the grade at the stonecutter. Header nodes share 64 mB/t, Line nodes share 32 and every connected span still stops at 128 nodes. The Storage Silo takes 31 sections. Select one grade while empty, fill at front left and drain at rear center. Automatic Send leaves 0, 32,000, 64,000 or 96,000 mB in the 128,000 mB store. A Tank Switch reads the controller.

### Gas House pack rules

- The server owns stocks, power, the selected order and its serial. The existing tank exchange checks every participating delta before applying any. A full gas or liquid outlet blocks the split. A full tray blocks the mold. Nothing vents.
- The first paid tick reserves feed. The final payment commits all products. **Hold** pauses a job. **Return** places reserved feed in recovery. Drain the drum's two returns separately with Recover and Recover 02. Breaking a controller seals outstanding stock for held review. Spent work and heat stay spent. See [save compatibility](ARCHITECTURE.md#save-support).
- [Gas processing recipes](../src/main/resources/data/exora/recipe/gas_house) specify ordered, signed port amounts, total FE and a rate. Physical grades, directions, balance and die yields are checked. [Settled distillation](../src/main/resources/data/exora/recipe/settled_field_oil.json) shares the original codec and amount field. Reloaded terms apply to new work. The reserve profile accepts an optional `industrial_gas_fe` with a default of 160. Existing credit remains in FE.
- [Art masters and reproduction](ART_AND_UX.md#petroleum-masters) cover the meshes, enamel marks, fluid sprites and moving parts. Motion follows paid work, committed output and accepted FE. Set Screen Effects to zero for fixed poses.

Compare the [heater panel](images/gas-heat.png), [mold setup](images/gas-mold.png) and [Guidebook instructions](images/gas-guide.png) before changing the gas service controls.

## C4 — Tower Yard

Take Settled Oil from the [Gas House](#c3--gas-house) and choose where the light cut goes. A road order makes Motor Fuel for a depot or a compact generator. A materials order triples the number of molds you can run from one drum job. Keep the Field Still on a bypass for the original two-cut recipes.

![The fitted tower with separate Naphtha and Field Oil downpipes](images/tower-yard.png)

### Build a working column

Start with the [machine bills](#machine-bills-and-connections) and the existing Assembly Bench. Four Seal Rings take two Synthetic Rubber and a Steel Rod. Four Lined Cases take four Formed Cases and four Polymer. These fittings use three small blends if you have no molded stock. The [cumulative bill](#the-first-shopping-list) includes the earlier wells and gathering equipment.

1. At the bench make two Tray Bundles together for 2,880 FE. Use two Metal Grating, two rings and two lined cases. Use the remaining rings and cases with three Steel Frames and one Control Assembly for the tower controller at 5,760 FE.
2. Bring a Heater Box and 45 Works Sections. Leave space for pipes outside the two long sides and FE below the controller. Face each part toward the aisle. The rows below run left to right as seen from that aisle. Each slash steps one row away from you. Every occupied cell except C, H and T takes one section.
3. Open **Ports** to check the count, facing and layer. Use the letter button beside the heat control to inspect individual takeoffs. Keep the footprint loaded. Fit the downpipes before closing off the upper decks.

| Height | Front / middle / rear | Fittings |
| --- | --- | --- |
| Ground | `1#C#H/#####/##D##` | Settled Oil at front left, controller at center, heater at right and Bottoms at rear center |
| +1 | `#####/#####/#####` | Full second layer |
| +2, +4, +5, +7 | `...../.###./.....` | Three sections on the middle row |
| +3 | `...../.#TB./.....` | Lower tray and Field Oil out to the right |
| +6 | `...../.AT#./.....` | Upper tray and Naphtha out to the left |
| +8 | `...../..#../.....` | One cap |

![Controller plan with all 48 fittings and actual tank volumes](images/tower-plan.png)

Feed 800 mB Settled Oil at 01. Supply one charcoal or 25 mB Industrial Gas at H. The tower spends heat once and advances on accepted work up to 64 FE/t. At 6,400 FE the three products settle together. A takes 250 mB Naphtha, B takes 350 mB Field Oil and D takes 200 mB Still Bottoms. A full or nearly full outlet can stop the next batch. With 3,850 mB in B, remove at least 200 mB. Connect separate matching lines, use a can, or route D to the Grease Mill.

### Choose a product

Use the C3 Blend Drum and Materials Processor. Clear any tank whose grade will change, including recovered inputs. Field Oil on the drum's right can stay. Each machine takes FE from below.

| Job | Payment | Result |
| --- | --- | --- |
| Road | 250 mB Naphtha left and 50 mB Field Oil right, 2,560 FE at 32 FE/t | 300 mB Motor Fuel behind the drum |
| Bulk | Same amounts and work | 300 mB Petrochemical Feedstock, enough for three rigid or resilient orders |
| Liner | 250 mB Naphtha left and two Polymer above, 1,280 FE at 16 FE/t | Two Conversion Liners at the rear of the processor |

For a mixed yard use the dresser's 50 mB Condensate with a further 50 mB Field Oil in a small blend. After a gas-fired tower, a road blend and one small mold, the original barrel leaves 125 mB Industrial Gas, 250 mB Field Oil, 300 mB Motor Fuel, 200 mB Bottoms and two molded items. See the [energy ledger](#petroleum-power-budgets).

Feed the Fuel Service Port from behind. Insert an empty or matching Service Can. Select 250 mB, 500 mB or Fill and press **Dispense**. The counter measures actual delivery and stops at the can's remaining space. Removing the can ends the request. Vehicle service belongs to a later phase.

![Motor Generator with front intake and output wired to an Industrial Trunk](images/tower-motor.png)

Build the Motor Generator with a Drivetrain Assembly, a Lined Case, a Control Assembly and three Wound Coils for 2,880 FE. Fit nine sections around C. Use `1CE/###` at ground level and `###/.#.` above. Supply Motor Fuel at the left front and draw power at E on the right front. At 128 FE per mB, two full ticks at 192 FE/t use exactly 3 mB. The engine retains partial credit. Keep 1,000 mB of its 4,000 mB tank for service or allow the full tank to run down.

### Commission an industrial feeder

![Meter, closed breaker and bank on the motor feeder](images/tower-feeder.png)

Wire an Industrial Trunk through both side terminals of an Industrial Meter and Feeder Breaker into the bank's input. Close the breaker by hand. Redstone holds the contacts open. The pilot records the manual request. Opening by hand keeps the feeder isolated when the signal clears. All three conductors share the existing grid rules. Count at most 256 connected conductors, including branches. Each industrial conductor passes 256 FE/t total. A Power Meter or Reinforced Cable restricts its path to 128 FE/t. The [industrial meter](images/tower-meter.png) shows the last complete tick, direction, 20-tick mean and peak, and local limit.

Build storage from C3 molded stock at the bench and crafting table. A Level II cell holds 16,000 FE and accepts 32 or supplies 16 FE/t. Four empty cells make a 64,000 FE pack. A Level II Charging Dock charges it through the rear in 500 ticks at 128 FE/t or supplies up to 64 FE/t. Older packs keep their 32/16 limits. Load from above and collect below.

Four empty packs make a 256,000 FE bank. The two line terminals and two trays share 256 FE/t. Select 0, 12,800, 32,000 or 64,000 FE to protect from automatic discharge. The trays can use that reserve. For relocation isolate the input and drain the balance into packs.

![The bank receiving 192 FE/t with 64 FE/t free](images/tower-bank.png)

### Tower Yard pack rules

The field controller owns the tanks and reservations. Sections carry no independent inventory. Restore a missing fitting in its original orientation to continue. Hold and return a canceled order to recover reserved inputs once. Recover returned Polymer from the lower right tray. Heat and work already spent stay spent. Check a sealed machine before restarting. Destructive removal of a bank loses stationary FE and returns its tray items. See [save notes](ARCHITECTURE.md#save-support).

The [four process recipes](../src/main/resources/data/exora/recipe/tower_yard) use the existing gas processing serializer. [JEI](images/tower-jei.png) presents the heat options separately. [Patchouli](images/tower-guide.png) covers Tower Yard, road blending and industrial power. Both integrations are optional. The [asset masters](ART_AND_UX.md#petroleum-masters) regenerate the tower, moving assemblies, gauge faces, double-keyed terminals and charge sprites.

## C5 — Conversion Works

[Tower Yard](#c4--tower-yard) leaves two small streams after each barrel. Bring the tower’s 200 mB Still Bottoms and the dresser’s 50 mB Condensate together. Return buys a second road blend. Gas keeps the power plant supplied. Carbon diverts part of the gas yield into storage as a solid.

![A fitted Blend Drum beside the converter, governor and Station Diesel](images/conversion-works.png)

### Build from the existing shop

Use the Materials Processor’s Liner order. Two Polymer, 250 mB Naphtha and 1,280 FE make two Conversion Liners. The full pair of machines and one drum fitting need five liners. Run the mold three times and keep the spare. Leave the early Grease Mill and small blend accessible for bearings and seals.

| Assembly Bench job | Parts | FE |
| --- | --- | ---: |
| Bulk Head | Conversion Liner, Journal Bearing, Linear Actuator | 2,880 |
| Compression Block | 2 Conversion Liners, Drivetrain Assembly, 2 Seal Rings, Steel Frame | 4,800 |
| Residue Converter | Compression Block, 2 Steel Frames, Control Assembly, 2 Lined Cases | 5,760 |
| Station Diesel | Compression Block, 2 Steel Frames, Control Assembly, 4 Wound Coils | 5,760 |
| Load Governor | 2 Industrial Meters, Control Assembly, 2 Capacitors, Lined Case | 2,880 |

Make two Compression Blocks. The [construction audit](../tools/check_petroleum.py) counts 200,800 FE in powered crafting for these installations and 44 Works Sections, starting with the fluid-derived stock and raw inputs in its report. That figure excludes the upstream plant, molding, fluid processing and yard wiring.

#### Set the gate

Stand in the aisle. Read each [plan](#fixed-plans) left to right from the controller face. Use **Ports** to see the layers and first missing section. The slash separates the front and rear rows. All sections face the aisle.

| Structure | Ground | Middle | Top | Works Sections |
| --- | --- | --- | --- | ---: |
| Residue Converter | `1C2#/##A#` | `####/####` | `.##./.##.` | 19 |
| Station Diesel | `1#C#E/#####` | `#####/#####` | `.###./.###.` | 25 |

Feed Still Bottoms to 1 and Condensate to 2. Connect FE below C. The gate selects one order before the first payment. Each costs 4,800 FE at up to 48 FE/t. Clear A before changing its grade. Keep the input stock in place.

| Order | Rear A | Below A |
| --- | --- | --- |
| Return | 250 mB Naphtha | — |
| Gas | 250 mB Industrial Gas | — |
| Carbon | 200 mB Industrial Gas | One Carbon Insert |

Space for the complete result must be available before payment. Carbon needs room in the insert tray too. Its segment accounts for 50 mB of input. Keep two inserts for the [Turbine Rotor](#c6--power-district). Use the other two orders for unattended runs.

![Carbon order with paid work, committed inserts and both feed balances](images/converter-panel.png)

#### Select a destination

**Road export.** Reserve 25 mB of dresser gas for tower heat. Combine the tower and Return cuts into 500 mB of Naphtha. Feed the drum’s left side and put Field Oil on the right. Run Road twice at 32 FE/t for 160 ticks total. Collect 600 mB Motor Fuel and keep 250 mB Field Oil and 125 mB Industrial Gas. The depot can stay on its existing Motor Fuel line.

**Station power.** Choose Gas on the converter. Stop the Blend Drum between jobs, clear any stock whose grade will change and put the Bulk Head beside the service can. Select Station. The drum spends 2,560 FE over 80 full-rate ticks to turn 250 mB Naphtha and 350 mB Field Oil into 600 mB Station Oil. Cut a Line or Header blank to the piston mark. The earlier Small, Road and Bulk orders remain available. The fitting stays in the drum until removed.

Feed Station Oil at 1 on the Diesel. Connect its front E terminal to the load. Each mB buys 96 FE. A full blend supplies 192 FE/t for 300 ticks. The Gas Engine spends the other 375 mB of gas over 375 ticks at 160 FE/t. The pair yields 117,600 FE gross. Subtract 6,000 for a standard lift, 2,560 for separation, 1,440 for dressing, 6,400 for the tower, 4,800 for conversion and 2,560 for blending. **93,840 FE** remain before optional transfer, charging and utility loads.

![Station Diesel with guarded rods and industrial trunk](images/station-diesel.png)

#### Share the shop load

Keep the heater supply ahead of the Gas Engine with a Priority Valve. Connect the Gas Engine to the governor’s left from the aisle, Diesel to its right. Give each a dedicated feeder. Keep banks and consumers on the common rear output. Each input takes up to 192 FE/t into its own 4,096 FE store. Prime both before engaging **Matched**. All rear pulls and pushes share 256 FE/t.

Use **25:24** for this pair. The governor tracks [fractional shares](#petroleum-power-budgets) across actual deliveries. A dry side stops export at the first unpaid share. Use Left only or Right only to restart while preserving the carry. Hold output to change the ratio and begin a new accounting window. Use 5:4 for one [turbine feeder](#c6--power-district) and a Station Diesel.

![Live governor reading both stores, carry and actual export](images/load-governor.png)

### Conversion Works pack rules

- The existing FieldUnit owns every tank, tray and reservation. The [four process files](../src/main/resources/data/exora/recipe/conversion_works) use the gas processing serializer. A paid order retains its terms across reloads. The head locks during work. Hold and refund to recover the two feeds separately. Paid FE stays spent.
- A broken section interrupts work. A dismantled controller seals stock for review, including recovered inputs, fitted hardware, committed inserts or generator credit. [Save notes](ARCHITECTURE.md#save-support).
- The governor measures FE at its own terminals. It cannot verify fuel origin on an external network. Changes to the standard separation, dressing, tower, gas conversion or station blend quantities, or the gas fuel value, disable matched export with a calibration warning. Manual dispatch remains available.
- [JEI](images/conversion-jei.png) shows process quantities, sections, the reusable head, the Carbon co-product and Diesel service. [Patchouli](images/conversion-guide.png) adds Conversion Works and Station power. The gameplay path requires neither mod.

### Conversion Works asset sources

Run `python art/petroleum/generate.py --check` with Pillow 13 for the [geometry, finishes and instrument faces](../art/petroleum/conversion_works.py). Run `python art/petroleum/works_audio.py --check` for the original mono gate and Diesel sounds. Omit `--check` to regenerate. The audio export used CPython 3.13, NumPy 2.5.5 and SoundFile 0.14.0 with its bundled libsndfile on Windows. The audio tools are build-time only. The renderer uses the existing paid-progress, settlement and accepted-output samples. Motion can be reduced in Minecraft.

## C6 — Power District

A Gas Turbine Hall supplies **two independently switched 192 FE/t feeders**. A Reserve Relay can call an earlier engine when a bank runs low. Both are optional. The [Age IV stock list](#independent-age-iv-manifest) is available on one field with earlier power.

![Operating hall with two live feeders in front of the tower](images/power-district.png)

### Build the hall

Start at [Conversion Works](#c5--conversion-works). Make two Carbon orders from 400 mB of Still Bottoms and 100 mB of Condensate in total. Keep space for 400 mB of Industrial Gas and take both Carbon Inserts. Switch the converter back to Gas for continuous power.

| Part | Survival recipe | Direct work |
| --- | --- | --- |
| Turbine Rotor | 2 Carbon Inserts, 2 Driven Axles, 2 Journal Bearings, 4 Steel Rods | Assembly Bench, 5,760 FE |
| Gas Turbine Hall | 4 Steel Frames, 2 Control Assemblies, 6 Wound Coils, 2 Lined Cases | Assembly Bench, 5,760 FE |
| 62 Works Sections | Six crafts of 2 Iron Pressed Plates and 1 Steel Rod give 72 | One per marked cell except C and R |
| Reserve Relay | Electrical Contact, plain Tank Switch, Electrical Contact across the top with a Basic Circuit centered below | Crafting table |

The [construction audit](../tools/check_petroleum.py) prices one of each assembly, 62 sections and a relay at **134,560 FE** from its stock boundary. It takes Polymer, Bearing Grease and Carbon Inserts as stock. Include another 9,600 FE for the two Carbon orders if you need to make the inserts. The existing plants, their feeds and field wiring are separate.

Stand in the aisle and face every part toward you. Each row below runs left to right, starting with the front row. Leave the dots free. Place the controller at C, the physical rotor at R and a Works Section everywhere else marked, including E, F and 1.

```text
Floor     +1        +2        +3
E##C##F   #######   .#####.   .......
########   ###R###   #######   .#####.
###1###   #######   .#####.   .......
```

The [Ports view](images/turbine-plan.png) shows all four layers and the first fitting to check. A backwards rotor stops both alternators. Repair the part in place. The controller keeps its stock.

![Guarded four-wheel shaft and carbon journals](images/turbine-shaft.png)

### Commission the feeders

1. Give the tower heater first claim on **25 mB of gas per order**. Feed Industrial Gas to the hall's rear 01 socket. Its inlet takes up to 32 mB/t into a 4,000 mB tank. A Service Can works for priming.
2. Put an Industrial Meter and a Feeder Breaker on each front terminal. Keep the two runs separate. With both loads accepting 192 FE/t, expect 384 FE/t total for 2 mB/t. An old meter caps its path at 128. A common Industrial Trunk carries 256 even with two sources.
3. Open E at the panel or trip its breaker. F can still give 192. Restore E, then try F. The two needles follow accepted output. The panel shows unused capacity for the same sample as both rows. Unused capacity on E cannot raise F's rating.
4. For a shared shop, put **one** turbine terminal on the Load Governor's left input and a Station Diesel on its right. Keep their input runs isolated. Hold output, choose **5:4**, release and prime both stores. Keep the other terminal off for a balanced fuel test. Use single-side override for a dry restart. Keep 25:24 for a Gas Engine pair.

| Both feeders under load | E isolated, F still under load |
| --- | --- |
| ![Both feeders at 192 FE/t and no unused capacity](images/turbine-panel.png) | ![F at 192 FE/t with E off](images/turbine-isolated.png) |

#### Automatic standby and recovery

Place the [Reserve Relay](images/reserve-relay.png) with its back touching a Level I or II bank. Aim its front at a generator in **Call** mode. Its flag and forward redstone signal turn on below ¼ of usable charge and turn off above ¾. At both marks and between them the saved decision holds. A bank with 256,000 FE capacity and 64,000 protected has 192,000 usable. The call begins below 112,000 total and ends above 208,000. Hold silences the signal. A missing bank reads disconnected and emits no signal.

Keep the starter's fuel and connection independent of the failed branch. For a cold tower, leave heater gas or charcoal and a can of Field Oil for the Field Engine. Draw down the bank until the relay calls, watch the first tower order settle and restore the pump spur, E and Diesel. Check both meters and wait for the bank to recover. For manual operation, silence the relay and select Stop with no redstone. Return the starter to Call afterward.

#### Two fields and backpressure

Use distinct sites. A second pump on one pocket cannot double the site's rate. Give each well its own switched spur, feed a common Crude Oil Header and route the lift to separation. Keep the tower, dresser, converter and fitted drum supplied in parallel. Reserve heat first, route both gas outlets to generation and keep a real customer for Station Oil. A full liquid outlet can eventually stall the gas train. Interrupt one field to diagnose flow without draining the other.

At full output the turbine alone needs about 5.33 mB/t of crude on this route. One standard well supplies 4. At that gas demand the line also produces 3.2 mB/t of Station Oil, more than one Diesel can use. Add liquid demand or slow generation. Storage only delays a persistent imbalance. See the [power budgets](#petroleum-power-budgets).

### Independent Age IV manifest

This example uses a built C4 yard, one standard well, Service Cans and earlier FE. It assumes no powered lift. Take two manual Bauxite samples and smelt two Aluminum Stock separately. The quantities illustrate an accessible supply route. Age IV has no new recipe here.

| Step | Orders | FE |
| --- | --- | ---: |
| Pump 2,000 mB | Two standard lots | 10,000 |
| Separate and dress | Two of each | 8,000 |
| Tower | Two, with 25 mB of Industrial Gas for each heater charge | 12,800 |
| Small blends and molds | Two small orders, one Rigid and one Resilient | 3,840 |
| Naphtha | One Road and one Bulk blend | 5,120 |
| **Total** | Excludes construction, sampling and smelting | **39,760** |

Pack **2 Polymer, 2 Synthetic Rubber, 2 Aluminum Stock, 300 mB Motor Fuel and 300 mB Petrochemical Feedstock**. Allow room for 500 mB Field Oil, 400 mB Still Bottoms and 250 mB Industrial Gas. The [progression audit](../tools/check_progression.py) excludes conversion, elective generation, Level II cells and industrial distribution for this route. The petroleum audit reconciles both lots against the shipped orders.

### Metered results

[DistrictDutyTest](../src/gameTest/java/exora/industry/DistrictDutyTest.java) primes one lot in each stage, 25 mB of heat, 375 mB of turbine gas and 600 mB of Station Oil. It drives real pumps, a lift, Separator, Gas Dresser, tower, converter, fitted drum and generators. Two Industrial Meters measure accepted FE. The five shop stations and Crusher are calibrated demands. Each charge goes to a fresh Level II pack. The fixture moves intermediate fluids between sided ports up to their accepted amounts. The schedule is a test instrument. Ordinary yards run on local demand.

#### Standard well

Follow the [500-tick exercise](#petroleum-power-budgets). E supplies the foundry and Crusher at 144 FE/t. Diesel serves the two benches at 32 FE/t and powers the plant and charging. Peak on the Diesel side is 144 FE/t. The full cost of each lot includes the lift's final 8 FE.

| 100 full periods | FE |
| --- | ---: |
| Turbine E | 7,200,000 |
| Station Diesel | 5,760,000 |
| Plant work including lift | 2,376,000 |
| Five shop loads and Crusher | 8,800,000 |
| 100 charged packs | 1,784,000 |
| **Unaccounted** | **0** |

Every full period closed with the opening fuel quantities, zero credit, empty internal FE buffers and no part-paid order. The other well grades ran for 100 full periods each with the same total generation. Low flow used 2,676,000 FE in the plant, leaving 1,484,000 for packs. It needed a settlement tick after each 500th pump payment. Rich flow stopped at 1,000 mB on the last short stroke. It used 2,276,800 FE and left 1,883,200 for packs.

For **100 more standard periods** remove the Crusher and charger. E delivered 6,000,000 FE and Diesel delivered 3,710,768. Of the latter, the benches used 1,600,000 and the plant accepted 2,110,768. Station Oil backed up to 7,546 mB across the generator and drum. Gas reached 2,525 mB outside the heater. The closing ledger included 16 FE Diesel credit and 5,808 FE of unfinished work. Inputs count at reservation and products at settlement. Both fuel balances and all intermediate cuts are checked every period.

#### Unscheduled yard

Two independent standard site records share a physical header in a compact test world. An Industrial Trunk serves concurrent requests. Turbine F charges a separate bank. At tick 260 the second pump loses its spur, E opens and the Diesel goes on hold. The first field and tower draw from the load-side bank while F continues. At tick 580 the spur and generators return. The test requires positive meter readings from **both** restored sources, a recharged bank, a working second field, simultaneous tower, converter and drum work, and exact conservation.

In the 2,100-tick native run the wells lifted 8,400 and 7,120 mB. The tower completed 16 lots. Generation of 808,632 FE covered 392,632 FE in work and buffers and **416,000 FE of net additional stored charge**. The last partial payment can vary with dispatch order. This is a primed finite run with a real storage load. It does not estimate indefinite output or travel distances between surveyed fields.

### Power District pack rules

- One [FieldPower](../src/main/java/exora/energy/FieldPower.java) owns the common credit and limits both pushes and pulls. Each mB pays 192 FE. The next acceptance spends credit first. Repeated simulations, rejected offers and an idle yard cost zero. When supply is tight the hall alternates which feeder it offers first.
- Controller state uses the existing field schema. The two-bit isolation mask, shaft phase, gas and credit survive reloads. Breaking the controller seals stock for review. The physical rotor stays a separate part. Replacing the controller invalidates old terminal views. Invalid state is quarantined. The relay stores its latch and samples loaded banks without transferring FE. See [save compatibility](ARCHITECTURE.md#save-support).
- The [C5 calibration rules](#conversion-works-pack-rules) still apply. The governor meters its own input stores and cannot identify a third-party generator. No district scheduler, chunk tickets or additional runtime libraries are needed.
- [JEI](images/district-jei.png) exposes bench recipes, a generation page, fittings and relay information. The [Guidebook](images/district-guide.png) adds Power District and Reserve service. The installed panel retains the plan and operating values with both integrations absent.

### Power District asset sources

The [district master](../art/petroleum/power_district.py) uses the original foundry finishes and the same cell clipping as Gas House. A guarded steel shaft follows accepted FE. Each needle and isolation marker follows its own terminal. Screen Effects at zero fixes the moving parts. A single [synthesized loop](../art/petroleum/works_audio.py) follows combined load. An Isolation Pad below the controller halves its gain.

Run from the repository root with CPython 3.13, Pillow 13.0, NumPy 2.5.5 and SoundFile 0.14.0 with bundled libsndfile. Omit `--check` to regenerate. The [editor exporter](../art/petroleum/district_rig.py) uses only the standard library for the clearance test and Blockbench file. It reconstructs the installed cells from the Java plan and the shipped meshes. The Blender file is an untextured motion study. The Blockbench project embeds textures. Both are optional working files.

```sh
python -B art/petroleum/generate.py --check
python -B art/petroleum/works_audio.py --check
python -B art/petroleum/district_rig.py
python -B art/petroleum/district_rig.py build/district.bbmodel
blender -b --factory-startup --python-exit-code 1 --python art/petroleum/district_rig.py -- build/district.blend
```

Blockbench opened the two groups with 1,219 casing and 46 moving cuboids. Blender verified the quarter turn about the bearing axis. The swept clearance inside the end bells is at least 0.95 model pixels.

## Fabrication stock

Use existing [foundry orders](MECHANIZED.md#machine-orders). Below, plate means Iron Pressed Plate, rod means Steel Rod, frame means Steel Frame, control means Control Assembly, drive means Drivetrain Assembly, motor means Electric Motor and circuit means Basic Circuit. Costs are **per craft**, yield one unless marked. A table craft fits nine individual items. Bench rows use at most four counted ingredients, with the listed FE in addition to part costs. Reserve uncharged components only where electrical stock is consumed. Show counts and any returned tools in JEI and the guide.

| Build | What to make | Bill and station | First job |
| --- | --- | --- | --- |
| 1 | Geological Scanner | Empty Level I Battery Cell, circuit, 2 Copper Wire, glass at table | Recharge the integral Level I store at a dock. Pin a head or mineral sample. |
| 1 | 4 Survey Stakes | 2 sticks, Copper Wire, paper at table | Copy one pinned reading to a visible, labeled arrow. Remove to clear. No site claim. |
| 1 | Sample Canister | Plate and glass at table | Manual Bauxite sampling begins at II-E4. A filled sample is one unstackable item. Sampling |
| 1 | Service Can | 2 plates, 2 rods, 2 glass at table | Carry one plain petroleum grade, including gas in the latched shell. Separate from mineral sampling. |
| 1 | 12 Works Sections | 2 plates and 1 rod at table | Structural steel, service faces and guarded voids for fixed structures. Each occupies one marked cell. |
| 1 | Heater Box | 4 bricks, 4 Ceramic Insulators, plate at table | A fitted solid and gas heat port on a still or tower. No autonomous combustion. |
| 2 | 2 Journal Bearings | 2 Bearing Grease, 2 rods, Formed Case at bench, 1,920 FE | Permanent drive fittings for transfer and separation. |
| 3 | 4 Seal Rings | 2 Synthetic Rubber and a rod at table | Service couplings, storage and tower seats. No wear meter. |
| 3 | 2 Lined Cases | 2 Formed Cases and 2 Polymer at table | Tower, higher current hardware and protected electronics. |
| 3 | 8 Insulated Cable, optional | 4 Copper Wire and 1 Polymer at table | Alternative to the paper and string route. Same output item. |
| 4 | 2 Tray Bundles | 2 Metal Grating, 2 Seal Rings and 2 Lined Cases at bench, 2,880 FE | Two fixed takeoff decks inside one tower. |
| 5 | Bulk Head | Conversion Liner, Journal Bearing and Linear Actuator at bench, 2,880 FE | Insert in a stopped Blend Drum to accept the whole tower's liquid pair. Recoverable fitting. |
| 5 | Compression Block | 2 Conversion Liners, drive, 2 Seal Rings and frame at bench, 4,800 FE | Converter and Station Diesel. |
| 6 | Turbine Rotor | 2 Carbon Inserts, 2 Driven Axles, 2 Journal Bearings and 4 rods at bench, 5,760 FE | Guarded central shaft in a turbine hall. |

**Materials key.** Keep one item each for Bearing Grease (tin icon), Polymer (stacked sheet), Synthetic Rubber (fold), Conversion Liner (sleeve), Carbon Insert (dark segmented arc), Bitumen Bale (bound block) and Asphalt (placeable). [Oil orders](#order-sheet) own quantities. Bauxite and Aluminum Stock retain the [manual old-world path](ELECTRICAL.md#field-surveying). No isotope, new ore for bearings, replaceable filter consumable or separate lube network. Use one plain medium each for Crude Oil, Field Oil, Still Bottoms, Bitumen, Settled Oil, Wet Gas, Industrial Gas, Condensate, Petrochemical Feedstock, Naphtha, Motor Fuel and Station Oil. Each gets a distinct type, port glyph, service label, gauge sprite and fixed pipe variant. No fluid source blocks to scoop or duplicate.

## Machine bills and connections

Each line makes a single block at the Assembly Bench for **2,880 FE** unless marked heavy (**5,760 FE**). For a structure this buys the controller only. Add the sections and named parts in the plans below. The bench already uses FE up to 48 FE/t. No powered machine checks an age. Acquiring a fitting by trade works.

| Build and block | Controller or single block bill | Normal task and direct action |
| --- | --- | --- |
| 1 Pumpjack | frame, Linear Actuator, control, drive | Center the head on a valid anchor. Select one can, fill buffer or repeat. Inspect shared grade and grant. |
| 1 Field Still | 2 frames, control, motor, 3 plates | Select raw or settled. Choose heat supply at the box. A Field Oil, B Bottoms. |
| 1 Field Engine | frame, motor, 2 Wound Coils, circuit | Front stop lever, Field Oil in and FE out. Supply one well or field bench. |
| 2 Grease Mill | frame, motor, 2 plates, circuit | Choose bearings, paving, road, pack or unpack. Item chute handles grease, roads and bales. A Bitumen. |
| 2 Transfer Station | Journal Bearing, motor, circuit, 2 plates | Select one grade, run toward arrow, inspect accepted mB and paid lift. |
| 3 Separator | 2 Journal Bearings, drive, frame, control | Inspect Crude Oil in, A Settled Oil, B Wet Gas. One or repeat. |
| 3 Gas Dresser | Journal Bearing, motor, 2 Ceramic Insulators, control | Wet Gas in, A Industrial Gas, B Condensate. Check both catches at the gauge. |
| 3 Gas Engine | 2 Journal Bearings, drive, control, 3 Wound Coils | Industrial Gas only. Isolate at the wheel. |
| 3 Blend Drum | Journal Bearing, frame, motor, control | 01 Condensate, 02 Field Oil, A Feedstock. Naphtha orders and the Bulk Head socket come later. |
| 3 Materials Processor | frame, circuit, motor, 2 plates | Select a mold for Feedstock and collect at rear. Liner, stock intake and Naphtha come later. |
| 4 Fractionating Tower, heavy | 3 frames, 2 Seal Rings, control, 2 Lined Cases | Settled Oil in. Check upper A Naphtha, middle B Field Oil, low D Bottoms and heat port. |
| 4 Motor Generator | drive, Lined Case, control, 3 Wound Coils | Motor Fuel only. Choose demand or reserve stop to share with the depot. |
| 4 Fuel Service Port | Seal Ring, Lined Case, circuit, glass | Operator can tray, Motor Fuel inlet, protected future vehicle face. |
| 5 Residue Converter, heavy | Compression Block, 2 frames, control, 2 Lined Cases | 01 Bottoms, 02 Condensate. A Naphtha or Industrial Gas. Inspect insert tray before carbon mode. |
| 5 Station Diesel, heavy | Compression Block, 2 frames, control, 4 Wound Coils | Station Oil only. Use bank-backed production feeder. |
| 6 Gas Turbine Hall, heavy | 4 frames, 2 controls, 6 Wound Coils, 2 Lined Cases | Industrial Gas only. Enable each alternator independently. View common remaining allowance. |

**Single-block default** for Field Engine, Grease Mill, Transfer Station, Blend Drum, Materials Processor and Fuel Service Port. Front faces the player. FE below, 01 left, 02 right, A back, item input top, item output back if no fluid there. Mill uses right item output and left fluid input for either grade, with no 02. Transfer and service instead take fluid at back, transfer pushes front and service fills at front. Field Engine takes fuel left and exports FE below. Unused faces disconnected. Open the face empty-handed. Use the relevant tray for can transfers, including a gas charge for a heater. Direct can use at a marked fluid port follows its arrow. Liquid selection changes only while idle with affected tanks and reservations empty. A fixed order can retain unrelated stock.

### Fixed plans

Read layers bottom up. Each slash advances one row away from the operator. Read each row left to right. Repeat the named layer exactly. Rotate all parts with the controller, never mirror. A dot is free for construction. Load every required cell and keep the footprint clear of other structures. The matching controller replaces **C**. Fit a Heater Box at **H**, Tray Bundle at **T** and Turbine Rotor at **R**. **Every other non-dot symbol costs one Works Section**, including numbered and lettered ports. On formation those sections take on the indicated shape, stamp and bounded face. No separate port inventory. One correctly oriented part per cell, no extra outer shell. The controller's Ports view lists totals, current layer, assembled count, first wrong cell and orientation. Give unformed sections a visible front notch. The installed rotor and trays are physical blocks. A Bulk Head is an inventory fitting.

| Structure, width × depth × height | Ground | Above ground, in order | Section count |
| --- | --- | --- | ---: |
| Pumpjack 5×1×3 | `A#C##` | `#.#.#`, `#####` | 12 |
| Field Still 3×2×2 | `1CH/A#B` | `###/###` | 10 |
| Separator 3×2×2 | `1C#/A#B` | `.##/.##` | 9 |
| Gas Dresser 2×2×3 | `1C/AB` | `##/##`, `.#/.#` | 9 |
| Gas Engine 3×1×2 | `1CE` | `###` | 5 |
| Motor Generator 3×2×2 | `1CE/###` | `###/.#.` | 9 |
| Storage Silo 3×3×4 | `1C#/###/#A#` | `###/###/###` twice, `.#./###/.#.` | 31 |
| Fractionating Tower 5×3×9 | `1#C#H/#####/##D##` | `#####/#####/#####`, then `...../.###./.....` six times, then `...../..#../.....`. Apply takeoffs below. | 45 |
| Residue Converter 4×2×3 | `1C2#/##A#` | `####/####`, `.##./.##.` | 19 |
| Station Diesel 5×2×3 | `1#C#E/#####` | `#####/#####`, `.###./.###.` | 25 |
| Gas Turbine Hall 7×3×4 | `E##C##F/#######/###1###` | `#######/###R###/#######`, `.#####./#######/.#####.`, `......./.#####./.......` | 62 |

At tower heights **y=3 and 6** (ground y=0) replace the middle occupied row with `.#TB.` and `.AT#.` respectively. B faces right and A left. Keep a side aisle to run two external downpipes or serve the upper fittings from a gallery. The top cap sits at x=2, y=8, z=1 from the front left. At ground level D faces rear. Read D as the third product throughout the UI. The tower contains 49 occupied positions including controller, heater and two trays. Its widest part is the service floor.

Front-row ports face front, rear-row ports face back, including the hall intake. Pumpjack A faces left and its head is the ground cell at the far right. Check the anchor there. Feed FE from below C on every powered structure. Heater H takes charcoal at front and gas from the right. Converter item output below its rear A. Generator E and F export FE at the front only. For one-input engines use 1 for the listed fuel. For other structures 1 and 2 follow the input order in the order sheet. On the silo they denote inlet 1 and outlet A. Spare faces have no implicit capability.

A dot next to the moving beam stays outside the animated sweep. All section positions count even when rendering a narrow pipe, guard or sweep space. Use fixed collision outlines, protect the swept beam with side guards and leave walkable gaps outside the plan. No collision driven by client bones. Each player places the parts. No free blocks appear or disappear on formation. Changing a part pauses the same controller. Recover that individual part once. A missing section cannot be used to reach an inventory.

### The first shopping list

Two crafts supply 24 Works Sections. Use 22 and keep two spare. Add a scanner, Pumpjack, Heater Box, Field Still and one Service Can. The [bill checker](../tools/check_petroleum.py) rounds whole crafts and pools leftovers. It excludes operating stock, FE generation, the supporting shop, wiring and travel. These are cumulative manufacturing costs using direct ingot pressing.

| Through | Added equipment | FE |
| --- | --- | ---: |
| C1 | First shopping list | 104,160 |
| C2 | Engine, mill, bearings, 96 Line Pipe, tank and station | 193,920 |
| C3 | Separator, dresser, engine, drum and processor with fittings | 340,640 |
| C4 | Tower, heater, trays and sections | 407,840 |

The C4 bill uses 149 iron ingots plus 59 nuggets, 24 copper ingots and 31 hammer uses. Using Metal Blanks instead costs 156 hammer uses for the same FE. Bring four Polymer and two Synthetic Rubber for that bill.

**Walk the material dependency.** The first 600 Bottoms yields six grease and 300 Bitumen in three mill jobs. Six bearings cover the transfer, Separator, dresser and drum with one spare. Use 200 of the first settled run's Bottoms to make the last bearing pair for the Gas Engine. One remains spare. Two rigid orders and one resilient order use three small blends to supply four Polymer and two Synthetic Rubber for the tower including its trays. Each pair of Lined Cases consumes two Polymer. Three separated barrels suffice for these fittings. Two more rigid orders give four spare Polymer for the next machines. Drain earlier stock before changing the still's input. Retain charcoal or reserve dresser gas. Eight total crafts of Works Sections cover 90 occupied section cells across these builds with six spare.

## Field, pipe and station fittings

Table crafts except where marked. For table variants sharing ingredients, give distinct shaped layouts or one stonecutter choice from a common base. No two indistinguishable crafting inputs should compete. For multiple bench results show an explicit order selector as in A.

| Build | Product and yield | Bill | Use |
| --- | --- | --- | --- |
| 1 | 16 Line Pipe blanks | 2 plates, rod | Select one fixed grade per blank at a stonecutter, 1:1. Return a detached dry pipe to a blank there. Elbows and tees follow adjacent compatible faces. |
| 1 | Storage Tank | 2 plates, glass, rod | Local single-medium storage. Inspect float, select outlet and isolate. |
| 2 | 2 Stop Valves | 2 Line Pipe blanks, rod, redstone | Wheel toggles open. Redstone forces shut. Check orientation on the arrow. |
| 2 | 2 Check Valves | 2 blanks, Copper Wire, iron nugget | Forward only. Isolate a feed on a ring. |
| 2 | Priority Valve | 2 Stop Valves, Control Relay, glass | Left first, right surplus with adjustable floor. Swappable hands. |
| 2 | Flow Meter | blank, glass, Electrical Contact, circuit | Actual direction, average and stalled outlet. |
| 2 | Tank Switch | Control Relay, glass, rod | Adjacent tank low/high redstone latch. |
| 2 | 4 Line Crossings | 8 blanks, Metal Grating | Two isolated perpendicular circuits sharing one block. Optional compact rack. |
| 3 | 16 Header Pipe blanks | 16 Line Pipe blanks, 2 Seal Rings, plate at bench, 1,920 FE | Higher shared rating at busy inlets. Same grade selection and reversible dry blank conversion within tier. |
| 3 | Storage Silo | 2 frames, 2 Seal Rings, glass, control at bench, 2,880 FE | Large single-grade reserve with sight ladder. Add sections from plan. |
| 3 | 4 Isolation Pads | Synthetic Rubber, Metal Grating | Under an adjacent engine controller, damp its sound locally. No effect on output. |
| 4 | 8 Industrial Trunk | 4 Reinforced Cable, 2 Polymer, 2 rods | 256 FE/t per conductor. |
| 4 | Industrial Meter | Power Meter, Lined Case, 2 Electrical Contacts | Inline actual, limit, 20-tick mean and peak. |
| 4 | Feeder Breaker | Disconnect Switch, Control Relay, Lined Case | Isolate a full trunk with lever or redstone hold. Open on operator request. No higher fuse rating for old devices. |
| 4 | Level II Battery Cell | Formed Case, Ceramic Insulator, 2 Electrical Contacts, Polymer at bench, 1,920 FE | New empty cell. |
| 4 | Level II Portable Battery | 4 empty II cells, Lined Case, Insulated Cable at table | Detachable empty pack. |
| 4 | Level II Battery Bank | 4 empty II packs, frame, control, 2 Industrial Trunk at table | Empty stationary store with reserve selector. |
| 4 | Level II Charging Dock | circuit, 2 Electrical Contacts, Lined Case, Industrial Trunk | One service socket. Vehicle charging is planned for III-D. |
| 5 | Load Governor | 2 Industrial Meters, control, 2 Capacitors, Lined Case at bench, 2,880 FE | Match Gas Engine or turbine and Diesel draws. Left and right FE in, rear FE out. Ratio and override |
| 6 | Reserve Relay | Tank Switch, circuit, 2 Electrical Contacts | Read one bank's usable fraction and switch a standby engine by ordinary redstone. |

Treat empty cell and pack ingredients as explicit component predicates, with one item per crafting slot even when unstackable. Bench recipes consume ordinary stackable parts. Keep today's cable and battery recipes. Inspect every proposed data order for a named producer, valid tag, stack limit and no ambiguity before registering.

## Optional building set

Proposed decoration and site organization. These parts remain outside the production requirements.

Families below share materials and placement rules. Figures are target output **per alternative**. Each option should be useful by itself. Avoid a variant for each facing. Favor existing Industrial Flooring, Ash Aggregate, Tailings Aggregate and Metal Grating alongside these. Structural pieces never validate a process footprint. No decorative block presents a fake capability.

| Yard kit | Craft and choices | Placement and payoff |
| --- | --- | --- |
| Foundation | 4 cobblestone + 1 Furnace Slag → 8 plinths, or cut a plinth into 2 slab edges | Bolt pads align with section corners. Slab edges run along the tank bund. |
| Steel frame | 2 rods + 2 plates → 8 I-beams, box columns or diagonal braces | Axis placement, end caps, matching wall flange. Space supports to taste. |
| Pipe rack | 2 I-beams + 1 plate → 6 single saddles, double saddles or ceiling hangers | Floor, wall or roof mount. Adjacent faces line up with pipe center. Leave crossing clearance. |
| Walkways | 3 Metal Grating + rod → 6 grated decks, corner landings or grated stairs | Walkable tops, cutout mesh, no visible z-fighting against full flooring. |
| Access | 2 rods + orange dye → 8 safety rails, hinged gates or cage ladders | Rails join at corners. Gate opens by hand or redstone. Ladder climbs on the marked face with a clear exit. |
| Edge kit | plate + orange dye → 8 kick plates, chevron strips or corner guards | Thin edge or wall trim. Keep outside the collision path of a stair or valve. |
| Lighting | 2 lanterns + 2 iron bars → 2 caged lamps or hooded wall lights | Hanging or side mount. Vanilla light level 12. Redstone suppresses. Preserve the directional hood silhouette without shader assumptions. |
| Callouts | 2 signs + orange dye → 4 number plates, flow arrows or bay signs | Rotate arrow by use. Cycle fixed numbers 01–16, port letters or a small set of line icons. Use ordinary signs for free text. |
| Surface | 4 Asphalt + white or orange dye → 4 edge, stripe, crossing or parking tiles | Orient on placement. Roads have no required speed benefit. Ordinary terrain works. |
| Service edge | 2 plates + iron bars → 4 drain grates, trench covers or drip pans | Shallow drain illusion and stepped curb variants. No hidden spill inventory. |
| Yard furniture | 1 Formed Case + rod → 2 hose reels, closed tool lockers, cable spools or blind flanges | Hang beside bays or cap an unused decorative run. Give false flanges a solid disk without a port stamp. |
| Instrument trim | glass + plate → 4 blank panel plates, conduit covers or label frames | Frame a real gauge or an adjacent Electrical Status Indicator. No moving fake needles. |

A small owner can put a numbered stake, two rails and a lamp beside one well. A larger yard can repeat saddle bays across a river, run two levels of grated galleries, bring the silo gauge down to an operator shelter and mark buried crossings at the road. Keep navigation possible with vanilla blocks and all cosmetic recipes disabled.

## Order sheet

One operation per row or stated alternative. Amounts in mB unless counted as items. Time in loaded ticks at full FE/t. FE is the exact job cost. Lower delivery advances by actual paid FE. Split and mix jobs need all inputs and room in every output. Order numbers here are guide references. Give data stable descriptive IDs independent of sort order.

| Build and station | Inputs | Committed result | FE/t × ticks | FE |
| --- | --- | --- | ---: | ---: |
| C1 Field Still, raw | 1,000 Crude Oil + heat | 400 Field Oil + 600 Bottoms | 24 × 240 | 5,760 |
| C2 Grease Mill, bearings | 200 Bottoms | 2 Bearing Grease + 100 Bitumen | 16 × 40 | 640 |
| C2 Grease Mill, paving | 100 Bottoms | 100 Bitumen | 16 × 20 | 320 |
| C2 Grease Mill, road | 100 Bitumen + 2 gravel | 4 Asphalt | 16 × 20 | 320 |
| C2 Grease Mill, pack or unpack | 1,000 Bitumen or 1 Bitumen Bale | 1 Bale or 1,000 Bitumen respectively | 16 × 20 | 320 |
| C3 Separator | 1,000 Crude Oil | 800 Settled Oil + 200 Wet Gas | 32 × 80 | 2,560 |
| C3 Gas Dresser | 200 Wet Gas | 150 Industrial Gas + 50 Condensate | 24 × 60 | 1,440 |
| C3 Field Still, settled | 800 Settled Oil + heat | 400 Field Oil + 400 Bottoms | 24 × 200 | 4,800 |
| C3 Blend Drum, small | 50 Condensate + 50 Field Oil | 100 Feedstock | 32 × 40 | 1,280 |
| C3 Materials Processor, rigid or resilient | 100 Feedstock | 2 Polymer **or** 2 Synthetic Rubber | 16 × 40 | 640 |
| C4 Fractionating Tower | 800 Settled Oil + heat | 250 Naphtha + 350 Field Oil + 200 Bottoms | 64 × 100 | 6,400 |
| C4 Blend Drum, road or materials | 250 Naphtha + 50 Field Oil | 300 Motor Fuel **or** 300 Feedstock | 32 × 80 | 2,560 |
| C4 Materials Processor, liner | 250 Naphtha + 2 Polymer | 2 Conversion Liners | 16 × 80 | 1,280 |
| C5 Residue Converter, return or gas | 200 Bottoms + 50 Condensate | 250 Naphtha **or** 250 Industrial Gas | 48 × 100 | 4,800 |
| C5 Residue Converter, carbon | 200 Bottoms + 50 Condensate | 200 Industrial Gas + 1 Carbon Insert | 48 × 100 | 4,800 |
| C5 Blend Drum with bulk head | 250 Naphtha + 350 Field Oil | 600 Station Oil | 32 × 80 | 2,560 |

**Heat** spends exactly one charcoal or 25 mB Industrial Gas per heated order. Select charcoal, gas or gas first with charcoal fallback. Default charcoal for first use. Latch and spend one source at first payment. No gas from that controller's uncommitted work, free heater by adjacency or FE rebate. Gas first checks local stock only. A C3 dresser can actually finish before the still. Divert 25 from its 150 before enabling generation. Old Coal Generators and Boilers retain their own rules.

A pair of grease items embodies 100 mB, a Carbon Insert 50, a molded pair 100, a liner pair the added 250 plus its Polymer, and four road blocks 100 plus gravel. These are irreversible sinks. The stackable Bale (16 per stack) is the sole reversible solid oil store. Packing adds no fluid. A dedicated mill in pack mode saves a player from unloading the road line. To unpack, clear the fluid output and select the reverse order. Never unpack a partial unit. Leave the can as the answer to a small remainder. No potential chain back from items or FE to crude.

### Four useful settings for the same yard

Each row starts with one fresh 1,000 mB. Figures assume gas heat once, with primed stock, and no generator draw yet. Columns show **remaining** stock after intermediates are spent. All rows sum to 975 plus the 25 heat debit. The player can sketch the plan by following the arrows. These are layouts, with independent orders and local stops. There is no factory-wide transaction.

| Job | Drum and converter choices | Gas | Motor Fuel | Field Oil | Feedstock | Bottoms | Station Oil |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| First seals, C3 | Settled still and small blend | 125 | 0 | 350 | 100 | 400 | 0 |
| Builder, C4 | Tower, materials and small blend | 125 | 0 | 250 | 400 | 200 | 0 |
| Depot, C5 | Return, two road blends | 125 | 600 | 250 | 0 | 0 | 0 |
| Base load, C5–6 | Gas conversion and bulk head | 375 | 0 | 0 | 0 | 0 | 600 |

The builder gets eight molded parts if all feed goes to molding. For a mixed delivery replace its materials order with road and retain the small blend. For a rotor run substitute carbon for gas conversion, losing 50 gas. Two road orders take 160 drum ticks. Use two drums if provisioning more often than that. Field Oil and Motor Fuel cannot stand in for Station Oil. The station trades portable stock and the output of a whole drum for simple sustained operation.

**Handling a full branch.** Give the tower fixed local tanks. At 4,000 mB each without drains, B holds eleven lots of Field Oil (3,850). The next order needs another 200 mB of space there. Report this even if A has room. A single connection to the road drum removes only 50 per order. Feed the engine, open an alternate takeoff to a receiving tank or dedicate another branch to power. A running order never changes outputs because a downstream tank filled. A completed upstream batch can sit locally. Limit new starts when the local outlet cannot hold one whole next lot. Closing the asphalt line need never void a product.

**A dependable power layout.** Dedicate a bulk drum and a gas converter. Keep both after the split, with one tank per output. Use a Priority Valve set to reserve the heater supply before gas dispatch. One tank serves the Station Diesel, another the turbine. For automatic sharing, connect the Load Governor to both sets and use one common output for production and utilities. Otherwise match long-run draws to production or allow a full store to pause its producer. For variable demand keep engines on separate loads with bank headroom. When one load is permanently absent, use the return route and store service stock, or stop. No disposal valve, automatic deletion, gas vent or infinite sink. For unattended mixed use, put a second drum on a priority branch with bounded inputs. When its Motor Fuel outlet backs up, it can still hold some feed. Prime both sides or isolate and drain that branch when changing allocations. A selector does not promise exact ratios across machines.

## Local service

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

## Petroleum power budgets

Calculate at nominal 20 TPS and loaded machinery. Track accepted FE separately from nameplate rate and account for fuel credit, reserve and byproducts. Compare [FirstOilTest](../src/gameTest/java/exora/industry/FirstOilTest.java) with [DistrictDutyTest](../src/gameTest/java/exora/industry/DistrictDutyTest.java).

**Start from cold.** Precharge the scanner separately. On a full 32,000 FE Level I bank protect 8,000, isolate other loads, pump exactly 1,000 mB and stop. Transfer by can or direct push. Start the raw Field Still with one charcoal. All stages fit the 64 FE/t bank and a 32 FE/t local line individually. A lone 24 FE/t Coal Generator can instead run them sequentially. Allow one-tick intake and transport delays independently of work.

| Site | Loaded ticks at full pump rate | Pump FE | With still (5,760 FE) | Left above reserve |
| --- | ---: | ---: | ---: | ---: |
| Low | 500 | 8,000 | 13,760 | 10,240 |
| Standard | 250 | 5,000 | 10,760 | 13,240 |
| Rich | 167 | 4,008 | 9,768 | 14,232 |

The last partial stroke costs a tick. A low start yields 400 × 80 = 32,000 FE over 400 loaded ticks at full Field Engine draw, leaving 18,240 FE after the above work and 600 Bottoms in stock. It also spent charcoal worth 9,600 FE in the Coal Generator or up to 51,200 gross FE with two steam engines at full use. Keep steam valuable. Field power is portable and makes the next material possible. Covering the 104,160 FE starter fabrication from low starts alone takes six lots before counting engine construction, charcoal, bearings or walking time. Do not tune this as free energy.

**What each expansion buys.** On a standard well include one paid transfer of 1,000 and 5,000 extraction FE in each example. Include 25 gas for heat before generation, no charcoal. Use the [order sheet](#order-sheet). Values below include only the jobs named, no charge service, unlisted line lifts or accessory loads. Stock left in stores has no FE credit in these sums.

| Layout per 1,000 | Production FE including well and lift | Gross FE applied | Net FE and limits |
| --- | ---: | ---: | --- |
| C3 first seals, one mold | 6,000 + 2,560 + 1,440 + 4,800 + 1,280 + 640 = 16,720 | 125 gas × 160 + 350 Field Oil × 80 = 48,000 | 31,280. Store 400 Bottoms. Gas alone yields just 3,280 net. This is a useful local supply and material line. |
| C4 mixed depot, small mold plus road | 6,000 + 2,560 + 1,440 + 6,400 + 2,560 + 1,280 + 640 = 20,880 | 125 gas × 160 + 250 Field Oil × 80 + 300 Motor Fuel × 128 = 78,400 | 57,520. Keep 200 Bottoms. Reserve the road fill instead and net falls to 19,120. |
| C5 base load | 6,000 + 2,560 + 1,440 + 6,400 + 2,560 + 4,800 = 23,760 | 375 gas × 160 + 600 Station Oil × 96 = 117,600 | 93,840. One Gas Engine takes 375 ticks and one Diesel 300. Their ideal joint average is 250.24 net FE/t at a 375-tick period. |
| C6 base load | Same 23,760 | 375 gas × 192 + 600 Station Oil × 96 = 129,600 | 105,840. Turbine takes 187.5 ticks on average, Diesel still takes 300. One pair tops out at 352.8 net FE/t on a 300-tick period here. |

C6 assumes independent feeders. At low flow, 129,600 − 26,760 = 102,840 per 500 ticks, **205.68 net FE/t**. At rich flow the same single Diesel caps the pair at (129,600 − 22,768) / 300 ≈ **356.11**. Adding another pump to that site does nothing. Sending every drop of gas to one turbine at full output takes 2,000 / 375 ≈ 5.33 mB/t crude and makes 3.2 mB/t Station Oil. A standard well and one Diesel cannot sustain this. Bring in another field and another liquid load or slow the turbine. Two parallel standard home lines at one lot each per 300 ticks need 6.67 mB/t combined, beyond even one rich site. This is a reason to cross the river.

**Optional paired dispatch.** A Load Governor lets the entire shop draw from both fuels without a human matching loads. Put it between two **isolated** generator runs and one trunk. Left receives gas-derived FE, right receives Diesel FE. No direct bypass, other loads or banks on those input runs in matched mode. Select Engine pair (60,000:57,600 = **25:24**) or the **5:4** setting (72,000:57,600, one turbine feeder and a Station Diesel). The governor enforces a draw ratio between its own two real FE stores. It cannot detect the origin of third-party FE. Give the face two needles, an engraved ratio wheel, a mechanical override and a centered balance tick that advances only on accepted export.

Use independent 4,096 FE input buffers rated 192 per tick each and one 256 output. For a ratio p:q, over every p+q accepted FE charge p to the left and q to the right. With saved remainder r initially zero, a draw d costs floor((r + p × d)/(p + q)) from the left and the rest from the right. Save (r + p × d) modulo (p + q) on actual acceptance. Offer only the largest prefix affordable by both stores. Thus even repeated one-FE draws converge without losing energy. For 900 FE at 5:4 expect 500 and 400. A 152 FE/t mixed load at that ratio averages about 84.44 and 67.56 FE/t. Charging and plant work on that same output follow the same split. Both generators replenish only their own buffer, so after priming, the two demands track the production ratio within bounded stock and credit. Keep the heater's priority and sufficient working stocks on both branches. Isolate startup loads until primed.

When one side is dry, matched mode holds at the first unaffordable debit. A manual single-side override can restart the shop, explicitly trading balance for availability. Preserve the other store and remainder. Change ratio only with output held and begin a new accounting window. Persist both stores and protect them on dismantle. This is a local meter and distributor with one shared trunk ceiling. Larger plants use independent branches or another matched pair. Pack changes to fuel or conversion values must supply matching weights or disable the preset with a warning.

**Distribution.** The 256 FE/t Industrial Trunk, Industrial Meter and closed Feeder Breaker share the same per-node rules as the existing grid. Remaining allowance on the narrowest section wins. Retain the 256-conductor search bound. A common trunk cannot carry both 192 outlets at full rate. An old meter reduces a branch to 128. A reinforced spur for a 48 FE/t bench remains sensible. Size the walk across the whole connected component, including side branches. Use independent feeds or directional storage boundaries, never cable loops for extra allowance.

Use Level II as an optional buffer from C4. A full 256,000 bank with 64,000 protected supports 152 FE/t for 1,263 full ticks (63.15 s) with 24 usable FE left. Shared 256 throughput includes both directions and trays. At 192 discharge only 64 remains. A 64,000 pack needs 500 ticks at a full 128 dock. The Reserve Relay calls for generation below ¼ of **usable** charge and releases above ¾, holding state between. On missing input indicate unavailable and leave the restart branch operable by hand. Keep an isolated coal or steam line, a can and charcoal, or enough stored FE for a cold start. A power cut never needs a powered switch to repair.

## Verification

The regular petroleum check covers installed orders. The optional `--compare-study` flag replays an unshipped four-product calculation for comparison only. Exclude those figures from balancing and operating instructions.

Compare [recipe reachability](../tools/check_progression.py) and [finite costs](../tools/check_petroleum.py) against actual packs. Keep the [gas order fixture](../src/gameTest/resources/exora/gas_orders.json) aligned with [GasRecipe](../src/main/java/exora/industry/GasRecipe.java) and [GasContractTest](../src/gameTest/java/exora/industry/GasContractTest.java). For field changes, replay the relevant stage test, then check these boundaries.

- Start on an explored world with ordinary electrical gear. Include negative coordinates, a constrained border, paired heads, competing operators, disabled profiles and a grade revision.
- Try an overfill, blocked co-product, lost port, changed recipe and interrupted final payment. Recover a sealed controller once. Reconcile exact stacks, mB, spent heat, FE, credit and all pending stock.
- Measure sustained loads with full and empty buffers, no demand, one isolated feeder and a cold restart. Compare actual debits with nominal rates. Distinguish steady operation from a short burst. Check simulation range before attributing a stall to transfer capacity.

## Operating the integrated refinery

The preceding stage sheets, [machine bills](#machine-bills-and-connections), [order sheet](#order-sheet) and [local service limits](#local-service) specify the installed process. Use these flows to commission it. The operations panel, integration work and extensions below are proposals. Quantities show separate uses of shared stock.

~~~text
II survey + A4 → C1 pump → 1,000 crude
   raw still + heat ─────→ 400 Field Oil → Field Engine or reserve can
                        └→ 600 Bottoms → C2 mill → grease → Journal Bearings
                                                 └→ Bitumen → asphalt / bale
   OR C3 Separator ──────→ 800 Settled Oil → settled still OR C4 tower
                        └→ 200 Wet Gas → dresser → 150 Industrial Gas → heat first
                                                 └→ 50 Condensate
   50 Condensate + 50 Field Oil → 100 Feedstock → 2 Polymer OR 2 Synthetic Rubber
                          → lined fittings + rings → first tower and higher-flow headers
~~~

~~~text
C4 tower (800 + heat) → A 250 Naphtha ┬ + 50 Field Oil → 300 Motor Fuel OR Feedstock
                                      ├ + 2 Polymer → 2 liners → C5 converter
                                      └ + 350 Field Oil → 600 Station Oil with bulk head
                       → B 350 Field Oil → blends / generator / restart reserve
                       → D 200 Bottoms + 50 Condensate → choose one conversion
                         250 Naphtha | 250 gas | 200 gas + Carbon Insert
two Carbon Inserts + axle stock + bearings + rods → C6 rotor → turbine feeders E and F
~~~

**Three real decisions.** A raw start buys bearings while bypassing gas handling. The first separated barrel should feed the settled still and a small mold before the tower exists. Once the tower works, a depot operator takes Road and keeps 300 Field Oil for other uses. A power operator spends the entire B cut on Station Oil. Neither may count that same A cut toward liners. Making carbon displaces 50 mB of potential gas per conversion. Measure turbine demand before scheduling more inserts.

| Stage | Commission by hand, then improve | Diagnostic and recovery acceptance |
| --- | --- | --- |
| III-C1 | Compare a nearby low well with a rich site across water. Record scanner fix, grade, same-cell head position, grant and FE per lot. Use the one-lot stop first. | Distinguish a dry buffer, shared grant limit and bad footing. Two heads share the site allowance. Stop after the last partial stroke. No unloaded or offline extraction. |
| III-C2 | Use the first mill run for bearings. Compare cans with a 16,000 mB tank and 32 mB/t line. Add a paid lift only for an additional run. | Probe upstream acceptance, shared line allowance and receiving space separately. Isolate and drain valves, station and receivers before retagging. A missing chunk shows unknown flow. |
| III-C3 | Reserve 25 gas per planned heated order. Choose rubber before spending the last feed on a rigid order if seals are short. Keep separate condensate access. | A full wet outlet blocks separation. Display the missing volume and actual grade. Switch from raw only after emptying recovery. Restore charcoal without drawing a partial gas fee. |
| III-C4 | Trace inlet, heater, every fitting and A/B/D from the aisle. Start one lot on earlier FE, then fit the industrial feeder. | With B at 3,850/4,000 require 200 mB more room. Freeing D alone must leave the same blocker. Verify the 39,760 FE flight manifest under the independent assumptions above. |
| III-C5 | Store two liners before consuming the next light cut. Choose carbon twice, then return to gas. Use bulk mode only with a primed Station Oil receiver. | Running terms survive a downstream change. Cancellation restores each unspent feed into the right recovery path. Retain hardware on blocked insert pickup. |
| III-C6 | Make separate shop and utility branches, then shed vehicle charging. Keep service and start power outside the failed run. | Isolate E with F loaded, test both relay boundaries, cold restart and backpressure. Never bill unused nameplate FE or silently consume reserve. |

### Refinery management

Mount a proposed **Shift Board** (Industrial Meter, Tank Switch, control and glass, 3,840 FE at the bench). Bind up to eight nearby permitted instruments by touching each with a Field Meter, then the board. Trial one sample/second while loaded within 16 blocks, 2 FE/t. The board is passive monitoring. Its row selects the matching physical instrument in a plan overlay. Existing local menus, comparators and valves remain sufficient without it. Provide the same observations to authorized B6 subscriptions.

~~~text
TOWER 02       waiting / 0 of 6,400 FE           heat ready
A light       0 / 4,000       next +250           road blend
B field   3,850 / 4,000       next +350           free 200 more
D heavy     400 / 4,000       next +200           mill held
[Locate B] [Show route] [Recovery]                 sample age 6 t
~~~

Treat this as a **next-lot** capacity warning before work begins. Distinguish already committed free space from physical fill. Age data after two missed samples. Revoke access immediately. Collapse paired faces by controller identity. Never let a stale route allocate feed. Reuse FieldPlan orientation and FieldScreen symbols for physical side, menu and guide. Show loading, no grade match, throttled, held, disconnected and unknown separately.

A B4 adapter may **quote** a compatible current recipe, request a single admitted lot and observe its token. Use fitted intakes for charcoal or Polymer and outputs for mold pairs or inserts. Exact fluids enter and leave through actual grade-compatible faces. A tank observation is never a reserved lot. If a controller cannot bind all inputs and receipts safely, restrict it to monitoring and ordinary filtered collection. A recipe change invalidates only unpaid work. Stop accepting new work after hold, permission loss or controller replacement. Preserve FieldSave recovery and operator review of sealed installations. No virtual bucket bridge.

### Power, outage and expansion

~~~text
coal / steam / protected starter → pump + heater supply + first feed
Field Engine → isolated start spur          Gas Engine / Motor Generator → local load
gas turbine E → breaker → industrial meter ─┐
Station Diesel → separate governor input ──┴→ governed shop → bank → controlled service
gas turbine F → independent meter → utilities            reserve relay → standby call
~~~

A proposed **section substation** is a labeled installation of existing trunk, breakers, meters, protected bank and relay. It adds no FE or conductor rating. Label each feeder with the narrowest segment. Meter demand before combining loads. Cut decorative loads and noncritical charging first, then discretionary orders. Preserve heat stock, controls and a starter. For black start, isolate the shortfall, verify the independent Field Oil can and heater supply, run one lot, prime gas and only then reconnect branches one at a time. Compare manual and [automatic restart](#automatic-standby-and-recovery). A combined rating never overrules the 256 FE/t trunk.

II remains the portable commissioning and fallback shop. C makes steady district output contingent on real co-product space. V adds protected generation and monitoring, VI adds sustained high draw and precision loads. Use rated interfaces at each boundary. No inferred voltage conversion or unmetered emergency line. Preserve an independent black start for each site.

**Extensions after the six gates.** Add a lubricant service kit (two Bearing Grease and a Lined Case at A4, 960 FE) for worn industrial couplers. Offer a sealed carbon service brush (Carbon Insert and two contacts, 960 FE) for damaged high-duty drives. The repair bay consumes one per corresponding fault and returns the empty case where applicable. Mark a hauler lane with four Asphalt and dye at the grid for four marked surfaces. Painted routing helps players park without creating a road requirement. None of these products can be converted back to fuel. Compare the same freight shift with field spares and a staffed garage.
