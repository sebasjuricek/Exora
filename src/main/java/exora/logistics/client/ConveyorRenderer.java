package exora.logistics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.core.client.MachinePanel;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import exora.logistics.ConveyorEntity;
import exora.logistics.Handling;
import exora.logistics.HandlingBlock;
import exora.materials.FoundryMaterials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ConveyorRenderer implements BlockEntityRenderer<ConveyorEntity> {
    private static final ModelResourceLocation CLEAT = part("conveyor_cleat"), UNITS = part("line_units"),
            TONGUE = part("line_tongue"), BRAKE = part("line_brake");

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name));
    }

    @SubscribeEvent public static void registerModel(ModelEvent.RegisterAdditional event) {
        event.register(CLEAT);
        event.register(UNITS);
        event.register(TONGUE);
        event.register(BRAKE);
    }

    @SubscribeEvent public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "handling"), ConveyorRenderer::inspect);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("handling.exora." + key, args);
    }

    /** Inspect the local display only. Aimed cargo needs neither another packet nor an inventory probe. */
    private static void inspect(GuiGraphics g, DeltaTracker delta) {
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null || mc.level == null || mc.player == null
                || mc.getDebugOverlay().showDebugScreen() || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        var pos = hit.getBlockPos();
        var state = mc.level.getBlockState(pos);
        if (!(state.getBlock() instanceof HandlingBlock)) return;
        Component title = state.getBlock().getName();
        Component hint;
        boolean stopped = false, recover = false;
        if (mc.level.getBlockEntity(pos) instanceof ConveyorEntity belt) {
            var cargo = belt.cargo();
            if (!cargo.isEmpty()) {
                title = text("route", cargo.getCount(), cargo.getHoverName(), text(belt.turns() ? "right" : "forward"),
                        Component.translatable("plan.exora." + belt.exit().getName()));
                hint = belt.flow().hint();
            } else hint = belt.status();
            stopped = belt.flow().stopped();
            recover = stopped && !cargo.isEmpty();
        } else if (state.is(Handling.BUFFER_CRATE.get())) {
            stopped = state.getValue(HandlingBlock.LIT);
            hint = text("crate", text(stopped ? "full" : "room"),
                    text(state.getValue(HandlingBlock.RESERVED) ? "reserved" : "free"));
        } else if (state.is(Handling.INDUSTRIAL_CONTROLLER.get())) {
            stopped = state.getValue(HandlingBlock.LIT);
            hint = text("control_help", text(stopped ? "hold" : "run"));
        } else return;
        int w = Math.min(208, g.guiWidth()-12), x = (g.guiWidth()-w)/2, y = 8;
        int accent = stopped ? 0xffffad65 : 0xff91dfd6;
        g.fill(x, y, x+w, y+(recover ? 42 : 30), 0xee12212e);
        g.fill(x, y, x+w, y+14, 0xff30485a);
        g.fill(x, y, x+3, y+14, accent);
        MachinePanel.reading(g, mc.font, title, x+w/2, y+3, w-12, 0xfffff0d6);
        MachinePanel.reading(g, mc.font, hint, x+w/2, y+17, w-10, accent);
        if (recover) MachinePanel.reading(g, mc.font, text("take"), x+w/2, y+29, w-10, 0xffe9eff0);
    }

    @SubscribeEvent public static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Handling.CONVEYOR.get(), context -> new ConveyorRenderer());
    }

    @Override public int getViewDistance() { return 40; }

    @Override public void render(ConveyorEntity belt, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        boolean loaded = !belt.cargo().isEmpty();
        boolean brake = belt.flow().stopped() && belt.flow() != ConveyorEntity.Flow.UNSET;
        if (!loaded && belt.sample().isEmpty() && !brake) return;
        var client = Minecraft.getInstance();
        var state = belt.getBlockState();
        boolean animate = client.options.screenEffectScale().get() > 0;
        float progress = belt.fraction(partial);
        if (belt.isGate() || brake) {
            pose.pushPose();
            pose.translate(.5, 0, .5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(HandlingBlock.FACING).toYRot()));
            pose.translate(-.5, 0, -.5);
            if (brake) draw(BRAKE, belt, pose, buffers, light, overlay);
            if (belt.isGate()) {
                if (state.getValue(HandlingBlock.LIT)) {
                    pose.pushPose();
                    float swing = animate && !brake ? Math.min(1, progress * 4) : 1;
                    pose.translate(1.5/16, 0, .5);
                    pose.mulPose(Axis.YP.rotationDegrees(-46 * swing));
                    pose.translate(-1.5/16, 0, -.5);
                    draw(TONGUE, belt, pose, buffers, light, overlay);
                    pose.popPose();
                }
                if (!belt.sample().isEmpty()) {
                    pose.translate(2.375/16, 14.85/16, 13.0/16);
                    pose.mulPose(Axis.XP.rotationDegrees(-90));
                    pose.scale(.21F, .21F, .21F);
                    client.getItemRenderer().renderStatic(belt.sample(), ItemDisplayContext.GUI, light, overlay,
                            pose, buffers, belt.getLevel(), 0);
                }
            }
            pose.popPose();
        }
        if (!loaded) return;

        // A jam keeps the actual outlet visible even with screen effects off.
        float t = animate || brake ? progress : .5F;
        var from = belt.entry();
        var to = belt.exit();
        var side = t < 0.5F ? from : to;
        // Keep stopped cargo on its own deck until the neighbor actually accepts it.
        float offset = Math.abs(t - .5F) * (t < .5F ? .40F : .52F);
        float yaw = Mth.rotLerp(Mth.clamp((t - 0.35F) / 0.3F, 0, 1), from.getOpposite().toYRot(), to.toYRot());
        pose.pushPose();
        pose.translate(0.5 + offset * side.getStepX(), 0, 0.5 + offset * side.getStepZ());
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.pushPose();
        pose.translate(-0.5, 0, -0.5);
        draw(CLEAT, belt, pose, buffers, light, overlay);
        pose.translate(.25, 0, 0);
        pose.scale(Math.min(8, belt.cargo().getCount()), 1, 1);
        pose.translate(-.25, 0, 0);
        draw(UNITS, belt, pose, buffers, light, overlay);
        pose.popPose();

        boolean stock = FoundryMaterials.isStock(belt.cargo());
        boolean solid = stock || client.getItemRenderer().getModel(belt.cargo(), belt.getLevel(), null, 0).isGui3d();
        pose.translate(0, stock ? (10.25+3*.43)/16 : solid ? 0.81 : 0.70, 0);
        if (!solid) pose.mulPose(Axis.XP.rotationDegrees(-75));
        pose.scale(0.43F, 0.43F, 0.43F);
        if (stock) {
            var model = client.getItemRenderer().getModel(belt.cargo(), belt.getLevel(), null, 0)
                    .applyTransform(ItemDisplayContext.NONE, pose, false);
            pose.translate(-.5, -.5, -.5);
            var layer = RenderType.solid();
            client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                    model, 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        } else client.getItemRenderer().renderStatic(belt.cargo(), ItemDisplayContext.FIXED, light, overlay, pose,
                buffers, belt.getLevel(), 0);
        pose.popPose();
    }

    private static void draw(ModelResourceLocation id, ConveyorEntity belt, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        var client = Minecraft.getInstance();
        var layer = RenderType.solid();
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), belt.getBlockState(),
                client.getModelManager().getModel(id), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
    }
}
