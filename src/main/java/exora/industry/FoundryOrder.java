package exora.industry;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** A controller owns one immutable recipe snapshot. Spent heat fuel never returns as an input. */
record FoundryOrder(ResourceLocation recipe, List<ItemStack> inputs, ItemStack output, ItemStack slag, int energy) {
    CompoundTag save(HolderLookup.Provider registries, int spent) {
        var tag = new CompoundTag();
        tag.putInt("Version", 1);
        tag.putString("Recipe", recipe.toString());
        var stock = new ListTag();
        for (var input : inputs) stock.add(input.save(registries));
        tag.put("Inputs", stock);
        tag.put("Output", output.save(registries));
        if (!slag.isEmpty()) tag.put("Slag", slag.save(registries));
        tag.putInt("Cost", energy);
        tag.putInt("Spent", spent);
        return tag;
    }

    static FoundryOrder load(CompoundTag tag, HolderLookup.Provider registries, FoundryKind kind) {
        if (tag.getInt("Version") != 1) return null;
        var id = ResourceLocation.tryParse(tag.getString("Recipe"));
        var inputs = tag.getList("Inputs", Tag.TAG_COMPOUND).stream()
                .map(entry -> ItemStack.parseOptional(registries, (CompoundTag) entry)).toList();
        var result = ItemStack.parseOptional(registries, tag.getCompound("Output"));
        var slag = ItemStack.parseOptional(registries, tag.getCompound("Slag"));
        int cost = tag.getInt("Cost");
        if (id == null || inputs.isEmpty() || inputs.size() > kind.layout.inputs()
                || inputs.stream().anyMatch(ItemStack::isEmpty) || result.isEmpty()
                || (kind == FoundryKind.FURNACE ? inputs.size() != 2 : !slag.isEmpty())
                || cost < 1 || cost > ProductionRecipe.MAX_ENERGY) return null;
        return new FoundryOrder(id, inputs, result, slag, cost);
    }
}
