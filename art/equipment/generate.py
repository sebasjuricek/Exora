"""Engineer field kit. Original Exora MIT master, dimensions in sixteenths, +Y up."""
from io import BytesIO
from math import cos, sin, pi
from pathlib import Path
import runpy
import sys

import numpy as np
from PIL import Image, ImageDraw

shop = runpy.run_path(str(Path(__file__).resolve().parents[1]/"utility/generate.py"))
box, png, assets, study, DEST, data = (shop[k] for k in ("box", "png", "assets", "study", "DEST", "data"))
SOUNDS = ("assist", "brace", "cutout", "sweep", "lock", "sample", "service")
TOOLS = ("pickaxe", "axe", "hoe", "shovel", "sword")
ARMOR = ("helmet", "chestplate", "leggings", "boots")
INK, DARK, GUN, STEEL, EDGE = "#141e27", "#253339", "#41565d", "#8da7a7", "#e1eee6"
DEEP, SAGE, LIGHT = "#28514d", "#579180", "#a0d3ad"
RUST, CU, GOLD, BONE = "#723b2b", "#d8753e", "#ffba61", "#ffe8b1"
GREEN, RED = "#7cffcb", "#fd6244"


def plate(d, rect, colors=(DEEP, SAGE, LIGHT)):
    x, y, u, v = rect
    d.rectangle(rect, colors[0], INK)
    d.rectangle((x+1, y+1, u-1, v-2), colors[1])
    d.line((x+1, v-2, x+1, y+1, u-1, y+1), colors[2])


def lamps(d, x, y, n):
    d.rectangle((x, y, x+6, y+3), INK)
    for i in range(3):
        d.line((x+1+i*2, y+1, x+1+i*2, y+2), GREEN if i < n else RED if i == 0 else GUN)


