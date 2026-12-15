# Age III B3 · Gas House

The Gas House adds a second route through the [first still](FIRST_OIL.md). Keep the starter plant working while you add a Separator, a Gas Dresser and a pair of molding machines. Gas can replace charcoal at the Heater Box or run the new engine. Two separated barrels give enough feedstock for one order of each material.

![Separator and Gas Dresser behind a working Blend Drum and Materials Processor](images/gas-house.png)

## Build around the still

Use the [Gathering lines](GATHERING_LINES.md) Grease Mill to make the first six grease from 600 mB of Still Bottoms. Fit Journal Bearings at the Assembly Bench. With the Transfer Station, Separator, dresser and drum built, one of those six bearings remains. Mill another 200 mB of the first settled run's Bottoms for the last pair. The Gas Engine needs two. The [catalog](catalog/petroleum.md#fixed-plans) lists the full section plans and bills. The five new production controllers each cost 2,880 FE to assemble in addition to their components.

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

## First seals

After one mold order the yard holds 125 mB Industrial Gas, 350 Field Oil, 400 Still Bottoms and two molded parts. Gas alone buys 20,000 FE. Processing took 10,720 FE after lifting. With the [energy budget](systems/energy.md#petroleum-power-budgets)'s 6,000 FE allowance for lifting, the gas covers all work with 3,280 FE left. Burning the remaining Field Oil separately would add 28,000 FE.

Collect the first product before changing dies. Two rubber and a Steel Rod make four Seal Rings. Two Polymer and two Formed Cases give two Lined Cases. Polymer also offers a second insulation recipe for eight cables. Keep paper and string available until the first mold completes.

**Move and store the surplus.** At the Assembly Bench combine 16 Line Pipe blanks with two Seal Rings and a pressed plate for 16 Header blanks. Mark or strip the grade at the stonecutter. Header nodes share 64 mB/t, Line nodes share 32 and every connected span still stops at 128 nodes. The Storage Silo takes 31 sections. Select one grade while empty, fill at front left and drain at rear center. Automatic Send leaves 0, 32,000, 64,000 or 96,000 mB in the 128,000 mB store. A Tank Switch reads the controller.

## Ownership and packs

- The server owns stocks, power, the selected order and its serial. The existing tank exchange checks every participating delta before applying any. A full gas or liquid outlet blocks the split. A full tray blocks the mold. Nothing vents.
- The first paid tick reserves feed. The final payment commits all products. **Hold** pauses a job. **Return** places reserved feed in recovery. Drain the drum's two returns separately with Recover and Recover 02. Breaking a controller seals outstanding stock for held review. Spent work and heat stay spent. See [save compatibility](SAVE_COMPATIBILITY.md#gas-house).
- [Gas processing recipes](../src/main/resources/data/exora/recipe/gas_house) specify ordered, signed port amounts, total FE and a rate. Physical grades, directions, balance and die yields are checked. [Settled distillation](../src/main/resources/data/exora/recipe/settled_field_oil.json) shares the original codec and amount field. Reloaded terms apply to new work. The reserve profile accepts an optional `industrial_gas_fe` with a default of 160. Existing credit remains in FE.
- [Art masters and reproduction](ASSETS.md) cover the meshes, enamel marks, fluid sprites and moving parts. Motion follows paid work, committed output and accepted FE. Set Screen Effects to zero for fixed poses.

## Verification

- Java 21, NeoForge 21.1.268, Minecraft 1.21.1. Offline Gradle build passed. All 101 required GameTests passed in each configuration with GeckoLib absent, with the default dependencies and with JEI and Patchouli enabled.
- [GasHouseTest](../src/gameTest/java/exora/industry/GasHouseTest.java) covers the metered first barrel, both dies, rejected grades, both full split receivers, blocked items, section removal, saved work, 24/25 mB fallback, single recovery of both blend inputs, engine credit, late capability draws, legacy charcoal and the silo floor. The first barrel uses real headers to the still and dresser and measured capability transfers between the other ports.
- Both progression checks passed. The default graph reaches 169 recipes and 37 industrial prerequisites. The cumulative B3 construction bill is 340,640 FE, including the B1 and B2 baseline. All three export checks passed including 492 petroleum exports.
- Inspected the operating machinery, moving parts, controller screens, [gas heat](images/gas-heat.png), [molding](images/gas-mold.png), JEI recipe navigation and the [Patchouli chapter](images/gas-guide.png) in a temporary client world. The visual fixture supplies stock and FE through capabilities. The automated tests and audits cover resource balance and recipe reachability. A timed survival playthrough, live multi-user session and release-scale performance run remain outside this slice.

Next on the [roadmap](ROADMAP.md#mechanized-b-delivery-plan) is the B4 tower.
