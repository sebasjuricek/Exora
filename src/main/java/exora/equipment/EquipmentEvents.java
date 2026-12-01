package exora.equipment;

import exora.core.Exora;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Swaps the protection and attack profile of the Engineer's set with the charge on the piece, and
 * charges each equipped armour piece once for every qualifying hit.
 */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class EquipmentEvents {
    private static final ResourceLocation POWERED_ATTACK =
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "powered_attack");
    private static final ResourceLocation POWERED_TOUGHNESS =
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "powered_toughness");
    private static final ResourceLocation POWERED_KNOCKBACK =
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "powered_knockback");

    private EquipmentEvents() {}

    @SubscribeEvent
    public static void onAttributeQuery(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof Chargeable piece) || !ItemCharge.isPowered(stack)) return;
        if (stack.getItem() instanceof EngineerToolItem tool) {
            if (tool.kind() != EngineerToolItem.Kind.HOE && tool.kind() != EngineerToolItem.Kind.SHOVEL) {
                event.addModifier(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(POWERED_ATTACK, poweredAttackBonus(tool.kind()),
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
            }
            return;
        }
        if (stack.getItem() instanceof EngineerArmorItem armor) {
            EquipmentSlotGroup group = groupFor(armor.getType());
            event.addModifier(Attributes.ARMOR,
                    new AttributeModifier(POWERED_ATTACK, poweredArmorBonus(armor.getType()),
                            AttributeModifier.Operation.ADD_VALUE), group);
            event.addModifier(Attributes.ARMOR_TOUGHNESS,
                    new AttributeModifier(POWERED_TOUGHNESS, 3.0D, AttributeModifier.Operation.ADD_VALUE), group);
            event.addModifier(Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(POWERED_KNOCKBACK, 0.1D, AttributeModifier.Operation.ADD_VALUE), group);
        }
    }

    private static double poweredAttackBonus(EngineerToolItem.Kind kind) {
        return switch (kind) {
            case AXE -> 1.0D;
            case SWORD -> 3.0D;
            default -> 2.0D;
        };
    }

    private static double poweredArmorBonus(net.minecraft.world.item.ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 1.0D;
            case CHESTPLATE -> 2.0D;
            case LEGGINGS -> 1.0D;
            case BOOTS -> 1.0D;
            default -> 0.0D;
        };
    }

    private static EquipmentSlotGroup groupFor(net.minecraft.world.item.ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> EquipmentSlotGroup.HEAD;
            case CHESTPLATE -> EquipmentSlotGroup.CHEST;
            case LEGGINGS -> EquipmentSlotGroup.LEGS;
            case BOOTS -> EquipmentSlotGroup.FEET;
            default -> EquipmentSlotGroup.ANY;
        };
    }

    @SubscribeEvent
    public static void onLivingDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;
        if (event.getNewDamage() <= 0.0F) return;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack piece = player.getItemBySlot(slot);
            if (!(piece.getItem() instanceof EngineerArmorItem)) continue;
            if (ItemCharge.spend(piece, ItemCharge.cost(piece))) ItemCharge.addWear(piece, 1);
        }
    }

    /** Keeps the vanilla modifier list untouched for pieces that are not ours. */
    public static ItemAttributeModifiers base(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
        return modifiers == null ? ItemAttributeModifiers.EMPTY : modifiers;
    }
}
