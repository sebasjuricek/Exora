# Contributing to Exora

Start at the [2.0 guide](docs/README.md) and identify the authorized [milestone and its checkpoints](docs/ROADMAP.md). Follow [AGENTS.md](AGENTS.md) and the [assignment card](docs/ASSIGNMENTS.md#standard-assignment-card). Keep historical operating notes in [the baseline library](docs/baseline/README.md) available for comparison. Put new requirements in their owning specification.

## Choose evidence for the change

**Documentation only.** Check `git diff --check` against the base, local links, image paths and heading anchors. Check historical claims against their pinned source. Run inexpensive relevant validators when a document relies on their results. No Gradle or client run is needed for prose alone.

**Implementation.** Keep focused checks close to each change, fix regressions and repeat affected cases. Combine expensive checks at meaningful integration points and before delivery. Record evidence by step and across the milestone. Use JDK 21 and `./gradlew build`. On Windows use `.\gradlew.bat`. A build compiles GameTests. Run affected behavior on the dedicated GameTest server as well. Add a regression fixture for the important failure case. Test a representative clean start, restart and data reload. Record which optional integrations and client/server versions were present.

~~~sh
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithoutGeckoLib
./gradlew runGameTestServer -PwithPatchouli -PwithJei
./gradlew runClient -PwithPatchouli -PwithJei
~~~

Use the relevant configurations locally and the [CI matrix](.github/workflows) for integration. Launch a plain client for required fallbacks. For live multiplayer use `runServer` on an isolated local test world with matching builds. Check the EULA and server configuration first. Test two simultaneous users, denied actions and disconnect where applicable. Keep offline development profiles bound to loopback.

**Recipes, industry and power.** From the root use Python 3.10+ for the standard-library checks. Verify survival both with and without optional automation. Reconcile quantities and rates separately from reachability. Include a changed pack, a rejected input and a blocked output when they affect the change.

~~~sh
python -B tools/check_progression.py
python -B tools/check_petroleum.py
python -B art/test_meter/generate.py --check
~~~

**Art and interaction.** Use the [standard](docs/ART_AND_UX.md) and reproduce affected masters. For the existing production checks use an isolated CPython 3.13 environment with Pillow 13.0.0, NumPy 2.5.5 and SoundFile 0.14.0. The district rig checks rotor clearance without an editor. [Historical export instructions](docs/baseline/ASSETS.md) and [district rig](docs/baseline/POWER_DISTRICT.md) describe the optional studies.

~~~sh
python -B art/foundry/generate.py --check
python -B art/petroleum/generate.py --check
python -B art/petroleum/works_audio.py --check
python -B art/petroleum/district_rig.py
python -B tools/asset_census.py --check
python -B art/foundation/generate.py --check
python -B art/workshop/generate.py --check
~~~

[Workshop capture instructions](docs/WORKSHOP.md#reproduction) use a separate disposable `run/workshop` fixture. Never store player worlds in the fixture directories.

[Foundation capture instructions](docs/FOUNDATIONS.md#reproduce) describe the opt-in fixture. Its dedicated `run/foundation` directory contains disposable worlds, client options and review output. Keep player saves out of that directory.

Regenerate only intended outputs. Review in the editor and client when changing presentation. Include comparable captures or audio evidence, licensing and exact reproduction steps. Keep third-party notices and record new dependencies. [License](LICENSE)

## Delivery

Identify the base and head, player impact, acceptance evidence, exact checks and skipped checks, breaking changes, known risks and next milestone. Link the changed specification and update the [changelog](CHANGELOG.md). Use verified results within the same milestone without a separate review per step. For another branch’s prerequisite, confirm its actual revision is present. Follow the requested delivery scope and leave review branches unmerged unless explicitly instructed otherwise.
