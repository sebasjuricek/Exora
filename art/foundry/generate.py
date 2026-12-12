"""Exora steel works original geometry and material master. Run with --check to verify exports."""
import argparse
import json
from pathlib import Path
import sys

from paint import textures, sprites, png
from rig import LATHE, export_rig

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/exora"
BLOCK = "exora:block/"
FINISH = BLOCK + "foundry/"
SIDES = ("west", "east", "down", "up", "north", "south")
assets = {}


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


LAMP = ("oxide", "signal")
METER = ("dial", "screen")


def furnace():
    # Refractory bricks retained in a welded cage. The continuous rails align across seams.
    casing = []
    for y in (0, 15):
        casing.append(("gun", 0, y, 0, 16, 1, 16))
    # Inset brick panels with steel mullions.

    for x in (0, 15):
        casing.extend([("brick", x, 1, 1, 1, 14, 14), ("brick", 1, 1, x, 14, 14, 1)])
        for z in (0, 15):
            casing.append(("alloy", x, 1, z, 1, 14, 1))
    block("refractory_casing", casing, facing=False)
    shell = [
        ("brick", 0, 1, 2, 16, 14, 14),
        ("gun", 0, 0, 0, 16, 1, 16), ("gun", 0, 15, 0, 16, 1, 16),
        ("alloy", 0, 1, 0, 1, 14, 2), ("alloy", 15, 1, 0, 1, 14, 2),
        ("rim", 1, 1, 1, 14, 14, 1),
        ("steel", 1, 13, .5, 14, 2, .5),
        ("gun", 1, 1, .5, 14, 2, .5),
        ("stripe", 1, 2, 0, 14, 1, .5)]
    block("furnace_controller", shell + [
        ("orange", 1, 8, .5, 14, 5, .5), ("gun", 2, 8.5, 0, 4, 4, .5, {"north": "meter"}),
        ("gun", 6.5, 8.5, 0, 4, 4, .5, {"north": "socket"}),
        ("steel", 11, 9, 0, 3, 3, .5, {"north": "plate1"}),
        ("band", 1, 4, .75, 14, 3, .25, {"north": "band"}),
        ("alloy", 1, 7, 0, 14, 1, 1), ("alloy", 1, 3, 0, 14, 1, 1)]
        + [("rim", x, 4, 0, .75, 3, .75) for x in (2, 4, 7.625, 11.25, 13.25)],
        lights=dict(band=("vent", "heat"), meter=METER))
    block("fuel_hatch", shell + [
        ("oxide", 2, 3.5, .5, 12, 9, .5), ("gun", 3, 4, 0, 8, 8, .5, {"north": "flame"}),
        ("steel", 12, 5, 0, 1, 6, .5), ("orange", 2, 5, 0, 1, 2, .5),
        ("orange", 2, 9, 0, 1, 2, .5)])
    block("item_port", shell + [
        ("gun", 1, 3, .75, 14, 10, .25),
        ("steel", 2, 5, .25, 6, 6, .5, {"north": "in"}),
        ("steel", 8, 5, .25, 6, 6, .5, {"north": "out"}),
        ("orange", 2, 11, 0, 12, 1, .75), ("alloy", 2, 4, 0, 12, 1, .75)])


def workshops():
    cabinet = [
        ("rim", .25, 0, .25, 15.5, 1, 15.5),
        ("gun", .5, 1, 1, 15, 5, 14, {"west": "in", "east": "in", "south": "out"}),
        ("vent", 1, 1.5, .5, 5, 4, .5),
        ("alloy", 6.5, 1.5, .5, 4, 4, .5, {"north": "socket"}),
        ("lamp", 11, 1.5, .5, 3.5, .5, .5),
        ("steel", 0, 6, 0, 16, 1, 16),
        ("shadow", .5, 7, .5, 15, .5, 15),
        ("stripe", .5, 5, 15, 15, 1, .5)]
    for x in (0, 15):
        cabinet.extend([("alloy", x, 1, 0, 1, 5, 1), ("alloy", x, 1, 15, 1, 5, 1)])
    block("power_lathe", cabinet + [
        ("orange", 11, 2.5, .5, 3.5, 3, .5, {"north": "plate2"}),
        ("gun", .5, 7.5, 12, 15, 7.5, 3), ("orange", .5, 15, 12, 15, 1, 3),
        ("vent", 5, 8, 11.5, 6, 6, .5),
        ("edge", 3, 7.5, 6.5, 10, 1, 1), ("steel", 3, 7.5, 9, 10, 1, 1),
        ("orange", 0, 7.5, 2, 3.75, 7.5, 10),
        ("alloy", .5, 15, 3, 3, .5, 8),
        ("rim", .25, 10, 1.5, 3.25, 4, .5, {"north": "meter"}),
        ("alloy", 3.75, 10, 5, .5, 4, 4),
        ("gun", 12.75, 7.5, 4, 3.25, 6.5, 7), ("orange", 12.75, 14, 4, 3.25, 1, 7),
        ("steel", 12, 11, 6, .75, 2, 2),
        ("steel", 13.5, 9, 3.5, 1.5, 3, .5),
        ("stripe", .5, 7.5, 1, 15, .75, 1), ("steel", 3.75, 8.25, 3, 9, .5, 1)],
        lights=dict(lamp=LAMP, meter=METER), motion=LATHE)
    block("assembly_bench", cabinet + [
        ("orange", 11, 2.5, .5, 3.5, 3, .5, {"north": "plate3"}),
        ("steel", 3, 7.5, 3, 10, .5, 9), ("rim", 4, 8, 4, 8, .5, 7),
        ("gun", 0, 7.5, 11, 16, 7.5, 4), ("stripe", 2.5, 14, 10, 11, 1, 1),
        ("orange", .5, 7.5, 4, 2, 8.5, 7), ("orange", 13.5, 7.5, 4, 2, 8.5, 7),
        ("alloy", 1, 8, 3.5, 1, 7, .5), ("alloy", 14, 8, 3.5, 1, 7, .5),
        ("steel", 2.5, 14, 5, 11, 1.75, 2), ("gun", 5.5, 13, 4, 5, 3, 5),
        ("orange", 6, 13.5, 3.75, 4, 2, .25),
        ("lamp", 6.5, 14, 3.5, 3, 1, .25),
        ("rim", 11, 8, .5, 4, 3, 2.5, {"north": "meter"}),
        ("orange", 1, 7.5, 1, 2, .5, 2), ("alloy", 3, 7.5, 1, 2, .5, 2)],
        lights=dict(lamp=LAMP, meter=METER),
        motion=dict(assembly_head=[("steel", 7, 11, 5.5, 2, 4, 2),
                                   ("alloy", 5.5, 10.5, 5, 5, .5, 3),
                                   ("oxide", 6, 10, 5.5, 4, .5, 2)]))