def sprite(name, n):
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)
    iron = (GUN, STEEL, EDGE)
    brass = (RUST, CU, GOLD)
    if name in TOOLS:
        for width, color in ((6, INK), (4, GUN), (2, STEEL)):
            d.line((3, 28, 22, 9), color, width)
        for k in range(4, 13, 2):
            d.line((k-2, 29-k, k+2, 33-k), RUST, 3)
            d.line((k-2, 29-k, k+1, 32-k), CU if k in (4, 12) else "#ad6841")
        if name == "pickaxe":
            outline = [(5, 5), (12, 1), (20, 2), (29, 11), (30, 20), (26, 26), (25, 18), (19, 12), (13, 7)]
        elif name == "axe":
            outline = [(11, 3), (22, 2), (29, 9), (30, 18), (26, 22), (17, 14), (19, 10)]
        elif name == "hoe":
            outline = [(5, 7), (10, 2), (19, 2), (28, 11), (25, 14), (15, 7)]
        elif name == "shovel":
            outline = [(15, 9), (24, 1), (29, 2), (30, 8), (23, 16), (17, 14)]
        else:
            outline = [(12, 15), (25, 2), (31, 0), (29, 7), (16, 20)]
        d.polygon(outline, GUN, INK)
        d.line(outline[:4], STEEL, 2)
        d.line(outline[:3], EDGE)
        if name == "axe":
            d.line((29, 10, 29, 17, 26, 21, 21, 17), EDGE, 2)
            d.line((23, 10, 26, 13, 26, 16), STEEL)
        elif name == "pickaxe":
            d.line((28, 12, 29, 19, 26, 24), EDGE)
        elif name == "sword":
            d.line((16, 16, 28, 4), GOLD if n else CU, 2)
            d.line((8, 12, 20, 24), INK, 5)
            d.line((8, 12, 20, 24), CU, 3)
        else:
            d.line((17, 8, 23, 3) if name == "shovel" else (10, 5, 17, 5), BONE)
        x, y = (11, 13) if name == "sword" else (16, 7)
        plate(d, (x-3, y+3, x+4, y+10), brass)
        for i in (0, 2, 4):
            d.line((x-2+i, y+6-i, x+1+i, y+9-i), RUST)
        plate(d, (x, y, x+8, y+8))
        d.rectangle((x+3, y+2, x+6, y+5), INK)
        d.rectangle((x+4, y+3, x+5, y+4), GOLD)
        lamps(d, x, y+6, n)
    elif name == "helmet":
        plate(d, (5, 5, 26, 24))
        plate(d, (9, 3, 21, 10))
        d.rectangle((6, 13, 25, 25), INK)
        d.rectangle((8, 14, 23, 18), "#185058")
        d.line((9, 15, 20, 15), GREEN if n else STEEL)
        d.line((8, 19, 21, 19), CU)
        for x in [3, 22]:
            plate(d, (x, 14, x+6, 26), brass)
        plate(d, (11, 20, 20, 28), iron)
        lamps(d, 13, 9, n)
    elif name == "chestplate":
        plate(d, (6, 4, 25, 28), iron)
        d.rectangle((11, 3, 20, 8), INK)
        for x in [1, 21]:
            plate(d, (x, 5, x+9, 15))
            d.line((x+1, 12, x+8, 12), GOLD)
        plate(d, (7, 11, 24, 21))
        for y in (22, 25):
            d.line((8, y, 23, y), GUN, 2)
        plate(d, (12, 9, 19, 24), brass)
        lamps(d, 13, 13, n)
    elif name in ("leggings", "boots"):
        if name == "leggings":
            plate(d, (5, 2, 26, 14), iron)
            plate(d, (5, 3, 26, 9), brass)
            lamps(d, 12, 5, n)
        for x in (5, 17):
            plate(d, (x, 10 if name == "leggings" else 6, x+9, 28), iron)
            plate(d, (x, 15, x+9, 23))
            if name == "boots":
                plate(d, (x-3, 20, x+9, 28), iron)
                lamps(d, x+1, 10, n)
            d.line((x+1, 25, x+8, 25), CU)
    elif name == "drive":
        plate(d, (2, 11, 29, 22), iron)
        plate(d, (5, 7, 25, 25))
        plate(d, (10, 6, 21, 26), brass)
        for x in range(12, 21, 3):
            d.line((x, 8, x, 24), RUST)
            d.line((x+1, 8, x+1, 17), GOLD)
        plate(d, (22, 11, 28, 21), iron)
    elif name == "armor_panel":
        for x, y in [(9, 4), (4, 8)]:
            plate(d, (x, y, x+18, y+19))
            d.rectangle((x+1, y+13, x+17, y+15), DARK)
            for k in (3, 15):
                d.rectangle((x+k, y+3, x+k+1, y+4), BONE)
    else:
        plate(d, (2, 10, 29, 20), iron)
        plate(d, (9, 6, 22, 25))
        plate(d, (12, 10, 19, 20), brass)
        d.rectangle((14, 12, 17, 17), INK)
    return im


