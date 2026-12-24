package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.MechanicalPressBlock;
import exora.industry.MechanicalPressEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class MechanicalPressRenderer implements BlockEntityRenderer<MechanicalPressEntity> {
    public static final ModelResourceLocation RAM_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/mechanical_press_ram"));

    public static final ModelResourceLocation WHEEL_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/mechanical_press_wheel"));

    public MechanicalPressRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MechanicalPressEntity press, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        var minecraft = Minecraft.getInstance();
        var state = press.getBlockState();
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(MechanicalPressBlock.FACING).toYRot()));
        boolean motion = minecraft.options.screenEffectScale().get() != 0;
        pose.pushPose();
        pose.translate(-0.5F, -0.5F - (motion ? press.ramTravel(partialTick) : 0), -0.5F);
        var layer = RenderType.solid();
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer),
                state, minecraft.getModelManager().getModel(RAM_MODEL), 1.0F, 1.0F, 1.0F,
                light, overlay, ModelData.EMPTY, layer);
        pose.popPose();

        pose.translate(0, 3.85 / 16, 0);
        if (motion) pose.mulPose(Axis.XP.rotationDegrees(press.wheelAngle(partialTick)));
        pose.translate(-.5, -11.85 / 16, -.5);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer),
                state, minecraft.getModelManager().getModel(WHEEL_MODEL), 1, 1, 1,
                light, overlay, ModelData.EMPTY, layer);
        pose.popPose();

        var stock = press.displayedStock();
        if (stock.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5F, 0.331F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        pose.scale(0.42F, 0.42F, 0.42F);
        minecraft.getItemRenderer().renderStatic(stock, ItemDisplayContext.FIXED, light, overlay, pose, buffers,
                press.getLevel(), 0);
        pose.popPose();
    }
}
