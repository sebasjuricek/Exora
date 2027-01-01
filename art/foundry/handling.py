"""A5 line equipment, in sixteenths. Flow is north (-Z) then right (+X).
The transport collision deck ends at 10. The sample vise and signal are above it.
All moving parts share the origin of their host. Tongue pivot (1.5, 10, 8).
"""
from random import Random
from PIL import Image, ImageDraw
from paint import vary


def surfaces():
    tiles = {}
    rng = Random(5018)

    def sheet(name, tint, size=(32, 32), grain=4):
        img = tiles["line_"+name] = Image.new("RGB", size)
        for y in range(size[1]):
            step = rng.randint(-grain, grain)
            for x in range(size[0]):
                n = step + rng.randint(-5, 5)
                if rng.random() < .024:
                    n += rng.choice([-17, 20])
                img.putpixel((x, y), vary(bytes.fromhex(tint), n))
        return ImageDraw.Draw(img)

    for key, tint in (("frame", "27445a"), ("ink", "162836"), ("keeper", "dc882c"),
                      ("enamel", "d6caad"), ("red", "ba392a"), ("zinc", "899eaa")):
        sheet(key, tint, grain=12 if key == "zinc" else 4)
    gold, white, dark, black = "#ffc16b", "#fff1cb", "#324958", "#101c27"
    silver, gleam, edge = "#7d929e", "#c7d7dc", "#536d7b"

    def bolt(d, x, y):
        d.rectangle((x-1,y-1,x+2,y+2), black)
        d.rectangle((x,y,x+1,y+1), silver)
        d.point((x,y), gleam)

    # Transverse rubber slats. Stitched edges stay continuous at the two drums.
    for key in ("tread", "fork", "turn"):
        d = sheet(key, "303b45")
        for y in range(0, 32, 4):
            d.line((0,y,31,y), "#19242d")
            d.line((1,y+1,30,y+1), "#4b5762")
            for x in (1,29):
                d.line((x,y+1,x,y+2), edge)
        for i in range(7):
            c = white if key != "turn" else edge
            for x in (9+i,22-i):
                d.line((x,8-i,x,10-i), c)
            if key != "tread":
                for y in (9+i,22-i):
                    d.line((22+i,y,24+i,y), gold if key == "turn" else silver)
        if key != "tread":
            d.rectangle((14,13,17,26), "#a5834b" if key=="turn" else edge)
            d.rectangle((18,14,21,17), "#a5834b" if key=="turn" else edge)

    d = sheet("drum", "92a5ae", (32,16), 9)
    for y, col in ((0, dark), (1, edge), (5, gleam), (6, "#e2eddf"), (12, edge), (15,dark)):
        d.line((0,y,31,y), col)
    for x in (1,30):
        d.line((x,0,x,15), dark)
    d = sheet("sill", "344e61", (64,16))
    d.rectangle((0,0,63,1), silver)
    d.rectangle((0,13,63,15), black)
    d.rectangle((13,4,50,10), edge)
    d.rectangle((13,4,50,9), "#172836")
    for x in (5,57):
        d.rectangle((x-4,2,x+5,12), dark, black)
        d.rectangle((x-3,3,x+4,10), edge, silver)
        bolt(d,x,6)
    d = sheet("window", "101f2c", (32,16))
    d.rectangle((0,0,31,15), outline=silver)
    for x in (3,10,17,24):
        d.rectangle((x,2,x+4,13), dark)
        for y in (3,6,11):
            d.rectangle((x+1,y,x+3,y), white if y==6 else silver)
    for key, tint in (("flag","b53322"), ("one","c4751a"), ("stop","ad3123"), ("run","287066")):
        d = sheet(key, tint, (16,16))
        d.rectangle((0,0,15,15), outline=black)
        d.line((1,1,14,1), gold if key=="one" else white)
        if key=="flag":
            d.rectangle((0,0,15,15), dark, black)
            d.rectangle((2,2,13,13), "#a3261b")
            for i in range(7):
                for x in (4+i,10-i):
                    d.rectangle((x,4+i,x+1,5+i), "#ffdab0")
        elif key=="one":
            d.rectangle((7,3,9,12),white)
            d.rectangle((5,4,7,5),white)
            d.rectangle((4,11,12,12),white)
        elif key=="stop":
            for x in (4,9):
                d.rectangle((x,3,x+2,12),white)
        else:
            for i in range(5):
                d.line((5+ i,3+i,5+i,12-i), white)
    d = sheet("paddle", "bb3121")
    d.rectangle((0,0,31,31), outline="#841f17", width=2)
    d.rectangle((2,2,29,29), outline="#f67549")
    for y in range(7,27,5):
        d.rectangle((6,y,25,y+2), "#7c231e")
        d.line((6,y+2,25,y+2), "#ef6843")
    d = sheet("rack", "213847", (32,32))
    d.rectangle((0,0,31,31), outline=black, width=2)
    d.rectangle((2,2,29,29), outline=edge)
    for x in (4,24):
        for y in (4,24):
            d.rectangle((x,y,x+3,y+3), gold)
    d = sheet("panel", "355363")
    d.rectangle((0,0,31,31),outline="#233a49",width=2)
    for x in (4,13,22):
        d.rectangle((x,4,x+5,27),edge)
        d.rectangle((x,4,x+5,25),"#243d4d")
        d.rectangle((x+1,6,x+4,25),"#2d495b")
    for x in (2,28):
        for y in (3,27):
            bolt(d,x,y)
    d = sheet("track", "172637", (32,16))
    for i in range(8):
        d.rectangle((4*i+1,2,4*i+3,13),edge)
    tiles["line_lid"] = tiles["line_one"].transpose(Image.Transpose.ROTATE_180)
    return tiles


