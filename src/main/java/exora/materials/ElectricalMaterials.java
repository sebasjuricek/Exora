package exora.materials;

import exora.core.Exora;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Electrical components. Every entry is a physical part with a first consumer, so a player who can
 * build one device can always find a use for a stack of its parts.
 */
public final class ElectricalMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);

    public static final DeferredItem<Item> COPPER_WIRE = ITEMS.registerSimpleItem("copper_wire");
    public static final DeferredItem<Item> INSULATED_CABLE = ITEMS.registerSimpleItem("insulated_cable");
    public static final DeferredItem<Item> CERAMIC_INSULATOR = ITEMS.registerSimpleItem("ceramic_insulator");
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
    public static final DeferredItem<Item> CRUSHED_COPPER = ITEMS.registerSimpleItem("crushed_copper");
    public static final DeferredItem<Item> CRUSHED_IRON = ITEMS.registerSimpleItem("crushed_iron");
    public static final DeferredItem<Item> TAILINGS = ITEMS.registerSimpleItem("tailings");
    public static final DeferredItem<Item> ENGINEER_TOOL_HEAD = ITEMS.registerSimpleItem("engineer_tool_head");
    public static final DeferredItem<Item> ENGINEER_ARMOR_PANEL = ITEMS.registerSimpleItem("engineer_armor_panel");
    public static final DeferredItem<Item> ENGINEER_DRIVE = ITEMS.registerSimpleItem("engineer_drive");

    public static final TagKey<Item> COPPER_WIRES =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "copper_wires"));
    public static final TagKey<Item> CRUSHED_MATERIALS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "crushed_materials"));
    public static final TagKey<Item> CHARGEABLE =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "chargeable"));

    private ElectricalMaterials() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ElectricalMaterials::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.INGREDIENTS) return;
        event.accept(COPPER_WIRE);
        event.accept(INSULATED_CABLE);
        event.accept(CERAMIC_INSULATOR);
        event.accept(FORMED_CASE);
        event.accept(CONTACT_STRIP);
        event.accept(ELECTRICAL_CONTACT);
        event.accept(WOUND_COIL);
        event.accept(CAPACITOR);
        event.accept(BASIC_CIRCUIT);
        event.accept(CONTROL_RELAY);
        event.accept(ELECTRIC_MOTOR);
        event.accept(FUSE_CARTRIDGE);
        event.accept(CRUSHED_COPPER);
        event.accept(CRUSHED_IRON);
        event.accept(TAILINGS);
        event.accept(ASH);
        event.accept(ENGINEER_TOOL_HEAD);
        event.accept(ENGINEER_ARMOR_PANEL);
        event.accept(ENGINEER_DRIVE);
    }
}
