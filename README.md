# Exora

Exora is a survival engineering mod for **Minecraft Java 1.21.1**. Make a plate by hand, power a machine shop, then turn the shop's output into a steel foundry and a working oil field. Recipes depend on physical materials, tools and power. You can trade parts, share equipment or keep a line running by hand.

[What can I build?](docs/PROGRESSION.md) · [What's next?](docs/ROADMAP.md) · [Documentation](docs/README.md) · [Contributing](CONTRIBUTING.md)

![A running Pumpjack, Field Still and Field Engine](docs/images/first-oil.png)

## Play

Start with a [Workshop Hammer, Mechanical Press and Hand Crank](docs/WORKSHOP.md). Turn plates into shafts and wire for your [first electrical circuit](docs/ELECTRICAL.md#first-circuit). Existing systems include steam power, batteries, surveying, powered equipment, [steelworking and conveyors](docs/MECHANIZED.md), and [six petroleum projects](docs/PETROLEUM.md). This revision covers the overhaul through [Electrical F](docs/ELECTRICAL.md#phase-f-workshop-utilities). Aim at a floor block and press **K** for free [furnace plans](docs/CONSTRUCTION.md). Earlier playable systems remain available.

The [eight-age design](docs/VISION.md) extends to factories, vehicles and spaceflight. These later projects are under development or in design. Check the stage links above for individual features.

Use **Java 21** and **NeoForge 21.1.268** (the development version). Installed builds accept NeoForge 21.1.268 up to, but excluding, 21.2. JEI, Patchouli and GeckoLib are [optional](docs/DEPENDENCIES.md). With Patchouli on both sides, craft the Exora Guidebook from a book and a copper ingot. Back up the complete world before upgrading and keep client and server builds matched. See [save support](docs/ARCHITECTURE.md#save-support).

## Build

Use a JDK 21 and the checked-in wrapper from the repository root. On Windows substitute `.\gradlew.bat` for `./gradlew`.

~~~sh
./gradlew build
./gradlew runGameTestServer
./gradlew runClient
~~~

Find the mod JAR in `build/libs/`. The [contributor guide](CONTRIBUTING.md) covers dedicated servers, optional integrations and feature-specific checks.

[Changes](CHANGELOG.md) · [MIT license](LICENSE) · [Gradle Wrapper license](gradle/wrapper/LICENSE)
