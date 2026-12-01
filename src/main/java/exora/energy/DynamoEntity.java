package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class DynamoEntity extends BlockEntity implements CrankReceiver, IEnergyStorage {
    private static final int CAPACITY = 256;
    private static final int PER_STROKE = 32;
    public static final int TRANSFER = 16;
    private int stored;
    private long nextStroke;
    private long lastExport = Long.MIN_VALUE;
    private int exported;

    public DynamoEntity(BlockPos pos, BlockState state) {
        super(WorkshopGrid.DYNAMO_ENTITY.get(), pos, state);
    }

    @Override
    public boolean acceptsCrank(Direction port) { return port == getBlockState().getValue(DynamoBlock.FACING); }

    boolean exportsTo(Direction port) { return port != null && acceptsCrank(port.getOpposite()); }

    @Override
    public boolean crank(Direction port, Player operator) {
        if (!(level instanceof ServerLevel server) || operator.isSpectator() || !acceptsCrank(port)
                || stored == CAPACITY || server.getGameTime() < nextStroke) return false;
        stored = Math.min(CAPACITY, stored + PER_STROKE);
        nextStroke = server.getGameTime() + 4;
        setChanged();
        return true;
    }

    @Override
    public Component status() { return Component.translatable("grid.exora.dynamo", stored, CAPACITY); }

    @Override
    public int extractEnergy(int requested, boolean simulate) {
        if (!(level instanceof ServerLevel server) || isRemoved() || requested <= 0) return 0;
        long now = server.getGameTime();
        int allowance = TRANSFER - (lastExport == now ? exported : 0);
        int accepted = Math.min(Math.min(requested, stored), allowance);
        if (!simulate && accepted > 0) {
            if (lastExport != now) exported = 0;
            lastExport = now;
            exported += accepted;
            stored -= accepted;
            setChanged();
        }
        return accepted;
    }

    @Override public int getEnergyStored() { return stored; }
    @Override public int getMaxEnergyStored() { return CAPACITY; }
    @Override public boolean canExtract() { return true; }
    @Override public boolean canReceive() { return false; }
    @Override public int receiveEnergy(int requested, boolean simulate) { return 0; }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stored = Mth.clamp(tag.getInt("Charge"), 0, CAPACITY);
        nextStroke = tag.getLong("NextStroke");
        lastExport = tag.contains("LastExport") ? tag.getLong("LastExport") : Long.MIN_VALUE;
        exported = Mth.clamp(tag.getInt("Exported"), 0, TRANSFER);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Charge", stored);
        tag.putLong("NextStroke", nextStroke);
        tag.putLong("LastExport", lastExport);
        tag.putInt("Exported", exported);
    }
}
