"""Power Lathe cross slide, spindle and feed screw. Same parts for both client paths."""
import base64
import json
import math
from uuid import NAMESPACE_URL, uuid5

from PIL import Image
from paint import PALETTE, grain, png

# Native Minecraft model coordinates. Keep the cutter behind the outside edge of
# the stock. The slide carries both the cutter and the geared feed wheel.
LATHE = {
    "spindle": [("alloy", 4.25, 10, 5, 1, 4, 4), ("steel", 5.25, 11.5, 6.5, 6.75, 1, 1),
                ("edge", 5.25, 10, 6, 1, 1, 2), ("steel", 5.25, 13, 6, 1, 1, 2),
                ("steel", 5.25, 11, 5, 1, 2, 1), ("orange", 5.25, 11, 8, 1, 2, 1)],
    "carriage": [("alloy", 6.5, 8.75, 2, 3, 1, 5), ("orange", 6.5, 9.75, 2, 3, 1, 3)],
    "tool_post": [("gun", 7, 10.75, 3, 2, 2, 2), ("edge", 7.5, 11.5, 5, 1, 1, 1.5)],
    "handwheel": [("steel", 7, 9, 1, 2, 2, 1), ("oxide", 8, 10, 0, 1, 1, 1)],
}
PIVOTS = dict(root=(8, 0, 8), spindle=(5, 12, 7), carriage=(8, 8.75, 3),
              tool_post=(8, 11, 4), handwheel=(8, 10, 2))
PARENTS = dict(spindle="root", carriage="root", handwheel="carriage", tool_post="carriage")
# Bedrock channels. The spindle makes two turns per cycle. Withdraw the tool
# before the rapid return. Loop endpoints coincide in physical space.
TRACKS = {
    "spindle": ("rotation", [(i/4, (i*90, 0, 0)) for i in range(9)]),
    "carriage": ("position", [(0, (0, 0, 0)), (1.25, (-2.5, 0, 0)), (1.5, (-2.5, 0, 0)),
                              (1.875, (0, 0, 0)), (2, (0, 0, 0))]),
    "tool_post": ("position", [(0, (0, 0, 0)), (1.25, (0, 0, 0)), (1.5, (0, 0, -1)),
                               (1.875, (0, 0, -1)), (2, (0, 0, 0))]),
    "handwheel": ("rotation", [(t, (0, 0, 72*x)) for t, x in
                               [(0, 0), (.625, 1.25), (1.25, 2.5), (1.5, 2.5),
                                (1.6875, 1.25), (1.875, 0), (2, 0)]])
}
CLIP = "animation.power_lathe.turn"


def export_rig(assets, put, args):
    colors = sorted({p[0] for pieces in LATHE.values() for p in pieces})
    atlas = Image.new("RGBA", (32, 64))
    for i, color in enumerate(colors):
        atlas.paste(grain(color, 32, 8), (0, i*8))
    bones = []
    for name, (x, y, z) in PIVOTS.items():
        bone = dict(name=name, pivot=[8-x, y, z-8])
        if name != "root":
            bone.update(parent=PARENTS[name], cubes=[])
            for color, a, b, c, w, h, d in LATHE[name]:
                assert 2*(w+d) <= 32 and d+h <= 8
                bone["cubes"].append(dict(origin=[8-a-w, b, c-8], size=[w, h, d],
                                          uv=[0, colors.index(color)*8]))
        bones.append(bone)
    description = dict(identifier="geometry.exora.power_lathe", texture_width=32, texture_height=64,
                       visible_bounds_width=2, visible_bounds_height=2, visible_bounds_offset=[0, .5, 0])
    put("geo/object/power_lathe.geo", {"format_version": "1.12.0",
        "minecraft:geometry": [dict(description=description, bones=bones)]})
    clip = dict(loop=True, animation_length=2, bones={name: {channel: dict(keys)}
                                                    for name, (channel, keys) in TRACKS.items()})
    put("animations/object/power_lathe.animation", dict(format_version="1.8.0", animations={CLIP: clip}))
    assets["textures/object/power_lathe.png"] = png(atlas)
    if args.blockbench:
        blockbench(args.blockbench, atlas, colors)
    if args.blend:
        blender(args.blend, colors)


