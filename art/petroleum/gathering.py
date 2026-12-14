"""Gathering works. One model pixel = 1/16 block. North (-Z) is front, +X operator left."""

from random import Random
from PIL import Image, ImageDraw
from paint import P, vary


def gathering(mesh, item, block, tile, put, bed, model, oils):
    # Cast direction plates. The cream tail, black cuts and orange point read in shade too.
    def enamel(name, pattern, transform=None):
        im = Image.new("RGB", (16, 16), P["rim"])
        pen = ImageDraw.Draw(im)
        pen.rectangle((0, 0, 15, 15), outline=P["steel"])
        for y, row in enumerate(pattern):
            for x, c in enumerate(row):
                if c != ".":
                    pen.rectangle(
                        (2 * x + 1, 2 * y + 1, 2 * x + 2, 2 * y + 2),
                        fill=P[{"o": "orange", "i": "ceramic", "s": "signal", "g": "alloy"}[c]],
                    )
        tile(name, im if transform is None else im.transpose(transform))

    arrow = ["...s...", "..sos..", ".soooo.", "oooosoo", "..iii..", "..iii..", "..iii.."]
    enamel("send", arrow)
    enamel("turn", arrow, Image.Transpose.ROTATE_270)
    enamel("gland", [".giiig.", "gi...ig", "i.ggg.i", "i.gog.i", "i.ggg.i", "gi...ig", ".giiig."])
    enamel("grease", [".iiii..", "iiiisso", "oiiisso", "ooissoo", "ooooooo", ".sssoo.", "......."])
    enamel("scale", ["..iii..", ".i...i.", "i..i..i", "i.....o", "i.....o", "...g...", "..ggg.."])
    for oil in oils:
        mesh(oil + "_plate", [("gun", 0, 0, 0, 4, 4, 0.38, {"north": oil})])

    # Staggered mineral chips and broken roller tracks tile without a dark edge.
    rng = Random(143)
    im = Image.new("RGB", (32, 32))
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), vary(P["gun"], rng.randint(-10, 7) - (3 if x % 9 < 4 else 0)))
    pen = ImageDraw.Draw(im)
    for j in range(130):
        x, y = rng.randrange(32), rng.randrange(32)
        pen.point((x, y), P["belt"])
        pen.point(((x + 1) % 32, y), vary(P["gun"], rng.randint(3, 22)))
    tile("asphalt", im)
    put("models/block/field/asphalt", dict(parent="minecraft:block/cube_all", textures=dict(all=model + "asphalt")))
    put("blockstates/asphalt", dict(variants={"": dict(model=model + "asphalt")}))
    item("asphalt", "asphalt")

    def stock(name, boxes):
        mesh(name, boxes)
        item(name, name)

    stock(
        "bitumen_bale",
        [
            ("belt", 1, 3, 2, 14, 10, 12),
            ("rim", 1, 7, 1.9, 14, 1, 12.2),
            ("gun", 6, 5, 1.5, 4, 5, 0.5, {"north": "bitumen"}),
        ]
        + [(mat, x, 2.6, 1.65, 1.5, 10.8, 12.7) for x, mat in [(3, "oxide"), (11.5, "orange")]]
        + [("steel", x, 6, 1, 2.5, 2, 1) for x in (2.5, 11)],
    )
    tin = [
        ("steel", 2, 3, 3, 12, 1, 10),
        ("steel", 2, 11, 3, 12, 1, 10),
        ("oxide", 3, 4, 2, 10, 7, 12),
        ("orange", 2, 5, 3, 12, 5, 10),
        ("alloy", 3, 11, 2, 10, 1, 12),
        ("gun", 4, 5, 1.8, 8, 5, 0.2, {"north": "grease"}),
        ("orange", 3, 12, 3, 10, 0.5, 10, {"up": "grease"}),
    ]
    stock("bearing_grease", tin)
    ring = []
    for z, d, mat in [(4, 8, "gun"), (3, 1, "steel"), (12, 1, "steel")]:
        for x, y, w, h in [(4, 1, 8, 3), (4, 12, 8, 3), (1, 4, 3, 8), (12, 4, 3, 8)]:
            ring.append((mat, x, y, z, w, h, d))
    for a in (3, 11):
        for b in (3, 11):
            ring.append(("alloy", a - 1, b - 1, 3.5, 4 if a == 3 else 3, 4 if b == 3 else 3, 9))
    for a in (4, 11):
        ring.extend([("orange", a, 5, 2.8, 1, 6, 10.4), ("oxide", 5, a, 2.8, 6, 1, 10.4)])
    stock("journal_bearing", ring)

    def move(boxes, x=0, y=0, z=0):
        return [(m, a + x, b + y, c + z, *tail) for m, a, b, c, *tail in boxes]

    def cylinder(x, y, r, start, length, material):
        return [
            (material, x - r, y - r + 1, start, 2 * r, 2 * r - 2, length),
            (material, x - r + 1, y - r, start, 2 * r - 2, 1, length),
            (material, x - r + 1, y + r - 1, start, 2 * r - 2, 1, length),
        ]

    def socket(z, front):
        return [
            ("alloy", 4, 4, z, 8, 8, 2, {"north" if front else "south": "out_a" if front else "inlet"}),
            ("orange" if front else "ceramic", 5, 5, z + 2 if front else z - 1, 6, 6, 1),
        ]

    def lateral(x, is_output):
        return [
            ("alloy", x, 4, 4, 2, 8, 8, {"west" if x == 0 else "east": "out_a" if is_output else "inlet"}),
            ("orange" if is_output else "ceramic", 2 if x == 0 else 13, 5, 5, 1, 6, 6),
        ]

    roller = (
        cylinder(8, 8, 2.75, 3.5, 9, "steel")
        + cylinder(8, 8, 2.35, 2, 1.5, "alloy")
        + [("orange", 6.25, 6.25, 1.25, 3.5, 3.5, 0.75, {"north": "gland"}), ("signal", 7.5, 9.6, 1.1, 1, 1, 0.75)]
    )
    for y in (5.1, 10.75):
        roller.append(("alloy", 7.5, y, 4, 1, 0.18, 8))
    for x in (5.1, 10.75):
        roller.append(("alloy", x, 7.5, 4, 0.18, 1, 8))
    mesh("roller", roller)
    flap = [("orange", 0.25, 6, 5, 1, 3, 6), ("steel", 0.2, 9, 4, 0.9, 1, 8)]
    mesh("flap", flap)
    mill = (
        bed
        + [
            ("gun", 2, 6, 3, 12, 3, 10),
            ("rim", 2, 6, 4, 1, 4, 8),
            ("gun", 2, 7, 12.5, 12, 6, 1),
            ("shadow", 1, 5, 4, 1.5, 4, 8),
            ("steel", 0, 4, 4, 3, 1, 8),
            ("alloy", 0, 5, 4, 3, 3, 1),
            ("alloy", 0, 5, 11, 3, 3, 1),
            ("rim", 2, 5, 1, 12, 3, 2),
            ("steel", 3, 6, 0.5, 3, 1, 0.5),
            ("orange", 10, 6, 0.5, 3, 1, 0.5),
            ("steel", 7, 4, 0.75, 2, 3, 1, {"north": "bolt"}),
            ("ceramic", 5, 0, 5, 6, 0.25, 6, {"down": "bolt"}),
            ("alloy", 4, 4, 14, 8, 8, 2, {"south": "out_a"}),
            ("gun", 6, 10, 13.5, 4, 4, 0.5, {"south": "bitumen"}),
        ]
        + lateral(14, False)
    )
    for x in (1, 14):
        mill.extend([("gun", x, 8, 2, 1, 6, 12), ("orange", x - 0.5, 14, 2, 2, 1, 12), ("steel", x, 9, 1, 1, 4, 1)])
    block("grease_mill", mill, move(roller, -3.25, 3.3) + move(roller, 3.25, 3.3) + flap)

    # Dual slide beds. Each ram strokes along the pipe axis. The valve cap rises as the cam passes.
    ram = cylinder(8, 8, 2, 4, 4, "steel") + [
        ("orange", 6.5, 6.5, 3.25, 3, 3, 0.75, {"north": "gland"}),
        ("edge", 7.25, 7.25, 7, 1.5, 1.5, 5),
    ]
    mesh("ram", ram)
    disc = [("steel", 7.5, 11.5, 8, 1, 2, 1), ("orange", 6.75, 13.5, 7.25, 2.5, 0.75, 2.5)]
    mesh("check_disc", disc)
    station = (
        bed
        + socket(0, True)
        + socket(14, False)
        + disc[:1]
        + [
            ("gun", 2, 6, 3, 12, 3, 10),
            ("alloy", 5, 6, 11, 6, 6, 3),
            ("gun", 6.5, 8, 4, 3, 4, 7),
            ("gun", 1, 6, 3, 1, 4, 10),
            ("gun", 14, 6, 3, 1, 4, 10),
            ("steel", 0.75, 6, 4, 1, 1, 8),
            ("steel", 14.25, 6, 4, 1, 1, 8),
            ("alloy", 0.5, 7, 5, 1, 3, 6, {"west": "meter"}),
            ("alloy", 14.5, 7, 5, 1, 3, 6, {"east": "meter"}),
            ("orange", 0.65, 10, 3, 1, 1, 10),
            ("orange", 14.35, 10, 3, 1, 1, 10),
            ("orange", 6, 12, 4, 4, 0.5, 3, {"up": "send"}),
            ("steel", 1, 4, 1, 3, 3, 2, {"north": "bolt"}),
            ("steel", 12, 4, 1, 3, 3, 2, {"north": "meter"}),
        ]
    )
    icons = disc
    for x in (4, 12):
        station.extend(
            cylinder(x, 11, 2.5, 9, 5, "gun")
            + cylinder(x, 11, 2.7, 9, 1, "oxide")
            + [("steel", x - 2, 13.5, 10, 4, 0.5, 3), ("orange", x - 1, 7, 2, 2, 2, 9)]
        )
        icons += move(ram, x - 8, 3, 1)
    block("transfer_station", station, icons)

    # Direction and material use different signs. A downstream arrow always points toward local -Z.
    straight = socket(0, True) + socket(14, False) + [("gun", 5, 5, 3, 6, 6, 10)]
    body = straight + cylinder(8, 8, 4, 4, 8, "alloy") + [("rim", 5, 12, 5, 6, 1, 6, {"up": "send"})]
    wheel = [
        ("orange", 4, 15, 7, 8, 1, 2),
        ("orange", 4, 9, 7, 8, 1, 2),
        ("orange", 4, 10, 7, 1, 5, 2),
        ("orange", 11, 10, 7, 1, 5, 2),
        ("oxide", 5, 12, 7, 6, 1, 2),
        ("steel", 7, 11.5, 6, 2, 2, 3),
        ("ceramic", 7.5, 13.5, 6.75, 1, 2, 1.5),
        ("signal", 9.5, 14.5, 6, 2, 1.5, 1),
    ]
    mesh("stop_wheel", wheel)
    block(
        "stop_valve",
        straight
        + [
            ("alloy", 4, 5, 5, 8, 5, 6),
            ("steel", 7, 9, 8, 2, 4, 2),
            ("gun", 6, 11, 9, 4, 3, 2),
            ("rim", 6, 11, 2.5, 4, 1, 4, {"up": "send"}),
            ("alloy", 3.6, 5, 6, 0.5, 5, 5, {"west": "gland"}),
            ("alloy", 11.9, 5, 6, 0.5, 5, 5, {"east": "gland"}),
        ],
        wheel,
    )
    block(
        "check_valve",
        body
        + [
            ("orange", 3.5, 5, 4, 1, 6, 2),
            ("orange", 11.5, 5, 4, 1, 6, 2),
            ("steel", 3.5, 6, 7, 1, 4, 4, {"west": "gland"}),
            ("steel", 11.5, 6, 7, 1, 4, 4, {"east": "gland"}),
        ],
    )
    needle = [("signal", 7.7, 10, 5.5, 0.6, 4.5, 0.375), ("steel", 7.25, 9.5, 5.25, 1.5, 1.5, 0.625)]
    mesh("needle", needle)
    block(
        "flow_meter",
        straight
        + [
            ("alloy", 4, 4, 6, 8, 11, 4),
            ("rim", 3.5, 7, 6, 9, 9, 4, {"north": "scale", "south": "meter", "west": "scale", "east": "scale"}),
            ("steel", 3.4, 15.5, 5.9, 9.2, 0.5, 4.2),
            ("orange", 4, 6, 5.9, 8, 1, 4.2),
            ("gun", 5, 10, 10, 6, 1.5, 4, {"up": "send"}),
        ],
        needle,
    )
    branch = (
        socket(14, False)
        + lateral(0, True)
        + lateral(14, True)
        + [
            ("gun", 3, 5, 5, 10, 6, 6),
            ("alloy", 5, 4, 4, 6, 8, 9),
            ("steel", 4, 6, 3, 8, 5, 1),
            ("rim", 5, 12, 5, 6, 1, 6, {"up": "turn"}),
        ]
    )
    selector = [("orange", 7, 10, 2, 6, 1.5, 1), ("signal", 11.5, 9.25, 2, 1.5, 3, 1), ("rim", 7, 9.75, 1.5, 2, 2, 1)]
    mesh("selector", selector)
    block("priority_valve", branch, selector)
    crossing = (
        straight
        + lateral(14, True)
        + lateral(0, False)
        + [
            ("steel", 3, 6, 6, 2, 8, 4),
            ("steel", 11, 6, 6, 2, 8, 4),
            ("gun", 3, 12, 6, 10, 4, 4, {"up": "turn"}),
            ("orange", 10, 11, 5.75, 1, 5, 4.5),
            ("rim", 6, 11, 2, 4, 1, 4, {"up": "send"}),
        ]
    )
    block("line_crossing", crossing)
    block(
        "tank_switch",
        [
            ("alloy", 3, 2, 13, 10, 12, 3),
            ("gun", 4, 3, 7, 8, 10, 6),
            ("steel", 4, 4, 6, 8, 2, 1),
            ("rim", 5, 8, 6, 6, 5, 1, {"north": "latch"}),
            ("oxide", 5, 2, 3, 6, 4, 4),
            ("alloy", 6, 3, 0, 4, 2, 4),
            ("orange", 5, 13, 8, 6, 0.5, 5, {"up": "send"}),
        ],
    )
