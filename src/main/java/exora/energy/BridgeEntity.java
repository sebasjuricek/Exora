package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moves energy from the segment behind the fitting to the segment in front of it. The pass is
 * simulated first, so an idle or refused branch never loses the energy it offered.
 */
public final class BridgeEntity extends BlockEntity implements EnergyPort {
    private static final int FUSE_TRIP_TICKS = 40;

    private int lastTransfer;
    private int averageTransfer;
    private int peakTransfer;
    private boolean tripped;
    private int overloadTicks;

    public BridgeEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.BRIDGE_ENTITY.get(), pos, state);
    }

    private BridgeKind kind() {
        return getBlockState().getBlock() instanceof BridgeBlock bridge ? bridge.kind() : BridgeKind.METER;
    }

    public int limit() {
        return kind().transfer();
    }

    public int lastTransfer() {
        return lastTransfer;
    }

    public int peakTransfer() {
        return peakTransfer;
    }

    public boolean isTripped() {
        return tripped;
    }

    /** Bridges connect the two segments on their axis and nothing else. */
    @Override
    public boolean connectsEnergy(Direction side) {
        Direction facing = getBlockState().getValue(BridgeBlock.FACING);
        return side == facing || side == facing.getOpposite();
    }

    void bridgeTick(ServerLevel level, CableNetworks network, long now) {
        Direction facing = getBlockState().getValue(BridgeBlock.FACING);
        CableSegment upstream = network.segmentAt(worldPosition.relative(facing.getOpposite()));
        CableSegment downstream = network.segmentAt(worldPosition.relative(facing));
        if (tripped || (kind() == BridgeKind.SWITCH && !getBlockState().getValue(BridgeBlock.OPEN))
                || upstream == null || downstream == null || upstream == downstream
                || upstream.isTruncated() || downstream.isTruncated()) {
            record(0);
            return;
        }
        int moved = EnergyFlow.transfer(level, upstream.endpoints(), downstream.endpoints(), limit(), now);
        record(moved);
        if (kind() == BridgeKind.FUSE) trackOverload(level, downstream, moved);
    }

    private void trackOverload(ServerLevel level, CableSegment downstream, int moved) {
        boolean overloaded = moved >= limit()
                && EnergyFlow.simulatePush(level, downstream.endpoints(), limit() + 1) > limit();
        if (!overloaded) {
            overloadTicks = Math.max(0, overloadTicks - 2);
            return;
        }
        if (++overloadTicks >= FUSE_TRIP_TICKS) {
            tripped = true;
            overloadTicks = 0;
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void record(int moved) {
        lastTransfer = moved;
        peakTransfer = Math.max(peakTransfer, moved);
        averageTransfer = (int) Mth.lerp(0.15F, averageTransfer, moved);
    }

    public int averageTransfer() {
        return averageTransfer;
    }

    public void resetFuse() {
        tripped = false;
        overloadTicks = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Tripped", tripped);
        tag.putInt("OverloadTicks", overloadTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tripped = tag.getBoolean("Tripped");
        overloadTicks = Math.max(0, Math.min(FUSE_TRIP_TICKS, tag.getInt("OverloadTicks")));
    }

    public Component describe() {
        return switch (kind()) {
            case METER -> Component.translatable("bridge.exora.meter.reading", lastTransfer, limit());
            case SWITCH -> Component.translatable("bridge.exora.switch.state",
                    Component.translatable(getBlockState().getValue(BridgeBlock.OPEN)
                            ? "bridge.exora.switch.closed" : "bridge.exora.switch.open"));
            case FUSE -> tripped
                    ? Component.translatable("bridge.exora.fuse.tripped", limit())
                    : Component.translatable("bridge.exora.fuse.holding", limit());
        };
    }
}
