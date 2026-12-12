# Animated asset workflow

Keep the Workshop and Electrical block models, baked parts and native block entity renderers. A static prop, a tank gauge or a single rotating shaft rarely needs a skeleton. Use GeckoLib 4 for linked mechanisms, articulated bodies, layered motion or equipment that follows a pose. Exora owns the state that drives them.

## Reproduce the bench meter

The [generator](../art/test_meter/generate.py) is the editable master of this test fixture. It produces three views of the same cuboids and pivots. The Blender scene is a scale and motion study, the Blockbench project is an editable rig and the checked-in GeckoLib export is the client input. Editor changes do not automatically flow back into the script.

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

Open the generated project with the [GeckoLib plugin](https://github.com/bernie-g/geckolib/wiki/Making-Your-Models-%28Blockbench%29/229388b193c06a0d91015d4a7bf34de8409601f6) enabled. Select Animate and play `animation.test_meter.sweep`. The 19 cuboids form a charcoal case, copper handle, ceramic dial, pointer and amber pilot light. Only the needle rotates. Check center at 0, 1 and 2 seconds and opposite 48° extremes at 0.5 and 1.5. The [preview](../src/gameTest/java/exora/client/AnimationDemo.java) opens once at the title screen. Space stops or resumes the sweep. Esc returns to the menu. The lamp identifies an energized bench in both modes. The switch is a simulated input. There is no placed block, item, packet or registry entry.

![The original Electrical bench meter in the Minecraft development client](images/animation-meter.png)

## Author a production model

1. **Choose a master.** Keep editable files and an authorship or permission note in `art/<family>/<id>/`. Record editor and plugin versions, units, facing, pivots, clip names and the export command or menu. Track original source assets once. Exclude autosaves, caches and intermediate bakes. Put only game-ready files under `src/main/resources/assets/exora/`. This fixture uses `src/gameTest/resources/assets/exora/` so it stays out of the release JAR.
2. **Block out in Blender.** Use one Blender unit per block. For this fixture Bedrock pixel coordinates map to Blender as `(-x, z, y) / 16`. Up is Blender +Z and the front is −Y. Use a centered ground origin, apply scale, place rotation origins on physical shafts and keep each rigid part separate. Script repeated wheels, rails and hinge positions with [Blender Python](https://docs.blender.org/api/current/info_quickstart.html). Render or export orthographic guides. Rebuild complex surfaces as boxes in Blockbench. A Blender armature, shader graph or arbitrary mesh does not become a GeckoLib rig by renaming a file.
3. **Rig in Blockbench.** Create a GeckoLib Animated Model with the correct subtype. Use 16 pixels per block, +Y up, −Z forward and a floor-centered root. Verify with an asymmetric left-side detail. Keep a stable `root`, then a body or frame and named moving children. Parent a wheel to its steering knuckle, a tool to its wrist and a door to its hinge. Orient the root once. Keep gameplay seats, ports, collisions and reach in common code. Avoid bone scaling that shifts child pivots.
4. **Paint and export.** Follow all eight [palette and silhouette specifications](systems/visual-language.md). Use box UVs or deliberate per-face islands with padding. Bake simple directional highlights, fasteners and wear into the atlas. Keep port markings independent of paint variants. Export GeckoLib geometry and animation JSON separately and save the PNG. With a defaulted model, place them in `geo/<type>/<id>.geo.json`, `animations/<type>/<id>.animation.json` and `textures/<type>/<id>.png`. Use `entity`, `block` or `item` as appropriate. The preview uses `object`.
5. **Check emissive pixels.** Use [AutoGlowingGeoLayer](https://github.com/bernie-g/geckolib/wiki/Emissive-Textures-%28Geckolib4%29) with a matching `<id>_glowmask.png`. Clear unlit pixels to RGBA zero, including RGB. The 4.9.6 loader treats any nonzero pixel as selected. The object preview skips the redundant second translation on the glow pass. Check both passes after upgrades. Use a separate off-state design for unpowered indicators. Test daylight, darkness and resource reload without shaders.

## Drive and budget motion

Keep renderer registration on the physical client. Use the matching Geo block, item or entity adapter. Cache one animation manager per instance or a stable instance ID for shared items. Define clips once. Give independent controllers disjoint bones. Keep the base pose first and short overlays last. Use a small transition and a real rest pose. Send compact state changes, a sequence number and start tick for approved one-shots. Rebuild sustained poses from a tracking snapshot on join or reload. Discard older events. Suppress repeated sounds on reconnect. Animation callbacks never spend FE, deliver stock or advance simulation.

Start a small mechanism near this fixture's two bones, one controller and one atlas. For a first vehicle, review complexity at 128 cuboids, 24 moving bones, a 256² atlas or a second material pass. These are review points, not measured limits. Compare frame time and allocations at 1, 16 and 64 visible instances with a static control. Check culling at oblique angles, passengers, reduced motion and distant idle cost. Cut hidden faces and distant layers before increasing budgets. Keep a native item icon and share immutable baked geometry. Profile large rigs separately before approving a fleet.
