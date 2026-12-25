package exora.industry.client;

import exora.energy.ElectricalSound;
import exora.industry.ElectricPressEntity;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Start within earshot and keep following draw if the player looks away. */
final class DriveMotor extends AbstractTickableSoundInstance {
    private static final WeakHashMap<BlockEntity, DriveMotor> ACTIVE = new WeakHashMap<>();
    private final WeakReference<BlockEntity> source;
    private final long retry;

    private DriveMotor(BlockEntity owner) {
        super(owner instanceof ElectricPressEntity ? ElectricalSound.MOTOR.get() : ElectricalSound.DRIVE.get(),
                SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        source = new WeakReference<>(owner);
        retry = owner.getLevel().getGameTime() + 20;
        var center = owner.getBlockPos().getCenter();
        x = center.x;
        y = center.y;
        z = center.z;
        volume = owner instanceof ElectricPressEntity ? .11f : .075f;
        looping = true;
    }

    static void track(BlockEntity owner) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || !owner.getBlockPos().closerToCenterThan(mc.player.position(), 12)) return;
        var old = ACTIVE.get(owner);
        if (old != null && !old.isStopped()
                && (old.retry > owner.getLevel().getGameTime() || mc.getSoundManager().isActive(old))) return;
        ACTIVE.values().removeIf(sound -> sound.isStopped() || (owner.getLevel().getGameTime() >= sound.retry
                && !mc.getSoundManager().isActive(sound)));
        if (ACTIVE.size() >= 8 && old == null) return;
        var motor = new DriveMotor(owner);
        ACTIVE.put(owner, motor);
        mc.getSoundManager().play(motor);
    }

    @Override public void tick() {
        var owner = source.get();
        var mc = Minecraft.getInstance();
        if (owner == null || owner.isRemoved() || owner.getLevel() != mc.level || mc.player == null
                || mc.player.distanceToSqr(x, y, z) > 256 || !owner.getBlockState().getValue(BlockStateProperties.LIT))
            stop();
    }
}
