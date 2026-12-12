package exora.energy;

import java.util.function.LongSupplier;
import net.neoforged.neoforge.energy.EnergyStorage;

/** A sided device's storage. Its shared rate allowance is renewed by the world's tick clock. */
public final class PowerBuffer extends EnergyStorage {
    private final LongSupplier clock;
    private final Runnable onChange;
    private final boolean sharedRate;
    private long tick = Long.MIN_VALUE;
    private int received;
    private int extracted;

    public PowerBuffer(int capacity, int receive, int extract, LongSupplier clock, Runnable onChange) {
        this(capacity, receive, extract, false, clock, onChange);
    }

    public PowerBuffer(int capacity, int receive, int extract, boolean sharedRate, LongSupplier clock, Runnable onChange) {
        super(capacity, receive, extract);
        if (capacity <= 0 || receive < 0 || extract < 0) throw new IllegalArgumentException("Invalid buffer rating");
        this.sharedRate = sharedRate;
        this.clock = clock;
        this.onChange = onChange;
    }

    private void refreshRate() {
        long now = clock.getAsLong();
        if (tick != now) {
            tick = now;
            received = 0;
            extracted = 0;
        }
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        refreshRate();
        int moved = super.receiveEnergy(Math.max(0, Math.min(amount, maxReceive - received - (sharedRate ? extracted : 0))), simulate);
        if (!simulate && moved > 0) {
            received += moved;
            onChange.run();
        }
        return moved;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        return extractEnergy(amount, simulate, maxExtract);
    }

    int extractEnergy(int amount, boolean simulate, int limit) {
        refreshRate();
        int allowance = Math.clamp(limit, 0, maxExtract) - extracted - (sharedRate ? received : 0);
        int moved = super.extractEnergy(Math.max(0, Math.min(amount, allowance)), simulate);
        if (!simulate && moved > 0) {
            extracted += moved;
            onChange.run();
        }
        return moved;
    }

    public void restore(int amount) {
        energy = Math.clamp(amount, 0, capacity);
    }

    public void addGenerated(int amount) {
        energy += Math.clamp(amount, 0, capacity - energy);
        onChange.run();
    }

    public int spend(int demand) {
        int used = Math.clamp(demand, 0, energy);
        if (used > 0) {
            energy -= used;
            onChange.run();
        }
        return used;
    }
}
