"""Phase F, original MIT masters. North faces the aisle. Dimensions in sixteenths."""
import json
import runpy
import sys
from pathlib import Path
from random import Random

import numpy as np
from PIL import Image, ImageDraw

shop = runpy.run_path(str(Path(__file__).resolve().parents[1] / "utility/generate.py"))
box, png, model, assets, study, DEST, data, feet = (shop[k] for k in
    ("box", "png", "model", "assets", "study", "DEST", "data", "feet"))
SOUNDS = ("selector", "setter", "sluice")


def tank():
    # Rigid bands, captive sight glass with 8 graduations, rear union and underslung drain.
    parts = feet(1.25, 13.5) + [
        box("sage", 1.45, 3, 1.6, 13.1, 10.5, 12.8),
        box("iron", 1, 13, 1, 14, .85, 14),
        box("porcelain", 1.35, 13.85, 1.35, 13.3, .42, 13.3),
        box("sage", 2, 14.27, 2, 12, .48, 12),
        box("iron", 4.5, 14.75, 4.5, 7, .5, 7), box("brass", 5, 15.25, 5, 6, .5, 6, up="cap"),
        box("brass", 4.5, 4.5, 14.4, 7, 7, .7), box("waterline", 5, 5, 15.1, 6, 6, .9, south="inlet"),
        box("waterline", 5, 0, 5, 6, .9, 6, down="outlet"),
        box("steel", 3.75, 3, .8, 8.5, 10, 1),
        box("ink", 4.25, 3.28, .59, 7.5, 9.44, .25, north="cistern"),
        box("brass", 4, 3, .15, 8, .5, .83), box("brass", 4, 12.5, .15, 8, .5, .83)]
    for y in (3.1, 11.9):
        parts.extend([box("copper", 1.12, y, 1.24, 13.76, 1.05, 13.52),
                      box("bright", 1.06, y+.73, 1.18, 13.88, .18, 13.64)])
    for x in (1.7, 12.7):
        parts += [box("iron", x, 3, 1, 1.6, 10, .9), box("waterline", x+.32, 4.4, .9, .96, 7.2, .28)]
        for y in (3.2, 11.7):
            parts.append(box("brass", x+.28, y, .68, 1, 1, .4, north="cap"))
    for i in range(9):
        parts.append(box("porcelain", 4.26, 3.5+1.1*i, .08, 1.65 if i%2 == 0 else 1, .19, .15))
    model("water_storage_tank", parts)
    model("water_storage_tank_level", [box("meniscus", 4.48, 3.5, .31, 7.04, 8.94, .27),
                                       box("porcelain", 4.48, 12.28, .27, 7.04, .16, .06)])
    for mat, colors in (("cistern", ("162935", "274755", "10212c")), ("meniscus", ("329bc5", "79dfec", "216793"))):
        base, shine, depth = ("#"+c for c in colors)
        glass = Image.new("RGB", (32,32), base)
        d = ImageDraw.Draw(glass)
        d.rectangle((0,0,2,31), depth)
        d.rectangle((28,0,31,31), depth)
        d.line((23,1,23,30), shine, 2)
        d.line((20,1,20,30), shine)
        for i in range(1,32,9):
            d.line((4,i,15,i), depth)
        d.line((0,0,31,0), shine, 2)
        png("block/electrical/"+mat, glass)


def indicator():
    chassis = [box("base", 1, 0, 1, 14, 1.45, 14), box("brass", 1.6, 1.45, 1.6, 12.8, .55, 12.8),
               box("sage", 2, 2, 2, 12, 10.4, 12, west="vents", east="vents"),
               box("iron", 2.25, 12.4, 2.25, 11.5, .65, 11.5),
               box("ink", 4.65, 4.65, 14, 6.7, 6.7, .8), box("porcelain", 5, 5, 14.8, 6, 6, .65),
               box("copper", 5.4, 5.4, 15.45, 5.2, 5.2, .55, south="inlet"),
               box("steel", 2.65, 2.6, 1.1, 10.7, 9.5, 1.2),
               box("ink", 3.2, 3.16, .45, 9.6, 8.4, .8),
               box("brass", 2.3, 11.55, .1, 11.4, .72, 2.05)]
    for x in (3, 12):
        for y in (3, 10.1):
            chassis.append(box("bright", x, y, .25, 1, 1, .9, north="cap"))
    for mode, color, glyph in (
        ("power", "ffca5f", ["    ## ", "   ##  ", "  ##   ", " ##### ", "   ##  ", "  ##   ", " ##    "]),
        ("machine", "77ffcc", ["   #   ", " ##### ", " ## ## ", "##   ##", " ## ## ", " ##### ", "   #   "]),
        ("redstone", "ff6051", ["  ###  ", " #   # ", " #   # ", "  ###  ", "   #   ", "   #   ", " ##### "])):
        for lit in (False, True):
            key = "signal_"+mode+("_on" if lit else "")
            face = Image.new("RGB", (32,32), "#17262b")
            d = ImageDraw.Draw(face)
            d.rectangle((0,0,31,31), outline="#5b7776")
            for y,row in enumerate(glyph):
                for x,pixel in enumerate(row):
                    if pixel == "#":
                        u,v = x*4+2,y*4+2
                        d.rectangle((u,v,u+3,v+3), "#"+color if lit else "#849188")
                        if lit:
                            d.rectangle((u+1,v+1,u+2,v+2), "#ffffcf")
            png("block/electrical/"+key, face)
            name = "electrical_status_indicator"+("_"+mode if mode != "power" or lit else "")+("_lit" if lit else "")
            lamp = "live" if lit else "park"
            model(name, chassis+[box("ink", 4.1, 3.48, .18, 7.8, 7.8, .4, north=key),
                                 box("base", 4, 13.05, 5, 8, .64, 6),
                                 box(lamp, 4.6, 13.69, 5.5, 6.8, 1 if lit else .28, 5)])
            if lit:
                obj = json.loads(assets["models/block/"+name+".json"])
                for element in (obj["elements"][-1], obj["elements"][-3]):
                    for f in element["faces"].values():
                        f["neoforge_data"] = {"block_light": 15, "sky_light": 15}
                data("models/block/"+name, obj)


