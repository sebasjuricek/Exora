package exora.equipment;

import java.util.function.IntSupplier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** A view over the stack, including changes to its service condition while the view is held. */
final class ItemCharge implements IEnergyStorage {
    private final ItemStack stack;
    private final IntSupplier capacity;
    private final int output;

    ItemCharge(ItemStack stack, IntSupplier capacity, int output) {
        this.stack = stack;
        this.capacity = capacity;
        this.output = output;
    }

    @Override public int getMaxEnergyStored() { return capacity.getAsInt(); }
    @Override public int getEnergyStored() {
        return Math.clamp(stack.getOrDefault(ElectricalEquipment.CHARGE.get(), 0), 0, getMaxEnergyStored());
    }
    @Override public boolean canExtract() { return output > 0; }
    @Override public boolean canReceive() { return true; }

    @Override public int receiveEnergy(int amount, boolean simulate) {
        int stored = getEnergyStored();
        int moved = stack.getCount() == 1 ? Math.clamp(amount, 0, getMaxEnergyStored() - stored) : 0;
        if (!simulate && moved > 0) stack.set(ElectricalEquipment.CHARGE.get(), stored + moved);
        return moved;
    }
    @Override public int extractEnergy(int amount, boolean simulate) {
        int stored = getEnergyStored();
        int moved = stack.getCount() == 1 ? Math.clamp(amount, 0, Math.min(stored, output)) : 0;
        if (!simulate && moved > 0) stack.set(ElectricalEquipment.CHARGE.get(), stored - moved);
        return moved;
    }
}
