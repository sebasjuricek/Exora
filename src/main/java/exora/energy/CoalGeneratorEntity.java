package exora.energy;

import exora.core.machine.AbstractMachineEntity;
import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Burns solid fuel into a small electrical reserve. The burn only advances when the reserve has
 * room, so an idle generator never destroys the fuel it was given; the ash settles when a burn
 * finishes and blocks a new burn if it has nowhere to go.
 */
public final class CoalGeneratorEntity extends AbstractMachineEntity {
    public static final int FUEL = 0;
    public static final int ASH = 1;
    public static final int OUTPUT = 24;
    public static final int CAPACITY = 2400;

    private int burnTime;
    private int totalBurn;

    public CoalGeneratorEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.COAL_GENERATOR_ENTITY.get(), pos, state, MachineKinds.COAL_GENERATOR, CAPACITY, 0,
                OUTPUT);
    }

    @Override
    protected void tickMachine() {
        if (burnTime > 0) {
            if (energy().isFull()) return;
            burnTime--;
            energy().insertInternal(OUTPUT);
            setChanged();
            if (burnTime == 0) settleAsh();
            return;
        }
        startBurn();
    }

    private void startBurn() {
        ItemStack fuel = getItem(FUEL);
        int ticks = GeneratorFuels.burnTicks(fuel);
        if (ticks <= 0 || !hasRoomForAsh()) return;
        fuel.shrink(1);
        if (fuel.isEmpty()) setItem(FUEL, ItemStack.EMPTY);
        totalBurn = ticks;
        burnTime = ticks;
        setChanged();
    }

    private void settleAsh() {
        if (!hasRoomForAsh()) return;
        ItemStack ash = getItem(ASH);
        if (ash.isEmpty()) setItem(ASH, new ItemStack(ElectricalMaterials.ASH.get()));
        else {
            ash.grow(1);
            setChanged();
        }
    }

    private boolean hasRoomForAsh() {
        ItemStack ash = getItem(ASH);
        if (ash.isEmpty()) return true;
        return ash.is(ElectricalMaterials.ASH.get()) && ash.getCount() < ash.getMaxStackSize();
    }

    public int burnTime() {
        return burnTime;
    }

    @Override
    public int progress() {
        return totalBurn - burnTime;
    }

    @Override
    public int required() {
        return totalBurn;
    }

    @Override
    protected MachineStatus resolveStatus() {
        if (burnTime > 0) return energy().isFull() ? MachineStatus.OUTPUT_BLOCKED : MachineStatus.WORKING;
        ItemStack fuel = getItem(FUEL);
        if (fuel.isEmpty()) return MachineStatus.IDLE;
        if (!GeneratorFuels.isFuel(fuel)) return MachineStatus.INVALID_INPUT;
        if (!hasRoomForAsh()) return MachineStatus.OUTPUT_BLOCKED;
        return MachineStatus.READY;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return slot == FUEL && GeneratorFuels.isFuel(stack);
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("BurnTime", burnTime);
        tag.putInt("TotalBurn", totalBurn);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        burnTime = tag.getInt("BurnTime");
        totalBurn = tag.getInt("TotalBurn");
    }
}