def setter():
    # Open fork on the driving end, stepped charge ladder toward the operator.
    name = "construction_setter"
    fixed = [box("base", 6.6, 2, 8.6, 2.8, 7, 3.35), box("copper", 6.25, 6.3, 7.3, 3.5, 1.7, 1.6),
             box("steel", 5.9, .35, 7.6, 4.2, 2.1, 5.25), box("brass", 5.7, 2.25, 7.4, 4.6, .67, 5.65),
             box("sage", 5.44, 8, 6, 5.12, 4.65, 7.65, west="vents", east="vents"),
             box("iron", 5.24, 7.7, 11.8, 5.52, 5.25, 2.3), box("ink", 5.75, 8.2, 14.1, 4.5, 4.25, .32),
             box("brass", 5.4, 12.65, 6, 5.2, .57, 5.8),
             box("coil", 6, 8.42, 3.25, 4, 3.8, 2.75), box("iron", 5.45, 8, 2.6, 5.1, 4.65, .85),
             box("bright", 7.1, 9.5, 1, 1.8, 1.8, 1.6, north="cap")]
    for x in (4.8, 10):
        fixed.extend([box("brass", x, 8.6, .2, 1.2, 3.65, 4.6),
                      box("porcelain", x-.16, 8.2, .12, 1.52, 4.4, .8)])
    for i in range(5):
        model(name, fixed+[box("charge_bar" if k < i else "park", 6.2, 8.7+.88*k, 14.42, 3.6, .62, .23)
                           for k in range(4)])
        obj = json.loads(assets.pop("models/block/"+name+".json"))
        obj["display"] = dict(gui=dict(rotation=[27,135,0],scale=[.91]*3),
                              ground=dict(translation=[0,3,0],scale=[.52]*3))
        for hand in ("lefthand","righthand"):
            obj["display"]["firstperson_"+hand] = dict(rotation=[-4,12,0],translation=[-1.7,2.45,-2.8],scale=[.66]*3)
            obj["display"]["thirdperson_"+hand] = dict(rotation=[0,0,0],translation=[0,3,1],scale=[.8]*3)
        if i == 0:
            obj["overrides"] = [{"predicate":{"exora:charge":v}, "model":"exora:item/"+name+"_"+str(n)}
                                for n,v in enumerate((.0025,.25,.5,.75),1)]
        data("models/item/"+name+("_"+str(i) if i else ""), obj)

