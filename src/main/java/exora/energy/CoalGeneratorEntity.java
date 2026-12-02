package exora.energy;

import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public final class CoalGeneratorEntity extends BlockEntity implements PowerProducer {
    public static final int RATE = 24;
    public static final int CAPACITY = 2400;
    public static final int FUEL = 0;
    public static final int ASH = 1;

    private final PowerBuffer reserve = new PowerBuffer(CAPACITY, 0, RATE,
            () -> level == null ? 0L : level.getGameTime(), this::reserveChanged);
    private final IEnergyStorage readOnlyPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return false; }
    };
    private final ItemStackHandler slots = new ItemStackHandler(2) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == FUEL && GeneratorFuels.isFuel(stack); }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final IItemHandler feedPort = new RangedWrapper(slots, FUEL, FUEL + 1) {
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
    };
    private final IItemHandler ashPort = new RangedWrapper(slots, ASH, ASH + 1) {
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
    };

    private int burnTime;
    private int totalBurn;
    private boolean ashPending;
    private boolean oversized;
    private int lastSignal;

    public CoalGeneratorEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.GENERATOR_ENTITY.get(), pos, state); }

    IEnergyStorage port(Direction side) { return readOnlyPort; }
    public ItemStackHandler slots() { return slots; }
    public IItemHandler feedPort() { return feedPort; }
    public IItemHandler ashPort() { return ashPort; }

    public void tick(ServerLevel server) {
        boolean burning = false;
        if (ashPending) settleAsh();
        if (burnTime > 0) {
            if (!paused() && stored() < CAPACITY) {
                burnTime--;
                reserve.addGenerated(RATE);
                burning = true;
                if (burnTime == 0) {
                    ashPending = true;
                    settleAsh();
                }
            }
        } else if (!paused() && !ashPending && stored() < CAPACITY && startBurn()) {
            burning = true;
        }
        BlockState state = getBlockState();
        if (state.getValue(CoalGeneratorBlock.LIT) != burning)
            server.setBlock(worldPosition, state.setValue(CoalGeneratorBlock.LIT, burning), Block.UPDATE_CLIENTS);
        if (stored() > 0) LocalPowerGrid.scheduleProducer(server, worldPosition);
    }

    private boolean startBurn() {
        int ticks = GeneratorFuels.burnTicks(slots.getStackInSlot(FUEL));
        if (ticks <= 0 || !hasAshRoom()) return false;
        slots.extractItem(FUEL, 1, false);
        totalBurn = ticks;
        burnTime = ticks;
        setChanged();
        return true;
    }

    private boolean settleAsh() {
        if (!ashPending) return true;
        ItemStack ash = new ItemStack(ElectricalMaterials.ASH.get());
        ItemStack current = slots.getStackInSlot(ASH);
        if (current.isEmpty()) slots.setStackInSlot(ASH, ash);
        else if (ItemStack.isSameItemSameComponents(current, ash) && current.getCount() < current.getMaxStackSize()) current.grow(1);
        else return false;
        ashPending = false;
        setChanged();
        return true;
    }

    private boolean hasAshRoom() {
        ItemStack current = slots.getStackInSlot(ASH);
        return current.isEmpty() || (current.is(ElectricalMaterials.ASH.get()) && current.getCount() < current.getMaxStackSize());
    }

    private boolean paused() { return level != null && level.hasNeighborSignal(worldPosition); }

    private void reserveChanged() {
        setChanged();
        int signal = signal();
        if (level instanceof ServerLevel server && signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void pushPower(ServerLevel server) {
        int budget = reserve.extractEnergy(RATE, true);
        if (budget <= 0) return;
        int delivered = 0;
        for (Direction side : Direction.values()) {
            if (budget <= 0) break;
            IEnergyStorage receiver = LocalPowerGrid.endpoint(server, worldPosition.relative(side), side.getOpposite());
            if (receiver == null || !receiver.canReceive()) continue;
            int offered = receiver.receiveEnergy(budget, true);
            if (offered <= 0) continue;
            int accepted = receiver.receiveEnergy(offered, false);
            int moved = reserve.extractEnergy(accepted, false);
            delivered += moved;
            budget -= moved;
        }
        oversized = delivered == 0 && stored() > 0;
        if (oversized) {
            oversized = false;
            for (Direction side : Direction.values()) {
                if (LocalPowerGrid.exceedsLimit(server, worldPosition.relative(side))) {
                    oversized = true;
                    break;
                }
            }
        }
    }

    public GeneratorCondition condition() {
        if (paused()) return GeneratorCondition.PAUSED;
        if (ashPending) return hasAshRoom() ? GeneratorCondition.READY : GeneratorCondition.ASH_BLOCKED;
        if (burnTime > 0) return stored() >= CAPACITY ? GeneratorCondition.RESERVE_FULL : GeneratorCondition.BURNING;
        if (oversized) return GeneratorCondition.CIRCUIT_LIMIT;
        if (stored() >= CAPACITY) return GeneratorCondition.RESERVE_FULL;
        if (slots.getStackInSlot(FUEL).isEmpty()) {
            return stored() > 0 ? GeneratorCondition.READY
                    : slots.getStackInSlot(ASH).isEmpty() ? GeneratorCondition.EMPTY : GeneratorCondition.OUTPUT;
        }
        return hasAshRoom() ? GeneratorCondition.READY : GeneratorCondition.ASH_BLOCKED;
    }

    public int burnTime() { return burnTime; }
    public int totalBurn() { return totalBurn; }
    public int stored() { return reserve.getEnergyStored(); }
    public int signal() { return stored() * 15 / CAPACITY; }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++) drop(slots.getStackInSlot(slot));
        if (ashPending) drop(new ItemStack(ElectricalMaterials.ASH.get()));
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Energy", stored());
        tag.putInt("BurnTime", burnTime);
        tag.putInt("TotalBurn", totalBurn);
        tag.putBoolean("AshPending", ashPending);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        slots.deserializeNBT(registries, tag.getCompound("Inventory"));
        reserve.restore(tag.getInt("Energy"));
        burnTime = Math.max(0, tag.getInt("BurnTime"));
        totalBurn = Math.max(0, tag.getInt("TotalBurn"));
        if (burnTime > totalBurn) burnTime = totalBurn;
        ashPending = tag.getBoolean("AshPending");
        lastSignal = signal();
    }
}