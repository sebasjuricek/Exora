package exora.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Fixed machine layouts own their slot count. Saved items keep their original slot IDs. */
public class MachineInventory extends ItemStackHandler {
    public MachineInventory(int slots) {
        super(slots);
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
