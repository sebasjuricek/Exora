"""Reassemble the shipped B6 geometry for Blockbench or Blender. No editor required for the clearance audit."""
from base64 import b64encode
from itertools import product
import json
from math import hypot, tau
from pathlib import Path
import re
import sys
from uuid import uuid5, NAMESPACE_URL

MAIN = Path(__file__).resolve().parents[2] / "src/main"
ART = MAIN / "resources/assets/exora"


def cells():
    yield "gas_turbine_hall", (-8, 0, -22)
    roles = (MAIN / "java/exora/industry/WorksSection.java").read_text(encoding="utf8")
    pattern = r"TURBINE_(\w+)\(FieldBlock.Kind.TURBINE, (-?\d+), (\d+), (\d+)\)"
    for role, x, y, z in re.findall(pattern, roles):
        yield "section_turbine_" + role.lower(), (-16 * int(x) - 8, 16 * int(y), 16 * int(z) - 22)


def key(name):
    return str(uuid5(NAMESPACE_URL, "exora/power_district/" + name))


def project():
    textures, ids, elements, groups = [], {}, [], []

    def group(name, origin):
        children = []
        groups.append(dict(name=name, uuid=key(name), origin=origin, children=children))
        return children

    def texture(ref):
        if ref not in ids:
            path = ART / "textures" / (ref.split(":")[1] + ".png")
            source = "data:image/png;base64," + b64encode(path.read_bytes()).decode()
            ids[ref] = len(ids)
            textures.append(dict(uuid=key(ref), name=path.name, id=str(ids[ref]), source=source, mode="bitmap"))
        return ids[ref]

    def add(name, offset, parent):
        model = json.loads((ART / "models/block/field" / (name + ".json")).read_text())
        for n, cube in enumerate(model["elements"]):
            part = name + "_" + str(n)
            faces = {}
            for side in ("west", "east", "north", "south", "down", "up"):
                face = cube["faces"].get(side, {})
                tex = texture(model["textures"][face["texture"][1:]]) if face else None
                faces[side] = dict(texture=tex, uv=face.get("uv", [0, 0, 16, 16]))
            element = dict(name=part, type="cube", uuid=key(part), faces=faces)
            for point in ("from", "to"):
                element[point] = [round(v + d, 4) for v, d in zip(cube[point], offset)]
            elements.append(element)
            parent.append(key(part))

    shell = group("Casing", [0, 0, 0])
    plan = list(cells())
    assert len(set(p for _, p in plan)) == len(plan) == 64
    for name, offset in plan:
        add(name, offset, shell)
    add("turbine_shaft", (-8, 29, 0), group("Rotor", [0, 29, 0]))
    clearance(elements[:len(shell)], elements[len(shell):])
    frames = [dict(channel="rotation", time=n * .5, interpolation="linear", uuid=key(str(n)),
                   data_points=[dict(x=str(n * 90), y="0", z="0")]) for n in range(5)]
    spin = dict(name="spin", length=2, loop="loop", uuid=key("spin"),
                animators={key("Rotor"): dict(name="Rotor", type="bone", keyframes=frames)})
    return dict(meta=dict(format_version="4.10", model_format="free", box_uv=False), name="Power District",
                resolution=dict(width=16, height=16), textures=textures, elements=elements,
                outliner=groups, animations=[spin])


def clearance(casing, rotor):
    # End bells seat the shaft at +/-19. Check the entire moving span between them, at every angle.
    gap = float("inf")
    for wheel in rotor:
        x, y, z = wheel["from"]
        u, v, w = wheel["to"]
        radius = hypot(max(abs(y - 29), abs(v - 29)), max(abs(z), abs(w)))
        for fixed in casing:
            a, b, c = fixed["from"]
            d, e, f = fixed["to"]
            if max(x, a, -19) >= min(u, d, 19):
                continue
            distance = hypot(max(0, b - 29, 29 - e), max(0, c, -f))
            assert distance > radius, (wheel["name"], fixed["name"], distance, radius)
            gap = min(gap, distance - radius)
    print(f"{len(casing)} fixed and {len(rotor)} moving cuboids. Minimum clearance {gap:.3f} px.")


def blender(path, rig):
    import bpy

    bpy.ops.wm.read_factory_settings(use_empty=True)
    boxes = {box["uuid"]: box for box in rig["elements"]}
    for group in rig["outliner"]:
        vertices, faces = [], []
        origin = group["origin"][1]
        for ident in group["children"]:
            box = boxes[ident]
            base = len(vertices)
            for x, y, z in product(*zip(box["from"], box["to"])):
                vertices.append((x / 16, -z / 16, (y - origin) / 16))
            for quad in [(0, 2, 6, 4), (1, 5, 7, 3), (0, 4, 5, 1), (2, 3, 7, 6), (0, 1, 3, 2), (4, 6, 7, 5)]:
                faces.append([base + i for i in quad])
        mesh = bpy.data.meshes.new(group["name"])
        mesh.from_pydata(vertices, [], faces)
        assert not mesh.validate()
        obj = bpy.data.objects.new(group["name"], mesh)
        bpy.context.collection.objects.link(obj)
        obj.location.z = origin / 16
        if group["name"] == "Rotor":
            for step in range(5):
                obj.rotation_euler.x = tau * step / 4
                obj.keyframe_insert(data_path="rotation_euler", frame=1 + 12 * step)
    scene = bpy.context.scene
    scene.frame_end = 48
    scene.frame_set(13)
    assert abs(bpy.data.objects["Rotor"].matrix_world[1][2] + 1) < .00001
    scene.frame_set(1)
    bpy.ops.wm.save_as_mainfile(filepath=str(path.resolve()))


if __name__ == "__main__":
    rig = project()
    if sys.argv[-1].endswith(".blend"):
        blender(Path(sys.argv[-1]), rig)
    elif sys.argv[-1].endswith(".bbmodel"):
        Path(sys.argv[-1]).write_text(json.dumps(rig), encoding="utf8")
