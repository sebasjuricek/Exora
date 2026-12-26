package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.energy.ChargingDockEntity;
import exora.energy.UtilityBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;

public final class DockStockRenderer implements BlockEntityRenderer<ChargingDockEntity> {
    public DockStockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(ChargingDockEntity dock, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        var stock = dock.displayedItem();
        if (stock.isEmpty()) return;
        var state = dock.getBlockState();
        pose.pushPose();
        boolean cradle = state.is(exora.energy.UtilityBlocks.DOCK.get());
        pose.translate(0.5, cradle ? 0.585 : 0.42, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(UtilityBlock.FACING).toYRot()));
        pose.translate(0, 0, -0.04);
        pose.mulPose(Axis.XP.rotationDegrees(cradle ? 35 : -60));
        pose.scale(0.56F, 0.56F, 0.56F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stock, ItemDisplayContext.FIXED, light, overlay, pose,
                buffers, dock.getLevel(), 0);
        pose.popPose();
    }
}
