# Animated asset workflow

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

Keep the Workshop and Electrical block models, baked parts and native block entity renderers. A static prop, a tank gauge or a single rotating shaft rarely needs a skeleton. Use GeckoLib 4 for linked mechanisms, articulated bodies, layered motion or equipment that follows a pose. Exora owns the state that drives them.

## Mechanized steel shop

The original [foundry master](../../art/foundry/generate.py), [pixel art](../../art/foundry/paint.py) and [motion tracks](../../art/foundry/rig.py) generate 91 runtime exports. They include the ten block designs, eight item icons, active states, native moving pieces and the GeckoLib lathe. Run in an isolated Python 3.13 environment with Pillow 13.0.0. Add bpy 5.2.5 for the optional Blender study. The scripts below assume the build directory exists.

~~~sh
python -B art/foundry/generate.py --check
python -B art/foundry/generate.py --check --blockbench build/power_lathe.bbmodel
python -B art/foundry/generate.py --check --blend build/power_lathe.blend
~~~

Omit `--check` to regenerate. The Blockbench project embeds its atlas. The Blender scene verifies the tool withdrawal at frame 73. Both derive from the same cuboids and pivots at 16 pixels per block, front toward negative Z. Edit the masters to preserve changes. Generated editor files stay outside the JAR.

The two-second `animation.power_lathe.turn` clip drives the spindle, carriage, tool post and handwheel. GeckoLib 4.9.6 clients share the visual cycle. A native renderer follows the same feed, withdrawal and return without GeckoLib. The bench moves its head vertically. Idle mechanisms use baked models. The furnace lights the heat band during accepted work. Belts move staged goods and a cleat together, with a sample on the gate. Set Screen Effects to zero for fixed poses. Minecraft block sounds and particles mark work and completion.

## Reproduce the bench meter

The [generator](../../art/test_meter/generate.py) is the editable master of this test fixture. It produces three views of the same cuboids and pivots. The Blender scene is a scale and motion study, the Blockbench project is an editable rig and the checked-in GeckoLib export is the client input. Editor changes do not automatically flow back into the script.

From the repository root with Python 3.10+ and Java 21, run

~~~sh
python art/test_meter/generate.py --check
python art/test_meter/generate.py --check --blockbench test_meter.bbmodel
./gradlew runClient -PanimationDemo
~~~

On Windows use `py -3.13` and `.\gradlew.bat`. Omit `--check` to regenerate the four game exports after editing the script. Save editor copies outside the repository or under ignored `build/`. The standard library handles the JSON, atlas, mask and Blockbench project. For the Blender study, use a fresh process in the repository root

~~~sh
blender --background --factory-startup --python art/test_meter/generate.py -- --check --blend test_meter.blend
~~~

Alternatively run the script with `--check --blend test_meter.blend` in an isolated Python 3.13 environment with `bpy==5.2.5`. The script inserts the pivot keys at 24 fps and checks the angle at frame 13. Open the **Exora meter** scene. The blockout uses solid material colors. Use Blockbench for UV work and final playback.

