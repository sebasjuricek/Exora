package exora.industry;

import exora.core.Exora;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopSound {
    static final DeferredRegister<SoundEvent> EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> LOAD = cue("stock");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORM = cue("form");
    public static final DeferredHolder<SoundEvent, SoundEvent> STROKE = cue("stroke");
    public static final DeferredHolder<SoundEvent, SoundEvent> FINISH = cue("finish");
    public static final DeferredHolder<SoundEvent, SoundEvent> STOP = cue("stop");

    private static DeferredHolder<SoundEvent, SoundEvent> cue(String name) {
        return EVENTS.register("workshop_" + name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "workshop_" + name)));
    }

    public static void play(Level level, BlockPos pos, DeferredHolder<SoundEvent, SoundEvent> cue, float volume) {
        level.playSound(null, pos, cue.get(), SoundSource.BLOCKS, volume, .98f + level.random.nextFloat()*.04f);
    }

    private WorkshopSound() {}
}
