"""Electrical manufacturing. Dimensions in sixteenths, north is the service face."""
from math import cos, pi, sin
from pathlib import Path
import runpy
import sys

import numpy as np
from PIL import Image, ImageDraw

base = runpy.run_path(str(Path(__file__).resolve().parents[1]/"electrical/generate.py"))
shop, study, DEST = base["shop"], base["study"], base["DEST"]
png, box, bed, assets = base["png"], base["box"], base["bed"], base["assets"]
SOUNDS = ("ignite", "sift", "draw", "quench", "seat", "drive")
FINISHES = ("scale", "braid", "embers", "kiln", "batten", "phenolic")


def model(name, parts):
    base["model"](name, parts, FINISHES)


def finishes():
    for name, color in zip(FINISHES, ("fff1cc", "3a5555", "6c3024", "662418", "356359", "264442")):
        im = study["tile"](1, color)
        d = ImageDraw.Draw(im)
        if name == "scale":
            d.rectangle((1, 1, 30, 30), "#f4e6c1")
            for n in range(-4, 5):
                theta = n * pi / 11.25
                def mark(r):
                    return round(15.5+r*sin(theta)), round(23-r*1.35*cos(theta))
                d.line((mark(11 if n % 2 else 10), mark(14)), "#b34b32" if n >= 3 else "#26353b", 1)
            d.rectangle((13, 26, 18, 27), "#956735")
        if name == "braid":
            for x in range(-32, 32, 8):
                d.line((x, 0, x+32, 32), "#152329", 3)
                d.line((x, 32, x+32, 0), "#849693", 2)
                d.line((x, 31, x+32, -1), "#233238")
        if name == "embers":
            rng = np.random.default_rng(66)
            for y in range(2, 30, 5):
                for x in range(2, 30, 5):
                    d.rectangle((x, y, x+3, y+3), rng.choice(["#ffc045", "#ed5425", "#ffef88", "#8a3124"]))
        if name == "kiln":
            for y in (4, 13, 22):
                d.rectangle((1, y, 30, y+5), "#fa6625")
                d.rectangle((3, y+1, 28, y+3), "#ffec97")
        if name == "batten":
            for y in (5, 13, 21):
                d.rectangle((3, y, 28, y+4), "#1e3537")
                d.line((3, y, 28, y), "#85b9a2")
        if name == "phenolic":
            for x in range(4, 30, 4):
                for y in range(4, 30, 4):
                    d.point((x, y), "#a0cfa9")
            d.rectangle((6, 6, 26, 26), outline="#e0c590")
        png("block/manufacturing/"+name, im)


def machine(name, fixed, moving=()):
    for live in (False, True):
        parts = fixed(live)
        model(name+("_lit" if live else ""), parts)
        if not live:
            model(name+"_item", parts + list(moving))
    if moving:
        model(name+"_moving", moving)


def lamp(live, x, y, z):
    return box("live" if live else "park", x, y, z, 1.5, 1.5, .26)


def generator(live):
    p = bed()+[
        box("sage", 1, 3.25, 3, 14, 10, 10.8, west="batten", east="batten"),
        box("iron", .8, 13.25, 2.8, 14.4, .65, 11.4, up="vents"),
        box("base", 1.4, 3.25, 1.1, 6.1, 9.4, 2, north="vents"),
        box("ink", 7.6, 5.5, 1.2, 6.9, 7, 2),
        box("brass", 7.95, 5.9, .95, 6.1, 6.2, .3),
        box("embers" if live else "ink", 8.3, 6.3, .8, 5.4, 5.4, .2),
        box("steel", 7.9, 3.3, .6, 6.2, 1.8, 2.5),
        box("bright", 9.3, 4, .3, 3.4, .55, .35),
        box("ink", 10, 13.9, 9.4, 5, 1.15, 5),
        box("copper", 10.3, 15.05, 9.7, 4.4, .95, 4.4, up="vents"),
        box("base", 2, 13.9, 5, 4, .4, 6, up="outlet"),
        lamp(live, 5.85, 11.15, .8)]
    for x in (9, 10.65, 12.3):
        p.append(box("base", x, 6.2, .49, .6, 5.6, .36))
    for y in (6.2, 11):
        p.append(box("steel", 13.55, y, .35, 1.2, 1, 1.1))
    p[5]["sides"]["south"] = "outlet"
    return p


