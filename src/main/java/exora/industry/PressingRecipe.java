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

public record PressingRecipe(Ingredient ingredient, ItemStack result, int work, int energy) implements Recipe<SingleRecipeInput> {
    /** The mechanical press uses turns; the electric press spends FE for the same forming job. */
    public static final int DEFAULT_ENERGY = 640;

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    // The vanilla recipe book has no press station. Crafting recipes for the machines still appear there.
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return WorkshopMachines.PRESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return WorkshopMachines.PRESSING.get();
    }

    public static final class Serializer implements RecipeSerializer<PressingRecipe> {
        private static final MapCodec<PressingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(PressingRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PressingRecipe::result),
                Codec.intRange(1, 32767).fieldOf("work").forGetter(PressingRecipe::work),
                Codec.intRange(1, 1_000_000).optionalFieldOf("energy", PressingRecipe.DEFAULT_ENERGY)
                        .forGetter(PressingRecipe::energy)
        ).apply(instance, PressingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, PressingRecipe::ingredient,
                ItemStack.STREAM_CODEC, PressingRecipe::result,
                ByteBufCodecs.VAR_INT, PressingRecipe::work,
                ByteBufCodecs.VAR_INT, PressingRecipe::energy, PressingRecipe::new);

        @Override
        public MapCodec<PressingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
