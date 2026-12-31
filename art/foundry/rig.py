"""Power Lathe cross slide, spindle and feed screw. Same parts for both client paths."""
import base64
import json
import math
from uuid import NAMESPACE_URL, uuid5

from PIL import Image
from paint import PALETTE, grain, png

# Both production renderers read these four groups. Last four spindle pieces are the radial jaws.
LATHE = {
    "spindle": [("rim", 11.75, 9, 6.625, .5, 4, 2.75),
                ("alloy", 11.75, 9.625, 6, .5, 2.75, .625),
                ("alloy", 11.75, 9.625, 9.375, .5, 2.75, .625),
                ("steel", 11.5, 9.375, 6.375, .25, 3.25, 3.25),
                ("steel", 11.125, 10.5, 6.125, .625, 1, 1.125),
                ("edge", 11.125, 10.5, 8.75, .625, 1, 1.125),
                ("steel", 11.125, 9.125, 7.5, .625, 1.125, 1),
                ("orange", 11.125, 11.75, 7.5, .625, 1.125, 1)],
    "carriage": [("alloy", 3.875, 7.5, 3, 2.25, .75, 7.25),
                 ("gun", 3.875, 5.25, 1.875, 2.25, 3, 1.125),
                 ("orange", 3.875, 8.25, 2, 2.25, .5, 5.5),
                 ("steel", 4.125, 8.75, 2, 1.75, .375, 5.5)],
    "tool_post": [("alloy", 4.125, 9.125, 2.375, 1.75, .75, 2.375),
                  ("gun", 4.25, 9.875, 2.625, 1.5, 1.75, 2),
                  ("steel", 4.5, 11.625, 3.125, 1, .625, 1),
                  ("orange", 4.75, 10.625, 4.625, .5, .75, .625),
                  ("edge", 4.8125, 10.875, 5.25, .375, .25, .5)],
    "handwheel": [("alloy", 4.625, 6.25, 1.25, .75, .75, .625),
                  ("steel", 4.25, 6.375, .75, 1.5, .5, .5),
                  ("steel", 4.25, 5.5, .75, 1.5, .375, .5),
                  ("steel", 4.25, 7.375, .75, 1.5, .375, .5),
                  ("steel", 3.875, 5.6875, .75, .375, 1.875, .5),
                  ("steel", 5.75, 5.6875, .75, .375, 1.875, .5),
                  ("orange", 5.625, 6.375, .125, .5, .5, .625)]
}
PIVOTS = dict(root=(8, 0, 8), spindle=(11.75, 11, 8), carriage=(5, 7.5, 3),
              tool_post=(5, 11, 4), handwheel=(5, 6.625, 1))
PARENTS = dict(spindle="root", carriage="root", handwheel="carriage", tool_post="carriage")
CLIP = "animation.power_lathe.turn"


def tracks(axle=False):
    # Full-rate editor previews. The game evaluates the same moves against paid FE in Turning.java.
    duration = 3 if axle else 2
    feed = ([(0,0),(.12,0),(.32,1.625),(.4,1.625),(.5,4.375),(.58,4.375),(.78,6),(.88,6),(1,0)]
            if axle else [(0,0),(.12,0),(.54,6),(.6,6),(.68,3),(.88,3),(1,0)])
    cross = ([(0,0),(.12,1.5),(.32,1.5),(.4,0),(.5,0),(.58,1.5),(.78,1.5),(.88,0),(1,0)]
             if axle else [(0,0),(.12,1.5),(.54,1.5),(.6,0),(.68,0),(.72,1.5),(.78,2.25),(.88,0),(1,0)])
    return {
        "spindle": ("rotation", [(i/8, (i*90, 0, 0)) for i in range(duration*8+1)]),
        "carriage": ("position", [(round(t*duration, 3), (-x, 0, 0)) for t, x in feed]),
        "tool_post": ("position", [(round(t*duration, 3), (0, 0, z)) for t, z in cross]),
        "handwheel": ("rotation", [(round(t*duration, 3), (0, 0, 60*x)) for t, x in feed])
    }


TRACKS = tracks()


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
                # Explicit face rectangles keep sub-pixel spokes off zero-width box UV seams.
                uv = {}
                for side, width, height in (("north", w, h), ("south", w, h), ("west", d, h),
                                            ("east", d, h), ("up", w, d), ("down", w, d)):
                    uv[side] = dict(uv=[1, colors.index(color)*8+.25],
                                    uv_size=[max(1, 2*width), min(7.5, max(1, 2*height))])
                bone["cubes"].append(dict(origin=[8-a-w, b, c-8], size=[w, h, d],
                                          uv=uv))
        bones.append(bone)
    description = dict(identifier="geometry.exora.power_lathe", texture_width=32, texture_height=64,
                       visible_bounds_width=2, visible_bounds_height=2, visible_bounds_offset=[0, .5, 0])
    put("geo/object/power_lathe.geo", {"format_version": "1.12.0",
        "minecraft:geometry": [dict(description=description, bones=bones)]})
    clips = {name: dict(loop=False, animation_length=duration,
                        bones={bone: {channel: dict(keys)} for bone, (channel, keys) in motion.items()})
             for name, duration, motion in [(CLIP, 2, TRACKS), ("animation.power_lathe.axle", 3, tracks(True))]}
    put("animations/object/power_lathe.animation", dict(format_version="1.8.0", animations=clips))
    assets["textures/object/power_lathe.png"] = png(atlas)
    if args.blockbench:
        blockbench(args.blockbench, atlas, colors)
    if args.blend:
        blender(args.blend, colors)


def blockbench(path, atlas, colors):
    def key(name):
        return str(uuid5(NAMESPACE_URL, "exora/power_lathe/" + name))

    elements, groups = [], {}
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

    def clip(label, duration, tracks):
        animators = {}
        for name, (kind, keys) in tracks.items():
            frames = []
            for t, (x, y, z) in keys:
                frames.append(dict(channel=kind, time=t, interpolation="linear", uuid=key(label+name+str(t)),
                                   data_points=[dict(x=str(x), y=str(y), z=str(z))]))
            animators[key(name)] = dict(name=name, type="bone", keyframes=frames)
        return dict(name=label, uuid=key(label), length=duration, loop="once", animators=animators)

    source = "data:image/png;base64," + base64.b64encode(png(atlas)).decode()
    project = dict(meta=dict(format_version="4.10", model_format="geckolib_model", box_uv=True),
                   name="power_lathe", model_identifier="power_lathe", geckolib_model_type="Object",
                   geckolib_modid="exora", resolution=dict(width=32, height=64),
                   elements=elements, outliner=[groups["root"]],
                   animations=[clip(CLIP, 2, TRACKS), clip("animation.power_lathe.axle", 3, tracks(True))],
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
    scene.frame_set(1+round(1.2*48))
    # The retract position moves the blade away from the stock for the fast return.
    tip = rig["tool_post"].matrix_world.translation
    assert math.isclose(tip.x, 3/16) and math.isclose(tip.y, -4/16)
    scene.frame_set(1)
    bpy.ops.wm.save_as_mainfile(filepath=str(path.resolve()), copy=True)
