package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.model.data.ModelData;

@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class FieldRenderer implements BlockEntityRenderer<FieldUnit> {
    private static final Map<String, ModelResourceLocation> PARTS = new HashMap<>();

    @SubscribeEvent
    public static void models(ModelEvent.RegisterAdditional e) {
        for (String name : List.of("wheel", "piston", "flag", "float", "valve", "beam", "head", "shaft", "linkage",
                     "counter", "alarm_bolt", "alarm_burner", "alarm_out_a", "alarm_out_b", "alarm_inlet",
                     "alarm_field_oil", "brace", "live", "dark", "fault", "stopped", "token", "catch", "shutter",
                     "roller", "flap", "ram", "check_disc", "needle", "selector", "stop_wheel", "crude_oil_plate",
                     "field_oil_plate", "still_bottoms_plate", "bitumen_plate", "settled_oil_plate", "wet_gas_plate",
                     "industrial_gas_plate", "condensate_plate", "petrochemical_feedstock_plate", "eccentric", "vane",
                     "rod_cap", "rocker", "paddles", "platen", "hard_die", "soft_die", "sheet_tray", "fold_tray",
                     "full_a", "full_b", "index", "naphtha_plate", "motor_fuel_plate", "reel", "count_pin", "pulley",
                     "belt_link", "deck_arm", "band", "catch_pin", "liner_die", "liner_tray", "station_oil_plate",
                     "bulk_collar", "side_rod", "crosshead", "diesel_crank", "gate_face", "gate_arm", "carbon_slide",
                     "turbine_shaft", "alternator_hand", "line_open", "call_flag", "call_lamp",
                     "dial_hand", "selector_pin", "override_bar", "balance_tick")) {
            var part = ModelResourceLocation.standalone(
                    ResourceLocation.fromNamespaceAndPath("exora", "block/field/" + name));
            PARTS.put(name, part);
            e.register(part);
        }
    }
    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(FieldWorks.ENTITY.get(), ctx -> new FieldRenderer());
    }

    @Override
    public AABB getRenderBoundingBox(FieldUnit u) {
        if (u.kind == FieldBlock.Kind.TURBINE) return new AABB(u.getBlockPos()).inflate(3.1);
        return new AABB(u.getBlockPos())
                .inflate(2.25,
                        u.kind == FieldBlock.Kind.TOWER          ? 8.1
                                : u.kind == FieldBlock.Kind.SILO ? 3.1
                                                                 : 2.1,
                        2.25);
    }
    @Override
    public void render(FieldUnit u, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (u.getLevel() == null) return;
        var client = Minecraft.getInstance();
        boolean animate = client.options.screenEffectScale().get() > 0;
        float phase = animate ? u.motion(partial) : 0;
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - u.getBlockState().getValue(FieldBlock.FACING).toYRot()));
        pose.translate(-.5, 0, -.5);
        var rig = new Rig(u, pose, buffers, light, overlay);
        String lamp = switch (u.status()) {
            case RUN -> "live";
            case HELD, ISOLATED -> "stopped";
            case NO_FE -> "alarm_bolt";
            case NO_FUEL -> u.kind == FieldBlock.Kind.TURBINE || u.kind == FieldBlock.Kind.GAS_ENGINE || u.kind == FieldBlock.Kind.DIESEL ? "alarm_inlet" : "alarm_field_oil";
            case NO_CRUDE, NEED_FEED, NEED_SECOND -> "alarm_inlet";
            case NO_HEAT, NEED_GAS -> "alarm_burner";
            case FULL_A, FULL -> "alarm_out_a";
            case FULL_B -> "alarm_out_b";
            case IDLE -> "dark";
            default -> "fault";
        };
        if (u.kind == FieldBlock.Kind.TURBINE) {
            rig.part(lamp, 0, 0, -.3);
            if (u.assembled()) {
                rig.turbine(phase);
                TurbineSound.track(u);
            }
        } else if (u.kind == FieldBlock.Kind.GOVERNOR) {
            rig.governor(phase);
        } else if (u.kind == FieldBlock.Kind.DEPOT) {
            rig.part("reel", 0, u.stock() > 0 ? 2 : 0, -.65);
            rig.part("count_pin", Math.max(0, u.stock() - 1) * .004, 0, -.3);
        } else if (u.kind.gathering()) {
            if (u.assembled()) rig.gathering(phase, partial, animate);
        } else if (u.kind.process() || u.kind == FieldBlock.Kind.DIESEL || u.kind == FieldBlock.Kind.MOTOR || u.kind == FieldBlock.Kind.GAS_ENGINE
                || u.kind == FieldBlock.Kind.SILO) {
            if (u.assembled()) rig.gas(phase, partial, animate);
            if (u.kind != FieldBlock.Kind.PROCESSOR && u.kind != FieldBlock.Kind.DRUM) rig.part(lamp, 0, 0, -.3);
        } else if (u.kind != FieldBlock.Kind.TANK)
            rig.part(lamp, 0, 0, -.15);
        if (u.assembled()) switch (u.kind) {
                case PUMP -> rig.beam(phase * Math.PI / 60);
                case ENGINE -> {
                    double t = phase * Math.PI / 800;
                    rig.turn("wheel", 6, 8, 1, t, .73, .73, 1);
                    rig.part("piston", Math.cos(t) * 1.4, Math.sin(t) * 1.4, 1.7);
                    if (u.status() == FieldUnit.State.HELD) rig.part("flag", 0, 2, 0);
                }
                case STILL -> {
                    if (u.status() == FieldUnit.State.RUN) rig.part("shutter", -16, -1, -.1);
                    if (((int) u.motion(0) & 1) != 0) rig.part("token", 0, 0, -.1);
                    double fall = animate ? Math.clamp(1 - u.settlementAge(partial) / 6, 0f, 1f) : 0;
                    for (int x : new int[] {-16, 16}) rig.part("catch", x, -fall * 2, 31.1);
                }
                case TANK -> {
                    rig.part("float", 0, u.stock() * .5, -.3);
                    rig.turn("valve", 13, 7.5, -.4, u.status() == FieldUnit.State.ISOLATED ? Math.PI / 2 : 0, 1, 1, 1,
                            13, 7.5);
                }
            }
        pose.popPose();
    }

    /** All pivots in model pixels. The pitman is the intersection of two circles, not a stretched crank. */
    private record Rig(FieldUnit unit, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        void gathering(float phase, float partial, boolean animate) {
            var grade = unit.getBlockState().getValue(FieldBlock.MEDIUM).id + "_plate";
            boolean closed = unit.status() == FieldUnit.State.ISOLATED;
            switch (unit.kind) {
                case MILL -> {
                    double r = phase * Math.PI / 160;
                    double gap = unit.status() == FieldUnit.State.RUN ? 2.94 : 3.2;
                    turn("roller", 8 - gap, 11.3, 0, -r, 1, 1, 1);
                    turn("roller", 8 + gap, 11.3, 0, r, 1, 1, 1);
                    double lift = animate ? Math.clamp(1 - unit.settlementAge(partial) / 7, 0, 1) : 0;
                    part("flap", 0, 1.7 * lift, 0);
                    part(grade, 10, 4.75, .55);
                }
                case STATION -> {
                    double travel = Math.cos(phase * Math.PI / 128);
                    part("ram", -4, 3, 1.3 + travel);
                    part("ram", 4, 3, 1.3 - travel);
                    part("check_disc", 0, Math.max(0, travel) * .8, 0);
                    part(grade, 12, 3.6, .56);
                }
                case STOP -> turn("stop_wheel", 8, 12.5, 0, closed ? Math.PI / 2 : 0, 1, 1, 1, 8, 12.5);
                case METER -> turn("needle", 8, 10.25, 0, unit.stock() > 0 ? -.52 : .52, 1, 1, 1, 8, 10.25);
                case PRIORITY -> {
                    turn("selector", 8, 10.75, 0, unit.stock() == 0 ? 0 : Math.PI, 1, 1, 1, 8, 10.75);
                    part(grade, 6, 5, 2.48);
                }
                case RELAY -> {
                    boolean call = unit.status() == FieldUnit.State.CALL;
                    part("call_flag", 0, call ? 4 : 0, 0);
                    if (call) part("call_lamp", 0, 0, 0);
                }
                case SWITCH -> part(unit.status() == FieldUnit.State.CALL ? "live" : "dark", -2.5, -4.3, 5.4);
                default -> {
                }
            }
        }

        void turbine(float phase) {
            pose.pushPose();
            pose.translate(0, 29 / 16f, 22 / 16f);
            pose.mulPose(Axis.XP.rotation((float) (phase * Math.PI / 6400)));
            part("turbine_shaft", 0, 0, 0);
            pose.popPose();
            for (int n = 0; n < 2; n++) {
                int step = unit.stock() >> (6 * n) & 63;
                int center = n == 0 ? 53 : -37;
                turn("alternator_hand", center, 19.9, -.1, (step - 16) * Math.PI / 48, 1, 1, 1);
                if ((unit.stock() & (4096 << n)) != 0) part("line_open", center - 3.5, 17.2, -.3);
            }
        }

        void governor(float phase) {
            int stock = unit.stock();
            for (int i = 0; i < 2; i++) {
                int level = (stock >> (5 * i)) & 31;
                turn("dial_hand", 4.5 + i * 7, 10, -.45, (level - 8) * .127, 1, 1, 1);
            }
            turn("selector_pin", 8, 4, -.55, (stock & 4096) == 0 ? -.83 : .83, 1, 1, 1);
            int mode = (stock >> 10) & 3;
            part("override_bar", 2, mode == 0 ? 3 : mode == 1 ? 5 : 1, -.85);
            part("balance_tick", 12.3, 3.3 + 1.85 * Math.sin(phase * Math.PI / 500), -.45);
        }
        void gas(float phase, float partial, boolean animate) {
            double p = Math.clamp(phase / 1000., 0, 1);
            double release = animate ? Math.clamp(1 - unit.settlementAge(partial) / 8, 0, 1) : 0;
            int stock = unit.stock();
            switch (unit.kind) {
                case CONVERTER -> {
                    int index = stock & 3;
                    part("gate_face", -6, 19, .5);
                    turn("gate_arm", 0, 25, -.45, (index - 1) * .99, 1, 1, 1);
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(180));
                    part(index == 0 ? "naphtha_plate" : "industrial_gas_plate", 6, 11.7, -32.3);
                    pose.popPose();
                    if (release > 0 && (stock & 4) != 0) part("carbon_slide", -16, .5 - 2.5 * (1 - release), 28 + 2 * Math.sin(release * Math.PI));
                }
                case DIESEL -> {
                    for (int i=0;i<3;i++) {
                        double angle=phase*Math.PI/800+i*Math.PI*2/3;
                        double x=-6+14*i, dx=-2.55*Math.sin(angle), y=18+2.55*Math.cos(angle);
                        double top=y+Math.sqrt(81-dx*dx);
                        turn("diesel_crank",x,18,1.8,angle,1,1,1);
                        strut("side_rod",x+dx,y,x,top,.7);
                        part("crosshead",x,top,.6);
                        part("crosshead",x+dx,y,.35);
                    }
                }
                case MOTOR -> {
                    double angle = phase * Math.PI / 800;
                    for (int x : new int[] {-3, 19}) turn("pulley", x, 21, .1, angle, .85, .85, 1);
                    for (int i = 0; i < 5; i++) {
                        double offset = (i * 4 + phase / 80) % 20;
                        part("belt_link", -3 + offset, 25, -.1);
                        part("belt_link", 16 - offset, 16, -.1);
                    }
                    if (stock > 0) part("flag", 0, 1, -.3);
                }
                case TOWER -> {
                    if (unit.status() == FieldUnit.State.RUN)
                        for (int i = 0; i < 3; i++)
                            if (p > i / 3.) part("band", 0, 34 + 27 * i + Math.min(1, p * 3 - i) * 25, 15.5);
                    for (int i = 0; i < 3; i++) {
                        int x = i == 0 ? 24 : i == 1 ? -8 : 8, y = i == 0 ? 106 : i == 1 ? 58 : 9;
                        if (i < 2)
                            turn("deck_arm", x, y, 15.5, Math.PI * Math.clamp(p * 3 - (1 - i), 0., 1.), .76, .76, 1);
                        part("catch_pin", x - 8, y - 6 + release * 2, i == 2 ? 47.25 : 14);
                        if ((stock & (1 << i)) != 0)
                            part("count_pin", x - 5, y - 5 + (animate ? Math.sin(partial * Math.PI) * .6 : 0),
                                    i == 2 ? 47.5 : 13.6);
                    }
                }
                case SEPARATOR -> turn("eccentric", -4, 20, .45, p * 4 * Math.PI, 1, 1, 1);
                case DRESSER -> {
                    double tap = Math.sin(Math.PI * release);
                    turn("vane", 8, 18, 1.3, 1.05 * tap, 1, 1, 1);
                    turn("vane", 24, 18, 1.3, -1.05 * tap, 1, 1, 1);
                }
                case GAS_ENGINE -> {
                    double stroke = Math.sin(phase * Math.PI / 800) * 2;
                    part("rod_cap", -10, 17 - stroke, 0);
                    part("rod_cap", 10, 17 + stroke, 0);
                    turn("rocker", 8, 26, 0, Math.atan2(stroke, 10), 1, 1, 1);
                    part("index", 20, 8.5 + stock * .19, .35);
                }
                case DRUM -> {
                    if ((stock & 1) != 0) part("bulk_collar",0,0,0);
                    pose.pushPose();
                    pose.translate(.5, .87, .7);
                    pose.mulPose(Axis.XP.rotationDegrees(14));
                    pose.mulPose(Axis.YP.rotation((float) (p * Math.PI * 2)));
                    pose.mulPose(Axis.XP.rotationDegrees(90));
                    part("paddles", -8, -8, -.8);
                    pose.popPose();
                }
                case PROCESSOR -> {
                    double travel = Math.sin(Math.PI * Math.min(1, p / .86));
                    part("platen", 0, -1.94 * travel * travel, 0);
                    part((stock & 8) != 0 ? "liner_die" : (stock & 2) != 0 ? "soft_die" : "hard_die", 0, 0, 0);
                    if ((stock & 1) != 0)
                        part((stock & 16) != 0             ? "liner_tray"
                                        : (stock & 4) != 0 ? "fold_tray"
                                                           : "sheet_tray",
                                0, 0, 1.85 * release - .25);
                }
                case SILO -> part("index", 0, stock * 2.25, -.6);
                default -> {
                }
            }
            if (unit.kind == FieldBlock.Kind.DRESSER || unit.kind == FieldBlock.Kind.SEPARATOR) {
                if (unit.status() == FieldUnit.State.FULL_A) part("full_a", 16, 5, -2);
                if (unit.status() == FieldUnit.State.FULL_B)
                    part("full_b", unit.kind == FieldBlock.Kind.DRESSER ? 0 : -16, 5, -2);
            }
        }

        void beam(double t) {
            // Pivot (8,40), 30 px rear arm, 19 px link, 4.25 px eccentric.
            double x = -22 + 4.25 * Math.cos(t), y = 21 + 4.25 * Math.sin(t);
            double d = Math.hypot(x - 8, y - 40);
            double a = Math.atan2(y - 40, x - 8) - Math.acos((d * d + 900 - 361) / (60 * d)) + Math.PI;
            double px = 8 - 30 * Math.cos(a), py = 40 - 30 * Math.sin(a);
            turn("counter", 38, 21, 0, Math.PI / 2 - t, .92, .85, 1);
            strut("linkage", 16 - x, y, 16 - px, py, 0);
            strut("brace", -9, 7, 8, 38, 0);
            strut("brace", 25, 7, 8, 38, 0);
            for (int i = 0; i < 4; i++) {
                int r = -24 + 16 * i;
                turn("beam", 8 - r * Math.cos(a), 40 + r * Math.sin(a), 0, -a, 1, .8, 1);
            }
            turn("head", 8 - 31 * Math.cos(a), 40 + 31 * Math.sin(a), 0, -a, 1, 1, 1);
            double top = 40 + 32 * Math.sin(a);
            strut("shaft", -24, 14, -24, top, 0);
        }
        void strut(String name, double x, double y, double endX, double endY, double z) {
            turn(name, (x + endX) / 2, (y + endY) / 2, z, Math.atan2(x - endX, endY - y), 1,
                    Math.hypot(endX - x, endY - y) / 16, 1);
        }
        void turn(String name, double x, double y, double z, double angle, double sx, double sy, double sz) {
            turn(name, x, y, z, angle, sx, sy, sz, 8, 8);
        }
        void turn(String name, double x, double y, double z, double angle, double sx, double sy, double sz, double cx,
                double cy) {
            pose.pushPose();
            pose.translate(x / 16, y / 16, z / 16);
            pose.mulPose(Axis.ZP.rotation((float) angle));
            pose.scale((float) sx, (float) sy, (float) sz);
            part(name, -cx, -cy, 0);
            pose.popPose();
        }
        void part(String name, double x, double y, double z) {
            pose.pushPose();
            pose.translate(x / 16, y / 16, z / 16);
            var mc = Minecraft.getInstance();
            var layer = RenderType.solid();
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer),
                    unit.getBlockState(), mc.getModelManager().getModel(PARTS.get(name)), 1, 1, 1,
                    name.equals("call_lamp") || name.equals("band") || name.equals("live") || name.equals("shutter") ? LightTexture.FULL_BRIGHT
                                                                                         : light,
                    overlay, ModelData.EMPTY, layer);
            pose.popPose();
        }
    }
}
