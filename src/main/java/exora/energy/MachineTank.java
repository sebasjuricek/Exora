package exora.energy;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Fixed-media tank. Internal conversions and external sided access share one balance. */
final class MachineTank {
    private final Supplier<? extends Fluid> fluid;
    private final int capacity;
    private final Runnable changed;
    private int amount;
    private boolean pushing;

    MachineTank(Supplier<? extends Fluid> fluid, int capacity, Runnable changed) {
        this.fluid = fluid;
        this.capacity = capacity;
        this.changed = changed;
    }

    int amount() { return amount; }
    int space() { return capacity - amount; }
    void restore(int value) { amount = Math.clamp(value, 0, capacity); }
    void move(int delta) {
        if (delta == 0) return;
        amount = Math.clamp(amount + delta, 0, capacity);
        changed.run();
    }

    int push(ServerLevel server, BlockPos pos, Direction side, int maximum) {
        if (amount == 0 || pushing) return 0;
        pushing = true;
        try {
            int moved = FluidRoutes.accept(server, pos, side, fluid.get(), Math.min(maximum, amount), FluidAction.EXECUTE);
            move(-moved);
            return moved;
        } finally {
            pushing = false;
        }
    }

    IFluidHandler port(boolean inlet, BooleanSupplier enabled) { return new Port(inlet, enabled); }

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
            if (!inlet || !enabled.getAsBoolean() || stack.isEmpty() || !isFluidValid(0, stack)) return 0;
            int filled = Math.min(stack.getAmount(), space());
            if (action.execute()) move(filled);
            return filled;
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            return isFluidValid(0, stack) ? drain(stack.getAmount(), action) : FluidStack.EMPTY;
        }
        @Override public FluidStack drain(int maximum, FluidAction action) {
            if (inlet || pushing || !enabled.getAsBoolean() || maximum <= 0 || amount == 0) return FluidStack.EMPTY;
            int drained = Math.min(maximum, amount);
            if (action.execute()) move(-drained);
            return new FluidStack(fluid.get(), drained);
        }
    }
}
