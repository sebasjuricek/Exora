package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

/** Converts one plate into several wires for a fixed electrical cost. */
public record WireMillRecipe(Ingredient ingredient, ItemStack result, int energy) implements Recipe<SingleRecipeInput> {
    @Override public boolean matches(SingleRecipeInput input, Level level) { return ingredient.test(input.item()); }
    @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(ingredient);
        return list;
    }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return ElectricalMachines.MILL_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ElectricalMachines.WIRE_MILLING.get(); }

    public static final class Serializer implements RecipeSerializer<WireMillRecipe> {
        private static final MapCodec<WireMillRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(WireMillRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(WireMillRecipe::result),
                Codec.intRange(1, ProcessingEntity.MAX_ENERGY).fieldOf("energy").forGetter(WireMillRecipe::energy)
        ).apply(instance, WireMillRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, WireMillRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, WireMillRecipe::ingredient,
                ItemStack.STREAM_CODEC, WireMillRecipe::result,
                ByteBufCodecs.VAR_INT, WireMillRecipe::energy, WireMillRecipe::new);
        @Override public MapCodec<WireMillRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, WireMillRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
