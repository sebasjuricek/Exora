"""A2. Twelve-cell refractory furnace. North is the aisle. Model units are 1/16 m."""
from random import Random

from PIL import Image, ImageDraw

from paint import vary


def surfaces():
    rng = Random(411)
    tiles = {}
    for key, base in (("cast", "303942"), ("jack", "596470"), ("enamel", "c8632b"),
                      ("lining", "bc8159"), ("banding", "392822"), ("sand", "e4b274")):
        image = tiles[key] = Image.new("RGB", (32, 32))
        for y in range(32):
            mark = rng.randint(-5, 5)
            for x in range(32):
                shade = rng.randint(-9, 9) + mark
                if key in ("lining", "sand"):
                    shade += rng.randint(-13, 13)
                    if rng.random() < .05:
                        shade -= 34
                else:
                    if y % 16 == 0:
                        shade += 28
                    if y % 16 == 15:
                        shade -= 20
                    if rng.random() < .027:
                        shade += 22
                image.putpixel((x, y), vary(bytes.fromhex(base), shade))

    # Five offset courses, chipped edges and a soot fall under the retaining rail.
    wall = tiles["kiln"] = Image.new("RGB", (32, 32), "#382829")
    d = ImageDraw.Draw(wall)
    for j in range(6):
        y = j*6
        for x in range(-6 if j % 2 else 0, 32, 12):
            base = bytes.fromhex(rng.choice(("9e5640", "ac6041", "914b37", "b36848", "9d513e")))
            for a in range(11):
                for b in range(5):
                    n = rng.randint(-9,9) + (27 if b == 0 else -19 if b == 4 else 0)
                    if a == 0:
                        n += 15
                    if a == 10:
                        n -= 13
                    if y+b < 6:
                        n -= (6-b)*7
                    d.point((x+a,y+b), vary(base,n))
            d.point((x+1,y+1), "#df9461")
    # Glowing bed behind the reveal. Quarter-bright embers on a stopped batch.
    for key, stops in (("ember", ["391e20","5e2821","833729","b75226","df7634"]),
                       ("soak", ["681e18","ab3817","e35b16","ff9e26","ffe37a"]),
                       ("bath", ["ad3113","f95d0b","ff9c18","ffdb4b","fff4ad"])):
        face = tiles[key] = Image.new("RGB",(32,32))
        for y in range(32):
            for x in range(32):
                k = 4 - int((abs(x-15.5)*.42 + abs(y-21)*.8 + rng.uniform(-1.8,1.8))/4)
                if y > 25:
                    k += 1
                if y < 18 and x % 7 in (0,1):
                    k -= 1
                face.putpixel((x,y), tuple(bytes.fromhex(stops[max(0,min(4,k))])))
        d = ImageDraw.Draw(face)
        for _ in range(17):
            x,y = rng.randrange(30),rng.randrange(18,31)
            d.line((x,y,x+rng.randrange(1,4),y), "#"+rng.choice(stops[2:]))
    for key, glyph, shade in (("tray_a","01110100011000111111100011000110001","#a0f0da"),
                              ("tray_b","11110100011000111110100011000111110","#ffd281"),
                              ("fault","00100011100111000100001000000001000","#ff7846"),
                              ("ready","00000000000000100010101000100000000","#a0f0da")):
        tile = tiles[key] = Image.new("RGB",(11,11),"#111b23")
        d = ImageDraw.Draw(tile)
        d.rectangle((0,0,10,10),outline="#627078")
        for j,p in enumerate(glyph):
            if p == "1":
                d.point((j%5+3,j//5+2),shade)
        tiles[key] = tile.resize((32,32),Image.Resampling.NEAREST)
    shutter = tiles["shutter"] = Image.new("RGB",(32,32),"#181d26")
    d = ImageDraw.Draw(shutter)
    for y in range(2,32,5):
        d.rectangle((1,y,30,y+2),fill="#34373b")
        d.line((2,y,29,y),"#55575b")
    return tiles


def structure(block, model):
    # Recess faces without punching a hole through the assembly. Plated ends face the roof and floor.
    casing = [("kiln", .5, 1, .5, 15, 14, 15),
              ("cast", 0, 0, 0, 16, 1, 16), ("cast", 0, 15, 0, 16, 1, 16)]
    for x in (0,14.75):
        for z in (0,14.75):
            casing.append(("gun", x, 1, z, 1.25, 14, 1.25))
    for y in (1,14.25):
        casing.append(("jack", .25, y, .25, 15.5, .75, 15.5))
    block("refractory_casing",casing,facing=False)
    # The side cheeks carry the crown rail straight across fittings.
    body = [("kiln",0,1,5,16,14,11), ("cast",0,0,0,16,1,16), ("cast",0,15,0,16,1,16),
            ("cast",0,1,1,1.5,14,4), ("cast",14.5,1,1,1.5,14,4),
            ("gun",0,1,0,1.5,14,1), ("gun",14.5,1,0,1.5,14,1),
            ("jack",1.5,14,.25,13,1,4.75), ("jack",1.5,1,.25,13,.75,4.75)]
    # Splayed firebrick jambs and stepped arch behind the sliding iron screen.
    mouth = [("shadow",1.5,1.75,4.5,13,12.25,.5), ("banding",1.5,2,1.25,13,1.25,3.25),
             ("lining",2.5,3.25,1,11,.75,3.5), ("steel",2,2.5,.25,12,.75,1),
             ("cast",3,1,.125,10,1.5,1.125), ("vent",5,1.25,0,6,1,.125,{"north":"vent"}),
             ("lining",5,10.75,2,6,1.5,2.5), ("lining",6,12.25,2,4,1.75,2.5),
             ("cast",1.5,12.5,.75,13,1.5,1.25),
             ("cast",6.5,12,0,3,3,.75,{"north":"socket"}),
             ("throat",3,4,4.25,10,6.75,.25,{"north":"throat"})]
    for left in (True,False):
        def side(mat,x,y,z,w,h,d):
            mouth.append((mat,x if left else 16-x-w,y,z,w,h,d))
        side("lining",1.5,3.25,2,1.5,8.75,2.5)
        side("sand",3,9.25,2,1,3,2.25)
        side("lining",4,10,2,1,2.5,2.25)
        side("cast",1.5,4,1,1.25,8.5,1)
        side("steel",1.75,4,.5,.5,8.5,.5)
        side("enamel",1.5,4,0,1.25,1.25,1)
        side("enamel",1.5,10.75,0,1.25,1.25,1)
    block("furnace_controller",body+mouth,lights=dict(throat=("shutter","heat")))

    # A hinged firebox with two knuckles, a draw latch and separate ash pan.
    block("fuel_hatch",body+[
        ("brick",1.5,1.75,3.75,13,12.25,1.25), ("banding",2,4.25,2.75,12,9,1),
        ("enamel",2.5,4.75,1.75,11,8,1), ("cast",3.25,5.5,1,9.5,6.5,.75),
        ("cast",5,5.75,.75,6,6,.25,{"north":"flame"}),
        ("cast",2,2,1.25,12,2,2.5), ("jack",4,2.5,.75,8,.5,.5),
        ("cast",2,7,.5,2,3,1.75), ("steel",1.5,8,0,3,.75,.5),
        ("enamel",2,7.75,.125,.75,1.25,.5),
        ("cast",11.25,2.25,.5,2.5,2.5,.75,{"north":"plate1"})]
        + [(m,11.5,y,z,3,h,depth) for y in (5.5,10) for m,z,h,depth in
           (("jack",.5,1.5,1.25),("steel",.125,1,.375))])
    # The single item ID is a closed blind until its controller identifies a loaded fitting.
    block("item_port",body+[
        ("cast",1.5,1.75,4.25,13,12.25,.75,{"north":"shutter"}),
        ("cast",1.5,1.75,1.25,1,12.25,3), ("cast",13.5,1.75,1.25,1,12.25,3),
        ("cast",2.5,13,1.25,11,1,3), ("cast",2.5,1.75,1.25,11,.5,3),
        ("enamel",1.5,11,.5,1,3,.75), ("enamel",13.5,11,.5,1,3,.75)])
    model("charge_return",[
        ("shadow",2.5,2.25,4,11,10.75,.25),
        ("jack",2.5,8,1.5,11,.75,2.5), ("cast",2.5,7,.5,11,1,3.5),
        ("enamel",2.5,7,0,11,1,.5), ("jack",7.5,8.75,1.5,1,4.25,2.5),
        ("cast",3.5,9,3.9,3.5,3.5,.1,{"north":"in"}),
        ("cast",9,9,3.9,3.5,3.5,.1,{"north":"in"}),
        ("cast",2.5,2.25,.5,11,1.25,3.5), ("cast",10,3.5,.25,3.5,3.5,1,{"north":"tray_a"}),
        ("jack",2.5,3.5,.5,.75,3.5,3.5), ("jack",9.25,3.5,.5,.75,3.5,3.5)]
        + [("steel",3.25,3.5,z,6,.625,.625) for z in (.25,1.5,2.75)])
    model("slag_spout",[
        ("banding",2.5,2.25,3.75,11,10.75,.5), ("lining",3.5,6,3,9,5,1),
        ("shadow",4.5,7,2.75,7,3,.25), ("cast",6.25,9.5,.75,3.5,3.5,2.25,{"north":"tray_b"}),
        ("lining",4,6,1.5,8,1,1.5), ("lining",4,5,0,8,1,2.5),
        ("enamel",4,4,.25,8,1,2.5), ("cast",5,2.25,1.25,6,1.75,2.5)]
        + [("cast",x,4,0,1.25,5,3.75) for x in (2.75,12)])
    # Controller-owned draft hood and inspection shield. Offset toward the aisle by the renderer.
    model("draft_hood",[
        ("cast",.5,0,0,15,2,3), ("jack",1,2,.25,14,1,2.75),
        ("cast",2,3,.5,12,2,2.5), ("cast",3,5,.75,10,2,2.25),
        ("enamel",3,6,.5,10,1,.25), ("shadow",4,7,1,8,6.5,2),
        ("jack",3.5,13.5,.5,9,1.5,2.5), ("cast",3,15,.25,10,1,2.75)]
        + [("jack",4,y,.5,8,.5,.5) for y in (7,8.5,10,11.5)]
        + [("steel",x,7,.5,.75,6.5,1) for x in (3.5,11.75)])
    model("fire_door",[
        ("cast",2.75,4.5,.625,10.5,6.75,1), ("jack",3.25,5,.375,9.5,5.75,.25),
        ("cast",4,5.75,.25,8,4.25,.125), ("enamel",3,4.5,0,10,1.25,.625),
        ("steel",6.25,7,0,3.5,1,.25), ("enamel",7,8,0,2,1.25,.25)]
        + [("gun",x,5.75,0,1,4.25,.25) for x in (4.25,10.75)])
    for name in ("soak","bath","ember"):
        # Fire reflected from the sill and four raised, separated lengths of hot stock.
        bed = [(name,3,4,4.125,10,6.75,.125,{"north":name}),
               (name,3,4,1.625,10,.25,2.5)]
        edge = "ember" if name == "ember" else "soak"
        for x in (3.5,5.875,8.25,10.625):
            bed.append((edge,x,4.25,1.375,1.875,.75,2.625))
            bed.append((name,x+.25,5,1.625,1.375,.25,2.375))
        model("fire_"+name,bed)
    for state in ("fault","ready"):
        model("heat_"+state,[("cast",.5,1,0,2.5,2.5,.75,{"north":state})])
