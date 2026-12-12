"""Original Exora steel shop surface finishes and inventory sprites. Pillow 13."""
from io import BytesIO
from random import Random

from PIL import Image, ImageDraw

PALETTE = dict(gun="363E45", steel="929DA3", orange="E27532", signal="FFAB64",
               edge="CCDBDF", alloy="596773", rim="242B32", shadow="141B22",
               oxide="90462B", ceramic="F7E3C6", brick="74493A", belt="29333A")
P = {name: tuple(bytes.fromhex(value)) for name, value in PALETTE.items()}
DARK, RIM, GUN, MID, METAL, WHITE, RUST, GOLD, HOT = (
    P[c] for c in "shadow rim gun alloy steel edge oxide orange signal".split())


def png(image):
    data = BytesIO()
    image.save(data, "PNG")
    return data.getvalue()


def vary(color, n):
    return tuple(max(0, min(255, c+n)) for c in color)


def grain(name, width=32, height=32):
    base = P[name]
    image = Image.new("RGBA", (width, height), base)
    rng = Random(name)
    for y in range(height):
        stripe = rng.randint(-10, 10) if name in ("steel", "alloy", "edge") else 0
        for x in range(width):
            image.putpixel((x, y), vary(base, stripe+rng.randint(-6, 6)))
    return image


