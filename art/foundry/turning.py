"""A3 production lathe. Aisle at -Z, headstock at +X. The cutter runs from x=5 to 11."""
from random import Random

from PIL import Image, ImageDraw

from paint import vary
from rig import LATHE


def surfaces():
    rng = Random(508)
    tiles = {}
    for key, paint in (("lathe_iron", "356364"), ("lathe_cap", "528687"), ("lathe_foot", "243e44"),
                       ("lathe_guard", "d77b31"), ("lathe_way", "bac8cf"), ("lathe_stock", "768595")):
        im = tiles[key] = Image.new("RGB", (32, 32))
        base = bytes.fromhex(paint)
        for y in range(32):
            wear = rng.randint(-13, 13) if key in ("lathe_way", "lathe_stock") else rng.randint(-4, 4)
            for x in range(32):
                n = wear + rng.randint(-7, 7)
                if y % 16 == 0:
                    n += 16
                if y % 16 == 15:
                    n -= 21
                if rng.random() < .025:
                    n += rng.choice((-18, 31))
                im.putpixel((x, y), vary(base, n))
    screw = tiles["lathe_screw"] = Image.new("RGB", (32, 32))
    for y in range(32):
        for x in range(32):
            screw.putpixel((x, y), vary((101, 112, 117), (-34, -8, 39, 8)[(x + y // 2) % 4]))
    dial = tiles["lathe_dial"] = Image.new("RGB", (32, 32), "#1c3137")
    d = ImageDraw.Draw(dial)
    d.rectangle((1, 1, 30, 30), outline="#638889", width=2)
    d.ellipse((5, 4, 26, 26), fill="#e1d8b7", outline="#090e13", width=2)
    d.arc((8, 7, 23, 22), 195, 345, fill="#976739", width=2)
    for x, y in [(8, 13), (11, 9), (15, 8), (20, 9), (22, 13)]:
        d.rectangle((x, y, x+1, y+2), fill="#413c37")
    d.line((15, 18, 19, 11), fill="#b34328", width=2)
    d.rectangle((14, 17, 17, 20), fill="#263333")
    panel = tiles["lathe_panel"] = Image.new("RGB", (32, 32), "#234046")
    d = ImageDraw.Draw(panel)
    d.rectangle((1, 1, 30, 30), outline="#497273", width=2)
    for y in range(6, 25, 5):
        d.rectangle((5, y, 26, y+2), fill="#17292f")
        d.line((5, y+3, 26, y+3), "#628383")
    return tiles


def export(model, put):
    # Cast pedestals, rear discharge, deep chip tray, two ground ways and the feed screw.
    bed = [
        ("lathe_foot", .25, 0, 2, 4.25, .75, 11.75), ("lathe_foot", 10.5, 0, 2, 5.25, .75, 11.75),
        ("lathe_iron", .625, .75, 2.5, 3.5, 4, 10.75),
        ("lathe_iron", 10.875, .75, 2.5, 4.5, 4, 10.75),
        # Keep both side inlets legible below the tailstock lock and motor cover.
        ("gun", .25, 1.125, 6.25, .375, 3.25, 3.25, {"west": "in"}),
        ("gun", 15.375, 1.125, 6.25, .375, 3.25, 3.25, {"east": "in"}),
        ("gun", .875, 1, 2.25, 3, 3, .25, {"north": "socket"}),
        ("lathe_iron", 11.375, 1, 2.25, 3.5, 3.25, .25, {"north": "lathe_panel"}),
        ("lathe_foot", 4.125, 2.25, 9, 6.75, 2.5, 4.25),
        ("rim", 4.5, 2.25, 13.25, 6, 2.5, 1), ("alloy", 4.25, 1.75, 13.25, 6.5, .5, 2.5),
        ("gun", 6, 2.375, 14.25, 2, 2, .25, {"south": "out"}),
        ("lathe_iron", 0, 4.75, 2, 16, .875, 12.25, {"down": "out"}),
        ("lathe_cap", .125, 5.625, 2.5, 15.75, .5, 11.25),
        ("shadow", .25, 6.125, 2.75, 15.5, .375, 10.5),
        ("lathe_foot", .25, 6.5, 11.875, 15.5, 1, 1.375),
        ("lathe_cap", .25, 7.5, 12.5, 15.5, .5, .75),
        ("lathe_way", .25, 6.5, 5.25, 15.5, 1, 1.5),
        ("lathe_way", .25, 6.5, 9.375, 15.5, 1, 1.5),
        ("lathe_screw", 1, 5.625, 2, 14, .875, .875),
        ("gun", .125, 5.375, 1.75, 1.5, 1.5, 1.5), ("gun", 14.375, 5.375, 1.75, 1.5, 1.5, 1.5),
        # Headstock, countershaft bearing, segmented orange rear chuck guard and speed dial.
        ("lathe_foot", 12.5, 7.5, 3.25, 3.5, 1.25, 9.75),
        ("lathe_iron", 12.75, 8.75, 3.375, 3.25, 5, 9.125, {"east": "lathe_panel"}),
        ("lathe_cap", 12.75, 13.75, 3.875, 3.25, .75, 8.125),
        ("lathe_iron", 13, 14.5, 4.75, 2.75, .375, 6.25),
        ("rim", 12.875, 10, 3, 3, 3, .375, {"north": "lathe_dial"}),
        ("lamp", 13, 9, 3, 2.75, .625, .375),
        ("alloy", 12.25, 9.125, 6.125, .5, 3.75, 3.75),
        ("lathe_guard", 10.5, 13.875, 6, 2.25, .5, 5.5),
        ("lathe_guard", 10.5, 9, 11, 2.25, 4.875, .5),
        ("lathe_guard", 10.5, 13.5, 5.5, 2.25, .5, .5),
        # A narrow live centre leaves a clear view across the bed.
        ("lathe_foot", .5, 7.5, 4.625, 3.25, 1, 6.75),
        ("lathe_iron", 1, 8.5, 5.75, 2.5, 3.75, 4.5),
        ("lathe_cap", 1.25, 12.25, 5.875, 2, .5, 4.25),
        ("steel", 3.5, 9.875, 6.875, .5, 2.25, 2.25),
        ("lathe_way", 4, 10.5, 7.5, .625, 1, 1),
        ("steel", .5, 10.5, 7.5, .5, 1, 1),
        ("rim", 0, 9.5, 7.5, .5, 3, 1), ("rim", 0, 10.5, 6.5, .5, 1, 1),
        ("rim", 0, 10.5, 8.5, .5, 1, 1), ("lathe_guard", .5, 12, 7.5, .375, .5, 1),
        ("steel", 2, 8.75, 5.25, .625, 1.75, .5), ("lathe_guard", 1.75, 10.5, 5, 1.125, .875, 1)]
    parked = []
    for group, pieces in LATHE.items():
        model(group, pieces)
        for i, (mat, x, y, z, w, h, depth) in enumerate(pieces):
            if group == "spindle" and i >= len(pieces)-4:
                y += (.375 if y > 11 else -.375) if h < depth else 0
                z += (.375 if z > 8 else -.375) if h > depth else 0
            parked.append((mat, x, y, z, w, h, depth))
    model("power_lathe", bed + parked, lamp="oxide")
    model("power_lathe_on", bed, lamp="signal")
    model("power_lathe_held", bed, lamp="oxide")
    # Each rotating length is stepped in cross-section. The parting blade reveals a central gap.
    def bar(x, w, r, material):
        return [(material, x, 11-r, 8-r*.625, w, r*2, r*1.25),
                (material, x, 11-r*.625, 8-r, w, r*1.25, r*.375),
                (material, x, 11-r*.625, 8+r*.625, w, r*1.25, r*.375)]
    model("round_blank", bar(4.625, 6.875, .75, "lathe_stock"))
    model("rod_pair", bar(4.625, 3.125, .75, "lathe_way") + bar(8.25, 3.25, .75, "lathe_way"))
    model("axle_blank", bar(4.625, 6.875, .75, "lathe_way") + bar(7, 2, 1.25, "alloy")
          + bar(7.375, 1.25, 1.5, "lathe_guard"))
    variants = {}
    for i, direction in enumerate(("north", "east", "south", "west")):
        for clamped in (False, True):
            for lit in (False, True):
                suffix = ("_on" if lit else "_held") if clamped else ""
                key = f"facing={direction},clamped={str(clamped).lower()},lit={str(lit).lower()}"
                variants[key] = dict(model="exora:block/power_lathe"+suffix, y=i*90)
    put("blockstates/power_lathe", dict(variants=variants))
    put("models/item/power_lathe", dict(parent="exora:block/power_lathe"))
