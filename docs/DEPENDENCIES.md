# Build and integration inventory

[Properties](../gradle.properties) pin development versions. [Gradle](../build.gradle) controls what compiles and launches. [Mod metadata](../src/main/resources/META-INF/neoforge.mods.toml) controls installed requirements. All game entries below refer to Minecraft Java **1.21.1** with NeoForge **21.1.268**. Exora ships one MIT JAR without embedded libraries. Only the platform is required to play.

## Platform and build

| Direct requirement | Scope and purpose | Version and boundary |
| --- | --- | --- |
| Java | Build JDK, client and server runtime, tests | Java 21 toolchain. CI uses Temurin 21. No separate JRE in Exora. |
| Minecraft Java Edition | Both sides, game classes, data, codecs and built-in GameTest framework | Exactly `[1.21.1]`. Use the player's installation. Keep game files out of distributions. |
| NeoForge | Both sides, compile, runtime and GameTests. [Entry](../src/main/java/exora/core/Exora.java), events, registries, networking and capabilities | `21.1.268`, metadata `[21.1.268,21.2)`. `javafml` loader range `[1,)` is separate. NeoForge declares LGPL v2.1. |
| Gradle Wrapper and Java plugin | Build only, no player install | [9.2.1 distribution and checksum](../gradle/wrapper/gradle-wrapper.properties). Java plugin included. Keep the [Apache 2.0 terms](../gradle/wrapper/LICENSE). |
| NeoForge ModDevGradle | Build and run setup only, resolves game and loader dependencies, wires `gameTest` | `net.neoforged.moddev` 2.0.149 via [plugin settings](../settings.gradle). The plugin pulls Gradle IDEA Ext 1.2 and Gson 2.10.1. Resolved tooling includes NeoForm 1.21.1-20240808.144430, NeoForm Runtime 2.0.31 and DevLaunch 1.0.2. Upgrade with the wrapper and loader. |

No version catalog, separate mappings override, additional test framework or data generator is configured. `check` compiles [GameTests](../src/gameTest/java/exora) against main output. `runGameTestServer` executes them. The ordinary `test` task has no sources. Client study fixtures and test structures stay outside the release JAR.

## Optional integrations

All three are direct Gradle dependencies. Loader rows are optional and ordered `AFTER` the named mod if present. A missing integration is supported. A present version outside its declared range may prevent startup. Flags act by **presence**. Omit a flag to turn it off.

| Integration | Build scope and launch flag | Installed range, side and license from artifacts |
| --- | --- | --- |
| GeckoLib 4.9.6 | `software.bernie.geckolib:geckolib-neoforge-1.21.1`, `compileOnly` and `gameTestCompileOnly`. Default `runtimeOnly` in development unless `-PwithoutGeckoLib`. | Exora accepts `[4,5)` on both sides. Renderer is client-only. The pin lists Minecraft ≥1.21, NeoForge ≥21.1.150 and an incompatibility with `geckoanimfix`. MIT. |
| Just Enough Items (JEI) 19.64.0.455 | `mezz.jei:jei-1.21.1-neoforge-api` is `compileOnly`. `-PwithJei` adds full `jei-1.21.1-neoforge` at runtime to development runs. | Exora checks `[19.64.0.455,)` on the client. JEI lists NeoForge ≥21.1.238. See the Minecraft range note below. MIT. |
| Patchouli 1.21.1-93-NEOFORGE | `vazkii.patchouli:Patchouli`, `runtimeOnly` with `-PwithPatchouli`. Resources and conditional data in production, reflective API call in the client study only. | Exora checks `[1.21.1-93-NEOFORGE,)` on both sides. Install on both for the guide. The pin lists Minecraft `[1.21.1,1.21.2)` and NeoForge ≥21.0.31-beta. CC BY-NC-SA 3.0. |

**GeckoLib.** [FoundryRenderer](../src/main/java/exora/industry/client/FoundryRenderer.java) selects [GeckoLathe](../src/main/java/exora/industry/client/GeckoLathe.java) only for exactly 4.9.6. Otherwise it animates native parts, including on a client without the library. The `turn` controller uses the [rig](../src/main/resources/assets/exora/geo/object/power_lathe.geo.json) and [track](../src/main/resources/assets/exora/animations/object/power_lathe.animation.json). The development [meter](../src/gameTest/java/exora/client/AnimationDemo.java) needs GeckoLib for `-PanimationDemo`. Check the version guard, controller and both paths before changing the pin. Removing it from a run still requires the compile artifacts.

**JEI.** [ExoraJeiPlugin](../src/main/java/exora/compat/jei/ExoraJeiPlugin.java) is discovered via `@JeiPlugin`. It registers categories, displays, catalysts and clickable areas for pressing, production, thermal exchange, foundry and field processes. There is no custom recipe transfer handler. With JEI absent, ordinary menus and recipes work without those lookups. Keep optional types in [compat/jei](../src/main/java/exora/compat/jei). Test ingredient lookup, byproducts, pack changes and screen hit areas.

The pinned JEI JAR declares Minecraft `[1.21, 1.21.1)`. The resolved FML 4.0.45 `VersionSupportMatrix` also checks 1.21 on 1.21.1. Both the 1.21.1 development client and GameTest server loaded this JEI build. Recheck that combination on loader upgrades. JEI includes **MezzConfig 0.6.6** (MIT, required by JEI on both sides where installed, range `[0.6.3,1.0.0)`). Its optional client `mezz_config_gui` ≥0.5.5 is not an Exora dependency. The JEI API pulls common-api. The full runtime graph includes JEI common, common-api, lib and gui at the JEI pin, MezzConfig API 0.6.6, deduplicating-runner 0.1.0, JetBrains annotations 26.1.0 and JSpecify 1.0.0.

