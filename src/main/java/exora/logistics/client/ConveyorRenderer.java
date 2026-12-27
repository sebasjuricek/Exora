package exora.logistics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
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
    private static final ModelResourceLocation CLEAT = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/conveyor_cleat"));

    @SubscribeEvent public static void registerModel(ModelEvent.RegisterAdditional event) {
        event.register(CLEAT);
    }

    @SubscribeEvent public static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Handling.CONVEYOR.get(), context -> new ConveyorRenderer());
    }

    @Override public int getViewDistance() { return 40; }

    @Override public void render(ConveyorEntity belt, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        if (belt.cargo().isEmpty() && belt.sample().isEmpty()) return;
        var client = Minecraft.getInstance();
        var state = belt.getBlockState();
        if (!belt.sample().isEmpty()) {
            pose.pushPose();
            pose.translate(0.5, 14.0 / 16, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(HandlingBlock.FACING).toYRot()));
            pose.translate(-7.0 / 16, 0, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-90));
            pose.scale(0.30F, 0.30F, 0.30F);
            client.getItemRenderer().renderStatic(belt.sample(), ItemDisplayContext.FIXED, light, overlay, pose,
                    buffers, belt.getLevel(), 0);
            pose.popPose();
        }
        if (belt.cargo().isEmpty()) return;

        // Both straight and turning routes pass the center. Only the server can hand off a parcel.
        float t = client.options.screenEffectScale().get() == 0.0 ? 0.5F : belt.fraction(partial);
        var from = belt.entry();
        var to = belt.exit();
        var side = t < 0.5F ? from : to;
        float offset = (t - 0.5F) * (t < 0.5F ? -0.72F : 0.72F);
        float yaw = Mth.rotLerp(Mth.clamp((t - 0.35F) / 0.3F, 0, 1), from.getOpposite().toYRot(), to.toYRot());
        pose.pushPose();
        pose.translate(0.5 + offset * side.getStepX(), 0, 0.5 + offset * side.getStepZ());
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.pushPose();
        pose.translate(-0.5, 0, -0.5);
        var layer = RenderType.solid();
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                client.getModelManager().getModel(CLEAT), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        pose.popPose();

        boolean stock = FoundryMaterials.isStock(belt.cargo());
        boolean solid = stock || client.getItemRenderer().getModel(belt.cargo(), belt.getLevel(), null, 0).isGui3d();
        pose.translate(0, stock ? (10.25+3*.43)/16 : solid ? 0.81 : 0.70, 0);
        if (!solid) pose.mulPose(Axis.XP.rotationDegrees(-75));
        pose.scale(0.43F, 0.43F, 0.43F);
        client.getItemRenderer().renderStatic(belt.cargo(), stock ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED, light, overlay, pose,
                buffers, belt.getLevel(), 0);
        pose.popPose();
    }
}
