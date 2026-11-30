package exora.equipment;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class WorkshopHammerItem extends Item {
    public WorkshopHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return !stack.isDamageableItem() || stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (!hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        ItemStack hammer = stack.copyWithCount(1);
        if (hammer.isDamageableItem()) {
            hammer.setDamageValue(hammer.getDamageValue() + 1);
        }
        return hammer;
    }
}
