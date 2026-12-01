package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.Spinning;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws the shared rotor for machines that turn while they work. The angle comes from the level
 * clock, so a turning machine costs no network traffic.
 */
public final class RotorRenderer<T extends BlockEntity & Spinning> implements BlockEntityRenderer<T> {
    public static final ModelResourceLocation ROTOR_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/machine_rotor"));

    public RotorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        if (!machine.isSpinning()) return;
        BlockState state = machine.getBlockState();
        var model = Minecraft.getInstance().getModelManager().getModel(ROTOR_MODEL);
        if (model == null) return;
        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        pose.translate(-0.5F, -0.5F, -0.5F);
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(machine.spinAngle(partialTick)));
        pose.translate(-0.5F, -0.5F, -0.5F);

        var layer = RenderType.cutout();
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), buffers.getBuffer(layer), state, model, 1.0F, 1.0F, 1.0F, light, overlay,
                ModelData.EMPTY, layer);
        pose.popPose();
    }
}
