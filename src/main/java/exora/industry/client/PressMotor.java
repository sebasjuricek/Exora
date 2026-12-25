package exora.industry.client;

import exora.energy.ElectricalSound;
import exora.industry.ElectricPressBlock;
import exora.industry.ElectricPressEntity;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** Start within earshot and keep following draw if the player looks away. */
final class PressMotor extends AbstractTickableSoundInstance {
    private static final WeakHashMap<ElectricPressEntity, PressMotor> ACTIVE = new WeakHashMap<>();
    private final WeakReference<ElectricPressEntity> press;
    private final long retry;

    private PressMotor(ElectricPressEntity owner) {
        super(ElectricalSound.MOTOR.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        press = new WeakReference<>(owner);
        retry = owner.getLevel().getGameTime() + 20;
        var center = owner.getBlockPos().getCenter();
        x = center.x;
        y = center.y;
        z = center.z;
        volume = .11f;
        looping = true;
    }

    static void track(ElectricPressEntity owner) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || !owner.getBlockPos().closerToCenterThan(mc.player.position(), 12)) return;
        var old = ACTIVE.get(owner);
        if (old != null && !old.isStopped()
                && (old.retry > owner.getLevel().getGameTime() || mc.getSoundManager().isActive(old))) return;
        ACTIVE.values().removeIf(sound -> sound.isStopped() || (owner.getLevel().getGameTime() >= sound.retry
                && !mc.getSoundManager().isActive(sound)));
        if (ACTIVE.size() >= 8 && old == null) return;
        var motor = new PressMotor(owner);
        ACTIVE.put(owner, motor);
        mc.getSoundManager().play(motor);
    }

    @Override public void tick() {
        var owner = press.get();
        var mc = Minecraft.getInstance();
        if (owner == null || owner.isRemoved() || owner.getLevel() != mc.level || mc.player == null
                || mc.player.distanceToSqr(x, y, z) > 256 || !owner.getBlockState().getValue(ElectricPressBlock.LIT))
            stop();
    }
}
