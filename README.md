# Exora

Exora is an original industrial technology expansion for Minecraft Java Edition 1.21.1 and NeoForge. Build a workshop from vanilla stock, turn copper and iron into plates, and keep those parts for larger machines. Materials, tooling, and infrastructure determine what you can build. Eight technological ages organize the intended survival route.

**Playable now.** Craft a Workshop Hammer and turn ingots into Metal Blanks. Craft the Mechanical Press and mount a Hand Crank on its copper face. Load a blank, turn the crank four times, and collect the plate from the output slot. Craft a Workshop Shaft Assembly from an iron plate, iron nugget and stick. [Workshop setup](docs/baseline/ages/01-workshop.md) · [Workshop recipes](docs/baseline/catalog/01-workshop.md)

**In-game help.** With Patchouli installed on client and server, craft the Exora Guidebook from a vanilla book and copper ingot. The age chapters show illustrated Workshop, Electrical and Mechanized setups. JEI shows crafting, pressing, wire drawing, electronics assembly, smelting, ore crushing, steam plant exchanges, steelmaking, turning, mechanized assembly, field processing and fluid transfer. Both integrations are optional. If recipe shortcuts inside the book do nothing, search the item directly in JEI. [Dependency versions](docs/baseline/DEPENDENCIES.md)

**Electrical Phases A–C.** Use Workshop plates, shaft assemblies and tools to build a hand-cranked Dynamo, Local Cable and Electric Press. Use Forge Energy to press plates, then add coal generation, repeat production, electronics and rechargeable storage. [Electrical specification](docs/baseline/ages/02-electrical.md) · [Eight-age route](docs/baseline/PROGRESSION.md)

