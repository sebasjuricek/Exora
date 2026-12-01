package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A small lamp buffer. It draws a trickle from the line and lights its own face while the reserve
 * lasts, so an interrupted branch is obvious without opening a panel.
 */
public final class WorkLightEntity extends BlockEntity implements EnergyPort {
    public static final int CAPACITY = 1000;
    public static final int LINE = 16;
    /** One unit of charge per four ticks of light. */
    public static final int TICKS_PER_CHARGE = 4;

    private final EnergyStore energy = new EnergyStore(CAPACITY, LINE, 0);
    private int ticks;

    public WorkLightEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.WORK_LIGHT_ENTITY.get(), pos, state);
        energy.onChange(this::setChanged);
    }

    public EnergyStore store() {
        return energy;
    }

    @Override
    public boolean connectsEnergy(Direction side) {
        return side != getBlockState().getValue(WorkLightBlock.FACING);
    }

    public void serverTick() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel)) return;
        if (++ticks < TICKS_PER_CHARGE) {
            updateLit();
            return;
        }
        ticks = 0;
        if (!energy.isEmpty()) energy.drainInternal(1);
        updateLit();
    }

    private void updateLit() {
        boolean lit = !energy.isEmpty();
        BlockState state = getBlockState();
        if (state.getValue(WorkLightBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(WorkLightBlock.LIT, lit), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            CableNetworks.of(server).markDirty(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            CableNetworks.of(server).markDirty(worldPosition);
        }
        super.setRemoved();
    }
}
