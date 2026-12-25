"""04a production master. X east, Y up, -Z front. Coordinates in sixteenths."""
from io import BytesIO
import json
from math import hypot
from pathlib import Path
import runpy
import sys

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
DEST = ROOT / "src/main/resources/assets/exora"
study = runpy.run_path(str(ROOT / "art/foundation/generate.py"))
assets = {}
tiles = "base iron steel bright copper brass porcelain enamel ink chevron mark dial vents bar lamp red linen cell port flow grip fault amber blue".split()


def data(path, content):
    assets[path + ".json"] = (json.dumps(content, separators=(",", ":")) + "\n").encode()


def png(path, im):
    out = BytesIO()
    im.save(out, "PNG")
    assets["textures/" + path + ".png"] = out.getvalue()


def box(mat, x, y, z, w, h, d, **faces):
    assert w > 0 and h > 0 and d > 0
    return dict(start=[x, y, z], end=[x+w, y+h, z+d], mat=mat, sides=faces)


def model(name, parts, parent="minecraft:block/block", display=None):
    textures = {"particle": "exora:block/workshop/enamel"}
    elements = []
    for part in parts:
        faces = {}
        for side in ("north", "south", "west", "east", "down", "up"):
            tile = part["sides"].get(side, part["mat"])
            if tile is None:
                continue
            assert tile in tiles, tile
            textures[tile] = f"exora:block/workshop/{tile}"
            face = {"texture": "#" + tile, "uv": [0, 0, 16, 16]}
            if side == "down" and part["start"][1] == 0:
                face["cullface"] = "down"
            faces[side] = face
        assert all(0 <= n <= 16 for n in part["start"] + part["end"]), part
        elements.append({"from": part["start"], "to": part["end"], "faces": faces})
    obj = dict(parent=parent, textures=textures, elements=elements)
    if display:
        obj["display"] = display
    data("models/block/" + name, obj)


