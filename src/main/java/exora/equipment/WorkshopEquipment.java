package exora.equipment;

import exora.core.Exora;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopEquipment {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<WorkshopHammerItem> WORKSHOP_HAMMER = ITEMS.registerItem(
            "workshop_hammer", WorkshopHammerItem::new, new Item.Properties().durability(64).setNoRepair());

    private WorkshopEquipment() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(WorkshopEquipment::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WORKSHOP_HAMMER);
        }
    }
}
