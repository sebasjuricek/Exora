package exora.energy;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class WaterStorageTankEntity extends SteamMachineEntity {
    public static final int CAPACITY = 8000;
    private static final int BUCKET = 1000;
    private static final int GAUGE_STEPS = 16;
    private final MachineTank water = new MachineTank(() -> Fluids.WATER, CAPACITY, this::markDirty);
    private final Map<Direction, IFluidHandler> inlets = new EnumMap<>(Direction.class);
    private final IFluidHandler outlet = water.sidedPort(false, this::live, () -> !paused());
    private int lastExport;
    private int gaugeStep;

    WaterStorageTankEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.WATER_TANK_ENTITY.get(), pos, state, 0);
        for (Direction side : Direction.Plane.HORIZONTAL)
            inlets.put(side, water.sidedPort(true, () -> live() && side == front().getOpposite(), () -> !paused()));
    }

    IFluidHandler fluidPort(Direction side) {
        if (side == front().getOpposite()) return inlets.get(side);
        return side == Direction.DOWN ? outlet : null;
    }

    boolean transferBucket(boolean filling) {
        if (!live() || water.busy() || (filling ? water.space() : water.amount()) < BUCKET)
            return false;
        water.move(filling ? BUCKET : -BUCKET);
        return true;
    }

    @Override Status work(ServerLevel server) {
        Status next = exportWater(server);
        int visible = visibleStep();
        if (gaugeStep != visible) {
            gaugeStep = visible;
            var state = getBlockState();
            server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
        return next;
    }

    private Status exportWater(ServerLevel server) {
        if (paused()) {
            lastExport = 0;
            return Status.PAUSED;
        }
        if (!FluidRoutes.onBatch(server, worldPosition)) return status == Status.PAUSED ? Status.IDLE : status;
        lastExport = water.push(server, worldPosition, Direction.DOWN, FluidRoutes.RATE);
        if (lastExport > 0) {
            if (server.getGameTime() % 32 < 4) pulse(server, ElectricalSound.SLUICE, .15f);
            return Status.WORKING;
        }
        if (water.amount() == 0) return Status.IDLE;
        var target = FluidRoutes.endpoint(server, worldPosition.below(), Direction.UP);
        var fallback = target == null || target.getTanks() < 1 || !target.isFluidValid(0, new FluidStack(Fluids.WATER, 1))
                ? Status.NO_OUTLET : Status.OUTPUT_BLOCKED;
        return blocked(server, SteamWorks.WATER_PIPE.get(), Direction.DOWN, fallback);
    }

    @Override int signal() { return water.amount() * 15 / CAPACITY; }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> water.amount();
            case 2 -> CAPACITY;
            case 7 -> lastExport;
            default -> 0;
        };
    }

    private int visibleStep() {
        return water.amount() == 0 ? 0 : Math.max(1, water.amount() * GAUGE_STEPS / CAPACITY);
    }

    public float displayedFill() { return gaugeStep / (float) GAUGE_STEPS; }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Water", water.amount());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.restore(tag.getInt("Water"));
        lastExport = 0;
        gaugeStep = visibleStep();
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.putInt("Gauge", visibleStep());
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        gaugeStep = Math.clamp(tag.getInt("Gauge"), 0, GAUGE_STEPS);
    }

    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
