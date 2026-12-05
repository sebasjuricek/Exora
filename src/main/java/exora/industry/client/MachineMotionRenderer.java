package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.ProductionBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class MachineMotionRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    public static final ModelResourceLocation FAN = model("coal_generator");
    public static final ModelResourceLocation DRUM = model("wire_mill");
    public static final ModelResourceLocation ACTUATOR = model("electronics_workbench");
    public static final ModelResourceLocation JAW = model("ore_crusher");
    private final boolean generator;

    public MachineMotionRenderer(boolean generator) { this.generator = generator; }

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name + "_moving"));
    }

    @Override public void render(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var state = entity.getBlockState();
        var kind = generator ? null : ((ProductionBlock) state.getBlock()).kind();
        if (kind == ProductionBlock.Kind.FURNACE || entity.getLevel() == null) return;
        boolean lit = state.getValue(BlockStateProperties.LIT);
        if (kind == ProductionBlock.Kind.CRUSHER && !lit) return;
        var layer = RenderType.solid();
        var minecraft = Minecraft.getInstance();

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        ModelResourceLocation movingPart;
        if (generator) {
            movingPart = FAN;
            if (lit) rotate(pose, Axis.ZP, ticks(entity, partialTick, 12) * 30, 5.10 / 16, 8.18 / 16, 0);
        } else if (kind == ProductionBlock.Kind.MILL) {
            movingPart = DRUM;
            if (lit) rotate(pose, Axis.XP, -ticks(entity, partialTick, 20) * 18, 0, 8.0 / 16, 6.7 / 16);
        } else if (kind == ProductionBlock.Kind.CRUSHER) {
            movingPart = JAW;
            double phase = ticks(entity, partialTick, 8) * Math.PI / 4;
            pose.translate(0, -(1 - Math.cos(phase)) * 0.09, 0);
        } else {
            movingPart = ACTUATOR;
            if (lit) {
                double phase = ticks(entity, partialTick, 12) * Math.PI / 6;
                pose.translate(0, -(1 - Math.cos(phase)) * 0.031, 0);
            }
        }
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                minecraft.getModelManager().getModel(movingPart), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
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
