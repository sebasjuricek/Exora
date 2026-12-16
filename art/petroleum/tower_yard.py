"""Tower Yard sheet metal, indexed from controller C. Front is negative Z."""

from gas_house import cell, vessel
from paint import P, grain
from PIL import Image, ImageDraw

PLANS = {
    "TOWER": ["1#C#H/#####/##D##", "#####/#####/#####", ".###.", ".#TB.", ".###.", ".###.", ".AT#.", ".###.", "..#.."],
    "MOTOR": ["1CE/###", "###/.#."],
}


def tower():
    a = [
        ("rim", -31, 0, 1, 78, 3, 46),
        ("gun", -30, 3, 3, 76, 12, 42),
        ("alloy", -31, 13, 2, 78, 2, 44),
        ("orange", -30, 13, 1, 76, 1, 1),
        ("steel", -31, 30, 1, 78, 1, 46),
        ("gun", -31, 28, 2, 78, 2, 44),
    ]
    for x in range(-31, 47, 16):
        for z in (2, 42):
            a.extend([("weld", x, 4, z, 3, 26, 4), ("steel", x, 23, z, 3, 2, 4)])
        a.extend([("steel", x, 31, 1, 1, 5, 1), ("steel", x, 31, 46, 1, 5, 1)])
    for x in (-31, 45):
        a.extend([("weld", x, 14, 6, 2, 14, 36), ("steel", x, 24, 5, 2, 2, 38)])
    for x in (-22, 8, 38):
        for y, r, h, m in [(13, 12, 3, "gun"), (16, 11, 10, "weld"), (25, 12, 2, "steel"), (27, 11, 2, "alloy")]:
            vessel(a, x, 24, y, h, r, m)
    for x in (-20, -15, 29, 34):
        a.extend([("steel", x, 12, 5, 3, 16, 3), ("orange", x - 0.5, 19, 4.5, 4, 2, 4), ("alloy", x, 26, 5, 3, 2, 10)])
    for x in (-13, 19):
        a.append(("rim", x, 5, 1, 10, 6, 4, {"north": "stripe"}))
    for z in (1, 46):
        a.extend([("steel", -31, 33, z, 77, 1, 1), ("orange", -31, 36, z, 77, 1, 1)])
    for x in (-31, 45):
        a.extend([("orange", x, 36, 1, 1, 1, 46), ("alloy", x, 31, 23, 1, 5, 1)])
    a.extend(
        [
            ("gun", 0, 2, 0.5, 16, 13, 4),
            ("rim", 1, 3, 0, 14, 9, 2),
            ("steel", 2, 4, 0, 5, 7, 1, {"north": "meter"}),
            ("gun", 8, 4, 0, 5, 5, 1, {"north": "latch"}),
            ("stripe", 1, 15, 2, 14, 12, 4, {"north": "stripe"}),
            ("steel", 3, 16, 1, 10, 10, 2, {"north": "meter"}),
        ]
    )
    for x in (-12, 25):
        a.extend([("alloy", x, 31, 22, 4, 89, 4), ("steel", x + 1, 31, 21, 1, 89, 1)])
        for y in range(36, 121, 12):
            a.extend([("steel", x - 1, y, 21, 6, 2, 6), ("gun", min(x, 8), y, 23, abs(8 - x), 2, 2)])
        for y in (39, 111):
            a.extend([("alloy", min(x, 8), y, 22, abs(8 - x) + 2, 4, 4), ("orange", x - 1, y, 21, 6, 4, 6)])
    # Vapor drum, fractionation decks and large inspection rings.
    for y in range(32, 128, 16):
        vessel(a, 8, 24, y, 16, 7, "bright" if y in (48, 96) else "weld")
        for offset, r, m in [(0, 8, "gun"), (2, 7.5, "steel"), (13, 7.5, "steel"), (15, 8, "rim")]:
            vessel(a, 8, 24, y + offset, 2 if offset == 0 else 1, r, m)
        a.extend(
            [
                ("rim", 4, y + 4, 16, 8, 8, 3),
                ("steel", 5, y + 5, 15.5, 6, 6, 1, {"north": "pivot"}),
                ("gun", -4, y, 19, 1, 16, 2),
                ("gun", -10, y, 19, 1, 16, 2),
            ]
        )
        for h in range(0, 16, 4):
            a.append(("steel", -9, y + h, 19, 5, 1, 1))
    for y in (48, 96):
        vessel(a, 8, 24, y + 3, 2, 7.8, "orange")
        for x in (-12, 16):
            a.extend([("alloy", x, y + 6, 21, 12, 5, 6), ("steel", x, y + 5, 20, 3, 7, 8)])
        a.extend(
            [
                ("gun", -16, y, 16, 48, 2, 16),
                ("orange", -16, y, 15, 48, 1, 1),
                ("steel", -15, y + 4, 14, 46, 1, 1),
                ("orange", -15, y + 7, 14, 46, 1, 1),
            ]
        )
        for x in (-15, -2, 18, 30):
            a.append(("steel", x, y + 1, 14, 1, 6, 3))
    for x in (-16, 16):
        a.append(("gun", x, 118, 19, 16, 3, 10))
    for y, r, h, m in [
        (128, 7, 3, "alloy"),
        (131, 6, 2, "steel"),
        (133, 4, 5, "weld"),
        (138, 5, 2, "orange"),
        (140, 3, 3, "gun"),
        (143, 4, 1, "steel"),
    ]:
        vessel(a, 8, 24, y, h, r, m)
    return a