**Electrical Phase D.** Add a water-fed Steam Boiler and Steam Engine to drive the existing Dynamo. Power the Ore Crusher to double raw copper and iron into smeltable stock and collect tailings for construction. [Setup and operating rates](docs/baseline/ages/02-electrical.md#phase-d-steam-drive-and-ore-production)

**Electrical Phase E.** Form tool heads and armor panels in the Electric Press. Assemble a motor, circuit, wire and empty cell into a drive at the Electronics Workbench, then fit the piece you need. Charge it at the Dock for netherite performance. When the cell wears, overhaul the original piece at the bench. [Engineer’s equipment and service](docs/baseline/ages/02-electrical.md#engineers-equipment)

**Electrical Phase F.** Buffer boiler water, place local status lights, and put Ash and Tailings to work in industrial construction. Machine panels show port roles, operating conditions and live readings. [Workshop utilities and operating tradeoffs](docs/baseline/ages/02-electrical.md#phase-f-workshop-utilities)

**Mechanized Phase A.** Use an Electrical generator and a brick Industrial Furnace to produce steel. Turn rods and axles at the Power Lathe. Fit frames, actuators, controls and drives at the Assembly Bench. A local controller, belts, filter gates and buffer crates can keep the line supplied. [Build the first foundry](docs/baseline/ages/03-mechanized.md#a--materials-and-foundry) · [Recipes](docs/baseline/catalog/03-mechanized.md)

![The first steel shop at work](docs/images/mechanized-foundry.png)

**Mechanized B1 · First oil.** [Survey an established world](docs/baseline/FIRST_OIL.md), stake paired reservoirs, take Bauxite samples, and put a Pumpjack and Field Still to work. Carry Field Oil to the engine or run a dedicated line. The original machines and a charged Level I bank can start the yard.

![A running Pumpjack, Field Still and Field Engine in Minecraft](docs/images/first-oil.png)

**Mechanized B2 · Gathering lines.** Turn Still Bottoms into Journal Bearings and Asphalt. [Span a valley](docs/baseline/GATHERING_LINES.md) with a sending tank or a powered Transfer Station. Read actual flow, close a branch and collect the trapped stock.

**Mechanized B3 · Gas House.** [Separate and dress one barrel](docs/baseline/GAS_HOUSE.md). Keep enough gas to fire the still, turn the surplus into electricity and blend the condensate into stock for Polymer or Synthetic Rubber.

**Mechanized B4 · Tower Yard.** [Build the nine-block column](docs/baseline/TOWER_YARD.md), take three cuts and choose between Motor Fuel, more Feedstock and Conversion Liners. Serve cans at a depot or run a Motor Generator through metered industrial feeders and Level II storage.

**Mechanized B5 · Conversion Works.** [Convert Still Bottoms](docs/baseline/CONVERSION_WORKS.md) into a second road blend, Industrial Gas or Carbon Inserts. Fit a Bulk Head to blend Station Oil. Pair a Station Diesel with a Gas Engine on one metered output.

**Mechanized B6 · Power District.** [Build a Gas Turbine Hall](docs/baseline/POWER_DISTRICT.md) around a carbon-bearing rotor. Split the shop across two independent 192 FE/t feeders, pair a line with the Station Diesel or call up a standby engine when a bank runs low.

[![Gas Turbine Hall in a working yard](docs/images/power-district.png)](docs/baseline/POWER_DISTRICT.md)

**Design previews.** Later phases of Age III propose car manufacturing, digital storage and resource expeditions. Aerospace builds on the same factory for aircraft and a reusable lunar trip. [Design guide](docs/baseline/README.md) · [Age III](docs/baseline/ages/03-mechanized.md) · [Aerospace](docs/baseline/ages/04-aerospace.md) · [Roadmap](docs/baseline/ROADMAP.md)

## Development

Use a Java 21 JDK and the checked-in Gradle wrapper. On Windows, use gradlew.bat in place of ./gradlew.

~~~sh
./gradlew build
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithoutGeckoLib
./gradlew runGameTestServer -PwithPatchouli -PwithJei
./gradlew runClient -PwithPatchouli -PwithJei
./gradlew runClient -PanimationDemo
~~~

Development runs include GeckoLib 4.9.6 by default for the linked Power Lathe animation. Clients without that version use a native moving mechanism. The [animated bench meter](docs/baseline/ASSETS.md) is a client test fixture. The release JAR still works without GeckoLib, JEI or Patchouli. See the [pre-Age III review](docs/baseline/PRE_AGE_III_REVIEW.md) for test coverage and the first industrial prerequisites.

GitHub Actions builds and tests the mod. The installable JAR is in build/libs. For a dedicated smoke launch, use the runServer task and review Minecraft's EULA if prompted. New development server properties bind to `127.0.0.1`. Existing files are preserved. Check `run/server/server.properties` before reusing a development server with offline profiles.

## Project documents

Start with the [design guide](docs/baseline/README.md) for a map of the age specs, shared systems, catalogs and development notes.

- [Vision](docs/baseline/VISION.md), [decisions](docs/baseline/DECISIONS.md), and [game design](docs/baseline/GAME_DESIGN.md)
- [Architecture](docs/baseline/ARCHITECTURE.md), [machine interactions](docs/baseline/systems/machine-interaction.md), [system specifications](docs/baseline/systems/README.md), and [dependency evaluation](docs/baseline/DEPENDENCIES.md)
- [Progression](docs/baseline/PROGRESSION.md), [age specifications](docs/baseline/ages/README.md), [content catalog](docs/baseline/CONTENT_CATALOG.md), and [roadmap](docs/baseline/ROADMAP.md)
- [Existing saves](docs/baseline/SAVE_COMPATIBILITY.md), [design review](docs/baseline/DESIGN_REVIEW.md), [contributing](CONTRIBUTING.md), and [changelog](CHANGELOG.md)

Exora is distributed under the MIT License. The Gradle Wrapper retains its Apache 2.0 terms. [Exora license](LICENSE) · [Wrapper license](gradle/wrapper/LICENSE)
