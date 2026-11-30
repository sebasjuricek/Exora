# Exora

Exora is a planned industrial technology expansion for Minecraft Java Edition 1.21.1 and NeoForge. Its eight ages follow a workshop as it grows into an automated industry, then a civilization with infrastructure across worlds. Research unlocks knowledge. Machinery, materials, power, and engineering milestones make that knowledge usable.

The repository currently contains a buildable development scaffold and design documents. The only Java entry point loads Exora and writes a startup message. Workshop gameplay is planned for the first feature milestone. The standard mod design includes all documented age technologies and projects, with survival research and engineering unlocks.

## Development

Install a Java 21 **JDK** and make it available to Gradle. Use the checked-in wrapper. On Windows, substitute `gradlew.bat` for `./gradlew`.

```sh
./gradlew build
./gradlew runClient
```

The client needs a graphical display. Check for Exora in the Mods screen and for `Exora development scaffold loaded` in `run/client/logs/latest.log`. The Gradle development JAR is created in `build/libs/`. GitHub Actions runs the build on pushes and pull requests.

To check the dedicated server, run `./gradlew runServer`. If Minecraft requests EULA acceptance, review `run/server/eula.txt` and accept the EULA yourself if you agree, then run the command again. Use `stop` to shut down a running server.

## Project documents

- [Vision](docs/VISION.md), [confirmed decisions](docs/DECISIONS.md), and [game design](docs/GAME_DESIGN.md)
- [Architecture](docs/ARCHITECTURE.md), [system specifications](docs/systems/README.md), and [dependency evaluation](docs/DEPENDENCIES.md)
- [Progression](docs/PROGRESSION.md), [research](docs/RESEARCH.md), [age specifications](docs/ages/README.md), and [content catalog](docs/CONTENT_CATALOG.md)
- [Development roadmap](docs/ROADMAP.md), [design review](docs/DESIGN_REVIEW.md), [contributing](CONTRIBUTING.md), and [changelog](CHANGELOG.md)

Exora is distributed under the MIT License. The Gradle Wrapper retains its Apache 2.0 terms. [Exora license](LICENSE) · [Wrapper license](gradle/wrapper/LICENSE)
