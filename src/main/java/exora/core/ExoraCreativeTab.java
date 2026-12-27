package exora.core;

import exora.energy.ElectricalBlocks;
import exora.energy.UtilityBlocks;
import exora.energy.SteamWorks;
import exora.materials.OreMaterials;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
import exora.equipment.WorkshopEquipment;
import exora.industry.WorkshopMachines;
import exora.industry.ElectricalMachines;
import exora.industry.ProductionMachines;
import exora.industry.FoundryMachines;
import exora.materials.FoundryMaterials;
import exora.logistics.Handling;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.WorkshopMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExoraCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Exora.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXORA = TABS.register(
            "exora", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.exora"))
                    .icon(() -> new ItemStack(WorkshopEquipment.WORKSHOP_HAMMER.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(WorkshopEquipment.WORKSHOP_HAMMER.get());
                        output.accept(WorkshopMaterials.COPPER_METAL_BLANK.get());
                        output.accept(WorkshopMaterials.IRON_METAL_BLANK.get());
                        output.accept(WorkshopMachines.HAND_CRANK.get());
                        output.accept(WorkshopMachines.MECHANICAL_PRESS.get());
                        output.accept(WorkshopMaterials.COPPER_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.IRON_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
                        output.accept(ElectricalMaterials.COPPER_WIRE.get());
                        output.accept(ElectricalMaterials.CERAMIC_INSULATOR.get());
                        output.accept(ElectricalMaterials.INSULATED_CABLE.get());
                        output.accept(ElectricalBlocks.LOCAL_CABLE.get());
                        output.accept(ElectricalBlocks.DYNAMO.get());
                        output.accept(ElectricalMachines.ELECTRIC_PRESS.get());
                        output.accept(ElectricalBlocks.COAL_GENERATOR.get());
                        output.accept(ElectricalBlocks.POWER_METER.get());
                        output.accept(ElectricalBlocks.REINFORCED_CABLE.get());
                        output.accept(ProductionMachines.ELECTRIC_FURNACE.get());
                        output.accept(ProductionMachines.WIRE_MILL.get());
                        output.accept(ProductionMachines.ELECTRONICS_WORKBENCH.get());
                        output.accept(ElectricalMaterials.FORMED_CASE.get());
                        output.accept(ElectricalMaterials.CONTACT_STRIP.get());
                        output.accept(ElectricalMaterials.ELECTRICAL_CONTACT.get());
                        output.accept(ElectricalMaterials.WOUND_COIL.get());
                        output.accept(ElectricalMaterials.CAPACITOR.get());
                        output.accept(ElectricalMaterials.BASIC_CIRCUIT.get());
                        output.accept(ElectricalMaterials.CONTROL_RELAY.get());
                        output.accept(ElectricalMaterials.ELECTRIC_MOTOR.get());
                        output.accept(ElectricalMaterials.FUSE_CARTRIDGE.get());
                        output.accept(ElectricalMaterials.ASH.get());
                        output.accept(ElectricalBlocks.INDUSTRIAL_TRUNK.get());
                        output.accept(ElectricalBlocks.INDUSTRIAL_METER.get());
                        output.accept(UtilityBlocks.BREAKER.get());
                        output.accept(ElectricalEquipment.CELL_II.get());
                        output.accept(ElectricalEquipment.PACK_II.get());
                        output.accept(UtilityBlocks.BANK_II.get());
                        output.accept(UtilityBlocks.DOCK_II.get());
                        output.accept(UtilityBlocks.BANK.get());
                        output.accept(ElectricalEquipment.BATTERY_CELL.get());
                        output.accept(ElectricalEquipment.PORTABLE_BATTERY.get());
                        output.accept(UtilityBlocks.DOCK.get());
                        output.accept(UtilityBlocks.SWITCH.get());
                        output.accept(UtilityBlocks.FUSE_BOX.get());
                        output.accept(UtilityBlocks.READER.get());
                        output.accept(UtilityBlocks.CLIP.get());
                        output.accept(UtilityBlocks.LINK.get());
                        output.accept(ElectricalBlocks.STATUS_INDICATOR.get());
                        output.accept(ElectricalEquipment.WORK_LIGHT.get());
                        output.accept(ElectricalEquipment.SETTER.get());
                        output.accept(ElectricalEquipment.FIELD_METER.get());
                        output.accept(SteamWorks.BOILER.get());
                        output.accept(SteamWorks.ENGINE.get());
                        output.accept(SteamWorks.STEAM_PIPE.get());
                        output.accept(SteamWorks.WATER_PIPE.get());
                        output.accept(SteamWorks.RELIEF_VALVE.get());
                        output.accept(SteamWorks.PUMP.get());
                        output.accept(SteamWorks.WATER_STORAGE_TANK.get());
                        output.accept(ProductionMachines.ORE_CRUSHER.get());
                        output.accept(OreMaterials.CRUSHED_IRON.get());
                        output.accept(OreMaterials.CRUSHED_COPPER.get());
                        output.accept(OreMaterials.TAILINGS.get());
                        output.accept(OreMaterials.AGGREGATE.get());
                        output.accept(IndustrialBlocks.ASH_AGGREGATE.get());
                        output.accept(IndustrialBlocks.INDUSTRIAL_FLOORING.get());
                        output.accept(IndustrialBlocks.IRON_CASING.get());
                        output.accept(IndustrialBlocks.COPPER_PANEL.get());
                        output.accept(IndustrialBlocks.METAL_GRATING.get());
                        output.accept(EngineerEquipment.HEAD.get());
                        output.accept(EngineerEquipment.PANEL.get());
                        output.accept(EngineerEquipment.DRIVE.get());
                        EngineerEquipment.PIECES.forEach(piece -> output.accept(piece.get()));
                        FoundryMachines.display(output);
                        FoundryMaterials.display(output);
                        exora.equipment.SurveyKit.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                        exora.industry.FieldWorks.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                        Handling.display(output);
                    })
                    .build());

    private ExoraCreativeTab() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
