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

    public static final DeferredItem<Item> FORMED_CASE = ITEMS.registerSimpleItem("formed_case");
    public static final DeferredItem<Item> CONTACT_STRIP = ITEMS.registerSimpleItem("contact_strip");
    public static final DeferredItem<Item> ELECTRICAL_CONTACT = ITEMS.registerSimpleItem("electrical_contact");
    public static final DeferredItem<Item> WOUND_COIL = ITEMS.registerSimpleItem("wound_coil");
    public static final DeferredItem<Item> CAPACITOR = ITEMS.registerSimpleItem("capacitor");
    public static final DeferredItem<Item> BASIC_CIRCUIT = ITEMS.registerSimpleItem("basic_circuit");
    public static final DeferredItem<Item> CONTROL_RELAY = ITEMS.registerSimpleItem("control_relay");
    public static final DeferredItem<Item> ELECTRIC_MOTOR = ITEMS.registerSimpleItem("electric_motor");
    public static final DeferredItem<Item> FUSE_CARTRIDGE = ITEMS.registerSimpleItem("fuse_cartridge");
    public static final DeferredItem<Item> ASH = ITEMS.registerSimpleItem("ash");
    private ElectricalMaterials() {}

    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
