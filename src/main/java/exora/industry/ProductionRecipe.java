package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

public record ProductionRecipe(ProductionBlock.Kind kind, List<Part> parts, ItemStack result, int energy)
        implements Recipe<RecipeInput> {
    public static final int MAX_ENERGY = 32767;

    public record Part(Ingredient ingredient, int count) {
        private static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Part::ingredient),
                Codec.intRange(1, 64).fieldOf("count").forGetter(Part::count)
        ).apply(instance, Part::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Part> STREAM = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Part::ingredient, ByteBufCodecs.VAR_INT, Part::count, Part::new);
        public boolean matches(ItemStack stack) { return stack.getCount() >= count && ingredient.test(stack); }
        public List<ItemStack> examples() {
            return java.util.Arrays.stream(ingredient.getItems()).map(stack -> stack.copyWithCount(count)).toList();
        }
    }

    public static List<RecipeHolder<ProductionRecipe>> workbenchRecipes(RecipeManager manager) {
        return manager.getAllRecipesFor(ProductionMachines.ASSEMBLY.get()).stream()
                .sorted(Comparator.comparing(RecipeHolder::id)).toList();
    }

    @Override public boolean matches(RecipeInput input, Level level) {
        if (parts.size() > input.size()) return false;
        for (int i = 0; i < parts.size(); i++) if (!parts.get(i).matches(input.getItem(i))) return false;
        return true;
    }

    @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() {
        var ingredients = NonNullList.<Ingredient>create();
        for (Part part : parts) ingredients.add(part.ingredient());
        return ingredients;
    }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() {
        return kind == ProductionBlock.Kind.MILL ? ProductionMachines.DRAWING_SERIALIZER.get() : ProductionMachines.ASSEMBLY_SERIALIZER.get();
    }
    @Override public RecipeType<?> getType() {
        return kind == ProductionBlock.Kind.MILL ? ProductionMachines.DRAWING.get() : ProductionMachines.ASSEMBLY.get();
    }

    public static final class Serializer implements RecipeSerializer<ProductionRecipe> {
        private final MapCodec<ProductionRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, ProductionRecipe> stream;

        public Serializer(ProductionBlock.Kind kind) {
            int maxParts = kind.layout().slots() - 1;
            codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Part.CODEC.listOf(1, maxParts).fieldOf("parts").forGetter(ProductionRecipe::parts),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ProductionRecipe::result),
                    Codec.intRange(1, MAX_ENERGY).fieldOf("energy").forGetter(ProductionRecipe::energy)
            ).apply(instance, (parts, result, energy) -> new ProductionRecipe(kind, parts, result, energy)));
            stream = StreamCodec.composite(
                    Part.STREAM.apply(ByteBufCodecs.list(maxParts)), ProductionRecipe::parts,
                    ItemStack.STREAM_CODEC, ProductionRecipe::result, ByteBufCodecs.VAR_INT, ProductionRecipe::energy,
                    (parts, result, energy) -> new ProductionRecipe(kind, parts, result, energy));
        }

        @Override public MapCodec<ProductionRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ProductionRecipe> streamCodec() { return stream; }
    }
}
