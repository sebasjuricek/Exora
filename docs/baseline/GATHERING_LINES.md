# Age III B2 · Gathering lines

[Slice 4](ROADMAP.md#mechanized-b-delivery-plan) starts with the 600 mB of Still Bottoms left by [First oil](FIRST_OIL.md). The first can pays for six tins of Bearing Grease and leaves enough Bitumen for twelve blocks of road. Build a pipeline to a second yard, isolate a branch and keep a reserve at the far end.

![Transfer Station, Stop Valve and Flow Meter operating alongside the first oil works](../images/gathering-lines.png)

## Make the first pair without add-ons

1. At the Assembly Bench combine a Steel Frame, Electric Motor, two Iron Pressed Plates and a Basic Circuit for **2,880 FE**. Place the Grease Mill over an FE connection. Stand at the roller ends. Left and right below are yours when looking at this face.
2. Select **Bearings**, **Repeat** and **Deposit**. Put a can of Still Bottoms in the orange slot. Alternatively pipe Bottoms into the left side. The top accepts item feed. Clear the chute at lower left by hand or extract from the right side. Bitumen goes to A at the back. Use **Fill A** to collect it in the emptied can.
3. Run three lots. Take two grease, two Steel Rods and one Formed Case to the Assembly Bench for **two Journal Bearings at 1,920 FE**. The bearings stay installed. There is no recurring grease bill.
4. Stop after the current order. Select **Road** with the inlet empty, deposit the Bitumen and put six gravel in the upper right slot. Switch back to Repeat. Lay the twelve Asphalt blocks along the service aisle. For longer trips use Pack and Unpack instead. Sixteen bales carry a full Storage Tank.

![Grease Mill with twin rolls, left Bottoms line and right chute](../images/grease-mill.png)

| Order | Feed | Chute | Rear A | Default cost at 16 FE/t |
| --- | --- | --- | --- | --- |
| Bearings | 200 mB Bottoms | 2 Bearing Grease | 100 mB Bitumen | 640 FE in 40 ticks |
| Paving | 100 mB Bottoms | — | 100 mB Bitumen | 320 FE in 20 ticks |
| Road | 100 mB Bitumen and 2 gravel | 4 Asphalt | — | 320 FE in 20 ticks |
| Pack | 1,000 mB Bitumen | 1 Bitumen Bale | — | 320 FE in 20 ticks |
| Unpack | 1 Bitumen Bale | — | 1,000 mB Bitumen | 320 FE in 20 ticks |

The inlet holds 2,000 mB and A holds 4,000 mB. Both outputs need room for the selected lot. Open **Ports** for quantities and connections. JEI opens from the progress bar when installed. Patchouli adds *Grease and paving*, *Span a valley* and *Valves and crossings* to the Mechanized chapter.

![Bearing order in progress with fourteen tins already collected in the chute](../images/grease-mill-panel.png)

## Span a valley

Make sixteen Line Pipe blanks from two Iron Pressed Plates flanking a Steel Rod. Mark each at a stonecutter for Crude Oil, Field Oil, Still Bottoms or Bitumen. The cutter can strip a detached length back to a blank. The cream band and four paving tiles mark Bitumen. See [fitting bills](catalog/petroleum.md#field-pipe-and-station-fittings).

- **Free transfer.** Eleven batches supply 176 lengths. Run 96 to the back of a Storage Tank. Set it to **Send**. Run the other 80 from the front to a receiver. Keep the runs physically separate. Count every connected pipe including rises and tees. The limit is 128 per span. A fitting or tank ends a span. A standard well at 4 mB/t takes 200 seconds to fill an empty 16,000 mB tank with no drain.
- **Paid pull.** Assemble one Journal Bearing, Electric Motor, Basic Circuit and two Iron Pressed Plates for 2,880 FE. Switch the tank to **Passive** and attach the Transfer Station directly to its outlet. The station faces downstream, takes FE underneath and also accepts pushes at the back. It cannot draw through dry pipe. Choose continuous, 1,000 or 4,000 mB. Use **Again** when a parcel finishes.
- **Cost.** Each mB lifted from intake to delivery costs 1 FE. At most 16 mB move per tick between the two 2,000 mB tanks. Each tank allows 64 mB of external access per tick. A full delivery tank stops lift. Paid stock can keep leaving through a hold or after restart. Lift counts the current run. Out counts actual discharge since selecting this grade. In the panel below, 4,576 lifted minus 2,592 delivered leaves 1,984 mB ready.
- **Rate.** One native sender offers once in four ticks. Each Line Pipe allows 32 mB per tick shared across paths, so the single-sender ceiling through pipe is 8 mB/t. A larger buffer buys time. Separate runs can relieve a shared bottleneck.

![Transfer Station showing the intake, delivery balance and lift ledger](../images/transfer-station-panel.png)

## Isolate and diagnose

Face the orange arrow downstream. Choose **Grade** while empty. Each inline chamber holds 250 mB, shares 128 mB/t of combined external access and offers at most 64 mB per push. A fill never forwards fluid recursively.

| Device | Field check |
| --- | --- |
| Stop Valve | Empty-hand use closes both ports. Redstone forces closure. Sneak-use opens settings. Hold and Drain recovers trapped stock into a can. |
| Check Valve | Only the rear admits fluid. The front permits collection. |
| Priority Valve | Feed the rear. Left receives first by default. Swap hands in the panel. The second outlet can use only surplus above 0, 25 or 100 mB. Close the primary receiver to test this. |
| Line Crossing | Rear to front and right to left have independent chambers, grades and budgets. Select the axis before changing grade or servicing a chamber. |
| Tank Switch | Place against a Storage Tank facing away. Call low emits 15 at the front at or below 4,000 mB and clears at or above 12,000. It remembers its state in between. Call high inverts the output. A missing tank gives no signal. |
| Flow Meter | Read actual discharge over the last 20 and 200 completed ticks. Check the downstream pipe count and X, Y, Z offset to the first boundary. With no intervening pipe the next fitting is one block away. |

![Flow Meter discharging eight mB per tick into the adjacent fitting](../images/flow-meter-panel.png)

If flow stops, inspect the first meter with stock. Open the next valve, check the grade and inlet direction, or make room at the receiver. Split long runs before node 129. Load the whole route together. A gap leaves fluid with its last owner. A still-loaded side branch may continue receiving.

## Ownership and packs

The server owns orders and all balances. The placer or a server operator sets controls. **Hold** pauses work. **Stop after** finishes the paid job. **Return** while held moves reserved feed once to **Recover** and the lower right drawer. Paid FE stays spent. Drain a held inlet before changing grade. Occupied machines drop sealed under normal survival drops. Place one, inspect it and press **Run** before automation resumes. [Save rules](SAVE_COMPATIBILITY.md#proposed-petroleum-saves)

[Mill recipes](../../src/main/resources/data/exora/recipe/grease_mill) declare the fixed conversion, positive energy and rate from 1 to 16. The stable order ID fixes quantities and products, including both directions of packing. Changes apply to future orders. A paid order keeps its saved terms. A station holds an unexpected external drain receipt separately and stops intake. Disconnect the provider and extract the receipt from above while held. An external handler that lies about its own mutations cannot be rolled back.

## Verification

- Built on Java 21, Minecraft 1.21.1 and NeoForge 21.1.268. All 96 dedicated GameTests passed in each CI configuration, with optional mods absent, GeckoLib alone, and GeckoLib with JEI and Patchouli. [Gathering tests](../../src/gameTest/java/exora/industry/GatheringTest.java) extend the [First oil suite](../../src/gameTest/java/exora/industry/FirstOilTest.java).
- The tests cover all five orders, exact payment and restart, blocked outputs, cancellation, sealed recovery, stale ports, redstone, partial cans, occupied crafting inputs, crossed grades, priority floor and switch memory. A 128-node route moved stock, a 129th node blocked it and removal restored it. Two separate 96 and 80 pipe paths carried 320 mB with a sending tank. A closed branch retained a 1,000 mB parcel charged exactly 1,000 FE.
- The progression and petroleum audits covered 124 recipes, 37 industrial prerequisites and the [reference construction bill](catalog/petroleum.md) of 193,920 FE plus six grease. The meter, foundry and petroleum export checks passed, including 219 field exports.
- Ran the packaged mod with all three optional mods and a temporary local fixture in a creative flat world, seed 82556. Inspected machinery and panels at 1280 × 760. The fixture supplied stock and FE through sided capabilities. Screenshots above are from that run.
- **Live chunk check.** A Flow Meter at (1608, 101, 1608) sent 128 mB east through 127 pipes to a tank at (1736, 101, 1608). With both ends ticking, the fixture released its center ticket at chunk (104, 100). Once unavailable, a second 128 mB stayed in the meter for 40 ticks. The meter reported an unloaded edge after 39 visible nodes. Restoring access delivered exactly 256 mB total and left zero in the meter. Only the test fixture managed tickets.

Dedicated tests use simulated players. The survival checks cover recipes and working components. A timed playthrough, multi-player soak and release-scale benchmarks remain outside slice 4. The next planned project is [B3 · Gas house](ages/03-mechanized.md#six-builds-in-survival).
