"""B6 split casing. Axial coordinates in pixels, +X is operator left. Bearing axis (Y29, Z22)."""
from math import cos, radians, sin

from PIL import ImageDraw
from gas_house import cell
from paint import P, grain, vary

PLAN = ("E##C##F/#######/###1###", "#######/###R###/#######", ".#####./#######/.#####.", "......./.#####./.......")


def instruments(tile):
    # Porcelain faces and stamped terminal IDs stay legible with the color removed.
    for mark in ("e", "f"):
        im = grain("rim")
        g = ImageDraw.Draw(im)
        g.rectangle((2, 2, 29, 29), outline=P["alloy"], width=2)
        for y in ([7, 14, 22] if mark == "e" else [7, 14]):
            g.rectangle((9, y, 20 if y == 14 else 23, y + 3), P["ceramic"])
        g.rectangle((9, 7, 12, 25), P["ceramic"])
        tile("feeder_" + mark, im)
    im = grain("gun")
    g = ImageDraw.Draw(im)
    g.ellipse((0, 0, 31, 31), fill=P["rim"], outline=P["steel"], width=2)
    g.ellipse((3, 3, 28, 28), fill=P["ceramic"])
    for a in range(-60, 61, 10):
        def point(r):
            return round(15.5 + sin(radians(a)) * r), round(18 - cos(radians(a)) * r)
        g.line((point(9 if a % 30 == 0 else 11), point(13)), P["oxide" if a >= 40 else "gun"], 2)
    g.rectangle((11, 22, 20, 23), P["alloy"])
    tile("alternator_dial", im)
    im = grain("shadow")
    g = ImageDraw.Draw(im)
    for y in range(0, 32, 4):
        g.line((0, y, 31, y), P["alloy"])
        g.line((0, y + 1, 31, y + 1), P["gun"])
    for x in (2, 15, 28):
        g.rectangle((x, 0, x + 1, 31), P["rim"])
        for y in (2, 28):
            g.rectangle((x, y, x + 1, y + 1), P["steel"])
    tile("intake_grille", im)
    im = grain("alloy")
    g = ImageDraw.Draw(im)
    for x in (0, 16):
        g.line((x, 0, x, 31), vary(P["rim"], 10))
        g.line((x + 1, 0, x + 1, 31), P["steel"])
        for y in range(1, 32, 6):
            g.line((x, y, x + 1, y), P["gun"])
    tile("shell_seam", im)


def axial(a, x, width, radius, mat, cut=False):
    # Stepped circular section clipped behind the inspection window.
    for lo, hi, depth in ((-1, -.84, .36), (-.84, -.58, .72), (-.58, -.29, .93),
                          (-.29, .29, 1), (.29, .58, .93), (.58, .84, .72), (.84, 1, .36)):
        back = radius * depth
        front = -11 if cut and lo >= -.58 and hi <= .58 else back
        a.append((mat, x, 29 + radius * lo, 22 - front, width, radius * (hi - lo), front + back))


