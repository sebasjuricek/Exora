package exora.industry;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.materials.Petroleum;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** The five fixed conversions are also the save contract. Packs may tune payment, not create a bale arbitrage. */
public record MillRecipe(Order order, int energy, int rate) implements Recipe<RecipeInput> {
    public enum Order implements StringRepresentable {
        BEARINGS("bearings", Petroleum.BOTTOMS, 200, 100),
        PAVING("paving", Petroleum.BOTTOMS, 100, 100),
        ROAD("road", Petroleum.BITUMEN, 100, 0),
        PACK("pack", Petroleum.BITUMEN, 1000, 0),
        UNPACK("unpack", Petroleum.BITUMEN, 0, 1000);

        public final String id;
        public final Petroleum grade;
        public final int feed, product;
        Order(String id, Petroleum grade, int feed, int product) {
            this.id = id;
            this.grade = grade;
            this.feed = feed;
            this.product = product;
        }
        public String getSerializedName() { return id; }
        public ResourceLocation key() { return ResourceLocation.fromNamespaceAndPath("exora", "grease_mill/" + id); }
        public ItemStack input() {
            return switch (this) {
                case ROAD -> new ItemStack(Items.GRAVEL, 2);
                case UNPACK -> new ItemStack(FieldWorks.BALE.get());
                default -> ItemStack.EMPTY;
            };
        }
        public ItemStack output() {
            return switch (this) {
                case ROAD -> new ItemStack(FieldWorks.ASPHALT.get(), 4);
                case BEARINGS -> new ItemStack(FieldWorks.GREASE.get(), 2);
                case PACK -> new ItemStack(FieldWorks.BALE.get());
                default -> ItemStack.EMPTY;
            };
        }
        public MillRecipe find(RecipeManager manager) {
            return manager.byKey(key())
                    .map(h -> h.value() instanceof MillRecipe r && r.order == this ? r : null)
                    .orElse(null);
        }
    }

    public static final MapCodec<MillRecipe> CODEC = RecordCodecBuilder.mapCodec(i
            -> i.group(StringRepresentable.fromEnum(Order::values).fieldOf("order").forGetter(MillRecipe::order),
                        Codec.intRange(1, Integer.MAX_VALUE).fieldOf("energy").forGetter(MillRecipe::energy),
                        Codec.intRange(1, 16).fieldOf("rate").forGetter(MillRecipe::rate))
                    .apply(i, MillRecipe::new));
    public static final class Serializer implements RecipeSerializer<MillRecipe> {
        public MapCodec<MillRecipe> codec() { return CODEC; }
        public StreamCodec<RegistryFriendlyByteBuf, MillRecipe> streamCodec() {
            return net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        }
    }
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }
    public boolean isSpecial() {
        return true;
    }
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider p) {
        return ItemStack.EMPTY;
    }
    public ItemStack getResultItem(HolderLookup.Provider p) {
        return order.output();
    }
    public RecipeSerializer<?> getSerializer() {
        return FieldWorks.MILL_SERIALIZER.get();
    }
    public RecipeType<?> getType() {
        return FieldWorks.MILLING.get();
    }
}