def press():
    # Stock rests at 5.16. With the ram down the lower face kisses the top of the blank.
    frame = [
        box("base", 1, .65, 1, 14, 2.4, 14, east="vents", west="vents", south="vents"),
        box("iron", .75, 2.95, .75, 14.5, .6, 14.5),
        box("chevron", 4.25, 1.25, .85, 7.5, 1.25, .28),
        box("ink", 3.5, 3.55, 3.4, 9, .75, 9.2),
        box("steel", 4.1, 4.3, 3.9, 7.8, .86, 8.2),
        box("enamel", 2.25, 3.55, 11.9, 11.5, 7.8, 2.2, south="vents"),
        box("iron", 1.25, 10.9, 2.55, 12.5, .7, 11.1),
        box("enamel", 1, 11.55, 2.2, 12.75, 3.1, 11.65, west="vents", south="vents"),
        box("enamel", 1.65, 14.6, 2.7, 11.55, .65, 10.6),
        box("base", 5.3, 15.25, 5, 5.4, .5, 6),
        box("steel", 6, 15.75, 5.7, 4, .25, 4.6),
        box("base", 5.85, 11.05, 1.3, 4.3, 3.9, 2),
        box("copper", 6.25, 11.25, .4, 3.5, 3.5, 1.2),
        box("brass", 6.63, 11.63, .12, 2.74, 2.74, .45),
        box("ink", 7, 12, .02, 2, 2, .25),
        box("base", 7.78, 12.2, 0, .44, 1.6, .12),
        box("mark", 2, 11.85, 2, 2.4, 2.4, .35),
        box("brass", 10.4, 12.78, 2.08, 2.8, .44, .2),
        box("base", 13.2, 10.45, 6.6, 1.6, 2.8, 2.8),
    ]
    for x in (2.8, 12.2):
        frame.extend([
            box("ink", x-1.6, 0, 1.3, 3.2, .71, 13.4),
            box("steel", x-1.8, .38, 1.16, 3.6, .44, 13.68),
            box("bright", x-.38, 1.5, .84, .76, .75, .35),
            box("enamel", x-1.25, 3.55, 6.8, 2.5, 7.5, 5.85),
            box("base", x-1.28, 3.55, 3.1, 2.56, 1.5, 4.4),
            box("bright", x-.69, 5, 4.22, 1.38, 6.3, 1.55),
            box("brass", x-1, 5, 3.96, 2, .96, 2.1),
            box("brass", x-1, 10.05, 3.96, 2, .92, 2.1),
            box("steel", x-.85, 15.25, 4.2, 1.7, .42, 1.7),
            box("base", x-.6, 15.67, 4.45, 1.2, .33, 1.2)
        ])
    ram = [
        box("bright", 6.6, 10.45, 6.3, 2.8, 3.8, 3.4),
        box("base", 4.6, 9.35, 4.55, 6.8, 1.38, 6.9),
        box("chevron", 5.35, 9.59, 4.42, 5.3, .85, .24),
        box("steel", 5, 8.85, 4.9, 6, .5, 6.2),
    ]
    # Eight-section rim with a brass index key. Axis x through (y=11.85,z=8).
    wheel = []
    for sign in (-1, 1):
        wheel.extend([
            box("copper", 14, 11.85+sign*3.38-.4, 6.3, 1, .8, 3.4),
            box("copper", 14, 10.15, 8+sign*3.38-.4, 1, 3.4, .8),
            box("iron", 14.2, 11.85+min(sign*3, 0), 7.62, .6, 3, .76),
            box("iron", 14.2, 11.47, 8+min(sign*3, 0), .6, .76, 3),
        ])
        for side in (-1, 1):
            wheel.extend([
                box("copper", 14, 11.85+sign*2.72-.46, 8+side*2.05-.52, 1, .92, 1.04),
                box("copper", 14, 11.85+sign*2.05-.52, 8+side*2.72-.46, 1, 1.04, .92)
            ])
    wheel.extend([box("base", 14.7, 10.69, 6.84, .6, 2.32, 2.32),
                  box("brass", 15.3, 11.12, 7.27, .45, 1.46, 1.46),
                  box("bright", 15.7, 11.51, 7.66, .3, .68, .68),
                  box("porcelain", 14.94, 14.98, 7.53, .22, .52, .94)])
    model("mechanical_press_frame", frame)
    model("mechanical_press_ram", ram)
    model("mechanical_press_wheel", wheel)
    model("mechanical_press", frame + ram + wheel)
    data("models/item/mechanical_press", {"parent": "exora:block/mechanical_press"})
    # Check the swept radius rather than only the axis-aligned rest pose.
    for part in wheel:
        for y in (part["start"][1], part["end"][1]):
            for z in (part["start"][2], part["end"][2]):
                assert hypot(y-11.85, z-8) < 4.15
    assert 5.16 < 8.85 - 3.25 < 5.61


def crank():
    # The existing Dynamo shares the y=13 axle. Keep the grip inside a three-pixel sweep.
    base = [
        box("base", 6.1, 11.1, 15, 3.8, 3.8, 1),
        box("copper", 6.35, 11.35, 13.94, 3.3, 3.3, 1.1),
        box("steel", 7.15, 12.15, 10.35, 1.7, 1.7, 4),
        box("brass", 6.76, 11.76, 11.2, 2.48, 2.48, .8),
    ]
    arm = [
        box("enamel", 7.15, 12.24, 9.2, 3.6, 1.52, 1.23),
        box("brass", 7.08, 12.08, 8.9, 1.84, 1.84, .48),
        box("bright", 7.53, 12.53, 8.64, .94, .94, .5),
        box("steel", 9.38, 12.42, 6.95, 1.16, 1.16, 3.5),
        box("red", 9.13, 12.17, 5.4, 1.66, 1.66, 3.46),
        box("brass", 9.14, 12.18, 5.25, 1.64, 1.64, .53),
        box("base", 9.37, 12.41, 5, 1.18, 1.18, .44),
    ]
    for part in arm:
        for x in (part["start"][0], part["end"][0]):
            for y in (part["start"][1], part["end"][1]):
                assert hypot(x-8, y-13) <= 3
    model("hand_crank_base", base)
    model("hand_crank_arm", arm)
    model("hand_crank", arm+base)
    data("models/item/hand_crank", {"parent": "exora:block/hand_crank", "display": {
        "gui": {"rotation": [27, 52, 0], "translation": [1, -5, 0], "scale": [1.18]*3},
        "ground": {"translation": [0, 1, 0], "scale": [.64]*3}}})


