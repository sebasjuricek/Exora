package exora.equipment;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A sealed cell or a portable pack. Both are manufactured empty, keep their charge on the item, and
 * move charge only through a Charging Dock or a Battery Bank.
 */
public class EnergyCarrierItem extends Item implements Chargeable {
    private final int capacity;

    public EnergyCarrierItem(Properties properties, int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    @Override
    public int capacity() {
        return capacity;
    }

    @Override
    public boolean wears() {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ItemCharge.energy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int capacity = ItemCharge.capacity(stack);
        return capacity <= 0 ? 0 : Math.round(13.0F * ItemCharge.energy(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xffd8a84a;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.exora.charge",
                ItemCharge.energy(stack), ItemCharge.capacity(stack)).withStyle(ChatFormatting.GRAY));
    }
}