def meter(live):
    p = bed()[:2]+bed()[6:] + [
        box("sage", 1.5, 3.25, 4, 13, 10.45, 8, south="batten"),
        box("base", 1.9, 3.65, 3.55, 12.2, 9.6, .6),
        box("brass", 2.25, 4, 3.34, 11.5, 8.9, .25),
        box("porcelain", 2.55, 4.3, 3.2, 10.9, 8.3, .18, north="scale"),
        box("ink", 7.32, 5.72, 2.7, 1.36, 1.36, .55),
        box("brass", 7.6, 6, 2.55, .8, .8, .25),
        lamp(live, 2.6, 4.3, 2.91)]
    for x, lug in ((.4, 0), (14.45, 15.55)):
        p.extend([box("porcelain", x, 4.5, 4.5, 1.15, 7, 7),
                  box("copper", lug, 5, 5, .45, 6, 6)])
    return p


def mill(live):
    p = bed()+[
        box("sage", 1, 3.25, 10, 14, 9, 3.8, up="batten", north="vents"),
        box("steel", 1.5, 3.25, 2, 13, 1.45, 8),
        box("ink", 4, 4.7, 1.6, 8, .95, 2),
        box("chevron", 4.25, 4.9, 1.42, 7.5, .6, .2),
        box("bright", 2, 8.45, 5.45, 12, 1.1, 1.1),
        box("iron", 4.3, 5.75, 2.1, 7.4, .8, .8),
        lamp(live, 12.65, 10.55, 1.69)]
    for x in (1, 12):
        p.extend([box("sage", x, 4.7, 2, 3, 7.6, 8, west="batten", east="batten"),
                  box("base", x-.15, 12.3, 1.85, 3.3, .7, 8.3),
                  box("cap", x+.48, 7.8, 1.8, 2, 2, .22)])
    for x in (4, 10.95):
        p.append(box("brass", x, 8, 5, 1.05, 2, 2))
    p[5]["sides"]["south"] = "inlet"
    return p


def furnace(live):
    p = bed()+[
        box("sage", .7, 3.25, 2.2, 14.6, 11.5, 11.6, west="batten", east="batten"),
        box("base", .55, 14.75, 2, 14.9, .85, 12.2, up="vents"),
        box("porcelain", 1.15, 4.15, 1.45, 11.4, 9.8, 1.1),
        box("base", 1.65, 4.65, 1, 10.4, 8.8, .5),
        box("copper", 2.25, 5.25, .86, 9.2, 7.6, .2),
        box("ink", 2.6, 5.6, .66, 8.5, 6.9, .25),
        box("kiln" if live else "vents", 3.4, 6.5, .5, 6.9, 5, .2),
        box("ink", 12.7, 4.6, 1.65, 2.25, 9.15, .6),
        box("bright", 10.72, 7, .1, .75, 4, .6),
        lamp(live, 13.08, 11.6, 1.37)]
    for y in (5.2, 11.4):
        p.append(box("steel", .7, y, .4, 2, 1.4, 1.3))
    for y in (6, 7.2, 8.4):
        p.append(box("kiln" if live else "steel", 13.15, y, 1.35, 1.4, .6, .35))
    p[5]["sides"]["south"] = "inlet"
    return p


def bench(live):
    p = bed()+[
        box("sage", 1, 3.25, 1.5, 14, 5.4, 12.3, west="batten", east="batten"),
        box("iron", .4, 8.65, .5, 15.2, .65, 14.35),
        box("porcelain", 3, 9.3, 1.2, 10, .48, 9, up="phenolic"),
        box("base", 1.3, 9.3, 10.5, 13.4, 5.4, 3.3, south="vents"),
        box("sage", 1.15, 14.7, 10.35, 13.7, .7, 3.6),
        box("iron", 6.9, 14.2, 4.4, 2.2, 1.15, 6.2),
        box("brass", 7.55, 13.14, 5.25, .9, 1.16, .9),
        box("steel", 2, 3.85, 1.1, 8.8, 4.2, .45),
        box("bright", 4, 6.12, .8, 4.8, .63, .34),
        box("ink", 11.35, 4.25, 1.2, 2.8, 3.5, .4, north="inlet"),
        lamp(live, 2, 12.4, 10.17)]
    for x in (1.1, 13.1):
        p.append(box("brass", x, 9.3, 3, 1.8, .55, 5))
    for x in (9.5, 11, 12.5):
        p.extend([box("porcelain", x, 10.6, 9.85, .85, 3.4, .72),
                  box("copper", x, 10.2, 9.85, .85, .5, .72)])
    p[5]["sides"]["south"] = "inlet"
    return p