**Patchouli.** [Book definition](../src/main/resources/data/exora/patchouli_books/guidebook/book.json) · [Chapters and entries](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us) · [Guide recipe](../src/main/resources/data/exora/recipe/guidebook.json) · [GuidebookRecipeTest](../src/gameTest/java/exora/equipment/GuidebookRecipeTest.java). The mod-loaded condition omits the book recipe without Patchouli. Removing it from an existing test world can log an unknown `exora:guidebook` when Minecraft prunes learned recipes. The tutorial is optional. Keep operation, construction and recovery understandable in-world.

**Unresolved** — the development client still warns that Patchouli cannot locate JEI keybindings. Search directly in JEI if book shortcuts fail. The press gauge and standalone book open independently. Retest the book shortcut on a packaged client before changing either pin.

## Platform transitives and tools

These come through the platform or development tooling. Do not add them to a player's mod list.

| Resolved dependency | Scope and consumer |
| --- | --- |
| FML loader 4.0.45, NeoForge bus 8.0.5, ModLauncher 11.0.5 | Platform launch and event dispatch on both sides. |
| Sponge Mixin 0.8.7 (`net.fabricmc:sponge-mixin:0.16.4+mixin.0.8.7`), MixinExtras NeoForge 0.5.5 | Platform supplied, compile and runtime on both sides. [Required equipment config](../src/main/resources/exora.equipment.mixins.json) uses Java 21, minimum Mixin 0.8, five common hooks and default injector requirement 1. [ItemStackMixin](../src/main/java/exora/equipment/mixin/ItemStackMixin.java) uses WrapOperation. Run equipment, charge, Mending and service tests after loader changes. |
| DataFixerUpper 8.0.16, Gson 2.10.1 | Minecraft serialization and [reserve profiles](../src/main/java/exora/worlds/ReserveProfile.java), common compile/runtime. Preserve codec parity and reload behavior. |
| LWJGL GLFW 3.3.3, Minecraft rendering and input | Client controls and studies, e.g. [MechanicalPressScreen](../src/main/java/exora/industry/client/MechanicalPressScreen.java). Keep away from dedicated-server initialization. |
| JetBrains annotations 24.1.0, Authlib 6.0.54, Mojang Logging 1.2.7 | Platform compile annotations, including [LoadedBlocks](../src/main/java/exora/core/LoadedBlocks.java). Minecraft supplies player profiles for GameTests and logging for save diagnostics and tests. The development client studies also use JDK management APIs for measurements. |
| Python 3.10+ | Development and CI only. Standard library for [navigation](../tools/check_docs.py), [recipe reachability](../tools/check_progression.py), [petroleum](../tools/check_petroleum.py) and [meter](../art/test_meter/generate.py) checks. |
| CPython 3.13, Pillow 13.0.0, NumPy 2.5.5, SoundFile 0.14.0 | Reproduction environment for [art](../art), [audio](../art/petroleum/works_audio.py) and [census](../tools/asset_census.py), outside Gradle. SoundFile uses CFFI and native libsndfile for Ogg. Native builds vary by environment. Compare exports before changing tools. |
| Blender / bpy 5.2.5, Blockbench with GeckoLib plugin, FFmpeg | Optional authoring and review only. [Rig instructions](ART_AND_UX.md#reproduce-the-bench-meter), [district check](../art/petroleum/district_rig.py), [foundation](../art/foundation/encode.py) and [Workshop](../art/workshop/encode.py) capture encoders. Editor, plugin and FFmpeg builds are unpinned. Workshop video uses libx264 and AAC. |
| GitHub Actions | [CI only](../.github/workflows/ci.yml), Ubuntu latest, checkout v6, setup-java v5, setup-gradle v5 and upload-artifact v4.6.2 pinned by commit. |

## Check resolved versions

Gradle Plugin Portal and NeoForge supply plugin resolution. ModDevGradle supplies platform repositories. [Project repositories](../build.gradle) add group-filtered Cloudsmith for GeckoLib and BlameJared for JEI and Patchouli. Inspect resolved graphs for the exact platform, native and plugin transitives instead of maintaining a second lockfile in prose.

~~~sh
./gradlew buildEnvironment
./gradlew dependencies -PwithJei -PwithPatchouli
./gradlew dependencies --configuration runtimeClasspath -PwithoutGeckoLib
./gradlew dependencyInsight --configuration compileClasspath --dependency mixinextras
~~~

Inspect `compileClasspath`, `runtimeClasspath`, `gameTestCompileClasspath` and the run-specific classpaths. Compare resolved JAR metadata and nested JARs with expanded `META-INF/neoforge.mods.toml` in `build/libs`. Check the [integration matrix](../CONTRIBUTING.md#choose-evidence-for-the-change), including dedicated startup, before accepting upgrades. Preserve [Exora's license](../LICENSE) and third-party notices. Keep third-party code, tools and assets separate. Check redistribution and attribution terms before copying anything.

## Integration policy

Keep foundational behavior inside Exora. Before accepting a dependency, identify the player benefit, exact loader and game version, side, maintained API, license and distribution terms. Measure startup, compatibility and runtime cost. Record the native fallback, removal path and tests with the library present and absent. Recheck assumptions on upgrades.

Alternate recipe viewers, overlays, extra equipment slots, scripting, physics engines and loader bridges remain deferred. Reviewing another project creates no runtime requirement. Borrow design lessons such as separate environmental queries, bounded vehicle inputs and server-validated equipment actions. Use original implementation, branding and assets. Recheck rights at the precise upstream revision before reuse.

The proposed [Valkron collection](COSMIC_ENGINEERING.md#valkron-collection) requires documented permission, separate identifiers, tested coexistence and a recoverable migration plan. The current build has no Valkron dependency.
