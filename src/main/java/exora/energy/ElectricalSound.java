package exora.energy;

import exora.core.Exora;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ElectricalSound {
    static final DeferredRegister<SoundEvent> EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> WIND = cue("wind");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTOR = cue("motor");
    public static final DeferredHolder<SoundEvent, SoundEvent> STAMP = cue("stamp");

    public static final DeferredHolder<SoundEvent, SoundEvent> IGNITE = cue("ignite");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIFT = cue("sift");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRIVE = cue("drive");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAW = cue("draw");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUENCH = cue("quench");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAT = cue("seat");

    public static final DeferredHolder<SoundEvent, SoundEvent> KNIFE = cue("knife");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIP = cue("trip");
    public static final DeferredHolder<SoundEvent, SoundEvent> READY = cue("ready");

    public static final DeferredHolder<SoundEvent, SoundEvent> PUMP = cue("pump");
    public static final DeferredHolder<SoundEvent, SoundEvent> STROKE = cue("stroke");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT = cue("vent");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRUSH = cue("crush");

    public static final DeferredHolder<SoundEvent, SoundEvent> ASSIST = cue("assist");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACE = cue("brace");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUTOUT = cue("cutout");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWEEP = cue("sweep");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOCK = cue("lock");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAMPLE = cue("sample");
    public static final DeferredHolder<SoundEvent, SoundEvent> SERVICE = cue("service");

    public static final DeferredHolder<SoundEvent, SoundEvent> SETTER = cue("setter");
    public static final DeferredHolder<SoundEvent, SoundEvent> SELECTOR = cue("selector");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLUICE = cue("sluice");

    private static DeferredHolder<SoundEvent, SoundEvent> cue(String name) {
        return EVENTS.register("electrical_" + name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electrical_" + name)));
    }

    public static void play(Level level, BlockPos pos, DeferredHolder<SoundEvent, SoundEvent> cue, float volume) {
        level.playSound(null, pos, cue.get(), SoundSource.BLOCKS, volume, .98f + level.random.nextFloat()*.04f);
    }

    private ElectricalSound() {}
}
