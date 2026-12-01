package exora.industry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * One data-driven recipe family for the powered machines that do not use the vanilla station
 * definitions. The station decides which machine accepts the recipe and which inputs it looks at;
 * the ingredients are consumed once when a job starts and the results are committed together.
 */
public record MachineRecipe(Station station, List<Ingredient> ingredients, List<ItemStack> results, int energy)
        implements Recipe<CraftingInput> {
    public enum Station {
        CRUSHING, WINDING, ASSEMBLING
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++) {
            if (!input.getItem(slot).isEmpty()) stacks.add(input.getItem(slot));
        }
        return matches(stacks);
    }

    /** Shapeless match against the non-empty slots of a machine. One item matches one ingredient. */
    public boolean matches(List<ItemStack> stacks) {
        if (stacks.size() != ingredients.size()) return false;
        boolean[] used = new boolean[ingredients.size()];
        for (ItemStack stack : stacks) {
            boolean matched = false;
            for (int index = 0; index < ingredients.size(); index++) {
                if (used[index] || !ingredients.get(index).test(stack)) continue;
                used[index] = true;
                matched = true;
                break;
            }
            if (!matched) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0).copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0).copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredients.toArray(Ingredient[]::new));
    }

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
        return ElectricMachines.serializer(station);
    }

    @Override
    public RecipeType<?> getType() {
        return ElectricMachines.type(station);
    }

    public static final class Serializer implements RecipeSerializer<MachineRecipe> {
        private final MapCodec<MachineRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec;

        public Serializer(Station station) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(MachineRecipe::ingredients),
                    ItemStack.STRICT_CODEC.listOf().fieldOf("results").forGetter(MachineRecipe::results),
                    Codec.intRange(1, 1_000_000).fieldOf("energy").forGetter(MachineRecipe::energy)
            ).apply(instance, (ingredients, results, energy) -> new MachineRecipe(station, ingredients, results, energy)));
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), MachineRecipe::ingredients,
                    ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), MachineRecipe::results,
                    ByteBufCodecs.VAR_INT, MachineRecipe::energy,
                    (ingredients, results, energy) -> new MachineRecipe(station, ingredients, results, energy));
        }

        @Override
        public MapCodec<MachineRecipe> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
