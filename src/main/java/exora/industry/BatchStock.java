package exora.industry;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Checks only local machine slots. Never treat a simulated external transfer as a reservation. */
final class BatchStock {
    private BatchStock() {}

    static boolean fits(ItemStackHandler slots, int slot, ItemStack result) {
        ItemStack existing = slots.getStackInSlot(slot);
        return !result.isEmpty() && (existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, result))
                && result.getCount() <= Math.min(slots.getSlotLimit(slot), result.getMaxStackSize()) - existing.getCount();
    }

    static void merge(ItemStackHandler slots, int slot, ItemStack result) {
        slots.setStackInSlot(slot, result.copyWithCount(slots.getStackInSlot(slot).getCount() + result.getCount()));
    }

    /** Recheck all counted inputs after calls to other mods, before removing any of them. */
    static boolean reserve(ItemStackHandler slots, List<ItemStack> inputs) {
        for (int i = 0; i < inputs.size(); i++) {
            var queued = slots.getStackInSlot(i);
            var part = inputs.get(i);
            if (!ItemStack.isSameItemSameComponents(queued, part) || queued.getCount() < part.getCount()) return false;
        }
        for (int i = 0; i < inputs.size(); i++) slots.extractItem(i, inputs.get(i).getCount(), false);
        return true;
    }
}
