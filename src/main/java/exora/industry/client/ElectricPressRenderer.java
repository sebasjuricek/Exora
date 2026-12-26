package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.ElectricPressBlock;
import exora.industry.ElectricPressEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public final class ElectricPressRenderer implements BlockEntityRenderer<ElectricPressEntity> {
    public static final ModelResourceLocation RAM = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/electric_press_ram"));

    private final WorkshopPart part = new WorkshopPart();

    public ElectricPressRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ElectricPressEntity press, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        var minecraft = Minecraft.getInstance();
        var state = press.getBlockState();
        var layer = RenderType.solid();
        if (state.getValue(ElectricPressBlock.LIT)) DriveMotor.track(press);
        float travel = minecraft.options.screenEffectScale().get() == 0 ? 0 : .2f * press.travel(partialTick);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(ElectricPressBlock.FACING).toYRot()));
        pose.translate(-0.5, -0.5 - travel, -0.5);
        part.draw(pose.last(), buffers.getBuffer(layer), state, minecraft.getModelManager().getModel(RAM),
                light, overlay, layer);
        pose.popPose();

        if (press.displayedStock().isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5, 4.71 / 16, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.scale(0.42F, 0.42F, 0.42F);
        minecraft.getItemRenderer().renderStatic(press.displayedStock(), ItemDisplayContext.FIXED, light, overlay,
                pose, buffers, press.getLevel(), 0);
        pose.popPose();
    }
}
