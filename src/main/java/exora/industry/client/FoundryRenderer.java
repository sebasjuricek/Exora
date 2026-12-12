package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMachines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Idle mechanisms are part of the chunk mesh. Only lit machines need an animated pass. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class FoundryRenderer implements BlockEntityRenderer<FoundryEntity> {
    private static final ModelResourceLocation SPINDLE = part("spindle");
    private static final ModelResourceLocation CARRIAGE = part("carriage");
    private static final ModelResourceLocation TOOL = part("tool_post");
    private static final ModelResourceLocation WHEEL = part("handwheel");
    private static final ModelResourceLocation HEAD = part("assembly_head");

    interface LatheRig {
        void draw(PoseStack pose, MultiBufferSource buffers, int light, float partial);
    }

    // Older 4.x installations can keep the native mechanism.
    private final LatheRig rig = ModList.get().getModContainerById("geckolib")
            .filter(mod -> mod.getModInfo().getVersion().toString().equals("4.9.6")).isPresent()
            ? new GeckoLathe() : null;

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/" + name));
    }

    @SubscribeEvent
    public static void models(ModelEvent.RegisterAdditional event) {
        event.register(SPINDLE);
        event.register(CARRIAGE);
        event.register(TOOL);
        event.register(WHEEL);
        event.register(HEAD);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FoundryMachines.ENTITY.get(), context -> new FoundryRenderer());
    }

    @Override
    public void render(FoundryEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = entity.getBlockState();
        if (!state.getValue(BlockStateProperties.LIT) || entity.getLevel() == null
                || state.is(FoundryMachines.FURNACE_CONTROLLER.get())) return;
        boolean animate = Minecraft.getInstance().options.screenEffectScale().get() > 0.0;
        float tick = animate ? Math.floorMod(entity.getLevel().getGameTime(), 40) + partial : 0;

        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
        pose.translate(-.5, 0, -.5);
        if (state.is(FoundryMachines.ASSEMBLY_BENCH.get())) {
            pose.translate(0, (Math.cos(tick * Math.PI / 10) - 1) * .75 / 16, 0);
            draw(HEAD, pose, buffers, state, light, overlay);
        } else if (rig != null && animate) {
            rig.draw(pose, buffers, light, partial);
        } else {
            nativeLathe(pose, buffers, state, light, overlay, tick);
        }
        pose.popPose();
    }

    private static void nativeLathe(PoseStack pose, MultiBufferSource buffers, BlockState state,
            int light, int overlay, float tick) {
        pose.pushPose();
        pose.translate(0, 12.0 / 16, 7.0 / 16);
        pose.mulPose(Axis.XP.rotationDegrees(-tick * 18));
        pose.translate(0, -12.0 / 16, -7.0 / 16);
        draw(SPINDLE, pose, buffers, state, light, overlay);
        pose.popPose();

        // Match the rig's 25 tick feed, 5 tick withdrawal and 10 tick return.
        float feed = Math.clamp(Math.min(tick / 25, (37.5f - tick) / 7.5f), 0, 1);
        float lift = Math.clamp(Math.min((tick - 25) / 5, (40 - tick) / 2.5f), 0, 1);
        pose.translate(2.5 * feed / 16, 0, 0);
        draw(CARRIAGE, pose, buffers, state, light, overlay);
        pose.pushPose();
        pose.translate(0, 0, -lift / 16);
        draw(TOOL, pose, buffers, state, light, overlay);
        pose.popPose();
        pose.translate(.5, 10.0 / 16, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(feed * 180));
        pose.translate(-.5, -10.0 / 16, 0);
        draw(WHEEL, pose, buffers, state, light, overlay);
    }

    private static void draw(ModelResourceLocation model, PoseStack pose, MultiBufferSource buffers,
            BlockState state, int light, int overlay) {
        Minecraft client = Minecraft.getInstance();
        RenderType layer = RenderType.solid();
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), state,
                client.getModelManager().getModel(model), 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
    }
}
