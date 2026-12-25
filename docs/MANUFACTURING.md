# Electrical manufacturing and components

[Age II · B1–B5](PROGRESSION.md#ii-b--electrical-manufacturing-and-components) · [Six seconds of client footage](images/manufacturing/motion.mp4)

![Coal Generator, inline meter, Wire Mill, Electric Furnace and Electronics Workbench](images/manufacturing/shop.png)

## From the first plate to a circuit board

1. Build the [Workshop and hand-powered pair](ELECTRICAL.md#first-circuit). Keep the first powered copper plate. For sustained work, combine a furnace, four iron plates, a shaft, two insulators and one wire into a Coal Generator. Mate its rear socket to the press or use Local Cable. Keep the Dynamo for fuel-free single jobs.
2. Press two copper plates without fittings for four Contact Strips. Spend one strip each on the Wire Mill and Electronics Workbench. Draw a third copper plate into six wire. An iron plate with an iron nugget in **Fit** makes a Formed Case for 960 FE. Use cases for Reinforced Cable and motors.
3. On the bench, select **Electrical Contact**. Load a strip and a wire for two contacts. Choose **Basic Circuit** and fill the trays from left to right with an insulator, wire, one contact and redstone. Keep the other contact for a relay. Press **P** for ports. Feed machines above, take products below and supply FE at the rear.
4. Use a circuit, Wound Coil and contact for a Control Relay. Combine an insulator, contact and wire for a Capacitor. These are assembly parts. Run power through cables. Wind two wire around an iron nugget at the bench, then combine the coil, shaft and case on a crafting grid for an Electric Motor.

The [counted route](../src/gameTest/java/exora/industry/WorkshopRouteTest.java) spends 1,920 FE on strips, 480 on drawing, 320 on contacts and 800 on the board. That is **3,520 FE** after the first hand-powered plate. The [shared-line test](../src/gameTest/java/exora/industry/RepeatProductionTest.java) continues through smelting, reinforced distribution, the other components and a downstream fuse.

| Committed line load | A circuit in progress |
| --- | --- |
| ![24 of 32 FE per tick across the meter](images/manufacturing/meter.png) | ![Four inputs, locked selector and paid FE on the bench](images/manufacturing/bench.png) |

## Reading the line

- One coal or charcoal pays for 400 working ticks at 24 FE/t and leaves one Ash. A full 2,400 FE reserve or incompatible ash tray stops firing. Clear the tray below. Redstone pauses firing and export.
- Put the meter between its two side terminals and face the dial. The needle and percentage use the last complete tick and the lower adjacent rating. Local Cable carries 32 FE/t. Reinforced Cable and the meter carry 128 FE/t. Branches share each segment. A stricter limit farther along the route can still reduce delivery.
- Both directions count toward load. The average covers 20 ticks including idle ticks. Last transfer and peak survive reload. Check the live reading for current flow.
- The mill and bench spend up to 16 FE/t each. The furnace uses smelting recipes at 800 FE per item and up to 20 FE/t. Use a regular furnace for smelting experience. A single generator divides its 24 FE/t among competing loads.

![The assembly head over the reserved ceramic beside the heating chamber](images/manufacturing/assembly.png)

## Recovery and compatibility

Redstone prevents new production jobs. Loss of power or insufficient output space holds paid work. Restore supply or clear the tray to resume. Dismantling returns reserved ingredients and queued stock, with no refund for spent FE. A removed bench recipe requires an explicit new selection. A paid batch keeps its saved ingredients, result and price.

Back up the world and update both sides together. Registry names, inventory slots, save keys, menu fields and recipe formats are unchanged. Native rendering works without GeckoLib. JEI and Patchouli remain optional.

## Reproduce

Use the [pinned tools](DEPENDENCIES.md) and a disposable `run/manufacturing` directory. The [client fixture](../src/gameTest/java/exora/client/ManufacturingStudy.java) stages a camera setup separately from the survival tests. The film run moves drawn wire to the bench and saves a disconnected order. The guide run checks its balance, reconnects it, verifies further output and opens JEI and the book.

~~~sh
python -B art/manufacturing/generate.py --check
./gradlew runClient -PmanufacturingStudy=film -PwithoutGeckoLib
python -B art/electrical/encode.py --manufacturing
./gradlew runClient -PmanufacturingStudy=guide -PwithJei -PwithPatchouli
~~~

The [MIT master](../art/manufacturing/generate.py) uses sixteenths with north front and Y up. The [encoder](../art/electrical/encode.py) combines 120 client frames at 20 fps with a timed mix of original mono cues. Stills land in `run/manufacturing/studies` and the clip in `build/manufacturing.mp4`.
