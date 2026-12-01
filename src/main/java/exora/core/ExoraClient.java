package exora.core;

import exora.energy.client.HandCrankRenderer;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressRenderer;
import exora.industry.client.MechanicalPressScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ExoraClient {
    private ExoraClient() {}

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(HandCrankRenderer.ARM_MODEL);
        event.register(MechanicalPressRenderer.RAM_MODEL);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(WorkshopMachines.PRESS_MENU.get(), MechanicalPressScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WorkshopMachines.HAND_CRANK_ENTITY.get(), HandCrankRenderer::new);
        event.registerBlockEntityRenderer(WorkshopMachines.PRESS_ENTITY.get(), MechanicalPressRenderer::new);
    }
}
