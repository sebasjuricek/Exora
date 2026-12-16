"""Conversion Works. Dimensions in sixteenths, unrotated controller at (0,0,0)."""

from PIL import Image, ImageDraw
from gas_house import cell, vessel
from paint import P, grain, vary

PLANS = {"CONVERTER": ["1C2#/##A#", "####/####", ".##./.##."], "DIESEL": ["1#C#E/#####", "#####/#####", ".###./.###."]}


def barrel(a, x, y, z, r, depth, mat):
    # Stepped concentric jackets. The bore runs along Z.
    for lo, hi, reach in [(-1, -0.8, 0.45), (-0.8, -0.45, 0.8), (-0.45, 0.45, 1), (0.45, 0.8, 0.8), (0.8, 1, 0.45)]:
        a.append((mat, x - r * reach, y + r * lo, z, 2 * r * reach, (hi - lo) * r, depth))


def deck(end):
    span = end + 32
    a = [
        ("rim", -32, 0, 1, span, 3, 30),
        ("weld", -32, 3, 2, span, 9, 28),
        ("steel", -32, 12, 2, span, 1, 28),
        ("orange", -32, 3, 1, span, 1, 1),
        ("gun", -32, 4, 1, span, 8, 1, {"north": "vent"}),
        ("gun", -32, 4, 30, span, 7, 1, {"south": "vent"}),
        ("oxide", -32, 3, 30, span, 1, 1),
    ]
    for x in range(-32, end, 16):
        for z in (1, 28):
            a += [
                ("gun", x + 1, 0, z, 3, 12, 3),
                ("steel", x + 1.5, 4, z - 0.3, 2, 2, 3.6),
                ("steel", x + 1.5, 10, z - 0.3, 2, 2, 3.6),
            ]
    # Recessed lamp strip and porcelain dial.
    a += [
        ("rim", 1, 2, 0.6, 14, 12, 4),
        ("gun", 2, 3, 0.32, 12, 10, 1),
        ("orange", 2, 11.5, 0.1, 12, 1, 1),
        ("steel", 2.5, 4, 0.08, 5, 6, 1, {"north": "meter"}),
        ("alloy", 8, 4, 0.06, 5, 4, 1, {"north": "label"}),
    ]
    return a


def converter():
    a = deck(32)
    for sign in (-1, 1):
        x = sign * 16
        barrel(a, x, 18, 4, 12, 24, "weld")
        for z in (4, 23):
            barrel(a, x, 18, z, 13, 3, "steel")
            barrel(a, x, 18, z + 1, 13.4, 1, "alloy")
        for z, step in [(4, -1), (28, 1)]:
            for rad, m in [(11, "gun"), (9, "orange"), (7.5, "rim"), (6, "alloy")]:
                barrel(a, x, 18, z + min(0, step) * 0.85, rad, 0.85, m)
                z += step * 0.85
        a += [("rim", x - 4, 16, 0.3, 8, 5, 1, {"north": "vent"}), ("steel", x - 2, 21, 0.32, 4, 1, 1)]
        for dx, dy in [(-8, 0), (8, 0), (0, 8), (-6, 6), (6, 6)]:
            a.append(("edge", x + dx - 1, 18 + dy - 1, 1.65, 2, 2, 1))
        # Clamped crossover risers, short and tall branches offset fore/aft.
        for z, top in [(10, 37), (22, 44)]:
            cx = sign * 11
            for y, h, r, m in [
                (26, 5, 5, "gun"),
                (31, 2, 5, "steel"),
                (33, top - 33, 3, "bright"),
                (top - 3, 2, 4, "oxide"),
                (top - 1, 3, 4, "alloy"),
            ]:
                vessel(a, cx, z, y, h, r, m)
        for z in (8, 21):
            a += [("gun", sign * 29 - 2, 10, z, 4, 14, 3), ("orange", sign * 29 - 2, 22, z, 4, 2, 3)]
    for z, y in [(10, 37), (22, 44)]:
        a += [
            ("bright", -11, y - 2, z - 2, 22, 4, 4),
            ("gun", -4, y - 3, z - 3, 8, 6, 6),
            ("orange", -1, y - 3.4, z - 3.4, 2, 6.8, 6.8),
        ]
    a += [
        ("gun", -4, 12, 4, 8, 17, 24),
        ("alloy", -3, 25, 6, 6, 12, 6),
        ("rim", -5, 14, 1, 10, 9, 4, {"north": "stripe"}),
        ("gun", -14, 1, 28, 12, 5, 4),
        ("shadow", -12, 0, 29, 8, 4, 3, {"south": "vent"}),
    ]
    barrel(a, 0, 25, 1, 7, 4, "rim")
    return a


