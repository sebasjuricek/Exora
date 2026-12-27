package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.ElectricalBlocks;
import exora.energy.PowerMeterEntity;
import exora.industry.ProductionBlock;
import exora.industry.ProductionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class MachineMotionRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    public static final ModelResourceLocation FAN = model("coal_generator");
    public static final ModelResourceLocation DRUM = model("wire_mill");
    public static final ModelResourceLocation ACTUATOR = model("electronics_workbench");
    public static final ModelResourceLocation JAW = model("ore_crusher");
    public static final ModelResourceLocation NEEDLE = model("power_meter");
    private final WorkshopPart part = new WorkshopPart();

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name + "_moving"));
    }

    @Override public void render(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var state = entity.getBlockState();
        if (entity.getLevel() == null || state.is(ElectricalBlocks.INDUSTRIAL_METER.get())) return;
        var kind = state.getBlock() instanceof ProductionBlock block ? block.kind() : null;
        boolean lit = state.getValue(BlockStateProperties.LIT);
        if (kind == ProductionBlock.Kind.FURNACE) return;
        var minecraft = Minecraft.getInstance();
        boolean animate = minecraft.options.screenEffectScale().get() != 0;
        pose.pushPose();
        pose.translate(.5, .5, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
        pose.translate(-.5, -.5, -.5);
        ModelResourceLocation movingPart;
        if (entity instanceof PowerMeterEntity meter) {
            movingPart = NEEDLE;
            rotate(pose, Axis.ZP, -64 + 128 * meter.needle(), .5, 6.4 / 16, 0);
        } else if (kind == null) {
            movingPart = FAN;
            if (lit) DriveMotor.track(entity);
            if (lit && animate) rotate(pose, Axis.ZP, ticks(entity, partialTick, 16) * 22.5f, 4.4 / 16, 8 / 16.0, 0);
        } else if (kind == ProductionBlock.Kind.MILL) {
            movingPart = DRUM;
            if (lit) DriveMotor.track(entity);
            double work = animate ? ((ProductionEntity) entity).paidWork(partialTick) : 0;
            rotate(pose, Axis.XP, (float) (-360 * (work % 160) / 160), 0, 9 / 16.0, 6 / 16.0);
        } else if (kind == ProductionBlock.Kind.CRUSHER) {
            movingPart = JAW;
            var crusher = (ProductionEntity) entity;
            // Four bites per order. Loss of supply freezes the ore and jaw at the paid position.
            double phase = animate ? crusher.fraction(partialTick) * 8 * Math.PI : 0;
            double stroke = (1 - Math.cos(phase)) * .5;
            if (!crusher.workpiece().isEmpty()) {
                pose.pushPose();
                pose.translate(.5, (6.35 - .87 * stroke) / 16, 3.7 / 16);
                pose.scale(.28f, (float) (.23 - .17 * stroke), .28f);
                minecraft.getItemRenderer().renderStatic(crusher.workpiece(), ItemDisplayContext.FIXED,
                        light, overlay, pose, buffers, entity.getLevel(), 0);
                pose.popPose();
            }
            pose.translate(0, -stroke * 2.12 / 16, 0);
        } else {
            movingPart = ACTUATOR;
            var bench = (ProductionEntity) entity;
            if (!bench.workpiece().isEmpty()) {
                pose.pushPose();
                pose.translate(.5, 10.1 / 16, 5.7 / 16);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                pose.scale(.42f, .42f, .42f);
                minecraft.getItemRenderer().renderStatic(bench.workpiece(), ItemDisplayContext.FIXED,
                        light, overlay, pose, buffers, entity.getLevel(), 0);
                pose.popPose();
            }
            double progress = animate ? bench.fraction(partialTick) : 0;
            pose.translate(0, -(1 - Math.cos(progress * Math.PI * 4)) * .065, 0);
        }
        var layer = RenderType.solid();
        part.draw(pose.last(), buffers.getBuffer(layer), state, minecraft.getModelManager().getModel(movingPart),
                light, overlay, layer);
        pose.popPose();
    }

    private static float ticks(BlockEntity entity, float partial, int period) {
        return Math.floorMod(entity.getLevel().getGameTime(), period) + partial;
    }

    private static void rotate(PoseStack pose, Axis axis, float degrees, double x, double y, double z) {
        pose.translate(x, y, z);
        pose.mulPose(axis.rotationDegrees(degrees));
        pose.translate(-x, -y, -z);
    }
}