def armor(inner, n):
    # Vanilla humanoid unwrap doubled. Cuffs and boots share the leg UV,
    # with separate inner trousers and belt under the outer coat.
    im = Image.new("RGBA", (128, 64))
    d = ImageDraw.Draw(im)

    def wrap(u, v, w, h, depth, part):
        if part not in ("belt", "boot"):
            d.rectangle((u+depth, v, u+depth+w-1, v+depth-1), GUN)
            d.rectangle((u+depth+1, v+1, u+depth+w-2, v+depth-2), SAGE)
        if part not in ("coat", "arm", "belt"):
            d.rectangle((u+depth+w, v, u+depth+2*w-1, v+depth-1), DARK)
        x = u
        for side, width in enumerate((depth, w, depth, w)):
            y = v+depth
            front = side == 1
            back = side == 3
            end = x+width-1
            if part == "head":
                plate(d, (x, y, end, y+15))
                d.rectangle((x, y+3, end, y+4), DARK)
                d.line((x, y+3, end, y+3), GOLD)
                if front:
                    d.rectangle((x, y+5, end, y+11), INK)
                    d.rectangle((x+1, y+6, end-1, y+9), "#19505a")
                    d.line((x+2, y+6, end-3, y+6), GREEN if n else STEEL)
                    d.line((x+2, y+7, x+4, y+7), EDGE)
                    plate(d, (x+4, y+10, end-4, y+15), (DARK, GUN, STEEL))
                    for k in (6, 8, 10):
                        d.line((x+k, y+12, x+k, y+14), INK)
                elif back:
                    lamps(d, x+4, y+7, n)
                    d.rectangle((x+2, y+12, end-2, y+14), DARK)
                else:
                    plate(d, (x+3, y+5, end-3, y+13), (RUST, CU, GOLD))
                    lamps(d, x+5, y+7, n)
            elif part == "coat":
                d.rectangle((x, y, end, y+18), DARK)
                for k in (12, 15):
                    d.rectangle((x, y+k, end, y+k+1), GUN)
                    d.line((x, y+k, end, y+k), STEEL)
                if front or back:
                    plate(d, (x, y+2, end, y+12))
                    for k in (1, 12):
                        d.rectangle((x+k, y, x+k+2, y+17), INK)
                        d.line((x+k+1, y, x+k+1, y+16), CU)
                        d.line((x+k, y+4, x+k+2, y+4), BONE)
                    plate(d, (x+4, y+1, end-4, y+(16 if back else 10)), (RUST, CU, GOLD))
                    lamps(d, x+5, y+4, n)
                    for k in range(9, 16 if back else 10, 2):
                        d.line((x+5, y+k, end-5, y+k), INK)
                else:
                    plate(d, (x, y+4, end, y+12))
                d.line((x, y+18, end, y+18), CU)
            elif part == "arm":
                plate(d, (x, y, end, y+8))
                d.line((x, y+5, end, y+5), BONE)
                d.rectangle((x, y+9, end, y+19), DARK)
                plate(d, (x, y+13, end, y+20), (GUN, STEEL, EDGE))
                d.line((x, y+18, end, y+18), CU)
                if side == 0:
                    d.rectangle((x+2, y+2, x+5, y+4), INK)
                    d.line((x+3, y+4, x+4, y+2), GOLD)
            elif part == "belt":
                d.rectangle((x, y+16, end, y+23), DARK)
                plate(d, (x, y+19, end, y+23), (RUST, CU, GOLD))
                if front or back:
                    lamps(d, x+5, y+19, n)
            elif part == "leg":
                d.rectangle((x, y, end, y+23), DARK)
                plate(d, (x, y+1, end, y+9), (DARK, GUN, STEEL))
                d.line((x, y+6, end, y+6), RUST)
                if front:
                    plate(d, (x, y+9, end, y+15))
                elif side == 0:
                    lamps(d, x, y+4, n)
            else:
                d.rectangle((x, y+15, end, y+23), INK)
                plate(d, (x, y+14, end, y+21))
                d.line((x, y+22, end, y+22), CU)
                if front or back:
                    lamps(d, x+1, y+15, n)
                if front:
                    d.rectangle((x, y+19, end, y+20), STEEL)
            x += width

    if not inner:
        # EngineerShell reclaims the overlay UV for brim, ear caps, regulator and pilot.
        d.rectangle((64, 0, 115, 5), DEEP)
        d.rectangle((64, 2, 115, 4), SAGE)
        d.line((64, 4, 115, 4), GOLD)
        d.rectangle((64, 8, 83, 23), GUN)
        for x in (64, 74):
            plate(d, (x, 16, x+7, 23), (RUST, CU, GOLD))
            d.rectangle((x+2, 18, x+5, 21), DARK)
            d.line((x+3, 19, x+4, 19), BONE)
        d.rectangle((84, 8, 115, 25), GUN)
        for x in (88, 104):
            plate(d, (x, 12, x+11, 25))
            for y in (19, 21, 23):
                d.line((x+2, y, x+9, y), INK)
            lamps(d, x+2, 14, n)
        d.rectangle((116, 8, 127, 11), GUN)
        d.rectangle((118, 10, 121, 11), BONE if n else RED)
        wrap(0, 0, 16, 16, 16, "head")
        wrap(80, 32, 8, 24, 8, "arm")
    wrap(32, 32, 16, 24, 8, "belt" if inner else "coat")
    wrap(0, 32, 8, 24, 8, "leg" if inner else "boot")
    return im