def hardware():
    fan = [box("copper", 3.45, 7.05, .18, 1.9, 1.9, .95),
           box("bright", 4, 7.6, .06, .8, .8, .2)]
    for x, y, w, h in [(3.5, 8.8, 1.45, 2.05), (3.85, 5.15, 1.45, 2.05),
                       (1.55, 7.1, 2.05, 1.45), (5.2, 7.45, 2.05, 1.45)]:
        fan.append(box("steel", x, y, .39, w, h, .55))
    machine("coal_generator", generator, fan)
    machine("power_meter", meter, [box("red", 7.79, 6.4, 2.92, .42, 4.83, .2)])
    reel = [box("coil", 5.3, 7.05, 4.05, 5.4, 3.9, 3.9)]
    for x in (5, 10.51):
        reel.extend([box("steel", x, 6.7, 3.7, .49, 4.6, 4.6),
                     box("brass", x, 10.65, 3.6, .49, .65, .1)])
    machine("wire_mill", mill, reel)
    machine("electric_furnace", furnace)
    machine("electronics_workbench", bench, [
        box("bright", 7.72, 13.86, 5.42, .56, 1.49, .56),
        box("steel", 7, 12.9, 4.7, 2, 1.05, 2), box("copper", 7.58, 12.37, 5.28, .84, .56, .84)])
    hub = [box("cap", 4, 4, 4, 8, 8, 8)]
    arm = [box("braid", 5, 5, 0, 6, 6, 4, south=None),
           box("copper", 4.75, 4.75, 1.94, 6.5, 6.5, .55),
           box("steel", 4.5, 4.5, 2.55, 7, 7, 1.45, south=None)]
    model("reinforced_cable_hub", hub)
    model("reinforced_cable_arm", arm)
    model("reinforced_cable_item", hub+arm+[box("braid", 5, 5, 12, 6, 6, 4),
                                             box("copper", 4.7, 4.7, 12.7, 6.6, 6.6, .75)])