def blockbench(path, atlas, colors):
    def key(name):
        return str(uuid5(NAMESPACE_URL, "exora/power_lathe/" + name))

    elements, groups, animators = [], {}, {}
    for name, (x, y, z) in PIVOTS.items():
        children = []
        groups[name] = dict(name=name, uuid=key(name), origin=[x-8, y, z-8], children=children)
        if name == "root":
            continue
        groups[PARENTS[name]]["children"].append(groups[name])
        for i, (color, a, b, c, w, h, d) in enumerate(LATHE[name]):
            part = f"{name}_{i}"
            children.append(key(part))
            faces = {f: dict(texture=0) for f in ("north", "east", "south", "west", "up", "down")}
            elements.append({"name": part, "type": "cube", "uuid": key(part), "from": [a-8, b, c-8],
                             "to": [a-8+w, b+h, c-8+d], "faces": faces, "uv_offset": [0, colors.index(color)*8]})
        kind, keys = TRACKS[name]
        frames = []
        for t, (x, y, z) in keys:
            frames.append(dict(channel=kind, time=t, interpolation="linear", uuid=key(name+str(t)),
                               data_points=[dict(x=str(x), y=str(y), z=str(z))]))
        animators[key(name)] = dict(name=name, type="bone", keyframes=frames)
    animation = dict(name=CLIP, uuid=key(CLIP), length=2, loop="loop", animators=animators)
    source = "data:image/png;base64," + base64.b64encode(png(atlas)).decode()
    project = dict(meta=dict(format_version="4.10", model_format="geckolib_model", box_uv=True),
                   name="power_lathe", model_identifier="power_lathe", geckolib_model_type="Object",
                   geckolib_modid="exora", resolution=dict(width=32, height=64),
                   elements=elements, outliner=[groups["root"]], animations=[animation],
                   textures=[dict(uuid=key("atlas"), name="power_lathe.png", source=source, mode="bitmap")])
    path.write_text(json.dumps(project, indent=2), encoding="utf8")


def blender(path, colors):
    import bpy
    scene = bpy.data.scenes.new("Exora Power Lathe")
    bpy.context.window.scene = scene
    scene.render.fps = 48
    scene.frame_start, scene.frame_end = 1, 97
    finishes, rig = {}, {}
    for name in colors:
        mat = bpy.data.materials.new(name)
        mat.diffuse_color = [((v / 255 + .055) / 1.055) ** 2.4 for v in bytes.fromhex(PALETTE[name])] + [1]
        finishes[name] = mat
    for name, (x, y, z) in PIVOTS.items():
        bpy.ops.object.empty_add(location=((x-8)/16, (z-8)/16, y/16))
        obj = rig[name] = bpy.context.object
        obj.name, obj.empty_display_size = name, .08
        if name == "root":
            continue
        obj.parent = rig[PARENTS[name]]
        obj.matrix_parent_inverse = obj.parent.matrix_world.inverted()
        for i, (color, a, b, c, w, h, d) in enumerate(LATHE[name]):
            bpy.ops.mesh.primitive_cube_add(size=1, location=((a+w/2-x)/16, (c+d/2-z)/16, (b+h/2-y)/16))
            cube = bpy.context.object
            cube.parent, cube.name = obj, f"{name}_{i}"
            cube.dimensions = w/16, d/16, h/16
            cube.data.materials.append(finishes[color])
    for name, (kind, keys) in TRACKS.items():
        obj = rig[name]
        origin = obj.location.copy()
        for t, (x, y, z) in keys:
            if kind == "rotation":
                obj.rotation_euler = math.radians(x), -math.radians(z), math.radians(y)
                prop = "rotation_euler"
            else:
                obj.location = origin.x-x/16, origin.y+z/16, origin.z+y/16
                prop = "location"
            obj.keyframe_insert(data_path=prop, frame=1+round(t*48))
        action = obj.animation_data.action
        for curve in action.layers[0].strips[0].channelbags[0].fcurves:
            for point in curve.keyframe_points:
                point.interpolation = "LINEAR"
    scene.frame_set(73)
    # The retract position moves the blade away from the stock for the fast return.
    tip = rig["tool_post"].matrix_world.translation
    assert math.isclose(tip.x, 2.5/16) and math.isclose(tip.y, -5/16)
    scene.frame_set(1)
    bpy.ops.wm.save_as_mainfile(filepath=str(path.resolve()), copy=True)
