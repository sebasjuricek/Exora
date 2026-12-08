package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record ElectricPressRecipe(Ingredient ingredient, Ingredient fitting, ItemStack result, int energy, int inputCount)
        implements Recipe<ElectricPressRecipe.Input> {
    static final int MAX_ENERGY = 32767; // Vanilla menu properties are synchronized as shorts.

    public record Input(ItemStack blank, ItemStack fitting) implements RecipeInput {
        @Override public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> blank;
                case 1 -> fitting;
                default -> throw new IndexOutOfBoundsException(index);
            };
        }
        @Override public int size() { return 2; }
    }

    @Override public boolean matches(Input input, Level level) {
        return input.blank.getCount() >= inputCount && ingredient.test(input.blank) && (fitting.isEmpty() || fitting.test(input.fitting));
    }
    @Override public ItemStack assemble(Input input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() {
        return fitting.isEmpty() ? NonNullList.of(Ingredient.EMPTY, ingredient) : NonNullList.of(Ingredient.EMPTY, ingredient, fitting);
    }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return ElectricalMachines.PRESS_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ElectricalMachines.PRESSING.get(); }

    private Optional<Ingredient> fittingOption() { return fitting.isEmpty() ? Optional.empty() : Optional.of(fitting); }
    private static ElectricPressRecipe create(Ingredient input, Optional<Ingredient> fitting, ItemStack result, int energy, int inputCount) {
        return new ElectricPressRecipe(input, fitting.orElse(Ingredient.EMPTY), result, energy, inputCount);
    }

    public static final class Serializer implements RecipeSerializer<ElectricPressRecipe> {
        private static final MapCodec<ElectricPressRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ElectricPressRecipe::ingredient),
                Ingredient.CODEC_NONEMPTY.optionalFieldOf("fitting").forGetter(ElectricPressRecipe::fittingOption),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ElectricPressRecipe::result),
                Codec.intRange(1, MAX_ENERGY).fieldOf("energy").forGetter(ElectricPressRecipe::energy),
                Codec.intRange(1, 64).optionalFieldOf("input_count", 1).forGetter(ElectricPressRecipe::inputCount)
        ).apply(instance, ElectricPressRecipe::create));
        private static final StreamCodec<RegistryFriendlyByteBuf, ElectricPressRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ElectricPressRecipe::ingredient,
                ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), ElectricPressRecipe::fittingOption,
                ItemStack.STREAM_CODEC, ElectricPressRecipe::result,
                ByteBufCodecs.VAR_INT, ElectricPressRecipe::energy, ByteBufCodecs.VAR_INT, ElectricPressRecipe::inputCount, ElectricPressRecipe::create);
        @Override public MapCodec<ElectricPressRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ElectricPressRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
