package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Moves water from a pool into a tank and offers it to the line. It charges eight FE per hundred
 * millibuckets and only when the move is accepted, so a dry pool costs nothing.
 */
public final class PumpEntity extends BlockEntity implements PipeEndpoint, EnergyPort {
    public static final int CAPACITY = 1000;
    public static final int MOVE = 100;
    public static final int COST = 8;
    public static final int INTERVAL = 4;
    public static final int LINE = 32;

    private final FluidTank water = new FluidTank(CAPACITY, stack -> stack.getFluid() == Fluids.WATER) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final EnergyStore energy = new EnergyStore(1000, LINE, 0);
    private int ticks;
    private boolean source;

    public PumpEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.PUMP_ENTITY.get(), pos, state);
        energy.onChange(this::setChanged);
    }

    public EnergyStore store() {
        return energy;
    }

    public IFluidHandler waterHandler() {
        return water;
    }

    public int energyStored() {
        return energy.getEnergyStored();
    }

    public int energyCapacity() {
        return energy.getMaxEnergyStored();
    }

    public int waterAmount() {
        return water.getFluidAmount();
    }

    public boolean hasSource() {
        return source;
    }

    @Override
    public boolean connectsEnergy(Direction side) {
        return true;
    }

    @Override
    public boolean connectsPipe(Direction side) {
        return true;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        if (++ticks < INTERVAL) return;
        ticks = 0;
        source = detectSource();
        pushWater();
        if (source && energy.getEnergyStored() >= COST && water.getFluidAmount() + MOVE <= CAPACITY) {
            water.fill(new FluidStack(Fluids.WATER, MOVE), IFluidHandler.FluidAction.EXECUTE);
            energy.drainInternal(COST);
        }
    }

    private boolean detectSource() {
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = worldPosition.relative(direction);
            FluidState state = level.getFluidState(neighbour);
            if (state.is(Fluids.WATER) && state.isSource()) return true;
        }
        return false;
    }

    private void pushWater() {
        if (water.isEmpty()) return;
        FluidStack offered = water.drain(MOVE, IFluidHandler.FluidAction.SIMULATE);
        for (Direction direction : Direction.values()) {
            if (offered.isEmpty()) return;
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK,
                    worldPosition.relative(direction), direction.getOpposite());
            if (target == null) continue;
            int accepted = target.fill(offered, IFluidHandler.FluidAction.EXECUTE);
            if (accepted > 0) {
                water.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                offered = offered.copyWithAmount(offered.getAmount() - accepted);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", water.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.readFromNBT(registries, tag.getCompound("Water"));
        energy.setEnergy(tag.getInt("Energy"));
    }
}
