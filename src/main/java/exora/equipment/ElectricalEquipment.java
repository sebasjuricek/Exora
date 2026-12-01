package exora.equipment;

import exora.core.Exora;
import exora.equipment.EngineerToolItem.Kind;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Engineer's portable set and its power parts. Every piece is manufactured empty, works at a
 * conventional netherite level while charged, falls back to iron when depleted, and is serviced at
 * the Electronics Workbench.
 */
public final class ElectricalEquipment {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);

    public static final int PIECE_CAPACITY = ItemCharge.BASE_CAPACITY;

    public static final DeferredItem<EnergyCarrierItem> BATTERY_CELL = ITEMS.registerItem("battery_cell",
            properties -> new EnergyCarrierItem(properties, 4000), new Item.Properties().stacksTo(16));
    public static final DeferredItem<EnergyCarrierItem> PORTABLE_BATTERY = ITEMS.registerItem("portable_battery",
            properties -> new EnergyCarrierItem(properties, 8000), new Item.Properties().stacksTo(1));
    public static final DeferredItem<FieldMeterItem> FIELD_METER = ITEMS.registerItem("field_meter",
            FieldMeterItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<EngineerToolItem> ENGINEER_PICKAXE = tool("engineer_pickaxe", Kind.PICKAXE,
            BlockTags.MINEABLE_WITH_PICKAXE, 1.0F, -2.8F);
    public static final DeferredItem<EngineerToolItem> ENGINEER_AXE = tool("engineer_axe", Kind.AXE,
            BlockTags.MINEABLE_WITH_AXE, 5.0F, -3.0F);
    public static final DeferredItem<EngineerToolItem> ENGINEER_SHOVEL = tool("engineer_shovel", Kind.SHOVEL,
            BlockTags.MINEABLE_WITH_SHOVEL, 1.5F, -3.0F);
    public static final DeferredItem<EngineerToolItem> ENGINEER_HOE = tool("engineer_hoe", Kind.HOE,
            BlockTags.MINEABLE_WITH_HOE, 0.0F, -3.0F);
    public static final DeferredItem<EngineerToolItem> ENGINEER_SWORD = tool("engineer_sword", Kind.SWORD,
            BlockTags.SWORD_EFFICIENT, 3.0F, -2.4F);

    public static final DeferredItem<EngineerArmorItem> ENGINEER_HELMET = armor("engineer_helmet",
            ArmorItem.Type.HELMET);
    public static final DeferredItem<EngineerArmorItem> ENGINEER_CHESTPLATE = armor("engineer_chestplate",
            ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<EngineerArmorItem> ENGINEER_LEGGINGS = armor("engineer_leggings",
            ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<EngineerArmorItem> ENGINEER_BOOTS = armor("engineer_boots",
            ArmorItem.Type.BOOTS);

    private ElectricalEquipment() {}

    private static DeferredItem<EngineerToolItem> tool(String name, Kind kind,
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> mineable, float damage, float speed) {
        return ITEMS.registerItem(name, properties -> new EngineerToolItem(kind, Tiers.NETHERITE, mineable,
                        properties.component(DataComponents.ATTRIBUTE_MODIFIERS,
                                DiggerItem.createAttributes(Tiers.IRON, damage, speed)), PIECE_CAPACITY),
                new Item.Properties().stacksTo(1));
    }

    private static DeferredItem<EngineerArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.registerItem(name, properties -> new EngineerArmorItem(ArmorMaterials.IRON, type, properties,
                PIECE_CAPACITY), new Item.Properties().stacksTo(1));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ElectricalEquipment::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ENGINEER_PICKAXE);
            event.accept(ENGINEER_AXE);
            event.accept(ENGINEER_SHOVEL);
            event.accept(ENGINEER_HOE);
            event.accept(ENGINEER_SWORD);
            event.accept(FIELD_METER);
            event.accept(PORTABLE_BATTERY);
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ENGINEER_HELMET);
            event.accept(ENGINEER_CHESTPLATE);
            event.accept(ENGINEER_LEGGINGS);
            event.accept(ENGINEER_BOOTS);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(BATTERY_CELL);
        }
    }
}