def diesel():
    a = deck(48)
    # Paired finned end bells, insulated ribs, axle bosses and a deep central crankcase.
    for x in (-22, 38):
        barrel(a, x, 21, 3, 9, 26, "gun")
        for z in range(5, 28, 4):
            barrel(a, x, 21, z, 10, 1.5, "alloy")
        for z, depth, r, m in [(2, 2, 9, "steel"), (1, 1, 7.5, "rim"), (0.4, 1, 5, "alloy"), (29, 2, 7, "steel")]:
            barrel(a, x, 21, z, r, depth, m)
        a += [
            ("rim", x - 4, 17, 0, 8, 8, 0.5, {"north": "fan_cover"}),
            ("rim", x - 4, 17, 30, 8, 8, 2, {"south": "vent"}),
        ]
    a += [
        ("gun", -14, 12, 7, 44, 17, 19),
        ("weld", -15, 27, 5, 46, 3, 22),
        ("orange", -15, 29, 4, 46, 1, 24),
        ("steel", -14, 13, 4, 44, 1, 23),
        ("gun", -14, 15, 4, 44, 11, 4),
        ("gun", -13, 15, 26, 42, 11, 3, {"south": "vent"}),
        ("rim", -15, 12, 1, 46, 2, 2),
        ("steel", -15, 13, 0.5, 46, 0.75, 1),
        ("orange", -15, 25, 0.5, 46, 1, 1),
    ]
    for x in (-14, 0, 16, 30):
        a += [("alloy", x - 1, 13, 0.8, 2, 14, 2), ("edge", x - 0.7, 23, 0.5, 1.4, 1.4, 1)]
    for x in (-6, 8, 22):
        barrel(a, x, 18, 3, 5, 2, "rim")
        # Deep saddles, staggered ribbed heads and a bridge across the banks.
        for z in [10, 22]:
            for y, h, r, m in [
                (30, 3, 5.5, "rim"),
                (33, 5, 5, "alloy"),
                (38, 1, 5.5, "orange"),
                (39, 2, 5.5, "bright"),
                (41, 1, 4, "weld"),
            ]:
                vessel(a, x, z, y, h, r, m)
            for y in [33, 35, 37]:
                a.append(("gun", x - 3, y, z - 5.3, 6, 1, 10.6))
            for b in [-2, 2]:
                a.append(("steel", x + b - 0.65, 42, z - 1, 1.3, 0.8, 2))
        a += [
            ("gun", x - 2, 38, 14, 4, 6, 4),
            ("orange", x - 1, 43.2, 13, 2, 1, 6),
            ("steel", x + 4, 23, 3, 1.5, 10, 2),
            ("oxide", x + 3.75, 30, 2.8, 2, 1.5, 2.4),
        ]
    a += [
        ("alloy", -12, 41, 14, 40, 3, 4),
        ("steel", -11, 44, 15, 38, 1, 2),
        ("steel", -12, 34, 26, 40, 3, 3),
        ("gun", -12, 31, 25, 3, 8, 5),
        ("gun", 25, 31, 25, 3, 8, 5),
    ]
    for y, h, r, m in [(37, 6, 3.5, "rim"), (43, 3, 3, "steel"), (46, 2, 3.5, "gun"), (47.8, 0.2, 2.5, "shadow")]:
        vessel(a, 8, 27, y, h, r, m)
    return a


def instruments(tile):
    for name in ("gate_index", "fan_cover", "twin_dial", "graphite", "ratio_face"):
        im = grain("rim")
        d = ImageDraw.Draw(im)
        if name == "graphite":
            for y in range(0, 32, 4):
                for x in range(0, 32, 4):
                    c = P["gun" if (x + y) % 8 else "alloy"]
                    d.rectangle((x, y, x + 2, y + 2), vary(c, -13))
                    d.line((x, y, x + 2, y), c)
        elif name == "fan_cover":
            d.ellipse((1, 1, 30, 30), fill=P["shadow"], outline=P["steel"], width=2)
            for i in range(8):
                d.pieslice((4, 4, 27, 27), 45 * i + 5, 45 * i + 32, fill=P["alloy"])
            d.ellipse((10, 10, 21, 21), fill=P["rim"], outline=P["orange"], width=2)
            d.rectangle((14, 14, 17, 17), P["steel"])
        elif name == "twin_dial":
            d.ellipse((0, 0, 31, 31), fill=P["ceramic"], outline=P["steel"], width=2)
            d.arc((5, 5, 26, 26), 200, 340, fill=P["gun"], width=2)
            d.arc((5, 5, 26, 26), 309, 340, fill=P["oxide"], width=3)
            for x, y in [(5, 10), (9, 5), (15, 4), (21, 5), (25, 10)]:
                d.rectangle((x, y, x + 1, y + 3), P["shadow"])
            d.rectangle((12, 23, 19, 25), P["alloy"])
        else:
            d.ellipse((1, 1, 30, 30), outline=P["steel"], width=2)
            for i in range(0, 360, 15):
                d.arc((4, 4, 27, 27), i, i + 5, fill=P["alloy"], width=2)
            if name == "gate_index":
                d.line([(5, 12), (8, 8), (11, 12), (8, 15), (5, 12)], P["ceramic"], 2)
                for x, y in ((12, 4), (15, 7)):
                    d.ellipse((x, y, x + 4, y + 4), outline=P["orange"], width=2)
                d.arc((19, 9, 26, 17), 180, 350, fill=P["edge"], width=3)
                d.rectangle((12, 23, 19, 25), P["oxide"])
            else:
                for x in range(4, 27, 5):
                    d.line((x, 11, x, 14), P["ceramic"], 2)
                for x in range(7, 26, 5):
                    d.line((x, 18, x, 21), P["orange"], 2)
        tile(name, im)