def export(model, put):
    def variants(name, reserve=False):
        states = {}
        for i, face in enumerate(("north","east","south","west")):
            for lit in (False,True):
                for keep in ((False, True) if reserve else (False,)):
                    state = f"facing={face},lit={str(lit).lower()}"
                    if reserve:
                        state += ",reserved="+str(keep).lower()
                    suffix = ("_keep" if keep else "") + ("_on" if lit else "")
                    states[state] = dict(model="exora:block/"+name+suffix, y=90*i)
        put("blockstates/"+name, dict(variants=states))
        put("models/item/"+name, dict(parent="exora:block/"+name))

    # Bake the parked arm into straight states and the inventory model.
    tongue = [("line_keeper",1,10.375,.625,1,1.125,6.875),
              ("line_enamel",1,11.5,1.5,1,.25,5.5),
              ("line_ink",1,11.5,.625,1,.25,.875)]
    for gate in (False, True):
        name = "filter_gate" if gate else "belt_conveyor"
        # A single pair of pedestal castings. The drums are lower than the belt at the seam.
        bed = [("line_ink", 1.5,4.5,1.75,13,2.5,12.5),
               ("belt", 1.5,7,1.5,13,3,13,{"up":"lane"}),
               *[("line_zinc",1.5,7.25,z,13,2.5,1.5,{"up":"line_drum","north":"line_drum","south":"line_drum"})
                 for z in (0,14.5)]]
        for x in (0,14.5):
            bed.extend([("line_ink",x,0,3,1.5,.875,10),
                        ("line_frame",x, .875,5,1.5,5.375,6),
                        ("line_zinc",x+.25,1.75,4.75,1,3.5,.25)])
            if not gate or x==0:
                bed.extend([("line_frame",x,6.25,.125,1.5,3.375,15.75,{"west":"line_sill","east":"line_sill"}),
                            ("line_zinc",x,9.625,.125,1.5,.375,15.75)])
            else:
                bed.extend([("line_frame",x,6.25,.125,1.5,1,15.75),
                            ("line_zinc",x,7.25,2,1.5,2.5,12,{"up":"line_drum","east":"line_drum"}),
                            ("line_keeper",x,7.25,.125,1.5,2.75,1.875),
                            ("line_keeper",x,7.25,14,1.5,2.75,1.875)])
        bed.extend([("indicator",0,5.375,1,1.5,.875,3), ("indicator",14.5,5.375,1,1.5,.875,3)])
        if gate:
            # A raised corner vise for the reference sample, clear of both discharge paths.
            bed.extend([("line_keeper",.125,10,10.75,1.25,3.625,4.25),
                        ("line_ink",.125,13.625,10.5,4.5,1,5,{"up":"line_rack"}),
                        ("line_keeper",.125,14.625,10.5,4.5,.5,.375),
                        ("line_keeper",.125,14.625,15.125,4.5,.5,.375),
                        ("line_frame",.5,10,7,2,1,2),
                        ("line_zinc",.875,11,7.375,1.25,1,1.25)])
        for lit in (False,True):
            deck = "line_turn" if lit else "line_fork"
            model(name+("_on" if lit else ""), bed + (tongue if gate and not lit else []),
                  lane=deck if gate else "line_tread",
                  indicator="signal" if lit else "oxide")
        variants(name)

    # Plate, cursor and signal never own inventory. Pivots match ConveyorRenderer.
    model("conveyor_cleat", [("line_zinc",4,10.03125,7,8,.21875,2),
                            ("line_ink",4,10.03125,11.5,8,.21875,1,{"up":"line_track"})])
    model("line_units", [("signal",4,10.25,11.625,1,.125,.75)])
    model("line_tongue", tongue)
    model("line_brake", [("line_zinc",13.875,9.75,1.125,.875,3,.875),
                         ("line_red",12.75,12.75,.875,3.125,3.125,1.375,
                          {k:"line_flag" for k in ("north","south")})])

    # The broad lamp always means full. The keeper straps down the lid independently.
    for keep in (False,True):
        crate = [("line_panel",.5,1,.5,15,12,15), ("line_ink",0,0,0,16,1,16),
                 ("line_frame",0,13,0,16,2,16), ("line_panel",1,15,1,14,.75,14),
                 ("line_keeper",2,8,0,12,.875,.5), ("line_keeper",2,8,15.5,12,.875,.5),
                 ("line_zinc",6,11,0,4,2,.5), ("indicator",5,9.5,0,6,.875,.5),
                 ("line_frame",6,3,0,4,4,.5,{"north":"plate4"})]
        for x in (0,14):
            for z in (0,14):
                crate.append(("line_zinc",x,1,z,2,12,2))
        for x in (2,12):
            crate.append(("line_keeper",x,15,0,2,1,16))
        if keep:
            crate.extend([("line_keeper",6,15,0,4,1,5,{"up":"line_lid"}),
                          ("line_keeper",6.75,10.75,0,2.5,2.25,.5,{"north":"line_one"})])
            crate.pop(6)
        base = "buffer_crate"+("_keep" if keep else "")
        model(base,crate,indicator="rim")
        put("models/block/"+base+"_on", dict(parent="exora:block/"+base,
                                              textures=dict(indicator="exora:block/foundry/alarm")))
    variants("buffer_crate",True)

    # A local mechanical stop. A side tally, two cast guards and a latched red paddle.
    for stop in (False,True):
        case = [("line_ink",0,0,0,16,1.5,16),
                ("line_frame",.5,1.5,.5,15,3,15),
                ("line_enamel",1,4.5,1,14,4,14),
                ("line_ink",1.5,8.5,2,13,.5,9),
                ("line_frame",1.5,4,11,13,6.5,4.5),
                ("line_zinc",4,4.75,.5,8,3,.5,{"north":"line_window"}),
                ("line_enamel",3,10.5,11.5,10,.5,3.5,{"up":"line_window"}),
                ("line_frame",6.5,1.5,0,3,3,.5,{"north":"plate5"})]
        for x in (1,13):
            case.extend([("line_keeper",x,8.5,1,2,4.5,10),
                         ("line_enamel",x,13,1,2,.5,10),
                         ("line_ink",x,4.75,.75,2,3,.25,{"north":"line_stop" if stop else "line_run"})])
        y = 9.375 if stop else 11.75
        case.extend([("line_zinc",6.5,9,4.5,3,y-9,3),
                     ("line_red",4,y,3,8,1.25,6),
                     ("line_red",4.5,y+1.25,3.5,7,.375,5,{"up":"line_stop" if stop else "line_paddle"})])
        if stop:
            case.extend([("line_zinc",13.25,10.5,12.875,.875,2,.875),
                         ("line_red",10,12.5,12.5,6,3.5,1.625,
                          {k:"line_stop" for k in ("north","south","east","west","up")})])
        else:
            case.append(("line_frame",13,10.5,11.5,1.5,.5,3.5,{"up":"line_run"}))
        model("industrial_controller"+("_on" if stop else ""),case)
    variants("industrial_controller")
