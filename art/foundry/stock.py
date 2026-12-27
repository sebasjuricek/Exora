"""Exora A1. Original 16 pixel cuts and solid counterparts, in sixteenths of a block."""
import json
from random import Random

from PIL import Image

# Cold rolled steel, dark scale, ochre guards, enamel, clinker and exposed copper.
INK = dict(k="101b24", d="23303d", s="405568", m="668399", l="96b5c8", h="cce4e9", w="f6fffa",
           r="723c24", c="b55b28", o="ec9236", y="ffd27b", b="fee7b7",
           g="133d40", t="266966", a="58a891", e="acf4be", u="47363b", v="786060", f="a49080")

ART = {
    "steel_ingot": """
................
................
........kkkkkk..
......kkwwwwhhk.
....kkwhhlllhhmk
..kkwhllssdhlhlk
.kwhhlllhsslhlmk
kwwwwwwhhlhhmmsk
khlllllhhlmmssdk
klmmlmlmmmssddk.
kmsmmmsmssddkk..
ksssssssddkk....
.kddddddkk......
..kkkkkk........
................
................""",
    "furnace_slag": """
................
.........kkk....
......kkkfvvk...
.....kfvvvukdk..
...kkvuukurrdk..
..kfvkkdurcokk..
..kvuddrccudvfk.
.kuvrcoourdduuk.
.kdrugukkdukkdk.
kvukdduuvvkuuddk
kfvuukuvukudkdkk
kuuvudkkduuddkk.
.kdduuddddkkk...
..kkdddkkk......
....kkk.........
................""",
    "steel_rod": """
...........kk...
..........kwhk..
.........kwhmsk.
........kwhmskk.
.......kwhmsk.kk
......kwhmsk.khk
.....kyomsk.khlk
....khcork.khlsk
...khmscykkhlsk.
..kwmskroyklsk..
.kwhsk..krock...
klmsk..khmck....
kdsk..khmsk.....
.kk..klmsk......
.....kdsk.......
......kk........""",
    "driven_axle": """
................
................
..........kkk...
.........khhlk..
.........klmlkkk
...kkkk..ksdshlk
..khhlkkkkmlmsdk
.khlmlwwhhlsdkkk
kkmskmlmmmsddk..
klmdssssddkkk...
ksdksdkkk.......
kkksdk..........
...kk...........
................
................
................""",
    "steel_frame": """
....kkkkkkkkkkk.
...kwhhhhhhhhwyk
..khlkk....kllsk
.khlkmk...khlksk
kywhhhhhhhwlkmsk
khmksmk..kmkkmsk
klsksmk..klskmsk
klsksmk..klskmsk
klsksmkkkklsksyk
klskshlllllmkhmk
klskhlkkkklsmlk.
klshlk...klhlk..
kywhhhhhhhylk...
kmmsssssssmk....
.kkkkkkkkkk.....
................""",
    "linear_actuator": """
...........kkk..
..........kwhlk.
..........khkmlk
..........klhlsk
........kkhmskk.
.......kwhmsk...
....kkkhwmsk....
...kyyhlmsk.....
..kyoochmk......
.kyocroclsk.....
.kocrrocrsk.....
.kmlrocrsk......
khhmlcrsk.......
klkmlssk........
ksllskk.........
.kkkk...........""",
    "control_assembly": """
................
..kk.kk..kk.kk..
..yo.yo..yo.yo..
.kkkkkkkkkkkkkk.
kwllllllllllllmk
kltaggggggtttgsk
kltggbbbbgteagdk
klaygbhhmgggggsk
klttgbllmgtocgsk
kltggddddgggggsk
klaaagtttgtlagdk
kmmsssssssssssdk
.kkkkkkkkkkkkkk.
..oc.oc..oc.oc..
..yr.yr..yr.yr..
................""",
    "drivetrain_assembly": """
................
......kkkkkkk...
....kkhllmlmlk..
...khhyhmlmlmsk.
..kwhllohmsmsmk.
.khlssmlcmlmlmkk
.klsoyclcmmssshk
kkmoyrccclmmdslk
khsmckrclsssskk.
klmdcrclcmmmdk..
kkssmmscrssdk...
.kmsddmrdkkk....
..kmlssdk.......
...kkkkk........
................
................"""
}


