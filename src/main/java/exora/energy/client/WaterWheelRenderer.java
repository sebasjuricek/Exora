package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.WaterWheelBlock;
import exora.energy.WaterWheelEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class WaterWheelRenderer implements BlockEntityRenderer<WaterWheelEntity> {
    public static final ModelResourceLocation ROTOR_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/water_wheel_rotor"));

    public WaterWheelRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WaterWheelEntity wheel, float partialTick, PoseStack pose, MultiBufferSource buffer,
            int packedLight, int packedOverlay) {
        var state = wheel.getBlockState();
        float angle = state.getValue(WaterWheelBlock.POWERED) && wheel.getLevel() != null
                ? (wheel.getLevel().getGameTime() % 120 + partialTick) * 3.0F : 0.0F;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(WaterWheelBlock.FACING).toYRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(-0.5F, -0.5F, -0.5F);
        var renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        var rotor = Minecraft.getInstance().getModelManager().getModel(ROTOR_MODEL);
        var layer = RenderType.solid();
        renderer.renderModel(pose.last(), buffer.getBuffer(layer), state, rotor, 1.0F, 1.0F, 1.0F,
                packedLight, packedOverlay, ModelData.EMPTY, layer);
        pose.popPose();
    }
}
