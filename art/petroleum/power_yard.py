"""Tower Yard distribution. All feed terminals have paired ceramic keys."""

from PIL import Image, ImageDraw
from paint import P, grain, png


def power_yard(mesh, item, put, tile, model, directions, assets):
    # Broad scale with an inset ivory dial, ticks and a moving copper hand.
    for live in (False, True):
        dial = grain("rim")
        d = ImageDraw.Draw(dial)
        d.rectangle((1, 1, 30, 30), P["alloy"], P["steel"])
        d.rectangle((3, 4, 28, 25), P["ceramic"], P["shadow"])
        d.arc((5, 8, 26, 30), 192, 345, P["oxide"], 2)
        for x, y in [(7, 16), (10, 12), (15, 11), (20, 12), (24, 16)]:
            d.rectangle((x, y, x + 1, y + 2), P["gun"])
        d.line((15, 21, 22 if live else 7, 12 if live else 17), P["orange"] if live else P["gun"], 2)
        d.rectangle((13, 20, 17, 23), P["shadow"])
        d.rectangle((10, 27, 21, 28), P["signal"] if live else P["shadow"])
        tile("watt_live" if live else "watt", dial)

    def facing(parts, name, **conds):
        for i, d in enumerate(directions):
            parts.append(dict(when=dict(facing=d, **conds), apply=dict(model=model + name, y=90 * i)))

    def keyed(x, y, z, l):
        return [("ceramic", x, y, z, l, 5, 5), ("gun", x, y + 5, z, l, 0.5, 5)] + [
            ("orange", x, y + 4.25, z + i, l, 1.5, 0.65) for i in (1, 3)
        ]

    def finish(name, main, parts, icon):
        mesh(name, main)
        facing(parts, name)
        put("blockstates/" + name, dict(multipart=parts))
        mesh(name + "_icon", main + icon)
        item(name, name + "_icon")

    name = "industrial_trunk"
    hub = [
        ("gun", 4, 4, 4, 8, 8, 8, dict(up="bolt", north="bolt", south="bolt", west="bolt", east="bolt", down="bolt"))
    ]
    arm = [("belt", 5, 5, 0, 6, 6, 4), ("steel", 4.5, 4.5, 2.5, 7, 7, 1.5)]
    for i in (0.25, 1.45):
        arm += [("orange", 4.75, 4.75, i, 6.5, 6.5, 0.65)]
    mesh(name, hub)
    mesh(name + "_arm", arm)
    parts = [dict(apply=dict(model=model + name))]
    for i, face in enumerate(directions + ["up", "down"]):
        parts.append(
            dict(
                when={face: "true"},
                apply=dict(
                    model=model + name + "_arm", y=(90 * i if i < 4 else 0), x=(270 if i == 4 else 90 if i == 5 else 0)
                ),
            )
        )
    put("blockstates/" + name, dict(multipart=parts))
    mesh(
        name + "_icon",
        hub
        + [("belt", 0, 5, 5, 16, 6, 6)]
        + [
            ("orange" if int(i) != 3 else "steel", x, 4.75, 4.75, 0.8, 6.5, 6.5)
            for i in (0.2, 1.55, 3)
            for x in (i, 15.2 - i)
        ],
    )
    item(name, name + "_icon")
    base = [("rim", 0, 0, 3, 16, 2, 10), ("steel", 1, 2, 4, 14, 0.6, 8), ("gun", 2, 2.6, 5, 12, 2, 6)]
    for x in (0, 13):
        base += keyed(x, 3, 5.5, 3)
    name = "industrial_meter"
    housing = base + [
        ("alloy", 3, 3, 4, 10, 8, 8),
        ("rim", 3, 10, 3.5, 10, 1.5, 9),
        ("orange", 4, 11.5, 4, 8, 0.5, 8),
        ("gun", 4, 4, 12, 8, 6, 0.3, dict(south="vent")),
        ("oxide", 4, 2.6, 3, 8, 1.4, 1, dict(north="straight")),
    ]
    parts = []
    for state in ("false", "true"):
        face = [("gun", 4, 4, 3, 8, 6, 1, dict(north="watt_live" if state == "true" else "watt"))]
        mesh("dial_" + state, face)
        facing(parts, "dial_" + state, lit=state)
    finish(name, housing, parts, face)
    name = "feeder_breaker"
    housing = base + [("gun", 5, 4, 5, 6, 3, 6), ("steel", 6, 6, 5.5, 4, 1, 5)]
    parts = []
    for state in ("true", "false"):
        z = 5 if state == "true" else 9
        y = 10 if state == "true" else 8
        lever = [("alloy", x, 7, z, 1, y - 6, 1.5) for x in (6, 9)] + [
            ("orange", 5, y, z - 0.25, 6, 2, 2, dict(up="stripe")),
            ("rim", 6, 4, 4.5, 4, 2, 0.5, dict(north="alarm" if state == "true" else "straight")),
        ]
        mesh("knife_" + state, lever)
        facing(parts, "knife_" + state, open=state)
    # A small pilot under the handle shows the retained manual request.
    for state in ("true", "false"):
        indicator = [("signal" if state == "true" else "shadow", 7, 2.6, 3, 2, 1, 1)]
        mesh("pilot_" + state, indicator)
        facing(parts, "pilot_" + state, lit=state)
    finish(name, housing, parts, lever + indicator)
    name = "level_ii_battery_bank"
    rack = [
        ("rim", 0, 0, 0, 16, 2, 16),
        ("weld", 1, 2, 1, 14, 12, 14),
        ("rim", 0, 13, 0, 16, 2, 16, dict(up="vent")),
        ("shadow", 2, 3, 0.5, 12, 9, 0.5),
        ("orange", 0, 12, 0, 16, 1, 2),
        ("alloy", 1, 3, 15, 14, 9, 0.5, dict(south="vent")),
    ]
    for x in (0, 14):
        rack += [("steel", x, 2, 0, 2, 10, 2), ("gun", x, 2, 14, 2, 11, 2)] + keyed(x, 5, 5.5, 2)
    for i in range(4):
        x = 2.5 + i * 2.9
        rack += [
            ("alloy", x, 4, 0, 2.35, 7, 1),
            ("gun", x + 0.25, 5, -0.2, 1.85, 3, 0.25),
            ("ceramic", x + 0.5, 9, -0.25, 1.35, 1.3, 0.5),
        ]
    parts = []
    for i in range(5):
        bars = [("signal" if j < i else "rim", 2.8 + j * 2.9, 3, -0.1, 1.8, 0.8, 0.6) for j in range(4)]
        mesh("rack_" + str(i), bars)
        facing(parts, "rack_" + str(i), charge_level=str(i))
    for state in ("true", "false"):
        tags = [
            ("gun", x, 12.75, -0.3, 3, 2, 0.5, dict(north="in" if (x == 12) == (state == "false") else "out"))
            for x in (1, 12)
        ]
        mesh("rack_keys_" + state, tags)
        facing(parts, "rack_keys_" + state, reversed=state)

    def pulse(key, y, front):
        lamp = [("signal", 7, y, front, 2, 0.9, 0.5)]
        mesh(key + "_lamp", lamp)
        facing(parts, key + "_lamp", lit="true")

    pulse(name, 12.9, -0.4)
    finish(name, rack, parts, bars + tags)
    name = "level_ii_charging_dock"
    dock = [
        ("rim", 1, 0, 1, 14, 2, 14),
        ("alloy", 1, 2, 2, 14, 2, 12),
        ("shadow", 3, 4, 3, 10, 1, 9),
        ("gun", 2, 4, 11, 12, 6, 3),
        ("steel", 2, 10, 11, 12, 1, 3),
        ("gun", 4, 2, 1, 8, 2, 1),
    ] + keyed(6, 3, 11, 4)
    for x in (1, 13):
        dock += [("steel", x, 4, 2, 2, 2, 9), ("orange", x, 6, 2, 2, 0.5, 9), ("gun", x, 4, 1, 2, 2, 1)]
    for x in (5, 9):
        dock += [("ceramic", x, 5, 9, 2, 3, 2), ("orange", x + 0.25, 5, 8.5, 1.5, 2, 0.5)]
    parts = []
    pulse(name, 3, 0.5)
    finish(name, dock, parts, [])

    for pack, name in enumerate(("level_ii_battery_cell", "level_ii_portable_battery")):
        models = []
        for charge in range(4):
            key = name + ("_" + str(charge) if charge else "")
            image = Image.new("RGBA", (32, 32))
            d = ImageDraw.Draw(image)

            def panel(x, y, w, h, k, edge=None):
                d.rectangle((x, y, x + w - 1, y + h - 1), P[k], P[edge] if edge else None)

            x = 4 if pack else 9
            w = 32 - 2 * x
            panel(x + 1, 6, w - 2, 23, "alloy", "shadow")
            panel(x, 8, w, 18, "gun", "rim")
            panel(x + 1, 8, 2, 17, "steel")
            panel(x + w - 4, 8, 3, 17, "rim")
            panel(x + 1, 7, w - 2, 2, "steel")
            panel(x + 2, 26, w - 4, 2, "rim")
            if pack:
                for a in (7, 22):
                    panel(a, 3, 4, 4, "ceramic", "rim")
                    panel(a + 1, 2, 2, 2, "signal")
                for a in (9, 19):
                    panel(a, 10, 4, 14, "alloy", "shadow")
                    panel(a + 1, 11, 1, 11, "steel")
                panel(11, 1, 10, 5, "rim")
                panel(13, 3, 6, 3, "ceramic")
                panel(14, 4, 4, 2, "shadow")
            else:
                panel(12, 3, 8, 4, "ceramic", "rim")
                panel(14, 1, 4, 3, "orange", "rim")
            panel(x, 11, w, 3, "oxide")
            panel(x + 1, 11, w - 3, 2, "orange")
            panel(13, 13, 6, 12, "alloy", "shadow")
            for i in range(3):
                panel(14, 21 - i * 3, 4, 2, "signal" if i < charge else "shadow")
            for a in (13, 17):
                panel(a, 7, 2, 4, "ceramic")
            assets["textures/item/" + key + ".png"] = png(image)
            models.append(dict(parent="minecraft:item/generated", textures=dict(layer0="exora:item/" + key)))
            if charge:
                put("models/item/" + key, models[-1])
        models[0]["overrides"] = [
            dict(predicate={"exora:charge": f}, model="exora:item/" + name + "_" + str(i + 1))
            for i, f in enumerate((0.00001, 0.5, 0.95))
        ]
        put("models/item/" + name, models[0])
