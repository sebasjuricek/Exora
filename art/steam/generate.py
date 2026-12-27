"""Original Electrical plant, MIT. Front = north. All pivots in model sixteenths."""
import json
from math import pi
from pathlib import Path
import runpy
import sys

import numpy as np
from PIL import Image, ImageDraw

shop = runpy.run_path(str(Path(__file__).resolve().parents[1]/"utility/generate.py"))
box, png, model, assets, study, DEST, data, feet = (shop[key] for key in
    ("box", "png", "model", "assets", "study", "DEST", "data", "feet"))
SOUNDS = ("pump", "stroke", "vent", "crush")
PUMP, BOILER, ENGINE, VALVE, CRUSHER = "electric_pump", "steam_boiler", "steam_engine", "relief_valve", "ore_crusher"


def machine(name, fixed, moving, hot, dark, active="lit"):
    # The inventory carries the parked mechanism. In-world equipment always uses its live bearings.
    model(name, fixed+dark)
    suffix = "_open" if name == VALVE else "_active"
    model(name+suffix, fixed+hot)
    model(name+"_item", fixed+dark+moving)
    data("models/item/"+name, dict(parent="exora:block/"+name+"_item"))
    variants = {}
    for i, face in enumerate(("north", "east", "south", "west")):
        for running in (False, True):
            key = f"facing={face},{active}={str(running).lower()}"
            variants[key] = dict(model="exora:block/"+name+(suffix if running else ""), y=i*90)
    data("blockstates/"+name, dict(variants=variants))


def port(top, steam=False):
    tint = "porcelain" if steam else "waterline"
    if top:
        return [box("iron", 4.5, 13.6, 4.5, 7, .8, 7), box(tint, 5, 14.4, 5, 6, 1, 6),
                box("brass", 4.7, 15.4, 4.7, 6.6, .6, 6.6, up="cap")]
    return [box("iron", 4.5, 4.5, 13.6, 7, 7, .8), box(tint, 5, 5, 14.4, 6, 6, 1),
            box("brass", 4.7, 4.7, 15.4, 6.6, 6.6, .6, south="cap")]


def socket():
    return [box("ink", 4.5, 4.5, 13.6, 7, 7, 1.1), box("porcelain", 5, 5, 14.7, 6, 6, .9),
            box("copper", 5.5, 5.5, 15.6, 5, 5, .4, south="inlet")]


def piping():
    for pipe, trim, sleeve in (("steam_pipe", "porcelain", "copper"), ("water_pipe", "waterline", "steel")):
        joint = [box("iron", 4.9, 4.9, 4.9, 6.2, 6.2, 6.2, north="cap", south="cap", up="cap", down="cap",
                     west="cap", east="cap"), box(trim, 4.8, 6.1, 4.8, 6.4, 3.8, 6.4)]
        arm = [box(sleeve, 5.55, 5.55, 0, 4.9, 4.9, 5.1), box("base", 5, 5, .15, 6, 6, .72),
               box(trim, 5.3, 5.3, .87, 5.4, 5.4, 2.55), box("brass", 5.15, 5.15, 3.42, 5.7, 5.7, .52)]
        model(pipe, joint)
        model(pipe+"_arm", arm)
        opposite = [box(e["mat"], *e["start"][:2], 16-e["end"][2],
                        *(b-a for a, b in zip(e["start"], e["end"]))) for e in arm]
        model(pipe+"_item", joint+arm+opposite)


def valve():
    fixed = port(False, True)+[
        box("base", 3.8, 0, 3.8, 8.4, 1.5, 8.4), box("sage", 5, 1.5, 5, 6, 3, 6),
        box("brass", 4.5, 4.5, 4.5, 7, 6.7, 7), box("copper", 5.5, 5.5, 11.5, 5, 5, 2.1),
        box("iron", 4, 10.3, 4, 8, 1.2, 8, north="chevron"),
        box("ink", 6.8, 11.5, 6.8, 2.4, 2, 2.4), box("base", 5.7, 5.9, 3.3, 4.6, 4.2, 1.2),
        box("steel", 7.25, 7.25, 1.9, 1.5, 1.5, 1.4)]
    def setting(lift):
        lever = box("red", 6.95, 7, 1, 2.1, 5.8, 1) if lift else box("red", 3.2, 6.95, 1, 5.8, 2.1, 1)
        return [lever, box("brass", 7.35, 7.35, .6, 1.3, 1.3, .4),
                box("steel", 5.5, 11.5+lift, 5.5, 5, 1.6, 5), box("red", 5, 13.1+lift, 5, 6, .9, 6)]
    machine(VALVE, fixed, [], setting(1.8), setting(0), "open")


