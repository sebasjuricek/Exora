# Changelog

## Unreleased

- [Mechanized A5](docs/MECHANIZED.md#iii-a5--mechanical-handling) gives belts visible rollers and a load scale. A pivoting tongue guides exact matches through the gate. A raised cross marks a stop. Aim at the parcel for its exit, count and recovery hint.
- A belt receiving from competing conveyors rotates priority after a successful transfer. A stalled match still waits for its own lane. The crate shows Keep One independently of fullness. The controller's paddle and raised flag show a six-face hold. Updated models, three subtitled sounds and help preserve existing recipes, parcels and samples.

- [Mechanized A4](docs/MECHANIZED.md#iii-a4--industrial-assembly) turns the Assembly Bench into a low clamping table. The jaws seat the work and a sliding driver tightens two joints. A power cut freezes the tool. Three subtitled sounds mark lock, contact and delivery.
- Open **Orders** or press **Ctrl+F** and search by part or ingredient. Compare the paid result with the next bill and check the latest pickup by hand and port. Existing saves, all 29 orders, power costs and port directions carry over. Update both sides to see pickup totals.

- [Mechanized A3](docs/MECHANIZED.md#iii-a3--precision-machining) rebuilds the Power Lathe around a working chuck, live center and cross slide. Watch the tool part two rods or cut the shoulders of a Driven Axle. The panel follows the tool through a hold. Three subtitled sounds mark clamping, contact and release.
- A reload or a replacement lathe invalidates old selection requests. Check the result before loading. Installed orders, power, ports and paid jobs carry over. Update client and server together.

- [Mechanized A2](docs/MECHANIZED.md#form-the-industrial-furnace) rebuilds the Industrial Furnace wall with a lifting shield, lined work chamber, fuel door, steel rollers, optional slag chute and three subtitled cues. The panel separates Carbon from Heat and shows the locked output and paid FE.
- Use **P** for the cell map. **Plans** targets the controller even from a port. A Construction Setter can replace a missing recovery port without restarting the heat.
- Furnace, Power Lathe and Assembly Bench preserve an unset recipe through reload and recheck orders after external FE draws. Restore missing named recipes or reselect with the arrows. Existing shells, recipes, costs and saved job terms are unchanged. Update client and server together.

- [Mechanized A1](docs/MECHANIZED.md#trace-industrial-materials) gives all eight industrial parts new icons and solid models. Watch the paid workpiece on the Assembly Bench, even when power stops.
- Open Materials from survival inventory or press J while holding a part. Follow Make and Used by through loaded orders, inspect allowed alternatives and see the first missing stock for one batch. The guide works without add-ons. Recipes, FE costs, item IDs and saves are unchanged. Update both sides for bench displays.

- [Electrical F](docs/CONSTRUCTION.md) adds free Industrial Furnace plans in the inventory and on K, both material bills and a rechargeable Level I Construction Setter. Manual construction stays available from the first heat. Update client and server together.
- The tank now shows bucket divisions and downstream pipe faults. Indicators show a bolt, gear or torch and report the rear direction. Six industrial finishes share new tile and fastener details. No changes to existing recipes, IDs, tank capacity, transfer rates or furnace saves.

- [Electrical E](docs/ELECTRICAL.md#engineers-equipment) gives the five tools moving drives, each armor piece its own indicators and the scanner a compass, pin latch and brief reading. New subtitled cues distinguish powered work, armor hits, cutout, service, bearings, locks and samples.
- See assisted actions and wear before service. Same-tick armor removal retires protection, and samples require the held instrument and a matching discovered column. Existing IDs, costs, charge, wear, saves, ratings and reserve placement remain compatible. Update both sides together.

- [Electrical D](docs/ELECTRICAL.md#phase-d-steam-drive-and-ore-production) adds a working crank and flywheel, water glasses, steam dial, subtitled discharge, crusher jaws, port maps and two-step venting. Steam, fuel, FE and ore rates are unchanged.
- Rotating or removing equipment retires its old service ports. A pipe cut during delivery preserves the accepted amount. JEI and the Guidebook cover startup, partial loads, relief and both ore products. Update both sides together.

- [Electrical C](docs/ELECTRICAL.md#phase-c-local-utility-and-storage) adds readable bank, dock and fuse panels, mechanical isolation, charge indicators and subtitled service cues. Cached automation and repeated transfers share the live device and item allowances. Existing capacities, limits and trip settings remain in place.
- Inspect a chest without power or connect a pair with a filtered, powered local link. Keep a source reserve or set a destination target. No steel or controller required. Back up the world and update both sides together.

- Corrected the Electrical chapter separators in the optional Guidebook.

- [Electrical B](docs/ELECTRICAL.md#phase-b--manufacturing-and-components) adds a live load dial, moving reel and assembly tool, firing and heating chambers, cable and component art, spatial cues and keyboard port views. JEI shows minimum processing time. The guide walks through the first circuit board.
- Stale automation handles stop transferring. The workbench waits for a new selection if a pack removes its recipe. Paid batches retain their saved inputs, cost and output. Existing recipes, yields and generation rates remain unchanged.

- [Electrical A](docs/ELECTRICAL.md) adds direct iron and copper ingot pressing alongside Metal Blanks. One plate still costs 640 FE. Keep the Mechanical Press for startup and unpowered work.
- Rebuilt the Dynamo, Electric Press and Local Cable with marked rear ports, a working dial, a die that follows paid work, subtitled audio and keyboard port views. Cached ports reject stale transfers. Update clients and server together.

- Added Electrical and Mechanized navigation spreads to the Exora Guidebook. Find field surveying under Electrical and the six oil projects under Mechanized C. The [stage index](docs/PROGRESSION.md) links playable systems and design targets to their source and checks.

- [Workshop](docs/WORKSHOP.md) adds direct batch forming. Hold ingots and equip the hammer in your offhand to load up to 16 blanks. Tap the crank for one stroke or hold to finish one blank. Release between plates. Recipes, yields and tool costs are unchanged.
- Sneak-use now unloads queued blanks. Only the job starter can return the reserved blank through the confirmation in the panel. The server checks the current machine and operator. **Back up the complete world and update both sides together.** Read the [press save boundary](docs/ARCHITECTURE.md#mechanical-press-contract) before upgrading.
- Rebuilt the press, crank, hammer, blanks, plates, shaft, wire and insulator. Added a working wheel, revised die motion, five spatial cues with subtitles, a port view, native hints and illustrated help.

- Matched offline gas rate and port validation to the installed recipe codecs. Separated steel output from optional slag recovery. Installed costs and recipes are unchanged.
- Bound shared Assembly Bench changes to recipe IDs, the current viewer, menu session and machine. Preserved paused orders and queued inputs through reloads. Unsupported records are suspended for recovery. **Back up before updating clients and server together.** See [supported saves](docs/ARCHITECTURE.md#supported-saves-and-recovery).
- Added the [asset inventory](docs/ART_AND_UX.md#asset-inventory), original machinery, interface and sound studies, and [in-game comparisons](docs/ART_AND_UX.md#interface-studies). Study assets stay outside the release JAR.

### Petroleum and industrial power

The project numbers below use the current [Mechanized grouping](docs/MECHANIZED.md#phase-boundaries). The names and identifiers in saved worlds are unchanged.

- [C6 · Power District](docs/PETROLEUM.md#c6--power-district) added a Gas Turbine Hall with two independently switched feeders, a Reserve Relay and governor integration.
- [C5 · Conversion Works](docs/PETROLEUM.md#c5--conversion-works) added the Residue Converter, Carbon Inserts, Bulk Head, Station Oil, Station Diesel and paired dispatch.
- [C4 · Tower Yard](docs/PETROLEUM.md#c4--tower-yard) added the Fractionating Tower, Motor Fuel, depot, industrial wiring and Level II storage. Drain stationary energy before moving banks.
- [C3 · Gas House](docs/PETROLEUM.md#c3--gas-house) added separation, gas heat and power, blending, molding, Header Pipe and Storage Silo.
- [C2 · Gathering Lines](docs/PETROLEUM.md#c2--gathering-lines) added bearings, Bitumen, Asphalt, valves, crossings, metering and Transfer Stations. Fixed stale pipe routes across unavailable chunks.
- [C1 · First Oil](docs/PETROLEUM.md#c1--first-oil) added regional surveys in existing chunks, Bauxite samples, Pumpjack, Field Still, Field Engine, storage and sealed recovery. Rated connections, atomic tank and tray updates, and full-width costs support larger orders.

### Steel, electricity and hand production

- [Foundry and handling](docs/MECHANIZED.md) added the Industrial Furnace, optional slag recovery, Power Lathe, Assembly Bench, conveyors, filters, reserve crates and local controllers. Fixed incorrect saved inventory sizes, shared loaded-chunk checks and limited fresh development server binds to loopback.
- [Electrical utilities](docs/ELECTRICAL.md#phase-f-workshop-utilities) added the water tank, status indicators, industrial building stock and improved gauges. External FE pulls can combine sources within limits. Pipes rotate delivery between destinations.
- [Engineer equipment](docs/ELECTRICAL.md#engineers-equipment) added five charged tools and four armor pieces with service wear, Mending, Unbreaking and workbench overhaul.
- [Steam and ores](docs/ELECTRICAL.md#phase-d-steam-drive-and-ore-production) added pumps, boilers, engines, dedicated pipes, relief and dual-output crushing.
- [Storage and protection](docs/ELECTRICAL.md#phase-c-local-utility-and-storage) added banks, cells, portable packs, docks, fuses, switches and rechargeable field tools.
- [Electrical manufacturing](docs/ELECTRICAL.md) introduced the Dynamo, electric pressing, cable network, coal supply, meters, Wire Mill, Electric Furnace and electronics assembly.
- [Workshop](docs/WORKSHOP.md) introduced the hammer, blanks, crank-driven press, shaft, recovery, hopper support, press panel, comparator and redstone controls, motion and optional JEI and Patchouli help. The original research and starter grid were removed. Review [unsupported older worlds](docs/ARCHITECTURE.md#save-support) before upgrading.
