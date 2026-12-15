package exora.worlds;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.JsonOps;
import exora.core.Exora;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

@EventBusSubscriber(modid = Exora.MOD_ID)
public record ReserveProfile(int revision, boolean oil, boolean mineral, int low, int rich, int fuel, int gas) {
    public ReserveProfile(int revision, boolean oil, boolean mineral, int low, int rich, int fuel) {
        this(revision, oil, mineral, low, rich, fuel, 160);
    }
    private static final Codec<ReserveProfile> CODEC = RecordCodecBuilder.create(i
            -> i.group(Codec.intRange(1, Integer.MAX_VALUE).fieldOf("revision").forGetter(ReserveProfile::revision),
                        Codec.BOOL.fieldOf("oil").forGetter(ReserveProfile::oil),
                        Codec.BOOL.fieldOf("bauxite").forGetter(ReserveProfile::mineral),
                        Codec.intRange(0, 100).fieldOf("low_percent").forGetter(ReserveProfile::low),
                        Codec.intRange(0, 100).fieldOf("rich_percent").forGetter(ReserveProfile::rich),
                        Codec.intRange(1, 10000).fieldOf("field_oil_fe").forGetter(ReserveProfile::fuel),
                        Codec.intRange(1, 10000)
                                .optionalFieldOf("industrial_gas_fe", 160)
                                .forGetter(ReserveProfile::gas))
                    .apply(i, ReserveProfile::new));

    private static ReserveProfile current = new ReserveProfile(1, true, true, 30, 20, 80);
    public static ReserveProfile current() {
        return current;
    }

    @SubscribeEvent
    public static void reload(AddReloadListenerEvent event) {
        event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "exora_profiles") {
            @Override
            protected void apply(
                    Map<ResourceLocation, JsonElement> data, ResourceManager manager, ProfilerFiller profiler) {
                var id = ResourceLocation.fromNamespaceAndPath("exora", "overworld");
                if (!data.containsKey(id)) throw new IllegalArgumentException("Missing " + id + " reserve profile");
                var next = CODEC.parse(JsonOps.INSTANCE, data.get(id)).getOrThrow();
                if (next.low + next.rich > 100) throw new IllegalArgumentException(id + " grade weights exceed 100%");
                current = next;
            }
        });
    }
}
