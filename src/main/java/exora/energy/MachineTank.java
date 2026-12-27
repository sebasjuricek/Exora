package exora.energy;

import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.function.IntSupplier;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Fixed-media tank. Internal conversions and external sided access share one balance. */
public final class MachineTank {
    private final Supplier<? extends Fluid> fluid;
    private final int capacity;
    private final Runnable changed;
    private int amount;
    private boolean pushing;
    private IntConsumer discharge;
    private long receivedAt = Long.MIN_VALUE;

    /** Only successful external movements count. Conversion and simulation never pulse a meter. */
    public void onDischarge(IntConsumer listener) { discharge = listener; }
    public boolean receivedSince(long tick) { return receivedAt >= tick; }

    private final int transferRate;
    private final LongSupplier clock;
    private long transferTick = Long.MIN_VALUE;
    private int transferred;
    private int currentWindow, lastWindow;
    private long window = Long.MIN_VALUE;

    public int lastSecond() {
        if (clock == null) return 0;
        long now = clock.getAsLong() / 20;
        return now == window ? lastWindow : now == window + 1 ? currentWindow : 0;
    }

    public MachineTank(Supplier<? extends Fluid> fluid, int capacity, Runnable changed) {
        this(fluid, capacity, Integer.MAX_VALUE, null, changed);
    }

    /** Rate limits cover all external faces and automatic pushes together. Internal production is separate. */
    public MachineTank(Supplier<? extends Fluid> fluid, int capacity, int transferRate, LongSupplier clock, Runnable changed) {
        if (capacity <= 0 || transferRate <= 0 || (clock == null && transferRate != Integer.MAX_VALUE))
            throw new IllegalArgumentException("Invalid tank rating");
        this.transferRate = transferRate;
        this.clock = clock;
        this.fluid = fluid;
        this.capacity = capacity;
        this.changed = changed;
    }

    private int available() {
        if (clock == null) return Integer.MAX_VALUE;
        long now = clock.getAsLong();
        if (now != transferTick) {
            transferTick = now;
            transferred = 0;
        }
        return transferRate - transferred;
    }

    private void transfer(int delta) {
        if (clock != null) {
            if (delta > 0) receivedAt = clock.getAsLong();
            transferred += Math.abs(delta);
            long now = clock.getAsLong() / 20;
            if (window != now) {
                lastWindow = now == window + 1 ? currentWindow : 0;
                currentWindow = 0;
                window = now;
            }
            currentWindow += Math.abs(delta);
        }
        move(delta);
        if (delta < 0 && discharge != null) discharge.accept(-delta);
    }

    public int amount() { return amount; }
    public int space() { return capacity - amount; }
    public void restore(int value) { amount = Math.clamp(value, 0, capacity); }
    boolean busy() { return pushing; }

    void move(int delta) {
        if (delta == 0) return;
        amount = Math.clamp((long) amount + delta, 0, capacity);
        changed.run();
    }

    /** Fixed, controller-owned tanks only. Validate a whole conversion before publishing any change. */
    public record Change(MachineTank tank, int delta) {}

    public static boolean exchange(FluidAction action, Change... changes) {
        for (int i = 0; i < changes.length; i++) {
            Change change = changes[i];
            MachineTank tank = change.tank;
            if (tank.pushing || change.delta < -tank.amount || change.delta > tank.space()) return false;
            for (int j = 0; j < i; j++) if (changes[j].tank == tank) return false;
        }
        if (action.execute()) {
            for (Change change : changes) change.tank.amount += change.delta;
            for (Change change : changes) if (change.delta != 0) change.tank.changed.run();
        }
        return true;
    }

