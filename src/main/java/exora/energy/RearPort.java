package exora.energy;

import exora.core.LoadedBlocks;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Keep cached external handles tied to their original terminal. During a push/pull the
 * machine uses its private storage, so a peer cannot spend the same allowance recursively. */
public final class RearPort {
    private final BlockEntity owner;
    private final IEnergyStorage storage;
    private Terminal terminal;
    private boolean busy;

    public RearPort(BlockEntity owner, IEnergyStorage storage) {
        this.owner = owner;
        this.storage = storage;
    }

    public IEnergyStorage get(Direction side) {
        if (side == null || side != rear()) return null;
        if (terminal == null || terminal.side != side) terminal = new Terminal(side);
        return terminal;
    }

    private Direction rear() {
        return owner.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
    }

    public void exchange(Runnable transfer) {
        if (busy) return;
        busy = true;
        try { transfer.run(); }
        finally { busy = false; }
    }

    private final class Terminal implements IEnergyStorage {
        private final Direction side;
        Terminal(Direction side) { this.side = side; }

        private boolean available() {
            return !busy && !owner.isRemoved() && owner.getLevel() instanceof ServerLevel level
                    && LoadedBlocks.loadedState(level, owner.getBlockPos()) != null
                    && level.getBlockEntity(owner.getBlockPos()) == owner && side == rear();
        }

        @Override public int receiveEnergy(int amount, boolean simulate) {
            return available() ? storage.receiveEnergy(amount, simulate) : 0;
        }
        @Override public int extractEnergy(int amount, boolean simulate) {
            return available() ? storage.extractEnergy(amount, simulate) : 0;
        }
        @Override public int getEnergyStored() { return storage.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return storage.getMaxEnergyStored(); }
        @Override public boolean canExtract() { return storage.canExtract(); }
        @Override public boolean canReceive() { return storage.canReceive(); }
    }
}
