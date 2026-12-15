"""Gas House sheet metal master. World X grows to the operator's left. C occupies [0,16) on every axis."""

from PIL import Image, ImageDraw
from paint import P, grain, vary

PLANS = {
    "SEPARATOR": ["1C#/A#B", ".##/.##"],
    "DRESSER": ["1C/AB", "##/##", ".#/.#"],
    "GAS_ENGINE": ["1CE", "###"],
    "SILO": ["1C#/###/#A#", "###/###/###", "###/###/###", ".#./###/.#."],
}
CONTROLLERS = {"SEPARATOR": "separator", "DRESSER": "gas_dresser", "GAS_ENGINE": "gas_engine", "SILO": "storage_silo"}


def skin(tile):
    for name, metal in [("weld", "alloy"), ("bright", "steel"), ("stripe", "gun")]:
        im = grain(metal).copy()
        draw = ImageDraw.Draw(im)
        for x in (0, 8):
            draw.line((x, 0, x, 15), vary(P[metal], -12))
            for y in range(0, 16, 3):
                draw.point((x + 1, y), vary(P[metal], 13))
        if name == "stripe":
            for y in (4, 10):
                draw.rectangle((0, y, 15, y + 1), P["rim"])
                draw.line((0, y, 15, y), P["steel"])
            for x in range(-1, 16, 4):
                draw.line((x, 9, x + 2, 6), P["orange"], 2)
        tile(name, im)
    im = Image.new("RGB", (16, 16), P["rim"])
    g = ImageDraw.Draw(im)
    g.rectangle((1, 1, 14, 14), fill=P["shadow"], outline=P["alloy"])
    for x, rows in [(3, ["111", "101", "101", "101", "111"]), (9, ["111", "001", "111", "100", "111"])]:
        for j, line in enumerate(rows):
            for i, digit in enumerate(line):
                if digit == "1":
                    g.rectangle((x + i, 3 + 2 * j, x + i, 4 + 2 * j), P["ceramic"])
    tile("inlet_two", im)
    cap = Image.new("RGB", (16, 16), P["rim"])
    draw = ImageDraw.Draw(cap)
    for size, color in [(1, "alloy"), (3, "gun"), (4, "edge"), (6, "steel")]:
        draw.rounded_rectangle((size, size, 15 - size, 15 - size), radius=3, fill=P[color])
    draw.line((5, 10, 10, 5), fill=P["rim"], width=2)
    tile("pivot", cap)


def vessel(a, x, z, y, h, r, metal):
    # Five chords form a stepped jacket without diagonal, thin or overlapping faces.
    for off, deep, indent in [
        (-1, 0.2, 0.46),
        (-0.8, 0.35, 0.18),
        (-0.45, 0.9, 0),
        (0.45, 0.35, 0.18),
        (0.8, 0.2, 0.46),
    ]:
        reach = round(r * (1 - indent), 2)
        a.append((metal, x - reach, y, round(z + off * r, 2), 2 * reach, h, round(deep * r, 2)))


def separator():
    a = []
    for x in (-13, 10):
        a += [("gun", x, 2, 4, 5, 12, 24), ("steel", x - 0.5, 4, 3, 6, 2, 26), ("orange", x, 9, 3, 5, 1, 26)]
    for x, width, r, m in [
        (-15, 30, 11, "weld"),
        (-11, 2, 12, "steel"),
        (10, 2, 12, "steel"),
        (-1, 2, 11.5, "orange"),
        (-16, 1, 8, "steel"),
        (15, 2, 8, "steel"),
    ]:
        shell = []
        vessel(shell, 18, 16, x, width, r, m)
        a += [(m, y, v, z, h, w, d) for m, v, y, z, w, h, d in shell]
    a += [
        ("rim", -7, 28, 12, 8, 2, 8),
        ("steel", -6, 30, 13, 6, 1, 6),
        ("orange", -4, 31, 13, 2, 1, 6),
        ("alloy", 16, 10, 12, 9, 5, 6),
        ("gun", 21, 4, 6, 6, 9, 19),
        ("steel", 20, 12, 10, 8, 2, 9),
        ("steel", 20, 8, 7, 8, 1.5, 17),
        ("orange", 22, 14, 12, 4, 1, 5),
        ("gun", -15, 8, 1.8, 28, 4, 6),
        ("steel", -14, 11, 1, 17, 1, 3),
        ("rim", -11, 14, 2, 14, 12, 6, {"north": "stripe"}),
        ("alloy", -12, 13, 0, 16, 2, 5),
        ("alloy", -12, 25, 0, 16, 2, 5),
    ]
    for x in (-12, 2):
        a += [("steel", x, 15, 0, 2, 10, 4), ("orange", x, 18, -0.25, 2, 4, 1)]
    for z in (9, 20):
        a.append(("oxide", 13, 17, z, 12, 2, 2))
    a += [("oxide", 23, 12, 9, 2, 7, 13), ("steel", 22, 14, 19, 4, 2, 4)]
    return a


