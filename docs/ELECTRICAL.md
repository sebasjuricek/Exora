# Fundamentals of Electricity

[Age II · A1–A5](PROGRESSION.md#ii-a--fundamentals-of-electricity) · [Four seconds of crank and die motion](images/electrical/motion.mp4)

| Service faces | Rear connections |
| --- | --- |
| ![Hand Crank on the Dynamo and an ingot under the die](images/electrical/pair.png) | ![Three Local Cables join the ceramic terminals. The arrow points out of the Dynamo and into the press.](images/electrical/rear.png) |

## First circuit

1. Start with the [Workshop bill](WORKSHOP.md#balance). Press six iron and two copper plates by hand. Turn two iron plates into shafts. Hammer the copper plates into four wire and four fired bricks into four insulators. Split the parts evenly. Add a nugget to the Dynamo and cobblestone to the Electric Press.
2. Place the machines with the ceramic backs touching. Move the Hand Crank to the high copper socket. To separate them, wrap a wire with paper and string for two Insulated Cables. One insulated piece, an insulator and an iron nugget make four Local Cables.
3. Load an iron or copper ingot in **Feed**. Leave **Fit** empty. Use the crank eight times. Each accepted turn adds 80 FE, with eight ticks between turns and room for 1,600 FE. The rear supplies up to 16 FE/t by hand. The same socket accepts the existing Steam Engine.
4. Open either machine and click **Ports** or press **P**. Feed stock and fittings above, extract from the tray below. An empty hand on cable shows its connections and shared rating. A Local Cable stores nothing and carries up to 32 FE/t total. Keep each connected section within 256 loaded conductors.

## Powered feed

[Ingot and blank recipes](../src/main/resources/data/exora/recipe/electric_pressing) both turn one metal unit into one plate. The Mechanical Press makes the starting parts and still works with an empty grid. Direct feed removes the hammer and blank preparation from repeat orders.

| Sixteen iron plates | Blank preparation | Power spent | Elapsed ticks |
| --- | --- | --- | --- |
| Electric Press with blanks | 16 ingots and 16 hammer uses | 10,240 FE | 641 |
| Electric Press with ingots | 16 ingots and no hammer wear | 10,240 FE | 641 |

[Measured runs](../src/gameTest/java/exora/industry/RepeatProductionTest.java) start with the feed loaded and two coal at a directly connected generator. Both include one startup tick and 640 working ticks. Fuel left burning and FE still in storage are excluded from work spent. The [counted Workshop route](../src/gameTest/java/exora/industry/WorkshopRouteTest.java) instead crafts the pair from vanilla stock and spends eight hand turns on the next copper ingot. The hammer has 50 uses left.

| Three accepted turns, waiting for more | JEI from the progress bar |
| --- | --- |
| ![A paid job holds at 240 of 640 FE with no buffered power](images/electrical/panel.png) | ![Both ingot recipes show a 40 tick duration at full draw](images/electrical/recipes.png) |

## Stops and compatibility

- A full or incompatible tray stops intake and work. Clear the tray. A disconnected press finishes spending buffered FE and holds its stock and progress. Restore power to continue. Redstone holds the next job. Breaking returns queued and reserved stock, fittings and finished products. Paid FE is lost.
- The [press](../src/main/java/exora/industry/ElectricPressEntity.java) keeps the original slot order, job keys and recipe codec. The saved `Blank` is the actual reserved stack, including components. A paid job keeps its quoted cost and result through pack changes. The next job uses current recipes. Back up worlds and update both sides together. Menu preview fields follow the original fields.
- [LocalPowerGrid](../src/main/java/exora/energy/LocalPowerGrid.java) still owns path budgets. The [terminal guard](../src/main/java/exora/energy/RearPort.java) rejects stale and recursive transfers. [Circuit tests](../src/gameTest/java/exora/industry/FirstLocalCircuitTest.java) exercise sided access, reload, competing menus, hoppers and backpressure.
- Static shells and cable fittings bake into chunks. Native rigid parts share the Workshop draw path. The armature turns on accepted work. The press extrapolates from server job and rate changes, reaching stock at three quarters of the cost. Set Distortion Effects to zero for static mechanisms. Up to eight nearby press motors can hum. JEI, Patchouli and GeckoLib remain optional.

## Reproduction

Use the [pinned tools](DEPENDENCIES.md) and a disposable `run/electrical` directory. The [client fixture](../src/gameTest/java/exora/client/ElectricalStudy.java) places an isolated circuit for camera checks. The survival accounting is exercised separately by the counted route above.

~~~sh
python -B art/electrical/generate.py --check
./gradlew runClient -PelectricalStudy=film -PwithoutGeckoLib
python -B art/electrical/encode.py
./gradlew runClient -PelectricalStudy=guide -PwithJei -PwithPatchouli
~~~

The first launch saves an order at 240 FE. The second checks that order, finishes it with five turns and opens the recipe and book pages. Frames and stills go to `run/electrical/studies`. The [encoder](../art/electrical/encode.py) combines 80 client frames at 20 fps with the original cues timed to the fixture, writing `build/electrical.mp4`. The [MIT master](../art/electrical/generate.py) uses sixteenths, Y up and north front. It synthesizes two one-shots and a one-second periodic motor loop at 44.1 kHz. No external samples or new runtime dependencies.
