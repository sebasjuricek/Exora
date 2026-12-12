package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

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
    private final IFluidHandler inlet = water.port(true, this::isLive);
    private final IFluidHandler outlet = steam.port(false, this::canExport);
    private final IItemHandler fuelPort = new RangedWrapper(slots, 0, 1) {
        @Override public ItemStack extractItem(int slot, int count, boolean simulate) { return ItemStack.EMPTY; }
    };
    private int burn;
    private int steamExported;

    BoilerEntity(BlockPos pos, BlockState state) {
        super(SteamWorks.BOILER_ENTITY.get(), pos, state, 1);
    }

    private boolean isLive() { return level instanceof ServerLevel && !isRemoved(); }
    private boolean canExport() { return isLive() && !paused(); }

    IFluidHandler fluidPort(Direction side) {
        if (side == front().getOpposite()) return inlet;
        return side == Direction.UP ? outlet : null;
    }
    IItemHandler itemPort(Direction side) { return side == Direction.UP || side == front() ? fuelPort : null; }

    boolean addBucket() {
        if (!isLive() || water.space() < BUCKET) return false;
        water.move(BUCKET);
        return true;
    }

    @Override Status work(ServerLevel server) {
        if (paused()) {
            steamExported = 0;
            return Status.PAUSED;
        }
        if (FluidRoutes.onBatch(server, worldPosition))
            steamExported = steam.push(server, worldPosition, Direction.UP, STEAM_RATE * FluidRoutes.BATCH_TICKS);
        if (water.amount() < WATER_RATE) return Status.NO_WATER;
        if (steam.space() < STEAM_RATE) return Status.STEAM_FULL;
        if (burn == 0) {
            if (slots.getStackInSlot(0).isEmpty()) return Status.NO_FUEL;
            slots.extractItem(0, 1, false);
            burn = BURN_TICKS;
        }
        if (!MachineTank.exchange(IFluidHandler.FluidAction.EXECUTE, conversion)) return Status.STEAM_FULL;
        burn--;
        return Status.WORKING;
    }

    @Override public boolean control(int id) {
        if (id != 0 || !(level instanceof ServerLevel server) || steam.amount() == 0) return false;
        steam.move(-steam.amount());
        server.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                worldPosition.getZ() + 0.5, 7, 0.14, 0.09, 0.14, 0.03);
        server.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.45F, 1.1F);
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