def boiler():
    # Rounded shoulders, riveted lagging, captive fire door, separate water glass and steam dial.
    fixed = feet(.6, 14.8)+port(True, True)+port(False)+[
        box("base", 1, 3, 1, 14, 3.5, 13.5, west="vents", east="vents"),
        box("sage", 1.2, 6.5, 2, 13.6, 6.1, 11.8, west="batten", east="batten"),
        box("iron", 2.2, 12.6, 2.7, 11.6, 1, 10.6),
        box("copper", 3, 13.6, 4.8, 1.4, 1.3, 6.4), box("brass", 3.1, 12.4, 3.3, 1.2, 2.5, 1.5),
        box("iron", 4.1, 2.9, .76, 7.8, 3.7, .65), box("ink", 4.55, 3.2, .42, 6.9, 3.1, .34),
        box("brass", 11.25, 3.8, .22, 1.45, 1.8, .75), box("steel", 3.5, 3.15, .43, .8, 3.3, .77),
        box("brass", 5.25, 7.1, 1.31, 5.5, 5.3, .69), box("ink", 5.6, 7.45, 1, 4.8, 4.6, .31),
        box("porcelain", 5.8, 7.65, .85, 4.4, 4.2, .15, north="scale"),
        box("ink", 2.05, 6.65, 1.4, 1.95, 5.8, .65), box("brass", 11.9, 8.1, 1.4, 2.15, 2.15, .62, north="mark"),
        box("steel", 12.45, 12.6, 3.7, 1.3, 2.4, 1.3), box("red", 11.55, 15, 2.8, 3.1, .64, 3.1)]
    for y in (6.48, 11.91):
        fixed += [box("copper", .86, y, 2.1, 14.28, .67, 11.83), box("brass", 1.88, y-.1, 1.05, 2.31, .9, 1.2)]
    for x in (6.3, 7.9, 9.5):
        fixed.append(box("iron", x, 3.4, .13, .28, 2.55, .22))
    needle = [box("red", 7.86, 8.75, .55, .28, 2.5, .28), box("brass", 7.62, 8.55, .31, .76, .76, .36)]
    model("boiler_hand", needle)
    machine(BOILER, fixed, needle, [box("embers", 5, 3.5, .34, 6, 2.45, .08)],
            [box("vents", 5, 3.5, .34, 6, 2.45, .08)])


def pump():
    fixed = feet(.65, 14.6)+port(True)+socket()+[
        box("sage", 1.2, 3, 3.3, 13.6, 9.9, 10.55, west="vents", east="batten"),
        box("iron", 2, 12.9, 3.9, 12, .7, 9.5), box("base", 1.55, 3.9, 2.8, 8.9, 8.9, .5),
        box("ink", 1.9, 4.25, 2.55, 8.2, 8.2, .25), box("brass", 2, 7.85, .35, 8, 1, .55),
        box("ink", 11.7, 4.85, 1.4, 2.4, 7.3, 1.9),
        box("copper", 11.4, 4.15, 1.15, 3, .85, 2.25), box("brass", 11.4, 11.65, 1.15, 3, .85, 2.25),
        box("waterline", 5.4, 0, 5.4, 5.2, 1, 5.2)]
    for x in (1.55, 9.74):
        fixed.append(box("steel", x, 4, .8, .71, 8.7, 2.05))
    rotor = [box("brass", 5, 7.35, .93, 2, 2, 1.57), box("copper", 2.42, 7.88, 1.25, 7.16, .94, 1.13),
             box("copper", 5.53, 4.77, 1.25, .94, 7.16, 1.13)]
    for x, y in ((6.47, 10.95), (8.65, 6.68), (4.8, 4.77), (2.42, 8.82)):
        rotor.append(box("porcelain", x, y, 1.23, .77, .96, 1.16))
    model(PUMP+"_moving", rotor)
    model("plant_glass", [box("waterline", 0, 0, 0, 1, 1, .24)])
    def lamp(on):
        return [box("live" if on else "park", 11.9, 1, .48, 1.8, 1.2, .33)]
    machine(PUMP, fixed, rotor, lamp(True), lamp(False))


