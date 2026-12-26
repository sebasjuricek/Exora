package exora.vehicles;

import com.google.gson.JsonElement;
import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.*;
import exora.materials.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Fleet {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    public static final Supplier<SoundEvent> DRIVE = SOUNDS.register("road_drive", SoundEvent::createVariableRangeEvent);
    public static final Supplier<SoundEvent> MOTOR = SOUNDS.register("road_motor", SoundEvent::createVariableRangeEvent);
    public static final Supplier<Item> CRATE = Stations.ITEMS.register("vehicle_cradle",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public enum Body {
        JUNIPER(1, FoundryMaterials.DRIVEN_AXLE, 1),
        KESTREL(1, FoundryMaterials.DRIVETRAIN_ASSEMBLY, 2),
        FACET(2, ElectricalMaterials.ELECTRIC_MOTOR, 2),
        RELAY(3, FoundryMaterials.STEEL_FRAME, 2),
        BASTION(2, Stations.PLATING, 4);

        public final int rows, count;
        final Supplier<Item> fitting;
        Body(int rows, Supplier<Item> fitting, int count) { this.rows = rows; this.fitting = fitting; this.count = count; }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        public boolean electric() { return this == FACET; }
        public int capacity() { return electric() ? 32000 : 1000; }
        public Tune tune() { return profiles.get(this); }
        public static Body read(String id) {
            for (var b : values()) if (b.id().equals(id)) return b;
            return null;
        }
    }

    /** Pack-tunable driving properties. Never resize saved cargo or reinterpret a fuel grade on reload. */
    public record Tune(double speed, double acceleration, double steering, double rough, int consumption, int armor) {
        static final Codec<Tune> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.doubleRange(.1, .9).fieldOf("speed").forGetter(Tune::speed),
                Codec.doubleRange(.001, .1).fieldOf("acceleration").forGetter(Tune::acceleration),
                Codec.doubleRange(1, 12).fieldOf("steering").forGetter(Tune::steering),
                Codec.doubleRange(.1, 1).fieldOf("rough").forGetter(Tune::rough),
                Codec.intRange(1, 500).fieldOf("consumption").forGetter(Tune::consumption),
                Codec.intRange(1, 5).fieldOf("armor").forGetter(Tune::armor)
        ).apply(i, Tune::new));
    }

    private static Map<Body, Tune> profiles = Map.of();
    public static final Supplier<EntityType<RoadVehicle>> VEHICLE = TYPES.register("road_vehicle",
            () -> EntityType.Builder.<RoadVehicle>of(RoadVehicle::new, MobCategory.MISC)
                    .sized(1.8f, 1.42f).clientTrackingRange(8).updateInterval(2).build("exora:road_vehicle"));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SOUNDS.register(bus);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(
                new SimpleJsonResourceReloadListener(new Gson(), "vehicle") {
                    @Override protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager resources, ProfilerFiller profiler) {
                        var next = new EnumMap<Body, Tune>(Body.class);
                        for (Body body : Body.values()) {
                            var id = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, body.id());
                            next.put(body, Tune.CODEC.parse(JsonOps.INSTANCE, Objects.requireNonNull(data.get(id), id.toString())).getOrThrow());
                        }
                        profiles = Map.copyOf(next);
                    }
                }));
    }
}
