package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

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

public final class DynamoEntity extends BlockEntity implements CrankReceiver, LocalPowerGrid.Source {
    public static final int CAPACITY = 1600;
    public static final int RATE = 16;
    public static final int STROKE = 80;
    public static final int COOLDOWN = 8;

    private final PowerBuffer reserve = new PowerBuffer(CAPACITY, 0, SteamEngineEntity.POWER,
            () -> level == null ? 0L : level.getGameTime(), this::chargeChanged);
    private final IEnergyStorage rearPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) {
            return isRemoved() ? 0 : reserve.extractEnergy(amount, simulate, outputLimit());
        }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return false; }
    };
    private long scheduledAt = Long.MIN_VALUE;
    private long nextStroke;
    private long animationStart = Long.MIN_VALUE;
    private int lastReserve;
    private int transferred;
    private long transferTick = Long.MIN_VALUE;
    private boolean connected;
    private int lastSignal;

    public DynamoEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.DYNAMO_ENTITY.get(), pos, state); }
    private Direction front() { return getBlockState().getValue(DynamoBlock.FACING); }
    @Override public boolean acceptsCrank(Direction face) { return face == front(); }
    IEnergyStorage port(Direction face) { return face == front().getOpposite() ? rearPort : null; }

    @Override
    public boolean crank(Direction face, Player operator) {
        if (!(level instanceof ServerLevel server) || !acceptsCrank(face) || operator.isSpectator()
                || level.getGameTime() < nextStroke || stored() > CAPACITY - STROKE) return false;
        nextStroke = level.getGameTime() + COOLDOWN;
        reserve.addGenerated(STROKE);
        server.blockEvent(worldPosition, getBlockState().getBlock(), DynamoBlock.STROKE_EVENT, 0);
        return true;
    }

    int drive(int offered) {
        if (!(level instanceof ServerLevel server) || isRemoved()) return 0;
        int generated = Math.clamp(offered, 0, Math.min(SteamEngineEntity.POWER, CAPACITY - stored()));
        if (generated > 0) {
            reserve.addGenerated(generated);
            schedule(server);
            if (server.getGameTime() % COOLDOWN == 0)
                server.blockEvent(worldPosition, getBlockState().getBlock(), DynamoBlock.STROKE_EVENT, 0);
        }
        return generated;
    }

    void schedule(ServerLevel server) {
        if (stored() > 0 && scheduledAt != server.getGameTime()) {
            scheduledAt = server.getGameTime();
            LocalPowerGrid.scheduleSource(server, worldPosition);
        }
    }

    int outputLimit() {
        if (!(level instanceof ServerLevel server)) return RATE;
        Direction socket = front();
        BlockPos adjacent = worldPosition.relative(socket);
        return loadedState(server, adjacent) != null
                && server.getBlockEntity(adjacent) instanceof SteamEngineEntity engine
                && engine.drives(worldPosition, socket) ? SteamEngineEntity.POWER : RATE;
    }

    @Override public void distribute(ServerLevel server) {
        Direction rear = front().getOpposite();
        BlockPos neighbor = worldPosition.relative(rear);
        var receiver = LocalPowerGrid.endpoint(server, neighbor, front());
        connected = receiver != null && receiver.canReceive();
        LocalPowerGrid.deliver(rearPort, receiver, SteamEngineEntity.POWER);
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
        if (output() > 0) return 1;
        if (stored() == 0) return 0;
        if (level instanceof ServerLevel server && LocalPowerGrid.exceedsLimit(server, worldPosition.relative(front().getOpposite())))
            return 3;
        return connected ? 4 : 2;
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
        scheduledAt = Long.MIN_VALUE;
        lastReserve = stored();
        lastSignal = signal();
    }
}
