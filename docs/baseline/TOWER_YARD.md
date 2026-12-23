# Age III B4 · Tower Yard

Take Settled Oil from the [Gas House](GAS_HOUSE.md) and choose where the light cut goes. A road order makes Motor Fuel for a depot or a compact generator. A materials order triples the number of molds you can run from one drum job. Keep the Field Still on a bypass for the original two-cut recipes.

![The fitted tower with separate Naphtha and Field Oil downpipes](../images/tower-yard.png)

## Build a working column

Start with the [machine bills](catalog/petroleum.md#machine-bills-and-connections) and the existing Assembly Bench. Four Seal Rings take two Synthetic Rubber and a Steel Rod. Four Lined Cases take four Formed Cases and four Polymer. These fittings use three small blends if you have no molded stock. The [cumulative bill](catalog/petroleum.md#a-cost-check-through-the-tower) includes the earlier wells and gathering equipment.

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

![Controller plan with all 48 fittings and actual tank volumes](../images/tower-plan.png)

Feed 800 mB Settled Oil at 01. Supply one charcoal or 25 mB Industrial Gas at H. The tower spends heat once and advances on accepted work up to 64 FE/t. At 6,400 FE the three products settle together. A takes 250 mB Naphtha, B takes 350 mB Field Oil and D takes 200 mB Still Bottoms. A full or nearly full outlet can stop the next batch. With 3,850 mB in B, remove at least 200 mB. Connect separate matching lines, use a can, or route D to the Grease Mill.

## Choose a product

Use the B3 Blend Drum and Materials Processor. Clear any tank whose grade will change, including recovered inputs. Field Oil on the drum's right can stay. Each machine takes FE from below.

| Job | Payment | Result |
| --- | --- | --- |
| Road | 250 mB Naphtha left and 50 mB Field Oil right, 2,560 FE at 32 FE/t | 300 mB Motor Fuel behind the drum |
| Bulk | Same amounts and work | 300 mB Petrochemical Feedstock, enough for three rigid or resilient orders |
| Liner | 250 mB Naphtha left and two Polymer above, 1,280 FE at 16 FE/t | Two Conversion Liners at the rear of the processor |

For a mixed yard use the dresser's 50 mB Condensate with a further 50 mB Field Oil in a small blend. After a gas-fired tower, a road blend and one small mold, the original barrel leaves 125 mB Industrial Gas, 250 mB Field Oil, 300 mB Motor Fuel, 200 mB Bottoms and two molded items. See the [energy ledger](systems/energy.md#petroleum-power-budgets).

Feed the Fuel Service Port from behind. Insert an empty or matching Service Can. Select 250 mB, 500 mB or Fill and press **Dispense**. The counter measures actual delivery and stops at the can's remaining space. Removing the can ends the request. Vehicle service belongs to a later phase.

![Motor Generator with front intake and output wired to an Industrial Trunk](../images/tower-motor.png)

Build the Motor Generator with a Drivetrain Assembly, a Lined Case, a Control Assembly and three Wound Coils for 2,880 FE. Fit nine sections around C. Use `1CE/###` at ground level and `###/.#.` above. Supply Motor Fuel at the left front and draw power at E on the right front. At 128 FE per mB, two full ticks at 192 FE/t use exactly 3 mB. The engine retains partial credit. Keep 1,000 mB of its 4,000 mB tank for service or allow the full tank to run down.

## Commission an industrial feeder

![Meter, closed breaker and bank on the motor feeder](../images/tower-feeder.png)

Wire an Industrial Trunk through both side terminals of an Industrial Meter and Feeder Breaker into the bank's input. Close the breaker by hand. Redstone holds the contacts open. The pilot records the manual request. Opening by hand keeps the feeder isolated when the signal clears. All three conductors share the existing grid rules. Count at most 256 connected conductors, including branches. Each industrial conductor passes 256 FE/t total. A Power Meter or Reinforced Cable restricts its path to 128 FE/t. The [industrial meter](../images/tower-meter.png) shows the last complete tick, direction, 20-tick mean and peak, and local limit.

Build storage from B3 molded stock at the bench and crafting table. A Level II cell holds 16,000 FE and accepts 32 or supplies 16 FE/t. Four empty cells make a 64,000 FE pack. A Level II Charging Dock charges it through the rear in 500 ticks at 128 FE/t or supplies up to 64 FE/t. Older packs keep their 32/16 limits. Load from above and collect below.

Four empty packs make a 256,000 FE bank. The two line terminals and two trays share 256 FE/t. Select 0, 12,800, 32,000 or 64,000 FE to protect from automatic discharge. The trays can use that reserve. For relocation isolate the input and drain the balance into packs.

![The bank receiving 192 FE/t with 64 FE/t free](../images/tower-bank.png)

## Ownership and packs

The field controller owns the tanks and reservations. Sections carry no independent inventory. Restore a missing fitting in its original orientation to continue. Hold and return a canceled order to recover reserved inputs once. Recover returned Polymer from the lower right tray. Heat and work already spent stay spent. Check a sealed machine before restarting. Destructive removal of a bank loses stationary FE and returns its tray items. See [save notes](SAVE_COMPATIBILITY.md#tower-yard).

The [four process recipes](../../src/main/resources/data/exora/recipe/tower_yard) use the existing gas processing serializer. [JEI](../images/tower-jei.png) presents the heat options separately. [Patchouli](../images/tower-guide.png) covers Tower Yard, road blending and industrial power. Both integrations are optional. The [asset masters](ASSETS.md) regenerate the tower, moving assemblies, gauge faces, double-keyed terminals and charge sprites.

## Verification

- Minecraft 1.21.1, NeoForge 21.1.268 and Java 21. The offline Gradle build passed. All 112 required GameTests passed without GeckoLib, with default dependencies, and with JEI and Patchouli together.
- The press, service bench and two-operator Dynamo tests used a one-block structure. At chunk boundaries the equipment could accept FE before Minecraft began ticking its chunk. The shared empty test structure now spans 5 × 4 × 6 blocks to include the machinery, hoppers and remote dock. The tests check placement and the first FE payment without changing their deadlines. Local coordinate replays covered both failed CI layouts, the original Dynamo location and same-chunk controls.
- [TowerYardTest](../../src/gameTest/java/exora/industry/TowerYardTest.java) checks all four orientations, false trays, facing and port assignments, two real downpipes, backpressure, a reload at 6,399 FE, material and depot routes, cancellation, fuel credit, reserve stop, redstone hold and the 192/128 FE/t comparison.
- [IndustrialPowerTest](../../src/gameTest/java/exora/energy/IndustrialPowerTest.java) checks the 256/257 boundary, shared branches, directional and tray budgets, legacy and Level II limits, and a full charge. A restored bank protecting 64,000 FE delivers 1,263 full ticks at 152 FE/t, then 24 FE. [LocalUtilityTest](../../src/gameTest/java/exora/energy/LocalUtilityTest.java) checks charged and drained ingredients.
- The progression audit reaches 192 recipes and 37 prerequisites. The petroleum audit prices construction through the tower at 407,840 FE. All three export checks passed, including 677 petroleum files.
- Screenshots came from a temporary integrated-server world with JEI and Patchouli. The fixture supplied inputs through capabilities. The motor drove the meter and bank through real wiring. The client inspection covered operating models, movement, menus, recipe navigation and the guide. Timed survival balance, a live multiplayer session and release-scale benchmarks remain unmeasured.
