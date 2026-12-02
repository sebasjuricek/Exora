package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class DynamoEntity extends BlockEntity implements CrankReceiver, PowerProducer {
    public static final int CAPACITY = 1600;
    public static final int RATE = 16;
    public static final int STROKE = 80;
    public static final int COOLDOWN = 8;

    private final PowerBuffer reserve = new PowerBuffer(CAPACITY, 0, RATE,
            () -> level == null ? 0L : level.getGameTime(), this::chargeChanged);
    private long nextStroke;
    private long animationStart = Long.MIN_VALUE;
    private int lastReserve;
    private int transferred;
    private long transferTick = Long.MIN_VALUE;
    private boolean oversized;
    private boolean connected;
    private int lastSignal;

    public DynamoEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.DYNAMO_ENTITY.get(), pos, state); }
    private Direction front() { return getBlockState().getValue(DynamoBlock.FACING); }
    @Override public boolean acceptsCrank(Direction face) { return face == front(); }
    IEnergyStorage port(Direction face) { return face == front().getOpposite() ? reserve : null; }

    @Override
    public boolean crank(Direction face, Player operator) {
        if (!(level instanceof ServerLevel server) || !acceptsCrank(face) || operator.isSpectator()
                || level.getGameTime() < nextStroke || stored() > CAPACITY - STROKE) return false;
        nextStroke = level.getGameTime() + COOLDOWN;
        reserve.addGenerated(STROKE);
        server.blockEvent(worldPosition, getBlockState().getBlock(), DynamoBlock.STROKE_EVENT, 0);
        return true;
    }

    @Override public void pushPower(ServerLevel server) { distribute(server); }

    private void distribute(ServerLevel server) {
        Direction rear = front().getOpposite();
        BlockPos neighbor = worldPosition.relative(rear);
        var receiver = LocalPowerGrid.endpoint(server, neighbor, front());
        connected = receiver != null && receiver.canReceive();
        int budget = reserve.extractEnergy(RATE, true);
        int delivered = 0;
        // Route any remainder to another load after a partial acceptance.
        while (connected && budget > 0) {
            int offered = receiver.receiveEnergy(budget, true);
            if (offered == 0) break;
            int accepted = receiver.receiveEnergy(offered, false);
            if (accepted == 0) break;
            delivered += reserve.extractEnergy(accepted, false);
            budget -= accepted;
        }
        oversized = delivered == 0 && LocalPowerGrid.exceedsLimit(server, neighbor);
    }

    private void chargeChanged() {
        if (!(level instanceof ServerLevel server)) return;
        int now = stored();
        if (now < lastReserve) {
            if (transferTick != server.getGameTime()) {
                transferTick = server.getGameTime();
                transferred = 0;
            }
            transferred += lastReserve - now;
        }
        lastReserve = now;
        server.blockEntityChanged(worldPosition);
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    int signal() { return stored() * 15 / CAPACITY; }
    public int stored() { return reserve.getEnergyStored(); }
    public int output() {
        return level == null || transferTick == Long.MIN_VALUE || level.getGameTime() - transferTick > 1 ? 0 : transferred;
    }
    public int condition() {
        return output() > 0 ? 1 : stored() == 0 ? 0 : oversized ? 3 : !connected ? 2 : 4;
    }

    @Override
    public Component status() {
        return Component.translatable(stored() > CAPACITY - STROKE ? "dynamo.exora.full" : "dynamo.exora.charge", stored(), CAPACITY);
    }

    void animateStroke() { if (level != null && level.isClientSide) animationStart = level.getGameTime(); }

    public float rotorAngle(float partialTick) {
        if (animationStart == Long.MIN_VALUE || level == null) return 0;
        float ticks = level.getGameTime() - animationStart + partialTick;
        return Math.clamp(ticks / COOLDOWN, 0, 1) * 360;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Reserve", stored());
        tag.putLong("NextStroke", nextStroke);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        reserve.restore(tag.getInt("Reserve"));
        nextStroke = tag.getLong("NextStroke");
        lastReserve = stored();
        lastSignal = signal();
    }
}