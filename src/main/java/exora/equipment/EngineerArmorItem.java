package exora.equipment;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A conventional armour piece with its own charge. Charged pieces supply the netherite protection
 * profile; depleted pieces fall back to iron. Each hit costs charge and wear at most once per piece.
 */
public class EngineerArmorItem extends ArmorItem implements Chargeable {
    private final int capacity;

    public EngineerArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties, int capacity) {
        super(material, type, properties);
        this.capacity = capacity;
    }

    @Override
    public int capacity() {
        return capacity;
    }

    @Override
    public int actionCost() {
        return 20;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int energy = ItemCharge.energy(stack);
        int capacity = ItemCharge.capacity(stack);
        tooltip.add(Component.translatable("tooltip.exora.charge", energy, capacity)
                .withStyle(energy >= actionCost() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.exora.wear", ItemCharge.wear(stack))
                .withStyle(ItemCharge.needsService(stack) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        if (energy < actionCost()) {
            tooltip.add(Component.translatable("tooltip.exora.depleted_armor").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
