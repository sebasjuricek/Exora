"""Original B1–B6 works master. Coordinates in sixteenths from NW bottom, front north."""

import math
import re
import json
from pathlib import Path
import sys
from random import Random
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "art/foundry"))
from paint import P, grain, png, vary

DEST = ROOT / "src/main/resources/assets/exora"
assets = {}
model = "exora:block/field/"
oils = [
    "crude_oil",
    "field_oil",
    "still_bottoms",
    "bitumen",
    "settled_oil",
    "wet_gas",
    "industrial_gas",
    "condensate",
    "petrochemical_feedstock",
    "naphtha",
    "motor_fuel",
    "station_oil",
]
faces = ["west", "east", "down", "up", "north", "south"]
directions = ["north", "east", "south", "west"]
custom = set()


def put(name, obj):
    assets[name + ".json"] = (json.dumps(obj, indent=2) + "\n").encode()


def tile(name, image):
    custom.add(name)
    assets["textures/block/field/" + name + ".png"] = png(image)


def finish(name):
    return (model if name in custom else "exora:block/foundry/") + name


def mesh(name, boxes):
    textures = {"particle": finish("gun")}
    elements = []
    if name.startswith("section_") and name.count("_") == 1 or name == "head":
        boxes = [
            (
                m,
                16 - x - w,
                y,
                z,
                w,
                h,
                d,
                *[
                    {("east" if side == "west" else "west" if side == "east" else side): v for side, v in ps.items()}
                    for ps in panels
                ],
            )
            for m, x, y, z, w, h, d, *panels in boxes
        ]
    for index, box in enumerate(boxes):
        mat, x, y, z, w, h, d, *panels = box
        start, end = (x, y, z), (x + w, y + h, z + d)
        assert all(-16 <= a < b <= 32 for a, b in zip(start, end)), box
        sides = {}
        for i, face in enumerate(faces):
            axis, upper = divmod(i, 2)
            plane = (end if upper else start)[axis]
            if any(
                o is not box
                and (
                    o[axis + 1] <= plane < o[axis + 1] + o[axis + 4]
                    if upper
                    else o[axis + 1] < plane <= o[axis + 1] + o[axis + 4]
                )
                and all(o[j + 1] <= start[j] and end[j] <= o[j + 1] + o[j + 4] for j in range(3) if j != axis)
                for o in boxes
            ):
                continue
            panel = panels[0].get(face) if panels else None
            material = panel or mat
            textures[material] = finish(material)
            spec = dict(texture="#" + material)
            if panel or min(start) < 0 or max(end) > 16:
                spec["uv"] = [0, 0, 16, 16]
            sides[face] = spec
        # Recess the substrate very slightly wherever a later detail shares its plane.
        bounds = [list(start), list(end)]
        for i, face in enumerate(faces):
            a, k = divmod(i, 2)
            if any(
                o[1 + a] + k * o[4 + a] == bounds[k][a]
                and all(o[1 + j] < end[j] and o[1 + j] + o[4 + j] > start[j] for j in range(3) if j != a)
                for o in boxes[index + 1 :]
            ):
                bounds[k][a] += (-0.02 if k else 0.02) * (1 + index % 4)
        start, end = bounds
        if sides:
            elements.append(json.dumps({"from": start, "to": end, "faces": sides}, separators=(",", ":")))
    metadata = dict(parent="minecraft:block/block", textures=textures)
    if name == "journal_bearing":
        metadata["display"] = {"gui": dict(rotation=[12, 201, 0], scale=[0.9] * 3)}
    if name.startswith("scanner_"):
        metadata["display"] = {
            "gui": dict(rotation=[22, 202, 0], scale=[1.05] * 3),
            "firstperson_righthand": dict(rotation=[-24, 180, 0], translation=[-3.15, 5.5, 1], scale=[0.365] * 3),
            "firstperson_lefthand": dict(rotation=[-24, 180, 0], translation=[-3.15, 5.5, 1], scale=[0.365] * 3),
        }
    header = json.dumps(metadata, indent=2)
    assets["models/block/field/" + name + ".json"] = (
        header[:-2] + ',\n  "elements": [\n    ' + ",\n    ".join(elements) + "\n  ]\n}\n"
    ).encode()


def item(name, parent):
    put("models/item/" + name, dict(parent=model + parent))


