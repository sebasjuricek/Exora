package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.energy.HandCrankBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws the rotating arm and handle. The mount and axle remain part of the block model, so the
 * arm can turn through a full revolution without swapping models.
 */
public final class HandCrankRenderer implements BlockEntityRenderer<HandCrankBlockEntity> {
    public static final ModelResourceLocation ARM_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/hand_crank_arm"));

    // The axle centre in model pixels: x = 8, y = 13.
    private static final float PIVOT_X = 8.0F / 16.0F;
    private static final float PIVOT_Y = 13.0F / 16.0F;

    public HandCrankRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(HandCrankBlockEntity crank, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
            int packedLight, int packedOverlay) {
        BlockState state = crank.getBlockState();
        Direction facing = state.getValue(HandCrankBlock.FACING);
        BakedModel arm = Minecraft.getInstance().getModelManager().getModel(ARM_MODEL);
        if (arm == null) return;

        poseStack.pushPose();
        // Match the blockstate's y rotation around the block centre.
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        // Turn the arm around the axle, which stays on the block's vertical centre line.
        poseStack.translate(PIVOT_X, PIVOT_Y, 0.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(crank.angle(partialTick)));
        poseStack.translate(-PIVOT_X, -PIVOT_Y, -0.5F);

        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(),
                buffer.getBuffer(RenderType.cutout()),
                state,
                arm,
                1.0F,
                1.0F,
                1.0F,
                packedLight,
                packedOverlay,
                ModelData.EMPTY,
                RenderType.cutout());
        poseStack.popPose();
    }
}
