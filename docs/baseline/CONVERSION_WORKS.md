# Age III B5 · Conversion Works

[Tower Yard](TOWER_YARD.md) leaves two small streams after each barrel. Bring the tower’s 200 mB Still Bottoms and the dresser’s 50 mB Condensate together. Return buys a second road blend. Gas keeps the power plant supplied. Carbon diverts part of the gas yield into storage as a solid.

![A fitted Blend Drum beside the converter, governor and Station Diesel](../images/conversion-works.png)

## Build from the existing shop

Use the Materials Processor’s Liner order. Two Polymer, 250 mB Naphtha and 1,280 FE make two Conversion Liners. The full pair of machines and one drum fitting need five liners. Run the mold three times and keep the spare. Leave the early Grease Mill and small blend accessible for bearings and seals.

| Assembly Bench job | Parts | FE |
| --- | --- | ---: |
| Bulk Head | Conversion Liner, Journal Bearing, Linear Actuator | 2,880 |
| Compression Block | 2 Conversion Liners, Drivetrain Assembly, 2 Seal Rings, Steel Frame | 4,800 |
| Residue Converter | Compression Block, 2 Steel Frames, Control Assembly, 2 Lined Cases | 5,760 |
| Station Diesel | Compression Block, 2 Steel Frames, Control Assembly, 4 Wound Coils | 5,760 |
| Load Governor | 2 Industrial Meters, Control Assembly, 2 Capacitors, Lined Case | 2,880 |

Make two Compression Blocks. The [construction audit](../../tools/check_petroleum.py) counts 200,800 FE in powered crafting for these installations and 44 Works Sections, starting with the fluid-derived stock and raw inputs in its report. That figure excludes the upstream plant, molding, fluid processing and yard wiring.

### Set the gate

Stand in the aisle. Read each [plan](catalog/petroleum.md#fixed-plans) left to right from the controller face. Use **Ports** to see the layers and first missing section. The slash separates the front and rear rows. All sections face the aisle.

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

Space for the complete result must be available before payment. Carbon needs room in the insert tray too. Its segment accounts for 50 mB of input. Keep two inserts for the [Turbine Rotor](POWER_DISTRICT.md). Use the other two orders for unattended runs.

![Carbon order with paid work, committed inserts and both feed balances](../images/converter-panel.png)

### Select a destination

**Road export.** Reserve 25 mB of dresser gas for tower heat. Combine the tower and Return cuts into 500 mB of Naphtha. Feed the drum’s left side and put Field Oil on the right. Run Road twice at 32 FE/t for 160 ticks total. Collect 600 mB Motor Fuel and keep 250 mB Field Oil and 125 mB Industrial Gas. The depot can stay on its existing Motor Fuel line.

**Station power.** Choose Gas on the converter. Stop the Blend Drum between jobs, clear any stock whose grade will change and put the Bulk Head beside the service can. Select Station. The drum spends 2,560 FE over 80 full-rate ticks to turn 250 mB Naphtha and 350 mB Field Oil into 600 mB Station Oil. Cut a Line or Header blank to the piston mark. The earlier Small, Road and Bulk orders remain available. The fitting stays in the drum until removed.

Feed Station Oil at 1 on the Diesel. Connect its front E terminal to the load. Each mB buys 96 FE. A full blend supplies 192 FE/t for 300 ticks. The Gas Engine spends the other 375 mB of gas over 375 ticks at 160 FE/t. The pair yields 117,600 FE gross. Subtract 6,000 for a standard lift, 2,560 for separation, 1,440 for dressing, 6,400 for the tower, 4,800 for conversion and 2,560 for blending. **93,840 FE** remain before optional transfer, charging and utility loads.

![Station Diesel with guarded rods and industrial trunk](../images/station-diesel.png)

### Share the shop load

Keep the heater supply ahead of the Gas Engine with a Priority Valve. Connect the Gas Engine to the governor’s left from the aisle, Diesel to its right. Give each a dedicated feeder. Keep banks and consumers on the common rear output. Each input takes up to 192 FE/t into its own 4,096 FE store. Prime both before engaging **Matched**. All rear pulls and pushes share 256 FE/t.

Use **25:24** for this pair. The governor tracks [fractional shares](systems/energy.md#petroleum-power-budgets) across actual deliveries. A dry side stops export at the first unpaid share. Use Left only or Right only to restart while preserving the carry. Hold output to change the ratio and begin a new accounting window. Use 5:4 for one [turbine feeder](POWER_DISTRICT.md) and a Station Diesel.

![Live governor reading both stores, carry and actual export](../images/load-governor.png)

## Ownership and packs

- The existing FieldUnit owns every tank, tray and reservation. The [four process files](../../src/main/resources/data/exora/recipe/conversion_works) use the gas processing serializer. A paid order retains its terms across reloads. The head locks during work. Hold and refund to recover the two feeds separately. Paid FE stays spent.
- A broken section interrupts work. A dismantled controller seals stock for review, including recovered inputs, fitted hardware, committed inserts or generator credit. [Save notes](SAVE_COMPATIBILITY.md#conversion-works).
- The governor measures FE at its own terminals. It cannot verify fuel origin on an external network. Changes to the standard separation, dressing, tower, gas conversion or station blend quantities, or the gas fuel value, disable matched export with a calibration warning. Manual dispatch remains available.
- [JEI](../images/conversion-jei.png) shows process quantities, sections, the reusable head, the Carbon co-product and Diesel service. [Patchouli](../images/conversion-guide.png) adds Conversion Works and Station power. The gameplay path requires neither mod.

## Asset sources

Run `python art/petroleum/generate.py --check` with Pillow 13 for the [geometry, finishes and instrument faces](../../art/petroleum/conversion_works.py). Run `python art/petroleum/works_audio.py --check` for the original mono gate and Diesel sounds. Omit `--check` to regenerate. The audio export used CPython 3.13, NumPy 2.5.5 and SoundFile 0.14.0 with its bundled libsndfile on Windows. The audio tools are build-time only. The renderer uses the existing paid-progress, settlement and accepted-output samples. Motion can be reduced in Minecraft.

## Verification

- [Eight B5 GameTests](../../src/gameTest/java/exora/industry/ConversionWorksTest.java) cover liner molding and bench assembly, rotated ports, blocked outputs, both refunds, reload before commit, two Road orders, the station lot and concurrent generation, sealed fitting and Diesel credit, irregular paired loads, dry restart, held ratio changes and 900 single-FE draws. The paired fixture places both real E terminals against the governor.
- Build and audits passed. All 120 required tests passed in each local configuration with GeckoLib omitted, with default dependencies and with JEI and Patchouli enabled.
- The packaged JAR ran in Minecraft 1.21.1 with NeoForge, GeckoLib, JEI and Patchouli. A creative inspection yard exercised moving machinery, the live menus, port diagram, recipe viewer and guide. The screenshots show a supplied demonstration yard. The GameTests measure production and energy separately from the screenshot setup.
- No timed survival playthrough, live multiplayer session or release-scale district benchmark was performed. See [district commissioning](POWER_DISTRICT.md) for the next slice.