def casing():
    a = [
        ("rim", -48, 0, 1, 112, 3, 46),
        ("weld", -48, 3, 2, 112, 9, 44),
        ("gun", -48, 11, 1, 112, 2, 46),
        ("steel", -48, 13, 1, 112, 1, 46),
        ("orange", -48, 3, 1, 112, 1, 1),
        ("oxide", -48, 3, 46, 112, 1, 1),
        ("shadow", -11, 17, 33, 38, 24, 4),
        ("alloy", -13, 13, 12, 42, 5, 24),
    ]
    for j in range(-3, 4):
        x = 16 * j
        for z in (1, 45):
            a.extend([("gun", x + 1, 2, z, 2, 10, 2),
                      ("steel", x + 1.3, 9, z - .3, 1.4, 1.4, 2.6)])
            if abs(j) in (1, 2):
                a.append(("rim", x + 4, 5, z + .2, 11, 5, 1.6, {"north": "intake_grille", "south": "intake_grille"}))
    axial(a, -11, 38, 18, "shell_seam", True)
    for s in (1, -1):
        # Mirror the two end bells about the center of C.
        def span(x, w):
            return 8 + x if s == 1 else 8 - x - w

        def box(m, x, y, z, w, h, d, *faces):
            a.append((m, span(x, w), y, z, w, h, d, *faces))

        def ring(x, w, r, m):
            axial(a, span(x, w), w, r, m)

        for x, w, radius, mat in [(19, 10, 18, "shell_seam"), (19, 2, 19, "steel"),
                                   (21, 1, 18.6, "rim"), (26, 3, 19, "gun"), (28, 1, 19.2, "orange"),
                                   (29, 2, 16, "bright"), (31, 2, 13, "rim"), (33, 17, 12, "gun"),
                                   (50, 2, 13, "steel"), (52, 2, 11, "rim"), (54, 1, 9, "alloy")]:
            ring(x, w, radius, mat)
        for x in (34, 37, 40, 43, 46, 49):
            ring(x, 1, 13, "alloy")
        box("rim", 55, 23, 16, .8, 12, 12, {"east" if s == 1 else "west": "fan_cover"})
        # Insulated bus stubs, terminal cabinet and analog output scale.
        box("rim", 36, 13, 7, 17, 10, 25)
        for x in (38, 46):
            box("ceramic", x, 20, 5, 4, 9, 6)
            for y in (23, 26):
                box("steel", x - .5, y, 4, 5, 1, 7)
            box("oxide", x + 1, 28, 6, 2, 3, 7)
        box("gun", 37, 13, 2, 17, 13, 6)
        box("steel", 38, 15, 1.5, 15, 10, 1)
        box("gun", 39, 15, .9, 13, 10, 1)
        box("rim", 40, 15.5, .4, 10, 10, 1, {"north": "alternator_dial"})
        box("orange", 37, 26, 1.5, 17, 1.25, 5)
        box("gun", 39, 27, 2, 13, 1, 4)
        box("rim", 38, 14, 35, 15, 11, 9, {"south": "intake_grille"})
        # Split line with through-bolts, jack feet and high pressure return.
        for z in (2.3, 39):
            box("rim", 19, 27, z, 10, 3, 3.5)
            box("bright", 19, 28.5, z - .3, 10, .7, 4)
            for x in (20, 25):
                box("gun", x, 30, z, 2, 1.5, 2)
        for z in (4, 35):
            box("alloy", 29, 14, z, 7, 16, 5)
            box("steel", 30, 14, z - .4, 1, 16, 6)
            box("gun", 28, 14, z - 1, 9, 2, 7)
        box("bright", 31, 28, 7, 4, 14, 4)
        box("bright", 31, 40, 9, 4, 4, 13)
        for y in (29, 37):
            box("rim", 30, y, 6, 6, 2, 6)
            box("orange", 30, y + 1, 5.9, 6, .65, 6.2)
        box("alloy", 30, 41, 18, 6, 14, 7)
        box("gun", 29, 49, 17, 8, 2, 9)
        box("bright", 18, 53, 19, 17, 4, 5)
        box("gun", 24, 52, 18, 3, 6, 7)
        # Access doors on the far side.
        box("weld", 7, 14, 37, 19, 21, 6)
        box("rim", 9, 17, 43, 15, 14, 1, {"south": "intake_grille"})
        box("orange", 11, 32, 43, 11, 1, 1)
        box("gun", 4, 40, 11, 12, 6, 20)
        box("gun", 5, 45, 17, 13, 11, 13, {"north": "intake_grille", "south": "intake_grille"})
        box("steel", 4, 55, 16.5, 15, 1.5, 14)
        box("rim", 5, 56, 17, 13, 4, 13, {"up": "intake_grille"})
        box("orange", 4, 57, 16.7, 15, 1, 13.6)
    # Long split inspection bay, rails set outside the swept diameter.
    for y in (16, 39):
        a += [("gun", -13, y, 2, 42, 3, 14),
              ("steel", -13, y + 2, 1.6, 42, .7, 3),
              ("orange", -13, y + .2, 1.5, 42, 1.3, 1)]
    for x in (-12, -5, 7.5, 20, 27):
        a += [("alloy", x, 18, 2, 1.2, 22, 1.7), ("edge", x, 18, 1.8, .45, 22, .5)]
        for y in (17, 40):
            a.append(("gun", x - .3, y, 1.2, 1.8, 1.8, 1))
    for y in (21, 36):
        a.append(("orange", -12, y, 1, 40, 1, 1))
    a += [("gun", -6, 13, 39, 28, 3, 7),
          ("bright", 5, 11, 36, 6, 26, 8), ("gun", 3, 15, 35, 10, 3, 10),
          ("steel", 4, 33, 32, 8, 6, 12), ("rim", 3, 32, 37, 10, 8, 3),
          ("gun", -3, 44, 17, 22, 9, 13), ("alloy", 2, 53, 18, 12, 5, 11),
          ("steel", -14, 59, 17, 44, 2, 13), ("rim", -13, 61, 18, 42, 1, 11),
          ("gun", 1, 3, .7, 14, 11, 3), ("alloy", 2, 4, .35, 12, 8, 1),
          ("orange", 2, 12, .15, 12, 1, 1), ("rim", 2.5, 5, .1, 5, 6, 1, {"north": "meter"}),
          ("rim", 8, 5, .05, 5, 4, 1, {"north": "label"})]
    for x in (-11, 1, 17):
        a.append(("shadow", x, 62, 19, 10, .5, 9, {"up": "intake_grille"}))
    return a


def rotor():
    # Local axis X. Four staggered wheels and two permanent carbon journals.
    a = [("bright", -12, -2, -2, 40, 4, 4), ("edge", -11, .3, -2.2, 38, .7, .5)]
    for x in (-10, 22):
        a += [("graphite", x, -4, -4, 4, 8, 8), ("steel", x + 1, -4.3, -4.3, 1, 8.6, 8.6)]
    for n, x in enumerate((-5.5, 2, 10, 17.5)):
        a += [("alloy", x, -3, -3, 4, 6, 6), ("orange", x + 1, -3.2, -3.2, 1, 6.4, 6.4)]
        for sign in (-1, 1):
            # Offset the vane tips tangentially. Alternating wheel orientation breaks up the reflection.
            tip = sign if n % 2 else -sign
            a += [("bright", x, 2 if sign > 0 else -8, -1.2, 3, 6, 2.4),
                  ("steel", x + 1, 6 if sign > 0 else -9, -.7 if tip > 0 else -3, 3, 3, 3.7),
                  ("alloy", x + 1, -1, 2 if sign > 0 else -8, 3, 2, 6),
                  ("edge", x, -3 if tip > 0 else -.7, 6 if sign > 0 else -9, 3, 3.7, 3)]
    return a


