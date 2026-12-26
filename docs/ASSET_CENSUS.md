# 03a · Asset inventory

**Electrical B.** The [manufacturing master](../art/manufacturing/generate.py) owns the five devices, Reinforced Cable, nine sprites, six surface finishes and six mono cues. It shares Electrical and Workshop fittings and uses the same review status. [Client captures](MANUFACTURING.md) sit outside the census.

**Electrical A.** The [Electrical master](../art/electrical/generate.py) owns the Dynamo, Electric Press, Local Cable, insulated sprite, new finishes and three cues. It reuses Workshop metals, wire and ceramic work. [Review captures](ELECTRICAL.md) stay outside the CSV. Generated work is marked prototyped pending owner review.

**Workshop snapshot.** The [current CSV](asset-census.csv) has 1,553 rows. There are 1,420 production files, 84 Java surfaces, four meter exports, three test rigs and 42 historical images. Of 1,004 generated outputs, 44 now belong to the [Workshop master](../art/workshop/generate.py). These are installed and marked `prototyped` pending review. Eight sprites now have editable masters. The remaining 140 flattened maps and 280 hand-authored data files stay in the queue. New [Workshop captures](WORKSHOP.md) are evidence outside this count. Run `python -B art/workshop/generate.py --check` before the census.

## Original M2 baseline

The [original inventory](https://github.com/sebasjuricek/Exora/blob/d35c08a/docs/asset-census.csv) covers the presentation surface inherited from `8b57c85` and the M1 changes. It is a review queue. Every inherited entry starts **unreviewed** for 2.0. The [foundation studies](FOUNDATIONS.md) are separate **prototypes**. No inherited family has been retired or approved for mass replacement.

## Ownership and gaps

| Surface | Source, scope and first review |
| --- | --- |
| 1,400 production files | 104 blockstate definitions, 979 item or block models, 258 textures, one geometry and one animation file, 52 Patchouli files, English text, three sound files and a sound map. Inspect parents as well as local elements. A zero cuboid item can inherit a whole machine. |
| 91 foundry exports | [Foundry master](../art/foundry/generate.py), paint and rig. Furnace, bench, lathe, fittings, belt, gate, handling and stock. Compare native movement, Gecko spindle/return, emissive states and carried belt items. |
| 862 field exports | [Petroleum entry point](../art/petroleum/generate.py) imports gathering, gas, tower, power, conversion and district sources and the shared paint functions. Includes plan cells, flanges, shell variants, moving machinery, tank markings, fluid handling, fittings and power equipment. Review in assembled, unformed and interrupted states. |
| Three field cues | [Audio master](../art/petroleum/works_audio.py) synthesizes Diesel, gate and turbine. The sound map and language file own subtitle references. Vanilla calls are identified in the Java rows. |
| 296 editable data files | Authored JSON is the available source for remaining blockstates, model parents and variants, item transforms, text, sound map and book entries. No external editor project assumed. Audit ore/world props, tools, pressed parts, tooltips, armor, cables, pipes and glass joins at play size. |
| 148 flattened maps | No layered or procedural master located. Use the path and dimensions to identify the exact baseline. These include early block and item art, two armor layers and three panel backgrounds. Preserve originals and create new editable masters when each family is authorized. |
| 79 Java surfaces | Client and compatibility packages plus presentation call sites. Includes screen geometry, seven JEI files, work and held poses, armor and charge bars, gauge fill, indicator light, work light markers, particles, stock in motion, equipment, survey feedback, sound instances, shape and translated status. Review class and common call sites together. |
| Tests and public history | [Meter](../art/test_meter/generate.py) generates four fixture files. Three structure templates lack a separate authoring world. The 42 historical captures lack reproducible sessions. They remain evidence of earlier behavior. |
| Absent families | No separate vehicle, later-age facility, bespoke shader pack, recorded music, freestanding fluid animation pack or independent illustration master was found. Use the scope register when these families begin. |

**How to read the CSV.** Paths are exact outputs or the code owning the runtime effect. `self` denotes editable checked-in source. `gap` means the original production source could not be located. `MIT*` means the repository declares MIT for Exora work. It does not grant rights to Minecraft, captured third-party visuals, vanilla sounds, fonts or dependencies. Those remain with their authors. Verify provenance before independently redistributing historical images. Inventorying an export supplies no new license.

## Reproduction

Use the [pinned environment](../CONTRIBUTING.md). From the repository root run `python -B tools/asset_census.py --check`. The script enumerates the actual foundry and petroleum generator output maps, verifies their installed files, checks all PNGs and reads JSON. It also identifies the meter and audio paths. Run their separate byte checks and the district clearance check in CONTRIBUTING. Omit `--check` on the census command to refresh only the CSV and review its diff. The Java scan is a conservative index of matching classes and literal calls. It cannot infer every conditional effect from source. Inspect the listed renderers in play.

The study code and resources live in `src/gameTest`. Rebuild with `python -B art/foundation/generate.py` and compare using `--check`. These scripts use original procedural artwork and synthesized waveforms. Shared Ogg page canonicalization is in the petroleum audio module. No downloaded textures, recordings or additional runtime dependencies.

## Finish decision

| A · Oxidized enamel | B · Warm porcelain |
| --- | --- |
| ![Teal trial on the press and charging dock](images/foundation/enamel.png) | ![Warm trial from the same position](images/foundation/limestone.png) |

Keep **A** for the working shop. The dark saturated bridge frames the bright ram. Brass locates the guides and clamp against teal, and the porcelain terminal ribs remain distinct from their housing. B is legible against the brick wall, but the housing competes with the meter and terminals, and red appears on healthy equipment. Reserve pale housings for later instrument trials. Keep red for hazards and the hand grip, give copper to conductive or worked stock, put wear on sliding faces and leave a strong value boundary around every control. Both trials use identical geometry, lights, distance and pose with one atlas. Their submission cost is the same.
