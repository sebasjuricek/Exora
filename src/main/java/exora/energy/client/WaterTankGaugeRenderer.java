package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.SteamMachineBlock;
import exora.energy.WaterStorageTankEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class WaterTankGaugeRenderer implements BlockEntityRenderer<WaterStorageTankEntity> {
    public static final ModelResourceLocation LEVEL_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/water_storage_tank_level"));
    private static final double GAUGE_FLOOR = 3.5 / 16;

    public WaterTankGaugeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(WaterStorageTankEntity tank, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        float fill = tank.displayedFill();
        if (fill == 0) return;
        var client = Minecraft.getInstance();
        var state = tank.getBlockState();
        var layer = RenderType.solid();
        pose.pushPose();
        pose.translate(0.5, GAUGE_FLOOR, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(SteamMachineBlock.FACING).toYRot()));
        pose.scale(1, fill, 1);
        pose.translate(-0.5, -GAUGE_FLOOR, -0.5);
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                client.getModelManager().getModel(LEVEL_MODEL), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        pose.popPose();
    }
}
