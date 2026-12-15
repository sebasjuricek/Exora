package exora.energy;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import net.neoforged.neoforge.energy.IEnergyStorage;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** The only FE writer for a field generator, shared by cable dispatch and capability pulls. */
public final class FieldPower implements IEnergyStorage {
    public static final int RATE = 80;
    private final int rate;
    private final IntSupplier reserve;
    private final MachineTank fuel;
    private final LongSupplier clock;
    private final BooleanSupplier enabled;
    private final IntSupplier value;
    private final IntConsumer onDelivery;
    private long tick = Long.MIN_VALUE;
    private int spent, credit, phase;
    private boolean offering;

    public FieldPower(
            MachineTank fuel, LongSupplier clock, BooleanSupplier enabled, IntSupplier value, Runnable changed) {
        this(fuel, clock, enabled, value, before -> changed.run(), RATE, () -> 0);
    }
    public FieldPower(MachineTank fuel, LongSupplier clock, BooleanSupplier enabled, IntSupplier value,
            IntConsumer onDelivery, int rate, IntSupplier reserve) {
        this.reserve = reserve;
        this.rate = rate;
        this.fuel = fuel;
        this.clock = clock;
        this.enabled = enabled;
        this.value = value;
        this.onDelivery = onDelivery;
    }

    public int credit() { return credit; }
    public int phase() { return phase; }
    public void restore(int credit, int phase) {
        this.credit = credit;
        this.phase = phase;
    }
    public int delivered() { return tick == clock.getAsLong() ? spent : 0; }
    // A late capability pull can follow source dispatch. Keep its reading for the next panel sample only.
    public int recentOutput() { return tick >= clock.getAsLong() - 1 ? spent : 0; }
    public boolean busy() { return offering; }

    @Override
    public int getEnergyStored() {
        return credit + Math.max(0, fuel.amount() - reserve.getAsInt()) * value.getAsInt();
    }
    @Override
    public int getMaxEnergyStored() {
        return 4000 * value.getAsInt() + credit;
    }
    @Override
    public int receiveEnergy(int max, boolean simulate) {
        return 0;
    }
    @Override
    public boolean canReceive() {
        return false;
    }
    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public int extractEnergy(int max, boolean simulate) {
        if (offering || max <= 0 || !enabled.getAsBoolean()) return 0;
        int amount = Math.min(Math.min(max, rate - delivered()), getEnergyStored());
        if (!simulate && amount > 0) pay(amount);
        return amount;
    }

    public void send(IEnergyStorage target) {
        if (target == null || !target.canReceive()) return;
        int bound = extractEnergy(rate, true);
        if (bound == 0) return;
        offering = true;
        try {
            while (bound > 0) {
                int request = Math.clamp(target.receiveEnergy(bound, true), 0, bound);
                if (request == 0 || !enabled.getAsBoolean()) break;
                int actual = Math.clamp(target.receiveEnergy(request, false), 0, request);
                if (actual > 0) pay(actual);
                if (actual < request) break;
                bound -= actual;
            }
        } finally {
            offering = false;
        }
    }

    private void pay(int amount) {
        int price = value.getAsInt();
        int debit = Math.max(0, Math.ceilDiv(amount - credit, price));
        if (!MachineTank.exchange(EXECUTE, new MachineTank.Change(fuel, -debit)))
            throw new IllegalStateException("Fuel reservation lost");
        credit += debit * price - amount;
        spent = delivered() + amount;
        tick = clock.getAsLong();
        int before = phase;
        phase = (phase + amount) % 1600;
        onDelivery.accept(before);
    }
}