def export():
    press()
    crank()
    used = {p for payload in assets.values() for p in json.loads(payload).get("textures", {}).values()}
    for i, name in enumerate(tiles):
        if "exora:block/workshop/"+name in used:
            png("block/workshop/"+name, study["tile"](i, study["SWATCHES"][i]))
    sprites()
    illustration()
    return assets


INK = "#142129"
IRON = ["#34444d", "#526571", "#8e9fa4", "#c4d3d1", "#f7f6e5"]
CU = ["#622f28", "#934631", "#d07a47", "#f2ae67", "#ffdc97"]
TEAL = ["#13353a", "#245453", "#38867b", "#6db6a0", "#acf2d0"]
BONE = ["#5b4836", "#8d7251", "#ccac79", "#ebdbab", "#fff5d5"]


def sprites():
    def start():
        nonlocal im, d
        im = Image.new("RGBA", (32, 32))
        d = ImageDraw.Draw(im)

    def item(key, handle=False):
        png("item/"+key, im)
        data("models/item/"+key, dict(parent="minecraft:item/"+("handheld" if handle else "generated"),
                                      textures={"layer0": "exora:item/"+key}))

    def slab(pts, palette, thickness):
        lower = [(x, y+thickness) for x, y in pts]
        d.polygon(lower, palette[0], INK, 2)
        for j in range(thickness-1, 0, -1):
            d.polygon([(x,y+j) for x,y in pts], palette[1], INK)
        d.polygon(pts, palette[2], INK)
        d.line(pts[:3], palette[4], 1)
        d.line(pts[2:4], palette[3], 1)

    im = d = None
    for metal, colors in (("iron", IRON), ("copper", CU)):
        start()
        slab([(3,15),(17,7),(25,8),(29,12),(28,16),(14,24),(7,23),(3,20)], colors, 3)
        d.line((7,16,19,10,24,11),colors[3],2)
        d.line((10,21,14,21,26,14),colors[1],2)
        d.line((11,24,14,25,25,19),colors[2])
        d.point((6,19),colors[4])
        item(metal+"_metal_blank")
        start()
        slab([(2,17),(19,5),(30,12),(13,25),(2,18)], colors, 2)
        d.line((5,17,19,8,26,12,13,22,5,17), colors[1],1)
        d.line((8,16,19,9,25,12), colors[3])
        d.line((10,18,19,12),colors[3],2)
        for x,y in ((6,17),(19,8),(26,12),(13,22)):
            d.rectangle((x-1,y-1,x,y),colors[0])
            d.point((x,y+1),colors[4])
        item(metal+"_pressed_plate")

    start()
    def bar(x, y, x2, y2, width, palette):
        for w, col in ((width+3, INK), (width, palette[0]), (width-2, palette[2]), (1, palette[4])):
            d.line((x,y,x2,y2),col,max(1,w))
    bar(4,28,22,10,5,BONE)
    bar(4,28,9,23,5,TEAL)
    bar(16,16,22,10,6,CU)
    bar(12,5,27,20,8,IRON)
    bar(16,9,23,16,10,TEAL)
    bar(11,4,14,7,9,IRON)
    bar(25,18,28,21,8,IRON)
    d.polygon([(16,11),(20,7),(24,11),(20,15)], CU[3], INK)
    d.rectangle((19,10,21,12), INK)
    item("workshop_hammer", True)

    start()
    bar(5,26,27,4,6,IRON)
    for x,y in ((22,10),(10,22)):
        bar(x-2,y-2,x+2,y+2,8,CU)
        bar(x-4,y-4,x+4,y+4,4,TEAL)
    bar(12,20,20,12,5,IRON)
    d.polygon([(2,25),(6,23),(9,26),(6,30),(2,29)],IRON[2],INK)
    d.line((3,26,6,25),IRON[4])
    item("workshop_shaft_assembly")

    for ceramic in (False, True):
        start()
        for i in range(3 if ceramic else 2):
            cy = 23 - i * (8 if ceramic else 14)
            palette = BONE if ceramic else TEAL
            d.ellipse((4, cy-5, 27, cy+6),palette[0],INK)
            d.ellipse((4, cy-7, 27, cy+3),palette[3],INK)
            d.arc((6,cy-6,25,cy+2),175,350,palette[4],2)
            if i < (2 if ceramic else 1):
                if ceramic:
                    d.rectangle((10,cy-10,21,cy-3),BONE[1],INK)
                    d.rectangle((12,cy-9,17,cy-3),BONE[3])
                else:
                    for n in range(7):
                        y = cy-2-n*2
                        d.ellipse((6,y-5,25,y+2),CU[1],INK)
                        d.arc((7,y-5,24,y+1),0,180,CU[3],2)
                        d.line((10,y,14,y+1),CU[4])
        d.ellipse((11,cy-4,20,cy+1),INK,palette[0])
        if not ceramic:
            d.line((23,15,30,18,30,26),INK,4)
            d.line((23,15,30,18,30,26),CU[3],2)
        item("ceramic_insulator" if ceramic else "copper_wire")


