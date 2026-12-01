# Exora

Exora is a planned industrial technology expansion for Minecraft Java Edition 1.21.1 and NeoForge. Its eight ages follow a workshop as it grows into an automated industry, then a civilization with infrastructure across worlds. Research unlocks knowledge. Machinery, materials, power, and engineering milestones make that knowledge usable.

You can commission the Workshop in survival. Shape a Metal Blank with the Workshop Hammer, then bring a copper ingot and an iron ingot to the Research Bench to learn Mechanical Working. Start a hand-cranked press job, craft a Workshop Shaft Assembly from an iron plate, and present it at the bench to open Age II. You keep the assembly for future machinery. [Survival walkthrough](docs/ages/01-workshop.md#p3-survival-walkthrough) · [Workshop recipes](docs/catalog/01-workshop.md#manual-crafting-p1)

Learn optional Rotary Drives at the same bench after delivering a plate. A Water Wheel, straight shafts and corner couplers can keep your press running while you work elsewhere in the shop. [Rotary walkthrough](docs/ages/01-workshop.md#p4-survival-walkthrough)

The proposed campaign grows from a rechargeable field kit to programmable factories, reusable spacecraft and the Exora Nexus. Each age requires a selected engineering project. Vehicles, equipment families, industrial branches and most megaprojects are elective survival unlocks. [Campaign path](docs/PROGRESSION.md) · [Development roadmap](docs/ROADMAP.md)

## Development

Install a Java 21 **JDK** and make it available to Gradle. Use the checked-in wrapper. On Windows, substitute `gradlew.bat` for `./gradlew`.

```sh
./gradlew build
./gradlew runClient
```

The client needs a graphical display. Check for Exora in the Mods screen. Run `./gradlew runGameTestServer` to exercise Workshop crafting, hammer wear, press recovery, shared research, commissioning and routed rotary work on the server. The installable mod JAR is created in `build/libs/`. GitHub Actions runs the build and GameTests on pushes and pull requests.

To check the dedicated server, run `./gradlew runServer`. If Minecraft requests EULA acceptance, review `run/server/eula.txt` and accept the EULA yourself if you agree, then run the command again. Use `stop` to shut down a running server.

## Project documents

- [Vision](docs/VISION.md), [confirmed decisions](docs/DECISIONS.md), and [game design](docs/GAME_DESIGN.md)
- [Architecture](docs/ARCHITECTURE.md), [system specifications](docs/systems/README.md), and [dependency evaluation](docs/DEPENDENCIES.md)
- [Progression](docs/PROGRESSION.md), [research](docs/RESEARCH.md), [age specifications](docs/ages/README.md), and [content catalog](docs/CONTENT_CATALOG.md)
- [Development roadmap](docs/ROADMAP.md), [design review](docs/DESIGN_REVIEW.md), [contributing](CONTRIBUTING.md), and [changelog](CHANGELOG.md)

Exora is distributed under the MIT License. The Gradle Wrapper retains its Apache 2.0 terms. [Exora license](LICENSE) · [Wrapper license](gradle/wrapper/LICENSE)
