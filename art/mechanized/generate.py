"""Mechanized terminal, yard fittings, castings, vehicle surface and motor cues. Original Exora masters."""
from io import BytesIO
import json
from pathlib import Path
import sys

import numpy as np
from PIL import Image, ImageDraw
import soundfile as sf

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/exora"
assets = {}
rng = np.random.default_rng(8321)
tones = dict(frame="303e49", plate="76888a", edge="bbcac7", glass="12212e", signal="69efc6",
             idle="495660", brass="efa54a", red="d54634", enamel="286469", guard="56614d")


def write(path, data):
    if isinstance(data, Image.Image):
        stream = BytesIO()
        data.save(stream, format="PNG")
        data = stream.getvalue()
    elif isinstance(data, dict):
        data = (json.dumps(data, separators=(",", ":")) + "\n").encode()
    assets[path] = data


for name, hex_code in tones.items():
    color = np.asarray(list(bytes.fromhex(hex_code)))
    pixels = color + rng.integers(-6, 6, (16, 16, 1))
    if name not in ("signal", "glass", "idle"):
        pixels[0] += 15
        pixels[-1] -= 15
        pixels[:, 0] += 6
        pixels[:, -1] -= 6
    write(f"textures/block/yard_{name}.png", Image.fromarray(np.uint8(np.clip(pixels, 0, 255))))

brush = rng.integers(226, 252, (128, 256), dtype=np.uint8)
brush[::8] -= 10
write("textures/entity/coachwork.png", Image.fromarray(brush).convert("RGB"))


def build(name, on):
    parts = []

    def box(tone, start, end):
        faces = {face: dict(texture="#" + tone, uv=[0, 0, 16, 16])
                 for face in ("up", "down", "north", "south", "west", "east")}
        parts.append({"from": start, "to": end, "faces": faces})

    lamp = "signal" if on else "idle"
    if name in ("factory_desk", "command_post"):
        shell = "enamel" if name == "factory_desk" else "guard"
        box("frame", [1, 0, 1], [15, 1, 15])
        box(shell, [2, 1, 3], [14, 8, 14])
        for y in (2, 3.3, 4.6):
            box("glass", [3, y, 2.7], [9, y+.6, 3])
        box("plate", [0, 7, 0], [16, 8, 16])
        box("frame", [1, 8, 6], [15, 16, 15])
        box("glass", [2, 9, 5.6], [14, 15, 6])
        for i, width in enumerate((6, 9, 4, 7)):
            box(lamp, [3, 10+i, 5.3], [3+width, 10.5+i, 5.6])
        box("brass", [12.5, 10, 5.3], [13, 14, 5.6])
        box("frame", [2, 8, 1], [11, 8.5, 5])
        for row in range(3):
            for x in range(7):
                box("edge", [3+x, 8.5, 1.5+row], [3.8+x, 8.8, 2.2+row])
        box("red", [12, 8, 2], [14, 9, 4])
    elif name == "folio_rack":
        box("frame", [1, 0, 2], [15, 16, 15])
        for i in range(6):
            y = 1 + i*2.4
            box("plate", [2, y, 1], [14, y+2, 2])
            box("glass", [4, y+.5, .6], [11, y+1.5, 1])
            box("brass" if i == 0 else "signal", [12, y+.6, .6], [13, y+1.4, 1])
        for x in (0, 15):
            box("enamel", [x, 0, 1], [x+1, 16, 16])
    elif name == "data_cable":
        for axis in range(3):
            a, b = [6]*3, [10]*3
            a[axis], b[axis] = 0, 16
            box("enamel", a, b)
        box("frame", [4, 4, 4], [12, 12, 12])
        box("brass", [3.8, 7, 3.8], [12.2, 9, 12.2])
    elif name in ("patrol_dock", "vehicle_works"):
        box("frame", [0, 0, 0], [16, 2, 16])
        for x in (1, 12):
            box("brass", [x, 2, 0], [x+3, 3, 16])
            for z in (2, 6, 10, 14):
                box("glass", [x, 3, z], [x+3, 3.2, z+1])
            if name == "vehicle_works":
                box("plate", [x, 3, 9], [x+3, 15, 14])
                box("brass", [x-.5, 11, 8], [x+3.5, 13, 15])
                box("frame", [x, 7, 2], [x+3, 9, 9])
                box("edge", [x, 9, 2], [x+3, 10, 5])
        box(lamp, [5, 2, 1], [11, 2.5, 2])
        if name == "vehicle_works":
            box("frame", [1, 14, 9], [15, 16, 14])
            box("brass", [6, 12, 9], [10, 14, 13])
            box(lamp, [7, 12, 8.5], [9, 13, 9])
    elif name == "security_gate":
        box("frame", [0, 0, 3], [16, 1, 13])
        if not on:
            for x in (0, 13):
                box("plate", [x, 1, 4], [x+3, 16, 12])
            for x in (4, 7, 10):
                box("guard", [x, 1, 6], [x+2, 14, 10])
            box("frame", [2, 12, 5], [14, 15, 11])
            box("red", [1, 8, 3], [3, 11, 4])
        else:
            box(lamp, [3, 1, 5], [13, 1.2, 7])
    else:
        watch = name == "watch_post"
        box("frame", [1, 0, 1], [15, 2, 15])
        box("plate", [3, 2, 3], [13, 4, 13])
        box("guard", [6, 4, 6], [10, 13, 10])
        if not watch:
            box("frame", [2, 5, 2], [14, 10, 14])
            for x in (1, 11):
                box("guard", [x, 7, 3], [x+4, 14, 13])
                for y in (8, 10, 12):
                    box("brass", [x+.5, y, 2], [x+3.5, y+1, 3])
        box("guard", [4, 10, 1], [12, 15, 12])
        box("glass", [5, 11, .5], [11, 14, 1])
        box(lamp, [6, 11.5, 0], [9, 13.5, .5])
        box("edge", [3, 15, 0], [13, 16, 13])
    return {"parent": "minecraft:block/block", "textures": {k: "exora:block/yard_"+k for k in tones}
            | {"particle": "exora:block/yard_plate"}, "elements": parts}