def sprites():
    result = {}
    for name, text in ART.items():
        rows = text.strip().splitlines()
        assert len(rows) == 16
        image = Image.new("RGBA", (16, 16))
        for y, row in enumerate(rows):
            assert len(row) == 16, (name, y, row)
            for x, code in enumerate(row):
                if code != ".":
                    image.putpixel((x, y), tuple(bytes.fromhex(INK[code])))
        result[name] = image
    return result


def parts():
    # Material, left, bottom, near, width, height, depth. Each mounted part rests on y=5.
    yield "steel_ingot", [
        ("s", 1, 5, 4, 14, 1, 8), ("m", 1.5, 6, 4.5, 13, 3, 7),
        ("l", 2, 9, 5, 12, 1, 6), ("h", 2, 9, 4.75, 12, .75, .25),
        ("s", 6, 10, 7, 4, .125, .75), ("s", 6, 10, 7.75, .75, .125, 1.5),
        ("s", 9.25, 10, 7.75, .75, .125, 1.5)]
    yield "furnace_slag", [
        ("d", 2, 5, 3, 12, 2, 10), ("u", 1, 6, 4, 4, 3, 6), ("v", 2, 9, 6, 3, 1, 3),
        ("r", 5, 7, 4, 6, 2, 7), ("u", 5, 7, 9, 7, 4, 4), ("v", 7, 11, 9, 4, 1, 3),
        ("d", 11, 7, 5, 4, 3, 4), ("c", 5, 9, 6, 6, .25, 2), ("u", 6, 7, 2, 5, 3, 4),
        ("d", 3, 7, 10, 2, 2, 3), ("s", 8, 10, 3, 2, .5, 2)]
    yield "steel_rod", [
        *((m, 0, y, z, 16, h, 2.5) for z in (4, 9.5) for m, y, h in (("m", 5.25, 2), ("h", 7.25, .5))),
        ("o", 7, 5, 3.75, 2, 3, 8.5), ("r", 7, 5.75, 3.5, 2, 1.25, .25)]
    yield "driven_axle", [
        ("l", 0, 6.5, 6.5, 16, 3, 3), ("s", 6, 6, 6, 4, 4, 4),
        *((m, x, y, z, 2, h, d) for x in (3, 11) for m, y, z, h, d in
          (("m", 5, 5, 6, 6), ("h", 11, 6, .5, 4), ("s", 6, 4.5, 4, .5), ("s", 6, 11, 4, .5))),
        ("d", 0, 9.5, 7.5, 2, .25, 1)]
    yield "steel_frame", [
        *(("m", 1, y, z, 14, 1.25, 1.5) for y in (5, 9) for z in (1, 13.5)),
        *(("l", x, y, 2.5, 1.5, 1.25, 11) for x in (1, 13.5) for y in (5, 9)),
        *((m, x, y, z, 1.5, h, 1.5) for x in (1, 13.5) for z in (1, 13.5)
          for m, y, h in (("s", 6.25, 2.75), ("y", 10.25, .25)))]
    yield "linear_actuator", [
        ("o", 3, 5.5, 5.5, 6, 5, 5), ("r", 3, 6, 5.25, 6, .75, .25),
        ("d", 2, 5, 5, 1, 6, 6), ("s", 9, 5, 5, 1, 6, 6),
        ("h", 10, 7, 7, 4, 2, 2), ("m", 0, 6, 7, 2, 4, 2),
        *(("l", 14, 6, z, 2, 4, 1) for z in (6, 9)), ("d", 14.5, 7.5, 5.5, 1, 1, 5)]
    yield "control_assembly", [
        ("s", 1, 5, 3, 14, 1, 10), ("t", 1, 6, 3, 14, 1, 10),
        *(("y", x, 5.5, z, 1, 1, 3) for z in (0, 13) for x in (2, 5, 10, 13)),
        ("d", 3, 7, 5, 6, 1, 6), ("b", 3.5, 8, 5.5, 5, 1.5, 5),
        ("h", 4.5, 9.5, 6.5, 3, .25, 3),
        *((m, 10, 7, z, 3, 1, 1) for m, z in (("a", 5), ("o", 7.5), ("l", 10)))]
    yield "drivetrain_assembly", [
        ("s", 3, 5, 4, 10, 6, 8), ("m", 4, 11, 5, 8, 1, 6),
        ("l", 0, 7, 7, 16, 2, 2), ("o", 2, 5, 4, 1, 6, 8), ("r", 1, 6, 5, 1, 4, 6),
        ("l", 3, 6, 3, 5, 4, 1), ("s", 4, 7, 2.5, 3, 2, .5),
        *(("m", x, 6, 3.5, 1, 5, .5) for x in (8.5, 10.25, 12)),
        *(("d", x, 12, 5, 1, .5, 6) for x in (7, 9, 11))]


