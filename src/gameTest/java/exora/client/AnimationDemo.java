package exora.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import exora.core.Exora;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtil;

/** Local rendering fixture. No game objects, save data or network registration. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class AnimationDemo {
    private static boolean pending = Boolean.getBoolean("exora.animationDemo");

    @SubscribeEvent
    public static void preview(ClientTickEvent.Post event) {
        if (!pending) return;
        Minecraft client = Minecraft.getInstance();
        if (client.screen instanceof TitleScreen && client.getOverlay() == null) {
            pending = false;
            client.setScreen(new Preview());
        }
    }

    private static final class Meter implements GeoAnimatable {
        private static final RawAnimation SWEEP = RawAnimation.begin().thenLoop("animation.test_meter.sweep");
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        // A simulated operating state stands in for the server's synchronized view.
        private boolean running = true;

        @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>(this, "dial", 2,
                    state -> running ? state.setAndContinue(SWEEP) : PlayState.STOP));
        }

        @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
        @Override public double getTick(Object object) { return RenderUtil.getCurrentTick(); }
    }

    private static final class Preview extends Screen {
        private final Meter meter = new Meter();
        private final DefaultedGeoModel<Meter> model = new DefaultedGeoModel<>(
                ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "test_meter")) {
            @Override protected String subtype() { return "object"; }
            @Override public boolean crashIfBoneMissing() { return true; }
        };
        private final GeoObjectRenderer<Meter> renderer = new GeoObjectRenderer<>(model) {
            @Override public void preRender(PoseStack pose, Meter meter, BakedGeoModel baked,
                    MultiBufferSource buffers, VertexConsumer vertices, boolean reRender, float partialTick,
                    int light, int overlay, int color) {
                // The glow pass inherits the first pass's translation in GeoObjectRenderer 4.9.6.
                if (!reRender) super.preRender(pose, meter, baked, buffers, vertices, false,
                        partialTick, light, overlay, color);
            }
        };

        Preview() {
            super(Component.literal("Electrical bench meter"));
            renderer.addRenderLayer(new AutoGlowingGeoLayer<>(renderer));
        }

        @Override public boolean keyPressed(int key, int scan, int mods) {
            if (key != GLFW.GLFW_KEY_SPACE) return super.keyPressed(key, scan, mods);
            meter.running = !meter.running;
            return true;
        }

        @Override public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
            gui.fillGradient(0, 0, width, height, 0xff263034, 0xff111619);
            int center = width / 2;
            gui.drawCenteredString(font, title, center, 18, 0xffe0d2ae);
            gui.drawCenteredString(font, meter.running ? "Sweep test" : "At rest", center, 32, 0xffffc658);
            gui.drawCenteredString(font, "Space   Run / stop      Esc   Exit", center, height - 22, 0xffc7cdcd);
            gui.flush();

            var pose = gui.pose();
            pose.pushPose();
            pose.translate(center, height * 0.52, 150);
            float size = Math.min(height * 0.52f, width * 0.6f);
            pose.scale(size, -size, -size);
            pose.mulPose(Axis.XP.rotationDegrees(-14));
            pose.mulPose(Axis.YP.rotationDegrees(-26));
            pose.translate(-0.5, -1.01, -0.5);
            renderer.render(pose, meter, gui.bufferSource(), null, null, LightTexture.FULL_BRIGHT, partialTick);
            gui.bufferSource().endBatch();
            pose.popPose();
        }
    }
}
