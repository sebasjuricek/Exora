package exora.energy;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Exposes a tank for filling only, so a pipe can deliver water to a machine without draining it
 * again on the next tick.
 */
public final class FillOnlyFluidHandler implements IFluidHandler {
    private final IFluidHandler inner;

    public FillOnlyFluidHandler(IFluidHandler inner) {
        this.inner = inner;
    }

    @Override
    public int getTanks() {
        return inner.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return inner.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return inner.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return inner.isFluidValid(tank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return inner.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
