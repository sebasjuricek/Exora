package exora.energy;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** A block that participates in the stateless local FE grid at a fixed per-block rate. */
public interface ConductorBlock {
    int transferRate();

    default boolean connects(BlockState state, Direction side) { return true; }
}
