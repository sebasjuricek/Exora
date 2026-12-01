# Exora

Exora is an original industrial technology expansion for Minecraft Java Edition 1.21.1 and NeoForge. Build a workshop from vanilla stock, turn copper and iron into plates, and keep those parts for larger machines. Materials, tooling, and infrastructure determine what you can build. Eight technological ages organize the intended survival route.

**Playable now.** Craft a Workshop Hammer and turn ingots into Metal Blanks. Craft the Mechanical Press and mount a Hand Crank on its copper face. Load a blank, turn the crank four times, and collect the plate from the output slot. Craft a Workshop Shaft Assembly from an iron plate, iron nugget and stick. [Workshop setup](docs/ages/01-workshop.md) · [Workshop recipes](docs/catalog/01-workshop.md)

**Electrical age.** Crank a Dynamo for the first charge, cable it to an Electric Press, then move to a Coal Generator, an Electric Furnace, a Wire Mill and an Ore Crusher, and assemble circuits at the Electronics Workbench. Store charge in a Battery Bank, protect a branch with a Fuse Box, and raise steam in a Boiler for a Steam Engine. Ore doubling, rechargeable work lights, a Field Meter and the nine-piece Engineer's rechargeable set complete the age. [Electrical age](docs/ages/02-electrical.md) · [Electrical recipes](docs/catalog/02-electrical.md)

**In-game help.** With Patchouli installed on client and server, craft the Exora Guidebook from a vanilla book and copper ingot. Its eight age chapters include illustrated Workshop and Electrical setup and troubleshooting. JEI shows vanilla crafting recipes, Mechanical Pressing, Ore Crushing, Wire Drawing and Electronics Assembly. Both integrations are optional. [Dependency versions](docs/DEPENDENCIES.md)

**Proposed next age.** Mechanized expands those parts into steel, material handling and controller-driven lines. [Eight-age route](docs/PROGRESSION.md)

## Development

Use a Java 21 JDK and the checked-in Gradle wrapper. On Windows, use gradlew.bat in place of ./gradlew.

~~~sh
./gradlew build
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithPatchouli
./gradlew runClient -PwithPatchouli -PwithJei
~~~

GitHub Actions builds and tests the mod. The installable JAR is in build/libs. For a dedicated smoke launch, use the runServer task and review Minecraft's EULA if prompted.

## Project documents

- [Vision](docs/VISION.md), [decisions](docs/DECISIONS.md), and [game design](docs/GAME_DESIGN.md)
- [Architecture](docs/ARCHITECTURE.md), [machine interactions](docs/systems/machine-interaction.md), [system specifications](docs/systems/README.md), and [dependency evaluation](docs/DEPENDENCIES.md)
- [Progression](docs/PROGRESSION.md), [age specifications](docs/ages/README.md), [content catalog](docs/CONTENT_CATALOG.md), and [roadmap](docs/ROADMAP.md)
- [Existing saves](docs/SAVE_COMPATIBILITY.md), [design review](docs/DESIGN_REVIEW.md), [contributing](CONTRIBUTING.md), and [changelog](CHANGELOG.md)

Exora is distributed under the MIT License. The Gradle Wrapper retains its Apache 2.0 terms. [Exora license](LICENSE) · [Wrapper license](gradle/wrapper/LICENSE)
