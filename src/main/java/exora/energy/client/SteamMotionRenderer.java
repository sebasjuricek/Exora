package exora.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.energy.BoilerEntity;
import exora.energy.SteamEngineEntity;
import exora.energy.SteamMachineBlock;
import exora.energy.SteamMachineEntity;
import exora.industry.client.WorkshopPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** North-facing model coordinates in sixteenths. Only the drive train and instruments are live. */
public final class SteamMotionRenderer<T extends SteamMachineEntity> implements BlockEntityRenderer<T> {
    public static final ModelResourceLocation FLYWHEEL = model("steam_engine_moving");
    public static final ModelResourceLocation ROD = model("engine_rod");
    public static final ModelResourceLocation SLIDE = model("engine_crosshead");
    public static final ModelResourceLocation IMPELLER = model("electric_pump_moving");
    public static final ModelResourceLocation NEEDLE = model("boiler_hand");
    public static final ModelResourceLocation GLASS = model("plant_glass");
    private final WorkshopPart part = new WorkshopPart();

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name));
    }

    @Override public void render(T entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var level = entity.getLevel();
        if (level == null) return;
        var state = entity.getBlockState();
        boolean animate = Minecraft.getInstance().options.screenEffectScale().get() != 0;
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(SteamMachineBlock.FACING).toYRot()));
        pose.translate(-.5, 0, -.5);
        if (entity instanceof SteamEngineEntity engine) {
            float degrees = animate ? engine.shaftAngle(partial) : 0;
            pose.pushPose();
            turn(pose, 8, 7, degrees);
            draw(FLYWHEEL, entity, pose, buffers, light, overlay);
            pose.popPose();

            // Crank throw 1.5, eye-to-eye length 4. The slider stays on x=8 throughout the stroke.
            double radians = Math.toRadians(degrees);
            double dx = -1.5 * Math.sin(radians);
            double dy = 1.5 * Math.cos(radians) - 1.5;
            pose.pushPose();
            pose.translate(dx / 16, dy / 16, 0);
            turn(pose, 8, 8.5, (float) Math.toDegrees(Math.asin(dx / 4)));
            draw(ROD, entity, pose, buffers, light, overlay);
            pose.popPose();
            pose.translate(0, (dy + Math.sqrt(16 - dx * dx) - 4) / 16, 0);
            draw(SLIDE, entity, pose, buffers, light, overlay);
        } else {
            int water = entity.displayed() & 15;
            boolean boiler = entity instanceof BoilerEntity;
            if (water > 0) {
                pose.pushPose();
                pose.translate((boiler ? 2.4 : 12.2) / 16, (boiler ? 7.4 : 5.1) / 16, 1.14 / 16);
                pose.scale(boiler ? 1.25f : 1.4f, water * (boiler ? .545f : .79f), 1);
                draw(GLASS, entity, pose, buffers, light, overlay);
                pose.popPose();
            }
            if (boiler) {
                turn(pose, 8, 8.93, 64 - (entity.displayed() >> 4) * 16);
                draw(NEEDLE, entity, pose, buffers, light, overlay);
            } else {
                if (animate && (entity.displayed() & 16) != 0) {
                    // One blade pitch per successful intake, synced to the staggered four-tick batch.
                    long clock = level.getGameTime() + entity.getBlockPos().hashCode();
                    turn(pose, 6, 8.35, (Math.floorMod(clock, 4) + partial) * 22.5f);
                }
                draw(IMPELLER, entity, pose, buffers, light, overlay);
            }
        }
        pose.popPose();
    }

    private static void turn(PoseStack pose, double x, double y, float angle) {
        pose.translate(x / 16, y / 16, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(-x / 16, -y / 16, 0);
    }

    private void draw(ModelResourceLocation model, T entity, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        var layer = RenderType.solid();
        part.draw(pose.last(), buffers.getBuffer(layer), entity.getBlockState(),
                Minecraft.getInstance().getModelManager().getModel(model), light, overlay, layer);
    }
}
