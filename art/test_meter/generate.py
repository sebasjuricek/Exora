"""Exora's original Electrical bench meter. Regenerate the test model without editor dependencies."""
import argparse
import base64
import json
import math
from pathlib import Path
import struct
import sys
from uuid import NAMESPACE_URL, uuid5
import zlib

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/gameTest/resources/assets/exora"
PALETTE = ("33383a", "e0d2ae", "b66a40", "ffc658")
WIDTH, HEIGHT = 64, 128
PIVOT = (0, 5, -5)
CLIP = "animation.test_meter.sweep"
KEYS = [(0, 0), (0.5, 48), (1.5, -48), (2, 0)]
# Bedrock coordinates in pixels. One 32-row box UV strip per finish.
# Bone, part, lower corner, size, palette index
PARTS = [
    ("root", "foot", (-8, 0, -5), (16, 2, 10), 0),
    ("root", "trim", (-8, 2, -5), (16, 1, 10), 2),
    ("root", "case", (-7, 3, -3), (14, 10, 7), 0),
    ("root", "bezel", (-6, 4, -3.5), (12, 8, 1), 2),
    ("root", "dial", (-5.5, 4.5, -4), (11, 7, 1), 1),
    ("root", "bridge", (-4, 15, 0), (8, 1, 2), 2),
    ("root", "lamp", (-2, 12, -4), (4, 1, 1), 3),
    ("root", "spindle", (-1, 4, -6), (2, 2, 1), 0),
    ("needle", "pointer", (-0.5, 5, -5), (1, 5, 1), 2),
    ("needle", "tip", (-0.5, 9, -5.25), (1, 1, 1), 0),
]
for x in (-4, 3):
    PARTS.append(("root", f"handle_{x}", (x, 13, 0), (1, 2, 2), 2))
    PARTS.append(("root", f"terminal_{x}", (x, 3, 4), (1, 3, 1), 1))
for x, y in [(-4, 8), (-2.5, 10), (0, 10.5), (2.5, 10), (4, 8)]:
    PARTS.append(("root", f"mark_{x}", (x - 0.5, y, -4.2), (1, 1, 1), 0))


def texture(mask=False):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    pixels = bytearray()
    for y in range(HEIGHT):
        pixels.append(0)
        band = y // 32
        for x in range(WIDTH):
            # GeckoLib 4.9.6 treats any nonzero RGBA word as a marked pixel.
            if mask and band != 3:
                pixels.extend(bytes(4))
                continue
            rgb = bytes.fromhex(PALETTE[band])
            shade = 0 if band == 3 else (x * 3 + y * 7) % 9 - 4
            pixels.extend(c + shade for c in rgb)
            pixels.append(255)
    header = struct.pack(">IIBBBBB", WIDTH, HEIGHT, 8, 6, 0, 0, 0)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header)
            + chunk(b"IDAT", zlib.compress(pixels, 0)) + chunk(b"IEND", b""))


def export():
    bones = [{"name": "root", "pivot": [0, 0, 0], "cubes": []},
             {"name": "needle", "parent": "root", "pivot": PIVOT, "cubes": []}]
    for group, _, origin, size, material in PARTS:
        x, y, z = size
        assert 2 * (x + z) <= WIDTH and y + z <= 32
        bone = next(b for b in bones if b["name"] == group)
        bone["cubes"].append(dict(origin=origin, size=size, uv=[0, material * 32]))
    desc = dict(identifier="geometry.exora.test_meter", texture_width=WIDTH, texture_height=HEIGHT,
                visible_bounds_width=2, visible_bounds_height=2, visible_bounds_offset=[0, 0.5, 0])
    model = {"format_version": "1.12.0", "minecraft:geometry": [dict(description=desc, bones=bones)]}
    rotation = {str(t): [0, 0, angle] for t, angle in KEYS}
    clip = dict(loop=True, animation_length=2, bones={"needle": dict(rotation=rotation)})
    animations = {"format_version": "1.8.0", "animations": {CLIP: clip}}
    return {
        "geo/object/test_meter.geo.json": (json.dumps(model, indent=2) + "\n").encode(),
        "animations/object/test_meter.animation.json": (json.dumps(animations, indent=2) + "\n").encode(),
        "textures/object/test_meter.png": texture(),
        "textures/object/test_meter_glowmask.png": texture(True)
    }


