package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.SteamMachineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class SteamMotionRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    public static final ModelResourceLocation FLYWHEEL = model("steam_engine");
    public static final ModelResourceLocation IMPELLER = model("electric_pump");
    private final ModelResourceLocation movingPart;
    private final double centerY;
    private final int period;

    public SteamMotionRenderer(ModelResourceLocation movingPart, double centerY, int period) {
        this.movingPart = movingPart;
        this.centerY = centerY / 16;
        this.period = period;
    }

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name + "_moving"));
    }

    @Override public void render(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var level = entity.getLevel();
        if (level == null) return;
        var state = entity.getBlockState();
        if (!state.getValue(SteamMachineBlock.LIT)) return;
        var client = Minecraft.getInstance();
        var layer = RenderType.solid();
        pose.pushPose();
        pose.translate(0.5, centerY, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(SteamMachineBlock.FACING).toYRot()));
        float phase = Math.floorMod(level.getGameTime(), period) + partialTick;
        pose.mulPose(Axis.ZP.rotationDegrees(phase * 360 / period));
        pose.translate(-0.5, -centerY, -0.5);
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                client.getModelManager().getModel(movingPart), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        pose.popPose();
    }
}
