package exora.core;

import exora.equipment.ElectricalEquipment;
import exora.equipment.WorkshopEquipment;
import exora.energy.EnergyContent;
import exora.industry.ElectricMachines;
import exora.industry.WorkshopMachines;
import exora.materials.ElectricalMaterials;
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
                        output.accept(WorkshopMaterials.COPPER_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.IRON_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
                        output.accept(WorkshopMachines.HAND_CRANK.get());
                        output.accept(WorkshopMachines.MECHANICAL_PRESS.get());

                        output.accept(ElectricalMaterials.COPPER_WIRE.get());
                        output.accept(ElectricalMaterials.INSULATED_CABLE.get());
                        output.accept(ElectricalMaterials.CERAMIC_INSULATOR.get());
                        output.accept(ElectricalMaterials.FORMED_CASE.get());
                        output.accept(ElectricalMaterials.CONTACT_STRIP.get());
                        output.accept(ElectricalMaterials.ELECTRICAL_CONTACT.get());
                        output.accept(ElectricalMaterials.WOUND_COIL.get());
                        output.accept(ElectricalMaterials.CAPACITOR.get());
                        output.accept(ElectricalMaterials.BASIC_CIRCUIT.get());
                        output.accept(ElectricalMaterials.CONTROL_RELAY.get());
                        output.accept(ElectricalMaterials.ELECTRIC_MOTOR.get());
                        output.accept(ElectricalMaterials.FUSE_CARTRIDGE.get());
                        output.accept(ElectricalMaterials.CRUSHED_COPPER.get());
                        output.accept(ElectricalMaterials.CRUSHED_IRON.get());
                        output.accept(ElectricalMaterials.TAILINGS.get());
                        output.accept(ElectricalMaterials.ASH.get());
                        output.accept(ElectricalMaterials.ENGINEER_TOOL_HEAD.get());
                        output.accept(ElectricalMaterials.ENGINEER_ARMOR_PANEL.get());
                        output.accept(ElectricalMaterials.ENGINEER_DRIVE.get());

                        output.accept(EnergyContent.LOCAL_CABLE.get());
                        output.accept(EnergyContent.REINFORCED_CABLE.get());
                        output.accept(EnergyContent.DYNAMO.get());
                        output.accept(EnergyContent.COAL_GENERATOR.get());
                        output.accept(EnergyContent.BATTERY_BANK.get());
                        output.accept(EnergyContent.CHARGING_DOCK.get());
                        output.accept(EnergyContent.WORK_LIGHT.get());
                        output.accept(EnergyContent.POWER_METER.get());
                        output.accept(EnergyContent.DISCONNECT_SWITCH.get());
                        output.accept(EnergyContent.FUSE_BOX.get());
                        output.accept(EnergyContent.BOILER.get());
                        output.accept(EnergyContent.STEAM_ENGINE.get());
                        output.accept(EnergyContent.PUMP.get());
                        output.accept(EnergyContent.STEAM_PIPE.get());
                        output.accept(EnergyContent.WATER_PIPE.get());

                        output.accept(ElectricMachines.PRESS.get());
                        output.accept(ElectricMachines.FURNACE.get());
                        output.accept(ElectricMachines.CRUSHER.get());
                        output.accept(ElectricMachines.WIRE_MILL.get());
                        output.accept(ElectricMachines.WORKBENCH.get());

                        output.accept(ElectricalEquipment.BATTERY_CELL.get());
                        output.accept(ElectricalEquipment.PORTABLE_BATTERY.get());
                        output.accept(ElectricalEquipment.FIELD_METER.get());
                        output.accept(ElectricalEquipment.ENGINEER_PICKAXE.get());
                        output.accept(ElectricalEquipment.ENGINEER_AXE.get());
                        output.accept(ElectricalEquipment.ENGINEER_SHOVEL.get());
                        output.accept(ElectricalEquipment.ENGINEER_HOE.get());
                        output.accept(ElectricalEquipment.ENGINEER_SWORD.get());
                        output.accept(ElectricalEquipment.ENGINEER_HELMET.get());
                        output.accept(ElectricalEquipment.ENGINEER_CHESTPLATE.get());
                        output.accept(ElectricalEquipment.ENGINEER_LEGGINGS.get());
                        output.accept(ElectricalEquipment.ENGINEER_BOOTS.get());
                    })
                    .build());

    private ExoraCreativeTab() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
