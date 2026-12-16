package exora.industry.client;

import exora.industry.FieldUnit;
import exora.industry.FieldWorks;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** One positional motor per loaded hall, following both alternators even when looking away. */
final class TurbineSound extends AbstractTickableSoundInstance {
    private static final WeakHashMap<FieldUnit, TurbineSound> LOOPS = new WeakHashMap<>();
    private final WeakReference<FieldUnit> hall;
    private long retry;

    private TurbineSound(FieldUnit unit) {
        super(FieldWorks.TURBINE.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        hall = new WeakReference<>(unit);
        var center = unit.getBlockPos().getCenter();
        x = center.x;
        y = center.y + 1;
        z = center.z;
        volume = .02f;
        pitch = .64f;
        looping = true;
    }

    static void track(FieldUnit unit) {
        var mc = Minecraft.getInstance();
        if (unit.status() != FieldUnit.State.RUN || mc.player == null
                || mc.player.distanceToSqr(unit.getBlockPos().getCenter()) > 256) return;
        var old = LOOPS.get(unit);
        if (old != null && !old.isStopped()
                && (old.retry > unit.getLevel().getGameTime() || mc.getSoundManager().isActive(old))) return;
        var sound = new TurbineSound(unit);
        LOOPS.put(unit, sound);
        sound.retry = unit.getLevel().getGameTime() + 40;
        mc.getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        var unit = hall.get();
        var mc = Minecraft.getInstance();
        if (unit == null || unit.isRemoved() || unit.getLevel() != mc.level || mc.player == null
                || !unit.assembled() || mc.player.distanceToSqr(x, y, z) > 324) {
            stop();
            return;
        }
        int sample = unit.stock();
        float load = ((sample & 63) + (sample >> 6 & 63)) / 64f;
        if (unit.status() != FieldUnit.State.RUN || load == 0) {
            stop();
            return;
        }
        pitch += (.7f + .55f * load - pitch) * .14f;
        float gain = (.09f + .19f * load) * ((sample & 16384) == 0 ? 1 : .5f);
        volume += (gain - volume) * .2f;
    }
}
