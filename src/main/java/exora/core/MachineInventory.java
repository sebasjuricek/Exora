package exora.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Fixed machine layouts own their slot count. Saved items keep their original slot IDs. */
public class MachineInventory extends ItemStackHandler {
    public MachineInventory(int slots) {
        super(slots);
    }

    /** One way, fixed range. A cached capability must not revive a detached inventory. */
    public IItemHandler port(BlockEntity owner, int first, int end, boolean input) {
        return port(owner, first, end, input, () -> true);
    }

    public IItemHandler port(BlockEntity owner, int first, int end, boolean input,
            java.util.function.BooleanSupplier enabled) {
        java.util.Objects.checkFromToIndex(first, end, getSlots());
        return new IItemHandler() {
            private boolean available(int slot) {
                return slot >= 0 && slot < getSlots() && !owner.isRemoved()
                        && owner.getLevel() instanceof ServerLevel server
                        && LoadedBlocks.loadedState(server, owner.getBlockPos()) != null
                        && server.getBlockEntity(owner.getBlockPos()) == owner && enabled.getAsBoolean();
            }
            @Override public int getSlots() { return end - first; }
            @Override public int getSlotLimit(int slot) {
                return available(slot) ? MachineInventory.this.getSlotLimit(first + slot) : 0;
            }
            @Override public ItemStack getStackInSlot(int slot) {
                return available(slot) ? MachineInventory.this.getStackInSlot(first + slot).copy() : ItemStack.EMPTY;
            }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return input && available(slot) && MachineInventory.this.isItemValid(first + slot, stack);
            }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return input && available(slot) ? MachineInventory.this.insertItem(first + slot, stack, simulate) : stack;
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return !input && amount > 0 && available(slot)
                        ? MachineInventory.this.extractItem(first + slot, amount, simulate) : ItemStack.EMPTY;
            }
        };
    }

    @Override
    public final void deserializeNBT(HolderLookup.Provider registries, CompoundTag inventory) {
        // NeoForge normally resizes from NBT. That can invalidate an already constructed
        // port or menu, for example when upgrading a two-slot Phase A Electric Press.
        if (inventory.contains("Size", Tag.TAG_INT) && inventory.getInt("Size") != getSlots()) {
            inventory = inventory.copy();
            inventory.putInt("Size", getSlots());
        }
        super.deserializeNBT(registries, inventory);
    }
}