def block(name, boxes, icon=None):
    mesh(name, boxes)
    put(
        "blockstates/" + name,
        dict(variants={"facing=" + face: dict(model=model + name, y=i * 90) for i, face in enumerate(directions)}),
    )
    if icon:
        mesh(name + "_icon", boxes + icon)
    item(name, name + ("_icon" if icon else ""))


ink, rim, alloy, steel, edge, cream, orange, oxide, hot = [
    P[k] for k in "shadow rim alloy steel edge ceramic orange oxide signal".split()
]
tile("ceramic", grain("ceramic"))
for name in ["inlet", "out_a", "out_b", "bolt", "burner", "meter", "latch", "label"] + oils:
    im = Image.new("RGB", (16, 16), rim)
    g = ImageDraw.Draw(im)
    g.rectangle((1, 1, 14, 14), fill=ink, outline=alloy)
    if name in oils:
        i = oils.index(name)
        shade = [rim, oxide, P["brick"], P["belt"], alloy, P["gun"], steel, oxide, P["brick"], alloy, orange, vary(P["alloy"], -15)][i]
        g.rectangle((1, 1, 14, 14), fill=shade, outline=steel)
        if i == 11:
            g.rectangle((3, 3, 12, 7), fill=cream)
            g.line((3, 5, 12, 5), fill=ink)
            g.line((8, 8, 6, 11), fill=steel, width=3)
            g.ellipse((4, 9, 8, 13), fill=orange)
            g.point((6, 11), ink)
        elif i == 9:
            g.line([(7, 2), (13, 7), (8, 13), (2, 8), (7, 2)], fill=cream, width=2)
        elif i == 10:
            g.ellipse((2, 2, 13, 13), outline=ink, width=2)
            for end in [(7, 3), (12, 10), (4, 11)]:
                g.line([(8, 8), end], ink, 2)
            g.rectangle((7, 7, 8, 8), fill=cream)
        elif i in (5, 6):
            g.ellipse((3, 3, 8, 8), outline=cream, width=2)
            if i == 6:
                g.ellipse((7, 7, 12, 12), outline=cream, width=2)
            else:
                g.polygon([(10, 6), (12, 10), (11, 12), (8, 12), (7, 10)], fill=cream)
        elif i == 7:
            g.arc((3, 3, 12, 11), 180, 360, fill=cream, width=2)
            g.polygon([(8, 6), (10, 10), (9, 12), (6, 12), (5, 10)], fill=cream)
        elif i == 8:
            g.polygon([(4, 3), (8, 3), (11, 6), (11, 12), (4, 12)], fill=cream)
            g.line((8, 3, 8, 6, 11, 6), fill=ink)
            g.line((6, 9, 9, 9), fill=oxide)
        elif i == 3:
            for x, y in [(3, 3), (9, 3), (3, 9), (9, 9)]:
                g.rectangle((x, y, x + 3, y + 3), fill=cream)
        elif i == 2:
            for j in range(3):
                g.rectangle((3 + j, 11 - 3 * j, 12 - j, 12 - 3 * j), fill=cream)
        else:
            g.polygon([(7, 3), (8, 3), (11, 9), (10, 11), (8, 12), (6, 12), (4, 10), (4, 8)], fill=cream)
            if i == 4:
                g.line((7, 3, 7, 12), ink, 1)
            if i == 1:
                g.line((5, 12, 11, 6), ink, 2)
                g.rectangle((8, 6, 10, 8), fill=ink)
        # Fluid sprites are separate from the enamel socket stamps.
        liquid = Image.new("RGB", (16, 16), shade)
        draw = ImageDraw.Draw(liquid)
        for k in range(0, 16, 4):
            draw.line((k, 3, k + 3, 3), vary(shade, 12))
            draw.line((15 - k, 11, 12 - k, 11), vary(shade, -9))
        if i == 11:
            draw.line((0, 6, 15, 6), oxide)
            draw.line((0, 7, 15, 7), vary(orange, -22))
        assets["textures/block/" + name + ".png"] = png(liquid)
    elif name in ["inlet", "out_a", "out_b"]:
        color = cream if name == "inlet" else orange
        glyph = {
            "inlet": ["111001", "101011", "101001", "101001", "111001"],
            "out_a": ["01110", "11011", "11111", "11011", "11011"],
            "out_b": ["11110", "11011", "11110", "11011", "11110"],
        }[name]
        for y, row in enumerate(glyph):
            for x, v in enumerate(row):
                if v == "1":
                    g.point((x + 5, y + 3), color)
        g.polygon([(3, 11), (7, 11), (7, 9), (12, 11), (7, 13), (7, 12), (3, 12)], color)
        if name == "inlet":
            im.paste(im.crop((0, 9, 16, 15)).transpose(Image.Transpose.FLIP_LEFT_RIGHT), (0, 9))
    elif name == "meter":
        g.ellipse((2, 2, 13, 13), fill=cream, outline=steel)
        g.line((4, 7, 5, 5, 9, 4, 11, 6), fill=alloy)
        g.line((8, 9, 10, 5), fill=oxide)
        g.rectangle((7, 8, 8, 9), fill=ink)
    elif name == "burner":
        g.polygon([(6, 13), (3, 10), (5, 5), (6, 8), (9, 2), (12, 9), (10, 13)], orange)
        g.polygon([(6, 12), (8, 8), (9, 12)], cream)
    elif name == "bolt":
        g.polygon([(8, 2), (4, 9), (7, 9), (6, 14), (12, 6), (9, 6), (11, 2)], cream)
    else:
        g.rectangle((2, 2, 13, 5), fill=orange)
        for x in range(3, 14, 2):
            g.line((x, 8, x, 12 if x % 3 else 10), fill=steel)
    tile(name, im)

