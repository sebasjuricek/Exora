package exora.materials;

import exora.core.Exora;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ElectricalMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<Item> COPPER_WIRE = ITEMS.registerSimpleItem("copper_wire");
    public static final DeferredItem<Item> CERAMIC_INSULATOR = ITEMS.registerSimpleItem("ceramic_insulator");
    public static final DeferredItem<Item> INSULATED_CABLE = ITEMS.registerSimpleItem("insulated_cable");

    private ElectricalMaterials() {}

    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
