package exora.core;

import exora.equipment.ScannerItem;
import net.minecraft.client.Minecraft;
import exora.equipment.SurveyKit;
import exora.industry.FieldWorks;
import exora.industry.client.FieldScreen;
import exora.materials.Petroleum;
import exora.energy.client.HandCrankRenderer;
import exora.energy.ElectricalBlocks;
import exora.energy.UtilityBlocks;
import exora.energy.SteamWorks;
import exora.energy.client.SteamScreen;
import exora.energy.client.SteamMotionRenderer;
import exora.energy.client.WaterTankGaugeRenderer;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import exora.energy.client.UtilityScreen;
import exora.energy.client.DockStockRenderer;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import exora.energy.client.DynamoRenderer;
import exora.energy.client.DynamoScreen;
import exora.industry.ElectricalMachines;
import exora.industry.ProductionMachines;
import exora.industry.FoundryMachines;
import exora.industry.client.FoundryScreen;
import exora.industry.client.MachineScreen;
import exora.industry.client.MachineMotionRenderer;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressRenderer;
import exora.industry.client.MechanicalPressScreen;
import exora.industry.client.ElectricPressRenderer;
import exora.industry.client.ElectricPressScreen;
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
    public static void survey(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event) {
        event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "survey"), exora.equipment.client.SurveyReadout::render);
    }

    @SubscribeEvent
    public static void itemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(SurveyKit.SCANNER.get(), ResourceLocation.fromNamespaceAndPath("exora","bearing"),
                    (stack, level, entity, seed) -> {
                        var n = ScannerItem.data(stack);
                        if (!n.contains("reading")) return 0;
                        int bearing = n.getInt("reading");
                        int step = Math.floorMod(bearing - n.getInt("previous") + 4, 8) - 4;
                        long age = level == null || Minecraft.getInstance().options.screenEffectScale().get() == 0
                                ? 10 : level.getGameTime() - n.getLong("scanned");
                        if (age >= 0 && age < 8) {
                            float remaining = 1-age/8f;
                            bearing = Math.floorMod(bearing - Math.round(step*remaining*remaining),8);
                        }
                        return (1+bearing+(n.getBoolean("sight") && age >= 4 ? 8 : 0))/16f;
                    });
            var id = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "charge");
            for (var piece : EngineerEquipment.PIECES)
                ItemProperties.register(piece.get(), id, (stack, level, entity, seed) ->
                        EngineerEquipment.gaugeStep(stack) / 3.0F);
            var stroke = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "stroke");
            for (var piece : EngineerEquipment.PIECES) {
                if (!(piece.get() instanceof exora.equipment.EngineerTool)) continue;
                // Move the eccentric with the hand. Never write animation state onto the item.
                ItemProperties.register(piece.get(), stroke, (stack, level, user, seed) ->
                        user != null && user.swinging && user.swingingArm != null
                                && user.getItemInHand(user.swingingArm) == stack && user.swingTime >= 1 && user.swingTime <= 3
                                && Minecraft.getInstance().options.screenEffectScale().get() > 0
                                && EngineerEquipment.powered(stack) ? 1 : 0);
            }
            ItemProperties.register(ElectricalEquipment.SETTER.get(), id, (stack, level, entity, seed) ->
                    exora.equipment.ConstructionSetter.charge(stack) / (float) exora.equipment.ConstructionSetter.CAPACITY);
            for (var item : java.util.List.of(ElectricalEquipment.BATTERY_CELL.get(), ElectricalEquipment.PORTABLE_BATTERY.get(),
                    ElectricalEquipment.CELL_II.get(), ElectricalEquipment.PACK_II.get(),
                    ElectricalEquipment.WORK_LIGHT.get(), ElectricalEquipment.FIELD_METER.get()))
                ItemProperties.register(item, id, (stack, level, entity, seed) -> item.charge(stack) / (float) item.capacity());
        });
    }

    @SubscribeEvent
    public static void appearance(RegisterClientExtensionsEvent event) {
        var shell = new exora.equipment.client.EngineerShell();
        for (var piece : EngineerEquipment.PIECES)
            if (piece.get() instanceof exora.equipment.EngineerArmor) event.registerItem(shell, piece.get());
        for (var oil : Petroleum.values()) event.registerFluidType(new IClientFluidTypeExtensions() {
            private final ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath("exora","block/"+oil.id);
            @Override public ResourceLocation getStillTexture() { return sprite; }
            @Override public ResourceLocation getFlowingTexture() { return sprite; }
        },oil.type.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private final ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "block/steam_vapor");
            @Override public ResourceLocation getStillTexture() { return sprite; }
            @Override public ResourceLocation getFlowingTexture() { return sprite; }
        }, SteamWorks.STEAM_TYPE.get());
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(HandCrankRenderer.ARM_MODEL);
        event.register(MechanicalPressRenderer.RAM_MODEL);
        event.register(MechanicalPressRenderer.WHEEL_MODEL);
        event.register(DynamoRenderer.ROTOR);
        event.register(DynamoRenderer.NEEDLE);
        event.register(ElectricPressRenderer.RAM);
        event.register(MachineMotionRenderer.FAN);
        event.register(MachineMotionRenderer.NEEDLE);
        event.register(MachineMotionRenderer.DRUM);
        event.register(MachineMotionRenderer.ACTUATOR);
        event.register(MachineMotionRenderer.JAW);
        event.register(SteamMotionRenderer.FLYWHEEL);
        event.register(SteamMotionRenderer.IMPELLER);
        event.register(SteamMotionRenderer.ROD);
        event.register(SteamMotionRenderer.SLIDE);
        event.register(SteamMotionRenderer.NEEDLE);
        event.register(SteamMotionRenderer.GLASS);
        event.register(WaterTankGaugeRenderer.LEVEL_MODEL);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        FieldWorks.PANELS.forEach((k,type) -> event.<MachineMenu, FieldScreen>register(type.get(), (m,i,t) -> new FieldScreen(m,i,t,k)));
        FoundryMachines.MENUS.values().forEach(type -> event.register(type.get(), FoundryScreen::new));
        event.register(WorkshopMachines.PRESS_MENU.get(), MechanicalPressScreen::new);
        event.register(ElectricalBlocks.DYNAMO_MENU.get(), DynamoScreen::new);
        event.register(ElectricalMachines.PRESS_MENU.get(), ElectricPressScreen::new);
        event.register(ElectricalBlocks.GENERATOR_MENU.get(), MachineScreen::new);
        event.register(ElectricalBlocks.METER_MENU.get(), MachineScreen::new);
        event.register(ProductionMachines.FURNACE_MENU.get(), MachineScreen::new);
        event.register(ProductionMachines.MILL_MENU.get(), MachineScreen::new);
        event.register(ProductionMachines.BENCH_MENU.get(), MachineScreen::new);
        event.register(ProductionMachines.CRUSHER_MENU.get(), MachineScreen::new);
        event.register(SteamWorks.BOILER_MENU.get(), SteamScreen::new);
        event.register(SteamWorks.ENGINE_MENU.get(), SteamScreen::new);
        event.register(SteamWorks.PUMP_MENU.get(), SteamScreen::new);
        event.register(SteamWorks.WATER_TANK_MENU.get(), SteamScreen::new);
        event.register(UtilityBlocks.STOCK_MENU.get(), exora.energy.client.StockScreen::new);
        event.register(UtilityBlocks.BANK_MENU.get(), UtilityScreen::new);
        event.register(UtilityBlocks.DOCK_MENU.get(), UtilityScreen::new);
        event.register(UtilityBlocks.FUSE_MENU.get(), UtilityScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WorkshopMachines.HAND_CRANK_ENTITY.get(), HandCrankRenderer::new);
        event.registerBlockEntityRenderer(WorkshopMachines.PRESS_ENTITY.get(), MechanicalPressRenderer::new);
        event.registerBlockEntityRenderer(ElectricalBlocks.DYNAMO_ENTITY.get(), DynamoRenderer::new);
        event.registerBlockEntityRenderer(ElectricalMachines.PRESS_ENTITY.get(), ElectricPressRenderer::new);
        event.registerBlockEntityRenderer(ElectricalBlocks.GENERATOR_ENTITY.get(), context -> new MachineMotionRenderer<>());
        event.registerBlockEntityRenderer(ElectricalBlocks.METER_ENTITY.get(), context -> new MachineMotionRenderer<>());
        event.registerBlockEntityRenderer(ProductionMachines.ENTITY.get(), context -> new MachineMotionRenderer<>());
        event.registerBlockEntityRenderer(UtilityBlocks.DOCK_ENTITY.get(), DockStockRenderer::new);
        event.registerBlockEntityRenderer(SteamWorks.ENGINE_ENTITY.get(), context -> new SteamMotionRenderer<>());
        event.registerBlockEntityRenderer(SteamWorks.PUMP_ENTITY.get(), context -> new SteamMotionRenderer<>());
        event.registerBlockEntityRenderer(SteamWorks.BOILER_ENTITY.get(), context -> new SteamMotionRenderer<>());
        event.registerBlockEntityRenderer(SteamWorks.WATER_TANK_ENTITY.get(), WaterTankGaugeRenderer::new);
    }
}
