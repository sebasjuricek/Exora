package exora.equipment;

import java.util.function.IntSupplier;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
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

    @Override public int receiveEnergy(int amount, boolean simulate) { return move(amount, simulate, true, false); }
    @Override public int extractEnergy(int amount, boolean simulate) { return move(amount, simulate, false, false); }

    int socket(int amount, boolean simulate, boolean charging) {
        return move(amount, simulate, charging, true);
    }

    private int move(int amount, boolean simulate, boolean charging, boolean socket) {
        if (amount <= 0 || stack.getCount() != 1) return 0;
        int stored = getEnergyStored();
        int moved = Math.min(amount, charging ? getMaxEnergyStored() - stored : Math.min(stored, output));
        if (moved <= 0) return 0;

        // The tick allowance travels with the pack through hopper moves and capability reacquisition.
        // Extraction consumes twice as much of the common duty cycle as charging.
        if (socket || stack.is(ElectricalEquipment.PACK_II.get()) || stack.is(ElectricalEquipment.CELL_II.get())) {
            var server = ServerLifecycleHooks.getCurrentServer();
            long epoch = server == null ? 0 : server.overworld().getGameTime() << 8;
            long window = stack.getOrDefault(ElectricalEquipment.TRANSFER.get(), 0L);
            int spent = (window & ~255L) == epoch ? (int)(window & 255) : 0;
            int weight = charging ? 1 : 2;
            moved = Math.min(moved, Math.max(0, (socket ? exora.energy.ChargingDockEntity.RATE : 2 * output) - spent) / weight);
            if (!simulate && moved > 0)
                stack.set(ElectricalEquipment.TRANSFER.get(), epoch | (spent + moved * weight));
        }
        if (!simulate && moved > 0) stack.set(ElectricalEquipment.CHARGE.get(), stored + (charging ? moved : -moved));
        return moved;
    }
}