def motor():
    a = [
        ("weld", -15, 3, 4, 46, 10, 24),
        ("steel", -15, 12, 3, 46, 2, 26),
        ("orange", -15, 6, 2, 46, 1, 1),
        ("gun", 0, 3, 0, 16, 11, 6),
        ("steel", 2, 4, 0, 5, 7, 1, {"north": "meter"}),
        ("rim", 8, 4, 0, 5, 5, 1, {"north": "latch"}),
        ("gun", -13, 14, 4, 42, 7, 11),
        ("alloy", -13, 21, 4, 42, 2, 11),
        ("rim", -9, 15, 2, 34, 12, 4),
        ("gun", -7, 16, 1, 30, 10, 3),
        ("orange", -11, 26, 0.5, 38, 2, 6),
        ("steel", -11, 27, 2, 38, 2, 10),
        ("gun", -10, 29, 3, 36, 1, 9),
        ("weld", 1, 14, 14, 14, 9, 15),
        ("steel", 1, 21, 16, 14, 2, 14),
        ("stripe", 3, 22, 18, 10, 3, 10),
    ]
    for x in [-11, 25]:
        a.extend([("orange", x, 14, 0, 2, 12, 6), ("steel", x, 17, 0, 2, 3, 6)])
    for x in range(-12, 29, 4):
        a.append(("steel", x, 14, 11, 1, 10, 4))
    for z in range(18, 30, 3):
        a.append(("gun", 0, 14, z, 16, 6, 1))
    return a


