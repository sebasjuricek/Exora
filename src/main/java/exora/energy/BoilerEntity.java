package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Fires fuel under a water tank and builds steam. Water arrives by bucket or by pipe; steam leaves
 * through a fitting or a relief valve. Every conversion needs both water and steam space, so a
 * stalled boiler keeps its fuel instead of wasting it.
 */
public final class BoilerEntity extends BlockEntity implements SteamSource, PipeEndpoint, WorldlyContainer {
    public static final int WATER_CAPACITY = 4000;
    public static final int STEAM_CAPACITY = 2000;
    public static final int WATER_PER_TICK = 5;
    public static final int STEAM_PER_TICK = 20;
    private static final int[] FUEL_SLOT = {0};
    private static final int[] NO_SLOTS = {};

    private final FluidTank water = new FluidTank(WATER_CAPACITY, stack -> stack.getFluid() == net.minecraft.world.level.material.Fluids.WATER) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private int steam;
    private int burnTime;
    private int totalBurn;
    private ItemStack fuelStack = ItemStack.EMPTY;

    public BoilerEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.BOILER_ENTITY.get(), pos, state);
    }

    public int steam() {
        return steam;
    }

    public int waterAmount() {
        return water.getFluidAmount();
    }

    public int burnTime() {
        return burnTime;
    }

    public boolean isHot() {
        return burnTime > 0;
    }

    public int addWater(int amount) {
        return water.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, amount),
                IFluidHandler.FluidAction.EXECUTE);
    }

    /** One bucket's worth of water in millibuckets. */
    public static int bucketAmount() {
        return 1000;
    }

    public boolean addFuel(ItemStack stack) {
        int ticks = GeneratorFuels.burnTicks(stack);
        if (ticks <= 0) return false;
        if (!fuelStack.isEmpty()) return false;
        fuelStack = stack.split(1);
        setChanged();
        return true;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        if (burnTime <= 0) startBurn();
        if (burnTime <= 0) {
            updateLit();
            return;
        }
        if (water.getFluidAmount() < WATER_PER_TICK || steam + STEAM_PER_TICK > STEAM_CAPACITY) {
            updateLit();
            return;
        }
        water.drain(WATER_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
        steam += STEAM_PER_TICK;
        burnTime--;
        setChanged();
        updateLit();
    }

    private void startBurn() {
        if (fuelStack.isEmpty()) return;
        int ticks = GeneratorFuels.burnTicks(fuelStack);
        if (ticks <= 0) {
            fuelStack = ItemStack.EMPTY;
            return;
        }
        totalBurn = ticks;
        burnTime = ticks;
        fuelStack.shrink(1);
        if (fuelStack.isEmpty()) fuelStack = ItemStack.EMPTY;
        setChanged();
    }

    private void updateLit() {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof BoilerBlock)) return;
        boolean lit = burnTime > 0;
        if (state.getValue(BoilerBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(BoilerBlock.LIT, lit), 3);
        }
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

    @Override
    public boolean connectsPipe(Direction side) {
        return true;
    }

    public IFluidHandler waterHandler() {
        return water;
    }

    // A single insert-only fuel slot so a hopper can stoke the boiler.
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? FUEL_SLOT : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.UP && GeneratorFuels.isFuel(stack) && fuelStack.isEmpty();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return fuelStack.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return fuelStack;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (GeneratorFuels.isFuel(stack)) {
            fuelStack = stack.split(1);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        fuelStack = ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", water.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Steam", steam);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("TotalBurn", totalBurn);
        if (!fuelStack.isEmpty()) tag.put("Fuel", fuelStack.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water.readFromNBT(registries, tag.getCompound("Water"));
        steam = tag.getInt("Steam");
        burnTime = tag.getInt("BurnTime");
        totalBurn = tag.getInt("TotalBurn");
        fuelStack = tag.contains("Fuel") ? ItemStack.parseOptional(registries, tag.getCompound("Fuel")) : ItemStack.EMPTY;
    }

    public ItemStack fuelStack() {
        return fuelStack;
    }

    public int totalBurn() {
        return totalBurn;
    }
}