def textures():
    tiles = {name: grain(name) for name in PALETTE}
    # Weld and bolt beads repeat every half metre.
    d = ImageDraw.Draw(tiles["gun"])
    for x in (0, 16):
        for y in (0, 16):
            d.line((x, y, x+15, y), RIM)
            d.line((x, y, x, y+15), RIM)
            d.line((x+1, y+1, x+15, y+1), (78, 90, 98))
            for p in (x+2, x+13):
                d.line((p, y+3, p+1, y+3), DARK)
                d.point((p, y+2), METAL)
            for j in range(5, 14, 2):
                d.line((x, y+j, x+1, y+j-1), MID)
    d = ImageDraw.Draw(tiles["brick"])
    rng = Random(84)
    for y in range(0, 32, 8):
        for x in range(-8 if y % 16 else 0, 32, 16):
            d.rectangle((x, y, x+15, y+7), RIM)
            d.rectangle((x+1, y+1, x+15, y+7), vary(P["brick"], rng.randint(-10, 9)))
            d.line((x+1, y+1, x+14, y+1), (156, 103, 83))
            for _ in range(19):
                d.point((x+rng.randint(2, 15), y+rng.randint(2, 7)), (104, 61, 49))
    d = ImageDraw.Draw(tiles["belt"])
    for i in range(0, 32, 4):
        d.line((0, i, 31, i), DARK)
        d.line((0, i+1, 31, i+1), MID)
    d = ImageDraw.Draw(tiles["orange"])
    for y in range(0, 32, 8):
        d.line((0, y, 31, y), HOT)
        for x in (1, 15, 17, 30):
            d.point((x, y+1), RUST)
    for name, base in (("vent", "shadow"), ("stripe", "orange"), ("dial", "rim"),
                       ("heat", "oxide"), ("screen", "shadow"), ("alarm", "oxide"),
                       ("in", "gun"), ("out", "gun"), ("fork", "belt"), ("straight", "belt"),
                       ("divert", "belt"), ("socket", "rim"), ("flame", "rim")):
        tile = tiles[name] = grain(base)
        d = ImageDraw.Draw(tile)
        if name == "vent":
            for y in range(0, 32, 4):
                d.line((0, y, 31, y), METAL)
                d.line((0, y+1, 31, y+1), MID)
        elif name == "stripe":
            for k in range(-32, 40, 8):
                d.polygon([(k, 0), (k+3, 0), (k+34, 31), (k+31, 31)], RIM)
        elif name in ("heat", "alarm"):
            for x in range(32):
                for y in range(32):
                    n = abs(16-y)+rng.randint(-3, 3)
                    color = RUST if n > 14 else GOLD if n > 9 else HOT if n > 4 else P["ceramic"]
                    d.point((x, y), color if name == "heat" else (239, 70, 35) if n > 9 else HOT)
        elif name in ("dial", "screen"):
            d.rectangle((1, 1, 30, 30), outline=MID)
            d.rectangle((4, 4, 27, 5), HOT if name == "screen" else METAL)
            for x in range(4, 27, 4):
                d.rectangle((x, 20-x//2, x+2, 22), GOLD if name == "screen" else MID)
                d.point((x, 26), WHITE)
        elif name in ("in", "out", "socket", "flame"):
            d.rectangle((1, 1, 30, 30), fill=DARK, outline=MID, width=2)
            for x in (4, 26):
                for y in (4, 26):
                    d.rectangle((x, y, x+1, y+1), METAL)
            if name == "socket":
                d.polygon([(16, 5), (23, 5), (17, 13), (24, 13), (10, 27),
                           (14, 18), (8, 18)], HOT)
            elif name == "flame":
                d.polygon([(13, 5), (20, 10), (19, 15), (23, 12), (26, 20),
                           (21, 26), (11, 26), (6, 21), (10, 12), (12, 15)], GOLD)
                d.polygon([(16, 14), (20, 23), (18, 25), (13, 23)], HOT)
            else:
                d.polygon([(12, 7), (19, 7), (19, 14), (25, 14), (16, 23),
                           (6, 14), (12, 14)], GOLD if name == "in" else WHITE)
                d.line((8, 25, 23, 25), METAL, 2)
                if name == "out":
                    tiles[name] = tile.transpose(Image.Transpose.FLIP_TOP_BOTTOM)
        else:
            d.rectangle((0, 0, 31, 31), fill=None, outline=MID, width=2)
            d.polygon([(7, 13), (15, 5), (23, 13), (23, 18), (15, 11), (7, 18)],
                      WHITE if name != "divert" else MID)
            if name == "straight":
                d.polygon([(7, 23), (15, 15), (23, 23), (23, 28), (15, 20), (7, 28)], GOLD)
            else:
                d.polygon([(12, 21), (21, 21), (21, 17), (28, 23), (21, 29), (21, 25), (12, 25)],
                          HOT if name == "divert" else GOLD)
    for i, digit in enumerate(("111101101101111", "010110010010111", "111001111100111",
                               "111001111001111", "101101111001001", "111100111001111")):
        tile = tiles["plate"+str(i)] = grain("orange", 16, 16)
        d = ImageDraw.Draw(tile)
        d.rectangle((0, 0, 15, 15), outline=RUST)
        for offset, seq in [(1, "111101101101111"), (9, digit)]:
            for j, pixel in enumerate(seq):
                if pixel == "1":
                    x, y = offset + j % 3 * 2, 3 + j // 3 * 2
                    d.rectangle((x, y, x+1, y+1), DARK)
    return tiles


def sprites():
    # Each sprite is designed directly at inventory resolution.
    icons = {}

    def new(name):
        image = icons[name] = Image.new("RGBA", (16, 16))
        return ImageDraw.Draw(image)

    d = new("steel_ingot")
    d.polygon([(0, 8), (8, 3), (13, 3), (15, 5), (15, 9), (7, 13), (2, 12), (0, 11)], DARK)
    d.polygon([(1, 8), (8, 4), (13, 4), (14, 5), (7, 9)], METAL)
    d.line((2, 8, 8, 4, 12, 4), WHITE)
    d.polygon([(1, 9), (6, 10), (6, 12), (1, 11)], MID)
    d.polygon([(7, 10), (14, 6), (14, 8), (7, 12)], GUN)
    d.line((7, 10, 14, 6), WHITE)
    d.line((5, 6, 10, 6, 11, 9), RUST)
    d.line((6, 6, 10, 6), HOT)
    d.line((2, 10, 4, 10), METAL)

    d = new("furnace_slag")
    d.polygon([(0, 9), (2, 6), (5, 6), (6, 3), (10, 2), (13, 5), (13, 7),
               (15, 9), (15, 12), (11, 14), (4, 13), (0, 11)], DARK)
    for x, y, w, c in [(6, 4, 5, MID), (2, 7, 4, GUN), (5, 8, 4, RUST),
                       (10, 7, 2, MID), (9, 11, 3, GUN), (3, 11, 3, MID)]:
        d.polygon([(x, y), (x+w-2, y-1), (x+w, y+1), (x+w-1, y+2), (x, y+2)], c)
        d.line((x, y, x+w-2, y-1), METAL if c != RUST else GOLD)
    d.line((7, 9, 10, 9), HOT)

    d = new("steel_frame")
    for x, y in [(4, 1), (1, 4)]:
        d.rectangle((x, y, x+10, y+10), outline=DARK, width=3)
        d.rectangle((x+1, y+1, x+9, y+9), outline=METAL)
        for i in (x+1, x+9):
            for j in (y+1, y+9):
                d.point((i, j), GOLD)
    for x, y in [(1, 4), (10, 4), (10, 13), (1, 13)]:
        d.line((x, y, x+3, y-3), GUN, 2)
        d.line((x, y, x+3, y-3), WHITE)
        d.rectangle((x, y, x+1, y+1), GOLD)
        d.point((x, y+1), RUST)

    def axle(draw, x, y, size, edge, face):
        draw.line((x, y, x+size, y-size), DARK, 4)
        draw.line((x, y, x+size, y-size), face, 2)
        draw.line((x, y-1, x+size, y-size-1), edge)

    d = new("steel_rod")
    for x, y in [(1, 10), (5, 14)]:
        axle(d, x, y, 9, WHITE, METAL)
        d.line((x+3, y-5, x+5, y-3), GOLD, 2)
        d.point((x, y), MID)
    d = new("driven_axle")
    axle(d, 1, 14, 12, WHITE, METAL)
    for x, y in [(11, 4), (4, 11)]:
        d.ellipse((x-3, y-3, x+3, y+3), fill=GUN, outline=DARK)
        d.line((x-1, y-2, x+1, y-2, x+2, y-1), METAL)
        d.line((x-1, y-1, x+1, y+1), GOLD)
        axle(d, x-2, y+2, 2, METAL, MID)
    d = new("linear_actuator")
    axle(d, 1, 14, 12, WHITE, METAL)
    d.polygon([(0, 9), (6, 3), (12, 9), (6, 15), (3, 15), (0, 12)], DARK)
    d.polygon([(1, 9), (5, 5), (10, 10), (6, 14)], RUST)
    d.line((2, 9, 6, 5, 8, 7, 4, 11), GOLD, 2)
    d.line((2, 9, 6, 5), HOT)
    for x, y in [(1, 10), (6, 5), (12, 0)]:
        d.line((x, y, x+3, y+3), RIM, 2)
        d.line((x, y, x+2, y+2), METAL)

    d = new("control_assembly")
    for x in (2, 5, 8, 11):
        d.rectangle((x, 1, x+1, 14), fill=GOLD)
    d.rectangle((0, 3, 14, 12), fill=GUN, outline=DARK)
    d.line((1, 11, 1, 4, 13, 4), METAL)
    d.rectangle((3, 5, 8, 10), fill=MID, outline=DARK)
    d.line((4, 6, 7, 6), WHITE)
    for y in (6, 8, 10):
        d.line((10, y, 12, y), HOT if y != 8 else GOLD)
    d.line((9, 11, 13, 11), RUST)

    d = new("drivetrain_assembly")
    d.rectangle((0, 5, 15, 9), fill=MID, outline=DARK)
    d.line((1, 6, 14, 6), WHITE)
    d.polygon([(2, 4), (4, 2), (10, 2), (13, 5), (13, 11),
               (10, 13), (3, 13), (2, 11)], GUN, DARK)
    d.line((3, 4, 5, 3, 10, 3), METAL)
    d.rectangle((9, 4, 11, 11), fill=GOLD)
    d.line((10, 4, 10, 10), HOT)
    d.ellipse((2, 4, 10, 12), fill=MID, outline=DARK)
    for x, y in [(3, 7), (5, 5), (8, 7), (5, 10)]:
        d.rectangle((x, y, x+1, y+1), METAL)
    d.rectangle((5, 7, 7, 9), fill=DARK)
    d.point((6, 8), WHITE)
    return icons
