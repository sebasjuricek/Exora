package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class ElectricPumpEntity extends SteamMachineEntity {
    public static final int CAPACITY = 400;
    public static final int WATER_BATCH = 100;
    public static final int POWER_BATCH = 8;
    private final MachineTank water = new MachineTank(() -> Fluids.WATER, CAPACITY, this::markDirty);
    private final IFluidHandler outlet = water.port(false,
            () -> level instanceof ServerLevel && !isRemoved() && !paused());
    private final PowerBuffer energy = new PowerBuffer(POWER_BATCH, POWER_BATCH, 0,
            () -> level == null ? 0L : level.getGameTime(), this::markDirty);
    private int drawn;
    private int moved;

    ElectricPumpEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.PUMP_ENTITY.get(), pos, state, 0);
    }

    IFluidHandler fluidPort(Direction side) { return side == Direction.UP ? outlet : null; }
    IEnergyStorage energyPort(Direction side) { return side == front().getOpposite() ? energy : null; }

    @Override Status work(ServerLevel server) {
        if (paused()) {
            drawn = moved = 0;
            return Status.PAUSED;
        }
        if (!FluidRoutes.onBatch(server, worldPosition)) return status;
        drawn = 0;
        var intake = loadedState(server, worldPosition.below());
        boolean source = intake != null && intake.getFluidState().isSource() && intake.getFluidState().is(Fluids.WATER);
        if (source && water.space() >= WATER_BATCH) {
            int missing = POWER_BATCH - energy.getEnergyStored();
            if (missing > 0) energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition,
                    front().getOpposite(), energy.receiveEnergy(missing, true)), false);
            if (energy.getEnergyStored() >= POWER_BATCH) {
                energy.spend(POWER_BATCH);
                water.move(WATER_BATCH);
                drawn = WATER_BATCH;
            }
        }
        moved = water.push(server, worldPosition, Direction.UP, WATER_BATCH);
        if (drawn > 0 || moved > 0) return Status.WORKING;
        if (!source) return Status.NO_WATER;
        if (water.amount() > 0) {
            return FluidRoutes.terminal(server, worldPosition.above(), Direction.DOWN, SteamWorks.WATER_PIPE.get())
                    ? Status.OUTPUT_BLOCKED : Status.NO_OUTLET;
        }
        return Status.NO_POWER;
    }

    @Override int signal() { return water.amount() * 15 / CAPACITY; }
    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> water.amount();
            case 2 -> CAPACITY;
            case 3 -> energy.getEnergyStored();
            case 4 -> POWER_BATCH;
            case 5 -> drawn;
            case 6 -> drawn > 0 ? POWER_BATCH : 0;
            case 7 -> moved;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Water", water.amount());
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.restore(tag.getInt("Water"));
        energy.restore(tag.getInt("Energy"));
    }
}