def works(mesh, item, block, tile, sections):
    instruments(tile)
    # One plate spans the two front bays, so its UVs cross the section boundary.
    mesh("gate_face", [("gun", 0, 0, 0, 12, 12, 1, {"north": "gate_index"})])
    for kind, design, name in [("CONVERTER", converter, "residue_converter"), ("DIESEL", diesel, "station_diesel")]:
        master = design()
        ci = PLANS[kind][0].index("C")
        for y, layer in enumerate(PLANS[kind]):
            for z, row in enumerate(layer.split("/")):
                for i, symbol in enumerate(row):
                    if symbol == ".":
                        continue
                    boxes = cell(master, ((ci - i) * 16, y * 16, z * 16))
                    assert boxes
                    if symbol in "12EA":
                        south = symbol == "A"
                        mark = {
                            "1": "station_oil" if kind == "DIESEL" else "still_bottoms",
                            "2": "condensate",
                            "E": "bolt",
                            "A": "out_a",
                        }[symbol]
                        boxes += [
                            ("gun", 2, 2, 11 if south else 0.6, 12, 11, 4),
                            ("orange" if symbol in "EA" else "steel", 3, 3, 14 if south else 0.3, 10, 9, 1.7),
                            ("rim", 4, 3.5, 15 if south else 0, 8, 8, 1, {"south" if south else "north": mark}),
                        ]
                        if south:
                            boxes += [
                                ("shadow", 3, 0, 5, 10, 1, 9, {"down": "vent"}),
                                ("orange", 2, 0, 4, 1, 1, 11),
                                ("orange", 13, 0, 4, 1, 1, 11),
                            ]
                    if symbol == "C":
                        block(name, boxes)
                        icon = [
                            ("rim", 0, 1, 2, 16, 4, 12),
                            ("orange", 0, 4, 1, 16, 1, 14),
                            ("gun", 1, 5, 2, 14, 6, 12),
                        ]
                        if kind == "CONVERTER":
                            for cx in [4, 12]:
                                barrel(icon, cx, 8, 1, 4, 12, "alloy")
                                barrel(icon, cx, 8, 0, 3, 1, "orange")
                                icon.append(("gun", cx - 2, 6, -0.25, 4, 4, 0.5, {"north": "vent"}))
                                icon.append(("steel", cx - 1, 11, 6, 2, 3, 3))
                            icon.append(("bright", 3, 13, 6, 10, 2, 3))
                        else:
                            for cx in [2, 7, 12]:
                                icon.extend(
                                    [
                                        ("steel", cx - 1, 11, 3, 4, 3, 10),
                                        ("gun", cx - 1, 14, 5, 4, 1, 6),
                                        ("alloy", cx, 6, 1, 2, 5, 1),
                                        ("orange", cx, 10, 0, 2, 1, 1),
                                    ]
                                )
                            icon.append(("rim", 0, 6, 0, 6, 6, 2, {"north": "fan_cover"}))
                        mesh(name + "_icon", icon)
                        item(name, name + "_icon")
                    else:
                        suffix = {"1": "IN", "2": "SECOND", "#": f"{i}{y}{z}"}.get(symbol, symbol)
                        sections[(kind + "_" + suffix).lower()] = boxes

    mesh(
        "gate_arm",
        [
            ("orange", 7.22, 7, 0, 1.56, 5.6, 0.8),
            ("ceramic", 7.15, 11.4, -0.1, 1.7, 1.2, 1),
            ("steel", 6.5, 6.5, -0.3, 3, 3, 1.7),
            ("rim", 7.3, 7.3, -0.5, 1.4, 1.4, 0.5),
        ],
    )
    mesh("carbon_slide", [("graphite", 4, 0, 0, 8, 2, 4), ("steel", 5, 0.5, 3.9, 6, 0.6, 0.35)])
    mesh(
        "diesel_crank",
        [
            ("alloy", 6, 6, 0, 4, 5.5, 1),
            ("steel", 5, 5, 0.25, 6, 2, 1),
            ("orange", 5, 4, 0.1, 6, 1, 0.8),
            ("rim", 7, 7, -0.3, 2, 2, 1),
        ],
    )
    mesh("side_rod", [("bright", 7.15, 0, 0, 1.7, 16, 1), ("gun", 7.65, 2, -0.1, 0.7, 12, 0.5)])
    mesh("crosshead", [("alloy", -2, -1, 0, 4, 2, 1), ("orange", -1, -0.8, -0.25, 2, 1.6, 1)])
    collar = []
    for y, h, r, m in [(13, 1.5, 5, "gun"), (14.5, 1, 4.75, "orange"), (15.5, 0.5, 4.25, "edge")]:
        vessel(collar, 8, 10.5, y, h, r, m)
    for x in [5, 10]:
        collar.append(("rim", x, 15.9, 9, 1, 0.4, 3))
    mesh("bulk_collar", collar)
    case = [
        ("rim", 1, 0, 1, 14, 15, 14),
        ("weld", 1, 1, 2, 14, 13, 12),
        ("alloy", 1, 14, 1, 14, 1, 14),
        ("steel", 2, 15, 3, 12, 0.5, 9, {"up": "vent"}),
        ("gun", 1, 0.5, 0.45, 14, 13, 1),
        ("orange", 1, 14, 0.5, 14, 0.8, 1),
        ("rim", 2, 3, 14, 12, 10, 2, {"south": "bolt"}),
        ("gun", 5, 1, 0.1, 6, 6, 1, {"north": "ratio_face"}),
        ("rim", 2, 1, 0.15, 2, 5, 1, {"north": "stripe"}),
        ("alloy", 12, 1, 0.1, 1.6, 5, 1),
    ]
    for x in (1.5, 8.5):
        case += [("steel", x, 7.5, 0, 6, 6, 1, {"north": "twin_dial"}), ("ceramic", x + 2, 13.6, 0.15, 2, 0.4, 1)]
    for x in (0, 14):
        case += [
            ("ceramic", x, 4, 4, 2, 8, 8, {"west" if not x else "east": "bolt"}),
            ("orange", x + 0.4, 3, 3.5, 1, 10, 9),
        ]
    block("load_governor", case)
    mesh("dial_hand", [("oxide", 7.77, 7.5, 0, 0.46, 2.8, 0.35), ("gun", 7.5, 7.5, -0.15, 1, 1, 0.5)])
    mesh("selector_pin", [("orange", 7.5, 7.5, 0, 1, 3, 0.5), ("steel", 7.3, 7.3, -0.15, 1.4, 1.4, 0.5)])
    mesh("override_bar", [("orange", 0, 0, 0, 2, 1, 1), ("ceramic", 0.25, 0.3, -0.2, 1.5, 0.4, 0.5)])
    mesh("balance_tick", [("signal", 0, 0, 0, 1, 0.5, 0.5)])
    head = []
    for y, h, r, m in [
        (1, 2, 3, "rim"),
        (3, 2, 6, "steel"),
        (5, 4, 5, "weld"),
        (9, 2, 7, "orange"),
        (11, 2, 7, "alloy"),
        (13, 1, 4, "rim"),
        (14, 1, 2, "steel"),
    ]:
        vessel(head, 8, 8, y, h, r, m)
    for x in (4, 10):
        for z in (4, 10):
            head.append(("edge", x, 13, z, 2, 1, 2))
    mesh("bulk_head", head)
    compression = [
        ("weld", 2, 1, 2, 12, 12, 12, {"north": "vent"}),
        ("rim", 1, 0, 1, 14, 2, 14),
        ("orange", 1, 10, 1, 14, 1, 14),
        ("alloy", 1, 11, 1, 14, 2, 14),
    ]
    for x in (2, 9):
        compression += [("bright", x, 13, 3, 5, 2, 10), ("gun", x + 1, 15, 4, 3, 1, 8), ("steel", x, 2, 1, 2, 8, 1)]
    mesh("compression_block", compression)
    arc = []
    for x, y, w, h in [(1, 2, 3, 5), (3, 7, 3, 4), (6, 10, 4, 3), (10, 7, 3, 4), (12, 2, 3, 5)]:
        arc += [
            ("graphite", x, y, 5, w, h, 6),
            ("alloy", x, y + h - 0.6, 5, w, 0.6, 6),
            ("rim", x + 0.4, y, 4.7, w - 0.8, h - 0.5, 0.4),
            ("steel", x + 0.9, y + h - 1.5, 4.5, 1, 0.6, 0.5),
        ]
    mesh("carbon_insert", arc)
    for key in ("bulk_head", "compression_block", "carbon_insert"):
        item(key, key)