# Mineral nodules in naturally fractured stone.
im = Image.new("RGB", (16, 16), steel)
g = ImageDraw.Draw(im)
rng = Random(411)
for y in range(16):
    for x in range(16):
        g.point((x, y), vary((124, 123, 121), rng.randrange(-14, 12)))
for x, y in [(1, 3), (7, 1), (10, 7), (3, 11), (13, 13), (5, 6)]:
    g.rectangle((x, y, x + 2, y + 2), fill=P["brick"])
    g.line((x, y + 1, x + 2, y), fill=orange)
    g.point((x, y), cream)
    g.point((x + 3, y + 1), oxide)
tile("bauxite_ore", im)
mesh("bauxite_ore", [("bauxite_ore", 0, 0, 0, 16, 16, 16)])
put("blockstates/bauxite_ore", dict(variants={"": dict(model=model + "bauxite_ore")}))
item("bauxite_ore", "bauxite_ore")

bed = [
    ("rim", 0, 0, 1, 16, 2, 14),
    ("alloy", 0, 2, 2, 16, 1, 12),
    ("gun", 0, 3, 3, 16, 3, 10),
    ("orange", 0, 4, 2, 16, 1, 1),
    ("steel", 0, 3, 13, 16, 1, 1),
]
for x in (1, 13):
    for z in (1, 13):
        bed.append(("steel", x, 2, z, 2, 1, 2))
console = [
    ("gun", 1, 5, 2, 14, 9, 12),
    ("alloy", 1, 14, 2, 14, 1, 12),
    ("rim", 2, 7, 1, 12, 6, 1),
    ("gun", 3, 8, 0.5, 4, 4, 0.5, {"north": "meter"}),
    ("steel", 3, 6, 1, 8, 1, 1),
    ("orange", 12, 6, 0.5, 1, 2, 1),
    ("ceramic", 5, 0, 5, 6, 2, 6, {"down": "bolt"}),
]
block("pumpjack", bed + console)
mesh(
    "pumpjack_icon",
    [
        ("gun", 0, 1, 4, 16, 2, 8),
        ("orange", 0, 3, 4, 16, 1, 1),
        ("steel", 7, 3, 6, 2, 9, 4),
        ("steel", 2, 3, 7, 1, 9, 2),
        ("gun", 2, 11, 6, 14, 2, 4),
        ("steel", 2, 13, 6, 14, 1, 4),
        ("orange", 0, 9, 5, 4, 7, 6),
        ("oxide", 0, 9, 5, 1, 7, 6),
        ("orange", 7, 11, 5, 2, 2, 1),
        ("alloy", 11, 3, 5, 5, 6, 6),
        ("steel", 13, 7, 4, 1, 6, 2),
        ("orange", 11, 5, 3, 5, 2, 2),
    ],
)
item("pumpjack", "pumpjack_icon")
block("field_still", bed + console + [("brick", 0, 5, 5, 1, 10, 10), ("brick", 15, 5, 5, 1, 10, 10)])
# The flywheel, pitman, lugs and governor are separate rigid meshes.
wheel = [
    ("alloy", 7, 2, 1, 2, 12, 1),
    ("alloy", 2, 7, 1, 12, 2, 1),
    ("steel", 6, 6, 0.4, 4, 4, 1.5),
    ("orange", 7, 7, 0, 2, 2, 0.5),
    ("steel", 11, 7, 0, 2, 2, 1),
]
for a in (0, 1):
    for b in (0, 1):
        x = 2 + 10 * a
        y = 2 + 10 * b
        wheel.extend([("orange", x, y, 1, 2, 2, 1.5), ("steel", x + 1 - 2 * a, y + 1 - 2 * b, 1, 2, 2, 1)])