    public int push(ServerLevel server, BlockPos pos, Direction side, int maximum) {
        maximum = Math.min(maximum, available());
        if (maximum <= 0 || amount == 0 || pushing) return 0;
        pushing = true;
        try {
            int offer = Math.min(maximum, amount);
            if (clock != null) offer = FluidRoutes.accept(server, pos, side, fluid.get(), offer, FluidAction.SIMULATE);
            if (offer <= 0) return 0;
            int moved = FluidRoutes.accept(server, pos, side, fluid.get(), offer, FluidAction.EXECUTE);
            transfer(-moved);
            return moved;
        } finally {
            pushing = false;
        }
    }

    /** Reserve the inlet while calling an adjacent provider. Return any anomalous receipt to the owner intact. */
    public FluidStack pull(IFluidHandler source, int maximum, BooleanSupplier valid) {
        int bound = Math.min(Math.min(space(), available()), maximum);
        if (bound <= 0 || pushing || source == null) return FluidStack.EMPTY;
        pushing = true;
        try {
            var request = new FluidStack(fluid.get(), bound);
            var expected = source.drain(request.copy(), FluidAction.SIMULATE);
            if (!FluidStack.isSameFluidSameComponents(request, expected) || expected.isEmpty() || !valid.getAsBoolean())
                return FluidStack.EMPTY;
            int offer = Math.min(bound, expected.getAmount());
            var actual = source.drain(request.copyWithAmount(offer), FluidAction.EXECUTE);
            if (actual.isEmpty()) return FluidStack.EMPTY;
            if (!FluidStack.isSameFluidSameComponents(request, actual) || actual.getAmount() > offer)
                return actual.copy();
            transfer(actual.getAmount());
            return FluidStack.EMPTY;
        } finally {
            pushing = false;
        }
    }

    public IFluidHandler port(boolean inlet, BooleanSupplier enabled) { return port(inlet, enabled, () -> 0); }
    public IFluidHandler port(boolean inlet, BooleanSupplier enabled, IntSupplier floor) {
        return new Port(inlet, enabled, floor, () -> true);
    }

    /** A retired sided view must not keep reporting the previous vessel's contents. */
    IFluidHandler sidedPort(boolean inlet, BooleanSupplier attached, BooleanSupplier enabled) {
        return new Port(inlet, () -> attached.getAsBoolean() && enabled.getAsBoolean(), () -> 0, attached);
    }

    private final class Port implements IFluidHandler {
        private final boolean inlet;
        private final BooleanSupplier enabled;

        private final IntSupplier floor;
        private final BooleanSupplier attached;

        private Port(boolean inlet, BooleanSupplier enabled, IntSupplier floor, BooleanSupplier attached) {
            this.attached = attached;
            this.floor = floor;
            this.inlet = inlet;
            this.enabled = enabled;
        }

        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) {
            return tank == 0 && attached.getAsBoolean() ? new FluidStack(fluid.get(), amount) : FluidStack.EMPTY;
        }
        @Override public int getTankCapacity(int tank) { return tank == 0 && attached.getAsBoolean() ? capacity : 0; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && attached.getAsBoolean() && stack.getFluid() == fluid.get() && stack.getComponentsPatch().isEmpty();
        }
        @Override public int fill(FluidStack stack, FluidAction action) {
            if (!inlet || pushing || !enabled.getAsBoolean() || stack.isEmpty() || !isFluidValid(0, stack)) return 0;
            int filled = Math.min(stack.getAmount(), Math.min(space(), available()));
            if (action.execute()) transfer(filled);
            return filled;
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            return isFluidValid(0, stack) ? drain(stack.getAmount(), action) : FluidStack.EMPTY;
        }
        @Override public FluidStack drain(int maximum, FluidAction action) {
            if (inlet || pushing || !enabled.getAsBoolean() || maximum <= 0 || amount == 0) return FluidStack.EMPTY;
            int drained = Math.min(maximum, Math.min(available(), Math.max(0, amount - floor.getAsInt())));
            if (drained == 0) return FluidStack.EMPTY;
            if (action.execute()) transfer(-drained);
            return new FluidStack(fluid.get(), drained);
        }
    }
}
