package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The mechanical half of the steam branch. It holds a small steam buffer and converts accepted
 * buffer use into rotation for the dynamo in front of it, at ten millibuckets per tick while the
 * dynamo has room.
 */
public final class SteamEngineEntity extends BlockEntity implements SteamSink, PipeEndpoint, MechanicalDrive, Spinning {
    public static final int STEAM_CAPACITY = 1000;
    public static final int STEAM_PER_TICK = 10;
    public static final int MAX_OUTPUT = 64;

    private int steam;
    private boolean driving;
    private int activeTicks;

    public SteamEngineEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.STEAM_ENGINE_ENTITY.get(), pos, state);
    }

    public int steam() {
        return steam;
    }

    @Override
    public int steamRoom() {
        return STEAM_CAPACITY - steam;
    }

    @Override
    public int fillSteam(int amount, boolean simulate) {
        int accepted = Math.min(amount, steamRoom());
        if (accepted <= 0) return 0;
        if (!simulate) {
            steam += accepted;
            setChanged();
        }
        return accepted;
    }

    @Override
    public boolean connectsPipe(Direction side) {
        return side != getBlockState().getValue(SteamEngineBlock.FACING);
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        Direction facing = getBlockState().getValue(SteamEngineBlock.FACING);
        BlockPos target = worldPosition.relative(facing);
        if (!(level.getBlockEntity(target) instanceof DynamoEntity dynamo) || dynamo.hub() != facing.getOpposite()) {
            driving = false;
            decay();
            return;
        }
        int wanted = Math.min(MAX_OUTPUT, dynamo.workRoom());
        if (wanted <= 0 || steam < STEAM_PER_TICK) {
            driving = false;
            decay();
            return;
        }
        int produce = Math.max(1, Math.min(wanted, MAX_OUTPUT));
        int accepted = dynamo.acceptWork(produce);
        if (accepted <= 0) {
            driving = false;
            decay();
            return;
        }
        int used = Math.max(1, (STEAM_PER_TICK * accepted + MAX_OUTPUT - 1) / MAX_OUTPUT);
        steam = Math.max(0, steam - Math.min(used, steam));
        driving = true;
        activeTicks = 6;
        setChanged();
    }

    private void decay() {
        if (activeTicks > 0) activeTicks--;
    }

    @Override
    public boolean isDriving() {
        return driving;
    }

    @Override
    public int offerWork(int available) {
        return Math.min(available, MAX_OUTPUT);
    }

    @Override
    public boolean isSpinning() {
        return activeTicks > 0;
    }

    @Override
    public float spinAngle(float partialTick) {
        if (level == null) return 0.0F;
        return (level.getGameTime() + partialTick) * 12.0F;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Steam", steam);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        steam = tag.getInt("Steam");
    }
}