# One shared atlas. A small brushed highlight follows the long axis of each machined face.
FINISH = "dsmhlrocybtaguvk"


def atlas():
    rng = Random(3281)
    sheet = Image.new("RGBA", (64, 64))
    for index, key in enumerate(FINISH):
        for y in range(16):
            for x in range(16):
                rough = key in "uv"
                delta = rng.randint(-19, 19) if rough else rng.randint(-5, 5)
                if not rough:
                    delta += {0: 24, 1: 7, 4: 14, 5: 9, 13: -7, 15: -21}.get(y, 0)
                    delta += 15 if x == 0 else -16 if x == 15 else 0
                shade = tuple(max(0, min(255, v+delta)) for v in bytes.fromhex(INK[key]))
                sheet.putpixel((index % 4*16+x, index//4*16+y), shade)
    return sheet


def view(angle, shift, scale):
    return dict(rotation=angle, translation=shift, scale=[scale]*3)


def export(assets, png):
    icons = sprites()
    assets["textures/item/foundry_stock.png"] = png(atlas())
    for name, boxes in parts():
        icon = "exora:item/"+name
        assets[f"textures/item/{name}.png"] = png(icons.pop(name))
        elements = []
        for mat, x, y, z, w, h, d in boxes:
            assert 0 <= x < x+w <= 16 and 5 <= y < y+h <= 13 and 0 <= z < z+d <= 16
            i = FINISH.index(mat)
            u, v = i % 4*4, i//4*4
            faces = {side: dict(texture="#stock", uv=[u, v, u+4, v+4])
                     for side in ("up", "down", "east", "west", "north", "south")}
            elements.append({"from": [x, y, z], "to": [x+w, y+h, z+d], "faces": faces})
        display = dict(ground=view([0, 0, 0], [0, 1, 0], .55), fixed=view([24, 146, 0], [0, 0, 0], .82))
        for hand in ("left", "right"):
            angle = 142 if name in ("drivetrain_assembly", "furnace_slag") else -38
            display["firstperson_"+hand+"hand"] = view([19, angle, 9], [-2.25, 4.65, 0], .36)
            display["thirdperson_"+hand+"hand"] = view([65, 45, 0], [0, 2, 1], .46)
        base = dict(textures=dict(stock="exora:item/foundry_stock", particle=icon), elements=elements, display=display)
        gui = dict(textures=dict(particle=icon, icon=icon), elements=[
            {"from": [0, 0, 8], "to": [16, 16, 8], "faces": dict(south=dict(texture="#icon", uv=[0, 0, 16, 16]))}])
        model = {"loader": "neoforge:separate_transforms", "gui_light": "front", "textures": {"particle": icon},
                 "base": base, "perspectives": {"gui": gui}}
        assets[f"models/item/{name}.json"] = (json.dumps(model, separators=(",", ":"))+"\n").encode()
    assert not icons
