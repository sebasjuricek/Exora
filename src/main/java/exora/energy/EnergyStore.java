package exora.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * A bounded electrical buffer with explicit receive and extract limits. All Exora machines and
 * generators use this type so NeoForge energy, native transfers and the menu gauges all read the
 * same numbers.
 */
public final class EnergyStore implements IEnergyStorage {
    private final int capacity;
    private int maxReceive;
    private int maxExtract;
    private int energy;
    private Runnable changed = () -> {};

    public EnergyStore(int capacity) {
        this(capacity, capacity, capacity);
    }

    public EnergyStore(int capacity, int maxReceive, int maxExtract) {
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    public EnergyStore onChange(Runnable changed) {
        this.changed = changed;
        return this;
    }

    public void setLimits(int maxReceive, int maxExtract) {
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (toReceive <= 0 || !canReceive()) return 0;
        int accepted = Math.min(Math.min(toReceive, maxReceive), capacity - energy);
        if (accepted <= 0) return 0;
        if (!simulate) {
            energy += accepted;
            changed.run();
        }
        return accepted;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        if (toExtract <= 0 || !canExtract()) return 0;
        int taken = Math.min(Math.min(toExtract, maxExtract), energy);
        if (taken <= 0) return 0;
        if (!simulate) {
            energy -= taken;
            changed.run();
        }
        return taken;
    }

    @Override
    public int getEnergyStored() {
        return energy;
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }

    public int capacity() {
        return capacity;
    }

    /** Adds energy regardless of the receive limit; used by the machine that generates it. */
    public int insertInternal(int amount) {
        int accepted = Math.min(amount, capacity - energy);
        if (accepted > 0) {
            energy += accepted;
            changed.run();
        }
        return accepted;
    }

    /** Removes energy regardless of the extract limit; used by the machine that consumes it. */
    public int drainInternal(int amount) {
        int taken = Math.min(amount, energy);
        if (taken > 0) {
            energy -= taken;
            changed.run();
        }
        return taken;
    }

    public void setEnergy(int value) {
        energy = Math.max(0, Math.min(capacity, value));
        changed.run();
    }

    public boolean isFull() {
        return energy >= capacity;
    }

    public boolean isEmpty() {
        return energy <= 0;
    }
}
