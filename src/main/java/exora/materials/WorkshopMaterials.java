package exora.materials;

import exora.core.Exora;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<Item> COPPER_METAL_BLANK = ITEMS.registerSimpleItem("copper_metal_blank");
    public static final DeferredItem<Item> IRON_METAL_BLANK = ITEMS.registerSimpleItem("iron_metal_blank");
    public static final DeferredItem<Item> COPPER_PRESSED_PLATE = ITEMS.registerSimpleItem("copper_pressed_plate");
    public static final DeferredItem<Item> IRON_PRESSED_PLATE = ITEMS.registerSimpleItem("iron_pressed_plate");

    private WorkshopMaterials() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(WorkshopMaterials::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(COPPER_METAL_BLANK);
            event.accept(IRON_METAL_BLANK);
            event.accept(COPPER_PRESSED_PLATE);
            event.accept(IRON_PRESSED_PLATE);
        }
    }
}