def dresser():
    a = []
    for x, h in [(8, 40), (24, 24)]:
        vessel(a, x, 16, 5, h - 5, 7, "bright" if x == 8 else "weld")
        for y, m, r, t in [
            (4, "rim", 8, 3),
            (9, "steel", 7.5, 1),
            (h - 6, "orange", 7.5, 2),
            (h - 2, "gun", 8, 3),
            (h + 1, "steel", 6, 2),
            (h + 3, "rim", 4, 2),
        ]:
            vessel(a, x, 16, y, t, r, m)
        a += [
            ("gun", x - 5, 8, 5, 10, 12, 8),
            ("rim", x - 5, 14, 3, 10, 8, 3),
            ("alloy", x - 6, 21, 2, 12, 1, 6),
            ("steel", x - 1, 8, 20, 2, 9, 6),
            ("alloy", x - 2, 12, 22, 4, 2, 6),
            ("gun", x - 6, 4, 4, 12, 4, 24),
            ("alloy", x - 2, 5, 24, 4, 5, 5),
        ]
        for dx in (-5, 4):
            a.append(("alloy", x + dx, 14, 2, 1, 7, 2))
    a += [
        ("alloy", 6, 44, 14, 4, 3, 4),
        ("orange", 7, 46, 15, 2, 2, 13),
        ("steel", 6, 40, 25, 4, 6, 4),
        ("steel", 15, 21, 14, 2, 11, 4),
        ("alloy", 9, 29, 14, 8, 3, 4),
        ("oxide", 15, 18, 14, 10, 3, 4),
        ("gun", 3, 23, 7, 10, 10, 5, {"north": "meter"}),
        ("steel", 2, 33, 6, 12, 1, 5),
    ]
    return a


def motor():
    a = [
        ("weld", -15, 4, 3, 46, 8, 10),
        ("steel", -15, 11, 2, 46, 2, 12),
        ("orange", -15, 6, 2, 46, 1, 1),
        ("alloy", 6, 12, 5, 4, 16, 6),
        ("steel", 5, 24, 4, 6, 4, 8),
        ("gun", -12, 19, 11, 40, 3, 3),
        ("gun", -14, 14, 4, 5, 12, 7),
        ("steel", -15, 23, 3, 7, 2, 9),
        ("orange", -14, 20, 3, 5, 2, 9),
        ("alloy", 26, 11, 5, 4, 11, 6),
        ("steel", 25, 19, 4, 6, 2, 8),
        ("rim", 25, 14, 1, 6, 4, 4),
    ]
    for x in (-2, 18):
        vessel(a, x, 8, 9, 11, 5, "alloy")
        for y in (12, 14, 16, 18, 20):
            vessel(a, x, 8, y, 1, 5.75, "steel" if y != 18 else "orange")
        a += [("rim", x - 3, 7, 1, 6, 5, 3, {"north": "stripe"}), ("alloy", x - 3, 20, 3, 6, 2, 10)]
    return a


def silo():
    a = []
    vessel(a, 8, 24, 3, 42, 21, "weld")
    for y, m, r, h in [
        (2, "gun", 22, 4),
        (7, "steel", 22, 2),
        (21, "alloy", 22, 2),
        (36, "steel", 22, 2),
        (41, "orange", 22, 2),
        (44, "gun", 22, 3),
        (47, "steel", 20, 1),
        (48, "alloy", 15, 3),
        (51, "steel", 13, 2),
        (53, "weld", 11, 2),
        (55, "gun", 8, 3),
        (58, "orange", 7, 1),
        (59, "alloy", 6, 2),
    ]:
        vessel(a, 8, 24, y, h, r, m)
    # Ladder on the return side, landing guard and recessed measuring staff.
    for z in (20, 28):
        a += [("steel", -15, 2, z, 1, 51, 1), ("orange", -15, 48, z, 1, 7, 1), ("alloy", -15, 47, z, 7, 1, 1)]
    for y in range(4, 48, 4):
        a.append(("gun", -15, y, 21, 1, 1, 7))
    a += [
        ("rim", 5, 4, 1.2, 6, 42, 3),
        ("steel", 5, 4, 0.5, 1, 42, 2),
        ("steel", 10, 4, 0.5, 1, 42, 2),
        ("alloy", 4, 45, 0, 8, 2, 4),
        ("gun", 3, 4, 42, 10, 8, 4),
        ("gun", 19, 4, 3, 10, 7, 12),
        ("orange", 7, 52, 4, 2, 7, 12),
        ("steel", 6, 47, 5, 4, 7, 4),
    ]
    for i in range(17):
        a.append(("ceramic", 6, 6 + 2.25 * i, 1, 3 if i % 4 == 0 else 1, 0.5, 0.5))
    return a


