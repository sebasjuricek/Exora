"""Level I service equipment. Original Exora MIT master, north front, sixteenths."""
import json
from pathlib import Path
import runpy
import sys

from PIL import Image, ImageDraw

shop = runpy.run_path(str(Path(__file__).resolve().parents[1]/"manufacturing/generate.py"))
box, png, model, assets, study, DEST = (shop[k] for k in ("box", "png", "model", "assets", "study", "DEST"))
SOUNDS = ("knife", "trip", "ready")
BANK, DOCK, SWITCH, FUSE = "battery_bank", "charging_dock", "disconnect_switch", "fuse_box"
READER, CLIP, LINK = "local_stock_reader", "filtered_transfer_clip", "insulated_item_link"


def data(name, obj):
    assets[name+".json"] = (json.dumps(obj, separators=(",", ":"))+"\n").encode()


def assembly(name, parts, overlays):
    model(name, parts)
    inventory = parts.copy()
    entries = []

    def layer(path, when):
        for i, face in enumerate(("north", "east", "south", "west")):
            entries.append(dict(when=dict(facing=face, **when), apply=dict(model="exora:block/"+path, y=i*90)))

    layer(name, {})
    for suffix, when, detail, show in overlays:
        model(name+"_"+suffix, detail)
        layer(name+"_"+suffix, when)
        if show:
            inventory.extend(detail)
    model(name+"_item", inventory)
    data("blockstates/"+name, dict(multipart=entries))


def feet(z, depth):
    p = [box("base", .65, .9, z, 14.7, 1.55, depth, north="vents"),
         box("iron", .5, 2.45, z-.1, 15, .55, depth+.2)]
    for x in (1, 12):
        for k in (z+.2, z+depth-3.2):
            p += [box("ink", x, 0, k, 3, .35, 3), box("porcelain", x+.15, .35, k+.15, 2.7, .55, 2.7)]
    return p


def sockets():
    p = []
    for x in (0, 14):
        p += [box("ink", x+.35, 5, 5, 1.3, 6, 6),
              box("porcelain", x+.12, 5.3, 5.3, 1.76, 5.4, 5.4),
              box("copper", x, 6, 6, 2, 4, 4, east="cap", west="cap")]
    return p


def terminals(z, y):
    return [("ports"+("_reverse" if rev else ""), dict(reversed=str(rev).lower()),
             [box("outlet" if rev else "inlet", 12, y, z, 2.4, 2.4, .35),
              box("inlet" if rev else "outlet", 1.6, y, z, 2.4, 2.4, .35)], not rev)
            for rev in (False, True)]


def display(y, z, x):
    lamps = [("active" if on else "idle", dict(lit=str(on).lower()),
              [box("live" if on else "park", x, y, z, 1.6, 1.6, .3)], not on) for on in (False, True)]
    for n in range(5):
        bars = [box("charge_bar" if i < n else "ink", 4.9+1.6*i, y, z, 1.3, 1.7, .3) for i in range(4)]
        lamps.append(("gauge_"+str(n), dict(charge_level=str(n)), bars, n == 0))
    return lamps


