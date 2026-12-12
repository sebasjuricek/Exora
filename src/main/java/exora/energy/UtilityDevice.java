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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

abstract class UtilityDevice extends BlockEntity implements MenuProvider, MachineMenu.View {
    private final UtilityBlock.Kind kind;
    private int lastSignal;
    private boolean loading;

    final ItemStackHandler slots;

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
        if (level == null) return;
        int next = signal();
        if (next != lastSignal) {
            lastSignal = next;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    final void dropContents() {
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
