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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;

/** A press job. The optional addition is an assembly fitting, such as an iron nugget. */
public record ElectricPressRecipe(Ingredient ingredient, Ingredient addition, ItemStack result, int energy)
        implements Recipe<ElectricPressRecipe.Input> {
    static final int MAX_ENERGY = 32767; // Vanilla menu properties are synchronized as shorts.

    public record Input(ItemStack stock, ItemStack fitting) implements RecipeInput {
        @Override
        public ItemStack getItem(int slot) {
            return switch (slot) {
                case 0 -> stock;
                case 1 -> fitting;
                default -> throw new IndexOutOfBoundsException(slot);
            };
        }
        @Override public int size() { return 2; }
    }

    @Override
    public boolean matches(Input input, Level level) {
        return ingredient.test(input.stock()) && (addition.isEmpty() ? input.fitting().isEmpty() : addition.test(input.fitting()));
    }

    @Override public ItemStack assemble(Input input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(ingredient);
        if (!addition.isEmpty()) ingredients.add(addition);
        return ingredients;
    }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return ElectricalMachines.PRESS_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ElectricalMachines.PRESSING.get(); }

    public static final class Serializer implements RecipeSerializer<ElectricPressRecipe> {
        private static final MapCodec<ElectricPressRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ElectricPressRecipe::ingredient),
                Ingredient.CODEC.optionalFieldOf("addition", Ingredient.EMPTY).forGetter(ElectricPressRecipe::addition),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ElectricPressRecipe::result),
                Codec.intRange(1, MAX_ENERGY).fieldOf("energy").forGetter(ElectricPressRecipe::energy)
        ).apply(instance, ElectricPressRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, ElectricPressRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ElectricPressRecipe::ingredient,
                Ingredient.CONTENTS_STREAM_CODEC, ElectricPressRecipe::addition,
                ItemStack.STREAM_CODEC, ElectricPressRecipe::result,
                ByteBufCodecs.VAR_INT, ElectricPressRecipe::energy, ElectricPressRecipe::new);
        @Override public MapCodec<ElectricPressRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ElectricPressRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
