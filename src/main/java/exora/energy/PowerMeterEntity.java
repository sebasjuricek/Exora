package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Records only traffic that actually committed through this conductor. It stores no FE. */
public final class PowerMeterEntity extends BlockEntity {
    public static final int LIMIT = 128;
    private static final int AVERAGE_TICKS = 20;
    private static final int IDLE_TICKS = 20;

    private int lastTransfer;
    private int average;
    private int tickTransfer;
    private int direction;
    private long lastActive = Long.MIN_VALUE;
    private int lastSignal;

    public PowerMeterEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.METER_ENTITY.get(), pos, state); }

    public void record(int amount, boolean push) {
        if (amount <= 0 || level == null) return;
        lastTransfer = Math.min(amount, LIMIT);
        tickTransfer = Math.min(LIMIT, tickTransfer + amount);
        direction = push ? 1 : -1;
        lastActive = level.getGameTime();
        setChanged();
    }

    void tick(ServerLevel server) {
        average = (average * (AVERAGE_TICKS - 1) + tickTransfer) / AVERAGE_TICKS;
        tickTransfer = 0;
        if (direction != 0 && server.getGameTime() - lastActive > IDLE_TICKS) {
            direction = 0;
            setChanged();
        }
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public int lastTransfer() { return lastTransfer; }
    public int average() { return average; }
    public int direction() { return direction; }
    public int limit() { return LIMIT; }
    public int signal() { return Math.clamp(average * 15 / LIMIT, 0, 15); }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("LastTransfer", lastTransfer);
        tag.putInt("Average", average);
        tag.putInt("Direction", direction);
        tag.putLong("LastActive", lastActive);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastTransfer = Math.clamp(tag.getInt("LastTransfer"), 0, LIMIT);
        average = Math.clamp(tag.getInt("Average"), 0, LIMIT);
        direction = Math.clamp(tag.getInt("Direction"), -1, 1);
        lastActive = tag.getLong("LastActive");
        lastSignal = signal();
    }
}
