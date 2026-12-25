"""Electrical A. Original models in sixteenths, +Y up, -Z service face."""
from io import BytesIO
import json
from math import hypot, pi
from pathlib import Path
import runpy
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
DEST = ROOT / "src/main/resources/assets/exora"
shop = runpy.run_path(str(ROOT / "art/workshop/generate.py"))
study = shop["study"]
box = shop["box"]
assets = {}
SOUNDS = ("wind", "stamp", "motor")


def png(path, im):
    out = BytesIO()
    im.save(out, "PNG")
    assets["textures/" + path + ".png"] = out.getvalue()


def finishes():
    for name, tile, color in (("sage", 7, "699583"), ("coil", 4, "cb6f39"), ("dial", 11, "fff0cb"),
                              ("jacket", 1, "304247"), ("live", 14, "8cffbf"), ("park", 1, "392e27")):
        im = study["tile"](tile, color)
        d = ImageDraw.Draw(im)
        if name == "coil":
            for x in range(2, 31, 4):
                d.line((x, 1, x, 30), "#703520")
                d.line((x+1, 3, x+1, 26), "#ffb466")
        if name == "jacket":
            for x in range(-24, 32, 8):
                d.line((x, 1, x+25, 30), "#1a292f", 2)
                d.line((x+2, 1, x+27, 30), "#486062")
        if name in ("live", "park"):
            d.rectangle((1, 1, 30, 30), outline=shop["INK"], width=3)
            if name == "live":
                d.rectangle((13, 6, 18, 25), "#163536")
            else:
                d.rectangle((6, 13, 25, 18), "#f4daae")
        png("block/electrical/"+name, im)

    # Cast ceramic junction cap with a recessed fastener and square washer.
    cap = study["tile"](6, "dfd6ba")
    d = ImageDraw.Draw(cap)
    for n, fill in ((3, "#b4a78d"), (4, "#f7edce"), (8, "#333c40"), (10, "#ba7743"), (12, "#f7cb7b")):
        d.rectangle((n, n, 31-n, 31-n), fill)
    d.line((13, 18, 18, 13), "#332e24", 2)
    png("block/electrical/cap", cap)
    for key in ("inlet", "outlet"):
        im = study["tile"](1, "243639")
        d = ImageDraw.Draw(im)
        d.rectangle((13, 5, 18, 23), "#ffcf84")
        d.polygon([(6, 16), (25, 16), (16, 27)], "#ffcf84")
        png("block/electrical/"+key, im if key == "inlet" else im.transpose(Image.Transpose.FLIP_TOP_BOTTOM))

    # Stripped ends, a wrapped U-bend and two binding ferrules at inventory scale.
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)
    for width, color in ((9, shop["INK"]), (7, "#304247"), (3, "#577978")):
        d.line((6, 10, 6, 22, 11, 27, 21, 27, 26, 22, 26, 10), color, width, joint="curve")
    for x in (6, 26):
        d.rectangle((x-2, 1, x+2, 10), shop["CU"][2], shop["INK"])
        d.line((x-1, 2, x-1, 8), shop["CU"][4])
        d.rectangle((x-4, 8, x+4, 13), shop["BONE"][3], shop["INK"])
        d.line((x-3, 12, x+3, 12), shop["BONE"][1])
        for y in (15, 19):
            d.line((x-3, y, x+3, y+2), "#1b3037", 2)
    d.rectangle((13, 23, 18, 31), shop["CU"][2], shop["INK"])
    d.line((14, 24, 14, 30), shop["CU"][4])
    png("item/insulated_cable", im)


def model(name, parts, manufacturing=()):
    materials = {"particle": "exora:block/electrical/sage"}
    elements = []
    for part in parts:
        lo, hi = part["start"], part["end"]
        assert all(0 <= n <= 16 for n in lo+hi)
        faces = {}
        for face in ("up", "down", "west", "east", "north", "south"):
            key = part["sides"].get(face, part["mat"])
            if key is None:
                continue
            family = "workshop" if key in shop["tiles"] and key != "dial" else "electrical"
            if key in manufacturing:
                family = "manufacturing"
            materials[key] = f"exora:block/{family}/{key}"
            faces[face] = {"texture": "#"+key, "uv": [0, 0, 16, 16]}
            if face == "down" and lo[1] == 0:
                faces[face]["cullface"] = face
        elements.append({"from": lo, "to": hi, "faces": faces})
    obj = dict(parent="minecraft:block/block", textures=materials, elements=elements)
    assets["models/block/"+name+".json"] = (json.dumps(obj, separators=(",", ":"))+"\n").encode()