def engine():
    fixed = feet(.55, 9.38)+port(True, True)+[
        box("base", 1, .42, 9.93, 14, 1, 5.74, south="vents"),
        box("porcelain", 1.2, 0, 12, 2.5, .42, 3), box("porcelain", 12.3, 0, 12, 2.5, .42, 3),
        box("sage", 4.7, 3, 5.8, 6.6, 5.55, 4.1, west="vents", east="vents"),
        box("brass", 5.65, 4.65, 5.42, 4.7, 4.7, .4), box("steel", 6, 5, 9.9, 4, 4, .41),
        box("copper", 6.3, 10.8, 6.3, 3.4, 2.8, 3.4), box("iron", 5.6, 13.4, 6, 4.8, .4, 6.9),
        box("sage", 5.5, 12.85, 11.4, 5, 2.75, 4.35, east="batten", west="batten"),
        box("brass", 5.15, 12.58, 11.2, 5.7, .7, 4.7), box("iron", 5.2, 15.55, 11.35, 5.6, .45, 4.4),
        box("iron", 6.5, 5.5, .15, 3, 3, 1.42), box("brass", 6.8, 5.8, 0, 2.4, 2.4, .4),
        box("sage", 5, 3, 1.7, 6, 2.34, 3.65, east="mark", west="mark")]
    for x in (2.2, 12.5):
        fixed += [box("sage", x, 3, 7.22, 1.3, 9.9, 1.57),
                  box("iron", x-.04, 12.9, 6.8, 1.38, .7, 2.41)]
    fixed += [box("sage", 2.75, 11.4, 6.95, 10.5, 2, 2.1), box("brass", 2, 5, 7, 1.7, 2, 2, west="mark")]
    # Behind the bearing, the wheel clears the lower bed and carries the eccentric.
    wheel = [box("steel", 7.25, 6.25, .42, 1.5, 1.5, 12), box("brass", 6.56, 5.56, 1.7, 2.88, 2.88, 3.63),
             box("copper", 6.4, 6.54, 1.88, 3.2, .92, 3.2), box("copper", 7.54, 5.4, 1.88, .92, 3.2, 3.2),
             box("copper", 3.84, 6.51, 10.79, 8.32, .98, 1.15), box("copper", 7.51, 2.84, 10.75, .98, 8.32, 1.23),
             box("brass", 6.7, 9.73, 10.54, 2.6, 1, 1.69),
             box("iron", 6.98, 4.52, 11.95, 2.04, 4.55, 1.21), box("copper", 7.43, 7.93, 13.16, 1.14, 1.14, 1.95)]
    for x, y, w, h in ((6, 2.3, 4, 1), (6, 10.7, 4, 1), (3.3, 5, 1, 4), (11.7, 5, 1, 4)):
        wheel.append(box("iron", x, y, 10.39, w, h, 2.02))
    for x in (4.17, 9.9):
        for y in (3.17, 8.9):
            wheel.append(box("steel", x, y, 10.45, 1.93, 1.93, 1.9))
    rod = [box("bright", 7.62, 8.5, 13.6, .76, 4, .83),
           box("brass", 7.14, 7.64, 13.33, 1.72, 1.72, 1.54, south="cap")]
    head = [box("steel", 7.37, 12.5, 13.48, 1.26, 3.25, 1.26),
            box("copper", 6.93, 11.9, 13.22, 2.14, 1.2, 1.84, south="cap")]
    model(ENGINE+"_moving", wheel)
    model("engine_rod", rod)
    model("engine_crosshead", head)
    def lamp(on):
        return [box("live" if on else "park", 11.7, 1.42, 13.9, 1.5, .28, 1.2)]
    machine(ENGINE, fixed, wheel+rod+head, lamp(True), lamp(False))


def crusher():
    fixed = feet(.5, 15)+socket()+[
        box("sage", 1, 3, 7.6, 14, 10.3, 6.35, west="batten", east="vents"),
        box("iron", 2.35, 3, 1.26, 11.3, 1.15, 6.34, north="chevron"),
        box("steel", 3, 4.15, 1.55, 10, .52, 5.9), box("ink", 3, 5, 7.45, 10, 7, .15),
        box("brass", 5, 1.15, .2, 6, 1.1, .39, north="vents"), box("ink", 5, 13.3, 6, 6, .33, 6)]
    for x in (1.1, 12.98):
        fixed += [box("base", x, 3, 1.34, 1.92, 9.98, 6.3), box("bright", x+.5, 3.9, 1.05, .88, 8.17, .31),
                  box("brass", x, 7.1, .85, 1.92, 1.24, .7), box("sage", x-.1, 11.4, 1, 2.12, 2.18, 6.9)]
    fixed += [box("iron", 1, 11.72, 1.6, 14, 1.65, 4.8, north="chevron"),
              box("steel", 5, 10.55, 2, 6, 1.17, 4), box("copper", 6, 10.24, 2.5, 4, .31, 3)]
    for x in (2.5, 12.3):
        fixed.append(box("sage", x, 13.3, 4, 1.2, 2.7, 9.5))
    for z in (4, 12.3):
        fixed.append(box("sage", 3.7, 13.37, z, 8.6, 2.63, 1.2, north="batten"))
    jaw = [box("bright", 6.5, 9.75, 2.84, 3, 3.65, 2.42), box("iron", 3.28, 8.36, 1.55, 9.44, 1.66, 5.74,
                                                                   north="chevron")]
    for i in range(5):
        fixed.append(box("steel", 3.3+1.95*i, 4.67, 1.8, 1.4, .67, 5.4))
        jaw.append(box("steel", 3.43+1.95*i, 7.53, 1.7, 1.37, .83, 5.5))
    model(CRUSHER+"_moving", jaw)
    def lamp(on):
        return [box("live" if on else "park", 12.85, 11.78, .72, 1.86, 1.5, .35)]
    machine(CRUSHER, fixed, jaw, lamp(True), lamp(False))


