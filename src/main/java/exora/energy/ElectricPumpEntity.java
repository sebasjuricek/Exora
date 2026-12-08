package exora.energy;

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
    private final MachineTank water = new MachineTank(() -> Fluids.WATER, CAPACITY, false,
            () -> level instanceof ServerLevel && !isRemoved() && !paused(), this::markDirty);
    private final PowerBuffer energy = new PowerBuffer(POWER_BATCH, POWER_BATCH, 0,
            () -> level == null ? 0L : level.getGameTime(), this::markDirty);
    private int moved;

    ElectricPumpEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.PUMP_ENTITY.get(), pos, state, 0);
    }

    IFluidHandler fluidPort(Direction side) { return side == Direction.UP ? water : null; }
    IEnergyStorage energyPort(Direction side) { return side == front().getOpposite() ? energy : null; }

    @Override Status work(ServerLevel server) {
        if (paused()) {
            moved = 0;
            return Status.PAUSED;
        }
        if (!FluidRoutes.onBatch(server, worldPosition)) return status;
        moved = 0;
        var intake = FluidRoutes.loaded(server, worldPosition.below());
        boolean source = intake != null && intake.getFluidState().isSource() && intake.getFluidState().is(Fluids.WATER);
        if (source && water.space() >= WATER_BATCH) {
            int missing = POWER_BATCH - energy.getEnergyStored();
            if (missing > 0) energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition,
                    front().getOpposite(), energy.receiveEnergy(missing, true)), false);
            if (energy.getEnergyStored() >= POWER_BATCH) {
                energy.spend(POWER_BATCH);
                water.move(WATER_BATCH);
            }
        }
        moved = water.push(server, worldPosition, Direction.UP, WATER_BATCH);
        if (moved > 0) return Status.WORKING;
        if (!source) return Status.NO_WATER;
        return water.amount() >= WATER_BATCH ? Status.NO_OUTLET : Status.NO_POWER;
    }

    @Override int signal() { return water.amount() * 15 / CAPACITY; }
    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> water.amount();
            case 2 -> CAPACITY;
            case 3 -> energy.getEnergyStored();
            case 4 -> POWER_BATCH;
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
