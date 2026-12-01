package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Carries the client rotor renderer. The block schedules server-side work. */
public final class WaterWheelEntity extends BlockEntity {
    public WaterWheelEntity(BlockPos pos, BlockState state) {
        super(WorkshopDrives.WATER_WHEEL_ENTITY.get(), pos, state);
    }
}
