package exora.core;

import exora.energy.ElectricalBlocks;
import exora.equipment.WorkshopEquipment;
import exora.industry.WorkshopMachines;
import exora.industry.ElectricalMachines;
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
                    })
                    .build());

    private ExoraCreativeTab() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