def view(rotation, position, scale):
    return dict(rotation=rotation, translation=position, scale=[scale]*3)


def display(first, third):
    return {"firstperson_"+hand: first for hand in ("righthand", "lefthand")} | {
        "thirdperson_"+hand: third for hand in ("righthand", "lefthand")
    } | dict(ground=view([0, 0, 0], [0, 2, 0], .45), fixed=view([0, 180, -35], [0, 0, 0], .68))


def mesh(path, parts, transforms):
    textures = {"particle": "exora:block/electrical/sage"}
    elements = []
    for part in parts:
        faces = {}
        for face in ("up", "down", "west", "east", "north", "south"):
            key = part["sides"].get(face, part["mat"])
            if key is None:
                continue
            family = "electrical" if key in ("coil", "sage", "cap", "jacket") else "workshop"
            if key in ("compass", "glass", "core", "grip", "steel_edge"):
                family = "equipment"
            if key != "meter":
                textures[key] = f"exora:block/{family}/{key}"
            faces[face] = {"texture": "#"+key, "uv": [0, 0, 16, 16]}
        lo, hi = ([round(v, 3) for v in part[k]] for k in ("start", "end"))
        assert all(-16 <= v <= 32 for v in lo+hi)
        elements.append({"from": lo, "to": hi, "faces": faces})
    data("models/"+path, dict(textures=textures, display=transforms, elements=elements))


def perspective(base, icon):
    face = dict(texture="#icon", uv=[0, 0, 16, 16])
    gui = dict(textures=dict(particle=icon, icon=icon), elements=[
        {"from": [0, 0, 8], "to": [16, 16, 8], "faces": dict(south=face)}])
    return {"loader": "neoforge:separate_transforms", "gui_light": "front",
            "textures": {"particle": icon}, "base": base, "perspectives": {"gui": gui}}


