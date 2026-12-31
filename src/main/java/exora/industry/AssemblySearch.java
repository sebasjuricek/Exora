package exora.industry;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Built once per open catalog from this client's translated names and resolved pack ingredients. */
public final class AssemblySearch {
    private record Entry(RecipeHolder<FoundryRecipe> order, String words) {}
    private final List<Entry> entries;

    public AssemblySearch(List<RecipeHolder<FoundryRecipe>> orders) {
        entries = orders.stream().map(order -> {
            var words = new StringBuilder(order.id().toString());
            append(words, order.value().result());
            for (var part : order.value().parts())
                for (var ingredient : part.ingredient().getItems()) append(words, ingredient);
            return new Entry(order, words.toString().toLowerCase(Locale.ROOT));
        }).toList();
    }

    private static void append(StringBuilder words, ItemStack stack) {
        words.append(' ').append(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                .append(' ').append(stack.getHoverName().getString());
    }

    public List<RecipeHolder<FoundryRecipe>> find(String query) {
        var tokens = query.strip().toLowerCase(Locale.ROOT).split("\\s+");
        return entries.stream().filter(entry -> {
            for (var token : tokens) if (!entry.words.contains(token)) return false;
            return true;
        }).map(Entry::order).toList();
    }
}
