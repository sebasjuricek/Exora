package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import exora.core.Exora;
import exora.industry.FurnacePlan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class PlanGhost {
    @SubscribeEvent public static void draw(RenderLevelStageEvent event) {
        var drawing = ConstructionPlans.pinned;
        if (drawing == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        var eye = event.getCamera().getPosition();
        var plan = drawing.plan;
        if (mc.level == null || !plan.anchor().closerToCenterThan(eye, 32)) return;
        var pose = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(-eye.x, -eye.y, -eye.z);
        // An inset real fitting in each open cell communicates orientation without concealing the aisle.
        for (int id : FurnacePlan.ORDER) {
            if (!drawing.visible(id) || drawing.faults[id] != FurnacePlan.Fault.MISSING) continue;
            var pos = plan.pos(id);
            float size = id == drawing.next ? .68f : .35f;
            pose.pushPose();
            pose.translate(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5);
            pose.scale(size,size,size);
            pose.translate(-.5,-.5,-.5);
            mc.getBlockRenderer().renderSingleBlock(plan.expected(id),pose,buffers,LightTexture.FULL_BRIGHT,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buffers.endBatch(RenderType.solid());
        buffers.endBatch(RenderType.cutoutMipped());
        buffers.endBatch(RenderType.cutout());
        var fill = buffers.getBuffer(RenderType.debugFilledBox());
        for (int id : FurnacePlan.ORDER) {
            if (!drawing.visible(id) || drawing.faults[id] == FurnacePlan.Fault.READY) continue;
            var p = new AABB(plan.pos(id)).inflate(drawing.faults[id] == FurnacePlan.Fault.MISSING ? -.04 : .009);
            box(pose,fill,p,PlanScreen.color(drawing.faults[id]),id == drawing.next ? .24f : .085f);
        }
        // A short dashed arrow leads out of the controller face toward the aisle.
        var front = plan.front();
        for (int k=0;k<4;k++) {
            var p = plan.anchor().getCenter().relative(front,.59+k*.135);
            double w = k <= 1 ? .045 : (4-k)*.09;
            box(pose,fill,AABB.ofSize(p,front.getStepX()==0 ? 2*w : .115,.055,
                    front.getStepZ()==0 ? 2*w : .115),0xffffbe78,.92f);
        }
        buffers.endBatch(RenderType.debugFilledBox());
        var lines = buffers.getBuffer(RenderType.lines());
        for (int id : FurnacePlan.ORDER) {
            if (!drawing.visible(id)) continue;
            var fault = drawing.faults[id];
            var p = new AABB(plan.pos(id)).inflate(fault == FurnacePlan.Fault.MISSING ? -.04 : .01);
            int c = PlanScreen.color(fault);
            LevelRenderer.renderLineBox(pose,lines,p,(c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,
                    fault == FurnacePlan.Fault.READY ? .28f : .87f);
            if (id == drawing.next) LevelRenderer.renderLineBox(pose,lines,p.inflate(.029),1f,.85f,.45f,1f);
        }
        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    private static void box(PoseStack pose, VertexConsumer out, AABB p, int c, float alpha) {
        LevelRenderer.addChainedFilledBoxVertices(pose,out,p.minX,p.minY,p.minZ,p.maxX,p.maxY,p.maxZ,
                (c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,alpha);
    }

    private PlanGhost() {}
}
