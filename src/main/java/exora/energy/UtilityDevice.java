package exora.energy;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

abstract class UtilityDevice extends BlockEntity implements MenuProvider, MachineMenu.View {
    private final UtilityBlock.Kind kind;
    private int lastSignal;
    private boolean loading;

    final MachineInventory slots;
    private boolean busy;
    private boolean deferredDrop;
    private boolean dropped;

    final boolean settling() { return busy; }

    private void finishExchange() {
        busy = false;
        if (deferredDrop) dropContents();
    }

    final boolean live() {
        return !isRemoved() && level instanceof ServerLevel server
                && LoadedBlocks.loadedState(server, worldPosition) != null
                && server.shouldTickBlocksAt(ChunkPos.asLong(worldPosition))
                && server.getBlockEntity(worldPosition) == this;
    }

    @Override public final boolean accessible(Player player) {
        return !busy && live() && player.level() == level && player.isAlive() && !player.isSpectator()
                && level.mayInteract(player, worldPosition) && player.canInteractWithBlock(worldPosition, 4);
    }

    @Override public final boolean slotUnlocked(int slot) { return !busy && !isRemoved(); }

    // Hold both terminals and the trays until accepted FE has been debited. A peer can
    // change redstone or call back through a second capability during receiveEnergy.
    final void exchange(Runnable action) {
        if (busy || !live()) return;
        busy = true;
        try { action.run(); }
        finally { finishExchange(); }
    }

    final IEnergyStorage guarded(IEnergyStorage terminal, java.util.function.BooleanSupplier aligned) {
        if (terminal == null) return null;
        return new IEnergyStorage() {
            private boolean available() { return !busy && live() && aligned.getAsBoolean(); }
            private int move(int amount, boolean simulate, boolean receive) {
                if (amount <= 0 || !available() || paused()) return 0;
                busy = true;
                try {
                    return receive ? terminal.receiveEnergy(amount, simulate) : terminal.extractEnergy(amount, simulate);
                } finally { finishExchange(); }
            }
            @Override public int receiveEnergy(int amount, boolean simulate) { return move(amount, simulate, true); }
            @Override public int extractEnergy(int amount, boolean simulate) { return move(amount, simulate, false); }
            @Override public int getEnergyStored() { return available() ? terminal.getEnergyStored() : 0; }
            @Override public int getMaxEnergyStored() { return available() ? terminal.getMaxEnergyStored() : 0; }
            @Override public boolean canExtract() { return available() && terminal.canExtract(); }
            @Override public boolean canReceive() { return available() && terminal.canReceive(); }
        };
    }

    // Carry the setting observed by the viewer in the upper bits of a vanilla button.
    @Override public final boolean control(Player player, int action) {
        int id = action & 3;
        return accessible(player) && action >>> 2 == setting(id) && control(id);
    }

    abstract int setting(int id);

    UtilityDevice(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotLimit) {
        super(type, pos, state);
        kind = ((UtilityBlock) state.getBlock()).kind();
        slots = new MachineInventory(kind.layout().slots()) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(stack); }
            @Override public int getSlotLimit(int slot) { return slotLimit; }
            @Override protected void onContentsChanged(int slot) { if (!loading) inventoryChanged(); }
        };
    }

    abstract boolean accepts(ItemStack stack);
    abstract void run(ServerLevel server);
    int signal() { return 0; }
    final boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }

    void inventoryChanged() {
        setChanged();
        updateSignal();
    }

    final void updateSignal() {
        if (level == null || isRemoved() || dropped) return;
        int next = signal();
        if (next != lastSignal) {
            lastSignal = next;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    final void dropContents() {
        if (dropped) return;
        // A receiver may remove this block while accepting an offer. The pack
        // belongs to the dock until the synchronous debit has finished.
        if (busy) {
            deferredDrop = true;
            return;
        }
        dropped = true;
        for (int i = 0; i < slots.getSlots(); i++) {
            ItemStack item = slots.getStackInSlot(i);
            if (!item.isEmpty())
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), item.copy());
        }
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(UtilityBlocks.menuType(kind), id, inventory, kind.layout(), this, slots, this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        try { slots.deserializeNBT(registries, tag.getCompound("Inventory")); }
        finally { loading = false; }
    }
}