def stock():
    for name, colors in (("crushed_copper", "713626 ba582d f5924b ffc279 76ae90"),
                         ("crushed_iron", "644339 aa7660 d9aca0 f6dcc1 b8c6bd"),
                         ("tailings", "353338 5a514f 847264 b8a390 8c9692")):
        dark, shadow, face, light, fleck = ["#"+s for s in colors.split()]
        im = Image.new("RGBA", (32, 32))
        d = ImageDraw.Draw(im)
        rng = np.random.default_rng(93)
        if name == "tailings":
            d.polygon([(1, 24), (11, 14), (16, 10), (30, 23), (30, 26), (20, 29), (7, 28), (1, 26)], shadow, "#241f24")
            for _ in range(160):
                y = int(rng.integers(12, 28))
                x = int(rng.integers(max(3, 26-y), min(29, y+6)))
                d.line((x, y, x+1, y), rng.choice([face, shadow, light if y < 17 else dark, fleck]))
        else:
            for x, y, size in ((10, 10, 7), (21, 14, 6), (4, 19, 4), (12, 21, 6), (23, 24, 4), (28, 7, 2)):
                r = size
                d.polygon([(x-r, y), (x-2, y-r), (x+r-2, y-r+1), (x+r, y+1), (x+2, y+r),
                           (x-r+1, y+r-1)], dark, "#26242b")
                d.polygon([(x-r+1, y), (x-1, y-r+1), (x+r-2, y-r+2), (x+1, y+1), (x-r+2, y+2)], face)
                d.line((x-r+2, y, x-1, y-r+1, x+1, y-r+1), light)
                d.polygon([(x+2, y+1), (x+r-2, y-r+3), (x+r-1, y+1), (x+2, y+r-2)], shadow)
                d.rectangle((x-2, y+2, x, y+3), fleck)
        png("item/"+name, im)


def audio():
    def write(name, signal):
        study["export"](name, signal, DEST/"sounds/steam")
    rate = study["RATE"]
    rng = np.random.default_rng(451)
    t = np.arange(round(rate*.5))/rate
    noise = rng.normal(size=t.size)
    rush = np.convolve(noise, np.ones(16)/16, mode="same")
    fade = np.minimum(1, t*60)*np.minimum(1, (t[-1]-t)*16)
    write("vent", fade*(.34*noise + .9*rush + .06*np.sin(2*pi*(880*t-295*t*t)))*np.exp(-5*t))
    write("pump", fade*(rush*.5 + .31*np.sin(2*pi*(102*t+297*t*t)))*np.exp(-9*t))
    beat = np.mod(t, .2)
    write("stroke", fade*(rush*.77*np.exp(-19*beat) + .41*np.sin(2*pi*98*beat)*np.exp(-29*beat)
                          + .08*np.sin(2*pi*495*beat)*np.exp(-40*beat)))
    study["strike"]("crush", [(0, 1., 93, 20), (.022, .82, 168, 19), (.04, .63, 225, 33)]
                    + [(i*.018, .95/(i-1), 388+i*65, 66) for i in range(3, 13)], write)


def export():
    blue = study["tile"](4, "399db9")
    d = ImageDraw.Draw(blue)
    d.line((1, 3, 30, 3), "#adf8f2", 2)
    d.line((1, 28, 30, 28), "#1c5378", 3)
    png("block/electrical/waterline", blue)
    piping()
    valve()
    boiler()
    pump()
    engine()
    crusher()
    stock()
    for path, content in assets.items():
        if not path.startswith("models/block/"):
            continue
        for texture in json.loads(content)["textures"].values():
            ref = "textures/"+texture.removeprefix("exora:")+".png"
            assert ref in assets or (DEST/ref).is_file(), ref
    return assets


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
    print(len(assets), "steam exports")
