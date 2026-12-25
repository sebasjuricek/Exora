package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.DynamoBlock;
import exora.energy.DynamoEntity;
import exora.industry.client.WorkshopPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

public final class DynamoRenderer implements BlockEntityRenderer<DynamoEntity> {
    public static final ModelResourceLocation ROTOR = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/dynamo_rotor"));

    public static final ModelResourceLocation NEEDLE = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/dynamo_needle"));

    private final WorkshopPart part = new WorkshopPart();

    public DynamoRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DynamoEntity dynamo, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var minecraft = Minecraft.getInstance();
        var state = dynamo.getBlockState();
        var layer = RenderType.solid();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(DynamoBlock.FACING).toYRot()));
        pose.pushPose();
        pose.translate(0, -1 / 16.0, 0);
        if (minecraft.options.screenEffectScale().get() != 0)
            pose.mulPose(Axis.ZP.rotationDegrees(dynamo.rotorAngle(partialTick)));
        pose.translate(-.5, -7 / 16.0, -.5);
        part.draw(pose.last(), buffers.getBuffer(layer), state, minecraft.getModelManager().getModel(ROTOR),
                light, overlay, layer);
        pose.popPose();
        pose.translate(4.7 / 16, 4.24 / 16, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(dynamo.needleAngle()));
        pose.translate(-12.7 / 16, -12.24 / 16, -.5);
        part.draw(pose.last(), buffers.getBuffer(layer), state, minecraft.getModelManager().getModel(NEEDLE),
                light, overlay, layer);
        pose.popPose();
    }
}
