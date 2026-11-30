package exora.energy;

import exora.industry.WorkshopMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds the client-side animation state for the hand crank. The server sends one block event for
 * each accepted stroke; the renderer turns that event into a smooth quarter revolution.
 */
public final class HandCrankBlockEntity extends BlockEntity {
    private static final float DEGREES_PER_STROKE = 90.0F;
    private static final int TICKS_PER_STROKE = 4;

    private float startAngle;
    private float targetAngle;
    private long strokeTick = Long.MIN_VALUE;

    public HandCrankBlockEntity(BlockPos pos, BlockState state) {
        super(WorkshopMachines.HAND_CRANK_ENTITY.get(), pos, state);
    }

    /**
     * Starts the next quarter turn from the angle currently displayed, so a stroke arriving while
     * the previous one is still easing does not snap the handle backwards.
     */
    public void stroke() {
        if (level == null) return;
        startAngle = angle(0.0F);
        targetAngle = startAngle + DEGREES_PER_STROKE;
        strokeTick = level.getGameTime();
    }

    public float angle(float partialTick) {
        if (level == null || strokeTick == Long.MIN_VALUE) return targetAngle;
        float elapsed = level.getGameTime() + partialTick - strokeTick;
        if (elapsed <= 0.0F) return startAngle;
        if (elapsed >= TICKS_PER_STROKE) return targetAngle;
        return Mth.lerp(elapsed / TICKS_PER_STROKE, startAngle, targetAngle);
    }
}