def handling():
    belt = [("gun", 2, 5, 0, 12, 3, 16),
            ("belt", 2, 8, 0, 12, 2, 16, {"up": "route"})]
    for x in (0, 14):
        belt.extend([("alloy", .25 if x == 0 else x, 6, 0, 1.75, 3, 16), ("orange", x, 9, 0, 2, 1, 16)])
        for z in (1, 12):
            belt.extend([("gun", x, 0, z, 2, 6, 3), ("steel", 0 if x == 0 else 15.5, 6.5, z, .5, 2, 3)])
    block("belt_conveyor", belt + [
        ("lamp", 0, 8, 5, 2, .5, 6), ("lamp", 14, 8, 5, 2, .5, 6)],
        lights=dict(lamp=LAMP, route=("straight", "straight")))
    block("filter_gate", belt + [
        ("gun", .5, 10, 6, 1, 1, 4), ("lamp", 14, 10, 5, 2, .25, 6),
        ("orange", 2, 2, 3, 12, 3, 10), ("vent", 1, 2, 4, 1, 3, 8),
        ("steel", 14, 2, 4, 1, 3, 8)],
        lights=dict(lamp=LAMP, route=("fork", "divert")))
    model("conveyor_cleat", [("alloy", 3, 10, 7.5, 10, .25, 1),
                             ("steel", 6, 10, 7, 4, .25, .5),
                             ("orange", 3, 10, 8.5, 1, .25, .5),
                             ("orange", 12, 10, 8.5, 1, .25, .5)])
    crate = [("gun", .5, 1, .5, 15, 12, 15), ("rim", 0, 0, 0, 16, 1, 16),
             ("alloy", 0, 13, 0, 16, 2, 16), ("gun", 1, 15, 1, 14, .75, 14),
             ("orange", 2, 8, 0, 12, 1, .5), ("orange", 2, 8, 15.5, 12, 1, .5),
             ("steel", 6, 11, 0, 4, 2, .5), ("lamp", 5, 9.5, 0, 6, .75, .5),
             ("alloy", 6, 3, 0, 4, 4, .5, {"north": "plate4"})]
    for x in (0, 14):
        for z in (0, 14):
            crate.append(("steel", x, 1, z, 2, 12, 2))
    for x in (2, 12):
        crate.append(("orange", x, 15, 0, 2, 1, 16))
    block("buffer_crate", crate, lights=dict(lamp=("rim", "alarm")))
    block("industrial_controller", [
        ("gun", .5, 2, 1, 15, 10, 14),
        ("alloy", 0, 0, 0, 16, 2, 16),
        ("vent", 0, 4, 3, 16, 6, 10), ("orange", 0, 12, .5, 16, 2, 15),
        ("steel", 1, 14, 1, 14, 1, 14), ("lamp", 4, 15, 5, 8, 1, 6),
        ("steel", 1, 3, .5, 14, 9, .5),
        ("rim", 1.5, 3.5, 0, 8, 8, .5, {"north": "meter"}),
        ("gun", 10, 4, 0, 4, 3, .5, {"north": "plate5"}),
        ("lamp", 10, 8, 0, 4, 3, .5, {"north": "lamp"}),
        ("stripe", 1, 2, 0, 14, 1, 1)],
        lights=dict(lamp=("rim", "alarm"), meter=("screen", "dial")))


def generate(args):
    furnace()
    workshops()
    handling()
    tiles = textures()
    used = set()
    for path, contents in assets.items():
        if path.startswith("models/"):
            used.update(json.loads(contents).get("textures", {}).values())
    for tile in sorted(used):
        name = tile.removeprefix(FINISH)
        assets[f"textures/block/foundry/{name}.png"] = png(tiles[name])
    for item, image in sprites().items():
        assets[f"textures/item/{item}.png"] = png(image)
        put(f"models/item/{item}", dict(parent="minecraft:item/generated",
                                       textures=dict(layer0="exora:item/"+item)))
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
    print(f"Verified {len(assets)} steel works exports.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--blockbench", type=Path)
    parser.add_argument("--blend", type=Path)
    generate(parser.parse_args(sys.argv[sys.argv.index("--")+1:] if "--" in sys.argv else None))
