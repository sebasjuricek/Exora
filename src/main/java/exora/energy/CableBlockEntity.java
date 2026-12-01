package exora.energy;

import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Conductors keep no charge of their own; the block entity only tracks the chunk lifecycle so the
 * server can rebuild the segment index when the block or the chunk loads and unloads.
 */
public final class CableBlockEntity extends BlockEntity {
    public CableBlockEntity(BlockPos pos, BlockState state) {
        super(ElectricalMaterials.CABLE_ENTITY.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) CableNetworks.of(server).trackCable(worldPosition);
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel server) CableNetworks.of(server).untrackCable(worldPosition);
        super.setRemoved();
    }
}
