package exora.materials;

import exora.core.Exora;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FoundryMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");
    public static final DeferredItem<Item> FURNACE_SLAG = ITEMS.registerSimpleItem("furnace_slag");
    public static final DeferredItem<Item> STEEL_ROD = ITEMS.registerSimpleItem("steel_rod");
    public static final DeferredItem<Item> DRIVEN_AXLE = ITEMS.registerSimpleItem("driven_axle");
    public static final DeferredItem<Item> STEEL_FRAME = ITEMS.registerSimpleItem("steel_frame");
    public static final DeferredItem<Item> LINEAR_ACTUATOR = ITEMS.registerSimpleItem("linear_actuator");
    public static final DeferredItem<Item> CONTROL_ASSEMBLY = ITEMS.registerSimpleItem("control_assembly");
    public static final DeferredItem<Item> DRIVETRAIN_ASSEMBLY = ITEMS.registerSimpleItem("drivetrain_assembly");

    private FoundryMaterials() {}

    public static void register(IEventBus bus) { ITEMS.register(bus); }
    public static void display(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(entry -> output.accept(entry.get()));
    }
}
