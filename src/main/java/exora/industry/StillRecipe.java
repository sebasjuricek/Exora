package exora.industry;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** B1 has exactly one raw order. Port identities are fixed by the layout and validated on reload. */
public record StillRecipe(int crude, int field, int bottoms, int energy, int rate) implements Recipe<RecipeInput> {
    public static final MapCodec<StillRecipe> CODEC =
            RecordCodecBuilder
                    .<StillRecipe>mapCodec(i
                            -> i.group(Codec.intRange(1, 2000).fieldOf("crude_oil").forGetter(StillRecipe::crude),
                                        Codec.intRange(1, 4000).fieldOf("field_oil").forGetter(StillRecipe::field),
                                        Codec.intRange(1, 4000)
                                                .fieldOf("still_bottoms")
                                                .forGetter(StillRecipe::bottoms),
                                        Codec.intRange(1, Integer.MAX_VALUE)
                                                .fieldOf("energy")
                                                .forGetter(StillRecipe::energy),
                                        Codec.intRange(1, 24).fieldOf("rate").forGetter(StillRecipe::rate))
                                    .apply(i, StillRecipe::new))
                    .validate(r
                            -> r.field + r.bottoms == r.crude
                                    ? DataResult.success(r)
                                    : DataResult.error(()
                                                               -> "Raw still: A Field Oil + B Still Bottoms must equal "
                                                      + "01 Crude Oil"));
    public static final class Serializer implements RecipeSerializer<StillRecipe> {
        @Override
        public MapCodec<StillRecipe> codec() {
            return CODEC;
        }
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StillRecipe> streamCodec() {
            return net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        }
    }
    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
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
    public ItemStack assemble(RecipeInput i, HolderLookup.Provider p) {
        return ItemStack.EMPTY;
    }
    @Override
    public ItemStack getResultItem(HolderLookup.Provider p) {
        return ItemStack.EMPTY;
    }
    @Override
    public RecipeSerializer<?> getSerializer() {
        return FieldWorks.SERIALIZER.get();
    }
    @Override
    public RecipeType<?> getType() {
        return FieldWorks.RAW.get();
    }
}
