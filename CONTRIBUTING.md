# Contributing to Exora

## Add or change one technology

1. Find the [age, phase and stage](docs/PROGRESSION.md) or search for the machine. Define the observable outcome, physical inputs, consumers and failure case. Check the linked source and tests. If the technology is new, agree the consequential design with the owner. Add a stage only for a distinct capability. Keep related parts together.
2. Branch from updated `main` or resume the existing review. Use the [source map](docs/ARCHITECTURE.md#find-a-feature) to find an analogous registrar, codec, menu, machine, fixture and asset master. Reuse them where they fit. Keep implementation in its domain package. Check [dependencies](docs/DEPENDENCIES.md) before introducing a library.
3. Implement the smallest complete change. Keep authority on the server and client presentation separate. Preserve registry, pack, save and network contracts. Trace materials, FE and fluids through interruption and recovery. Protect the manual route. Use [original art, motion, sound and readable feedback](docs/ART_AND_UX.md). Update applicable JEI displays and Patchouli help.
4. Check the change below. Link one owning spec, implementation and regression from the stage. Maintain recipes and numbers at their source. Record proposals and owner decisions separately from implemented behavior. Update [scope](docs/SCOPE.md) only when a family changes.

## Maintain the owning page

Start with [How to Update Documentation](docs/README.md#how-to-update-documentation). A new independent subject needs an index link and a clear boundary. Keep history in Git. Edit the owning section and affected references in place. Update status only when evidence changes and roadmap priorities only when delivery changes. Avoid duplicate status tables, archives and replacement editions.

For example, to check a blocked tower outlet, open [III-C4](docs/PROGRESSION.md#iii-c4--tower-yard), trace the D port through the plan, screen, recipe and renderer, then run the linked rotation and obstruction cases. Check a second machine only if it shares the affected contract.

## Choose evidence for the change

Start with the smallest check that can catch the regression. Inspect a failure before repeating an expensive run. Use JDK 21 and the wrapper (`.\gradlew.bat` on Windows). Python checks below use Python 3.10+ unless specified.

| Change | Start here | Expand when relevant |
| --- | --- | --- |
| Prose and navigation | `git diff --check` and `python -B tools/check_docs.py` for index coverage, subject names, local files, images, heading anchors and book references | Compare status and physical claims with installed code and data. No game launch for prose alone. |
| Small Java fix | `./gradlew compileJava gameTestClasses` and the affected regression | For a machine run the named tests in a disposable development world or use the dedicated task below. Compilation alone does not run them. |
| Machine, recipe or menu | Test the matching rig, including successful use, loss of supply, full output, recovery and reload | Cover restart, denied actions, competing users, hoppers, pack changes and client presentation where affected. Verify supported save layouts on a copy. |
| Shared contract or integration | `./gradlew build`, affected offline checks and the relevant dedicated variants below | Exercise all consumers, native fallbacks and both client and server sides. Change one flag at a time to isolate a failure. |
| Release candidate | Full [CI matrix](.github/workflows/ci.yml), clean build, installed JAR and applicable asset checks | Verify packaged clients, optional combinations, dedicated startup, real multiplayer, data reload, upgrade and restart. Record limits. |

The dedicated task runs the Exora namespace. It does not select a single Java test class. Use the stage's named method or fixture to investigate failures. Choose the commands that exercise the change.

~~~sh
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithoutGeckoLib
./gradlew runGameTestServer -PwithJei
./gradlew runGameTestServer -PwithPatchouli
./gradlew runGameTestServer -PwithPatchouli -PwithJei
./gradlew runClient -PwithPatchouli -PwithJei
~~~

Use the relevant configurations locally and the [CI matrix](.github/workflows) for integration. Use `./gradlew runClient -PwithoutGeckoLib` for a client without optional mods. For guide changes open the affected entries and check links and diagrams in game. For live multiplayer use `runServer` on an isolated local test world with matching builds. Check the EULA and server configuration first. Test two simultaneous users, denied actions and disconnect where applicable. Keep offline development profiles bound to loopback.

**Recipes, industry and power.** Verify survival both with and without optional automation. Reconcile quantities and rates separately from reachability. Include a changed pack, a rejected input and a blocked output when they affect the change.

~~~sh
python -B tools/check_progression.py
python -B tools/check_petroleum.py
~~~

The petroleum command checks current bills. Its optional `--compare-study` mode also prints a separate four-product experiment that never shipped. Use only the installed calculations for live costs.

For a furnace or Construction Setter change, run the two [furnace client launches](docs/ART_AND_UX.md#industrial-furnace) and the [construction fixture](docs/CONSTRUCTION.md#client-fixture). Use their isolated directories. Re-run capture before each restore. Check that a repaired batch delivers both returns with only the unpaid FE.

**Art and interaction.** Use the [standard](docs/ART_AND_UX.md) and reproduce affected masters. For the existing production checks use an isolated CPython 3.13 environment with Pillow 13.0.0, NumPy 2.5.5 and SoundFile 0.14.0. The district rig checks rotor clearance without an editor. [Export instructions](docs/ART_AND_UX.md#mechanized-steel-shop) and [district rig](docs/PETROLEUM.md#power-district-asset-sources) describe the optional studies.

~~~sh
python -B art/test_meter/generate.py --check
python -B art/foundry/generate.py --check
python -B art/petroleum/generate.py --check
python -B art/petroleum/works_audio.py --check
python -B art/petroleum/district_rig.py
python -B tools/asset_census.py --check
python -B art/foundation/generate.py --check
python -B art/workshop/generate.py --check
python -B art/electrical/generate.py --check
python -B art/manufacturing/generate.py --check
python -B art/utility/generate.py --check
python -B art/steam/generate.py --check
python -B art/equipment/generate.py --check
python -B art/construction/generate.py --check
~~~

[Electrical captures and restart](docs/ELECTRICAL.md#reproduction) use a disposable world under `run/electrical`. [Manufacturing checks](docs/ELECTRICAL.md#manufacturing-fixture) use `run/manufacturing`. [Utility capture and restart](docs/ELECTRICAL.md#utility-fixture) use `run/utility`. [Steam capture and restart](docs/ELECTRICAL.md#steam-fixture) use `run/steam`. [Equipment capture and restart](docs/ELECTRICAL.md#equipment-fixture) use `run/equipment`. [Construction capture and restart](docs/CONSTRUCTION.md#client-fixture) use `run/construction`.

[Workshop capture instructions](docs/WORKSHOP.md#reproduction) use a separate disposable `run/workshop` fixture. Never store player worlds in the fixture directories.

[Industrial Materials capture and restart](docs/ART_AND_UX.md#industrial-materials) exercises the live catalog, substitution, equipment restrictions and bench display in `run/materials`. Run capture before restart. Keep player saves outside the disposable fixture.

[Power Lathe studies](docs/ART_AND_UX.md#precision-machining) use the disposable `run/machining` directory. Run `-PmachiningStudy=capture` then `restore` on the same installation. Use `cost` separately to measure the production machines. Keep player worlds out of this directory.

[Assembly Bench studies](docs/ART_AND_UX.md#industrial-assembly) use their own disposable `run/assembly` world. Run `runClient -PassemblyStudy=capture` then `runClient -PassemblyStudy=restore` with matching options. The second launch spends the last FE on five paid jobs, checks output and exercises rotated benches. Run `runClient -PassemblyStudy=cost` separately. Never use a player save for these studies.

[Handling studies](docs/ART_AND_UX.md#mechanical-handling) use `run/handling`. Run `runClient -PhandlingStudy=capture`, then `runClient -PhandlingStudy=restore` on the same installation to check three interrupted parcels and the block indicators. Run `runClient -PhandlingStudy=cost` separately. Use `runClient -PhandlingStudy=guide -PwithPatchouli -PwithJei` to inspect the crafting pages and line diagram. This fixture clears and rebuilds its own workshop.

[Foundation capture instructions](docs/ART_AND_UX.md#reproduce-the-study) describe the opt-in fixture. Its dedicated `run/foundation` directory contains disposable worlds, client options and review output. Keep player saves out of that directory.

Regenerate only intended outputs. Review in the editor and client when changing presentation. Include comparable captures or audio evidence, licensing and exact reproduction steps. Keep third-party notices and record new dependencies. [License](LICENSE)

## Resume unfinished work

Use the open PR description or one local note. Record the branch, base and relevant files, what changed, actual checks and configurations, remaining evidence, unresolved decisions and next action. Compare the note with Git before resuming. Record lasting decisions [once](docs/DECISIONS.md).

## Delivery

Make coherent commits. Describe player impact, checks performed, gaps, compatibility risks and owner decisions. Update the [changelog](CHANGELOG.md) for player-facing changes. Open or update the requested PR against the verified base and leave it unmerged. Respect local-only and review-only requests. If work spans sessions, leave a [short handoff](#resume-unfinished-work) and reuse verified results for unchanged behavior.
