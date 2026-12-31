"""Cantilever assembly jig. Sixteenths of a block, operator at -Z, work surface at y=6."""
from random import Random
from PIL import Image, ImageDraw
from paint import vary


def surfaces():
    tiles = {}
    rng = Random(9024)
    for name, color in (("jig_cast", "345067"), ("jig_base", "1c3040"), ("jig_lip", "547284"),
                        ("jig_bone", "d4c8ac"), ("jig_cap", "f5e7c8"), ("jig_amber", "d58932"),
                        ("jig_slide", "9eabb3")):
        tile = tiles[name] = Image.new("RGB", (32, 32))
        base = bytes.fromhex(color)
        for y in range(32):
            stripe = rng.randint(-15, 13) if name == "jig_slide" else rng.randint(-4, 4)
            for x in range(32):
                n = stripe + rng.randint(-5, 5)
                if y % 16 in (0, 15):
                    n += 12 if y % 16 == 0 else -12
                if rng.random() < .018:
                    n += rng.choice([-19, 22])
                tile.putpixel((x, y), vary(base, n))
    bed = tiles["jig_table"] = tiles["jig_slide"].copy()
    d = ImageDraw.Draw(bed)
    for x in range(3, 32, 6):
        for y in range(3, 32, 6):
            d.rectangle((x, y, x+1, y+2), "#cedadc")
            d.rectangle((x, y, x+1, y+1), "#51616e")
            d.point((x+1, y), "#303b44")
    # Four recessed component bins, one for each ordered lane.
    bins = tiles["jig_bins"] = Image.new("RGB", (64, 16), "#192532")
    d = ImageDraw.Draw(bins)
    for i in range(4):
        x = 16*i
        d.rectangle((x+1, 1, x+14, 14), "#3b5261", "#526f80")
        d.rectangle((x+3, 6, x+12, 10), "#111c26")
        d.rectangle((x+4, 6, x+11, 7), "#93a6ac")
        for j in range(i+1):
            d.rectangle((x+3+3*j, 2, x+4+3*j, 3), "#ffbf65")
    rack = tiles["jig_rack"] = Image.new("RGB", (64, 16), "#24343e")
    d = ImageDraw.Draw(rack)
    for x in range(0, 64, 4):
        d.rectangle((x, 0, x+1, 9 if x % 16 == 0 else 5), "#f1d6a8")
    d.rectangle((0, 14, 63, 15), "#101820")
    vent = tiles["jig_motor"] = Image.new("RGB", (16, 16), "#984925")
    d = ImageDraw.Draw(vent)
    d.rectangle((1, 1, 14, 14), "#bd5b29", "#f2a457")
    for y in range(4, 13, 3):
        d.rectangle((4, y, 11, y+1), "#482d25")
        d.line((4, y+2, 11, y+2), "#f79443")
    return tiles