def bed():
    parts = [box("base", .5, .9, .7, 15, 1.9, 14.6, west="vents", east="vents"),
             box("iron", .4, 2.8, .6, 15.2, .45, 14.8),
             box("ink", 4, 4, 13.8, 8, 8, 1.2),
             box("porcelain", 4.6, 4.6, 15, 6.8, 6.8, .7),
             box("copper", 5.5, 5.5, 15.7, 5, 5, .25),
             box("ink", 6.4, 6.4, 15.92, 3.2, 3.2, .08)]
    for x in (1, 12):
        for z in (1, 12):
            parts.extend([box("ink", x, 0, z, 3, .35, 3),
                          box("porcelain", x+.15, .35, z+.15, 2.7, .55, 2.7)])
        parts.append(box("bright", x+1, 1.5, .58, .75, .75, .18))
    return parts


def dynamo():
    # A high crank bearing drives the lower armature behind the front bezel.
    body = bed() + [
        box("sage", 1, 3.25, 3, 14, 11.75, 11.3, south="vents"),
        box("ink", 2, 3.4, 2.52, 12, 7.55, .48),
        box("sage", .65, 10.85, 1.1, 14.7, 4.55, 13.4, south="vents"),
        box("iron", 1.3, 15.4, 1.6, 13.4, .48, 12.4, up="vents"),
        box("base", 5.7, 10.9, .78, 4.6, 4.3, .6),
        box("copper", 6.05, 11.05, .3, 3.9, 3.9, .58),
        box("brass", 6.55, 11.55, .1, 2.9, 2.9, .28),
        box("ink", 7, 12, .04, 2, 2, .12),
        box("bright", 7.75, 12.25, 0, .5, 1.5, .07),
        box("mark", 1.8, 11.72, .89, 2.8, 2.7, .3),
        box("base", 10.7, 11.32, .75, 4, 3.5, .5),
        box("brass", 10.93, 11.55, .52, 3.54, 3, .3, north="dial"),
        box("outlet", 6.85, 12.4, 14.5, 2.3, 2.3, .25),
        box("brass", 4, 1.48, .52, 8, .6, .2),
    ]
    for x in (1, 12.4):
        body.extend([box("coil", x, 3.55, 1.55, 2.6, 7, 2.4),
                     box("base", x-.2, 3.35, 1.3, 3, .82, 2.3),
                     box("base", x-.2, 9.9, 1.3, 3, .95, 2.3)])
    for x in (.55, 14.65):
        body.extend([box("coil", x, 4, 4, .8, 6.4, 8.7),
                     box("iron", x-.12, 3.34, 3.4, 1.04, 7.45, .72),
                     box("iron", x-.12, 3.34, 12.45, 1.04, 7.45, .72)])
        for y in (4.3, 6.95, 9.6):
            body.append(box("base", x-.16, y, 4, 1.12, .45, 8.5))
    wheel = [box("steel", 7.5, 4.25, 1.28, 1, 5.5, .72),
             box("steel", 5.25, 6.5, 1.26, 5.5, 1, .75),
             box("brass", 6.9, 5.9, .54, 2.2, 2.2, 1.7),
             box("base", 7.4, 6.4, .25, 1.2, 1.2, .35)]
    for sign in (-1, 1):
        wheel.extend([box("copper", 6.5, 6.55+2.77*sign, .9, 3, .9, 1.3),
                      box("copper", 7.55+2.77*sign, 5.5, .9, .9, 3, 1.3)])
        for side in (-1, 1):
            wheel.append(box("iron", 7.4+1.97*sign, 6.4+1.97*side, 1, 1.2, 1.2, 1.12))
    wheel.append(box("porcelain", 7.48, 9.4, .8, 1.04, .7, .2))
    for part in wheel:
        for x in (part["start"][0], part["end"][0]):
            for y in (part["start"][1], part["end"][1]):
                assert hypot(x-8, y-7) < 3.7
    pointer = [box("red", 12.59, 12.24, .36, .22, 1.54, .15),
               box("ink", 12.46, 12, .3, .48, .48, .2)]
    model("dynamo", body)
    model("dynamo_rotor", wheel)
    model("dynamo_needle", pointer)
    model("dynamo_item", body + wheel + pointer)


