package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** A bench assembly consuming exactly one item for every ingredient. */
public record AssemblingRecipe(List<Ingredient> ingredients, ItemStack result, int energy)
        implements Recipe<SingleRecipeInput> {
    @Override public boolean matches(SingleRecipeInput input, Level level) {
        return ingredients.size() == 1 && ingredients.getFirst().test(input.item());
    }
    @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.copyOf(ingredients); }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return ElectricalMachines.ASSEMBLING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ElectricalMachines.ASSEMBLING.get(); }

    public static final class Serializer implements RecipeSerializer<AssemblingRecipe> {
        private static final MapCodec<AssemblingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(AssemblingRecipe::ingredients),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AssemblingRecipe::result),
                Codec.intRange(1, ProcessingEntity.MAX_ENERGY).fieldOf("energy").forGetter(AssemblingRecipe::energy)
        ).apply(instance, AssemblingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, AssemblingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), AssemblingRecipe::ingredients,
                ItemStack.STREAM_CODEC, AssemblingRecipe::result,
                ByteBufCodecs.VAR_INT, AssemblingRecipe::energy, AssemblingRecipe::new);
        @Override public MapCodec<AssemblingRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, AssemblingRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
