package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A short buffered run. Water moves through the tank and steam through the counted buffer, so one
 * fitting chain can serve a pump, a boiler and an engine. Buffers are small on purpose: a pipe is a
 * route, not storage.
 */
public final class PipeEntity extends BlockEntity implements SteamSink, SteamSource, PipeEndpoint {
    public static final int WATER_CAPACITY = 500;
    public static final int STEAM_CAPACITY = 500;
    public static final int WATER_RATE = 100;
    public static final int STEAM_RATE = 20;

    private final FluidTank water = new FluidTank(WATER_CAPACITY, stack -> stack.getFluid() == Fluids.WATER) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private int steam;

    public PipeEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.PIPE_ENTITY.get(), pos, state);
    }

    @Override
    public boolean connectsPipe(Direction side) {
        return true;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        moveWater();
        moveSteam();
    }

    private void moveWater() {
        // Offer what the pipe holds first, then take from the line behind it.
        if (!water.isEmpty()) {
            int amount = Math.min(WATER_RATE, water.getFluidAmount());
            FluidStack offered = water.drain(amount, IFluidHandler.FluidAction.SIMULATE);
            for (Direction direction : Direction.values()) {
                if (offered.isEmpty()) break;
                IFluidHandler target = handler(direction);
                if (target == null) continue;
                int accepted = target.fill(offered, IFluidHandler.FluidAction.EXECUTE);
                if (accepted > 0) {
                    water.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    offered = offered.copyWithAmount(offered.getAmount() - accepted);
                }
            }
        }
        if (water.getFluidAmount() >= WATER_CAPACITY) return;
        for (Direction direction : Direction.values()) {
            IFluidHandler source = handler(direction);
            if (source == null) continue;
            FluidStack taken = source.drain(WATER_RATE, IFluidHandler.FluidAction.EXECUTE);
            if (!taken.isEmpty()) {
                water.fill(taken, IFluidHandler.FluidAction.EXECUTE);
                return;
            }
        }
    }

    private void moveSteam() {
        if (steam > 0) {
            int amount = Math.min(STEAM_RATE, steam);
            for (Direction direction : Direction.values()) {
                if (amount <= 0) break;
                if (!(level.getBlockEntity(worldPosition.relative(direction)) instanceof SteamSink sink)) continue;
                int accepted = sink.fillSteam(amount, false);
                steam -= accepted;
                amount -= accepted;
            }
        }
        if (steam >= STEAM_CAPACITY) return;
        for (Direction direction : Direction.values()) {
            if (!(level.getBlockEntity(worldPosition.relative(direction)) instanceof SteamSource source)) continue;
            int taken = source.drainSteam(Math.min(STEAM_RATE, STEAM_CAPACITY - steam), false);
            if (taken > 0) {
                steam += taken;
                return;
            }
        }
    }

    private IFluidHandler handler(Direction direction) {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(direction),
                direction.getOpposite());
    }

    @Override
    public int steamRoom() {
        return STEAM_CAPACITY - steam;
    }

    @Override
    public int fillSteam(int amount, boolean simulate) {
        int accepted = Math.min(amount, steamRoom());
        if (accepted <= 0) return 0;
        if (!simulate) {
            steam += accepted;
            setChanged();
        }
        return accepted;
    }

    @Override
    public int steamStored() {
        return steam;
    }

    @Override
    public int drainSteam(int amount, boolean simulate) {
        int taken = Math.min(amount, steam);
        if (taken <= 0) return 0;
        if (!simulate) {
            steam -= taken;
            setChanged();
        }
        return taken;
    }

    public IFluidHandler waterHandler() {
        return water;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", water.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Steam", steam);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.readFromNBT(registries, tag.getCompound("Water"));
        steam = tag.getInt("Steam");
    }
}