def illustration():
    """Front elevation for the guide, using the same coordinates and materials as the block."""
    art = Image.new("RGB", (256, 256), INK)
    draw = ImageDraw.Draw(art)
    # Patchouli samples the upper-left 200 by 200 pixels of a 256 pixel page.
    for n in range(6, 200, 12):
        draw.line((n, 0, n, 255), "#20323c")
        draw.line((0, n, 255, n), "#20323c")
    draw.rectangle((3, 3, 196, 196), outline=IRON[1], width=2)
    colors = dict(zip(tiles, ["#"+c for c in study["SWATCHES"]]))
    for key, scale, x, y in [("mechanical_press", 8.5, 31, 18), ("hand_crank", 8.5, 31, 18)]:
        parts = json.loads(assets["models/block/"+key+".json"])["elements"]
        for part in sorted(parts, key=lambda it: -it["from"][2]):
            a, b, _ = part["from"]
            c, d, _ = part["to"]
            fill = colors[part["faces"]["north"]["texture"][1:]]
            x1, y1, x2, y2 = round(x+a*scale), round(y+(16-d)*scale), round(x+c*scale), round(y+(16-b)*scale)
            draw.rectangle((x1, y1, x2, y2), fill, INK)
            if y2-y1 >= 6:
                draw.line((x1+1, y1+1, x2-1, y1+1), BONE[3])
    for i in range(4):
        draw.arc((64, 9, 136, 81), 5+i*90, 80+i*90, CU[4], 4)
        draw.rectangle((67+17*i, 171, 79+17*i, 182), TEAL[3], TEAL[4], 2)
    draw.polygon([(136,38),(144,49),(128,49)], CU[4])
    draw.polygon([(164,132),(174,132),(174,126),(188,139),(174,152),(174,146),(164,146)], TEAL[4])
    draw.polygon([(13,16),(23,16),(23,31),(29,31),(18,43),(7,31),(13,31)], CU[4])
    png("guide/workshop", art)


# Time in seconds, gain, first mode in Hz, decay. One short spatial voice per transition.
SOUNDS = {
    "stock": [(0,.68,294,43),(.047,.45,437,32),(.095,.23,191,38)],
    "form": [(0,.94,378,26),(.018,.42,771,29),(.128,.72,244,22),(.146,.17,1350,17)],
    "stroke": [(0,.31,301,48),(.052,.24,187,38),(.091,.92,114,28),(.139,.16,522,34)],
    "finish": [(0,.24,334,46),(.075,1,95,21),(.088,.55,248,21),(.136,.32,898,14),(.24,.16,606,17)],
    "stop": [(0,.51,141,58),(.06,.62,84,39)]
}


def audio():
    for name, events in SOUNDS.items():
        study["strike"](name, events, lambda key, wave: study["export"](key, wave, DEST/"sounds/workshop"))


if __name__ == "__main__":
    export()
    for key, payload in assets.items():
        path = DEST / key
        if "--check" in sys.argv:
            actual = path.read_bytes()
            if key.endswith(".json"):
                actual = actual.replace(b"\r\n", b"\n")
            assert payload == actual, key
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(payload)
    audio()
    print(len(assets), "Workshop exports and", len(SOUNDS), "cues")
