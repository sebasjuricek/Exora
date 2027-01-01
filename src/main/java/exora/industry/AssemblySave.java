package exora.industry;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Validate the entire local owner before publishing any of it to a live handler. */
final class AssemblySave {
    static final int VERSION = 1;

    static AssemblyLots read(CompoundTag tag, HolderLookup.Provider registry, FoundryOrder job) {
        if (tag.contains("BenchSchema") && (!tag.contains("BenchSchema", Tag.TAG_INT)
                || tag.getInt("BenchSchema") != VERSION || !tag.hasUUID("BenchId"))) return null;
        if (tag.contains("Selection") && ResourceLocation.tryParse(tag.getString("Selection")) == null) return null;
        if (!tag.contains("Energy", Tag.TAG_INT) || tag.getInt("Energy") < 0
                || tag.getInt("Energy") > FoundryKind.BENCH.rate()
                || !tag.contains("Batches", Tag.TAG_INT) || tag.getInt("Batches") < 0) return null;
        var inventory = tag.getCompound("Inventory");
        int size = FoundryKind.BENCH.layout.slots();
        if (inventory.getInt("Size") != size || !(inventory.get("Items") instanceof ListTag items)
                || !items.isEmpty() && items.getElementType() != Tag.TAG_COMPOUND) return null;
        int available = 0;
        boolean[] seen = new boolean[size];
        for (int i = 0; i < items.size(); i++) {
            var item = items.getCompound(i);
            int slot = item.getInt("Slot");
            if (!item.contains("Slot", Tag.TAG_INT) || slot < 0 || slot >= size || seen[slot]) return null;
            var stack = ItemStack.parseOptional(registry, item);
            if (!valid(stack)) return null;
            if (slot == FoundryKind.BENCH.layout.inputs()) available = stack.getCount();
            seen[slot] = true;
        }
        if (!tag.contains("Job")) return AssemblyLots.load(tag, null, available);
        var active = tag.getCompound("Job");
        return job != null && active.contains("Version", Tag.TAG_INT) && active.contains("Cost", Tag.TAG_INT)
                && active.contains("Spent", Tag.TAG_INT) && active.getInt("Spent") >= 0
                && active.getInt("Spent") <= job.energy() && !active.contains("Slag")
                && (!tag.contains("Selection") || tag.getString("Selection").equals(job.recipe().toString()))
                && valid(job.output()) && job.inputs().stream().allMatch(AssemblySave::valid)
                ? AssemblyLots.load(tag, job, available) : null;
    }

    private static boolean valid(ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() <= stack.getMaxStackSize();
    }
}
