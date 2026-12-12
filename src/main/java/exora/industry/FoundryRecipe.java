package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.industry.ProductionRecipe.Part;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record FoundryRecipe(FoundryKind kind, List<Part> parts, ItemStack result, int energy, ItemStack secondary)
        implements Recipe<RecipeInput> {
    public static List<RecipeHolder<FoundryRecipe>> choices(RecipeManager recipes, FoundryKind kind) {
        return recipes.getAllRecipesFor(kind.type()).stream().sorted(Comparator.comparing(RecipeHolder::id)).toList();
    }

    /** Minecraft replaces the immutable recipe map on reload. Keep this view local to one station or screen. */
    public static final class Selection {
        private java.util.Collection<RecipeHolder<?>> source;
        private List<RecipeHolder<FoundryRecipe>> ordered;
        private final FoundryKind kind;

        public Selection(FoundryKind kind) { this.kind = kind; }

        public List<RecipeHolder<FoundryRecipe>> choicesFor(RecipeManager manager) {
            var current = manager.getRecipes();
            if (current != source) {
                source = current;
                ordered = choices(manager, kind);
            }
            return ordered;
        }
    }

    @Override public boolean matches(RecipeInput input, Level level) {
        if (input.size() < parts.size()) return false;
        for (int i = 0; i < parts.size(); i++) if (!parts.get(i).matches(input.getItem(i))) return false;
        return true;
    }

    @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider lookup) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() {
        var ingredients = NonNullList.<Ingredient>create();
        for (var part : parts) ingredients.add(part.ingredient());
        return ingredients;
    }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return FoundryMachines.SERIALIZERS.get(kind).get(); }
    @Override public RecipeType<?> getType() { return kind.type(); }

    static final class Serializer implements RecipeSerializer<FoundryRecipe> {
        private final MapCodec<FoundryRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, FoundryRecipe> stream;

        Serializer(FoundryKind kind) {
            int max = kind.layout.inputs();
            boolean furnace = kind == FoundryKind.FURNACE;
            codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Part.CODEC.listOf(furnace ? 3 : 1, max).fieldOf("parts").forGetter(FoundryRecipe::parts),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(FoundryRecipe::result),
                    Codec.intRange(1, ProductionRecipe.MAX_ENERGY).fieldOf("energy").forGetter(FoundryRecipe::energy),
                    (furnace ? ItemStack.STRICT_CODEC.fieldOf("secondary") : MapCodec.unit(ItemStack.EMPTY))
                            .forGetter(FoundryRecipe::secondary)
            ).apply(instance, (parts, result, cost, secondary) -> new FoundryRecipe(kind, parts, result, cost, secondary)));
            stream = StreamCodec.composite(Part.STREAM.apply(ByteBufCodecs.list(max)), FoundryRecipe::parts,
                    ItemStack.STREAM_CODEC, FoundryRecipe::result, ByteBufCodecs.VAR_INT, FoundryRecipe::energy,
                    ItemStack.OPTIONAL_STREAM_CODEC, FoundryRecipe::secondary,
                    (parts, result, cost, secondary) -> new FoundryRecipe(kind, parts, result, cost, secondary));
        }

        @Override public MapCodec<FoundryRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, FoundryRecipe> streamCodec() { return stream; }
    }
}
