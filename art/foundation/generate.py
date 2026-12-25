"""Original 32 texel material samples and three close machinery recordings made by synthesis."""
from io import BytesIO
from math import cos, pi, sin
from pathlib import Path
from random import Random
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageOps

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "art/petroleum"))
from works_audio import RATE, export

DEST = ROOT / "src/gameTest/resources/assets/exora"
INK, BONE, GOLD = "#121a21", "#f7edcd", "#ffc362"
SWATCHES = """
303941 56636b 98a6af c1ced1 c77543 e1a555 e8dfc7 347977
161f28 f2ac32 234143 fdf4d3 35444e 394955 86f5be b4422e
d9cba6 303c43 ffad48 337674 754a32 edae47 ffac39 598796
""".split()


def tile(i, hex_color):
    rng = Random(531 + i)
    im = Image.new("RGB", (32, 32), "#" + hex_color)
    base = im.getpixel((0, 0))
    for y in range(32):
        grain = rng.gauss(0, 3 if i in (2, 3, 4, 5, 20) else 1)
        for x in range(32):
            k = grain + rng.gauss(0, 4) + (15 - y) * .32
            if i in (2, 3, 4, 5):
                k += 18 * cos((x + 0.1 * y) * .31) + (25 if 15 <= x < 18 else 0)
            if y == 1 or x == 1:
                k += 29
            if min(x, y) == 0 or max(x, y) >= 30:
                k -= 38
            if i in (7, 16, 0, 1) and min(31-x, 31-y, x, y) < 3 and rng.random() < .07:
                k += 48
            im.putpixel((x, y), tuple(round(v + k) for v in base))
    d = ImageDraw.Draw(im)
    if i == 9:
        for x in range(-12, 40, 9):
            d.polygon([(x, 2), (x+4, 2), (x+9, 29), (x+5, 29)], INK)
    if i == 10:
        d.rectangle((1, 1, 30, 30), outline=GOLD)
        for k in (0, 8, 16):
            d.polygon([(6, 5+k), (26-k//3, 5+k), (22-k//3, 10+k), (6, 10+k)], BONE)
    if i == 11:
        for n in range(13):
            a = (n - 6) * .19
            for r in range(14 if n % 3 else 11, 18):
                x, y = round(15.5 + r * .88 * sin(a)), round(24 - r * cos(a))
                d.line((x, y, x + 1, y), INK if n < 10 else "#bd3724")
        d.rectangle((10, 27, 21, 28), INK)
    if i == 12:
        for y in range(4, 29, 5):
            d.rectangle((3, y, 28, y+2), INK)
            d.line((3, y-1, 28, y-1), "#73838e")
    if i == 13:
        for n in range(5):
            d.rectangle((2+n*6, 4, 5+n*6, 27), "#8cf7ce" if n < 3 else INK)
    if i == 17:
        d.rectangle((5, 13, 26, 18), BONE)
        d.rectangle((13, 5, 18, 26), BONE)
    if i == 18:
        d.polygon([(7, 4), (19, 4), (25, 10), (25, 21), (19, 27), (7, 27)], INK)
        d.polygon([(12, 9), (17, 9), (20, 12), (20, 19), (17, 22), (12, 22)], GOLD)
    if i == 19:
        for x in (4, 16):
            d.polygon([(x, 5), (x+4, 5), (x+12, 16), (x+4, 26), (x, 26), (x+7, 16)], BONE)
    if i == 21:
        d.ellipse((3, 3, 28, 28), "#ffdb7e")
        d.rectangle((13, 7, 18, 18), INK)
        d.rectangle((13, 21, 18, 24), INK)
    return im


def png(name, atlas):
    payload = BytesIO()
    atlas.save(payload, "PNG")
    path = DEST / f"textures/foundation/{name}.png"
    if "--check" in sys.argv:
        assert path.read_bytes() == payload.getvalue(), name
    else:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(payload.getvalue())


if __name__ == "__main__":
    atlas = Image.new("RGB", (256, 128))
    for index, swatch in enumerate(SWATCHES):
        atlas.paste(tile(index, swatch), (index % 8 * 32, index // 8 * 32))
    png("enamel", atlas)
    png("value", ImageOps.grayscale(atlas).convert("RGB"))


def sound(name, y):
    export(name, y, DEST / "sounds/foundation")


def strike(name, events, writer=sound):
    t = np.arange(round(.62 * RATE)) / RATE
    rng = np.random.default_rng(192)
    y = np.zeros_like(t)
    for start, level, fundamental, decay in events:
        x = np.maximum(t - start, 0)
        tone = rng.normal(0, .37, len(t)) * np.exp(-x*190)
        for n, ratio in enumerate((1, 1.74, 2.86, 4.14, 7.61)):
            phase = 2*pi*ratio*fundamental*(x + .0012 * (1 - np.exp(-100*x)))
            tone += np.sin(phase)*np.exp(-x*(decay+n*4))/(1+n*.8)
        y += level*tone*np.minimum(1, x*1700)
    writer(name, y*np.minimum(1, (t[-1]-t)*100))


if __name__ == "__main__":
    strike("stroke", [(0, 1, 89, 17), (.012, .56, 244, 24), (.049, .24, 780, 14), (.24, .19, 166, 26)])
    strike("detent", [(0, .45, 540, 48), (.068, .73, 312, 36), (.115, .17, 914, 12)])
    t = np.arange(RATE*2)/RATE
    theta = 2*pi*t
    loop = sum(np.sin(theta*f + .12*np.sin(theta*4))*a
               for f, a in ((62, 1), (124, .35), (248, .27), (465, .13), (931, .06), (960, .025)))
    sound("spindle", loop*(1+.08*np.cos(7.5*theta)))
