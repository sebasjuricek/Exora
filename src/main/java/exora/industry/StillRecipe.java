package exora.industry;

import com.mojang.serialization.*;
import exora.materials.Petroleum;
import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** Keep the original crude_oil amount field readable for B1 paid orders. */
public record StillRecipe(int crude, int field, int bottoms, int energy, int rate, Petroleum input)
        implements Recipe<RecipeInput> {
    public StillRecipe(int crude, int field, int bottoms, int energy, int rate) {
        this(crude, field, bottoms, energy, rate, Petroleum.CRUDE);
    }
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
                                        Codec.intRange(1, 24).fieldOf("rate").forGetter(StillRecipe::rate),
                                        StringRepresentable.fromEnum(Petroleum::values)
                                                .optionalFieldOf("input", Petroleum.CRUDE)
                                                .forGetter(StillRecipe::input))
                                    .apply(i, StillRecipe::new))
                    .validate(r
                            -> (r.input == Petroleum.CRUDE || r.input == Petroleum.SETTLED)
                                            && r.field + r.bottoms == r.crude
                                    ? DataResult.success(r)
                                    : DataResult.error(()
                                                               -> "Still outlets must balance "
                                                      + "01 Crude Oil or Settled Oil"));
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
