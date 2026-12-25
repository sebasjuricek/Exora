# Exora 2.0 · Engineering and art foundations

**Historical report · M1 and M2 merged in [PR #31](https://github.com/sebasjuricek/Exora/pull/31)** · Minecraft Java 1.21.1 · NeoForge 21.1.268 · Java 21

![Enamel press and charging dock in the development yard](images/foundation/enamel.png)

[Watch the four-second motion and sound study](images/foundation/motion.mp4) · [Compare finishes](ASSET_CENSUS.md#finish-decision) · [Browse the original 1,528 census entries](https://github.com/sebasjuricek/Exora/blob/d35c08a/docs/asset-census.csv)

## Assignment and disposition

Start from `8b57c85` on main, the merge of [PR #30](https://github.com/sebasjuricek/Exora/pull/30). Deliver one unmerged review from `codex/exora-2-engineering-art-foundations`. M1 makes recipe checks agree and keeps one shared machine trustworthy through contention and interruption. M2 establishes a reproducible visual direction and tests it in game. Follow the [roadmap](ROADMAP.md), [scope](SCOPE.md), [architecture](ARCHITECTURE.md), [presentation standard](ART_AND_UX.md) and [validation rules](../CONTRIBUTING.md).

| Assignment | Implementation evidence | Disposition |
| --- | --- | --- |
| 02a · parity | `abd030e` · [GasContractTest](../src/gameTest/java/exora/industry/GasContractTest.java), [progression](../tools/check_progression.py) | Installed costs and recipes preserved |
| 02b · named view | `2564bdf` and `08d2cf3` · [AssemblyView](../src/main/java/exora/industry/AssemblyView.java), [bench fixtures](../src/gameTest/java/exora/industry/AssemblyContractTest.java) | Shared client/server observations, working hopper path |
| 02c · authority and recovery | `36ee9ec` and `7ab9351` · [menu](../src/main/java/exora/industry/AssemblyMenu.java), [save validation](../src/main/java/exora/industry/AssemblySave.java), [guidebook](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_machining.json) | Local bench only, matching client and server required |
| 03a · census and finishes | `a41865f` · [inventory, gaps and choice](ASSET_CENSUS.md) | Two prototype finishes, one recommended direction |
| 03b · interaction and cost | `acf7390` · [rig](../src/gameTest/java/exora/client/StudyModels.java), [panels](../src/gameTest/java/exora/client/StudyPanel.java), [profile](../src/gameTest/java/exora/client/StudyCost.java) | Playable development studies, pending production and human review |

**Release boundary.** M1 changes the existing Assembly Bench, validation, help and save support. M2 adds opt-in test material outside the production artifact. No mass replacement, general action framework, Workshop overhaul, factory orders or new progression. Stop here pending authorization for M3.

## Engineering evidence

### Recipe parity

The [audit](AUDIT.md) reproduced a false pass at 25 FE/t for dress and 17 FE/t for rigid. The offline checker previously used a common ceiling of 32. The [shared fixture](../src/gameTest/resources/exora/gas_orders.json) now identifies all 13 installed lookups, ordered grades, flow directions and individual ceilings. The Java test compares the fixture with every installed order and decodes both the limit and one above. The Python checker also enforces delta range, net balance, energy and correct lookup. Actual negative traces from in-memory copies follow.

~~~text
gas_house/dress: rate 25 outside 1..24
gas_house/rigid: rate 17 outside 1..16
~~~

Set the offending recipe's `rate` to the stated maximum or below and rerun both checks. A furnace formerly supplied slag in the reachability model whenever it made steel. Slag now requires a separate second-port fact. Disable that fact and steel remains reachable while slag disappears. The installed [furnace tests](../src/gameTest/java/exora/industry/FoundryTest.java) exercise both structures. This is reachability. It does not prove resource counts or throughput.

### A shared workbench

Previously, a numeric position could refer to a different recipe after reload, and an older choice could become valid again after two operators cycled the list. The server now binds the desired ID to a viewer, open container session, owning machine UUID and revision. It rechecks the live block, level, ticking chunk, range, player and server interaction permission. It also guards ordinary inventory clicks and quick moves. No remote capability or ownership system was introduced.

| Case | Observed result |
| --- | --- |
| Wide cost and final payment | Named status, draw, buffer, cost and paid work agreed with existing menu words at 2,147,483,640 of 2,147,483,647 FE. Only 7 FE could enter. Exactly one product after reload. |
| Reload with identical keys | Replacing the recipe map invalidated the old choice. A full integrated-server data-pack reload also rejected an old binding. The fresh client action selected the linear actuator. |
| Two concurrent menu holders | Only the first selection advanced. The stale peer, replay, wrong recipe type, wrong viewer, legacy index and reused menu number could not advance it. Competing quick moves took one actuator. |
| Lost access and replacement | Spectator, distant click and distant transfer denied. Old menu, old capability and wrong UUID could not operate a replacement bench in the same position. |
| Power loss and restart | A fresh client queued two sets of inputs, spent 37 of 3,840 FE, then stopped with one set reserved. A separate JVM reopened the same owner, recipe, paid FE and queued rod. Physical hoppers fed and collected across a save/load boundary on the dedicated runner. |
| Unsupported data | Before this change a rejected job could disappear on save. Unknown bench or job versions, a negative spent value and a wrong inventory size suspended the machine and preserved the original record. The ordinary loot drop carried sealed data. Restoring the valid record completed a retired recipe with the last 9 FE. |

**Upgrade.** Back up the full stopped world with its current mods, packs and configuration. Upgrade both sides. Existing unversioned benches migrate on save. Never edit a version number to force a downgrade. [Supported schemas and backup procedure](ARCHITECTURE.md#supported-saves-and-recovery).

## Art and interaction

**Choose the oxidized enamel trial.** Keep warm porcelain for dial faces and insulators. Give sliding steel the brightest edges, expose the copper path and use a narrow stripe only at a moving hazard. The [alternate finish](images/foundation/limestone.png) makes the porcelain terminals blend into the housing. Compare [the stroke](images/foundation/stroke.png), [value-only materials](images/foundation/values.png), [night](images/foundation/night.png), [night fault](images/foundation/night-stop.png), [torchlight](images/foundation/torch.png) and [torchlit fault](images/foundation/torch-stop.png). The dark shot makes the pilot easy to find but leaves the dial hard to read. Retain a panel reading. Test localized instrument light before rollout.

| Spindle, carriage and tailstock | Separate service paths |
| --- | --- |
| ![Working lathe](images/foundation/lathe.png) | ![Keyed power line passing above a flanged pipe](images/foundation/crossing.png) |
| A three-jaw chuck turns with the work. A supported slide travels under the tool. Inspect the [right](images/foundation/side-1.png), [back](images/foundation/side-2.png) and [left](images/foundation/side-3.png). | Square clamps and ribbed insulators carry FE. A lower blue pipe uses collars and bolts. An air gap and separate supports prevent the crossing from reading as a branch. |

### One task per panel

| Live Assembly Bench | Ports on the same menu |
| --- | --- |
| ![Bench with JEI and paused linear actuator](images/foundation/flow.png) | ![Port roles beside the existing slots](images/foundation/ports.png) |

The [installed screen](images/foundation/bench.png) retains existing behavior with ID-based selection. The trial above uses the real synchronized view, item slots and server selector. Follow the inputs to the result and read actual draw separately from paid FE. **P** toggles ports without moving any slot. The next choice is unavailable during a reservation. JEI stayed beside the inventory at the measured scale.

![Rear outlet D and the interactive fault sheet](images/foundation/outlet.png)

**D** marks the matching rear fitting on a scaled nine-level tower. The sheet shows the next three products together. A 4,000 mB tank holding 4,000 mB needs 200 mB drained before the next Still Bottoms output can fit. The plate, level, warning flag, letter and remedy survive [grayscale and expanded text](images/foundation/expanded.png). The first long-text run overlapped the locate control. The final layout measures wrapped lines and moves the button and case together. The tower uses a scripted [Tower Yard](baseline/TOWER_YARD.md) case. It issues no live plant command.

### Editable masters

- [Solid model and pose source](../src/gameTest/java/exora/client/StudyModels.java) uses a 32-unit block with bottom Y and centered X/Z. The camera sees +Z. Rotate 180° around Y for a north-facing production export. Wheel, chuck, pointer, crank and tool move around local pivots. The tower is a miniature elevation. It does not define a replacement collision shape.
- [Material and audio master](../art/foundation/generate.py) builds paired 256 × 128 atlases of 32-pixel tiles. It synthesizes a metal strike with delayed return, a two-stage detent and a two-second periodic spindle loop at 44.1 kHz mono. [Subtitles](../src/gameTest/resources/assets/exora_study/lang/en_us.json) and block-category playback accompany the cues. The demo caps simultaneous spindle loops at four and releases them at scene changes. These are scripted auditions. Production cues must follow actual accepted work and unload.
- The motion clip uses actual Minecraft frames at fixed pose steps and a separately timed mix of the three masters. It contains no desktop or microphone recording. Production should bake static housings, preserve the native fallback and interpolate the moving subassemblies from authoritative state. Keep the silhouettes and controls readable with effects off.

## Cost

[64-instance scene](images/foundation/sixty-four.png) · [Native CSV](images/foundation/native.csv) · [Optional integrations CSV](images/foundation/optional.csv)

Windows 11, Core i9-13950HX and RTX 4070 Laptop GPU. 1440 × 900, GUI scale 3, FOV 52, five-chunk view and simulation distances, VSync off. One run per configuration. Each case discards 60 frames and samples 180 consecutive render-thread intervals. Numbers are median / 95th percentile in milliseconds. Allocation covers the whole render thread. Server figures in the CSV are rolling integrated tick averages and include adjacent scenes.

| Submitted lathes | Active loops | Native ms | GeckoLib + JEI + Patchouli ms | Optional bytes/frame |
| --- | ---: | ---: | ---: | ---: |
| Empty yard | 0 | 0.439 / 0.860 | 0.428 / 0.869 | 60,374 |
| 1 still | 0 | 0.513 / 0.885 | 0.467 / 0.873 | 64,908 |
| 1 working | 1 | 0.510 / 0.874 | 0.490 / 0.925 | 64,870 |
| 16 still | 0 | 0.969 / 1.341 | 1.382 / 2.046 | 117,747 |
| 16 working | 4 | 0.973 / 1.394 | 1.229 / 1.446 | 117,355 |
| 64 still | 0 | 2.919 / 4.085 | 3.632 / 4.588 | 288,672 |
| 64 working | 4 | 2.761 / 3.660 | 3.609 / 4.615 | 288,377 |
| 64 effects off, quiet | 0 | 2.936 / 3.894 | 3.637 / 4.656 | 288,311 |

**Implication.** With optional integrations, 64 working lathes added about 3.18 ms median and 228 KB of allocation per frame over the empty yard. Static submission was nearly as costly. The first priority is baking and culling shells. The small differences between still and moving cases do not isolate audio cost. Both runs used the same native study renderer. The benchmark created zero extra synchronized machines by design. It measures presentation, not 64 operating server entities or network throughput. The bench binding is sent on change. No packet bandwidth claim is made.

## Reproduce

Use the [pinned Python environment](../CONTRIBUTING.md) and the checked-in Gradle wrapper. Substitute `./gradlew` for `.\gradlew.bat` off Windows. All three dedicated runs passed **137 required tests each**. The Java build compiled production and GameTest sources. Release JAR inspection found the bench classes and no study code or assets.

~~~sh
python -B tools/check_progression.py
python -B tools/check_petroleum.py
python -B art/foundry/generate.py --check
python -B art/petroleum/generate.py --check
python -B art/petroleum/works_audio.py --check
python -B art/petroleum/district_rig.py
python -B art/test_meter/generate.py --check
python -B tools/asset_census.py --check
python -B art/foundation/generate.py --check
./gradlew build
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithoutGeckoLib
./gradlew runGameTestServer -PwithJei -PwithPatchouli
~~~

The progression result was 208 recipes and 37 prerequisites. The petroleum bill check rejected five invalid startup dependencies. Clearance was 0.953 px for the district rig. The material, audio and census checks reproduced the checked-in outputs.

The [client harness](../src/gameTest/java/exora/client/FoundationStudy.java) owns `run/foundation`. Use an isolated checkout. It creates a marked disposable world, runs a fresh or restart assertion, writes captures under `studies` and exits. Preserve copies between configurations because later runs reuse the filenames. Motion uses a second world under the same isolated game directory. The optional encoder uses FFmpeg on PATH, tested with FFmpeg 9.0.2.

~~~sh
./gradlew runClient -PfoundationStudy=pair -PwithJei -PwithPatchouli
./gradlew runClient -PfoundationStudy=review -PwithoutGeckoLib
./gradlew runClient -PfoundationStudy=review -PwithJei -PwithPatchouli
./gradlew runClient -PfoundationStudy=motion
python -B art/foundation/encode.py
~~~

## Remaining checks and M3 handoff

- The dedicated GameTest server used independent simulated players. There was no two-human remote session, reconnect under real latency, live claim-mod exercise or standalone `runServer` world. There was no accepted EULA in this fresh checkout. A real integrated client covered process restart and full resource reload. Test a production backup separately before deployment.
- The review covers scripted camera poses and faults, rotations, material and panel grayscale, reduced motion, quiet operation and expanded English. It does not cover every lighting/state combination, every GUI scale or language, human narration comprehension, a new player's unaided recovery, lower-end hardware, production collision clearance or simultaneous factory load. No mass rollout is approved.
- **M3 recommendation.** Record the first plate, shaft and a 16-plate manual run before changing the press. Keep the first stroke deliberate. Prototype held assistance with server-side release, range and unload cancellation. Keep escrow, completed output and paid work separate. Test an obstructed tray, a disconnect, two operators and a recovered batch. Compare inputs and elapsed time with and without optional help. Bake the static press first, then add the ram, crank and contact cue. Run a new-player recovery trial before multiplying variants. No M3 implementation is included.