for i in (0, 14):
    wheel += [("rim", 4, i, 0.7, 8, 2, 2), ("rim", i, 4, 0.7, 2, 8, 2)]
mesh("wheel", wheel)
mesh("piston", [("steel", 6, 7, 0, 8, 1, 1), ("oxide", 13, 6, 0, 2, 3, 1.5)])
mesh("flag", [("orange", 12, 10, 2, 2, 4, 1), ("ceramic", 11, 13, 2, 4, 1, 1)])
block(
    "field_engine",
    bed
    + [
        ("gun", 1, 5, 4, 14, 7, 10),
        ("rim", 2, 6, 3, 10, 5, 1, {"north": "vent"}),
        ("steel", 2, 12, 5, 12, 1, 8),
        ("orange", 1, 9, 4, 14, 1, 10),
        ("gun", 11, 12, 9, 3, 4, 3),
        ("rim", 10, 15, 8, 5, 1, 5),
        ("steel", 14, 5, 5, 2, 7, 7, {"east": "inlet"}),
        ("ceramic", 5, 0, 5, 6, 2, 6, {"down": "bolt"}),
        ("steel", 13, 5, 2, 2, 6, 2),
        ("orange", 12, 10, 1, 4, 1, 3),
        ("gun", 6, 13, 6, 4, 1, 5),
        ("orange", 0, 2, -0.1, 13, 1, 1),
        ("alloy", 0, 3, -0.1, 1, 8, 1),
        ("alloy", 12, 3, -0.1, 1, 8, 1),
    ],
    wheel,
)
vessel = [
    ("gun", 2, 1, 1, 12, 13, 14),
    ("alloy", 1, 1, 2, 14, 13, 12),
    ("steel", 2, 14, 2, 12, 1, 12),
    ("gun", 5, 15, 5, 6, 1, 6),
    ("rim", 0, 0, 0, 16, 1, 16),
]
for y in [2, 12]:
    vessel += [("steel", 1, y, 0.5, 14, 1, 15), ("steel", 0.5, y, 1, 15, 1, 14)]
vessel += [
    ("alloy", 5, 5, 0, 6, 6, 2, {"north": "out_a"}),
    ("steel", 5, 5, 14, 6, 6, 2, {"south": "inlet"}),
    ("rim", 2, 3, 0.4, 2, 9, 1),
    ("orange", 12, 4, 0.4, 2, 8, 1),
    ("edge", 8, 4, 1, 1, 1, 1),
]
block("storage_tank", vessel)
mesh("float", [("ceramic", 1, 3, 0, 4, 1, 1)])
mesh("valve", [("gun", 11, 7, 0, 4, 1, 1)])
for name, material in [("live", "signal"), ("stopped", "steel"), ("fault", "orange"), ("dark", "shadow")]:
    mesh(name, [(material, 8, 10, 0, 5, 1, 1)])
for stamp in ("bolt", "burner", "out_a", "out_b", "inlet", "field_oil"):
    mesh("alarm_" + stamp, [("rim", 8, 7, -0.25, 5, 5, 1, {"north": stamp})])