Open the generated project with the [GeckoLib plugin](https://github.com/bernie-g/geckolib/wiki/Making-Your-Models-%28Blockbench%29/229388b193c06a0d91015d4a7bf34de8409601f6) enabled. Select Animate and play `animation.test_meter.sweep`. The 19 cuboids form a charcoal case, copper handle, ceramic dial, pointer and amber pilot light. Only the needle rotates. Check center at 0, 1 and 2 seconds and opposite 48° extremes at 0.5 and 1.5. The [preview](../../src/gameTest/java/exora/client/AnimationDemo.java) opens once at the title screen. Space stops or resumes the sweep. Esc returns to the menu. The lamp identifies an energized bench in both modes. The switch is a simulated input. There is no placed block, item, packet or registry entry.

![The original Electrical bench meter in the Minecraft development client](../images/animation-meter.png)

## Author a production model

1. **Choose a master.** Keep editable files and an authorship or permission note in `art/<family>/<id>/`. Record editor and plugin versions, units, facing, pivots, clip names and the export command or menu. Track original source assets once. Exclude autosaves, caches and intermediate bakes. Put only game-ready files under `src/main/resources/assets/exora/`. This fixture uses `src/gameTest/resources/assets/exora/` so it stays out of the release JAR.
2. **Block out in Blender.** Use one Blender unit per block. For this fixture Bedrock pixel coordinates map to Blender as `(-x, z, y) / 16`. Up is Blender +Z and the front is −Y. Use a centered ground origin, apply scale, place rotation origins on physical shafts and keep each rigid part separate. Script repeated wheels, rails and hinge positions with [Blender Python](https://docs.blender.org/api/current/info_quickstart.html). Render or export orthographic guides. Rebuild complex surfaces as boxes in Blockbench. A Blender armature, shader graph or arbitrary mesh does not become a GeckoLib rig by renaming a file.
3. **Rig in Blockbench.** Create a GeckoLib Animated Model with the correct subtype. Use 16 pixels per block, +Y up, −Z forward and a floor-centered root. Verify with an asymmetric left-side detail. Keep a stable `root`, then a body or frame and named moving children. Parent a wheel to its steering knuckle, a tool to its wrist and a door to its hinge. Orient the root once. Keep gameplay seats, ports, collisions and reach in common code. Avoid bone scaling that shifts child pivots.
4. **Paint and export.** Follow all eight [palette and silhouette specifications](systems/visual-language.md). Use box UVs or deliberate per-face islands with padding. Bake simple directional highlights, fasteners and wear into the atlas. Keep port markings independent of paint variants. Export GeckoLib geometry and animation JSON separately and save the PNG. With a defaulted model, place them in `geo/<type>/<id>.geo.json`, `animations/<type>/<id>.animation.json` and `textures/<type>/<id>.png`. Use `entity`, `block` or `item` as appropriate. The preview uses `object`.
5. **Check emissive pixels.** Use [AutoGlowingGeoLayer](https://github.com/bernie-g/geckolib/wiki/Emissive-Textures-%28Geckolib4%29) with a matching `<id>_glowmask.png`. Clear unlit pixels to RGBA zero, including RGB. The 4.9.6 loader treats any nonzero pixel as selected. The object preview skips the redundant second translation on the glow pass. Check both passes after upgrades. Use a separate off-state design for unpowered indicators. Test daylight, darkness and resource reload without shaders.

## Drive and budget motion

Keep renderer registration on the physical client. Use the matching Geo block, item or entity adapter. Cache one animation manager per instance or a stable instance ID for shared items. Define clips once. Give independent controllers disjoint bones. Keep the base pose first and short overlays last. Use a small transition and a real rest pose. Send compact state changes, a sequence number and start tick for approved one-shots. Rebuild sustained poses from a tracking snapshot on join or reload. Discard older events. Suppress repeated sounds on reconnect. Animation callbacks never spend FE, deliver stock or advance simulation.

Start a small mechanism near this fixture's two bones, one controller and one atlas. For a first vehicle, review complexity at 128 cuboids, 24 moving bones, a 256² atlas or a second material pass. These are review points, not measured limits. Compare frame time and allocations at 1, 16 and 64 visible instances with a static control. Check culling at oblique angles, passengers, reduced motion and distant idle cost. Cut hidden faces and distant layers before increasing budgets. Keep a native item icon and share immutable baked geometry. Profile large rigs separately before approving a fleet.

## Petroleum asset plan

**[B1](FIRST_OIL.md), [B2](GATHERING_LINES.md), [B3](GAS_HOUSE.md), [B4](TOWER_YARD.md), [B5](CONVERSION_WORKS.md) and [B6](POWER_DISTRICT.md)** use an original [material and geometry master](../../art/petroleum/generate.py). Run `python -B art/petroleum/generate.py --check` with the foundry Pillow setup. Omit the flag to regenerate. [FieldRenderer](../../src/main/java/exora/industry/client/FieldRenderer.java) solves the crank linkage in model pixels. The [gathering master](../../art/petroleum/gathering.py) defines the asphalt grain, bound stock, roller pair, rams, fittings, gauge faces and item views. The [Gas House master](../../art/petroleum/gas_house.py) cuts the jacket, saddles, rocker base and silo into fixed plan cells. The renderer supplies the eccentric, vanes, rocker, paddle, die, platen, delivery tray and pointers. Motion follows actual work and discharge. Screen Effects zero fixes the moving poses. The [tower master](../../art/petroleum/tower_yard.py) cuts the vertical shell, rails, motor and service fittings. The [distribution master](../../art/petroleum/power_yard.py) builds double-keyed lugs, handle states, gauge faces, rack fill and charge sprites. The [conversion master](../../art/petroleum/conversion_works.py) cuts two jackets, the Diesel bank, working linkages and dial assemblies. The [audio master](../../art/petroleum/works_audio.py) synthesizes the gate and Diesel one-shots and the continuous turbine loop. The [district master](../../art/petroleum/power_district.py) cuts the hall and guards around a moving shaft. [Check clearance and export editor rigs](POWER_DISTRICT.md#asset-sources). [Reproduction notes](CONVERSION_WORKS.md#asset-sources). Generation checks the fitted section names against WorksSection.Role. Use the [movement sheet and panel brief](systems/visual-language.md#the-petroleum-works) as the shot list and the [plant catalog](catalog/petroleum.md) as the inventory. Match the foundry's 16-pixel geometry grid, −Z front, baked idle shells and reversible native motion path. Keep editable masters and authorship notes under `art/petroleum`. Derive reusable steel tiles, flanges, end caps, bolts, gauges and rail joins from the original material rules. Never repaint compiled textures by hand.

1. Block out a head, one bay of line, a valve, the still and a small engine against a lathe. Test all four facings with asymmetric marks. Check the stroke envelope, head contact, service reach, culling bounds and silhouette at 4, 16 and 48 blocks. Repeat with tower downpipes, two adjoining galleries and alternator clearance before painting.
2. For every machine prepare idle and active body states, separately readable unpowered and blocked indicators, item icon, interaction outline, control legend, port diagrams and sound/subtitle mapping. Include the incomplete section and each fitted role. Share rigid geometry by section. Bake pipes by connected face, sleeve and icon, with ordinary block rendering even in a long corridor. No ticker for a welded joint.
3. Use one moving root per controller. For the beam author crank → pitman linkage and separately pivoted walking beam → head, keeping rod travel vertical. Sample a shared constrained cycle into rigid tracks and compare both rendering paths at quarters and stop/resume. Native single-axis wheels, sliders, needles and stepped gauges suffice elsewhere. Try GeckoLib only for coordinated links or cylinder banks. Keep a native fallback for every clip and no dependency from common code on either renderer.
4. Sync incarnation, sequence, pose, phase, start tick and quantized load on transitions. Trial at most four sustained corrections per second per active tracked controller. Reconstruct mid-cycle on join. Ignore stale events. Screen Effects zero fixes poses and suppresses optional particles. Trial full motion within 24 blocks, simplified shafts through 48, then static state. Keep block silhouettes and status independent of animated draw distance. Trial four audible loops and eight brief particle events per second near the viewer. No effects for hidden or distant machinery.
5. Require deterministic export checks, padded UVs and off-state emissive checks as above. Compare daylight, darkness, oblique views, multiple GUI scales, grayscale, reduced motion, resource reload, late tracking and no optional mods. Measure 1/16/64 controllers plus a long static line against the same scene idle. [Delivery gates](ROADMAP.md#mechanized-b-delivery-plan)
