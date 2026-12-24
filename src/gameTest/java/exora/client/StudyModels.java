package exora.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import exora.core.Exora;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Editable solid studies. 32 units per metre. X/Z centers, Y lower edge. Front is +Z. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class StudyModels {
    enum Scene { PAIR, SHOP, SERVICES, TOWER, ROW }
    static Scene scene;
    static int facing, count = 1;
    static boolean limestone, gray, running, blocked;
    static float phase = .18f;
    private static final RenderType COLOR = material("enamel"), VALUE = material("value");
    private static final int BLACK = 0, IRON = 1, STEEL = 2, CHROME = 3, COPPER = 4, BRASS = 5,
            BONE = 6, INK = 8, STRIPE = 9, BADGE = 10, DIAL = 11, VENT = 12, BAR = 13, LAMP = 14,
            RED = 15, CELL = 17, PORT = 18, FLOW = 19, WARN = 21, AMBER = 22, BLUE = 23;
    private static final int[][] SIDES = {
        {4, 5, 7, 6, 0, 0, 1}, {1, 0, 2, 3, 0, 0, -1}, {5, 1, 3, 7, 1, 0, 0},
        {0, 4, 6, 2, -1, 0, 0}, {6, 7, 3, 2, 0, 1, 0}, {0, 1, 5, 4, 0, -1, 0}
    };
    private final PoseStack p;
    private final VertexConsumer out;
    private final int enamel = limestone ? 16 : 7;
    private final int accent = limestone ? RED : BRASS;
    private final int light;
    private final float turn;

    private StudyModels(PoseStack poses, VertexConsumer vertices, int brightness, float cycle) {
        p = poses;
        out = vertices;
        light = brightness;
        turn = cycle;
    }

    private static RenderType material(String tile) {
        return RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID,
                "textures/foundation/" + tile + ".png"));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (scene == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        var mc = Minecraft.getInstance();
        var pos = event.getCamera().getPosition();
        var p = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        var layer = gray ? VALUE : COLOR;
        float time = mc.level.getGameTime() % 40 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float cycle = running && mc.options.screenEffectScale().get() > 0 ? time / 40 : phase;
        if (FoundationStudy.FILM) cycle = FoundationStudy.filmCycle();
        int light = LevelRenderer.getLightColor(mc.level, new BlockPos(0, 100, 0));
        var m = new StudyModels(p, buffers.getBuffer(layer), light, cycle);
        p.pushPose();
        p.translate(-pos.x, 100 - pos.y, -pos.z);
        p.scale(1/32f, 1/32f, 1/32f);
        if (scene != Scene.PAIR) p.mulPose(Axis.YP.rotationDegrees(facing * 90));
        switch (scene) {
            case PAIR -> {
                p.translate(-20, 0, 0);
                p.pushPose();
                p.mulPose(Axis.YP.rotationDegrees(facing * 90));
                m.press();
                p.popPose();
                p.translate(40, 0, 0);
                p.mulPose(Axis.YP.rotationDegrees(facing * 90));
                m.dock();
            }
            case SHOP -> m.lathe();
            case SERVICES -> m.services();
            case TOWER -> m.tower();
            case ROW -> {
                p.translate(0, 0, -22);
                int width = (int) Math.sqrt(count);
                for (int i = 0; i < count; i++) {
                    p.pushPose();
                    p.translate((i % width - (width-1)*.5f)*35, 0, (i / width - (width-1)*.5f)*35);
                    m.lathe();
                    p.popPose();
                }
            }
        }
        p.popPose();
        buffers.endBatch(layer);
    }

    private void box(int tile, float x, float y, float z, float w, float h, float d) {
        float u = (tile % 8) * 32, v = (tile / 8) * 32;
        var pose = p.last();
        for (var face : SIDES) {
            for (int k = 0; k < 4; k++) {
                int a = face[k];
                out.addVertex(pose, x + ((a & 1) - .5f) * w, y + ((a >> 1) & 1)*h, z + ((a >> 2) - .5f)*d)
                        .setColor(-1)
                        .setUv((u + (k == 1 || k == 2 ? 31.85f : .15f))/256, (v + (k < 2 ? 31.85f : .15f))/128)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(tile == LAMP || tile == AMBER ? 0xf000f0 : light)
                        .setNormal(pose, face[4], face[5], face[6]);
            }
        }
    }

    private void pivot(float x, float y, float z, float degrees) {
        p.pushPose();
        p.translate(x, y, z);
        p.mulPose(Axis.ZP.rotationDegrees(degrees));
    }

    private void wheel(float radius, float width, float rotation, int rim) {
        pivot(0, 0, 0, rotation);
        for (int i = 0; i < 12; i++) {
            pivot(0, 0, 0, i*30);
            box(rim, 0, radius*.78f, 0, radius*.51f, radius*.22f, width);
            if (i % 2 == 0) box(IRON, 0, 0, 0, radius*.17f, radius*.81f, width*.64f);
            p.popPose();
        }
        box(BLACK, 0, -radius*.28f, 0, radius*.56f, radius*.56f, width+1);
        box(BRASS, 0, -radius*.19f, 0, radius*.38f, radius*.38f, width+2);
        box(CHROME, 0, -.6f, width/2+1, 1.3f, 1.2f, 1.45f);
        p.popPose();
    }

    private void deck(float width, float depth) {
        box(INK, 0, .02f, 0, width-3, .12f, depth-2);
        for (int s : new int[]{-1, 1}) {
            box(INK, s*(width/2-3), .05f, 0, 5, 1.45f, depth-1);
            box(STEEL, s*(width/2-3), 1, 0, 5.5f, 1, depth);
        }
        box(BLACK, 0, 1.8f, 0, width, 3.7f, depth);
        box(IRON, 0, 5.4f, 0, width-.4f, .8f, depth-.4f);
        for (int s : new int[]{-1, 1}) {
            box(STEEL, s*(width/2-2), 3, depth*.5f, 1.3f, 1.3f, .55f);
            box(VENT, s*width*.5f, 2.4f, 0, .45f, 2.5f, depth*.58f);
        }
    }

    private void press() {
        deck(29, 24);
        box(STRIPE, 0, 2.6f, 12, 16, 2.3f, .4f);
        box(enamel, 0, 6, -8, 20, 17, 5);
        box(VENT, 0, 9, -10.6f, 14, 11, .5f);
        box(INK, 0, 6, 2, 18, 2, 15);
        box(STEEL, 0, 7.6f, 2, 15, 1.45f, 14);
        for (int s : new int[]{-1, 1}) {
            box(enamel, s*10, 6, -3, 5, 18, 9);
            box(BLACK, s*10, 6, 5, 5.5f, 3, 6);
            box(CHROME, s*10, 8, 5, 2.8f, 15, 3);
            box(accent, s*10, 8.8f, 5, 4, 1.8f, 4.6f);
            box(accent, s*10, 20, 5, 4, 2, 4.6f);
            box(STEEL, s*10, 28, 4, 3.4f, 2, 3.4f);
            box(BLACK, s*10, 29.5f, 4, 2.4f, 1.1f, 2.4f);
        }
        box(COPPER, 0, 9, 3, 11, 1.4f, 9);
        float down = (float) (.5 - .5*Math.cos(turn*2*Math.PI));
        float die = 16.4f - 6*down;
        box(CHROME, 0, die+2, 2, 6, 9, 7);
        box(BLACK, 0, die+.9f, 2, 14, 2.6f, 12);
        box(STEEL, 0, die, 2, 12, 1, 10);
        box(STRIPE, 0, die+1.45f, 8, 11, 1.55f, .3f);
        box(IRON, 0, 21.5f, 0, 25.5f, 1.5f, 18);
        box(enamel, 0, 22.8f, 0, 26, 5.5f, 19);
        box(enamel, 0, 28, 0, 23, 1.3f, 17);
        box(BLACK, 0, 29.2f, 0, 9, 1.4f, 10);
        box(STEEL, 0, 30.6f, 0, 6, 1, 7);
        box(blocked ? WARN : BADGE, 0, 23.3f, 9.6f, 5, 4.5f, .6f);
        for (int s : new int[]{-1, 1}) {
            box(accent, s*7, 25, 9.6f, 8, .8f, .4f);
            box(STEEL, s*11, 24.6f, 9.8f, 1.2f, 1.5f, .4f);
        }
        p.pushPose();
        p.translate(13.1, 22, 0);
        p.mulPose(Axis.YP.rotationDegrees(90));
        wheel(8.7f, 2.25f, turn*360, COPPER);
        p.popPose();
        pivot(-6.5f, 25.5f, 10.5f, 49 + down*65);
        box(BRASS, 0, -1.6f, 0, 3, 3.2f, 3);
        box(IRON, 0, 0, 0, 1.2f, 7, 1.4f);
        box(RED, 0, 4.5f, 0, 2.3f, 4.5f, 2.6f);
        p.popPose();
    }

    private void meter(float x, float y, float z, float needle) {
        box(INK, x, y, z, 10, 8, 2);
        box(BRASS, x, y+.5f, z+.9f, 9, 7, .6f);
        box(DIAL, x, y+1, z+1.25f, 8, 6, .3f);
        pivot(x, y+2.6f, z+1.6f, needle);
        box(RED, 0, 0, 0, .43f, 3.6f, .28f);
        box(BLACK, 0, -.5f, 0, 1, 1, .4f);
        p.popPose();
    }

    private void dock() {
        deck(28, 25);
        box(blocked ? STRIPE : BAR, 0, 2.3f, 12.6f, 12, 2.6f, .4f);
        box(enamel, 0, 6, -7, 26, 14, 10);
        box(VENT, 0, 8, -12, 15, 9, .5f);
        box(IRON, 0, 19.8f, -7, 27, 1, 10.6f);
        box(INK, 0, 6.2f, 4, 23, 1, 13);
        for (int s : new int[]{-1, 1}) {
            box(enamel, s*11, 6, 5, 5, 5, 12);
            box(STEEL, s*11, 10.8f, 5, 5.5f, 1, 12.3f);
            box(accent, s*9, 11.8f, 5, 2, 3, 7);
            box(INK, s*10, 20, -7, 5, 2, 6);
            box(COPPER, s*10, 21, -7, 2.5f, 7, 3);
            for (int i=0; i<3; i++) box(BONE, s*10, 22+i*1.7f, -7, 4.4f, 1, 4.5f);
            box(s > 0 ? RED : BLACK, s*10, 27, -7, 3.5f, 1.6f, 4);
            box(IRON, s*12.9f, 12, -6, 3, 6.7f, 6);
            for (int i=0; i<5; i++) box(COPPER, s*13.4f, 12+i*1.43f, -6, 3.6f, .9f, 6.5f);
        }
        box(BLACK, 0, 7.2f, 4, 14.5f, 12.5f, 12);
        box(STEEL, 0, 7.5f, 4, 15, 1, 12.4f);
        box(accent, 0, 16.9f, 4, 15, 2, 12.4f);
        box(CELL, 0, 9.6f, 10, 6, 6, .5f);
        box(IRON, 0, 19.5f, 4, 15, 1.4f, 12.5f);
        for (int s : new int[]{-1, 1}) {
            box(COPPER, s*5, 20.8f, 5, 2.7f, 1.4f, 3);
            box(s > 0 ? RED : INK, s*5, 22, 5, 2.2f, 1, 2.2f);
            box(STEEL, s*5.4f, 9.3f, 10, .7f, 7, .5f);
            box(BLACK, s*11, 7.4f, 11, 3, 2, .55f);
            box(s < 0 ? BADGE : blocked ? AMBER : LAMP, s*11, 7.75f, 11.3f, 2, 1.35f, .4f);
        }
        box(enamel, 0, 20, -7, 13, 9, 8);
        meter(0, 20.8f, -3, -18 + (float)Math.sin(turn*6.28)*9);
    }

