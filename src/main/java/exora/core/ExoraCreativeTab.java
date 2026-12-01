package exora.core;

import exora.equipment.WorkshopEquipment;
import exora.energy.WorkshopGrid;
import exora.industry.ElectricalMachines;
import exora.industry.WorkshopMachines;
import exora.materials.WorkshopMaterials;
import exora.science.WorkshopResearch;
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
                        output.accept(WorkshopResearch.BENCH.get());
                        output.accept(WorkshopMachines.HAND_CRANK.get());
                        output.accept(WorkshopMachines.MECHANICAL_PRESS.get());
                        output.accept(WorkshopMaterials.COPPER_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.IRON_PRESSED_PLATE.get());
                        output.accept(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
                        output.accept(ElectricalMachines.COPPER_WIRE.get());
                        output.accept(ElectricalMachines.INSULATED_CABLE.get());
                        output.accept(ElectricalMachines.FIRED_CERAMIC_TILE.get());
                        output.accept(WorkshopGrid.DYNAMO.get());
                        output.accept(WorkshopGrid.CABLE.get());
                        output.accept(WorkshopGrid.METER.get());
                        output.accept(ElectricalMachines.CIRCUIT_BENCH.get());
                        output.accept(ElectricalMachines.BASIC_CIRCUIT.get());
                    })
                    .build());

    private ExoraCreativeTab() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
