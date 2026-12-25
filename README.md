# Exora

Exora is an original industrial technology expansion for Minecraft Java Edition 1.21.1 and NeoForge. Build a workshop from vanilla stock, turn copper and iron into plates, and keep those parts for larger machines. Materials, tooling, and infrastructure determine what you can build. Eight technological ages organize the intended survival route.

**[Browse Ages → Phases → Stages](docs/PROGRESSION.md)** · [Developer guide](docs/README.md) · [Build and test](CONTRIBUTING.md) · [Dependencies](docs/DEPENDENCIES.md)

Find a machine, see whether it works today and follow links to its recipes, assets and tests. Try [Steam Generation](docs/PROGRESSION.md#ii-d2--steam-generation) or [Tower Yard](docs/PROGRESSION.md#iii-c4--tower-yard). Materials and equipment determine what you can make. Independent projects can proceed in parallel.

## Playing the current build

Older oil guides label C1–C6 as B1–B6. [Foundation results and captures](docs/FOUNDATIONS.md) cover the Assembly Bench changes and art studies. Back up the complete world and update clients and server together. The new bench reads existing saves and [suspends unsupported records](docs/ARCHITECTURE.md#supported-saves-and-recovery). The art studies are development-only. The [Workshop press](docs/WORKSHOP.md) now uses production art and [protects unsupported saves](docs/ARCHITECTURE.md#mechanical-press-contract--m3).

**Workshop.** Craft a Workshop Hammer, Mechanical Press and Hand Crank. Fit the crank to the copper socket. Craft blanks in the grid or use up to 16 iron or copper ingots on the frame with the hammer in your offhand. Empty your main hand. Hold Use on the crank for one plate, then release. Open the frame and take the plate from the tray. Add a stick and iron nugget to an iron plate for your first shaft. [Controls, pictures and first builds](docs/WORKSHOP.md) · [Recipes](docs/baseline/catalog/01-workshop.md)

**In-game help.** With Patchouli installed on client and server, craft the Exora Guidebook from a vanilla book and copper ingot. The last spreads of *Your first circuit* and *Two heats of steel* link to Electrical and Mechanized projects. Find surveying under Electrical. JEI shows crafting, pressing, wire drawing, electronics assembly, smelting, ore crushing, steam plant exchanges, steelmaking, turning, mechanized assembly, field processing and fluid transfer. Both integrations are optional. If recipe shortcuts inside the book do nothing, search the item directly in JEI. [Dependency versions](docs/DEPENDENCIES.md)

**Electrical Phases A–C.** Build a Dynamo and Electric Press with Workshop plates and shafts. Face their ceramic backs together or join them with Local Cable. Move the crank to the Dynamo. Load one iron or copper ingot or Metal Blank and turn eight times for a plate. Open either panel and press **P** for ports. [First circuit and recovery](docs/ELECTRICAL.md) · [Coal power and your first circuit board](docs/MANUFACTURING.md) · [Storage](docs/baseline/ages/02-electrical.md) · [Current recipes](docs/baseline/catalog/02-electrical.md)

**Electrical Phase D.** Add a water-fed Steam Boiler and Steam Engine to drive the existing Dynamo. Power the Ore Crusher to double raw copper and iron into smeltable stock and collect tailings for construction. [Setup and operating rates](docs/baseline/ages/02-electrical.md#phase-d-steam-drive-and-ore-production)

**Electrical Phase E.** Use a charged Geological Scanner for field surveying and manual mineral samples. Form tool heads and armor panels in the Electric Press. Assemble a motor, circuit, wire and empty cell into a drive at the Electronics Workbench, then fit the piece you need. Charge it at the Dock for netherite performance. When the cell wears, overhaul the original piece at the bench. [Engineer’s equipment and service](docs/baseline/ages/02-electrical.md#engineers-equipment)

**Electrical Phase F.** Buffer boiler water, place local status lights, and put Ash and Tailings to work in industrial construction. Machine panels show port roles, operating conditions and live readings. [Workshop utilities and operating tradeoffs](docs/baseline/ages/02-electrical.md#phase-f-workshop-utilities)

**Mechanized Phase A.** Use an Electrical generator and a brick Industrial Furnace to produce steel. Turn rods and axles at the Power Lathe. Fit frames, actuators, controls and drives at the Assembly Bench. A local controller, belts, filter gates and buffer crates can keep the line supplied. [Build the first foundry](docs/baseline/ages/03-mechanized.md#a--materials-and-foundry) · [Recipes](docs/baseline/catalog/03-mechanized.md)

![The first steel shop at work](docs/images/mechanized-foundry.png)

**Mechanized Phase B · Factory Networks and Robotics (planned).** The planned [desk and robots](docs/PROGRESSION.md#iii-b--factory-networks-and-robotics) will be optional for oil production. You can supply the field by hand today.

**Mechanized C1 · First Oil.** [Survey an established world](docs/baseline/FIRST_OIL.md), stake paired reservoirs, take Bauxite samples, and put a Pumpjack and Field Still to work. Carry Field Oil to the engine or run a dedicated line. The original machines and a charged Level I bank can start the yard.

![A running Pumpjack, Field Still and Field Engine in Minecraft](docs/images/first-oil.png)

**Mechanized C2 · Gathering Lines.** Turn Still Bottoms into Journal Bearings and Asphalt. [Span a valley](docs/baseline/GATHERING_LINES.md) with a sending tank or a powered Transfer Station. Read actual flow, close a branch and collect the trapped stock.

**Mechanized C3 · Gas House.** [Separate and dress one barrel](docs/baseline/GAS_HOUSE.md). Keep enough gas to fire the still, turn the surplus into electricity and blend the condensate into stock for Polymer or Synthetic Rubber.

**Mechanized C4 · Tower Yard.** [Build the nine-block column](docs/baseline/TOWER_YARD.md), take three cuts and choose between Motor Fuel, more Feedstock and Conversion Liners. Serve cans at a depot or run a Motor Generator through metered industrial feeders and Level II storage.

**Mechanized C5 · Conversion Works.** [Convert Still Bottoms](docs/baseline/CONVERSION_WORKS.md) into a second road blend, Industrial Gas or Carbon Inserts. Fit a Bulk Head to blend Station Oil. Pair a Station Diesel with a Gas Engine on one metered output.

**Mechanized C6 · Power District.** [Build a Gas Turbine Hall](docs/baseline/POWER_DISTRICT.md) around a carbon-bearing rotor. Split the shop across two independent 192 FE/t feeders, pair a line with the Station Diesel or call up a standby engine when a bank runs low.

[![Gas Turbine Hall in a working yard](docs/images/power-district.png)](docs/baseline/POWER_DISTRICT.md)

The [baseline library](docs/baseline/README.md) preserves the original guides, reference captures, reviews and older proposals. The [survival route](docs/ROUTE.md) includes future build proposals.

## Development

Use a Java 21 JDK and the checked-in Gradle wrapper. On Windows, use gradlew.bat in place of ./gradlew.

~~~sh
./gradlew build
./gradlew runGameTestServer
./gradlew runClient -PwithPatchouli -PwithJei
~~~

Development runs include GeckoLib 4.9.6 by default for the linked Power Lathe animation. Clients without that version use a native moving mechanism. The [animated bench meter](docs/baseline/ASSETS.md) is a client test fixture. All three integrations are optional at runtime. Check the [test matrix](CONTRIBUTING.md#choose-evidence-for-the-change) when changing integration behavior.

GitHub Actions builds and tests the mod. The installable JAR is in build/libs. For a dedicated smoke launch, use the runServer task and review Minecraft's EULA if prompted. New development server properties bind to `127.0.0.1`. Existing files are preserved. Check `run/server/server.properties` before reusing a development server with offline profiles.

## Project documents

- [Design guide and decisions](docs/README.md) · [Feature scope](docs/SCOPE.md) · [Architecture](docs/ARCHITECTURE.md)
- [Art and interaction](docs/ART_AND_UX.md) · [Construction](docs/CONSTRUCTION.md) · [Factory](docs/FACTORY.md) · [Robots](docs/ROBOTICS.md)
- [Request or resume a feature](docs/ASSIGNMENTS.md) · [Agent instructions](AGENTS.md) · [Changelog](CHANGELOG.md)

Exora is distributed under the MIT License. The Gradle Wrapper retains its Apache 2.0 terms. [Exora license](LICENSE) · [Wrapper license](gradle/wrapper/LICENSE)
