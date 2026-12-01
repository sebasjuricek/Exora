package exora.energy;

import exora.core.machine.AbstractMachineEntity;
import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import exora.equipment.Chargeable;
import exora.equipment.ItemCharge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Charges one portable pack or tool from the local line. The slot is a normal inventory slot, so a
 * hopper can feed it and a player can take the piece back at any time.
 */
public final class ChargingDockEntity extends AbstractMachineEntity {
    public static final int SLOT = 0;
    public static final int CAPACITY = 4000;
    public static final int LINE = 32;

    public ChargingDockEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.CHARGING_DOCK_ENTITY.get(), pos, state, MachineKinds.CHARGING_DOCK, CAPACITY, LINE, 0);
    }

    @Override
    protected void tickMachine() {
        ItemStack stack = getItem(SLOT);
        if (stack.isEmpty() || !(stack.getItem() instanceof Chargeable)) return;
        int room = ItemCharge.capacity(stack) - ItemCharge.energy(stack);
        if (room <= 0) return;
        int taken = energy().drainInternal(Math.min(room, LINE));
        if (taken <= 0) return;
        int accepted = ItemCharge.insert(stack, taken);
        if (accepted < taken) energy().insertInternal(taken - accepted);
        setChanged();
    }

    @Override
    protected MachineStatus resolveStatus() {
        ItemStack stack = getItem(SLOT);
        if (stack.isEmpty()) return MachineStatus.IDLE;
        if (!(stack.getItem() instanceof Chargeable)) return MachineStatus.INVALID_INPUT;
        if (ItemCharge.energy(stack) >= ItemCharge.capacity(stack)) return MachineStatus.COMPLETE;
        return energy().isEmpty() ? MachineStatus.NO_POWER : MachineStatus.WORKING;
    }

    @Override
    public int progress() {
        ItemStack stack = getItem(SLOT);
        return stack.getItem() instanceof Chargeable ? ItemCharge.energy(stack) : 0;
    }

    @Override
    public int required() {
        ItemStack stack = getItem(SLOT);
        return stack.getItem() instanceof Chargeable ? ItemCharge.capacity(stack) : 0;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return stack.getItem() instanceof Chargeable;
    }
}