def press():
    body = bed() + [
        box("sage", 1, 3.25, 11.8, 14, 8, 2.4),
        box("ink", 3.75, 3.25, 3.5, 8.5, .53, 8.2),
        box("steel", 4.22, 3.78, 3.9, 7.56, .72, 7.6),
        box("chevron", 4.3, 1.15, .56, 7.4, 1.4, .2),
        box("iron", .85, 10.7, 1.4, 14.3, .65, 13),
        box("sage", .68, 11.35, 1.1, 14.64, 3.75, 13.6, west="vents", east="vents", south="vents"),
        box("sage", 1.25, 15.1, 1.8, 13.5, .52, 12.2),
        box("base", 4.5, 15.62, 5, 7, .38, 6, up="vents"),
        box("inlet", 6.85, 12.35, 14.7, 2.3, 2.3, .25),
        box("mark", 1.62, 11.95, .92, 2.6, 2.6, .35),
        box("ink", 5.35, 12, .88, 5.3, 2.45, .4, north="coil"),
        box("brass", 11.58, 11.88, .78, 2.7, 2.7, .48)]
    for x in (2.46, 13.54):
        body.extend([box("sage", x-1.37, 3.25, 8.5, 2.74, 7.45, 4),
                     box("base", x-1.46, 3.25, 2, 2.92, 1.52, 6.6),
                     box("bright", x-.74, 4.68, 3, 1.48, 6.1, 1.48),
                     box("brass", x-1, 4.77, 2.74, 2, .85, 2),
                     box("brass", x-1, 9.86, 2.74, 2, .84, 2),
                     box("coil", x-.97, 5.33, 9, 1.94, 3.3, 3.6)])
    ram = [box("bright", 6.5, 9.35, 6.4, 3, 5.65, 3.2),
           box("base", 4.32, 8.72, 4.27, 7.36, 1.5, 7),
           box("chevron", 4.8, 8.9, 4.12, 6.4, 1.1, .26),
           box("steel", 4.7, 8.1, 4.62, 6.6, .62, 6.45)]
    assert 4.88 < 8.1 - 3.2 < 4.92 and 15 - 3.2 > 10.7
    for lit in (False, True):
        frame = body + [box("live" if lit else "park", 11.83, 12.13, .58, 2.2, 2.2, .3)]
        model("electric_press_lit" if lit else "electric_press", frame)
        if not lit:
            model("electric_press_item", frame + ram)
    model("electric_press_ram", ram)


def cable():
    hub = [box("cap", 5, 5, 5, 6, 6, 6)]
    arm = [box("jacket", 6, 6, 0, 4, 4, 4.25, south=None),
           box("brass", 5.75, 5.75, 3.48, 4.5, 4.5, .6),
           box("base", 5.5, 5.5, 4.08, 5, 5, .92, south=None)]
    model("local_cable_hub", hub)
    model("local_cable_arm", arm)
    model("local_cable_item", hub + arm + [box("jacket", 6, 6, 11, 4, 4, 5),
                                          box("brass", 5.75, 5.75, 11, 4.5, 4.5, .8)])


def export():
    finishes()
    dynamo()
    press()
    cable()
    return assets


def audio():
    target = DEST/"sounds/electrical"

    def write(name, wave):
        study["export"](name, wave, target)

    study["strike"]("stamp", [(0, .8, 93, 19), (.01, .5, 262, 38), (.045, .28, 514, 17),
                              (.136, .22, 203, 28)], write)
    rate = study["RATE"]
    t = np.arange(rate)/rate
    write("motor", sum(amp*np.sin(2*pi*hz*t) for hz, amp in ((100, .65), (200, .26), (301, .1),
                                                             (408, .07), (634, .03))))
    t = np.arange(round(.39*rate))/rate
    phase = 2*pi*(310*t-230*t*t)
    y = np.sin(phase)*.3 + np.sin(phase*2)*.07
    for start in (0, .048, .114, .21):
        x = np.maximum(0, t-start)
        y += np.sin(2*pi*767*x)*np.exp(-110*x)
    write("wind", y*np.exp(-5*t)*np.minimum(1, (t[-1]-t)*60))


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
    print(len(assets), "Electrical exports")
