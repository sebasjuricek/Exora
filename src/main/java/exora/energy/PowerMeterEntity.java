
package exora.energy;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Measures committed FE in completed server ticks. A meter stores readings and never buffers FE. */
public final class PowerMeterEntity extends BlockEntity {
    public static final int LIMIT = 128;
    public static final int AVERAGE_TICKS = 20;
    public static final int IDLE = 0;
    public static final int MIXED = Direction.values().length + 1;
    private static final int SAMPLE_COUNT = AVERAGE_TICKS + 1;

    private final long[] sampleTicks = new long[SAMPLE_COUNT];
    private final int[] samples = new int[SAMPLE_COUNT];
    private final int[] directions = new int[SAMPLE_COUNT];
    private int lastTransfer;
    private int peak;
    private int lastSignal;

    public PowerMeterEntity(BlockPos pos, BlockState state) {
        super(ElectricalBlocks.METER_ENTITY.get(), pos, state);
        Arrays.fill(sampleTicks, Long.MIN_VALUE);
    }

    void record(int amount, Direction source) {
        if (amount <= 0 || !(level instanceof ServerLevel server)) return;
        long tick = server.getGameTime();
        int index = Math.floorMod(tick, SAMPLE_COUNT);
        int direction = source.get3DDataValue() + 1;
        if (sampleTicks[index] != tick) {
            sampleTicks[index] = tick;
            samples[index] = 0;
            directions[index] = direction;
        } else if (directions[index] != direction) directions[index] = MIXED;
        samples[index] += amount;
        lastTransfer = samples[index];
        peak = Math.max(peak, lastTransfer);
        setChanged();
    }

    void tick(ServerLevel server) {
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public int lastTransfer() { return lastTransfer; }
    public int peak() { return peak; }
    public int limit() { return LIMIT; }

    public int currentTransfer() {
        if (level == null) return 0;
        long completed = level.getGameTime() - 1;
        int index = Math.floorMod(completed, SAMPLE_COUNT);
        return sampleTicks[index] == completed ? samples[index] : 0;
    }

    public int average() {
        if (level == null) return 0;
        long now = level.getGameTime();
        int total = 0;
        for (int i = 0; i < SAMPLE_COUNT; i++)
            if (sampleTicks[i] >= now - AVERAGE_TICKS && sampleTicks[i] < now) total += samples[i];
        return total / AVERAGE_TICKS;
    }

    public int direction() {
        if (level == null) return IDLE;
        long completed = level.getGameTime() - 1;
        int index = Math.floorMod(completed, SAMPLE_COUNT);
        return sampleTicks[index] == completed ? directions[index] : IDLE;
    }

    public int signal() { return average() * 15 / LIMIT; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("LastTransfer", lastTransfer);
        tag.putInt("Peak", peak);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastTransfer = Math.clamp(tag.getInt("LastTransfer"), 0, LIMIT);
        peak = Math.clamp(tag.getInt("Peak"), lastTransfer, LIMIT);
    }
}
