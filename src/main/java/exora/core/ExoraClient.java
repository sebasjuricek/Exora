package exora.core;

import exora.energy.client.HandCrankRenderer;
import exora.energy.ElectricalBlocks;
import exora.energy.client.DynamoRenderer;
import exora.energy.client.DynamoScreen;
import exora.energy.client.CoalGeneratorScreen;
import exora.energy.client.PowerMeterScreen;
import exora.industry.ElectricalMachines;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressRenderer;
import exora.industry.client.MechanicalPressScreen;
import exora.industry.client.ElectricPressRenderer;
import exora.industry.client.ElectricPressScreen;
import exora.industry.client.ElectricFurnaceScreen;
import exora.industry.client.WireMillScreen;
import exora.industry.client.ElectronicsWorkbenchScreen;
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
        event.register(DynamoRenderer.ROTOR);
        event.register(ElectricPressRenderer.RAM);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(WorkshopMachines.PRESS_MENU.get(), MechanicalPressScreen::new);
        event.register(ElectricalBlocks.DYNAMO_MENU.get(), DynamoScreen::new);
        event.register(ElectricalMachines.PRESS_MENU.get(), ElectricPressScreen::new);
        event.register(ElectricalBlocks.GENERATOR_MENU.get(), CoalGeneratorScreen::new);
        event.register(ElectricalBlocks.METER_MENU.get(), PowerMeterScreen::new);
        event.register(ElectricalMachines.FURNACE_MENU.get(), ElectricFurnaceScreen::new);
        event.register(ElectricalMachines.MILL_MENU.get(), WireMillScreen::new);
        event.register(ElectricalMachines.WORKBENCH_MENU.get(), ElectronicsWorkbenchScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WorkshopMachines.HAND_CRANK_ENTITY.get(), HandCrankRenderer::new);
        event.registerBlockEntityRenderer(WorkshopMachines.PRESS_ENTITY.get(), MechanicalPressRenderer::new);
        event.registerBlockEntityRenderer(ElectricalBlocks.DYNAMO_ENTITY.get(), DynamoRenderer::new);
        event.registerBlockEntityRenderer(ElectricalMachines.PRESS_ENTITY.get(), ElectricPressRenderer::new);
    }
}