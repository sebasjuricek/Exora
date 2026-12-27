package exora.energy;

import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public final class BoilerEntity extends SteamMachineEntity {
    public static final int CAPACITY = 2000;
    public static final int WATER_RATE = 5;
    public static final int STEAM_RATE = 20;
    public static final int BURN_TICKS = 400;
    private static final int BUCKET = 1000;
    private final MachineTank water = new MachineTank(() -> Fluids.WATER, CAPACITY, this::markDirty);
    private final MachineTank steam = new MachineTank(SteamWorks.STEAM, CAPACITY, this::markDirty);
    private final MachineTank.Change[] conversion = {
            new MachineTank.Change(water, -WATER_RATE), new MachineTank.Change(steam, STEAM_RATE)
    };
    private final EnumMap<Direction, IFluidHandler> inlets = new EnumMap<>(Direction.class);
    private final EnumMap<Direction, IItemHandler> feeders = new EnumMap<>(Direction.class);
    private final IFluidHandler outlet = steam.port(false, () -> live() && !paused());
    private int burn;
    private int steamExported;
    private Status obstruction = Status.STEAM_FULL;

    BoilerEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.BOILER_ENTITY.get(), pos, state, 1);
    }

    IFluidHandler fluidPort(Direction side) {
        if (side == front().getOpposite())
            return inlets.computeIfAbsent(side, face -> water.port(true, () -> live() && face == front().getOpposite()));
        return side == Direction.UP ? outlet : null;
    }

    IItemHandler itemPort(Direction side) {
        if (side != Direction.UP && side != front()) return null;
        return feeders.computeIfAbsent(side, face -> slots.port(this, 0, 1, true,
                () -> face == Direction.UP || face == front()));
    }

    @Override int displaySample() { return step(water.amount(), CAPACITY) | step(steam.amount(), CAPACITY) << 4; }

    boolean addBucket() {
        if (!live() || water.space() < BUCKET) return false;
        water.move(BUCKET);
        return true;
    }

    @Override Status work(ServerLevel server) {
        if (paused()) {
            steamExported = 0;
            return Status.PAUSED;
        }
        if (FluidRoutes.onBatch(server, worldPosition)) {
            steamExported = steam.push(server, worldPosition, Direction.UP, STEAM_RATE * FluidRoutes.BATCH_TICKS);
            if (!live() || paused()) return Status.PAUSED;
            obstruction = steam.space() < STEAM_RATE && steamExported == 0
                    ? blocked(server, SteamWorks.STEAM_PIPE.get(), Status.STEAM_FULL) : Status.STEAM_FULL;
        }
        if (water.amount() < WATER_RATE) return Status.NO_WATER;
        if (steam.space() < STEAM_RATE) return obstruction;
        if (burn == 0) {
            if (!acceptsStock(slots.getStackInSlot(0))) return Status.NO_FUEL;
            slots.extractItem(0, 1, false);
            burn = BURN_TICKS;
            ElectricalSound.play(server, worldPosition, ElectricalSound.IGNITE, .42f);
        }
        if (!MachineTank.exchange(IFluidHandler.FluidAction.EXECUTE, conversion)) return Status.STEAM_FULL;
        burn--;
        return Status.WORKING;
    }

    @Override public boolean control(Player player, int id) {
        return accessible(player) && !player.isSpectator() && control(id);
    }

    @Override public boolean control(int id) {
        if (id != 0 || !(level instanceof ServerLevel server) || !live() || steam.busy() || steam.amount() == 0) return false;
        steam.move(-steam.amount());
        server.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                worldPosition.getZ() + 0.5, 7, 0.14, 0.09, 0.14, 0.03);
        ElectricalSound.play(server, worldPosition, ElectricalSound.VENT, .5f);
        return true;
    }

    @Override int signal() { return steam.amount() * 15 / CAPACITY; }
    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> water.amount();
            case 2 -> CAPACITY;
            case 3 -> steam.amount();
            case 4 -> CAPACITY;
            case 5 -> burn;
            case 6 -> BURN_TICKS;
            case 7 -> steamExported;
            default -> 0;
        };
    }

    @Override boolean acceptsStock(ItemStack stack) { return stack.is(Items.COAL) || stack.is(Items.CHARCOAL); }

    @Override void dropContents() {
        ItemStack stock = slots.getStackInSlot(0);
        if (!stock.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stock.copy());
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Water", water.amount());
        tag.putInt("Steam", steam.amount());
        tag.putInt("Burn", burn);
        tag.put("Fuel", slots.serializeNBT(registries));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.restore(tag.getInt("Water"));
        steam.restore(tag.getInt("Steam"));
        burn = Math.clamp(tag.getInt("Burn"), 0, BURN_TICKS);
        slots.deserializeNBT(registries, tag.getCompound("Fuel"));
    }
}
