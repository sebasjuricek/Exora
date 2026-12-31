package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import exora.core.Exora;
import exora.industry.Turning;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/** The rig is shared. Apply every transform per draw, even for two cuts in the same render frame. */
final class GeckoLathe implements FoundryRenderer.LatheRig, GeoAnimatable {
    private Turning.Pose move;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final GeoObjectRenderer<GeckoLathe> renderer = new GeoObjectRenderer<>(
            new DefaultedGeoModel<GeckoLathe>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "power_lathe")) {
                @Override protected String subtype() { return "object"; }

                @Override public void handleAnimations(GeckoLathe lathe, long id,
                        AnimationState<GeckoLathe> state, float partial) {
                    // Gecko subtracts the X offset. Never let an animation clock advance a held job.
                    var cut = lathe.move;
                    getBone("spindle").orElseThrow().setRotX((float) Math.toRadians(cut.turn()));
                    getBone("carriage").orElseThrow().setPosX(-cut.feed());
                    getBone("tool_post").orElseThrow().setPosZ(cut.plunge());
                    getBone("handwheel").orElseThrow().setRotZ((float) Math.toRadians(cut.wheel()));
                }
            });

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public double getTick(Object object) { return 0; }

    @Override public void draw(PoseStack pose, MultiBufferSource buffers, int light, float partial, Turning.Pose move) {
        this.move = move;
        // GeoObjectRenderer 4.9.6 centers objects 0.51 above the origin. Our origin is the floor.
        pose.translate(0, -.51, 0);
        renderer.render(pose, this, buffers, null, null, light, partial);
    }
}
