package exora.energy;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Exposes a tank for draining only, so a pipe can take a pump's output without filling it back.
 */
public final class DrainOnlyFluidHandler implements IFluidHandler {
    private final IFluidHandler inner;

    public DrainOnlyFluidHandler(IFluidHandler inner) {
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
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return inner.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return inner.drain(maxDrain, action);
    }
}