def tool(kind, working):
    # Forged shaft, wrapped grip, cell at the heel. A captive striker slides
    # along the brass guide. The tool head stays seated against the anvil.
    y = 8 if kind == "sword" else 12
    shift = .85 if working else 0
    parts = [box("steel", 7.25, -2, 7.25, 1.5, y+4, 1.5),
             box("grip", 6.95, -1.2, 6.95, 2.1, y-4.9, 2.1),
             box("brass", 6.8, -1.8, 6.8, 2.4, .6, 2.4),
             box("base", 6.65, -3, 6.65, 2.7, 1.2, 2.7, down="cap"),
             box("brass", 6.7, y-6.2, 6.7, 2.6, .6, 2.6),
             box("coil", 6.63, y-5.6, 6.63, 2.74, 2.6, 2.74),
             box("steel", 6.28, y-5.6+shift, 6.28, 3.44, 1, 3.44),
             box("brass", 6.12, y-3.1, 6.12, 3.76, .5, 3.76),
             box("sage", 5.95, y-2.6, 6.05, 4.1, 3.6, 3.9, west="vents", east="vents"),
             box("base", 6.4, y-2.15, 5.86, 3.2, 2.8, 4.28, north="meter", south="meter"),
             box("porcelain", 6.32, y+1, 6.32, 3.36, .74, 3.36)]
    if kind == "pickaxe":
        parts += [box("iron", 2.5, 13.74, 6.9, 11, 2.4, 2.2),
                  box("sage", 6.4, 13.74, 6.5, 3.2, 2.8, 3, north="cap", south="cap")]
        for i in range(4):
            for x in (1.25-1.25*i, 13.5+1.25*i):
                parts.append(box("steel" if i < 2 else "bright", x, 13.3-.8*i, 7+i*.18, 1.25, 2.35-i*.18, 2-i*.36))
    elif kind == "axe":
        parts += [box("iron", 3.8, 13.74, 6.75, 7, 3.7, 2.5, north="steel_edge", south="steel_edge"),
                  box("brass", 6.48, 13.74, 6.45, 3, 4, 3.1, north="cap", south="cap"),
                  box("steel", 10.8, 12.5, 7, 2.3, 5, 2),
                  box("steel_edge", 13.1, 11.4, 7.3, 1.8, 6.35, 1.4),
                  box("bright", 14.9, 11, 7.65, .7, 7, .7),
                  box("copper", 11.08, 13.3, 6.85, .5, 3.5, 2.3)]
    elif kind == "hoe":
        parts += [box("iron", 6.5, 13.74, 6.75, 7, 1.9, 2.5, west="cap"),
                  box("steel_edge", 13.5, 11.7, 6.25, 1.3, 4, 3.5),
                  box("bright", 13.7, 10.5, 5.95, .9, 1.2, 4.1)]
    elif kind == "shovel":
        parts += [box("steel_edge", 5.05, 13.74, 7.4, 5.9, 5.2, 1.2),
                  box("bright", 5.7, 18.94, 7.55, 4.6, 1.05, .9),
                  box("iron", 7.2, 13.74, 7, 1.6, 3.45, 2, north="cap", south="cap")]
        for x in (4.6, 10.95):
            parts.append(box("iron", x, 14, 7, .45, 4, 2))
    else:
        parts += [box("iron", 3.65, 9.74, 6.84, 8.7, 1, 2.32),
                  box("brass", 6.45, 9.74, 6.55, 3.1, 1.35, 2.9, south="cap", north="cap"),
                  box("steel_edge", 6.55, 11.09, 7.44, 2.9, 9.4, 1.12),
                  box("copper", 7.65, 11.09, 7.32, .7, 8, 1.36),
                  box("bright", 7.05, 20.49, 7.55, 1.9, 1.15, .9),
                  box("bright", 7.55, 21.64, 7.65, .9, 1, .7)]
    name = "item/equipment/"+kind+("_strike" if working else "")
    mesh(name, parts, display(view([0, -5, -8], [-3.25, 3.7, -1.45], .57),
                              view([0, -90, 0], [0, 5.2, 1.1], .78)))
    return "exora:"+name


def instruments():
    for i in range(4):
        im = Image.new("RGB", (32, 32), DARK)
        d = ImageDraw.Draw(im)
        d.rectangle((1, 1, 30, 30), INK, CU, 2)
        d.rectangle((5, 5, 26, 19), BONE)
        for j in range(4):
            x = 7+6*j
            d.line((x, 6, x, 9), RED if not j else DARK, 2)
        d.line((16, 18, 7+i*6, 9), RUST, 2)
        d.rectangle((14, 16, 18, 20), GUN)
        for j in range(3):
            d.rectangle((6+7*j, 23, 11+7*j, 26), GREEN if i > j else RED if j == 0 else GUN)
        png("block/equipment/meter_"+str(i), im)
    im = Image.new("RGB", (32, 32), BONE)
    d = ImageDraw.Draw(im)
    d.ellipse((1, 1, 30, 30), "#fbefcb", DEEP, 2)
    for i in range(32):
        x, y = sin(i*pi/16), -cos(i*pi/16)
        r = 10 if i % 4 == 0 else 13
        d.line((16+x*r, 16+y*r, 16+x*14, 16+y*14), RED if i == 0 else INK, 2 if r == 10 else 1)
    d.line((14, 9, 14, 5, 17, 9, 17, 5), RUST)
    png("block/equipment/compass", im)
    for filled in (False, True):
        im = Image.new("RGB", (16, 16), "#24414c")
        d = ImageDraw.Draw(im)
        if filled:
            for x, y in [(5, 10), (1, 8), (9, 7), (4, 4)]:
                plate(d, (x, y, x+5, y+5), (RUST, CU, GOLD))
        d.line((1, 2, 1, 13), "#90cacf")
        for y in (2, 5, 8, 11):
            d.line((12, y, 14, y), EDGE)
        png("block/equipment/"+("core" if filled else "glass"), im)
    im = Image.new("RGB", (16, 16), RUST)
    d = ImageDraw.Draw(im)
    for y in range(-4, 20, 4):
        d.line((0, y, 15, y+3), INK)
        d.line((0, y+1, 15, y+4), "#b66b42")
    png("block/equipment/grip", im)
    im = study["tile"](1, "8ca1a1")
    d = ImageDraw.Draw(im)
    for x, color in enumerate((EDGE, STEEL, GUN, STEEL, EDGE)):
        d.line((x, 0, x, 31), color)
        d.line((31-x, 0, 31-x, 31), color)
    png("block/equipment/steel_edge", im)