def storage():
    p = feet(.75, 14.5)+sockets()+[
        box("sage", 1.5, 3, 2, 13, 9.7, 12.6, west="batten", east="batten", south="vents"),
        box("iron", 1.25, 12.7, 1.75, 13.5, .55, 13),
        box("ink", 4.1, 4.8, 1.38, 7.8, 6.95, .62),
        box("brass", 4.4, 5.1, 1.23, 7.2, 6.35, .15),
        box("base", 4.64, 5.35, 1.1, 6.72, 5.85, .13, north="vents"),
        box("steel", 2, 3.4, 1.61, 1.55, 2.1, .39, north="mark"),
        box("ink", 12.1, 3.5, 1.55, 1.95, 3.6, .45, north="coil")]
    for x in (1.8, 6.2, 10.6):
        p += [box("base", x, 13.25, 2.2, 3.6, 1.15, 11.8),
              box("sage", x+.18, 14.4, 2.5, 3.24, .4, 11.2, up="batten")]
        for z in (3.1, 11.5):
            p += [box("porcelain", x+.7, 14.8, z, 2.2, .65, 1.7),
                  box("copper", x+1, 15.45, z+.15, 1.6, .55, 1.4)]
    for z in (3.5, 12):
        p.append(box("brass", 3.45, 15.5, z, 9, .4, .66))
    assembly(BANK, p, terminals(1.65, 6)+display(8.9, .81, 2.2))
    p = feet(1.1, 13.8)+[
        box("sage", 1, 3, 1.2, 14, 2.7, 13.6),
        box("ink", 2, 5.7, 2, 12, .38, 10.5, up="phenolic"),
        box("base", 2, 5.7, 12.5, 12, 5.1, 2.6, north="batten"),
        box("porcelain", 4.5, 4.5, 15.1, 7, 6.9, .6),
        box("copper", 5.5, 5.5, 15.7, 5, 4.9, .3, south="cap"),
        box("iron", 4.4, 3.4, .99, 7.2, 1.95, .24)]
    for x in (1.1, 12.9):
        p += [box("steel", x, 5.7, 2, 2, 1.45, 10.45), box("sage", x+.24, 7.15, 3, 1.52, .68, 8)]
    for x in (4.2, 9.8):
        p += [box("porcelain", x, 6.08, 11.1, 2, 3.1, 1.4), box("brass", x+.32, 6.08, 10.6, 1.36, 2.5, .5)]
    mode = [(key, dict(reversed=rev), [box(key, 12, 3.25, .9, 2.15, 2.15, .33)], rev == "false")
            for key, rev in (("inlet", "false"), ("outlet", "true"))]
    assembly(DOCK, p, display(3.55, .7, 2.1)+mode)


def protection():
    p = feet(2.2, 11.6)+sockets()+[
        box("sage", 1.5, 3, 4.25, 13, 10.3, 8.1, south="batten"),
        box("steel", 1.25, 13.3, 4, 13.5, .62, 8.6, up="vents"),
        box("ink", 3.7, 4, 3.2, 8.6, 7, 1.05),
        box("brass", 4.04, 4.4, 3, 7.92, .45, .25),
        box("base", 4.04, 10.1, 3, 7.92, .5, .25),
        box("porcelain", 6.8, 11.2, 3.95, 2.4, 1.9, .3, north="mark")]
    for x in (4.25, 9.9):
        p += [box("copper", x, 5.1, 2.91, 1.85, 4.7, .32),
              box("brass", x+.21, 6.1, 2.4, 1.43, 2.7, .52)]
    cartridge = [box("porcelain", 5.45, 6.37, 2.2, 5, 2.2, .95, north="porcelain"),
                 box("red", 7.75, 6.25, 2.09, .5, 2.44, 1.05)]
    states = [("open", "park", False), ("armed", "porcelain", True), ("powered", "live", True),
              ("timing", "brass", True), ("refit", "chevron", True)]
    overlays = terminals(3.91, 10.7)
    for n, (key, lamp, loaded) in enumerate(states):
        flag = [box(lamp, 12.5, 5 if n < 2 else 7, 3.8, 1.5, 2.2, .48)]
        overlays.append((key, dict(charge_level=str(n)), flag+(cartridge if loaded else []), n == 0))
    overlays.append(("blown", dict(lit="true"), [box("red", 6, 9.3, 2.1, 4, 2.1, 1, north="chevron")], False))
    assembly(FUSE, p, overlays)

    p = feet(3.1, 9.8)+[box("sage", 1, 3, 4.8, 14, .92, 6.4, north="mark")]
    for x in (4, 12):
        p += [box("porcelain", x-1.6, 3.92, 6, 3.2, 3.2, 4),
              box("iron", x-1.9, 4.6, 5.65, 3.8, .52, 4.7),
              box("copper", x-1.35, 7.1, 6.7, 2.7, 1.48, 2.6),
              box("brass", x-1, 7.3, 5.8, 2, 1.45, .9, north="cap"),
              box("porcelain", 0 if x == 4 else 13.4, 5.8, 5.8, 2.6, 4.4, 4.4),
              box("copper", 0 if x == 4 else 13.1, 6.5, 6.5, 2.9, 3, 3, west="cap", east="cap")]
    blade = [box("copper", 3.65, 7.5, 5, 8.9, 1.05, 1), box("red", 9, 7.07, 4.4, 2.65, 1.9, 2),
             box("bright", 3.49, 7.49, 4.7, 1.02, 1.02, .35)]
    # Pivot at (4,8,5.5). Use a vertical blank above 45 degrees to keep vanilla element rotations.
    upright = [box("copper", 3.45, 7.65, 5, 1.05, 8.35, 1), box("red", 3.03, 13, 4.4, 1.9, 2.65, 2),
               blade[2]]
    assembly(SWITCH, p, [
        ("closed", dict(open="false", charge_level="0|4"), blade, False),
        ("open", dict(open="true", charge_level="0|4"), upright, True),
        *[("step"+str(i), dict(charge_level=str(i)), upright if i == 3 else blade, False) for i in (1, 2, 3)]])
    for i, angle in enumerate((22.5, 45, -22.5), 1):
        path = "models/block/disconnect_switch_step"+str(i)
        obj = json.loads(assets[path+".json"])
        for piece in obj["elements"][:2]:
            piece["rotation"] = dict(origin=[4, 8, 5.5], axis="z", angle=angle)
        data(path, obj)