mesh("token", [("ceramic", 8, 8, 0, 2, 1, 1)])
mesh("shutter", [("orange", 4, 5, 0, 8, 2, 1), ("heat", 5, 6, 0.2, 6, 1, 0.5)])
mesh("catch", [("steel", 6, 11, 0, 4, 2, 1)])
mesh(
    "beam",
    [
        ("gun", 0, 5, 6, 16, 5, 4),
        ("steel", 0, 10, 5, 16, 1, 6),
        ("orange", 0, 4, 5, 16, 1, 6),
        ("alloy", 6, 5, 5, 2, 5, 6),
    ],
)
mesh(
    "head",
    [
        ("oxide", 4, 0, 5, 8, 16, 6),
        ("orange", 10, 1, 4, 3, 14, 8),
        ("steel", 5, 5, 4, 6, 6, 8),
        ("rim", 6, 6, 3, 4, 4, 10),
        ("gun", 1, 3, 6, 4, 10, 4),
    ],
)
mesh("shaft", [("steel", 7, 0, 7, 2, 16, 2)])
mesh(
    "linkage",
    [
        ("alloy", 7, 0, 3, 2, 16, 2),
        ("edge", 7, 1, 2.75, 1, 14, 0.25),
        ("orange", 6, 0, 2, 4, 2, 4),
        ("orange", 6, 14, 2, 4, 2, 4),
    ],
)
mesh(
    "counter",
    [
        ("rim", 5, 1, 5, 6, 14, 6),
        ("alloy", 6, 1, 4, 4, 13, 8),
        ("orange", 2, 1, 4, 12, 4, 8),
        ("steel", 6, 6, 3, 4, 4, 10),
        ("steel", 7, 12, 2, 2, 2, 10),
    ],
)
mesh("brace", [("alloy", 7, 0, 3, 2, 16, 2), ("steel", 7, 0, 2, 2, 16, 1)])
sections = {
    "free": [
        ("alloy", 1, 0, 1, 14, 2, 14),
        ("steel", 1, 14, 1, 14, 2, 14),
        ("orange", 6, 13, 0, 4, 2, 2),
        ("gun", 2, 6, 2, 12, 4, 12, {"north": "latch"}),
    ]
    + [("gun", x, 2, z, 2, 12, 2) for x in (1, 13) for z in (1, 13)]
}
sections["out"] = bed + [
    ("gun", 1, 6, 3, 15, 7, 10),
    ("steel", 0, 5, 4, 2, 8, 8, {"west": "out_a"}),
    ("orange", 4, 6, 4, 2, 8, 8),
    ("rim", 6, 6, 2, 8, 5, 2, {"north": "vent"}),
]
sections["drive"] = bed + [("gun", 2, 5, 5, 12, 5, 6), ("steel", 0, 7, 6, 16, 2, 4)]
sections["bed"] = bed + [("gun", 0, 6, 6, 16, 2, 4)]
sections["head"] = bed + [("alloy", 4, 6, 4, 8, 8, 8), ("orange", 3, 11, 3, 10, 2, 10), ("rim", 5, 14, 5, 6, 2, 6)]
sections["post"] = [("alloy", 5, 0, 5, 6, 16, 6), ("steel", 4, 0, 4, 8, 3, 8), ("orange", 4, 12, 4, 8, 2, 8)]
sections["crank"] = [
    ("gun", 5, 0, 6, 6, 7, 6),
    ("steel", 4, 3, 5, 8, 4, 8),
    ("gun", 1, 0, 13, 2, 16, 2),
    ("steel", 1, 15, 1, 2, 1, 13),
]
sections["rod"] = [("gun", 3, 0, 1, 2, 10, 2), ("gun", 11, 0, 1, 2, 10, 2), ("orange", 3, 9, 1, 10, 1, 2)]
for key in ("tail", "link", "hub", "arm", "nose"):
    sections[key] = [("alloy", 0, 0, 1, 16, 1, 1), ("orange", 0, 2, 1, 16, 1, 1), ("gun", 1, 0, 1, 1, 3, 1)]
for key in ("hub", "nose"):
    sections[key] += [("alloy", 6, -6, 1, 1, 9, 1), ("alloy", 6, -6, 1, 1, 1, 6)]
