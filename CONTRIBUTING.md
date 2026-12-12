# Contributing

Start with the [design guide](docs/README.md) and the next [vertical slices](docs/ROADMAP.md). A design change should update its owning system, the affected age and inventory, and a concrete validation checkpoint. Preserve shipped Workshop and Electrical behavior. New items and interfaces need an observed user-facing purpose and JEI/Patchouli coverage when applicable.

Use the Java 21 JDK, NeoForge development commands, and Gradle wrapper documented in the [README](README.md). Import the root as a Gradle project in your IDE.

1. Start with the [roadmap](docs/ROADMAP.md), [confirmed decisions](docs/DECISIONS.md), and relevant design files. Describe the player-facing outcome and the boundary of the change.
2. Follow the existing package boundaries and Minecraft naming conventions. For recipes, tags, and progression definitions, document pack override behavior and cover invalid data in the relevant tests.
3. Keep new gameplay compatible with a dedicated server. For features that write persistent data, check reloads and include how older saves are handled. For multiplayer features, exercise permissions and concurrent actions where relevant.
4. Run `./gradlew build`. Use `./gradlew runClient` or `./gradlew runServer` for applicable smoke checks. For gameplay changes, describe what you played through and which checks remain.
5. Run `python tools/check_progression.py` and `python art/test_meter/generate.py --check` with Python 3.10+. CI checks both. For animated work, follow the [editor and client checks](docs/ASSETS.md).
6. Update the affected design files and changelog. Credit external assets and dependencies and document their licenses.

Exora uses the MIT License. Retain third-party notices and identify the source and terms of any external material you add. [License](LICENSE)