def export(model, put):
    # A deep casting under the fixture, with open space for the rear return.
    shell = [
        ("jig_base", .5, 4, 1, 15, 1, 13.5),
        ("jig_lip", .25, 5, .75, 15.5, .5, 14),
        ("jig_slide", 3, 5.5, 2.75, 10, .5, 9.5, {"up": "jig_table"}),
        ("jig_base", 3.75, 1, 1.875, 8.5, 3, 8),
        ("gun", 4, 1.5, 1.5, 8, 2, .375, {"north": "jig_bins"}),
        ("jig_base", 4, 1, 10, 8, 2.75, 3.375),
        ("rim", 4.25, 1.25, 13.375, 7.5, 2.5, .375),
        ("shadow", 4.625, 1.5, 13.75, 6.75, 2, .125),
        ("alloy", 7.125, 1.625, 13.875, 1.75, 1.75, .125, {"south": "out"}),
        ("jig_base", 4, .75, 13.25, 8, .5, 2.5, {"down": "out"}),
        *[("jig_slide", 4.5, 1.25, z, 7, .375, .5) for z in (14, 14.75, 15.5)],
        ("gun", 1, 1.25, 1.5, 2.5, 2.5, .25, {"north": "socket"}),
        ("jig_bone", 12.5, 1.25, 1.5, 2.5, 2.5, .25, {"north": "plate3"}),
        # Twin datums outside the largest workpiece, with a slot for each jaw.
        ("jig_base", 3.75, 5.5, 2.625, 8.5, .625, .75),
        *[("steel", x, 6, 11.625, .875, .75, .625) for x in (4.5, 10.625)],
        # A rear rail carries a horizontal saddle. Keep the front and ends open.
        ("jig_bone", .75, 12.125, 12, 14.5, 2.625, 2.5),
        ("jig_cap", 1.25, 14.75, 11.875, 13.5, .375, 2.875),
        ("jig_base", 1.25, 12.75, 11.875, 13.5, 1.375, .125, {"north": "jig_rack"}),
        *[("jig_slide", 1, y, 11.625, 14, .375, .375) for y in (12.25, 14.25)],
        ("jig_base", .25, 12, 11.5, 1, 3.125, 3.5),
        ("jig_base", 14.75, 12, 11.5, 1, 3.125, 3.5),
        ("jig_base", .5, 15.125, 12, 1.5, .25, 2),
        ("lamp", .75, 15.375, 12.25, 1, .625, 1.5)]
    for left in (True, False):
        x = .75 if left else 12.25
        shell.extend([
            ("jig_base", x-.25, 0, 1.5, 3.5, .75, 13.25),
            ("jig_cast", x, .75, 1.75, 3, 3.25, 12.5),
            ("alloy", .375 if left else 15.25, 1, 6.125, .375, 2.75, 2.75, {"west" if left else "east": "in"}),
            ("jig_cast", x, 5.5, 11.75, 3, 1.25, 2.75),
            ("jig_bone", x+.5, 6.75, 12.25, 2, 5.375, 2),
            ("jig_slide", x+1.125, 7, 12, .75, 4.75, .25),
            ("jig_base", x-.125, 5.5, 5.875, 2.5, .5, 3.25),
            ("jig_cast", .5 if left else 13.75, 6, 6.25, 1.75, 1.5, 2.5),
            ("jig_lip", .375 if left else 15.5, 6.25, 6.5, .125, 1, 2),
            ("jig_amber", x, 1, 13.75, .5, 2.75, .75)])
    # Parked at x=12, z=10.625. In service the slide reaches the joint before the bit lowers.
    moving = {
        "jig_left": [("jig_slide", 1, 6.375, 7, 1.75, .875, 1),
                     ("jig_amber", 2.75, 6, 5.75, .625, 1.875, 3.5),
                     ("rim", 3.375, 6, 6, .375, 1.625, 3)],
        "jig_right": [("jig_slide", 13.25, 6.375, 7, 1.75, .875, 1),
                      ("jig_amber", 12.625, 6, 5.75, .625, 1.875, 3.5),
                      ("rim", 12.25, 6, 6, .375, 1.625, 3)],
        "jig_saddle": [("jig_cast", 10.75, 12, 11.25, 2.5, 3.375, 1),
                       ("jig_lip", 10.75, 15.375, 11.25, 2.5, .375, 3.25)],
        "jig_arm": [("jig_base", 11.375, 12.5, 10.75, 1.25, .875, .5),
                    ("jig_slide", 11.5, 13.375, 10.75, 1, .25, .5)],
        "assembly_head": [("orange", 11, 11.75, 9.625, 2, 3.375, 1.625, {"north": "jig_motor"}),
                          ("rim", 11.125, 15.125, 9.75, 1.75, .5, 1.375),
                          ("alloy", 11.25, 11.125, 9.875, 1.5, .625, 1.5),
                          ("jig_base", 11.5, 10.625, 10.125, 1, .5, 1)],
        "jig_bit": [("steel", 11.75, 10, 10.375, .5, .625, .5)],
        "jig_socket": [("rim", 11.5625, 9.75, 10.1875, .875, .25, .875),
                       ("edge", 11.75, 9.375, 10.375, .5, .375, .5)]}
    for name, pieces in moving.items():
        model(name, pieces)
    # Neutral clamped mounting rail for pack orders and larger equipment.
    model("jig_mount", [("alloy", 4.5, 6, 5, 7, .5, 5),
                        ("jig_cast", 4.875, 6.5, 5.5, 6.25, 1.25, 4),
                        *[("jig_slide", x, 7.75, 5.25, 1, .5, 4.5) for x in (5, 10)],
                        ("jig_amber", 7, 6.5, 5.25, 2, .5, .25)])
    model("assembly_bench", shell+sum(moving.values(), []), lamp="oxide")
    model("assembly_bench_held", shell, lamp="oxide")
    model("assembly_bench_on", shell, lamp="signal")
    variants = {}
    for i, direction in enumerate(("north", "east", "south", "west")):
        for clamped in (False, True):
            for lit in (False, True):
                suffix = ("_on" if lit else "_held") if clamped else ""
                key = f"facing={direction},clamped={str(clamped).lower()},lit={str(lit).lower()}"
                variants[key] = dict(model="exora:block/assembly_bench"+suffix, y=i*90)
    put("blockstates/assembly_bench", dict(variants=variants))
    put("models/item/assembly_bench", dict(parent="exora:block/assembly_bench"))