def scanner():
    # Face +Z so increasing X is east in hand. Eight absolute bearings,
    # a raised latch for a new pin, no exact position on a distant sweep.
    case = [box("base", 2, 2, 5, 12, 11, 4), box("sage", 2.2, 2.5, 8.9, 11.6, 10, 1.1),
            box("brass", 3.4, 3.4, 10, 9.2, 9.2, .5), box("ink", 3.8, 3.8, 10.5, 8.4, 8.4, .35, south="compass"),
            box("steel", 7.5, 7.5, 10.85, 1, 1, .76, south="cap"),
            box("grip", 1, 3, 5.2, 1.2, 8, 4.85), box("grip", 13.8, 3, 5.2, 1.2, 8, 4.85),
            box("iron", 1.5, 1, 5, 13, 1.8, 5.3, south="vents"),
            box("steel", 2, 12.5, 5, 12, 1.15, 5.15),
            box("coil", 12.4, 13.65, 6, 1.6, 1.7, 1.6), box("porcelain", 12.35, 15.35, 5.95, 1.7, .6, 1.7),
            box("red", 13.8, 11, 6.2, 1.45, 1.5, 2.5)]
    overrides = []
    for i in range(17):
        parts = case.copy()
        if i:
            a = (i-1)*pi/4
            for j in (-2, -1, 1, 2, 3):
                parts.append(box("red" if j > 0 else "ink", 7.51+j*sin(a), 7.51+j*cos(a), 10.89, .98, .98, .36))
            parts += [box("base", 5, 13.65, 6, 6, .7, 3)]
            if i > 8:
                parts += [box("brass", 6, 14.35, 6.5, 4, 1.5, 2, south="chevron")]
            overrides.append({"predicate": {"exora:bearing": i/16}, "model": "exora:block/field/scanner_"+str(i)})
        transforms = display(view([-16, 12, 0], [-3.85, 5.9, 1], .39), view([0, 180, 0], [0, 3, 1], .51))
        transforms["gui"] = view([12, 18, 0], [0, 0, 0], .92)
        transforms["fixed"] = view([0, 180, 0], [0, 0, 0], .92)
        mesh("block/field/scanner_"+str(i), parts, transforms)
    data("models/item/geological_scanner", dict(parent="exora:block/field/scanner_0", overrides=overrides))
    for filled, name in enumerate(("sample_canister", "bauxite_sample")):
        glass = "core" if filled else "glass"
        mesh("block/field/"+name, [box("base", 4.4, 1, 4.4, 7.2, 2, 7.2),
             box("sage", 5, 3, 5, 6, 8.5, 6, north=glass, south=glass),
             box("brass", 4.7, 11.5, 4.7, 6.6, 1.5, 6.6), box("iron", 5, 13, 5, 6, 1, 6),
             box("red", 7, 14, 7, 2, 1.2, 2)],
             display(view([0, -25, 0], [-2.6, 4.3, 0], .4), view([0, 0, 0], [0, 3, 0], .45)))
        im = Image.new("RGBA", (32, 32))
        d = ImageDraw.Draw(im)
        plate(d, (7, 5, 24, 29))
        plate(d, (9, 2, 22, 8), (GUN, STEEL, EDGE))
        im.paste(Image.open(BytesIO(assets["textures/block/equipment/"+glass+".png"])), (8, 9))
        plate(d, (6, 5, 25, 9), (RUST, CU, GOLD))
        d.rectangle((14, 3, 17, 6), RED)
        png("item/"+name, im)
        data("models/item/"+name, perspective(dict(parent="exora:block/field/"+name), "exora:item/"+name))