def sprites():
    ink, steel, copper, green, bone = (shop[key] for key in ("INK", "IRON", "CU", "TEAL", "BONE"))

    def card(name, draw):
        im = Image.new("RGBA", (32, 32))
        draw(ImageDraw.Draw(im))
        png("item/"+name, im)

    def panel(d, bounds, mat):
        x, y, u, v = bounds
        d.rectangle(bounds, mat[2], ink)
        d.line((x+1, v-1, x+1, y+1, u-1, y+1), mat[4])
        d.line((x+2, v-1, u-1, v-1, u-1, y+2), mat[0])

    def case(d):
        d.polygon([(2, 9), (10, 3), (29, 3), (29, 22), (22, 29), (2, 29)], steel[1], ink)
        d.polygon([(4, 9), (11, 4), (27, 4), (21, 9)], steel[3])
        panel(d, (2, 9, 22, 29), steel)
        d.rectangle((6, 13, 18, 25), ink, steel[0])
        d.rectangle((9, 14, 18, 22), steel[1], steel[2])
        for y in (12, 16, 20):
            d.line((24, y, 27, y-3), ink, 2)
        for x in (4, 20):
            for y in (11, 27):
                d.point((x, y), copper[0])

    def strip(d):
        for x, y in [(4, 21), (14, 24)]:
            d.polygon([(x-3, y), (x+8, y-19), (x+16, y-19), (x+16, y-16),
                       (x+5, y+5), (x-3, y+5)], copper[1], ink)
            d.polygon([(x-2, y+1), (x+9, y-18), (x+15, y-18), (x+4, y+1)], copper[3])
            d.line((x-1, y, x+9, y-17), copper[4])
            for k in (0, 4, 8):
                d.rectangle((x+1+k, y-2-2*k, x+3+k, y-1-2*k), copper[0])

    def contact(d):
        for x, y in [(2, 8), (11, 17)]:
            panel(d, (x, y, x+7, y+10), bone)
            panel(d, (x+3, y+2, x+17, y+7), copper)
            panel(d, (x+11, y-2, x+18, y+4), steel)
            d.line((x+13, y+2, x+16, y), ink)

    def circuit(d):
        panel(d, (3, 3, 28, 26), green)
        for x in range(7, 27, 4):
            d.rectangle((x, 24, x+2, 29), copper[3], ink)
            d.line((x+1, 24, x+1, 20, 16, 14), copper[4])
        for y in (8, 12, 16):
            d.line((6, y, 24, y), copper[4])
            d.rectangle((23, y-1, 25, y+1), steel[4])
        panel(d, (9, 7, 20, 18), steel)
        d.rectangle((11, 9, 18, 16), ink)
        d.rectangle((12, 10, 14, 12), "#ef5733")
        d.point((12, 10), "#ffb659")

    def winding(d, x, y, n):
        for k in range(n):
            u = x+k*3
            d.rounded_rectangle((u, y, u+4, y+14), 2, copper[2], copper[0])
            d.line((u+1, y+2, u+1, y+5), copper[4])
            d.line((u+1, y+11, u+1, y+13), copper[1])

    def coil(d):
        d.line((5, 10, 5, 4, 10, 4), ink, 4)
        d.line((5, 10, 5, 4, 10, 4), copper[3], 2)
        d.line((26, 21, 26, 28, 20, 28), ink, 4)
        d.line((26, 21, 26, 28, 20, 28), copper[3], 2)
        panel(d, (1, 12, 30, 19), steel)
        for x in (4, 23):
            panel(d, (x, 6, x+4, 25), bone)
        winding(d, 7, 9, 6)

    def capacitor(d):
        for x in (10, 19):
            panel(d, (x, 19, x+3, 29 if x == 10 else 26), steel)
        d.rounded_rectangle((6, 3, 25, 22), 4, green[1], ink)
        d.rectangle((8, 7, 22, 20), green[2])
        d.rectangle((18, 7, 22, 21), bone[3])
        d.line((19, 14, 21, 14), ink)
        d.line((10, 9, 10, 18), green[4], 2)
        d.ellipse((6, 1, 25, 9), steel[3], ink)
        d.line((11, 4, 19, 7), steel[1])
        d.line((11, 7, 19, 4), steel[1])

    def relay(d):
        for x in (5, 13, 21):
            panel(d, (x, 23, x+4, 29), copper)
        panel(d, (2, 20, 29, 25), green)
        panel(d, (4, 4, 8, 20), steel)
        winding(d, 8, 8, 3)
        d.line((5, 4, 26, 9), ink, 5)
        d.line((5, 4, 26, 9), steel[3], 3)
        panel(d, (21, 14, 27, 20), bone)
        d.rectangle((22, 12, 26, 14), copper[3], ink)

    def motor(d):
        panel(d, (5, 23, 25, 27), steel)
        panel(d, (2, 8, 22, 23), green)
        panel(d, (8, 4, 16, 9), steel)
        for y in (12, 16, 20):
            d.line((4, y, 15, y), green[0], 2)
            d.line((4, y-1, 15, y-1), green[3])
        d.rounded_rectangle((15, 8, 25, 23), 4, copper[2], ink)
        d.rounded_rectangle((18, 9, 26, 22), 4, steel[3], ink)
        panel(d, (21, 13, 31, 18), steel)

    def ash(d):
        rng = np.random.default_rng(28)
        for y in range(11, 26, 2):
            for x in range(14-(y-11), 18+(y-11), 3):
                v = y-int(rng.integers(4))
                d.polygon([(x-1, v), (x+1, v-2), (x+3, v), (x+2, v+3), (x-1, v+3)],
                          steel[int(rng.integers(1, 4))], ink)
                d.point((x+1, v-1), bone[4])

    for name, draw in (("ash", ash), ("formed_case", case), ("contact_strip", strip),
                       ("electrical_contact", contact), ("basic_circuit", circuit), ("wound_coil", coil),
                       ("capacitor", capacitor), ("control_relay", relay), ("electric_motor", motor)):
        card(name, draw)


def export():
    finishes()
    hardware()
    sprites()
    return assets


def audio():
    def write(name, wave):
        study["export"](name, wave, DEST/"sounds/manufacturing")

    study["strike"]("seat", [(0, .7, 413, 45), (.074, .6, 790, 56), (.102, .22, 211, 23)], write)
    study["strike"]("sift", [(i*.034, .8/(i+1), 245+i*107, 70-i*2) for i in range(9)], write)
    rate = study["RATE"]
    t = np.arange(rate)/rate
    write("drive", sum(level*np.sin(2*pi*hz*t) for hz, level in
                       ((74, .4), (148, .18), (224, .1), (376, .07), (621, .018))))
    t = np.arange(round(rate*.65))/rate
    rng = np.random.default_rng(114)
    air = np.convolve(rng.normal(size=t.size), np.ones(32)/32, mode="same")
    fade = np.minimum(1, t*60)*np.minimum(1, (t[-1]-t)*12)
    write("ignite", fade*(air + .1*np.sin(2*pi*(115*t-58*t*t)))*np.exp(-4*t))
    write("quench", fade*(np.diff(air, prepend=0)*3 + .09*np.sin(2*pi*606*t)*np.exp(-15*t))*np.exp(-6*t))
    phase = 2*pi*(187*t+69*t*t)
    write("draw", fade*(.23*np.sin(phase)+.07*np.sin(phase*3)+air*.25)*np.exp(-6*t))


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
    print(len(assets), "manufacturing exports")
