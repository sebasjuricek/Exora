package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import exora.core.Exora;
import exora.industry.FoundryBlock;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMachines;
import exora.industry.FurnacePlan;
import exora.industry.Hearth;
import exora.industry.Turning;
import exora.materials.FoundryMaterials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Idle mechanisms are baked. A held bench order keeps only the seated part. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class FoundryRenderer implements BlockEntityRenderer<FoundryEntity> {
    private static final ModelResourceLocation SPINDLE = part("spindle");
    private static final ModelResourceLocation CARRIAGE = part("carriage");
    private static final ModelResourceLocation TOOL = part("tool_post");
    private static final ModelResourceLocation WHEEL = part("handwheel");
    private static final ModelResourceLocation BLANK = part("round_blank"), PAIR = part("rod_pair"), AXLE = part("axle_blank");
    private static final ModelResourceLocation HEAD = part("assembly_head");

    private static final ModelResourceLocation HOOD = part("draft_hood"), DOOR = part("fire_door"),
            RETURN = part("charge_return"), SPOUT = part("slag_spout"), SOAK = part("fire_soak"),
            BATH = part("fire_bath"), EMBER = part("fire_ember"), FAULT = part("heat_fault"), READY = part("heat_ready");
    private final ItemStack steel = FoundryMaterials.STEEL_INGOT.toStack(), slag = FoundryMaterials.FURNACE_SLAG.toStack();

    interface LatheRig {
        void draw(PoseStack pose, MultiBufferSource buffers, int light, float partial, Turning.Pose move);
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
        event.register(BLANK);
        event.register(PAIR);
        event.register(AXLE);
        event.register(SPINDLE);
        event.register(CARRIAGE);
        event.register(TOOL);
        event.register(WHEEL);
        event.register(HEAD);
        for (var model : new ModelResourceLocation[]{HOOD, DOOR, RETURN, SPOUT, SOAK, BATH, EMBER, FAULT, READY})
            event.register(model);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FoundryMachines.ENTITY.get(), context -> new FoundryRenderer());
    }

    @Override public AABB getRenderBoundingBox(FoundryEntity entity) {
        var box = new AABB(entity.getBlockPos());
        return entity.getBlockState().is(FoundryMachines.FURNACE_CONTROLLER.get()) ? box.inflate(1).move(0, .5, 0) : box;
    }

    @Override
    public void render(FoundryEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = entity.getBlockState();
        boolean lit = state.getValue(BlockStateProperties.LIT);
        boolean furnace = state.is(FoundryMachines.FURNACE_CONTROLLER.get());
        boolean lathe = state.is(FoundryMachines.POWER_LATHE.get());
        if (entity.getLevel() == null || lathe && (entity.turning() == null || !state.getValue(FoundryBlock.CLAMPED))
                || !lathe && !furnace && !lit && entity.displayPart().isEmpty()) return;
        boolean animate = Minecraft.getInstance().options.screenEffectScale().get() > 0.0;

        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
        pose.translate(-.5, 0, -.5);
        if (furnace) {
            hearth(entity, pose, buffers, state, light, overlay, entity.doorLift(partial, animate));
        } else if (state.is(FoundryMachines.ASSEMBLY_BENCH.get())) {
            var part = entity.displayPart();
            if (!part.isEmpty()) {
                // Mesh floor y=5. Seat it on the pad at 8.5, inside the idle head's 1.5-unit gap.
                pose.pushPose();
                pose.translate(.5, (8.5 + 3 * .16) / 16, 7.5 / 16);
                pose.scale(.42F, .16F, .42F);
                Minecraft.getInstance().getItemRenderer().renderStatic(part, ItemDisplayContext.NONE, light, overlay,
                        pose, buffers, entity.getLevel(), 0);
                pose.popPose();
            }
            if (lit) {
                // Top of each stock mesh above its base, in art/foundry/stock.py units.
                double height = part.isEmpty() ? 0 : part.is(FoundryMaterials.STEEL_FRAME) ? 5.5
                        : part.is(FoundryMaterials.LINEAR_ACTUATOR) ? 6
                        : part.is(FoundryMaterials.CONTROL_ASSEMBLY) ? 4.75 : 7.5;
                float tick = animate ? Math.floorMod(entity.getLevel().getGameTime(), 40) + partial : 0;
                double stroke = 1.5 - height * .16;
                pose.translate(0, (Math.cos(tick * Math.PI / 10) - 1) * stroke / 32, 0);
                draw(HEAD, pose, buffers, state, light, overlay);
            }
        } else {
            var move = entity.toolPose(partial, animate);
            var stock = switch (entity.turning()) {
                case AXLE -> AXLE;
                case RODS -> move.progress() >= .74F ? PAIR : BLANK;
                case OTHER -> BLANK;
            };
            pose.pushPose();
            pose.translate(0, 11.0 / 16, .5);
            pose.mulPose(Axis.XP.rotationDegrees(move.turn()));
            pose.translate(0, -11.0 / 16, -.5);
            draw(stock, pose, buffers, state, light, overlay);
            if (rig == null) draw(SPINDLE, pose, buffers, state, light, overlay);
            pose.popPose();
            if (rig != null) rig.draw(pose, buffers, light, partial, move);
            else nativeLathe(pose, buffers, state, light, overlay, move);
        }
        pose.popPose();
    }

    private void hearth(FoundryEntity entity, PoseStack pose, MultiBufferSource buffers, BlockState state,
            int light, int overlay, float lift) {
        int face = entity.hearth();
        if (face == 0) return;
        boolean stopped = (face & Hearth.HOLD) != 0;
        draw(stopped ? FAULT : READY, pose, buffers, state, LightTexture.FULL_BRIGHT, overlay);
        if ((face & Hearth.FORMED) == 0) return;
        int step = face & Hearth.STEP;
        if (step > 0)
            draw(stopped ? EMBER : step <= 4 ? SOAK : BATH, pose, buffers, state,
                    stopped ? light : LightTexture.FULL_BRIGHT, overlay);
        pose.pushPose();
        pose.translate(0, lift / 16, -1.7 / 16);
        draw(DOOR, pose, buffers, state, light, overlay);
        pose.popPose();
        pose.pushPose();
        pose.translate(0, 1, -3.0 / 16);
        draw(HOOD, pose, buffers, state, light, overlay);
        pose.popPose();

        // A client at the edge of its view distance may not have the adjacent column.
        var plan = new FurnacePlan(entity.getBlockPos(), state.getValue(BlockStateProperties.HORIZONTAL_FACING),
                (face & Hearth.UPPER) != 0);
        if (FurnacePlan.loaded(entity.getLevel(), plan.pos(FurnacePlan.INLET)) != plan.expected(FurnacePlan.INLET)) return;
        pose.translate(-1, 0, 0);
        draw(RETURN, pose, buffers, state, light, overlay);
        if ((face & Hearth.STEEL) != 0) stock(entity, steel, pose, buffers, light, overlay, 6.25, 4.125);
        if (plan.slag() && FurnacePlan.loaded(entity.getLevel(), plan.pos(FurnacePlan.SLAG)) == plan.expected(FurnacePlan.SLAG)) {
            pose.translate(0, 1, 0);
            draw(SPOUT, pose, buffers, state, light, overlay);
            if ((face & Hearth.SLAG) != 0) stock(entity, slag, pose, buffers, light, overlay, 8, 6);
        }
    }

    private void stock(FoundryEntity entity, ItemStack stock, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay, double x, double y) {
        pose.pushPose();
        pose.translate(x / 16, (y + 3 * .36) / 16, 1.25 / 16);
        pose.scale(.36F, .36F, .36F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stock, ItemDisplayContext.NONE, light, overlay,
                pose, buffers, entity.getLevel(), 0);
        pose.popPose();
    }

    private static void nativeLathe(PoseStack pose, MultiBufferSource buffers, BlockState state,
            int light, int overlay, Turning.Pose move) {
        pose.translate(move.feed() / 16, 0, 0);
        draw(CARRIAGE, pose, buffers, state, light, overlay);
        pose.pushPose();
        pose.translate(0, 0, move.plunge() / 16);
        draw(TOOL, pose, buffers, state, light, overlay);
        pose.popPose();
        pose.translate(5.0 / 16, 6.625 / 16, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(move.wheel()));
        pose.translate(-5.0 / 16, -6.625 / 16, 0);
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