def cell(boxes, origin):
    result = []
    for mat, x, y, z, w, h, d, *face in boxes:
        lo = [round(max(0, v - o), 3) for v, o in zip([x, y, z], origin)]
        hi = [round(min(16, v - o), 3) for v, o in zip([x + w, y + h, z + d], origin)]
        if min(hi[j] - lo[j] for j in range(3)) > 0:
            result.append((mat, *lo, *[round(e - s, 3) for s, e in zip(lo, hi)], *face))
    return result


def machines(sections, block, bed):
    for kind, design in zip(PLANS, [separator, dresser, motor, silo]):
        master = design()
        for y, layer in enumerate(PLANS[kind]):
            for z, row in enumerate(layer.split("/")):
                for i, symbol in enumerate(row):
                    if symbol == ".":
                        continue
                    boxes = cell(master, ((1 - i) * 16, y * 16, z * 16))
                    if not y:
                        boxes = bed + boxes
                    if symbol in "1ABE":
                        stamp = {"1": "inlet", "A": "out_a", "B": "out_b", "E": "bolt"}[symbol]
                        back = symbol in "AB"
                        boxes += [
                            ("gun", 3, 3, 7 if back else 1, 10, 10, 8),
                            (
                                "orange" if back else "steel",
                                4,
                                4,
                                14 if back else 0,
                                8,
                                8,
                                2,
                                {"south" if back else "north": stamp},
                            ),
                        ]
                    if symbol == "C":
                        boxes += [
                            ("rim", 1, 3, 0, 14, 10, 4),
                            ("steel", 2, 5, 0, 5, 6, 1, {"north": "meter"}),
                            ("gun", 8, 5, 0, 5, 4, 1, {"north": "latch"}),
                            ("orange", 1, 12, 0, 14, 1, 1),
                        ]
                        block(CONTROLLERS[kind], boxes)
                    else:
                        key = kind.lower() + "_" + {"1": "in", "A": "a", "B": "b", "E": "e"}.get(symbol, f"{i}{y}{z}")
                        assert boxes, key
                        sections[key] = boxes
    sections["heat"] += [("steel", 12, 4, 4, 4, 8, 8, {"east": "industrial_gas"})]