for block in "factory_desk data_cable folio_rack vehicle_works security_gate watch_post pulse_sentry command_post patrol_dock".split():
    variants = {}
    for lit in (False, True):
        model = block + ("_lit" if lit and block not in ("folio_rack", "data_cable") else "")
        write(f"models/block/{model}.json", build(block, lit))
        for i, face in enumerate(("north", "east", "south", "west")):
            variants[f"facing={face},lit={str(lit).lower()}"] = dict(model="exora:block/"+model, y=i*90)
    write(f"blockstates/{block}.json", {"variants": variants})
    write(f"models/item/{block}.json", {"parent": "exora:block/"+block})

for item in ("guard_plate", "running_gear", "road_chassis", "vehicle_cradle", "pulse_tile"):
    image = Image.new("RGBA", (16, 16))
    pen = ImageDraw.Draw(image)
    if item in ("road_chassis", "running_gear"):
        for x in (3, 10):
            if item == "road_chassis":
                pen.rectangle((x, 1, x+2, 14), "#659994", "#213340")
        for y in (3, 10):
            pen.rectangle((2, y, 13, y+2), "#c3cfc8", "#334153")
            for x in (0, 11):
                pen.rounded_rectangle((x, y-2, x+4, y+4), 1, "#192533")
                pen.rectangle((x+1, y, x+3, y+2), "#727876")
                pen.point((x+2, y+1), "#efb866")
    else:
        accent = {"vehicle_cradle": "#f0b136", "guard_plate": "#87945c", "pulse_tile": "#7beadc"}[item]
        pen.polygon([(1, 5), (7, 1), (14, 4), (14, 11), (8, 15), (1, 12)], "#314151", "#162435")
        pen.polygon([(2, 5), (7, 2), (13, 4), (8, 7)], "#b4c4c8")
        for y in (7, 10):
            pen.line((2, y, 8, y+2, 13, y-1), accent)
        if item == "pulse_tile":
            pen.rectangle((6, 3, 9, 5), "#24798a", accent)
    write(f"textures/item/{item}.png", image)
    write(f"models/item/{item}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "exora:item/"+item}})

for name, frequency in (("road_drive", 68), ("road_motor", 176)):
    time = np.arange(24000) / 48000
    phase = 2*np.pi*frequency*time
    signal = np.sin(phase) + .35*np.sin(phase*2) + .16*np.sin(phase*4)
    if name == "road_drive":
        signal *= .64 + .36*np.sin(phase/2)
        signal += rng.normal(0, .032, len(time))
    fade = np.minimum(1, np.minimum(time, .5-time)*50)
    stream = BytesIO()
    sf.write(stream, .25*signal*fade, 48000, format="OGG", subtype="VORBIS")
    write("sounds/"+name+".ogg", stream.getvalue())

if __name__ == "__main__":
    for path, data in assets.items():
        file = ROOT / path
        if "--check" in sys.argv:
            if path.endswith(".ogg"):
                a, rate = sf.read(file)
                b, target = sf.read(BytesIO(data))
                assert rate == target and np.allclose(a, b, atol=.0001), path
            else:
                assert file.read_bytes().replace(b"\r\n", b"\n") == data if path.endswith(".json") else file.read_bytes() == data, path
        else:
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_bytes(data)
    print("Mechanized assets", len(assets))