def logistics():
    reader = [box("ink", 2, 3, 14, 12, 10, 2), box("sage", 1, 2, 11, 14, 12, 3.3, west="batten", east="batten"),
              box("iron", .9, 13.35, 10.9, 14.2, .6, 3.5), box("brass", 2.1, 5, 10.6, 11.8, 7.6, .4),
              box("ink", 2.5, 5.4, 10.4, 11, 6.8, .2), box("porcelain", 2, 2.65, 10.6, 3, 1.6, .45, north="mark")]
    for i, w in enumerate((4.9, 2.75, 6.1)):
        reader.extend([box("brass", 3.4, 6.4+1.72*i, 10.2, .85, .85, .23),
                       box("bright", 5, 6.4+1.72*i, 10.2, w, .85, .23),
                       box("brass", 9+1.5*i, 2.86, 10.5, 1, 1, .6)])
    assembly(READER, reader, [])
    clip = [box("iron", 3, 2, 14.6, 10, 12, 1.4), box("base", 4, 3, 9, 8, 10, 5.6, up="vents"),
            box("sage", 3.4, 3.4, 4, 9.2, 9.2, 7.8), box("brass", 4.45, 4.45, 3.7, 7.1, 7.1, .3),
            box("ink", 4.9, 4.9, 3.4, 6.2, 6.2, .3),
            box("porcelain", 5.2, .6, 5.2, 5.6, 14.8, 5.6),
            box("copper", 5.7, 0, 5.7, 4.6, 16, 4.6, up="cap", down="cap"),
            box("braid", 0, 5.5, 5.5, 16, 5, 5),
            box("braid", 5.5, 5.5, .12, 5, 5, 3.55), box("brass", 5.35, 5.35, 2, 5.3, 5.3, .9)]
    for x in (2.6, 11.6):
        clip.append(box("brass", x, 5, 5, 1.8, 6, 6))
    for y in (3, 12):
        clip.append(box("steel", 4.4, y, 11.95, 7.2, 1, 2.65))
    assembly(CLIP, clip, [(key, dict(role=str(i)), [box(key, 5.55, 5.55, 0, 4.9, 4.9, .3),
                                               box(key, 1.8, 10.3, 6.4, 2, 1.8, 3.2),
                                               box(key, 12.2, 10.3, 6.4, 2, 1.8, 3.2)], i == 0)
                          for i, key in enumerate(("park", "outlet", "inlet"))])
    hub = [box("base", 5, 5, 5, 6, 6, 6, up="cap", down="cap")]
    arm = [box("braid", 5.5, 5.5, 0, 5, 5, 5), box("brass", 5.35, 5.35, 3.4, 5.3, 5.3, 1)]
    model(LINK, hub)
    model(LINK+"_arm", arm)
    model(LINK+"_item", hub+arm+[box("braid", 5.5, 5.5, 11, 5, 5, 5), box("brass", 5.35, 5.35, 12, 5.3, 5.3, 1)])
    parts = [dict(apply=dict(model="exora:block/"+LINK))]
    for side, x, y in (("up", 270, 0), ("down", 90, 0), ("north", 0, 0), ("south", 0, 180),
                       ("east", 0, 90), ("west", 0, 270)):
        parts.append(dict(when={side: "true"}, apply=dict(model="exora:block/"+LINK+"_arm", x=x, y=y)))
    data("blockstates/"+LINK, dict(multipart=parts))