sections["hub"] += [("gun", 5, 0, 6, 6, 10, 5), ("steel", 4, 4, 4, 8, 8, 8), ("orange", 6, 6, 3, 4, 4, 10)]
base = bed + [("brick", 0, 5, 2, 16, 10, 14), ("steel", 0, 15, 2, 16, 1, 14), ("alloy", 0, 4, 1, 2, 11, 2)]
for key, face, stamp in [("in", "north", "inlet"), ("a", "south", "out_a"), ("b", "south", "out_b")]:
    sections[key] = base + [
        ("rim", 3, 5, 0, 10, 10, 16),
        ("orange" if key != "in" else "steel", 4, 6, 0, 8, 8, 16, {face: stamp}),
        ("gun", 2, 5, 1, 2, 10, 2),
        ("steel", 12, 5, 1, 2, 10, 2),
    ]
sections["back"] = base
sections["heat"] = base + [("rim", 3, 4, 0, 10, 10, 3, {"north": "burner"}), ("oxide", 2, 13, 0, 12, 2, 3)]
sections["pot"] = [
    ("gun", 1, 0, 1, 14, 12, 14),
    ("alloy", 2, 0, 0, 12, 12, 16),
    ("steel", 2, 12, 2, 12, 2, 12),
    ("orange", 1, 8, -0.15, 14, 1, 16),
    ("gun", 5, 14, 5, 6, 2, 6),
    ("steel", 0, 6, 5, 16, 3, 3),
    ("rim", 3, 2, -0.3, 3, 9, 1),
    ("rim", 10, 2, -0.3, 3, 9, 1),
    ("ceramic", 4, 3, -0.35, 1, 7, 1),
    ("ceramic", 11, 3, -0.35, 1, 7, 1),
]
sections["hood"] = [
    ("brick", 0, 0, 2, 16, 5, 14),
    ("gun", 1, 5, 3, 14, 2, 12),
    ("rim", 8, 7, 9, 5, 8, 5),
    ("alloy", 7, 14, 8, 7, 2, 7),
    ("steel", 0, 6, 5, 5, 3, 3),
]
sections["boiler"] = [
    ("gun", 2, 0, 3, 12, 8, 12),
    ("steel", 1, 7, 2, 14, 2, 14),
    ("orange", 3, 3, 4, 10, 8, 10),
    ("alloy", 4, 11, 4, 8, 1, 9),
    ("steel", 6, 6, 5, 10, 3, 3),
    ("rim", 4, 1, 1, 8, 5, 2, {"north": "vent"}),
]
for key in ["riser", "cap", "return"]:
    sections[key] = [
        ("gun", 2, 0, 2, 12, 5, 12),
        ("steel", 1, 4, 1, 14, 1, 14),
        ("alloy", 5, 5, 5, 6, 7, 6),
        ("orange", 6 if key == "riser" else 0, 10, 6, 10 if key != "cap" else 16, 3, 3),
        ("steel", 5, 9, 5, 6, 1, 6),
    ]
from gas_house import machines, skin, workshop

skin(tile)
machines(sections, block, bed)
workshop(mesh, item, block, put, model, bed)
from tower_yard import yard

yard(mesh, item, block, tile, sections, bed)
from conversion_works import works

works(mesh, item, block, tile, sections)
from power_district import district

district(mesh, item, block, tile, sections)
# Every role is a legal saved block state even on a loose fitting. Keep all three
# existing variant tables complete when a new plan changes the Java role list.
source = (ROOT / "src/main/java/exora/industry/WorksSection.java").read_text()
enum = source.split("public enum Role", 1)[1].split(";", 1)[0]
roles = {s.lower() for s in re.findall(r"\b([A-Z][A-Z0-9_]*)\(", enum)}
assert roles == set(sections), roles ^ set(sections)
for key, boxes in sections.items():
    mesh("section_" + key, boxes)
put(
    "blockstates/tray_bundle",
    dict(
        variants={
            f"facing={f},role={k}": dict(
                model=model + ("section_" + k if k.startswith("tower_tray") else "spare_tray"), y=i * 90
            )
            for k in sections
            for i, f in enumerate(directions)
        }
    ),
)
put(
    "blockstates/turbine_rotor",
    dict(variants={
        f"facing={f},role={k}": dict(
            model=model + ("section_turbine_rotor" if k == "turbine_rotor" else "spare_rotor"), y=i * 90
        )
        for k in sections
        for i, f in enumerate(directions)
    }),
)
for b in ["works_section", "heater_box"]:
    put(
        "blockstates/" + b,
        dict(
            variants={
                f"facing={f},role={k}": dict(
                    model=model + "section_" + ("heat" if b == "heater_box" and k != "tower_heat" else k), y=i * 90
                )
                for k in sections
                for i, f in enumerate(directions)
            }
        ),
    )
    item(b, "section_" + ("free" if b == "works_section" else "heat"))