def blockbench(path):
    def uid(name):
        return str(uuid5(NAMESPACE_URL, "exora/test_meter/" + name))

    def group(name, pivot):
        return dict(name=name, uuid=uid(name), origin=pivot, children=[])

    root = group("root", [0, 0, 0])
    needle = group("needle", PIVOT)
    cubes = []
    for bone, name, (x, y, z), (w, h, d), finish in PARTS:
        # Blockbench's editor reflects the Bedrock X axis.
        faces = {face: dict(texture=0) for face in ("north", "east", "south", "west", "up", "down")}
        cubes.append({"name": name, "type": "cube", "uuid": uid(name), "from": [-x-w, y, z],
                      "to": [-x, y+h, z+d], "faces": faces, "uv_offset": [0, 32 * finish]})
        (root if bone == "root" else needle)["children"].append(uid(name))
    root["children"].append(needle)
    frames = [dict(channel="rotation", time=t, interpolation="linear", uuid=uid(str(t)),
                   data_points=[dict(x="0", y="0", z=str(angle))]) for t, angle in KEYS]
    animator = dict(name="needle", type="bone", keyframes=frames)
    animation = dict(name=CLIP, uuid=uid(CLIP), length=2, loop="loop", animators={uid("needle"): animator})
    atlas = "data:image/png;base64," + base64.b64encode(texture()).decode()
    project = dict(meta=dict(format_version="4.10", model_format="geckolib_model", box_uv=True),
                   name="test_meter", model_identifier="test_meter", geckolib_model_type="Object",
                   geckolib_modid="exora", resolution=dict(width=WIDTH, height=HEIGHT),
                   elements=cubes, outliner=[root], animations=[animation],
                   textures=[dict(uuid=uid("atlas"), name="test_meter.png", source=atlas, mode="bitmap")])
    path.write_text(json.dumps(project, indent=2), encoding="utf8")


def blender(path):
    import bpy
    # A separate scene leaves any open work intact. Save a copy only.
    scene = bpy.data.scenes.new("Exora meter")
    bpy.context.window.scene = scene
    scene.render.fps = 24
    scene.frame_start, scene.frame_end = 1, 49

    def xyz(x, y, z):
        return (-x / 16, z / 16, y / 16)

    materials = []
    for color in PALETTE:
        mat = bpy.data.materials.new(color)
        mat.diffuse_color = [((v / 255 + 0.055) / 1.055) ** 2.4 for v in bytes.fromhex(color)] + [1]
        materials.append(mat)
    bpy.ops.object.empty_add(location=xyz(*PIVOT))
    pivot = bpy.context.object
    pivot.name = "needle"
    for bone, name, origin, size, finish in PARTS:
        center = xyz(*(a + b / 2 for a, b in zip(origin, size)))
        bpy.ops.mesh.primitive_cube_add(size=1, location=center)
        cube = bpy.context.object
        cube.name = name
        cube.dimensions = [abs(v) for v in xyz(*size)]
        cube.data.materials.append(materials[finish])
        if bone == "needle":
            cube.parent = pivot
            cube.location -= pivot.location
    for time, angle in KEYS:
        pivot.rotation_euler.y = -math.radians(angle)
        pivot.keyframe_insert(data_path="rotation_euler", frame=1 + round(time * 24))
    scene.frame_set(13)
    assert math.isclose(pivot.rotation_euler.y, -math.radians(48), abs_tol=1e-6)
    scene.frame_set(1)
    bpy.ops.wm.save_as_mainfile(filepath=str(path.resolve()), copy=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--blockbench", type=Path)
    parser.add_argument("--blend", type=Path)
    args = parser.parse_args(sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else None)
    for filename, content in export().items():
        target = ASSETS / filename
        if args.check:
            actual = target.read_bytes().replace(b"\r\n", b"\n") if filename.endswith(".json") else target.read_bytes()
            if actual != content:
                raise SystemExit(f"Stale export: {filename}")
        else:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(content)
    if args.blockbench:
        blockbench(args.blockbench)
    if args.blend:
        blender(args.blend)
    print(f"Verified {len(PARTS)} cubes, {len(KEYS)} keyframes, {WIDTH} x {HEIGHT} atlas")
