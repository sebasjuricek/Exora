package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class SteamEngineEntity extends SteamMachineEntity {
    public static final int CAPACITY = 1000;
    public static final int STEAM_RATE = 10;
    public static final int POWER = 64;
    private static final int STEAM_SCALE = 32;
    private static final int STEAM_PER_FE = 5;

    private final MachineTank steam = new MachineTank(SteamWorks.STEAM, CAPACITY, this::markDirty);
    private final IFluidHandler inlet = steam.port(true, this::live);
    // Whole mB are withdrawn immediately. Credit is the unspent fraction of the last mB, in 32nds.
    private int credit;
    private int generated;
    private int shaftPhase;
    private long sampleTime;
    private int withdrawn;

    SteamEngineEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.ENGINE_ENTITY.get(), pos, state, 0);
    }

    IFluidHandler fluidPort(Direction side) { return side == Direction.UP ? inlet : null; }

    boolean drives(BlockPos dynamo, Direction face) {
        return !isRemoved() && front() == face.getOpposite() && worldPosition.relative(front()).equals(dynamo);
    }

    @Override Status work(ServerLevel server) {
        generated = withdrawn = 0;
        if (paused()) return Status.PAUSED;
        Direction shaft = front();
        BlockPos next = worldPosition.relative(shaft);
        var state = loadedState(server, next);
        if (state == null || !state.is(ElectricalBlocks.DYNAMO.get()) || state.getValue(DynamoBlock.FACING) != shaft.getOpposite()
                || !(server.getBlockEntity(next) instanceof DynamoEntity dynamo)) return Status.NO_COUPLING;
        int available = Math.min(POWER, (steam.amount() * STEAM_SCALE + credit) / STEAM_PER_FE);
        if (available == 0) return Status.NO_STEAM;
        generated = dynamo.drive(available);
        if (generated == 0) return Status.RESERVE_FULL;
        int cost = generated * STEAM_PER_FE - credit;
        withdrawn = (cost + STEAM_SCALE - 1) / STEAM_SCALE;
        credit = withdrawn * STEAM_SCALE - cost;
        steam.move(-withdrawn);
        shaftPhase = (shaftPhase + generated) % TURN;
        pulse(server, ElectricalSound.STROKE, .35f);
        markDirty();
        return Status.WORKING;
    }

    // A revolution is eight full strokes. Only speed changes need a new timing anchor.
    private static final int TURN = POWER * DynamoEntity.COOLDOWN;
    @Override int displaySample() { return generated; }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("Phase", shaftPhase);
        tag.putLong("Sample", level.getGameTime());
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);
        shaftPhase = tag.getInt("Phase");
        sampleTime = tag.getLong("Sample");
    }

    public float shaftAngle(float partial) {
        long elapsed = level == null ? 0 : Math.floorMod(level.getGameTime() - sampleTime, TURN);
        return (shaftPhase + (elapsed + partial - 1) * displayed()) * 360f / TURN;
    }

    @Override int signal() { return steam.amount() * 15 / CAPACITY; }
    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> steam.amount();
            case 2 -> CAPACITY;
            case 3 -> withdrawn;
            case 4 -> credit;
            case 7 -> generated;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Steam", steam.amount());
        tag.putInt("SteamCredit", credit);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        steam.restore(tag.getInt("Steam"));
        credit = Math.clamp(tag.getInt("SteamCredit"), 0, STEAM_SCALE - 1);
    }
}
