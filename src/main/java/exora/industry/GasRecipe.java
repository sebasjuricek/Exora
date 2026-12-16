package exora.industry;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.industry.FieldBlock.Kind;
import exora.materials.Petroleum;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import static exora.materials.Petroleum.*;

/** Signed tank deltas, in socket order. Grade, direction and mold yield are physical constraints. */
public record GasRecipe(Order order, List<Port> ports, int energy, int rate) implements Recipe<RecipeInput> {
    public enum Order implements StringRepresentable {
        SEPARATE(Kind.SEPARATOR, 32, 1, CRUDE, SETTLED, WET),
        DRESS(Kind.DRESSER, 24, 1, WET, GAS, CONDENSATE),
        BLEND(Kind.DRUM, 32, 2, CONDENSATE, FIELD, FEED),
        RIGID(Kind.PROCESSOR, 16, 1, FEED),
        RESILIENT(Kind.PROCESSOR, 16, 1, FEED),
        TOWER(Kind.TOWER, 64, 1, SETTLED, NAPHTHA, FIELD, BOTTOMS),
        ROAD(Kind.DRUM, 32, 2, NAPHTHA, FIELD, MOTOR),
        MATERIALS(Kind.DRUM, 32, 2, NAPHTHA, FIELD, FEED),
        LINER(Kind.PROCESSOR, 16, 1, NAPHTHA),
        RETURN(Kind.CONVERTER, 48, 2, BOTTOMS, CONDENSATE, NAPHTHA),
        GAS_ORDER(Kind.CONVERTER, 48, 2, BOTTOMS, CONDENSATE, GAS),
        CARBON(Kind.CONVERTER, 48, 2, BOTTOMS, CONDENSATE, GAS),
        STATION_BLEND(Kind.DRUM, 32, 2, NAPHTHA, FIELD, STATION_OIL);
        public final Kind kind;
        public final int rate, inputs;
        public final List<Petroleum> grades;
        Order(Kind kind, int rate, int inputs, Petroleum... grades) {
            this.kind = kind;
            this.rate = rate;
            this.inputs = inputs;
            this.grades = List.of(grades);
        }
        public static Order first(Kind k) {
            return switch (k) {
                case CONVERTER -> RETURN;
                case TOWER -> TOWER;
                case SEPARATOR -> SEPARATE;
                case DRESSER -> DRESS;
                case DRUM -> BLEND;
                case PROCESSOR -> RIGID;
                default -> throw new IllegalArgumentException(k.id);
            };
        }
        public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
        public ResourceLocation key() {
            return ResourceLocation.fromNamespaceAndPath(
                    "exora", (ordinal() >= RETURN.ordinal() ? "conversion_works/" : ordinal() >= TOWER.ordinal() ? "tower_yard/" : "gas_house/") + getSerializedName());
        }
        public GasRecipe find(RecipeManager recipes) {
            return recipes.byKey(key())
                    .map(h -> h.value() instanceof GasRecipe r && r.order == this ? r : null)
                    .orElse(null);
        }
        public ItemStack product() {
            return switch (this) {
                case CARBON -> new ItemStack(FieldWorks.CARBON.get());
                case LINER -> new ItemStack(FieldWorks.LINER.get(), 2);
                case RIGID -> new ItemStack(FieldWorks.POLYMER.get(), 2);
                case RESILIENT -> new ItemStack(FieldWorks.RUBBER.get(), 2);
                default -> ItemStack.EMPTY;
            };
        }
    }
    public record Port(Petroleum grade, int delta) {
        static final Codec<Port> CODEC = RecordCodecBuilder.create(i
                -> i.group(StringRepresentable.fromEnum(Petroleum::values).fieldOf("grade").forGetter(Port::grade),
                            Codec.intRange(-2000, 4000).fieldOf("delta").forGetter(Port::delta))
                        .apply(i, Port::new));
    }
    public int amount(int i) {
        return Math.abs(ports.get(i).delta);
    }
    private DataResult<GasRecipe> validate() {
        if (rate > order.rate || ports.size() != order.grades.size())
            return DataResult.error(() -> order.key() + " invalid rate or port count");
        int net = order == Order.CARBON ? 50 : order == Order.LINER ? 250 : order.kind == Kind.PROCESSOR ? 100 : 0;
        for (int i = 0; i < ports.size(); i++) {
            var p = ports.get(i);
            if (p.grade != order.grades.get(i) || p.delta == 0 || (p.delta < 0) != (i < order.inputs)) {
                int port = i;
                return DataResult.error(() -> order.key() + " invalid grade or direction at tank " + port);
            }
            net += p.delta;
        }
        return net == 0 ? DataResult.success(this) : DataResult.error(() -> order.key() + " unbalanced fluid amounts");
    }
    public static final MapCodec<GasRecipe> CODEC =
            RecordCodecBuilder
                    .<GasRecipe>mapCodec(i
                            -> i.group(StringRepresentable.fromEnum(Order::values)
                                                .fieldOf("order")
                                                .forGetter(GasRecipe::order),
                                        Port.CODEC.listOf(1, 4).fieldOf("ports").forGetter(GasRecipe::ports),
                                        Codec.intRange(1, Integer.MAX_VALUE)
                                                .fieldOf("energy")
                                                .forGetter(GasRecipe::energy),
                                        Codec.intRange(1, 64).fieldOf("rate").forGetter(GasRecipe::rate))
                                    .apply(i, GasRecipe::new))
                    .validate(GasRecipe::validate);
    public static final class Serializer implements RecipeSerializer<GasRecipe> {
        public MapCodec<GasRecipe> codec() { return CODEC; }
        public StreamCodec<RegistryFriendlyByteBuf, GasRecipe> streamCodec() {
            return net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        }
    }
    public boolean matches(RecipeInput in, Level l) {
        return false;
    }
    public boolean isSpecial() {
        return true;
    }
    public boolean canCraftInDimensions(int w, int h) {
        return false;
    }
    public ItemStack assemble(RecipeInput i, HolderLookup.Provider r) {
        return ItemStack.EMPTY;
    }
    public ItemStack getResultItem(HolderLookup.Provider r) {
        return order.product();
    }
    public RecipeSerializer<?> getSerializer() {
        return FieldWorks.GAS_SERIALIZER.get();
    }
    public RecipeType<?> getType() {
        return FieldWorks.GAS_PROCESS.get();
    }
}
