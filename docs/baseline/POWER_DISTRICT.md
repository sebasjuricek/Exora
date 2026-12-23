# Age III B6 · Power District

A Gas Turbine Hall supplies **two independently switched 192 FE/t feeders**. A Reserve Relay can call an earlier engine when a bank runs low. Both are optional. The [Age IV stock list](#independent-age-iv-manifest) is available on one field with earlier power.

![Operating hall with two live feeders in front of the tower](../images/power-district.png)

## Build the hall

Start at [Conversion Works](CONVERSION_WORKS.md). Make two Carbon orders from 400 mB of Still Bottoms and 100 mB of Condensate in total. Keep space for 400 mB of Industrial Gas and take both Carbon Inserts. Switch the converter back to Gas for continuous power.

| Part | Survival recipe | Direct work |
| --- | --- | --- |
| Turbine Rotor | 2 Carbon Inserts, 2 Driven Axles, 2 Journal Bearings, 4 Steel Rods | Assembly Bench, 5,760 FE |
| Gas Turbine Hall | 4 Steel Frames, 2 Control Assemblies, 6 Wound Coils, 2 Lined Cases | Assembly Bench, 5,760 FE |
| 62 Works Sections | Six crafts of 2 Iron Pressed Plates and 1 Steel Rod give 72 | One per marked cell except C and R |
| Reserve Relay | Electrical Contact, plain Tank Switch, Electrical Contact across the top with a Basic Circuit centered below | Crafting table |

The [construction audit](../../tools/check_petroleum.py) prices one of each assembly, 62 sections and a relay at **134,560 FE** from its stock boundary. It takes Polymer, Bearing Grease and Carbon Inserts as stock. Include another 9,600 FE for the two Carbon orders if you need to make the inserts. The existing plants, their feeds and field wiring are separate.

Stand in the aisle and face every part toward you. Each row below runs left to right, starting with the front row. Leave the dots free. Place the controller at C, the physical rotor at R and a Works Section everywhere else marked, including E, F and 1.

```text
Floor     +1        +2        +3
E##C##F   #######   .#####.   .......
#######   ###R###   #######   .#####.
###1###   #######   .#####.   .......
```

The [Ports view](../images/turbine-plan.png) shows all four layers and the first fitting to check. A backwards rotor stops both alternators. Repair the part in place. The controller keeps its stock.

![Guarded four-wheel shaft and carbon journals](../images/turbine-shaft.png)

## Commission the feeders

1. Give the tower heater first claim on **25 mB of gas per order**. Feed Industrial Gas to the hall's rear 01 socket. Its inlet takes up to 32 mB/t into a 4,000 mB tank. A Service Can works for priming.
2. Put an Industrial Meter and a Feeder Breaker on each front terminal. Keep the two runs separate. With both loads accepting 192 FE/t, expect 384 FE/t total for 2 mB/t. An old meter caps its path at 128. A common Industrial Trunk carries 256 even with two sources.
3. Open E at the panel or trip its breaker. F can still give 192. Restore E, then try F. The two needles follow accepted output. The panel shows unused capacity for the same sample as both rows. Unused capacity on E cannot raise F's rating.
4. For a shared shop, put **one** turbine terminal on the Load Governor's left input and a Station Diesel on its right. Keep their input runs isolated. Hold output, choose **5:4**, release and prime both stores. Keep the other terminal off for a balanced fuel test. Use single-side override for a dry restart. Keep 25:24 for a Gas Engine pair.

| Both feeders under load | E isolated, F still under load |
| --- | --- |
| ![Both feeders at 192 FE/t and no unused capacity](../images/turbine-panel.png) | ![F at 192 FE/t with E off](../images/turbine-isolated.png) |

### Automatic standby and recovery

Place the [Reserve Relay](../images/reserve-relay.png) with its back touching a Level I or II bank. Aim its front at a generator in **Call** mode. Its flag and forward redstone signal turn on below ¼ of usable charge and turn off above ¾. At both marks and between them the saved decision holds. A bank with 256,000 FE capacity and 64,000 protected has 192,000 usable. The call begins below 112,000 total and ends above 208,000. Hold silences the signal. A missing bank reads disconnected and emits no signal.

Keep the starter's fuel and connection independent of the failed branch. For a cold tower, leave heater gas or charcoal and a can of Field Oil for the Field Engine. Draw down the bank until the relay calls, watch the first tower order settle and restore the pump spur, E and Diesel. Check both meters and wait for the bank to recover. For manual operation, silence the relay and select Stop with no redstone. Return the starter to Call afterward.

### Two fields and backpressure

Use distinct sites. A second pump on one pocket cannot double the site's rate. Give each well its own switched spur, feed a common Crude Oil Header and route the lift to separation. Keep the tower, dresser, converter and fitted drum supplied in parallel. Reserve heat first, route both gas outlets to generation and keep a real customer for Station Oil. A full liquid outlet can eventually stall the gas train. Interrupt one field to diagnose flow without draining the other.

At full output the turbine alone needs about 5.33 mB/t of crude on this route. One standard well supplies 4. At that gas demand the line also produces 3.2 mB/t of Station Oil, more than one Diesel can use. Add liquid demand or slow generation. Storage only delays a persistent imbalance. See the [power budgets](systems/energy.md#petroleum-power-budgets).

## Independent Age IV manifest

This example uses a built B4 yard, one standard well, Service Cans and earlier FE. It assumes no powered lift. Take two manual Bauxite samples and smelt two Aluminum Stock separately. The quantities illustrate an accessible supply route. Age IV has no new recipe here.

| Step | Orders | FE |
| --- | --- | ---: |
| Pump 2,000 mB | Two standard lots | 10,000 |
| Separate and dress | Two of each | 8,000 |
| Tower | Two, with 25 mB of Industrial Gas for each heater charge | 12,800 |
| Small blends and molds | Two small orders, one Rigid and one Resilient | 3,840 |
| Naphtha | One Road and one Bulk blend | 5,120 |
| **Total** | Excludes construction, sampling and smelting | **39,760** |

Pack **2 Polymer, 2 Synthetic Rubber, 2 Aluminum Stock, 300 mB Motor Fuel and 300 mB Petrochemical Feedstock**. Allow room for 500 mB Field Oil, 400 mB Still Bottoms and 250 mB Industrial Gas. The [progression audit](../../tools/check_progression.py) excludes conversion, elective generation, Level II cells and industrial distribution for this route. The petroleum audit reconciles both lots against the shipped orders.

## Metered results

[DistrictDutyTest](../../src/gameTest/java/exora/industry/DistrictDutyTest.java) primes one lot in each stage, 25 mB of heat, 375 mB of turbine gas and 600 mB of Station Oil. It drives real pumps, a lift, Separator, Gas Dresser, tower, converter, fitted drum and generators. Two Industrial Meters measure accepted FE. The five shop stations and Crusher are calibrated demands. Each charge goes to a fresh Level II pack. The fixture moves intermediate fluids between sided ports up to their accepted amounts. The schedule is a test instrument. Ordinary yards run on local demand.

### Standard well

Follow the [500-tick exercise](systems/energy.md#petroleum-power-budgets). E supplies the foundry and Crusher at 144 FE/t. Diesel serves the two benches at 32 FE/t and powers the plant and charging. Peak on the Diesel side is 144 FE/t. The full cost of each lot includes the lift's final 8 FE.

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

### Unscheduled yard

Two independent standard site records share a physical header in a compact test world. An Industrial Trunk serves concurrent requests. Turbine F charges a separate bank. At tick 260 the second pump loses its spur, E opens and the Diesel goes on hold. The first field and tower draw from the load-side bank while F continues. At tick 580 the spur and generators return. The test requires positive meter readings from **both** restored sources, a recharged bank, a working second field, simultaneous tower, converter and drum work, and exact conservation.

In the 2,100-tick native run the wells lifted 8,400 and 7,120 mB. The tower completed 16 lots. Generation of 808,632 FE covered 392,632 FE in work and buffers and **416,000 FE of net additional stored charge**. The last partial payment can vary with dispatch order. This is a primed finite run with a real storage load. It does not estimate indefinite output or travel distances between surveyed fields.

## Ownership and packs

- One [FieldPower](../../src/main/java/exora/energy/FieldPower.java) owns the common credit and limits both pushes and pulls. Each mB pays 192 FE. The next acceptance spends credit first. Repeated simulations, rejected offers and an idle yard cost zero. When supply is tight the hall alternates which feeder it offers first.
- Controller state uses the existing field schema. The two-bit isolation mask, shaft phase, gas and credit survive reloads. Breaking the controller seals stock for review. The physical rotor stays a separate part. Replacing the controller invalidates old terminal views. Invalid state is quarantined. The relay stores its latch and samples loaded banks without transferring FE. See [save compatibility](SAVE_COMPATIBILITY.md#power-district).
- The [B5 calibration rules](CONVERSION_WORKS.md#ownership-and-packs) still apply. The governor meters its own input stores and cannot identify a third-party generator. No district scheduler, chunk tickets or additional runtime libraries are needed.
- [JEI](../images/district-jei.png) exposes bench recipes, a generation page, fittings and relay information. The [Guidebook](../images/district-guide.png) adds Power District and Reserve service. The installed panel retains the plan and operating values with both integrations absent.

## Asset sources

The [district master](../../art/petroleum/power_district.py) uses the original foundry finishes and the same cell clipping as Gas House. A guarded steel shaft follows accepted FE. Each needle and isolation marker follows its own terminal. Screen Effects at zero fixes the moving parts. A single [synthesized loop](../../art/petroleum/works_audio.py) follows combined load. An Isolation Pad below the controller halves its gain.

Run from the repository root with CPython 3.13, Pillow 13.0, NumPy 2.5.5 and SoundFile 0.14.0 with bundled libsndfile. Omit `--check` to regenerate. The [editor exporter](../../art/petroleum/district_rig.py) uses only the standard library for the clearance test and Blockbench file. It reconstructs the installed cells from the Java plan and the shipped meshes. The Blender file is an untextured motion study. The Blockbench project embeds textures. Both are optional working files.

```sh
python -B art/petroleum/generate.py --check
python -B art/petroleum/works_audio.py --check
python -B art/petroleum/district_rig.py
python -B art/petroleum/district_rig.py build/district.bbmodel
blender -b --factory-startup --python-exit-code 1 --python art/petroleum/district_rig.py -- build/district.blend
```

Blockbench opened the two groups with 1,219 casing and 46 moving cuboids. Blender verified the quarter turn about the bearing axis. The swept clearance inside the end bells is at least 0.95 model pixels.

## Verification

- Java 21, Minecraft 1.21.1, NeoForge. A clean Gradle build passed. All **131 required GameTests** passed in each configuration using `runGameTestServer -PwithoutGeckoLib`, `runGameTestServer` and `runGameTestServer -PwithPatchouli -PwithJei`.
- [DistrictTest](../../src/gameTest/java/exora/industry/DistrictTest.java) exercises the two Carbon orders and actual bench assembly, rotated formation, wrong grade, broken and reversed rotor, cached views, stale controls, simulated and partial receipts, reentry, credit recovery, sealed replacement, invalid data, both breakers, a joined trunk, relay edges and disconnect, a Level I cold start and the full 129,600 FE governor lot. Four duty tests cover the three grades, reduced demand and the unscheduled yard.
- `python tools/check_progression.py` reached 208 recipes and 37 industrial prerequisites. `python -B tools/check_petroleum.py` verified construction costs and the independent manifest. The test meter, 862 field exports, three audio exports and rotor clearance checks passed.
- Launched the development client with JEI and Patchouli. Inspected the operating hall and shaft, toggled E while F stayed loaded, and inspected the plan, reserve panel, JEI generation recipe and Guidebook. The screenshots use a staged Minecraft yard. The metered results come from the dedicated server fixtures.

**Remaining work.** Full Phase B playtesting is pending. No timed start-to-finish survival run, live two-player session, migration of a player's world or release-scale performance study was performed. Keep the balance pass, optional site kits, broader sound and art review, and survival comparisons in [slice 10](ROADMAP.md#mechanized-b-delivery-plan).
