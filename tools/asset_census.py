"""Rebuild the asset census from actual exporter manifests and checked-in sources."""
import csv
import io
import json
from pathlib import Path
import re
import runpy
import sys
from types import SimpleNamespace

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MAIN = "src/main/resources/assets/exora/"
DEV = "src/gameTest/resources/assets/exora/"
DEST = ROOT / "docs/asset-census.csv"
CHECK = "--check" in sys.argv
masters = {}
hearth = set("""
    refractory_casing furnace_controller furnace_controller_on fuel_hatch item_port
    charge_return draft_hood fire_bath fire_door fire_ember fire_soak heat_fault heat_ready slag_spout
    banding bath cast ember enamel fault jack kiln lining ready sand shutter soak tray_a tray_b
    ignite draft tap
    belt_conveyor belt_conveyor_on filter_gate filter_gate_on conveyor_cleat
    industrial_controller industrial_controller_on buffer_crate buffer_crate_on buffer_crate_keep buffer_crate_keep_on
    assembly_bench assembly_bench_on assembly_bench_held assembly_head
    power_lathe power_lathe_on power_lathe_held power_lathe.geo power_lathe.animation
    round_blank rod_pair axle_blank spindle carriage handwheel tool_post
""".split())


def exports(family):
    script = f"art/{family}/generate.py"
    sys.path.insert(0, str(ROOT / "art" / family))
    sys.argv = [script, "--check"]
    program = runpy.run_path(str(ROOT / script))
    if family == "foundry":
        program["generate"](SimpleNamespace(check=True, blockbench=None, blend=None))
    if family in ("test_meter", "workshop", "electrical", "manufacturing", "utility", "steam", "equipment", "construction"):
        paths = program["export"]()
    else:
        paths = program["assets"]
    if family in ("foundry", "workshop", "electrical", "manufacturing", "utility", "steam", "equipment", "construction"):
        paths = [*paths, *(f"sounds/{family}/{cue}.ogg" for cue in program["SOUNDS"])]
    for path in paths:
        key = (DEV if family == "test_meter" else MAIN) + path
        assert key not in masters, key
        masters[key] = script
    sys.path.pop(0)


for name in ("foundry", "petroleum", "test_meter", "workshop", "electrical", "manufacturing", "utility", "steam", "equipment", "construction"):
    exports(name)
for cue in ("diesel_knock", "converter_gate", "turbine_run"):
    masters[MAIN + "sounds/" + cue + ".ogg"] = "art/petroleum/works_audio.py"

rows = []


def record(path, owner, role, source, detail="", state="unreviewed"):
    rows.append((path, owner, role, source, "MIT*", state, detail))


for base in (MAIN, DEV, "docs/images/", "src/gameTest/resources/data/"):
    for file in sorted((ROOT / base).rglob("*")):
        if not file.is_file() or file.name.startswith("."):
            continue
        path = file.relative_to(ROOT).as_posix()
        if "/foundation/" in path or path.startswith(("docs/images/workshop/", "docs/images/electrical/", "docs/images/manufacturing/", "docs/images/utility/", "docs/images/steam/", "docs/images/equipment/", "docs/images/construction/", "docs/images/foundry/", "docs/images/machining/", "docs/images/assembly/", "docs/images/handling/", "docs/images/materials/")) or base == DEV and path not in masters:
            continue
        local = path.removeprefix(base)
        master = masters.get(path)
        owner = master.split("/")[1] if master else "exora"
        role = "/".join(local.split("/")[:2]) if local.count("/") > 1 else local.split("/")[0]
        info = ""
        stock = owner == "foundry" and (role == "textures/item" or file.stem in hearth or file.stem.startswith(("lathe_", "jig_", "line_")))
        if base == "docs/images/":
            owner, role, master = "docs", "historical capture", "gap: original scene/session"
        elif base.endswith("/data/"):
            owner, role, master = "tests", "rig", "gap: source world"
        elif not master:
            if file.suffix == ".png":
                master = "gap: flattened sprite only"
            else:
                master = "self: editable data"
        if file.suffix == ".png":
            with Image.open(file) as im:
                info = f"{im.width}x{im.height} {im.mode}"
                im.verify()
        if file.suffix == ".json":
            data = json.loads(file.read_text(encoding="utf8"))
            if local.startswith("models/"):
                info = data.get("parent", "") + " " + str(len(data.get("elements", []))) + " local cuboids"
                if owner == "foundry" and data.get("loader") == "neoforge:separate_transforms":
                    stock = True
                    info = f'{len(data["base"]["elements"])} stock cuboids + GUI sprite'
            if local.startswith("blockstates/"):
                info = f'{len(data.get("variants", data.get("multipart", [])))} variants/parts'
        record(path, owner, role, master, info.strip(), "prototyped" if stock or owner in ("workshop", "electrical", "manufacturing", "utility", "steam", "equipment", "construction") else "unreviewed")

assert not (set(masters) - {r[0] for r in rows}), set(masters) - {r[0] for r in rows}
# Inventory code-owned surfaces, including vanilla calls with no Exora resource of their own.
patterns = {
    "pose": r"renderSingleBlock|renderStatic|mulPose|AnimationController|animateTick",
    "panel": r"GuiGraphics|ScreenEvent|MenuScreens|RegisterMenuScreens",
    "integration": r"mezz\.jei|patchouli|geckolib",
    "audio": r"playSound|playLocalSound|SoundEvent|SoundInstance|SoundType\.",
    "particle": r"ParticleTypes|addParticle|sendParticles",
    "light": r"lightLevel|LightTexture|getLightEmission|emissiveRendering",
    "text": r"Component\.|Tooltip|displayClientMessage",
    "equipment": r"getBarWidth|getBarColor|ItemDisplayContext|ArmorMaterial|HumanoidModel",
    "shape": r"VoxelShape|Shapes\.|Block\.box",
    "color": r"MapColor|RegisterColorHandlers|setColor\(",
}
for base in ("src/main/java/exora/", "src/gameTest/java/exora/"):
    for file in sorted((ROOT / base).rglob("*.java")):
        path = file.relative_to(ROOT).as_posix()
        if "gameTest" in base and file.name != "AnimationDemo.java":
            continue
        text = file.read_text(encoding="utf8")
        roles = [key for key, pattern in patterns.items() if re.search(pattern, text)]
        if roles or "/client/" in path or "/compat/" in path:
            names = sorted(set(re.findall(r"(?:ParticleTypes|SoundEvents|SoundType)\.[A-Z_0-9]+", text)))
            record(path, path.split("/")[4], " + ".join(roles) or "client", "self: Java", " ".join(names))
output = io.StringIO()
writer = csv.writer(output, lineterminator="\n")
writer.writerow(["output or source", "owner", "family", "master or gap", "license", "2.0 state", "evidence"])
writer.writerows(sorted(rows))
if CHECK:
    if DEST.read_text(encoding="utf8") != output.getvalue():
        raise SystemExit("Census differs. Run tools/asset_census.py and review the changes.")
else:
    DEST.write_text(output.getvalue(), encoding="utf8", newline="\n")
print(f"{len(rows)} census rows, {len(masters)} generated exports.")
