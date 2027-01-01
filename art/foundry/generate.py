"""Exora steel works original geometry and material master. Run with --check to verify exports."""
import argparse
import json
from pathlib import Path
import sys

from paint import textures, png
import hearth
import stock
import turning
import assembly
import handling
from rig import export_rig

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/exora"
BLOCK = "exora:block/"
FINISH = BLOCK + "foundry/"
SIDES = ("west", "east", "down", "up", "north", "south")
assets = {}
SOUNDS = ("ignite", "draft", "tap", "lathe_clamp", "lathe_cut", "lathe_release", "jig_lock", "jig_drive", "jig_return",
          "line_switch", "line_arrive", "line_hold")


def audio():
    import numpy as np
    import runpy
    foundation = runpy.run_path(str(Path(__file__).resolve().parents[1] / "foundation/generate.py"))
    rate = foundation["RATE"]
    t = np.arange(round(.62 * rate)) / rate
    rng = np.random.default_rng(149)
    air = rng.normal(size=len(t))
    draft = np.convolve(air, np.hanning(95) / 5, mode="same")
    swell = np.sin(np.pi * t / .62)**2
    directory = ROOT / "sounds/foundry"

    def write(name, samples):
        foundation["export"](name, samples, directory)

    # Two jaw contacts, a loaded cut with broad chip noise, then the tray detent.
    foundation["strike"]("lathe_clamp", [(0, .75, 211, 31), (.085, 1, 132, 24), (.101, .23, 503, 23)], write)
    theta = 2 * np.pi * t
    grind = np.sin(245*theta + .7*np.sin(12*theta)) + .31*np.sin(494*theta) + .14*np.sin(1053*theta)
    write("lathe_cut", (grind*.46 + air*.19 + draft*.48) * np.sin(np.pi*t/.62)**1.3)
    foundation["strike"]("lathe_release", [(0, .79, 163, 25), (.072, .54, 425, 15), (.131, .37, 318, 19)], write)

    # Short cam lock, torque clutch and one detent on delivery.
    foundation["strike"]("jig_lock", [(0, .5, 280, 43), (.044, .8, 117, 26), (.063, .15, 740, 38)], write)
    pulse = np.sin(2*np.pi*38*t)**8
    motor = np.sin(2*np.pi*(340*t - 240*t*t)) + .32*np.sin(2*np.pi*(680*t - 480*t*t))
    write("jig_drive", ((.42*motor + air*.24)*(.24+pulse) * np.sin(np.pi*np.minimum(1, t/.22))**2)[:int(rate*.24)])
    foundation["strike"]("jig_return", [(0, .45, 109, 21), (.089, .96, 353, 18), (.094, .27, 711, 14)], write)

    # Cam over center, a single quiet roller detent and the heavier stop paddle.
    foundation["strike"]("line_switch", [(0, .6, 169, 38), (.054, 1, 336, 35), (.071, .31, 604, 51)], write)
    foundation["strike"]("line_arrive", [(0, 1, 134, 51), (.021, .23, 641, 64)], write)
    foundation["strike"]("line_hold", [(0, .48, 247, 32), (.085, 1, 91, 22), (.106, .32, 480, 38)], write)

    # Latch, bellows opening, then a four-beat delivery on the return rollers.
    foundation["strike"]("ignite", [(0, 1, 118, 21), (.067, .44, 340, 20)],
                         lambda n, y: write(n, y + .65 * draft * swell))
    write("draft", (draft + .44 * np.sin(2 * np.pi * (65*t + 31*t*t)) + air * .09) * swell)
    foundation["strike"]("tap", [(0, 1, 213, 19), (.091, .7, 324, 16),
                                 (.16, .52, 241, 23), (.211, .42, 297, 19)],
                         lambda n, y: write(n, y + .12 * air * swell))


def put(path, contents):
    assets[path + ".json"] = (json.dumps(contents, indent=2)+"\n").encode()


