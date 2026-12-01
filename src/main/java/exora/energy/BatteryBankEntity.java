package exora.energy;

import exora.core.machine.AbstractMachineEntity;
import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import exora.equipment.Chargeable;
import exora.equipment.ItemCharge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A stationary reserve for the whole room. Four cell slots move charge between the bank and the
 * portable packs a player carries; the mode button chooses which direction they move.
 */
public final class BatteryBankEntity extends AbstractMachineEntity {
    public static final int CELLS = 4;
    public static final int CAPACITY = 32000;
    public static final int LINE = 64;
    public static final int IFACE = 16;
    public static final int TOGGLE_MODE = 0;

    private boolean charging = true;

    public BatteryBankEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.BATTERY_BANK_ENTITY.get(), pos, state, MachineKinds.BATTERY_BANK, CAPACITY, LINE, LINE);
    }

    public boolean isCharging() {
        return charging;
    }

    @Override
    protected void tickMachine() {
        int budget = LINE;
        for (int slot = 0; slot < CELLS && budget > 0; slot++) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof Chargeable)) continue;
            budget -= charging ? chargeCell(stack, budget) : drainCell(stack, budget);
        }
    }

    private int chargeCell(ItemStack stack, int budget) {
        int room = ItemCharge.capacity(stack) - ItemCharge.energy(stack);
        if (room <= 0) return 0;
        int taken = energy().drainInternal(Math.min(Math.min(budget, room), IFACE));
        if (taken <= 0) return 0;
        int accepted = ItemCharge.insert(stack, taken);
        if (accepted < taken) energy().insertInternal(taken - accepted);
        setChanged();
        return accepted;
    }

    private int drainCell(ItemStack stack, int budget) {
        int available = Math.min(Math.min(budget, ItemCharge.energy(stack)), IFACE);
        if (available <= 0) return 0;
        int taken = ItemCharge.extract(stack, available);
        int stored = energy().insertInternal(taken);
        if (stored < taken) ItemCharge.insert(stack, taken - stored);
        setChanged();
        return stored;
    }

    @Override
    public void runAction(Player player, int id) {
        if (id == TOGGLE_MODE) {
            charging = !charging;
            setChanged();
        }
    }

    @Override
    protected MachineStatus resolveStatus() {
        if (charging && energy().isEmpty()) return MachineStatus.NO_POWER;
        for (int slot = 0; slot < CELLS; slot++) {
            if (!getItem(slot).isEmpty()) return MachineStatus.WORKING;
        }
        return energy().isFull() ? MachineStatus.COMPLETE : MachineStatus.READY;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return stack.getItem() instanceof Chargeable;
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("Charging", charging);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        charging = !tag.contains("Charging") || tag.getBoolean("Charging");
    }
}
