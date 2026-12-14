package exora.energy;

import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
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
    }

    public int amount() { return amount; }
    public int space() { return capacity - amount; }
    public void restore(int value) { amount = Math.clamp(value, 0, capacity); }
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
            int moved = FluidRoutes.accept(server, pos, side, fluid.get(), Math.min(maximum, amount), FluidAction.EXECUTE);
            transfer(-moved);
            return moved;
        } finally {
            pushing = false;
        }
    }

    public IFluidHandler port(boolean inlet, BooleanSupplier enabled) { return new Port(inlet, enabled); }

    private final class Port implements IFluidHandler {
        private final boolean inlet;
        private final BooleanSupplier enabled;

        private Port(boolean inlet, BooleanSupplier enabled) {
            this.inlet = inlet;
            this.enabled = enabled;
        }

        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) { return new FluidStack(fluid.get(), amount); }
        @Override public int getTankCapacity(int tank) { return capacity; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) {
            return stack.getFluid() == fluid.get() && stack.getComponentsPatch().isEmpty();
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
            int drained = Math.min(maximum, Math.min(available(), amount));
            if (drained == 0) return FluidStack.EMPTY;
            if (action.execute()) transfer(-drained);
            return new FluidStack(fluid.get(), drained);
        }
    }
}