def district(mesh, item, block, tile, sections):
    instruments(tile)
    master = casing()
    for y, layer in enumerate(PLAN):
        for z, row in enumerate(layer.split("/")):
            for x, mark in enumerate(row):
                if mark == ".":
                    continue
                pieces = cell(master, ((3 - x) * 16, 16 * y, 16 * z))
                assert pieces, (x, y, z)
                if mark == "C":
                    block("gas_turbine_hall", pieces)
                    continue
                if mark in "EF":
                    pieces += [
                        ("rim", 1, 1, .9, 14, 12, 3), ("ceramic", 4, 3, .5, 9, 9, 1),
                        ("rim", 5, 4, 0, 7, 7, 1, {"north": "bolt"}),
                        ("gun", .5, 7, 0, 4, 5, 1, {"north": "feeder_" + mark.lower()}),
                        ("orange", 13, 3, .4, 1.5, 9, 2),
                        ("ceramic", 5, 1, .45, 2, 1, 1), ("ceramic", 9, 1, .45, 2, 1, 1),
                    ]
                if mark == "1":
                    pieces += [
                        ("rim", 1, 1, 11, 14, 13, 4), ("steel", 2, 2, 14, 12, 11, 1),
                        ("gun", 3, 3, 14.6, 10, 9, 1), ("rim", 4, 4, 15, 8, 7, 1, {"south": "industrial_gas"}),
                        ("ceramic", 5, 12, 14.8, 6, 2, 1, {"south": "inlet"}),
                    ]
                key = {"#": f"{x}{y}{z}", "1": "in", "R": "rotor"}.get(mark, mark.lower())
                sections["turbine_" + key] = pieces
    mesh("turbine_shaft", rotor())
    mesh("alternator_hand", [("oxide", 7.72, 7.5, 0, .56, 4, .4), ("gun", 7.3, 7.3, -.2, 1.4, 1.4, .6)])
    mesh("line_open", [("orange", 0, 0, 0, 7, 1.5, .6), ("rim", 1, .5, -.2, 5, .5, .4)])
    # The loose rotor has its own bearing stand and aisle notch.
    loose = [("bright", 0, 7, 7, 16, 3, 3), ("gun", 0, 0, 2, 16, 2, 12), ("orange", 6, 0, 1, 4, 2, 2)]
    for x in (1, 13):
        loose += [("alloy", x, 1, 5, 2, 8, 7), ("graphite", x, 6, 6, 2, 5, 5)]
    for x in (4, 7, 10):
        loose += [("steel", x, 3, 4, 2, 11, 9), ("bright", x, 4, 3, 2, 9, 11),
                  ("gun", x, 7, 2.8, 2, 3, 1)]
    mesh("spare_rotor", loose)
    item("turbine_rotor", "spare_rotor")
    icon = [("rim", 0, 0, 2, 16, 3, 12), ("gun", 2, 3, 3, 12, 8, 10),
            ("orange", 1, 3, 1, 14, 1, 1), ("rim", 4, 5, 2, 8, 4, 3),
            ("alloy", 3, 10, 4, 10, 2, 8), ("steel", 4, 12, 5, 8, 1, 5)]
    for x in (0, 12):
        icon += [("alloy", x, 4, 2, 4, 5, 11), ("steel", x, 4, 1, 4, 4, 1, {"north": "alternator_dial"})]
    for x in (5, 7, 9):
        icon.append(("bright", x, 5, 1.6, 1, 4, 1))
    mesh("hall_icon", icon)
    item("gas_turbine_hall", "hall_icon")
    block("reserve_relay", [
        ("rim", 3, 2, 4, 10, 12, 10), ("gun", 3, 2, 3, 10, 12, 2),
        ("alloy", 3, 13, 3, 10, 1, 11), ("steel", 4, 4, 2.8, 8, 8, 1),
        ("shadow", 5, 5, 2.5, 6, 6, 1), ("orange", 4, 12, 2.6, 8, .8, 1),
        ("ceramic", 5, 4, 13, 6, 8, 3, {"south": "bolt"}),
        ("ceramic", 5, 14, 7, 2, 1, 4), ("ceramic", 9, 14, 7, 2, 1, 4),
        ("oxide", 6, 2, .5, 4, 2, 5),
    ])
    mesh("call_flag", [("orange", 5, 5, 2.2, 6, 2, 1), ("ceramic", 6, 5.6, 2, 4, .8, 1)])
    mesh("call_lamp", [("signal", 6, 2.3, .35, 4, 1.4, .5)])
