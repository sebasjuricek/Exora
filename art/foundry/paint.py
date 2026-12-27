"""Original Exora steel shop surface finishes. Pillow 13."""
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