for i, oil in enumerate(oils):
    stamp = oil
    for header in (False, True):
        oil = stamp + "_header" if header else stamp
        pipe = oil if header else oil + "_line"
        width = 8 if header else 6
        start = 8 - width / 2
        body = width - 1
        band = ["rim", "orange", "oxide", "ceramic", "alloy", "belt", "edge", "brick", "gun", "steel", "orange", "ceramic"][i]
        mesh(oil, [("steel", start, start, start, width, width, width, {f: stamp for f in faces})])
        # Keep a continuous stripe on straight spans. Stamp end fittings and junctions only.
        mesh(oil + "_spine", [(band, start + 0.5, start + 0.5, start + 0.5, body, body, body)])
        straight = [{f: str(k // 2 == axis).lower() for k, f in enumerate(faces)} for axis in range(3)]
        corners = [{a: "true", b: "true"} for k, a in enumerate(faces) for j, b in enumerate(faces) if k // 2 < j // 2]
        ends = [{f: str(k == tip).lower() for k, f in enumerate(faces)} for tip in range(-1, 6)]
        parts = [
            dict(when=dict(OR=straight), apply=dict(model=model + oil + "_spine")),
            dict(when=dict(OR=corners + ends), apply=dict(model=model + oil)),
        ]
        for k, f in enumerate(faces):
            boxes = []
            for t, w, offset, length in [
                ("alloy", body, 2, 3 if header else 4),
                ("steel", width, 0, 2),
                (band, width, 2, 1),
                *([("gun", 9, 1, 1)] if header else []),
            ]:
                xyz = [8 - w / 2] * 3
                sizes = [w] * 3
                xyz[k // 2] = offset if not k % 2 else 16 - offset - length
                sizes[k // 2] = length
                boxes.append((t, *xyz, *sizes))
            mesh(oil + "_" + f, boxes)
            parts.append(dict(when={f: "true"}, apply=dict(model=model + oil + "_" + f)))
        put("blockstates/" + pipe, dict(multipart=parts))
        mesh(
            oil + "_icon",
            [
                ("steel", 1, 5, 5, 14, 6, 6),
                ("alloy", 0, 4, 4, 3, 8, 8),
                ("alloy", 13, 4, 4, 3, 8, 8),
                *([("gun", 3, 3, 3, 1, 10, 10), ("gun", 12, 3, 3, 1, 10, 10)] if header else []),
                (band, 5, 4, 4, 6, 8, 8, {"north": stamp}),
            ],
        )
        item(pipe, oil + "_icon")
item("header_pipe", "industrial_gas_header_icon")
item("line_pipe", "crude_oil_icon")


def rotated(name, boxes, degrees):
    mesh(name, boxes)
    path = "models/block/field/" + name + ".json"
    data = json.loads(assets[path])
    for part in data["elements"]:
        part["rotation"] = dict(angle=degrees, axis="y", origin=[8, 8, 8])
    assets[path] = (json.dumps(data, indent=2) + "\n").encode()


post = [
    ("oxide", 7, 0, 7, 2, 14, 2),
    ("steel", 6, 2, 6, 4, 2, 4),
    ("orange", 6, 11, 6, 4, 2, 4),
    ("gun", 4, 6, 6, 8, 5, 1, {"north": "label", "south": "label"}),
]
arrow = [("ceramic", 7, 14, 2, 2, 1, 12), ("orange", 6, 14, 3, 4, 1, 2), ("orange", 5, 14, 5, 6, 1, 2)]
mesh("stake", post + arrow)
rotated("stake_diag", post + arrow, -45)
put(
    "blockstates/survey_stake",
    dict(
        variants={
            "bearing=" + str(i): dict(model=model + ("stake_diag" if i % 2 else "stake"), y=90 * (i // 2))
            for i in range(8)
        }
    ),
)
item("survey_stake", "stake")

# A folding scanner, glazed recessed compass and translating sight.
scanner = [
    ("gun", 2, 2, 5, 12, 11, 6),
    ("steel", 2, 2, 4, 12, 2, 8),
    ("rim", 3, 4, 4, 10, 8, 1),
    ("ceramic", 4, 4, 3.8, 8, 8, 0.25),
    ("orange", 12, 4, 3, 1, 7, 1),
    ("alloy", 1, 4, 6, 2, 8, 4),
    ("steel", 13, 7, 6, 2, 5, 4),
    ("orange", 13, 11, 6, 2, 2, 4),
    ("gun", 4, 12, 6, 8, 2, 4),
]
for x, y in [(4, 7.75), (11.3, 7.75), (7.75, 4), (7.75, 11.3)]:
    scanner.append(("alloy", x, y, 3.55, 0.55, 0.55, 0.3))
scanner.append(("steel", 7.45, 7.45, 2.9, 1.1, 1.1, 1.1))
overrides = []
for i in range(17):
    name = "scanner_" + str(i)
    parts = scanner.copy()
    if i:
        a = math.pi * (i - 1) / 4
        for j in range(-2, 4):
            parts.append(
                (
                    "oxide" if j > 0 else "rim",
                    round(7.5 - j * math.sin(a), 2),
                    round(7.5 + j * math.cos(a), 2),
                    3,
                    1,
                    1,
                    1,
                )
            )
        parts += [("steel", 2, 13, 5, 12, 1, 6), ("ceramic", 3, 14, 8, 10, 2, 2)]
        if i > 8:
            parts += [("orange", 6, 14, 4, 4, 2, 2), ("rim", 7, 15, 3, 2, 1, 1)]
        overrides.append(dict(predicate={"exora:bearing": i / 16}, model=model + name))
    mesh(name, parts)
put("models/item/geological_scanner", dict(parent=model + "scanner_0", overrides=overrides))
for name, body, stamp in [
    ("service_can", "alloy", "label"),
    ("sample_canister", "steel", "latch"),
    ("bauxite_sample", "oxide", "latch"),
]:
    wide = name == "service_can"
    w = 10 if wide else 6
    x = 8 - w // 2
    mesh(
        name,
        [
            ("rim", x, 1, 5, w, 2, 6),
            (body, x, 3, 5, w, 9, 6),
            ("steel", x, 11, 5, w, 2, 6),
            ("orange", x + 1, 13, 6, 3, 1, 4),
            ("gun", x + 1, 5, 4, w - 2, 5, 1, {"north": stamp}),
            ("gun", x + w - 2, 12, 7, 2, 3, 2),
            ("steel", x + w - 5, 14, 7, 4, 1, 2),
        ],
    )
    item(name, name)
for name, material in [("bauxite", "oxide"), ("aluminum_stock", "steel")]:
    im = Image.new("RGBA", (16, 16))
    g = ImageDraw.Draw(im)
    if name == "bauxite":
        g.polygon([(1, 9), (5, 3), (11, 2), (15, 8), (12, 13), (5, 14)], ink)
        for x, y in [(5, 4), (9, 3), (11, 7), (3, 8), (7, 9)]:
            g.polygon([(x - 1, y + 2), (x + 1, y), (x + 3, y + 1), (x + 2, y + 4), (x, y + 4)], oxide)
            g.line((x, y + 1, x + 2, y + 1), orange)
            g.point((x, y + 1), cream)
    else:
        for y in (6, 3):
            g.polygon([(1, y + 4), (10, y), (14, y + 2), (14, y + 5), (5, y + 9), (1, y + 7)], rim)
            g.polygon([(2, y + 4), (10, y + 1), (13, y + 2), (5, y + 6)], edge)
            g.line((5, y + 7, 13, y + 3), steel)
            g.line((2, y + 5, 4, y + 6), alloy)
    assets["textures/item/" + name + ".png"] = png(im)
    put("models/item/" + name, dict(parent="minecraft:item/generated", textures=dict(layer0="exora:item/" + name)))

from gathering import gathering

gathering(mesh, item, block, tile, put, bed, model, oils)

from power_yard import power_yard

power_yard(mesh, item, put, tile, model, directions, assets)

for path, data in assets.items():
    p = DEST / path
    if "--check" in sys.argv:
        actual = p.read_bytes() if p.exists() else None
        if actual and path.endswith(".json"):
            actual = actual.replace(b"\r\n", b"\n")
        if actual != data:
            raise SystemExit("Stale export: " + path)
    else:
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(data)
print(len(assets), "field exports")
