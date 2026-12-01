package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.DynamoBlock;
import exora.energy.DynamoEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class DynamoRenderer implements BlockEntityRenderer<DynamoEntity> {
    public static final ModelResourceLocation ROTOR = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/dynamo_rotor"));

    public DynamoRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DynamoEntity dynamo, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var minecraft = Minecraft.getInstance();
        var state = dynamo.getBlockState();
        var layer = RenderType.solid();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(DynamoBlock.FACING).toYRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(dynamo.rotorAngle(partialTick)));
        pose.translate(-0.5, -0.5, -0.5);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                minecraft.getModelManager().getModel(ROTOR), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        pose.popPose();
    }
}