def building():
    # Rivet spacing and slab joints line up on a half-block grid across the family.
    rng = Random(4503)

    def plate(rect, shade, glint, bevel):
        l,t,r,b = rect
        d.rectangle(rect, "#"+shade)
        d.line((l,b,l,t,r,t), "#"+glint)
        d.line((l,b,r,b,r,t), "#"+bevel)

    def studs(points):
        for x,y in points:
            d.rectangle((x-1,y-1,x+1,y+1), "#28343a")
            d.line((x-1,y-1,x,y-1,x,y), "#c4c6b9")

    def write(name, rough=4):
        for y in range(32):
            for x in range(32):
                r,g,b,a = tile.getpixel((x,y))
                if a:
                    n = rng.randint(-rough, rough)
                    tile.putpixel((x,y),(r+n,g+n,b+n,255))
        png("block/"+name, tile)

    tile = Image.new("RGBA", (32,32), "#333b3c")
    d = ImageDraw.Draw(tile)
    plate((0,0,31,31),"828989","bac4be","424c53")
    plate((3,3,28,28),"676f74","414b52","a8b2af")
    plate((4,4,27,27),"949e9e","c8d1c8","637078")
    for k in (8,22):
        plate((k,6,k+1,25),"9ea6a2","b2bfbd","818e90")
    studs([(i,j) for i in (3,28) for j in (3,28)])
    write("iron_casing")
    tile = Image.new("RGBA", (32,32), "#653c30")
    d = ImageDraw.Draw(tile)
    for y in (0,16):
        plate((0,y,30,y+14),"bc6844","fba770","844632")
        plate((2,y+2,28,y+12),"cf784c","ac5736","ed9359")
        for n in range(14):
            x = rng.randrange(3,22)
            v = y+rng.randrange(3,12)
            d.line((x,v,x+rng.randrange(2,7),v),rng.choice(("#c66f47","#d98054")))
        for x in (3,27):
            plate((x,y+6,x+1,y+8),"d77e54","ffd69b","874832")
    write("copper_panel",6)
    for side in (False,True):
        tile = Image.new("RGBA", (32,32))
        d = ImageDraw.Draw(tile)
        for v in range(0,32,8):
            plate((0,v,31,v+2),"656f73","a5b3ac","323d43")
        for u in range(0,32,4):
            d.line((u,0,u,31),"#7f9091")
            d.line((u+1,0,u+1,31),"#344148")
        for y in (0,28):
            plate((0,y,31,y+3),"4b585e","8e9d9f","222d37")
        if side:
            for x in (0,16):
                d.line((x,27,x+15,4),"#29343b",4)
                d.line((x,26,x+15,3),"#748286",2)
        studs([(x,y) for x in (3,27) for y in (2,29)])
        write("metal_grating"+("_side" if side else ""))
    tile = Image.new("RGBA", (32,32), "#303941")
    d = ImageDraw.Draw(tile)
    plate((0,0,30,30),"535e64","818b8e","393f48")
    for y in range(4,29,6):
        for x in range(4,28,6):
            slope = 1 if (x+y)%12 else -1
            d.line((x-1,y+1+slope,x+2,y+1-2*slope),"#374047",2)
            d.line((x-1,y+slope,x+2,y-2*slope),"#879394",1)
    studs([(i,j) for i in (2,28) for j in (2,28)])
    write("industrial_flooring",5)
    for y in (0,8,24):
        plate((0,y,31,y+7),"6b757b","949e9e","414a51")
    plate((0,5,31,26),"40494c","29333a","8b9593")
    for x in (2,26):
        plate((x,3,x+3,28),"566069","838c8e","313a43")
    studs([(i,j) for i in (4,27) for j in (5,26)])
    write("industrial_flooring_edge")
    # Broken aggregate faces, wrapped across tile edges without a repeating border.
    for name, shades in (("ash_aggregate",["525457","66676b","77797a","90918d","a6a39d"]),
                         ("tailings_aggregate",["644f48","826655","997966","af9281","ba9b79"])):
        tile = Image.new("RGBA",(32,32),"#"+shades[1])
        d = ImageDraw.Draw(tile)
        for n in range(76):
            x,y = rng.randrange(32),rng.randrange(32)
            w,h = rng.randrange(2,7),rng.randrange(2,5)
            color = rng.choice(shades[1:4])
            for u in (x,x-32):
                for v in (y,y-32):
                    d.polygon([(u,v+1),(u+1,v),(u+w,v),(u+w-1,v+h),(u,v+h)],"#"+color)
                    d.line((u+1,v,u+w-1,v),"#"+shades[4])
                    d.line((u,v+h,u+w-1,v+h),"#"+shades[0])
        write(name,9)


def audio():
    def write(name, signal):
        study["export"](name, signal, DEST/"sounds/construction")
    study["strike"]("selector", [(0,.55,490,76),(.048,.65,805,63)], write)
    study["strike"]("setter", [(0,.5,874,49),(.034,.58,415,74),(.082,.94,158,28),(.09,.26,653,45)], write)
    rate = study["RATE"]
    t = np.arange(round(rate*.47))/rate
    rush = np.convolve(np.random.default_rng(18).normal(size=t.size), np.ones(19)/19, mode="same")
    bubbles = np.sin(2*np.pi*t*(338+774*t)) * np.maximum(0,np.sin(44*t))**8
    write("sluice", (.55*rush+.16*bubbles)*np.sin(np.pi*t/.47)**2)


def export():
    building()
    tank()
    indicator()
    setter()
    for path, value in assets.items():
        if path.startswith("models/"):
            for texture in json.loads(value)["textures"].values():
                ref = "textures/"+texture.removeprefix("exora:")+".png"
                assert ref in assets or (DEST/ref).is_file(), ref
    return assets


if __name__ == "__main__":
    for key,value in export().items():
        path = DEST/key
        if "--check" in sys.argv:
            read = path.read_bytes()
            assert value == (read.replace(b"\r\n",b"\n") if key.endswith(".json") else read), key
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(value)
    audio()
    print(len(assets), "construction exports")
