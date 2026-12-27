package exora.equipment;

import exora.core.Exora;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import exora.energy.ElectricalSound;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class EngineerEquipment {
    public static final int CAPACITY = 4000;
    public static final int COST = 20;
    public static final int MAX_WEAR = 2000;
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<Item> HEAD = ITEMS.registerSimpleItem("engineer_tool_head");
    public static final DeferredItem<Item> PANEL = ITEMS.registerSimpleItem("engineer_armor_panel");
    public static final DeferredItem<Item> DRIVE = ITEMS.registerSimpleItem("engineer_drive");

    public static final List<DeferredItem<? extends Item>> PIECES = List.of(
            tool("pickaxe", Items.IRON_PICKAXE, Items.NETHERITE_PICKAXE),
            tool("axe", Items.IRON_AXE, Items.NETHERITE_AXE),
            tool("shovel", Items.IRON_SHOVEL, Items.NETHERITE_SHOVEL),
            tool("hoe", Items.IRON_HOE, Items.NETHERITE_HOE),
            tool("sword", Items.IRON_SWORD, Items.NETHERITE_SWORD),
            armor(ArmorItem.Type.HELMET, Items.IRON_HELMET),
            armor(ArmorItem.Type.CHESTPLATE, Items.IRON_CHESTPLATE),
            armor(ArmorItem.Type.LEGGINGS, Items.IRON_LEGGINGS),
            armor(ArmorItem.Type.BOOTS, Items.IRON_BOOTS));

    private EngineerEquipment() {}

    private static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).component(ElectricalEquipment.CHARGE.get(), 0)
                .component(ElectricalEquipment.WEAR.get(), 0);
    }

    private static DeferredItem<EngineerTool> tool(String name, Item iron, Item netherite) {
        return ITEMS.register("engineer_" + name, () -> new EngineerTool(properties(), iron, netherite));
    }

    private static DeferredItem<EngineerArmor> armor(ArmorItem.Type type, Item iron) {
        return ITEMS.register("engineer_" + type.getName(), () -> new EngineerArmor(properties(), type, (ArmorItem) iron));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ignored) -> new ItemCharge(stack, () -> capacity(stack), 0),
                PIECES.stream().map(DeferredItem::get).toArray(Item[]::new)));
    }

    public static boolean isPiece(ItemStack stack) {
        return stack.getItem() instanceof EngineerTool || stack.getItem() instanceof EngineerArmor;
    }

    public static int wear(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(ElectricalEquipment.WEAR.get(), 0), 0, MAX_WEAR);
    }

    public static int capacity(ItemStack stack) { return CAPACITY - wear(stack) / 100 * 100; }
    public static int charge(ItemStack stack) { return Math.clamp(stack.getOrDefault(ElectricalEquipment.CHARGE.get(), 0), 0, capacity(stack)); }
    public static boolean powered(ItemStack stack) { return charge(stack) >= COST; }

    public static int gaugeStep(ItemStack stack) {
        int stored = charge(stack);
        if (stored < COST) return 0;
        int maximum = capacity(stack);
        if (stored * 100 >= maximum * 95) return 3;
        return stored * 2 >= maximum ? 2 : 1;
    }

    public static boolean serviceable(ItemStack stack) {
        return stack.getCount() == 1 && isPiece(stack) && wear(stack) > 0;
    }

    public static void spend(ItemStack stack, LivingEntity operator) {
        if (!debit(stack, operator)) return;
        cue(operator, !powered(stack), stack.getItem() instanceof EngineerArmor,
                stack.getItem() instanceof EngineerTool tool ? tool.pitch() : 1);
    }

    /** A suit can draw four independent charges but should make only one sound. */
    public static void protect(LivingEntity wearer) {
        boolean assisted = false, depleted = false;
        for (var stack : wearer.getArmorSlots()) {
            if (stack.getItem() instanceof EngineerArmor && debit(stack, wearer)) {
                assisted = true;
                depleted |= !powered(stack);
            }
        }
        if (assisted) cue(wearer, depleted, true, 1);
    }

    private static void cue(LivingEntity user, boolean depleted, boolean armor, float pitch) {
        if (depleted && user instanceof ServerPlayer player)
            player.displayClientMessage(Component.translatable(armor ? "equipment.exora.armor_cutout"
                    : "equipment.exora.tool_cutout").withStyle(ChatFormatting.YELLOW), true);
        var sound = depleted ? ElectricalSound.CUTOUT : armor ? ElectricalSound.BRACE : ElectricalSound.ASSIST;
        user.level().playSound(null, user.blockPosition(), sound.get(), user.getSoundSource(), depleted ? .44f : .24f, pitch);
    }

    private static boolean debit(ItemStack stack, LivingEntity operator) {
        if (!(operator.level() instanceof ServerLevel level) || operator.hasInfiniteMaterials()
                || stack.getCount() != 1 || !isPiece(stack) || !powered(stack)) return false;
        int remaining = charge(stack) - COST;
        int oldCapacity = capacity(stack);
        int wear = wear(stack);
        if (wear < MAX_WEAR && EnchantmentHelper.processDurabilityChange(level, stack, 1) > 0)
            stack.set(ElectricalEquipment.WEAR.get(), wear + 1);
        int capacity = capacity(stack);
        stack.set(ElectricalEquipment.CHARGE.get(), Math.min(remaining, capacity));
        if (operator instanceof ServerPlayer player && capacity < oldCapacity) {
            player.displayClientMessage(Component.translatable("equipment.exora.capacity_loss", capacity,
                    Math.max(0, remaining - capacity)), true);
        }
        return true;
    }

    public static ItemStack serviced(ItemStack original) {
        if (!serviceable(original)) return ItemStack.EMPTY;
        ItemStack result = original.copyWithCount(1);
        result.set(ElectricalEquipment.CHARGE.get(), charge(original));
        result.set(ElectricalEquipment.WEAR.get(), 0);
        return result;
    }

    /** Spend only whole XP left by ordinary Mending, including the last odd unit of wear. */
    public static int mend(ServerPlayer player, int xp) {
        while (xp > 0) {
            var choice = EnchantmentHelper.getRandomItemWith(EnchantmentEffectComponents.REPAIR_WITH_XP, player,
                    stack -> isPiece(stack) && wear(stack) > 0);
            if (choice.isEmpty()) break;
            ItemStack stack = choice.get().itemStack();
            int before = wear(stack);
            int used = Math.min(xp, (before + 1) / 2);
            stack.set(ElectricalEquipment.CHARGE.get(), charge(stack));
            int after = Math.max(0, before - 2 * used);
            stack.set(ElectricalEquipment.WEAR.get(), after);
            xp -= used;
        }
        return xp;
    }

    static void tooltip(ItemStack stack, List<Component> lines) {
        int stored = charge(stack), wear = wear(stack);
        var tool = stack.getItem() instanceof EngineerTool;
        lines.add(Component.translatable("equipment.exora.reserve", stored, capacity(stack), CAPACITY)
                .withStyle(ChatFormatting.GOLD));
        lines.add(stored >= COST
                ? Component.translatable(tool ? "equipment.exora.actions" : "equipment.exora.hits", stored / COST)
                        .withStyle(ChatFormatting.GREEN)
                : Component.translatable("equipment.exora.manual", COST - stored).withStyle(ChatFormatting.YELLOW));
        if (stored >= COST)
            lines.add(Component.translatable("equipment.exora.assisted").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("equipment.exora.wear", wear, MAX_WEAR).withStyle(ChatFormatting.GRAY));
        if (wear > 0) {
            var service = wear < 100 ? Component.translatable("equipment.exora.residual", 100 - wear)
                    : Component.translatable("equipment.exora.restore", CAPACITY - capacity(stack));
            lines.add(service.withStyle(ChatFormatting.AQUA));
        }
        if (stack.isEnchanted())
            lines.add(Component.translatable("equipment.exora.enchantments").withStyle(ChatFormatting.DARK_AQUA));
    }
}