def yard(mesh, item, block, tile, sections, bed):
    im = Image.new("RGB", (16, 16), P["rim"])
    draw = ImageDraw.Draw(im)
    draw.rectangle((1, 1, 14, 14), fill=P["shadow"], outline=P["alloy"])
    for y, row in enumerate(("11110", "11011", "11011", "11011", "11110")):
        for x, b in enumerate(row):
            if b == "1":
                draw.rectangle((3 + x * 2, 3 + y * 2, 4 + x * 2, 4 + y * 2), fill=P["orange"])
    tile("out_d", im)
    for kind, design, name in [("TOWER", tower, "fractionating_tower"), ("MOTOR", motor, "motor_generator")]:
        master = design()
        for y, layer in enumerate(PLANS[kind]):
            for rownum, row in enumerate(layer.split("/")):
                z = 1 if kind == "TOWER" and y > 1 else rownum
                for i, symbol in enumerate(row):
                    if symbol == ".":
                        continue
                    x = len(row) // 2 - i
                    boxes = cell(master, (16 * x, 16 * y, 16 * z))
                    # The rail and catwalk project over the open service aisle.
                    if kind == "TOWER" and y in (3, 6):
                        boxes += [
                            ("steel", 0, 0, -2, 16, 1, 3),
                            ("steel", 1, 1, -2, 1, 7, 1),
                            ("steel", 0, 4, -2, 16, 1, 1),
                            ("orange", 0, 7, -2, 16, 1, 1),
                        ]
                    if kind == "TOWER" and y == 2:
                        boxes += [
                            ("steel", 0, 1, -15, 16, 1, 1),
                            ("orange", 0, 4, -15, 16, 1, 1),
                            ("steel", 1, -1, -15, 1, 5, 1),
                            ("steel", 0, 1, 30, 16, 1, 1),
                            ("orange", 0, 4, 30, 16, 1, 1),
                            ("steel", 1, -1, 30, 1, 5, 1),
                        ]

                    if kind == "TOWER" and y == 1:
                        if abs(x) == 2:
                            boxes += [
                                ("orange", 13 if x > 0 else 1, 20, 0, 1, 1, 16),
                                ("steel", 13 if x > 0 else 1, 14, 8, 1, 6, 1),
                            ]
                        if z in (0, 2) and abs(x) == 2:
                            boxes += [
                                ("orange", 0, 20, 1 if z == 0 else 14, 16, 1, 1),
                                ("steel", 0, 17, 1 if z == 0 else 14, 16, 1, 1),
                            ]
                    if not y and kind == "MOTOR":
                        boxes = bed + boxes
                    if symbol in "1ED":
                        south = symbol == "D"
                        boxes += [
                            ("rim", 2, 2, 9 if south else 1, 12, 12, 6),
                            (
                                "orange" if south else "steel",
                                3,
                                3,
                                14 if south else 0,
                                10,
                                10,
                                2,
                                {"south" if south else "north": {"D": "out_d", "E": "bolt", "1": "inlet"}[symbol]},
                            ),
                        ]
                    if symbol in "AB":
                        east = symbol == "A"
                        boxes += [
                            ("steel", 10 if east else 1, 3, 3, 5, 10, 10),
                            (
                                "orange",
                                14 if east else 0,
                                4,
                                4,
                                2,
                                8,
                                8,
                                {"east" if east else "west": "out_" + symbol.lower()},
                            ),
                        ]
                    if symbol == "C":
                        block(name, boxes)
                    else:
                        key = (
                            kind.lower()
                            + "_"
                            + {
                                "1": "in",
                                "T": "tray_" + str(y),
                                "H": "heat",
                                "A": "a",
                                "B": "b",
                                "D": "d",
                                "E": "e",
                            }.get(symbol, f"{i}{y}{z}")
                        )
                        assert boxes, key
                        sections[key] = boxes
    mesh(
        "spare_tray",
        [
            ("weld", 1, 3, 1, 14, 9, 14),
            ("steel", 0, 2, 0, 16, 2, 16),
            ("orange", 0, 11, 0, 16, 1, 16),
            ("rim", 2, 12, 2, 12, 2, 12),
        ]
        + [("steel", x, 14, 2, 1, 1, 12) for x in range(2, 14, 3)],
    )
    item("tray_bundle", "spare_tray")
    mesh(
        "conversion_liner",
        [
            ("steel", 1, 4, 1, 14, 3, 14),
            ("ceramic", 2, 7, 2, 12, 1, 12),
            ("orange", 1, 8, 1, 14, 1, 14),
            ("rim", 3, 9, 3, 10, 1, 10),
        ]
        + [("ceramic", x, 9, 3, 2, 2, 10) for x in (3, 7, 11)],
    )
    item("conversion_liner", "conversion_liner")
    block(
        "fuel_service_port",
        bed
        + [
            ("weld", 2, 3, 3, 12, 11, 11),
            ("alloy", 1, 13, 1, 14, 2, 14),
            ("orange", 1, 12, 1, 14, 1, 14),
            ("rim", 2, 4, 1, 12, 8, 3),
            ("steel", 3, 5, 0, 5, 6, 2, {"north": "meter"}),
            ("gun", 9, 5, 0.4, 4, 5, 2, {"north": "motor_fuel"}),
            ("steel", 4, 4, 13, 8, 8, 3, {"south": "inlet"}),
            ("belt", 1, 5, 1, 1, 7, 10),
            ("belt", 1, 3, 2, 3, 3, 9),
            ("steel", 1, 6, 10, 2, 5, 2),
        ],
    )
    mesh("reel", [("orange", 13, 5, 0, 2, 6, 2), ("steel", 11, 10, 0, 4, 1, 1)])
    mesh("count_pin", [("ceramic", 3, 4, 0, 1, 2, 1)])
    mesh(
        "pulley",
        [
            ("steel", 3, 5, 0, 10, 6, 2),
            ("steel", 5, 3, 0, 6, 10, 2),
            ("rim", 5, 5, -0.3, 6, 6, 1),
            ("orange", 6, 6, -0.6, 4, 4, 1, {"north": "pivot"}),
            ("orange", 7, 9, -0.6, 2, 3, 1),
        ],
    )
    mesh("belt_link", [("orange", 0, 0, 0, 3, 1, 1)])
    mesh(
        "deck_arm",
        [("steel", 3, 7, 0, 10, 2, 2), ("orange", 10, 6, 0, 3, 4, 2), ("gun", 6, 6, -0.5, 4, 4, 2, {"north": "pivot"})],
    )
    mesh("band", [("signal", 3, 0, 0, 10, 1, 1), ("orange", 2, 1, 0, 12, 1, 1)])
    mesh("catch_pin", [("orange", 6, 3, 0, 4, 3, 1), ("ceramic", 7, 3, -0.25, 2, 2, 1)])
    mesh("liner_die", [("steel", 4, 6, 3, 8, 1, 7), ("orange", 4, 6, 2, 8, 1, 1)])
    mesh("liner_tray", [("ceramic", 4, 6, 0, 8, 1, 2), ("orange", 4, 7, 0, 8, 1, 2)])