def export():
    instruments()
    scanner()
    for name in ("armor_panel", "tool_head", "drive"):
        png("item/engineer_"+name, sprite(name, 0))
    for n in range(4):
        for layer in (1, 2):
            png("models/armor/engineer_layer_"+str(layer)+("_"+str(n) if n else ""), armor(layer == 2, n))
    for name in TOOLS + ARMOR:
        root = "engineer_"+name
        overrides = []
        poses = [tool(name, False), tool(name, True)] if name in TOOLS else [None]
        for working, pose in enumerate(poses):
            for n in range(int(working), 4):
                icon = root+("_"+str(n) if n else "")
                if not working:
                    png("item/"+icon, sprite(name, n))
                path = icon+("_strike" if working else "")
                if pose:
                    base = dict(parent=pose, textures=dict(meter="exora:block/equipment/meter_"+str(n)))
                    model = perspective(base, "exora:item/"+icon)
                else:
                    model = dict(parent="minecraft:item/generated", textures=dict(layer0="exora:item/"+icon))
                if not n:
                    main = model
                else:
                    predicate = {"exora:charge": n/3}
                    if working:
                        predicate["exora:stroke"] = 1
                    overrides.append(dict(predicate=predicate, model="exora:item/"+path))
                    data("models/item/"+path, model)
        data("models/item/"+root, dict(**main, overrides=overrides))
    return assets


def audio():
    def write(name, wave):
        study["export"](name, wave, DEST/"sounds/equipment")
    for name, events in {
        "brace": [(0, 1, 103, 27), (.018, .6, 171, 26), (.038, .23, 493, 32)],
        "sample": [(0, 1, 192, 24), (.067, .58, 677, 31), (.14, .67, 302, 37)],
        "service": [(0, .65, 473, 41), (.09, 1, 215, 27), (.137, .5, 814, 13)]
    }.items():
        study["strike"](name, events, write)
    for name, f, end, length in [("assist", 440, 94, .155), ("cutout", 276, 56, .34),
                                 ("sweep", 480, 970, .27), ("lock", 480, 970, .42)]:
        t = np.arange(round(study["RATE"]*length))/study["RATE"]
        phase = 2*pi*(f*t+(end-f)*t*t/(2*length))
        env = np.minimum(1, 480*t)*np.maximum(0, 1-t/length)**2
        click = np.random.default_rng(117).normal(size=t.size)*np.exp(-160*t)
        y = (.58*np.sin(phase)+.14*np.sin(phase*2)+.6*click)*env
        if name == "lock":
            x = np.maximum(0, t-.14)
            y += .52*np.sin(2*pi*1108*x)*np.exp(-18*x)
        write(name, y*np.minimum(1, (t[-1]-t)*110))


if __name__ == "__main__":
    for key, value in export().items():
        path = DEST/key
        if "--check" in sys.argv:
            read = path.read_bytes()
            assert value == (read.replace(b"\r\n", b"\n") if key.endswith(".json") else read), key
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(value)
    audio()
    print(len(assets), "equipment exports")