def workshop(mesh, item, block, put, model, bed):
    drum = bed + [
        ("alloy", 0, 4, 4, 16, 7, 8, {"east": "inlet", "west": "inlet_two"}),
        ("steel", 4, 4, 11, 8, 8, 5, {"south": "out_a"}),
    ]
    for y, r, m, h in [(5, 6, "gun", 7), (6, 7, "steel", 1), (11, 7, "orange", 1), (12, 7, "alloy", 1)]:
        vessel(drum, 8, 8, y, h, r, m)
    for x in (2, 10):
        drum += [("steel", x, 13, 3, 4, 1, 10), ("gun", x, 14, 6, 4, 1, 2)]
    drum += [("rim", 5, 4, 1, 6, 5, 2, {"north": "meter"}), ("alloy", 6, 12, 10, 4, 4, 3), ("rim", 5, 12, 2, 6, 1, 3)]
    mesh(
        "paddles",
        [
            ("steel", 7, 7, 0, 2, 2, 10),
            ("orange", 3, 7, 1, 10, 2, 1),
            ("alloy", 7, 4, 1, 2, 8, 1),
            ("steel", 6, 6, 0, 4, 4, 2, {"north": "pivot"}),
        ],
    )
    block("blend_drum", drum, [("orange", 4, 13, 7, 8, 1, 2)])
    press = bed + [
        ("weld", 12, 5, 4, 4, 7, 8, {"east": "inlet"}),
        ("gun", 2, 3, 10, 12, 9, 4),
        ("rim", 3, 3, 13, 10, 6, 3, {"south": "latch"}),
        ("steel", 1, 13, 2, 14, 2, 11),
        ("alloy", 5, 15, 4, 6, 1, 6),
        ("gun", 4, 11, 5, 8, 2, 5),
        ("stripe", 2, 13, 1, 12, 2, 2, {"north": "stripe"}),
        ("rim", 3, 5, 0, 10, 1, 11),
        ("steel", 3, 3, 0, 10, 2, 1),
    ]
    for x in (1, 13):
        press += [("steel", x, 3, 3, 2, 10, 3), ("orange", x, 10, 2, 2, 2, 5), ("alloy", x, 3, 10, 2, 10, 3)]
    mesh("platen", [("steel", 6, 10, 5, 4, 4, 4), ("orange", 4, 10, 3, 8, 1, 7), ("gun", 4, 9, 3, 8, 1, 7)])
    mesh("hard_die", [("steel", 4, 6, 3, 8, 1, 7), ("ceramic", 5, 6, 2, 6, 1, 1)])
    mesh("soft_die", [("alloy", 4, 6, 3, 8, 1, 7)] + [("orange", x, 6, 2, 1, 1, 1) for x in [4, 7, 10]])
    mesh("sheet_tray", [("ceramic", 5, 6, 0, 6, 1, 2), ("edge", 4, 7, 0, 6, 0.5, 2)])
    mesh("fold_tray", [("belt", 4, 6, 0, 8, 2, 2), ("oxide", 6, 6, -0.1, 1, 2, 2.2)])
    block("materials_processor", press, [("orange", 4, 9, 2, 8, 1, 7)])
    pad = [("belt", 0, 0, 0, 16, 16, 16), ("stripe", 0, 4, 0, 16, 7, 16)]
    for x in (1, 12):
        for z in (1, 12):
            pad.append(("steel", x, 14, z, 3, 2, 3, {"up": "pivot"}))
    mesh("isolation_pad", pad)
    put("blockstates/isolation_pad", dict(variants={"": dict(model=model + "isolation_pad")}))
    item("isolation_pad", "isolation_pad")
    for name, boxes in {
        "seal_ring": [
            ("belt", 4, 4, 1, 8, 2, 3),
            ("belt", 4, 4, 12, 8, 2, 3),
            ("belt", 1, 4, 4, 3, 2, 8),
            ("belt", 12, 4, 4, 3, 2, 8),
            ("steel", 6, 4, 1, 4, 2, 3),
        ]
        + [("rim", x, 4, z, 3, 2, 3) for x in (2, 11) for z in (2, 11)],
        "polymer": [
            (m, x, 4 + i * 1.5, 3 + i, 11, 1.5, 9)
            for i, (x, m) in enumerate([(1, "steel"), (4, "edge"), (2, "ceramic")])
        ]
        + [("orange", 5, 4, 3, 2, 5, 11)],
        "synthetic_rubber": [
            ("belt", 1, 4, 3, 14, 3, 10),
            ("rim", 3, 7, 3, 12, 2, 10),
            ("gun", 1, 9, 3, 12, 2, 10),
            ("belt", 1, 6, 3, 2, 4, 10),
            ("oxide", 8, 4, 2, 3, 8, 12),
        ],
        "lined_case": [
            ("alloy", 1, 1, 1, 14, 3, 14),
            ("rim", 2, 4, 2, 12, 7, 12),
            ("steel", 1, 10, 1, 14, 2, 14),
            ("ceramic", 2, 12, 2, 12, 1, 12),
            ("shadow", 4, 12, 4, 8, 1, 8),
            ("orange", 6, 6, 1, 4, 4, 1),
        ],
    }.items():
        mesh(name, boxes)
        item(name, name)
    mesh(
        "eccentric",
        [("steel", 4, 7, 0, 8, 2, 2), ("orange", 9, 5, 0, 3, 6, 2), ("gun", 6, 6, -0.2, 4, 4, 1, {"north": "pivot"})],
    )
    mesh("vane", [("steel", 7, 5, 0, 2, 6, 1), ("orange", 6, 10, 0, 4, 1, 1), ("rim", 7, 7, -0.5, 2, 2, 1)])
    mesh(
        "rod_cap",
        [("steel", 6, 1, 6, 4, 8, 4), ("orange", 5, 7, 5, 6, 2, 6), ("rim", 6, 7, 2, 4, 3, 3, {"north": "pivot"})],
    )
    mesh(
        "rocker",
        [("gun", -4, 7, 3, 24, 3, 6), ("steel", -4, 10, 3, 24, 1, 6), ("orange", 6, 6, 2, 4, 5, 4, {"north": "pivot"})],
    )
    mesh("index", [("orange", 5, 5, 0, 6, 2, 1), ("ceramic", 6, 6, 0, 2, 1, 1)])
    for i in "ab":
        mesh("full_" + i, [("orange", 5, 5, 0, 6, 6, 2, {"north": "out_" + i})])