private void lathe() {
        deck(31, 21);
        box(VENT, -8, 2.3f, 10.7f, 8, 2.8f, .5f);
        box(BADGE, 0, 2.2f, 10.7f, 4, 3.1f, .5f);
        box(IRON, 9, 2.5f, 10.7f, 7, 2.2f, .5f);
        box(enamel, 0, 6, -8, 30, 8, 2);
        box(BONE, 0, 13.8f, -8, 30, .8f, 3);
        box(INK, 0, 6.2f, 0, 30, 2, 13);
        for (int s : new int[]{-1, 1}) box(CHROME, 0, 8, s*4, 30, 1.4f, 2.3f);
        box(STEEL, 0, 7, 8, 28, 1, 1);
        box(enamel, -11, 8, 0, 8, 13, 15);
        box(IRON, -11, 20.6f, 0, 8.3f, 1.2f, 15.4f);
        box(enamel, -11, 21.7f, 0, 6.5f, 1.4f, 13);
        box(VENT, -15, 11, 0, .4f, 7, 10);
        box(BLACK, -11, 10, 7.6f, 6, 9, .8f);
        box(STRIPE, -11, 17, 8, 5, 1.2f, .3f);
        box(RED, -12, 11, 8.4f, 1.7f, 1.7f, 1);
        box(running ? LAMP : STEEL, -10, 11, 8.4f, 1.4f, 1.7f, 1);
        box(BRASS, -11, 14, 8.6f, 2.3f, 2.3f, 1.6f);
        // Chuck axis points along +X. Clamp three jaws on a brass blank.
        p.pushPose();
        p.translate(-6, 16, 0);
        p.mulPose(Axis.YP.rotationDegrees(90));
        p.mulPose(Axis.ZP.rotationDegrees(turn * 1440));
        for (int i=0; i<3; i++) {
            pivot(0, 0, 0, i*120);
            box(IRON, 0, -4, 0, 5, 8, 3);
            box(CHROME, 0, 1.5f, 2, 2, 2.8f, 2);
            box(INK, 0, 3.2f, 3, 1, .7f, .25f);
            p.popPose();
        }
        box(BRASS, 0, -1.4f, 8, 2.8f, 2.8f, 12);
        p.popPose();
        box(enamel, 11, 9.4f, 0, 6, 9.5f, 11);
        box(IRON, 11, 9, 0, 7, 1.4f, 13);
        box(CHROME, 9, 14.7f, 0, 8, 2.6f, 3);
        box(BLACK, 12, 14, 0, 4, 4, 5);
        box(STEEL, 14, 13, 0, 1, 6, 6);
        box(RED, 14.9f, 17.6f, 0, 1, 2, 1.8f);
        float travel = (float) (.5 - .5*Math.cos(turn*2*Math.PI));
        p.pushPose();
        p.translate(5 - travel*6, 0, 0);
        box(IRON, 0, 9.3f, 3, 7, 2.5f, 12);
        box(enamel, 0, 7.6f, 9, 7, 5.3f, 3);
        box(STEEL, 0, 11.6f, 5, 5, 2.5f, 6);
        box(BLACK, 0, 14, 5, 4, 3, 4);
        box(CHROME, 0, 15, 3, 1, 1, 3.1f);
        box(COPPER, 0, 17, 5, 2, 1, 2);
        p.translate(0, 10.1, 11.6);
        wheel(2.8f, 1, travel*240, STEEL);
        p.popPose();
        // Shielded task lamp and flexible neck.
        box(IRON, -9, 20, -6, 1, 8, 1);
        box(IRON, -5, 27, -6, 9, 1, 1);
        box(enamel, 0, 25, -6, 6, 2.5f, 5);
        box(running ? LAMP : BONE, 0, 24.5f, -6, 5, .6f, 4);
    }

    private void services() {
        // Keyed square FE saddles pass over an octagonal liquid line. No central junction.
        for (int s : new int[]{-1, 1}) {
            box(BLACK, 0, 0, s*20, 16, 2, 6);
            box(IRON, 0, 2, s*20, 11, 4, 4);
        }
        for (int n=0; n<4; n++) {
            pivot(0, 9, 0, n*45);
            box(BLUE, 0, -5, 0, 4.15f, 10, 60);
            for (int z : new int[]{-24, -10, 10, 24}) {
                box(IRON, 0, -6.5f, z, 5.35f, 13, 3);
                box(COPPER, 0, -6.8f, z, 5.55f, 13.6f, 1);
                box(CHROME, 0, 5, z+1.6f, 1, 1, .9f);
                box(CHROME, 0, -6, z+1.6f, 1, 1, .9f);
            }
            p.popPose();
        }
        box(INK, 0, 6, 30, 6, 6, .4f);
        box(FLOW, 0, 6.7f, 30.25f, 5, 4.6f, .3f);
        box(BLACK, 0, 21, 0, 75, 5, 6);
        box(COPPER, 0, 22.5f, 3, 75, 2, .4f);
        for (int i=-4; i<=4; i++) {
            box(IRON, i*8, 20.3f, 0, 2, 6.4f, 7);
            box(BRASS, i*8, 22, 3.6f, 1.5f, 2.5f, .7f);
        }
        for (int s : new int[]{-1, 1}) {
            box(BLACK, s*22, 0, 0, 11, 2, 12);
            box(enamel, s*22, 2, 0, 6, 12, 7);
            box(BLACK, s*22, 12, 0, 9, 3, 10);
            box(IRON, s*22, 15, 0, 4, 6, 4);
            for (int n=0; n<3; n++) box(BONE, s*22, 15.4f+n*1.8f, 0, 7, 1, 7);
            box(enamel, s*22, 20, 0, 9, 8, 9);
            box(BADGE, s*22, 21, 4.6f, 6, 6, .5f);
            box(COPPER, s*22, 28, 0, 3, 1, 3);
        }
    }

    private void tower() {
        // Scaled rear elevation of the nine levels. D at ground level, B at 3, A at 6.
        box(BLACK, 0, 0, 0, 50, 3, 30);
        box(enamel, 0, 3, 0, 49, 16, 29);
        box(IRON, 0, 18, 0, 50, 2, 30);
        for (int s : new int[]{-1, 1}) {
            box(VENT, s*15, 6, 14.6f, 12, 8, .6f);
            box(IRON, s*22, 3, 14.6f, 2, 15, 1.5f);
            box(BRASS, s*20, 20, 9, 1, 8, 1);
        }
        box(BRASS, 0, 27, 9, 41, 1, 1);
        for (int i=0; i<4; i++) {
            pivot(0, 0, 0, 0);
            p.mulPose(Axis.YP.rotationDegrees(i*45));
            box(BONE, 0, 20, 0, 8.25f, 59, 20);
            for (int n=0; n<6; n++) {
                box(n%3==1 ? enamel : STEEL, 0, 20+n*10, 0, 8.9f, 3, 21.6f);
                box(BLACK, 0, 19.6f+n*10, 0, 8.9f, .65f, 21.7f);
            }
            box(IRON, 0, 78, 0, 8.7f, 3, 21);
            box(BLACK, 0, 81, 0, 6.5f, 3, 16);
            p.popPose();
        }
        box(COPPER, 0, 84, 0, 6, 4, 6);
        box(IRON, 0, 88, 0, 8, 1.5f, 8);
        for (int s : new int[]{-1, 1}) {
            int y = s < 0 ? 33 : 63;
            box(COPPER, s*14, y, -2, 14, 5, 5);
            box(BLACK, s*13, y-1, -2, 2, 7, 7);
            box(STEEL, s*20, y-1, -2, 2, 7, 7);
            box(COPPER, s*19, 20, -2, 4, y-16, 5);
            for (int n=23; n<y; n+=10) box(IRON, s*19, n, -2, 5, 2, 6);
            box(enamel, 0, y+5, 10, 10, 7, 2);
            box(BAR, 0, y+6, 11, 8, 5, .4f);
        }
        for (int s : new int[]{-1, 1}) box(BRASS, -9+s*2.5f, 20, 10, 1, 61, 1);
        for (int n=22; n<=80; n+=4) box(STEEL, -9, n, 10, 6, .8f, 1);
        box(INK, 0, 3, 15, 14, 14, 4);
        box(BRASS, 0, 4, 17, 12, 12, 2);
        box(PORT, 0, 5, 18, 10, 10, 1);
        box(IRON, 12, 14, 16, 1, 11, 1);
        if (blocked) {
            box(AMBER, 12, 23, 16, 10, 9, 1);
            box(WARN, 12, 23.5f, 16.6f, 9, 8, .6f);
            box(STRIPE, 0, 16, 16, 15, 2, 3);
        }
        if (StudyPanel.tracing) {
            for (int s : new int[]{-1, 1}) {
                box(AMBER, s*7, 3, 18.6f, .7f, 14, .7f);
                box(AMBER, 0, 10+s*7, 18.6f, 14.6f, .7f, .7f);
            }
        }
    }
}