def model(name, boxes, **bindings):
    # Drop completely buried faces. MC default UVs for continuous finishes,
    # full UV islands for the individual labels and numbered ports.
    elements, finishes = [], {"particle": FINISH+"gun"}
    for box in boxes:
        material, x, y, z, w, h, d, *label = box
        a, b = (x, y, z), (x+w, y+h, z+d)
        assert all(0 <= a[i] < b[i] <= 16 for i in range(3)), box
        faces = {}
        for side, face in enumerate(SIDES):
            axis, upper = divmod(side, 2)
            plane = (b if upper else a)[axis]
            if any(other is not box and
                   (other[axis+1] <= plane < other[axis+1]+other[axis+4] if upper
                    else other[axis+1] < plane <= other[axis+1]+other[axis+4]) and
                   all(other[i+1] <= a[i] and b[i] <= other[i+1]+other[i+4]
                       for i in range(3) if i != axis) for other in boxes):
                continue
            panel = label[0].get(face) if label else None
            finish = panel or material
            finishes[finish] = FINISH + bindings.get(finish, finish)
            spec = {"texture": "#"+finish}
            if panel:
                spec["uv"] = [0, 0, 16, 16]
            if plane in (0, 16):
                spec["cullface"] = face
            faces[face] = spec
        if faces:
            elements.append(json.dumps({"from": a, "to": b, "faces": faces}, separators=(",", ":")))
    header = dict(parent="minecraft:block/block", textures=finishes)
    text = json.dumps(header, indent=2)[:-2]+',\n  "elements": [\n    '+",\n    ".join(elements)+"\n  ]\n}\n"
    assets[f"models/block/{name}.json"] = text.encode()


def block(name, boxes, *, facing=True, lights=None, motion=None):
    moving = [p for group in motion.values() for p in group] if motion else []
    cold = {k: v[0] for k, v in (lights or {}).items()}
    model(name, boxes + moving, **cold)
    if motion:
        for group, parts in motion.items():
            model(group, parts)
    if lights:
        hot = {k: v[1] for k, v in lights.items()}
        if moving:
            model(name+"_on", boxes, **hot)
        else:
            put(f"models/block/{name}_on", dict(parent=BLOCK+name,
                                                textures={k: FINISH+v for k, v in hot.items()}))
    variants = {}
    for i, direction in enumerate(("north", "east", "south", "west") if facing else [""]):
        for lit in ([False, True] if lights else [False]):
            key = "facing="+direction if facing else ""
            if lights:
                key += ",lit="+str(lit).lower()
            variants[key] = dict(model=BLOCK+name+("_on" if lit else ""), y=i*90)
    put(f"blockstates/{name}", dict(variants=variants))
    put(f"models/item/{name}", dict(parent=BLOCK+name))


def generate(args):
    hearth.structure(block, model)
    turning.export(model, put)
    assembly.export(model, put)
    handling.export(model, put)
    tiles = textures() | hearth.surfaces() | turning.surfaces() | assembly.surfaces() | handling.surfaces()
    # Resource packs can retain the earlier cabinets, directional markings and number plates.
    used = {FINISH+tile for tile in ("plate2", "vent", "stripe", "dial", "screen", "straight", "fork", "divert")}
    for path, contents in assets.items():
        if path.startswith("models/"):
            used.update(json.loads(contents).get("textures", {}).values())
    for tile in sorted(used):
        name = tile.removeprefix(FINISH)
        assets[f"textures/block/foundry/{name}.png"] = png(tiles[name])
    stock.export(assets, png)
    export_rig(assets, put, args)
    for name, data in assets.items():
        path = ROOT / name
        if args.check:
            current = path.read_bytes()
            if name.endswith(".json"):
                current = current.replace(b"\r\n", b"\n")
            if current != data:
                raise SystemExit(f"Stale export {name}")
        else:
            path.parent.mkdir(exist_ok=True, parents=True)
            path.write_bytes(data)
    if not args.blend and not args.blockbench:
        audio()
    print(f"Verified {len(assets)} steel works assets and {len(SOUNDS)} sound definitions.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--blockbench", type=Path)
    parser.add_argument("--blend", type=Path)
    generate(parser.parse_args(sys.argv[sys.argv.index("--")+1:] if "--" in sys.argv else None))
