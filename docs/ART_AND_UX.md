# Art, sound and interaction standard

**Design target.** Build a shop a player could sketch from memory. Trace the stock through a press, the shaft through a turbine and the sample through a scientific instrument. Give the ram room to travel, support the shaft on bearings and leave space to open the sample chamber. Detail should explain how the object is built, where to stand and what to touch. Aim for clean, believable industrial and scientific equipment that feels at home beside Minecraft blocks.

**Creative direction.** The owner chooses significant changes to each family’s visual and sound identity. Within that direction, use original or explicitly licensed models, textures, motion, panels, illustrations and cues. Compare alternatives in the world. Judge them by character, physical credibility, clarity during play, family resemblance and measured cost. The examples below are starting points. An earlier asset, prototype or sample value sets no permanent constraint.

[Age identity](#a-family-resemblance-across-eight-ages) · [Interaction](#interaction-grammar) · [Asset inventory](#asset-inventory) · [Client studies](#interface-studies) · [Authoring](#author-a-production-model) · [Petroleum masters](#petroleum-masters)

## Workshop material standard

Use the [inventory and trials](ART_AND_UX.md#asset-inventory) and [production Workshop](WORKSHOP.md#art-and-interaction) as references. The Workshop uses oxidized enamel, graphite feet, bright working steel, brass collars and a narrow copper stock path. Keep the maker plate small. Reserve diagonal bands for pinch points. Let silhouette, level and text carry the signal in monochrome. Test movement against real stock and installed neighboring blocks before adopting a model.

Follow the [bench and tower studies](ART_AND_UX.md#interface-studies) for hierarchy. Keep item and inventory positions stable. Show the result and the immediate obstacle together. Offer a separate Ports view with a keyboard equivalent. Structures may use a side sheet to keep the marked fitting visible. Wrap recovery text before positioning controls. Put limits, current contents and pending amounts on distinct lines. Confirm destructive operations separately. The prototype shortcut letters are local trials, subject to rebinding and localization.

Bake shells and static fittings into the chunk mesh. Spend live vertices on working links, gauges and held stock. Measure those passes separately with culling and effects disabled. Use the [measured study](ART_AND_UX.md#rendering-cost) as a comparison, never as a guaranteed budget for a populated factory.

## A family resemblance across eight ages

Try a recurring detail such as a maker's plate with a cut corner. Repeat it on the service face, inventory icon and plan thumbnail so players can orient the machine. Give each age its own engineering character while keeping the meanings of familiar controls, connections and warnings consistent.

| Family | Form, finish and movement | Interface and audible character |
| --- | --- | --- |
| I · [Workshop production](WORKSHOP.md#art-and-interaction) | Oxidized enamel bridge, graphite shoes, working steel, copper flywheel and a red hand grip. Keep the die and stock visible. | Teal header and four marks echo the press. Warm input and mint output have text labels and flow arrows. Separate the ratchet, impact, completion ring and stop. |
| II · Electrical | Folded sage enamel case, cream ceramic feet, copper winding behind a vent and a real disconnect lever. | Moving-coil dial with numeric reading, relay flag and engraved terminal map. Low hum follows draw. One click on trip. |
| III-A · Foundry | Deep graphite bed, replaceable refractory bricks, machined rails and guarded ochre drives. | Work order clipped above two trays. Show spent heat separately. Feed, cut, withdraw and silence on hold. |
| III-B · Factory | Pale steel uprights, blue-green shelf tags, frosted glass readers and a visible parcel latch. Rack tabs show mounted media. | A dispatch board tracks deliveries while the crafting grid stays available. Brief latch and transfer chime. |
| III-C · Works | Ribbed tanks, bolted flanges, chalk-white grade bands and a narrow orange service walk. Trace the shaft between independent feeders. | Piping diagram and per-outlet flags. Low engine loop, short valve transient and pressure relief tied to real changes. |
| III-D/E · Mobility and field | Stamped body panels over a visible chassis, functional suspension and modular hardpoints. Keep field markings removable. | Glanceable speed, reserve and service symbols. Rolling, motor and surface sounds take priority over status tones. |
| IV · Aerospace | Lightweight spars, white ceramic skins and cobalt seals. | Flight strip, attitude and return reserve. Airlock latch and restrained cabin cues. |
| V · Atomic | Shielded masonry, inset observation glass, numbered sample carriers. | Instrument trace with explicit units and exposure band. A soft sample detent. |
| VI · Fusion | Repeated cooled ribs, dark channels, small violet alignment marks. | Stable phase dial and heat balance. Narrow harmonic change with load. |
| VII · Orbital and Planetary | Dock collars, gold insulation patches and contrasting handholds. | Berth map and destination manifest. Contact and pressure confirmation. |
| VIII · Cosmic | Broad dark ceramic planes, split rings and aligned luminous apertures. | Two-site schematic with a visible local fallback. Spatial pulse only on a committed connection. |

**Material trials.** An optional first study pairs graphite `#30383C`, porcelain `#E7DFC7` and oxidized enamel `#426462` with copper `#B56B43`. Compare finishes against vanilla wood, stone and copper in the same light. Separate working surfaces by value. Worn die edges, soot beside a burner and shadows under fasteners should have a physical cause. Keep instrument markings readable in a cave. Test whether an unpowered machine looks idle under bright light.

## Read the yard from a distance

Use these viewpoints to compare alternatives. Adjust distances for the size of the object. Keep a consistent answer to each question across connected equipment.

- **What does it do?** At 48 blocks, distinguish the upright press, horizontal lathe, tall column and low generating hall by silhouette. Suppress distant detail that adds cost without helping recognition.
- **Where do I connect it?** At 16 blocks, identify the service face and working axis. A bolt, recessed mouth, flange and keyed tabs could distinguish FE, items, liquid and signal. Make a branch visibly different from a crossing. Only join lines that actually connect.
- **What needs attention?** At four blocks, show port direction, identity and medium. Match the ID in the panel, preview, guide and recipe view. Distinguish hold, shortage and blockage by shape as well as color. If D is backed up, mark D on the machine.
- **What am I holding?** Check components at inventory size. A plate, blank and contact should read by profile even in grayscale. Test held, dropped, mounted and worn views, both hands, armor layers and the hotbar charge bar.

## Interaction grammar

**First use.** Open on the ordinary survival task. Show the input, result, next action and any immediate obstacle. A hand press can show the blank, handle and remaining strokes. An instrument can put the sample and reading together. Give each machine its own layout. Keep familiar actions predictable, including a consistent way to open **Ports** by click or keyboard and **Plan** on structures. Teach essential operations in the game with JEI and Patchouli absent.

**Everyday storage.** Connect ordinary storage by wire to one [crafting terminal](FACTORY.md). Open it, search available stock, deposit an item, withdraw a stack or craft directly using connected ingredients. Keep the search while crafting and show what is missing or where a return will fit. No ticket, route or delivery setup enters this flow.

**More control when needed.** Reveal tuning, detailed measurements and causes on demand. Offer tickets when the player chooses logistics or advanced production. Keep dispatch, route editing and machine orders out of routine crafting. Preserve keyboard focus, selection and search across views. Explain when a server change invalidates a choice.

| Situation | Primary view | Action on the same screen |
| --- | --- | --- |
| Workshop press paused | Blank held · one stroke left | Highlight the handle and operator's recovery control. |
| Terminal craft missing an ingredient | One more iron plate needed | Highlight the ingredient and keep the selected recipe open. |
| Powered bench slow | 16 of 48 FE/t · 1,920 FE left | Show measured input, limiting cable or competing demand when known. Mark an unknown cause honestly. |
| Tower outlet blocked | D · Still Bottoms full · rear | Select D to light its face and trace the nearest stopped route. Keep pending products visible. |
| Ticket awaiting supplies | 2 shafts needed · 1 promised | Reveal the source and last transfer. Offer a smaller batch or return to pickup. |

Keep FE, FE/t, mB, mB/t, duration and item counts distinct. Identify measurements, reservations and estimates. Show the first actionable fault and remedy before technical detail. Preview returned stock and sunk costs before a destructive action.

Use translated text, legible numerals, shape and words for each condition, keyboard navigation, narration and alternatives to hover or sound. Wrap or open details before shrinking text. Keep player slots clear at supported GUI scales with long translations and JEI docked. Compare the [old tank](images/electrical-phase-f-tank-panel.png), [foundry](images/mechanized-panel.png) and [tower](images/tower-plan.png) captures, particularly the layer legend competing with inventory space.

## Production and acceptance

1. **Inventory every family.** For every block, variant, component, tool, armor, cable, pipe, fluid, vehicle, fitting, world prop and test fixture record ID or glob, owner, source master, generated outputs, license and state. Include runtime poses, animations, panels, JEI, Patchouli diagrams, illustrations, icons, particles, light, sounds, subtitles and public captures. Track each as unreviewed, prototyped, accepted or retired with evidence. Label comparison captures by the behavior they demonstrate. No implemented age gets an automatic exemption.
2. **Block out.** Choose an editable master and tools suited to the family. Blender can test swept clearance and assemblies. Blockbench can check UVs, item transforms and rig hierarchy. A script can derive variants from shared geometry. Record units, facing, pivots and axis conversion. Verify an asymmetric detail in the game. Match selection, collision, service reach, neighboring clearance and multiblock plan cells in every rotation.
3. **Paint and export.** Choose resolution and detail for the viewing distance and hardware cost. Compare adjacent parts in the same scene. Check seams, transparency, overlapping faces and mip bleed. Keep stable runtime names and paths under the mod namespace. Store masters and intermediate studies outside runtime resources. Document tool and plugin versions, inputs, export settings and a [clean reproduction check](../CONTRIBUTING.md).
4. **Animate and mix.** Let the mechanism suggest the motion and sound. Tie operating cues to accepted strokes, actual flow and committed work. A coasting wheel must still communicate a stop. Interpolate on the client and restore the current pose on rejoin. Provide a static reduced-motion view, readable status with effects off and a native fallback for optional GeckoLib. Record source, processing, loop points and subtitles for audio. Respect volume controls. Bound nearby loops, moving parts and particles by distance and activity. Stop sounds on unload.
5. **Review in context.** Before rollout compare a press, charging dock, lathe, mixed utility crossing and blocked tower D panel. Repeat the same camera in daylight, darkness and torchlight across idle, working and stalled states. Test all facings, grayscale, expanded text, motion and sound off, and optional integrations present and absent. Compare frame time, allocations, active loops and server sync for 1, 16 and 64 visible instances against a static scene. Record hardware, settings and regressions. Ask a new player to find the feed, diagnose a stop and recover the batch without a wiki. When storage arrives, repeat with a deposit, search, withdrawal and direct craft before introducing dispatch. Record wrong turns and resolve them before multiplying variants.

## Asset inventory

The generated [asset census](asset-census.csv) identifies outputs, source masters, gaps and review states. Derive counts from the current CSV. Production art for Workshop, Electrical, manufacturing, [utility equipment](ELECTRICAL.md#utility-fixture) and [steam equipment](ELECTRICAL.md#steam-fixture) uses dedicated generators. The foundation study and newer client captures live outside the CSV. Earlier captures, flattened images and structures with no authoring scene still need provenance review. Preserve original files and attribution. A generated match verifies reproducibility only.

**How to read the CSV.** Paths are exact outputs or the code owning the runtime effect. `self` denotes editable checked-in source. `gap` means the original production source could not be located. `MIT*` means the repository declares MIT for Exora work. It does not grant rights to Minecraft, captured third-party visuals, vanilla sounds, fonts or dependencies. Those remain with their authors. Verify provenance before independently redistributing historical images. Inventorying an export supplies no new license.

## Reproduction

Use the [pinned environment](../CONTRIBUTING.md). From the repository root run `python -B tools/asset_census.py --check`. The script reads the generator manifests for foundry, petroleum, the test meter, Workshop, Electrical, manufacturing, [utility equipment](ELECTRICAL.md#utility-fixture), [steam equipment](ELECTRICAL.md#steam-fixture), [Engineer equipment](ELECTRICAL.md#equipment-fixture) and [construction](CONSTRUCTION.md#client-fixture). It verifies installed files and inspects PNG and JSON outputs. It also identifies the meter and audio paths. Run their separate byte checks and the district clearance check in CONTRIBUTING. Omit `--check` on the census command to refresh only the CSV and review its diff. The Java scan is a conservative index of matching classes and literal calls. It cannot infer every conditional effect from source. Inspect the listed renderers in play.

The study code and resources live in `src/gameTest`. Rebuild with `python -B art/foundation/generate.py` and compare using `--check`. These scripts use original procedural artwork and synthesized waveforms. Shared Ogg page canonicalization is in the petroleum audio module. No downloaded textures, recordings or additional runtime dependencies.

## Finish decision

| A · Oxidized enamel | B · Warm porcelain |
| --- | --- |
| ![Teal trial on the press and charging dock](images/foundation/enamel.png) | ![Warm trial from the same position](images/foundation/limestone.png) |

Keep **A** for the working shop. The dark saturated bridge frames the bright ram. Brass locates the guides and clamp against teal, and the porcelain terminal ribs remain distinct from their housing. B is legible against the brick wall, but the housing competes with the meter and terminals, and red appears on healthy equipment. Reserve pale housings for later instrument trials. Keep red for hazards and the hand grip, give copper to conductive or worked stock, put wear on sliding faces and leave a strong value boundary around every control. Both trials use identical geometry, lights, distance and pose with one atlas. Their submission cost is the same.

Compare [the stroke](images/foundation/stroke.png), [value-only materials](images/foundation/values.png), [night](images/foundation/night.png), [night fault](images/foundation/night-stop.png), [torchlight](images/foundation/torch.png) and [torchlit fault](images/foundation/torch-stop.png). The pilot remains easy to locate in darkness. Keep the dial legible without relying on its glow.

## Interface studies

The following [motion and sound study](images/foundation/motion.mp4) and panel comparisons are development fixtures. They illustrate visual targets. The production renderers and menus remain the reference for installed behavior.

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

**D** marks the matching rear fitting on a scaled nine-level tower. The sheet shows the next three products together. A 4,000 mB tank holding 4,000 mB needs 200 mB drained before the next Still Bottoms output can fit. The plate, level, warning flag, letter and remedy survive [grayscale and expanded text](images/foundation/expanded.png). The first long-text run overlapped the locate control. The final layout measures wrapped lines and moves the button and case together. The tower uses a scripted [Tower Yard](PETROLEUM.md#c4--tower-yard) case. It issues no live plant command.

### Editable masters

- [Solid model and pose source](../src/gameTest/java/exora/client/StudyModels.java) uses a 32-unit block with bottom Y and centered X/Z. The camera sees +Z. Rotate 180° around Y for a north-facing production export. Wheel, chuck, pointer, crank and tool move around local pivots. The tower is a miniature elevation. It does not define a replacement collision shape.
- [Material and audio master](../art/foundation/generate.py) builds paired 256 × 128 atlases of 32-pixel tiles. It synthesizes a metal strike with delayed return, a two-stage detent and a two-second periodic spindle loop at 44.1 kHz mono. [Subtitles](../src/gameTest/resources/assets/exora_study/lang/en_us.json) and block-category playback accompany the cues. The demo caps simultaneous spindle loops at four and releases them at scene changes. These are scripted auditions. Production cues must follow actual accepted work and unload.
- The motion clip uses actual Minecraft frames at fixed pose steps and a separately timed mix of the three masters. It contains no desktop or microphone recording. Production should bake static housings, preserve the native fallback and interpolate the moving subassemblies from authoritative state. Keep the silhouettes and controls readable with effects off.

## Rendering cost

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

## Reproduce the study

The [client harness](../src/gameTest/java/exora/client/FoundationStudy.java) owns `run/foundation`. Use an isolated checkout. It creates a marked disposable world, runs a fresh or restart assertion, writes captures under `studies` and exits. Preserve copies between configurations because later runs reuse the filenames. Motion uses a second world under the same isolated game directory. The optional encoder uses FFmpeg on PATH, tested with FFmpeg 9.0.2.

~~~sh
./gradlew runClient -PfoundationStudy=pair -PwithJei -PwithPatchouli
./gradlew runClient -PfoundationStudy=review -PwithoutGeckoLib
./gradlew runClient -PfoundationStudy=review -PwithJei -PwithPatchouli
./gradlew runClient -PfoundationStudy=motion
python -B art/foundation/encode.py
~~~

## Mechanized steel shop

The original [foundry master](../art/foundry/generate.py), [block tiles](../art/foundry/paint.py), [stock](../art/foundry/stock.py), [motion tracks](../art/foundry/rig.py), [lathe](../art/foundry/turning.py), [assembly jig](../art/foundry/assembly.py), [handling](../art/foundry/handling.py) and [hearth](../art/foundry/hearth.py) generate 186 runtime exports. They include the ten block designs, eight item icons, active states, native moving pieces and the GeckoLib lathe. Run in an isolated Python 3.13 environment with Pillow 13.0.0, NumPy 2.5.5 and SoundFile 0.14.0. Add bpy 5.2.5 for the optional Blender study. The scripts below assume the build directory exists.

~~~sh
python -B art/foundry/generate.py --check
python -B art/foundry/generate.py --check --blockbench build/power_lathe.bbmodel
python -B art/foundry/generate.py --check --blend build/power_lathe.blend
~~~

Omit `--check` to regenerate. The Blockbench project embeds its atlas and both one-shot tool paths. The Blender rod study checks tool withdrawal at frame 59. Both derive from the same cuboids and pivots at 16 pixels per block, front toward negative Z. Edit the masters to preserve changes. Generated editor files stay outside the JAR.

The rod and axle editor clips last two and three seconds at full power. Both game renderers use [paid travel](#precision-machining) per lathe. The bench clamps the part and drives two joints. Idle mechanisms use baked models. The [furnace](#industrial-furnace) lifts its shield during paid heating. Belts move staged goods and a cleat together, with a sample on the gate. Set Screen Effects to zero to suppress cycling. The lathe still reports the last paid travel. Minecraft block sounds and particles mark work and completion.

## Phase A visual review

[Installed line and bills](MECHANIZED.md#installed-inventory) · [Historical aisle view](images/mechanized-foundry.png) · [Before A2](images/construction/slag.png) · [Furnace today](images/foundry/front.png) · [Controller panel](images/foundry/panel.png) · [Production targets](#mechanized-production)

**Read the operation first.** In the aisle capture, the long bright belt edges form the strongest continuous line. The furnace work face sits behind them. Brickwork, exposed spindle, traveling cargo and the crate's latches already communicate useful differences. The repeated orange edge, dark cabinet and square gauge compete with the stock. Put the most contrast at the place where material changes. Test the shop from a clear operating aisle as well as behind a busy belt.

These judgments concern presentation. Retain every registered role. A2 replaces the misleading port graphics and controller housing in place. Counts below are local cuboids in the base JSON, followed by blockstate variant counts. Inherited or separately rendered geometry is counted only at its source. The [master](../art/foundry/generate.py) defines the boxes and swaps. [Runtime blockstates](../src/main/resources/assets/exora/blockstates) and [models](../src/main/resources/assets/exora/models/block) use the IDs shown.

| Asset · boxes / variants | Evidence and disposition | Required design and review pose |
| --- | --- | --- |
| A2 `refractory_casing` · 9 / 1 | Five staggered refractory courses, dark corner posts and retaining rails. | Check continuous rails across the front and plain tileable faces on the rear. |
| A2 `furnace_controller` · 34 / 8 | The heat strip became a stepped firebrick reveal, sill, iron shield and draft hood. | Compare the [early lift](images/foundry/heating.png), [hot bed](images/foundry/front.png) and [paid hold](images/foundry/held.png). |
| A2 `fuel_hatch` · 24 / 4 | Offset knuckles, latch, flame plate and a separate ash drawer identify heat fuel. | Keep distinct from the twin charging mouths even with the shield shut. |
| A2 `item_port` · 16 / 4 | An unbound shutter becomes two charge slots and a roller bed at 3, or a lined chute at 6. | Look for [A and B](images/foundry/returns.png). A missing fitting must leave no floating gear. One item ID serves both. |
| A3 `power_lathe` · 68 / 16 | The [redesigned bed](#precision-machining) opens the sight line between headstock and live center. Only a paid cut holds stock. | Check jaw clearance, sizing, center parting, both bearing lands and return. Compare both renderers through interruption. |
| A4 `assembly_bench` · 62 / 16 | The [clamping table](#industrial-assembly) replaces the twin towers and stamp with a rear slide, two locating stops, opposed jaws and a socket driver. | Inspect the two fastenings on a frame, the drive on axis, the two different heights on a control and the rollers from behind. |
| A5 `belt_conveyor` · 16 / 8 | Two trestles support a rubber deck with exposed drums and a short leading chevron. | Follow the parcel and eight-place strip from the rear. Check seams and roller clearance on a long line. |
| A5 `filter_gate` · 27 / 8 | The raised sample vise sits opposite an open side roller. Its parked arm is baked. A turn uses the 24-box base and a pivoting guide. | Compare a turning load, a blocked match and a blocked straight exit. The red cross is independent of the turn. |
| A5 `buffer_crate` · 15–16 / 16 | Retain the strapped box. A numbered catch on the lid and face marks Keep One. | Compare the front lamp on empty reserved, nearly full and full reserved crates. |
| A5 `industrial_controller` · 18–19 / 8 | Protective cheeks surround the red stop paddle. The depressed paddle raises a two-sided pause flag. | Inspect facing and rear views of both latched positions. Read actual adjacent totals on use. |

### Asset coverage and feedback

The [census](asset-census.csv) attributes 186 runtime files to foundry. Ten blockstates, 49 block models (ten bases, seven `_on` variants, two `_held`, two extra crate states and 28 separate pieces), 18 item models, 85 block tiles (including earlier cabinet and route markings for pack compatibility), twelve mono cues, eight 16 × 16 sprites, one shared 64 × 64 stock atlas and three rig files. The three rig assets are [geometry](../src/main/resources/assets/exora/geo/object/power_lathe.geo.json), [clip](../src/main/resources/assets/exora/animations/object/power_lathe.animation.json) and [32 × 64 atlas](../src/main/resources/assets/exora/textures/object/power_lathe.png). The `_on` models for lathe and bench omit moving pieces (44 and 47 static boxes respectively). Avoid drawing those parts twice. The gate also omits its tongue from the turning shell. The two crate lamps inherit the appropriate latch geometry. The shared [floor model](../src/main/resources/assets/exora/models/block/industrial_flooring.json) uses construction top and edge plus tailings underneath, outside the 186. Leave it with construction.

[Shared tiles](../src/main/resources/assets/exora/textures/block/foundry) cover structure (`gun`, `rim`, `steel`, `alloy`, `edge`, `shadow`, `brick`, `belt`), finishes (`orange`, `oxide`, `stripe`), work (`vent`, `heat`, `flame`), indication (`dial`, `screen`, `signal`, `alarm`, `socket`), flow (`in`, `out`, `straight`, `fork`, `divert`) and `plate1` through `plate5`. Retain value separation and hand-placed marks. Trial deep graphite on load-bearing beds, cold bright steel only on working faces, warm cracked brick around hot recesses, Electrical ceramic at terminals and muted ochre on movable guards. Use soot at a leak path and wear along travel. Preserve texel density across adjacent faces. Avoid stretching dial art over a large tray. Reserve diagonal marks for a real pinch point.

### Industrial materials

[Stock master](../art/foundry/stock.py) · [Native guide](MECHANIZED.md#trace-industrial-materials) · [Bench and inventory](images/materials/ghosts.png) · [Held drive](images/materials/drive.png) · [Dropped and on belts](images/materials/dropped.png)

![Eight solid stock profiles on the stopped line](images/materials/line.png)

Read the silhouette before the paint. From left to right, look for the cold casting stamp, broken slag, gap between tied rods, stepped axle collars, open frame, actuator clevis, two rows of board pins and the ribbed drive. Compare with iron, the Workshop shaft and the circuit on the [inventory screen](images/materials/ghosts.png). Keep these landmarks in grayscale at 16 pixels. The GUI uses hand-placed pixels even in machine ghosts. The other views use solid geometry with a shared finish atlas. Edit both in the master. The block items retain their parent models.

All eight solids rest at local y=5 in sixteenths. Belt poses use the same origin just above the deck. The four bench orders sit on the jig at y=6. A profile byte in the block entity update selects plain visual stock without transmitting components or inventory. The held workpiece and mechanism keep their paid positions during an outage and clear at settlement. See [the assembly jig](#industrial-assembly).

Run these from the repository root. On Windows use `gradlew.bat`. [MaterialsStudy](../src/gameTest/java/exora/client/MaterialsStudy.java) uses only the marked `run/materials` development directory. Keep player worlds outside it. Each capture resets that fixture, reloads two temporary tag additions, disables the pack and leaves a 48 FE frame on hold. Run restart immediately after capture. It reopens the same save, checks the held profile, supplies the remaining 2,832 FE and verifies settlement and removal of the preview.

```sh
./gradlew runClient -PmaterialsStudy=capture -PwithoutGeckoLib
./gradlew runClient -PmaterialsStudy=restart -PwithoutGeckoLib
./gradlew runClient -PmaterialsStudy=capture -PwithJei -PwithPatchouli
```

Inspect `run/materials/studies` for the before, substitute and restored bills, usage navigation, eight hand views, stopped line, dropped items, bench ghosts, running frame and optional Guidebook. The two temporary additions are Blaze Rod for rods and Gold Ingot for ingots. Neither ships in a tag.

### Industrial furnace

![The formed wall during a paid heat](images/foundry/front.png)

**Read from the aisle.** The left door burns fuel. The center guards the hot work. The right column receives iron and carbon and returns steel below, with optional slag above. Compare the [earlier flat port pair](images/construction/slag.png) with the [loaded returns](images/foundry/returns.png). The A1 steel and slag silhouettes indicate occupancy. Quantities and custom results belong in the panel.

**Motion and cost.** The [hearth master](../art/foundry/hearth.py) bakes the four blocks. Only the controller has a renderer. Its short public state carries formation, physical and promised recovery, stop, occupied standard trays and one of five paid steps. Four steps lift the shield during heating. The fifth exposes the bright work bed. The renderer eases a new position for at most four ticks, never advances on its own and holds still with Screen Effects at zero. A stop dims the throat and holds the door. Loss of formation retracts the entire attached pass. Missing client columns suppress remote fittings. There are no per-port entities, ticker loops for particles or per-tick progress packets to bystanders. No dense-yard frame-time measurement yet.

**Sound and light.** The server triggers one original mono cue at ignition, draft on crossing one fifth and a short delivery rattle after both returns commit. These replace overlapping random and timed furnace sounds. All three have subtitles. Lit strength stays 12. Vanilla smoke leaves the hood only during work. The marker changes shape from a check to an alert during a stop. Use the panel when sounds, particles or movement are disabled.

**Reproduce.** [FoundryStudy](../src/gameTest/java/exora/client/FoundryStudy.java) uses the isolated `run/foundry` save. Run the pair in order. The first feeds live ports, cuts supply at 2,400 FE, opens the [panel](images/foundry/panel.png) through the lower port, removes cell 6, checks the [map](images/foundry/plan.png) and pins the [repair](images/foundry/repair.png). The second checks the stopped face after restart, supplies the remaining 2,400 FE and extracts both products. Add-ons can be tested by replacing `-PwithoutGeckoLib` in both commands with `-PwithJei -PwithPatchouli`.

~~~sh
./gradlew runClient -PfoundryStudy=capture -PwithoutGeckoLib
./gradlew runClient -PfoundryStudy=restore -PwithoutGeckoLib
~~~

### Precision machining

![Two Power Lathes cutting a rod blank and a shouldered axle at different rates](images/machining/cutting.png)

**Read the machine from the aisle.** Compare the [earlier lathe](images/foundation/lathe.png) with the [open chuck](images/machining/idle.png). Two cast legs clear the chip tray and carry the side inlet plates. Ground ways carry the saddle over the lead screw. The speed dial and short guard identify the headstock. The live center supports the far end. The tool enters from the operator side. The orange collar on the axle marks the fitted hub. The lamp above the bed and light level 4 indicate paid work. A dark occupied bed is a hold. The [panel](images/machining/panel.png) shows the operation, rate or blocker and the next feed. Hover over the sketch for the pass or the gauge for the same help and optional JEI access.

| Rod pair during withdrawal | Axle shoulder |
| --- | --- |
| ![The blade pulled back at the gap between two rods](images/machining/rods.png) | ![A supported axle with a raised center hub](images/machining/shoulder.png) |

**Mechanism.** The [bed and finishes](../art/foundry/turning.py) replace the high cabinet and permanent bar. The empty model bakes all 68 boxes. Both occupied states bake 44, with 24 in four moving groups and 3, 6 or 9 in the stock. The blank shares the spindle axis at y=11, z=8. [Turning](../src/main/java/exora/industry/Turning.java) advances by paid fraction. The rod tool feeds six sixteenths, withdraws and returns halfway to part the pair. The axle tool retracts between the two bearing lands. Both return clear of stock. The jaw segments move from open to clamped on admission. Chips require contact during paid motion. Subtitled clamp, contact and release cues replace periodic grinding. The cut cue changes pitch by operation. There is no looping sound.

**Synchronization.** The server publishes the profile and paid work at tracking start, job or draw changes and every three ticks at constant draw. Clients interpolate within those payments, never ahead. A hold takes the exact paid pose. Screen Effects at zero disables interpolation and spin. Native uses baked parts. [GeckoLib 4.9.6](../src/main/java/exora/industry/client/GeckoLathe.java) sets all four bone transforms per draw and uses explicit face UVs on narrow spokes. Both use the same stock and path. Compare the [GeckoLib pair](images/machining/gecko.png) and [rotated native stations](images/machining/facings.png).

**Production measurements.** [MachiningCost](../src/gameTest/java/exora/client/MachiningCost.java) places real stations with 24 FE/t per cut in a fixed [8 × 8 array](images/machining/grid.png). The idle control uses the same count of empty stations. Each row has 42 settling ticks, 60 warm frames and 180 measured render intervals. Minecraft 1.21.1, NeoForge 21.1.268, Java 21, RTX 4070 Laptop, 1440 × 900, view and simulation distance 5, VSync off. Optional includes GeckoLib 4.9.6, JEI and Patchouli. Times are whole-frame p50 / p95 in ms. Bytes cover the entire render thread per frame.

| Stations and mode | Native ms | Native bytes | Optional ms | Optional bytes |
| --- | ---: | ---: | ---: | ---: |
| 0 | 0.551 / 0.925 | 81,585 | 0.603 / 1.027 | 49,149 |
| 1 idle | 0.654 / 1.099 | 81,340 | 0.567 / 0.923 | 55,368 |
| 1 working | 0.490 / 0.824 | 91,496 | 0.576 / 0.859 | 69,196 |
| 16 idle | 0.577 / 0.872 | 83,365 | 0.532 / 0.901 | 58,024 |
| 16 working | 0.737 / 1.070 | 251,695 | 0.849 / 1.277 | 282,279 |
| 64 idle | 0.519 / 0.886 | 93,754 | 0.543 / 1.035 | 68,911 |
| 64 working | 1.686 / 1.881 | 762,755 | 1.941 / 2.455 | 963,607 |
| 64 working, effects zero | 1.717 / 2.443 | 762,941 | 1.838 / 2.135 | 959,264 |

The performance run preceded the last two static inlet plates. Extra p95 for 64 moving over idle was 0.995 ms native and 1.420 ms optional. Both met the 4 ms trial target. The server's rolling tick average at the end of those moving rows was 1.891 and 1.766 ms. The short samples include scene noise. Reduced motion still submits stock and tooling. Allocation at 64, particularly the optional path, warrants watching in mixed factories. These numbers exclude remote network latency and do not isolate GPU time, packet bandwidth or sound mixing.

**Reproduce.** [MachiningStudy](../src/gameTest/java/exora/client/MachiningStudy.java) uses the disposable `run/machining` directory. Capture selects the axle through the panel, feeds both machines and holds them at 1,536 and 960 FE. Restore checks those positions after process restart, pays only the difference, collects below and behind, then tests rotated rear ports. Compare daylight with [night at zero effects](images/machining/night.png). Run cost separately. Copy `studies/cost.csv` and captures before repeating with `-PwithJei -PwithPatchouli` in place of `-PwithoutGeckoLib`.

~~~sh
./gradlew runClient -PmachiningStudy=capture -PwithoutGeckoLib
./gradlew runClient -PmachiningStudy=restore -PwithoutGeckoLib
./gradlew runClient -PmachiningStudy=cost -PwithoutGeckoLib
~~~

### Industrial assembly

![Frame on the low jig with the socket at its first corner and a drive on the adjacent bench](images/assembly/frame.png)

The [bench master](../art/foundry/assembly.py) keeps the operator side clear. The four bins line up under a drilled steel table. An ivory bridge carries the graduated rail behind the stops. The saddle travels sideways, the arm reaches forward and the socket descends only at the two joints. An empty bench bakes the parked mechanism. A held or working bench draws the 47-box shell, seven moving groups and one profile. The 62-box empty model and seven groups exceed the 48/6 review target. Keeping the opposed jaws, extending arm and spinning socket separate allows each to stop clear of the part. The cost comparison below uses the same station with those parts parked.

[AssemblyStroke](../src/main/java/exora/industry/AssemblyStroke.java) fits the four A1 solids at half width and depth and 40% height. The frame meets the corner plates, the actuator meets its collars, the driver changes height between contacts on a control and the drive stays on axis. Larger builds and other results share a mounting rail. The four opaque solids use the same solid rendering pass as the jig. No additional inventory, custom entity or GeckoLib rig is needed.

| What to check | In-game view |
| --- | --- |
| A board, actuator and larger equipment at first contact | [Three work heights](images/assembly/controls.png) |
| All four facings and the roller exit under the table | [Daylight](images/assembly/facings.png) · [Night, Screen Effects zero](images/assembly/night.png) |
| Ingredient search with quantity and full-rate duration | [Relay](images/assembly/search.png) |
| Reserved product, power remedy and the next bill | [864 FE spent](images/assembly/paid.png) |
| Collection from A and the next missing input | [One port pickup](images/assembly/receipt.png) |

The server samples at three-tick intervals during steady work and at changes in rate or job. The tool interpolates only between received positions. A hold freezes the jaws, arm and bit. Zero Screen Effects skips interpolation and spin. The clamp clicks at 12% paid, the driver tightens at 24% and 65%, and the tray clicks on settlement. Each original cue has a subtitle. A stopped jig remains occupied with the lamp dark. A dry joint emits no furnace sparks.

[AssemblyStudy](../src/gameTest/java/exora/client/AssemblyStudy.java) uses an isolated world in `run/assembly`. Run these in order. Repeat with `-PwithJei -PwithPatchouli` in place of `-PwithoutGeckoLib`. The first launch selects Control Assembly by typing relay, checks five stopped profiles at 30% and leaves each order one FE short. The second loads those reservations, completes each once, reads a receipt and checks rear extraction in four directions.

~~~sh
./gradlew runClient -PassemblyStudy=capture -PwithoutGeckoLib
./gradlew runClient -PassemblyStudy=restore -PwithoutGeckoLib
./gradlew runClient -PassemblyStudy=cost -PwithoutGeckoLib
~~~

[Production study](images/assembly/grid.png) · Minecraft 1.21.1, NeoForge 21.1.268, RTX 4070 Laptop, 1440 × 900. The [shared sampler](../src/gameTest/java/exora/client/MachiningCost.java) waits 42 ticks and 60 warm frames before 180 intervals at each load. Each working bench receives 24 FE/t for frames. Columns give p50 / p95 frame time in ms and render-thread bytes allocated per frame.

| Stations and mode | Native ms | Native bytes | With add-ons ms | With add-ons bytes |
| --- | --- | --- | --- | --- |
| 0 | 0.633 / 1.049 | 49,397 | 0.566 / 0.904 | 49,179 |
| 1 idle | 0.628 / 1.055 | 56,109 | 0.518 / 0.882 | 55,344 |
| 1 working | 0.562 / 1.003 | 74,218 | 0.548 / 0.851 | 73,665 |
| 16 idle | 0.590 / 0.892 | 58,916 | 0.465 / 0.834 | 57,147 |
| 16 working | 1.141 / 1.775 | 348,638 | 0.877 / 1.260 | 346,608 |
| 64 idle | 0.646 / 1.205 | 71,136 | 0.512 / 0.885 | 64,408 |
| 64 working | 2.157 / 2.807 | 1,226,992 | 2.145 / 3.134 | 1,220,605 |
| 64 working, effects zero | 2.159 / 2.768 | 1,226,954 | 2.159 / 2.944 | 1,220,547 |

Extra p95 over 64 idle benches was **1.602 ms native and 2.249 ms with GeckoLib, JEI and Patchouli**. Both met the 4 ms trial target. The integrated server's rolling tick averages at the end of the 64 working rows were 1.868 and 1.798 ms. The earlier separate item pass measured 3.187 and 2.567 ms extra in the same study. Results vary across runs. The cost of submitting the geometry remains visible even at zero effects. Watch allocations in mixed factories. These short local runs do not isolate GPU time, bandwidth, individual sound channels or remote latency. The add-on client logged a Patchouli warning about finding JEI shortcuts in books. Native search and selection worked in both configurations.

### Mechanical handling

![A drive axle waits behind a gate holding the remainder of a rod shipment](images/handling/line.png)

The [line master](../art/foundry/handling.py) uses a northbound deck with the matching roller on +X. The straight belt has two cast supports, brushed drums, split bearing housings and a narrow chevron. It keeps the 10/16 walking surface. The raised reference vise, pivot and telltale are visual fittings above the deck. Aim at the deck for inspection. The gate uses 27 boxes parked, above the 16-box belt target. Six fittings hold the sample and pivot, two open the side discharge and three form the movable tongue. Retaining that geometry makes the gate legible without a glowing stripe.

| State | What to look for |
| --- | --- |
| [Feeding](images/handling/moving.png) | A cleat and eight-place strip accompany each load. The indicator length follows the actual stack. |
| [Branch](images/handling/gate.png) | A raised sample stays at the corner. The guide pivots 46° toward the matching exit over the first quarter of travel. The gate's `lit` property follows the chosen route. |
| [Jam](images/handling/remedy.png) | The crossed stop is independent of route. Look at the deck to read actual count, item, exit, direction and recovery hint. A blocked match waits for the same outlet. |
| [Reserve and hold](images/handling/yard.png) | Read the catch marked 1 separately from the full lamp. Compare the raised paddle and the depressed stop with its flag up. The tally windows identify where to read totals by use. |
| [Four directions](images/handling/rotations.png) · [Reduced effects](images/handling/half.png) · [Night](images/handling/night.png) | Screen Effects zero centers a moving load and snaps the tongue to its route. A stopped load stays at its interrupted position. |

Three original subtitled cues use the shared foundry audio master. The cam clicks when an exact turn is chosen, the roller sounds once per positive acceptance including a partial transfer, and the local stop clicks on toggle. Retries are silent. Only state changes and stack changes need tracking updates. Travel uses the saved position and elapsed client time while moving. The status strip reads synchronized data. It never queries a neighboring handler.

The [guidebook diagram](images/handling/guide.png) pairs the local stop instructions with the five-block rod line. The guide run opens all six spreads, including the four crafting results and the recovery instructions.

[HandlingStudy](../src/gameTest/java/exora/client/HandlingStudy.java) uses the disposable `run/handling` world. Launch capture, close and restart with restore. It verifies the counts, routes and controls before allowing delivery. Repeat with `-PwithJei -PwithPatchouli` in place of `-PwithoutGeckoLib`.

~~~sh
./gradlew runClient -PhandlingStudy=capture -PwithoutGeckoLib
./gradlew runClient -PhandlingStudy=restore -PwithoutGeckoLib
./gradlew runClient -PhandlingStudy=cost -PwithoutGeckoLib
./gradlew runClient -PhandlingStudy=guide -PwithJei -PwithPatchouli
~~~

[Production scene](images/handling/grid.png) · Minecraft 1.21.1, NeoForge 21.1.268, RTX 4070 Laptop, 1440 × 900. The [sampler](../src/gameTest/java/exora/client/MachiningCost.java) uses one belt at count one and equal numbers of belts and sampled gates at 16 and 64. Each feeds its own crate. The moving rows repeatedly deliver axles straight through. Allow 42 ticks and 60 warm frames before 180 measured intervals. Columns show p50 / p95 frame time and render-thread allocation per frame.

| Decks and mode | Native ms | Native bytes | With add-ons ms | With add-ons bytes |
| --- | --- | --- | --- | --- |
| 0 | 0.447 / 0.599 | 73,945 | 0.394 / 0.491 | 48,933 |
| 1 idle | 0.414 / 0.646 | 80,081 | 0.366 / 0.511 | 54,997 |
| 1 moving | 0.550 / 0.658 | 88,981 | 0.398 / 0.565 | 61,981 |
| 16 idle | 0.409 / 0.573 | 90,896 | 0.386 / 0.482 | 65,658 |
| 16 moving | 0.595 / 0.815 | 218,611 | 0.578 / 0.636 | 161,347 |
| 64 idle | 0.401 / 0.562 | 121,217 | 0.414 / 0.590 | 95,728 |
| 64 moving | 1.177 / 1.835 | 629,989 | 1.154 / 1.579 | 475,873 |
| 64 moving, effects zero | 1.078 / 1.321 | 629,601 | 1.095 / 1.405 | 475,811 |

At 64 decks, moving cargo added **1.273 ms native and 0.989 ms with GeckoLib, JEI and Patchouli** to p95 over the corresponding idle scene. The trial target is 4 ms. Rolling integrated server ticks at the end of those two moving runs averaged 1.883 and 1.725 ms. These short runs include ordinary game work and sound events. They do not isolate GPU time, sound channels, network traffic or remote latency. The optional client logged a Patchouli warning about locating JEI shortcuts. Inspection and recovery worked in both configurations.

### Phase A motion and interfaces

| Signal today | Required treatment |
| --- | --- |
| [FoundryRenderer](../src/main/java/exora/industry/client/FoundryRenderer.java) shows a held bench part independently of `lit`, draws the [hearth](#industrial-furnace) and uses [paid travel](#precision-machining) for the native and optional lathe. | The [bench driver](#industrial-assembly) follows two contacts on the paid part. Check traverse clearance on both heights. |
| [FoundryBlock](../src/main/java/exora/industry/FoundryBlock.java) places smoke at the draft hood and metal chips at cutter contact. | Keep dry assembly free of sparks. The clamp, driver and tray provide subtitled cues. |
| [ConveyorRenderer](../src/main/java/exora/logistics/client/ConveyorRenderer.java) moves the load and cleat together and displays the sample to 40 blocks. A [gate click](#mechanical-handling) means a right turn. A roller click means actual acceptance. | Keep count, direction and the raised stop readable without motion. Retain the crate opening cue and use the distinct stop sound for the controller. |
| [FoundryScreen](../src/main/java/exora/industry/client/FoundryScreen.java) keeps stable slots, draw and percentage. The bench extends the 194 × 204 layout to 194 × 229 for its two-line footer. P opens a map on the furnace. The heading and returns follow the paid snapshot. | Preserve [JEI](../src/main/java/exora/compat/jei/FoundryRecipeCategory.java) access through the gauge with the map closed. Keep Carbon and Heat separate. Verify native use and [Guidebook instructions](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_furnace.json) on each revision. |

**Build order.** Change the existing generator, paint and rig sources together. Keep render classes client-only. Test empty, held and running pieces against the baked shell at maximum travel. Start with the furnace wall plus a side-by-side lathe and bench, then attach a gate, crate and local stop. Align [FoundryScreen registration](../src/main/java/exora/core/ExoraClient.java) and the [JEI gauge hit area](../src/main/java/exora/compat/jei/ExoraJeiPlugin.java) if the layout moves. Run the [export checks](../CONTRIBUTING.md#choose-evidence-for-the-change) and review generated differences before adding variants.

**Review protocol.** Approve untextured front, side and top silhouettes in the same working yard before final paint. At 48 blocks identify the line by mass, at 16 follow the service axis, at four name the inlet, outlet, current state and remedy. Repeat all facings, daylight, torchlight, night, monochrome, expanded language, muted and reduced effects. Include visible adjacent cables and a backed-up branch. Compare idle, limited, full, held, blocked and recovered poses. Check hit shapes and item views. Use the [budgets](#mechanized-production) and record p95, allocations, active sounds and update traffic for 1/16/64 against a static control. See the [production handling measurements](#mechanical-handling) for the gate geometry exception. Counts alone establish no performance defect. The [foundation study](#rendering-cost) is a comparison scene, never a production result.

## Reproduce the bench meter

The [generator](../art/test_meter/generate.py) is the editable master of this test fixture. It produces three views of the same cuboids and pivots. The Blender scene is a scale and motion study, the Blockbench project is an editable rig and the checked-in GeckoLib export is the client input. Editor changes do not automatically flow back into the script.

From the repository root with Python 3.10+ and Java 21, create `build/` if necessary and run the following commands.

~~~sh
python art/test_meter/generate.py --check
python art/test_meter/generate.py --check --blockbench build/test_meter.bbmodel
./gradlew runClient -PanimationDemo
~~~

On Windows use `py -3.13` and `.\gradlew.bat`. Omit `--check` to regenerate the four game exports after editing the script. Save editor copies outside the repository or under ignored `build/`. The standard library handles the JSON, atlas, mask and Blockbench project. For the Blender study, use a fresh process in the repository root.

~~~sh
blender --background --factory-startup --python art/test_meter/generate.py -- --check --blend build/test_meter.blend
~~~

Alternatively run the script with `--check --blend build/test_meter.blend` in an isolated Python 3.13 environment with `bpy==5.2.5`. The script inserts the pivot keys at 24 fps and checks the angle at frame 13. Open the **Exora meter** scene. The blockout uses solid material colors. Use Blockbench for UV work and final playback.

Open the generated project with the [GeckoLib plugin](https://github.com/bernie-g/geckolib/wiki/Making-Your-Models-%28Blockbench%29/229388b193c06a0d91015d4a7bf34de8409601f6) enabled. Select Animate and play `animation.test_meter.sweep`. The 19 cuboids form a charcoal case, copper handle, ceramic dial, pointer and amber pilot light. Only the needle rotates. Check center at 0, 1 and 2 seconds and opposite 48° extremes at 0.5 and 1.5. The [preview](../src/gameTest/java/exora/client/AnimationDemo.java) opens once at the title screen. Space stops or resumes the sweep. Esc returns to the menu. The lamp identifies an energized bench in both modes. The switch is a simulated input. There is no placed block, item, packet or registry entry.

![The original Electrical bench meter in the Minecraft development client](images/animation-meter.png)

## Author a production model

1. **Choose a master.** Keep editable files and an authorship or permission note alongside the responsible master in `art/<family>/`. Record editor and plugin versions, units, facing, pivots, clip names and the export command or menu. Track original source assets once. Exclude autosaves, caches and intermediate bakes. Put only game-ready files under `src/main/resources/assets/exora/`. This fixture uses `src/gameTest/resources/assets/exora/` so it stays out of the release JAR.
2. **Block out in Blender.** Use one Blender unit per block. For this fixture Bedrock pixel coordinates map to Blender as `(-x, z, y) / 16`. Up is Blender +Z and the front is −Y. Use a centered ground origin, apply scale, place rotation origins on physical shafts and keep each rigid part separate. Script repeated wheels, rails and hinge positions with [Blender Python](https://docs.blender.org/api/current/info_quickstart.html). Render or export orthographic guides. Rebuild complex surfaces as boxes in Blockbench. A Blender armature, shader graph or arbitrary mesh does not become a GeckoLib rig by renaming a file.
3. **Rig in Blockbench.** Create a GeckoLib Animated Model with the correct subtype. Use 16 pixels per block, +Y up, −Z forward and a floor-centered root. Verify with an asymmetric left-side detail. Keep a stable `root`, then a body or frame and named moving children. Parent a wheel to its steering knuckle, a tool to its wrist and a door to its hinge. Orient the root once. Keep gameplay seats, ports, collisions and reach in common code. Avoid bone scaling that shifts child pivots.
4. **Paint and export.** Follow all eight [palette and silhouette specifications](#a-family-resemblance-across-eight-ages). Use box UVs or deliberate per-face islands with padding. Bake simple directional highlights, fasteners and wear into the atlas. Keep port markings independent of paint variants. Export GeckoLib geometry and animation JSON separately and save the PNG. With a defaulted model, place them in `geo/<type>/<id>.geo.json`, `animations/<type>/<id>.animation.json` and `textures/<type>/<id>.png`. Use `entity`, `block` or `item` as appropriate. The preview uses `object`.
5. **Check emissive pixels.** Use [AutoGlowingGeoLayer](https://github.com/bernie-g/geckolib/wiki/Emissive-Textures-%28Geckolib4%29) with a matching `<id>_glowmask.png`. Clear unlit pixels to RGBA zero, including RGB. The 4.9.6 loader treats any nonzero pixel as selected. The object preview skips the redundant second translation on the glow pass. Check both passes after upgrades. Use a separate off-state design for unpowered indicators. Test daylight, darkness and resource reload without shaders.

## Drive and budget motion

Keep renderer registration on the physical client. Use the matching Geo block, item or entity adapter. Cache one animation manager per instance or a stable instance ID for shared items. Define clips once. Give independent controllers disjoint bones. Keep the base pose first and short overlays last. Use a small transition and a real rest pose. Send compact state changes, a sequence number and start tick for approved one-shots. Rebuild sustained poses from a tracking snapshot on join or reload. Discard older events. Suppress repeated sounds on reconnect. Animation callbacks never spend FE, deliver stock or advance simulation.

Start a small mechanism near this fixture's two bones, one controller and one atlas. For a first vehicle, review complexity at 128 cuboids, 24 moving bones, a 256² atlas or a second material pass. These are review points, not measured limits. Compare frame time and allocations at 1, 16 and 64 visible instances with a static control. Check culling at oblique angles, passengers, reduced motion and distant idle cost. Cut hidden faces and distant layers before increasing budgets. Keep a native item icon and share immutable baked geometry. Profile large rigs separately before approving a fleet.

## Petroleum masters

Use the [petroleum generator](../art/petroleum/generate.py), [audio source](../art/petroleum/works_audio.py) and [rotor clearance check](../art/petroleum/district_rig.py). Check motion against the [fixed plans](PETROLEUM.md#fixed-plans). Preserve the relationship between actual paid work, moving hardware and port markings.

1. Block out a head, one bay of line, a valve, the still and a small engine against a lathe. Test all four facings with asymmetric marks. Check the stroke envelope, head contact, service reach, culling bounds and silhouette at 4, 16 and 48 blocks. Repeat with tower downpipes, two adjoining galleries and alternator clearance before painting.
2. For every machine prepare idle and active body states, separately readable unpowered and blocked indicators, item icon, interaction outline, control legend, port diagrams and sound/subtitle mapping. Include the incomplete section and each fitted role. Share rigid geometry by section. Bake pipes by connected face, sleeve and icon, with ordinary block rendering even in a long corridor. No ticker for a welded joint.
3. Use one moving root per controller. For the beam author crank → pitman linkage and separately pivoted walking beam → head, keeping rod travel vertical. Sample a shared constrained cycle into rigid tracks and compare both rendering paths at quarters and stop/resume. Native single-axis wheels, sliders, needles and stepped gauges suffice elsewhere. Try GeckoLib only for coordinated links or cylinder banks. Keep a native fallback for every clip and no dependency from common code on either renderer.
4. Sync incarnation, sequence, pose, phase, start tick and quantized load on transitions. Trial at most four sustained corrections per second per active tracked controller. Reconstruct mid-cycle on join. Ignore stale events. Screen Effects zero fixes poses and suppresses optional particles. Trial full motion within 24 blocks, simplified shafts through 48, then static state. Keep block silhouettes and status independent of animated draw distance. Trial four audible loops and eight brief particle events per second near the viewer. No effects for hidden or distant machinery.
5. Require deterministic export checks, padded UVs and off-state emissive checks as above. Compare daylight, darkness, oblique views, multiple GUI scales, grayscale, reduced motion, resource reload, late tracking and no optional mods. Measure 1/16/64 controllers plus a long static line against the same scene idle. See [acceptance criteria](#production-and-acceptance).

### Paint and connection vocabulary

Keep gunmetal `#363E45` on mass, brushed steel `#929DA3` on wear faces, industrial orange `#E27532` on grips and service lines and signal orange `#FFAB64` only on active details. From [foundry paint](../art/foundry/paint.py) retain edge `#CCDBDF`, alloy `#596773`, rim `#242B32`, shadow `#141B22`, oxide `#90462B`, ceramic `#F7E3C6`, brick `#74493A` and belt `#29333A`. Use the existing half-block weld pitch and shallow steel grain. Welded vertical seams on vessels, short dark streaks below fill necks, a polished arc on the handwheel, soot confined to the brick heater. Keep broad faces quiet. Use the assembly's edge for highlights. Never outline an entire tower in luminous orange.

Read from the operator side. Inputs have a pale inward arrow and two-digit number. Products carry an orange outward arrow and letter. Heat has a brick brow and flame. FE has ceramic lugs, a bolt and on Level II a double notch. In-line meters repeat flow arrows. Use a plain round collar for oils, angular double rim for gas, a ribbed collar for material cuts. Run matching stripes through elbows and place a label plate at junctions. Keep the pipe spine thin enough for a second parallel grade to read. A header has a visibly heavier sleeve. Avoid a text label on every block.

| Plain oil | Gas | Material and service |
| --- | --- | --- |
| Crude Oil · solid drop | Wet Gas · bubble and drop | Bottoms · three low bars |
| Settled Oil · divided drop | Industrial Gas · paired bubbles | Bitumen · paving tile |
| Field Oil · drop and tool | — | Condensate · small drop under arch |
| Motor Fuel · wheel | — | Feedstock · folded sheet |
| Station Oil · piston | — | Naphtha · open diamond |

A port tooltip gives full name, accepted grade, direction, held quantity, rated access and committed last-second rate. A dry socket still shows the expected type. Keep markings independent of resource-pack dye. Validate monochrome signs from several blocks away and icons at inventory size.

### Movement sheet

Each row is an asset and interaction request. Match the fixed plans. Interpolate accepted progress between updates. Completion and flow indications follow settlement. A sound is local feedback, never the only signal.

| Build and silhouette | What moves and why | Operator cue, sound and particles |
| --- | --- | --- |
| 1 · Scanner and stake | Fold-up ceramic viewer, weighted needle turns to the last confirmed bearing. Pin extends the sight. | One dry tick on a paid scan, two at a pin. Text shows distance band and grade even with motion off. |
| 1 · Pumpjack | Five-block open trestle, asymmetric horsehead, offset crank and narrow vertical rod. Advance a full beam cycle per 120 mB accepted, roughly 3/1.5/1 s across grades. Tie crank, connecting link, beam and polished rod to one phase. | Stroke total at base, last grant under the dial. Counterweight clack on a completed visible cycle, no liquid spray. Mid-stroke hold fixes the crank. |
| 1 · Field Still | Squat brick belly, offset steel pot, folded return tube, two visible sight slits. Shutter opens on paid heat. Two catches drop together on settlement. | Small heat band during paid work. One muffled latch and a brief heat mote. A stopped heat retains a mechanical token, not a live glow. |
| 1 · Field Engine | Guarded spoked flywheel proud of a short skid. Piston pin follows the crank with revolutions proportional to FE delivered. | Thud in short groups under load. A raised flag exposes the stop lever when isolated. |
| 2 · Mill and transfer | Low paired rollers and open grease chute, parallel plunger and check disk on the pump. Mill nip closes during paid work. Plunger follows actual internal lift. | Tray flap only on product. Two scales distinguish stock lifted from stock delivered. A click on meeting a parcel target. |
| 2–3 · Tank farm | Local tank with outside float, silo with faceted shoulders, welded bands, vertical sight ladder and a sliding pointer. Wheel spokes show isolation. | Pointer follows owned stock in sixteenths. Show exact amount on use. Shallow meter swing on real transfers. Silence for passive pipes. |
| 3 · Separator and Gas Dresser | Low horizontal drum in saddles beside two upright cans. Guarded eccentric follows paid separation. Twin vanes turn toward separate dresser receivers at commit. | Low rolling sound, then two short valve taps. A protruding letter tab indicates the full side. No vent plume for stored gas. |
| 3 · Gas Engine | Paired narrow cylinders and shared rocker above a long base. Alternate strokes with actual delivered FE. | Softer paired beats than the Field Engine. The intake pointer reaches zero on a closed supply. |
| 3 · Drum and processor | Angled paddle shaft under a split lid. A small bearing cap becomes a broad collar with Bulk Head installed. Processor uses a framed moving platen and visible selected die. | Drum motion follows paid blend. A single press, retract and tray slide span a mold order. Show the real committed stack at the end. |
| 4 · Tower | Square service plinth, nine-block stepped column with two exposed takeoffs and a narrow cap. Use static bands and an occasional half-turn linkage at each takeoff. | Three work bands climb with paid progress. Product flags latch together at settlement. Only then pulse outlet needles on delivery. A distant single release note and two brief heater motes. |
| 4 · Depot and Motor Generator | Short covered block with orange belt guard. Reel handle lifts with an inserted can. A near-side counter tracks actual delivery. | Refill clink once per completed request. Fitted reserve flag on the generator. Stop the belt when no FE leaves. |
| 5 · Converter and Diesel | Low arched paired chambers with indexed return gate. Taller bank of cylinder covers, side rods and heavy ribbed generator housings on the Diesel. | The gate points to the selected order before work. Carbon ejection only on commit. Diesel gives a slow loaded knock and a thin heat wisp. |
| 6 · Turbine and distribution | Long split shell, exposed guarded shaft window, two alternator ends. Turbine spins with combined draw. Separate needle on each end. Bank uses a visible rack with twin notches. | One rising tone under load. Opening one breaker drops only its needle. Relay flag and pack tray show actual mode. |
| All · optional detailing | Hand-operated gate hinge, ladder hoops, kick strips, capped hoses, bolted beam ends. | One latch when a gate is used. Keep a clear line of sight to the working machinery. |

## Mechanized production

Use [the master workflow](#author-a-production-model). Keep editable files, dimensions, facing, palette, authorship, pivot names and export instructions together under the family in `art/`. Reuse `foundry` and `petroleum`. Prepare `factory`, `vehicles`, `robotics` and `field` only with actual assets. The rows are production targets. Numbers are near-view review ceilings in cuboids / moving bones / square atlas edge in pixels per visual unit, excluding shared static world blocks. Profile exceptions against an equivalent baked silhouette.

| Stage and asset | Components, texture and visible feedback | Motion, sound and interaction | Budget |
| --- | --- | --- | --- |
| A1–A2 stock and furnace | Stamped edges, brick seam, cold blue steel, separate soot mask, two distinct port lips | Paid heat brightens vents, latch thumps on settlement, obstruction outlines numbered cell | 64/6/128 |
| A3 tools | Separate chuck, cross slide and cutter. Cast legs and ground ways | Hold paid spindle and cutter position, clamp click and contact pitch. Reserve head or die feedback for optional tooling | 80/10/128 |
| A4–A5 assembly and handling | Rail, opposed clamps, marked tray, belt slats, fork and raised notch | Follow paid stroke and actual cargo. Single ratchet on delivery. Tap stopped latch for blocking face | 48/6/128 per station, 16/2/64 per belt |
| B1–B2 wiring and media | Recessed teal sockets, ceramic edge contacts, four individually keyed bays | Confirm cable joins by bevel, isolate by stripe, animate only latch movement. Dry insertion click and capacity bar | 8/0/32 cable, 56/6/128 rack |
| B3–B4 desk | Recessed phosphor glass, physical keys, tray and amber holding strip | Opening hum and single accepted key sound. Keyboard focus, progress, exact variant tooltip and return ghost | 64/4/128 plus one screen |
| B5–B6 couplers and board | Side arrows embossed on pale steel, mechanical tally and clock | Blip per grouped receipt, tick on rule change. Preserve last-known time under disconnect stripe | 32/4/64 fitting, 48/3/128 board |
| C1–C2 extraction | Counterweight, pivot beam, crank, graded band, sight glass and valve stem | Link beam to real stroke, low pump knock, stopped float on isolation. Show accepted direction and trapped grade | 96/12/128 controller, 12/1/32 pipe |
| C3–C5 processing | Banded headers, ladders, visible trays, heater shutters, A/B/D port badges and molded output | Compressor rhythm, one heat flare per payment, hiss on accepted service. Flash no more than once on blocked output | 96/10/256 moving core |
| C6 generation | Separate turbine core, vents, bearing ends, governor needles and breaker flags | Coast whine to silence, independent E/F needles. Trip clack, relay reset and starter diagram | 112/14/256 core |
| D1–D3 hull | Separate frame, shell, glazing, cabin, steer knuckles, springs, lamps and wheel hubs | Compress over slab, animate brake, drive and reverse states. Match tire sound to surface. Check seats from inside | 128/24/256 |
| D4–D6 yard and cockpit | Gantry, clamp, hose, door hinge, dashboard needles, masked paint and fabric | Interlock before lift, charging click, soft reserve cue, rear view and stable horizon options | 80/10/128 bay, 32/5/128 cabin detail within hull |
| E1–E2 perimeter | Ribbed plate, pull bar, striped insulated post, shutter and lens hood | Obstruction reverses leaf. Alarm once per transition. Capped radar sweep and stale stamp | 48/6/128 |
| E3–E4 mounts | Indexed ring, sealed drawer, tall safe flag, bright practice stripe | Traverse from accepted pose, vent while cooling, release chime, reduced-effects ring. Inhibit lever visible from aisle | 80/12/128, 12/1/64 token |
| E5 and shared docks | Distinct wheels, rotors or legs, replaceable tool silhouette, pack latch | Stride or rotor cadence, return beacon and dock chirp. Freeze on blocked route. Show remaining margin | 72/16/128 |
| E6–E8 field | Recessed map, keyed locker, fabric armor panels, range pennant, track shoes and colored crew marks | Revoke closes feed, latch on safe reload, recoil-free option, articulated ring and tracked travel. Local stop stays visible | 64/8/128 console, 32/4/64 gear, 160/28/256 tracked hull |

Start at 16 pixels/block and use deliberate trim islands. Test blockout in all rotations before detailing. Limit each family to opaque plus one translucent or emissive overlay near view. Beyond 32 blocks freeze minor rig motion and bake interiors. Beyond 64 omit overlays and distant particles while preserving required safety silhouettes. Cap local moving effects at 32 particles per event and four closest continuous loops per family. Debounce repeated alarms. Send no particles to hidden feeds.

Gate each export with a native and optional client comparison, still and active at 1/16/64 instances, same camera, warm-up and frame samples as [the lathe study](#rendering-cost). Trial ≤4 ms extra p95 over static control for 64 small machines or 16 moving vehicles. Capture the 64-vehicle stress case separately. Record allocations and visible draw passes. Reject z-fighting, slipping wheels, dark unreadable ports, repeated reconnect audio or clipped driver sight lines.

Test 320×240 logical minimum using paged details instead of clipped controls, two GUI scales, long labels, keyboard-only focus, muted sound, monochrome and reduced motion. Show action, consequence and remedy without hover. Pair state color with shape, text and captions. Have a fresh tester find a broken face, change a destination, park and disarm without consulting a guide. Record failures by asset family before approval.
