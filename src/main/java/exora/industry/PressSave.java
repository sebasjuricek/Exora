package exora.industry;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Both trays and the in-flight blank belong to one record. Never load only part of it. */
final class PressSave {
    static boolean supported(CompoundTag tag, HolderLookup.Provider registry) {
        if (tag.contains("PressSchema") && (!tag.contains("PressSchema", Tag.TAG_INT) || tag.getInt("PressSchema") != 1))
            return false;
        if (!(tag.get("Items") instanceof ListTag items) || items.size() > 2
                || !items.isEmpty() && items.getElementType() != Tag.TAG_COMPOUND) return false;
        int seen = 0;
        for (int i = 0; i < items.size(); i++) {
            var entry = items.getCompound(i);
            int slot = entry.getByte("Slot");
            if (!entry.contains("Slot", Tag.TAG_BYTE) || slot < 0 || slot > 1 || (seen & 1 << slot) != 0
                    || !valid(ItemStack.parseOptional(registry, entry))) return false;
            seen |= 1 << slot;
        }
        if (!tag.contains("Job")) return true;
        var job = tag.getCompound("Job");
        var blank = ItemStack.parseOptional(registry, job.getCompound("Blank"));
        return job.hasUUID("Operator") && ResourceLocation.tryParse(job.getString("Recipe")) != null
                && job.contains("Required", Tag.TAG_INT) && job.getInt("Required") > 0
                && job.contains("Progress", Tag.TAG_INT) && job.getInt("Progress") >= 0
                && job.getInt("Progress") <= job.getInt("Required") && valid(blank) && blank.getCount() == 1
                && valid(ItemStack.parseOptional(registry, job.getCompound("Result")));
    }

    private static boolean valid(ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() <= stack.getMaxStackSize();
    }
}
