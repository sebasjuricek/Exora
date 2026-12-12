package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import exora.core.Exora;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtil;

/** All active lathes share one visual cycle. No machine references survive a render. */
final class GeckoLathe implements FoundryRenderer.LatheRig, GeoAnimatable {
    private static final RawAnimation TURN = RawAnimation.begin().thenLoop("animation.power_lathe.turn");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final GeoObjectRenderer<GeckoLathe> renderer = new GeoObjectRenderer<>(
            new DefaultedGeoModel<GeckoLathe>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "power_lathe")) {
                @Override protected String subtype() { return "object"; }
            });

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "turn", 0, state -> state.setAndContinue(TURN)));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public double getTick(Object object) { return RenderUtil.getCurrentTick(); }

    @Override public void draw(PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        // GeoObjectRenderer 4.9.6 centers objects 0.51 above the origin. Our origin is the floor.
        pose.translate(0, -.51, 0);
        renderer.render(pose, this, buffers, null, null, light, partial);
    }
}