def sprites():
    ink, brass, paper = "#14232c", "#eba551", "#fff2c8"

    def panel(d, x, y, w, h, shade, top):
        d.rectangle((x, y, x+w-1, y+h-1), shade, ink)
        d.line((x+1, y+1, x+w-2, y+1), top)
        d.line((x+1, y+1, x+1, y+h-2), top)
        d.line((x+2, y+h-2, x+w-2, y+h-2), "#2b3840")

    for name, pack in (("portable_battery", True), ("battery_cell", False)):
        for n in range(4):
            im = Image.new("RGBA", (32, 32))
            d = ImageDraw.Draw(im)
            x = 2 if pack else 7
            if pack:
                panel(d, 9, 2, 14, 9, "#526772", "#b6c5bd")
                d.rectangle((12, 5, 19, 8), (0, 0, 0, 0), ink)
            for k in ((4, 22) if pack else (13,)):
                panel(d, k, 5 if pack else 1, 6, 7, "#c47139", paper)
                d.rectangle((k, 7 if pack else 5, k+5, 8), "#e8dfbb", ink)
            panel(d, x, 8 if pack else 7, 32-2*x, 22 if pack else 23, "#406861", "#97c7a9")
            panel(d, x+1, 10, 30-2*x, 4, "#c47841", brass)
            panel(d, x+1, 24, 30-2*x, 5, "#485360", "#abb6ad")
            if pack:
                for k in (5, 24):
                    d.rectangle((k, 10, k+2, 27), "#27323a", ink)
                    d.line((k+1, 11, k+1, 25), "#aebcb0")
                d.line((11, 11, 13, 11), paper)
                d.line((18, 11, 20, 11), paper)
                d.line((19, 10, 19, 12), paper)
            d.rectangle((10, 15, 21, 22), ink, "#dab172")
            for i in range(3):
                d.rectangle((12+i*3, 17, 13+i*3, 20), "#8dffbd" if i < n else "#495259")
            png("item/"+name+("_"+str(n) if n else ""), im)
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)
    panel(d, 11, 4, 10, 24, "#d7ba8b", paper)
    d.rectangle((14, 8, 17, 23), "#69492c", ink)
    d.line((15, 8, 15, 14, 16, 16, 16, 23), "#ffcc77")
    for y in (2, 23):
        panel(d, 9, y, 14, 7, "#bf6b36", "#ffda8a")
    png("item/fuse_cartridge", im)


def export():
    bar = study["tile"](14, "84ffba")
    ImageDraw.Draw(bar).rectangle((2, 2, 29, 29), outline="#c5f7df", width=2)
    png("block/electrical/charge_bar", bar)
    storage()
    protection()
    logistics()
    sprites()
    for path, content in assets.items():
        if not path.startswith("models/"):
            continue
        for texture in json.loads(content)["textures"].values():
            ref = "textures/"+texture.removeprefix("exora:")+".png"
            assert ref in assets or (DEST/ref).is_file(), ref
    return assets


def sound():
    def write(name, signal):
        study["export"](name, signal, DEST/"sounds/utility")
    study["strike"]("knife", [(0, .52, 245, 46), (.096, .72, 407, 38), (.115, .28, 1040, 52)], write)
    study["strike"]("trip", [(0, .82, 1140, 78), (.023, .71, 782, 90), (.08, .97, 145, 31)], write)
    study["strike"]("ready", [(0, .4, 324, 65), (.032, .38, 727, 17), (.156, .36, 1090, 15)], write)


if __name__ == "__main__":
    for key, value in export().items():
        path = DEST/key
        if "--check" in sys.argv:
            content = path.read_bytes()
            assert value == (content.replace(b"\r\n", b"\n") if key.endswith(".json") else content), key
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(value)
    sound()
    print(len(assets), "utility exports")
