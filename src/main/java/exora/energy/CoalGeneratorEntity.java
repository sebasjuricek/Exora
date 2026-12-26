package exora.energy;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;

public final class CoalGeneratorEntity extends BlockEntity implements MenuProvider, LocalPowerGrid.Source {
    public static final int RATE = 24;
    public static final int CAPACITY = 2400;
    public static final int BURN_TICKS = 400;
    public enum Condition { NO_FUEL, BURNING, RESERVE_FULL, ASH_BLOCKED, PAUSED, NO_DESTINATION, CIRCUIT_LIMIT }

    private static final int FUEL = 0;
    private static final int ASH = 1;
    private final PowerBuffer reserve = new PowerBuffer(CAPACITY, 0, RATE,
            () -> level == null ? 0L : level.getGameTime(), this::reserveChanged);
    private final IEnergyStorage output = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) {
            int moved = !dispatching && paused() ? 0 : reserve.extractEnergy(amount, simulate);
            if (!simulate && moved > 0) {
                long tick = level.getGameTime();
                if (outputTick != tick) lastOutput = 0;
                outputTick = tick;
                lastOutput += moved;
            }
            return moved;
        }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canReceive() { return false; }
        @Override public boolean canExtract() { return true; }
    };
    private final MachineInventory slots = new MachineInventory(2) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == FUEL && (stack.is(Items.COAL) || stack.is(Items.CHARCOAL));
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final RearPort terminal = new RearPort(this, output);
    private final IItemHandler feed = slots.port(this, FUEL, FUEL + 1, true);
    private final IItemHandler ash = slots.port(this, ASH, ASH + 1, false);
    private boolean dispatching;
    private final ItemStack residue = ElectricalMaterials.ASH.toStack();
    private int burn;
    private long outputTick = Long.MIN_VALUE;
    private int lastOutput;
    private int lastSignal;
    private boolean lit;

    public CoalGeneratorEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.GENERATOR_ENTITY.get(), pos, state); }
    private Direction rear() { return getBlockState().getValue(SupplyBlock.FACING).getOpposite(); }
    IEnergyStorage port(Direction side) { return terminal.get(side); }
    IItemHandler items(Direction side) { return side == Direction.UP ? feed : side == Direction.DOWN ? ash : null; }
    private boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }

    private boolean ashRoom() {
        ItemStack stack = slots.getStackInSlot(ASH);
        return stack.isEmpty() || (ItemStack.isSameItemSameComponents(stack, residue)
                && stack.getCount() < stack.getMaxStackSize());
    }

    void run(ServerLevel server, BlockState state) {
        lit = false;
        if (!paused()) {
            if (ashRoom() && stored() <= CAPACITY - RATE) {
                if (burn == 0 && slots.isItemValid(FUEL, slots.getStackInSlot(FUEL))) {
                    slots.extractItem(FUEL, 1, false);
                    burn = BURN_TICKS;
                    ElectricalSound.play(server, worldPosition, ElectricalSound.IGNITE, .55f);
                }
                if (burn > 0) {
                    reserve.addGenerated(RATE);
                    lit = true;
                    if (--burn == 0) {
                        ElectricalSound.play(server, worldPosition, ElectricalSound.SIFT, .38f);
                        int count = slots.getStackInSlot(ASH).getCount() + 1;
                        slots.setStackInSlot(ASH, residue.copyWithCount(count));
                    }
                }
            }
            if (stored() > 0) LocalPowerGrid.scheduleSource(server, worldPosition);
        }
        if (state.getValue(SupplyBlock.LIT) != lit)
            server.setBlock(worldPosition, state.setValue(SupplyBlock.LIT, lit), Block.UPDATE_CLIENTS);
    }

    @Override public void distribute(ServerLevel server) {
        if (isRemoved() || paused() || stored() == 0) return;
        terminal.exchange(() -> {
            Direction side = rear();
            // Once offered, honour accepted FE even if the receiver changes a redstone signal.
            dispatching = true;
            try {
                LocalPowerGrid.deliver(output, LocalPowerGrid.endpoint(server, worldPosition.relative(side), side.getOpposite()), RATE);
            } finally { dispatching = false; }
        });
    }

    private void reserveChanged() {
        if (!(level instanceof ServerLevel server)) return;
        server.blockEntityChanged(worldPosition);
        if (lastSignal != signal()) {
            lastSignal = signal();
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    int signal() { return stored() * 15 / CAPACITY; }
    public int stored() { return reserve.getEnergyStored(); }
    public int burnRemaining() { return burn; }
    public int recentOutput() {
        return level == null || outputTick == Long.MIN_VALUE || level.getGameTime() - outputTick > 1 ? 0 : lastOutput;
    }

    public Condition condition() {
        if (paused()) return Condition.PAUSED;
        if (!ashRoom()) return Condition.ASH_BLOCKED;
        if (lit) return Condition.BURNING;
        if (stored() > CAPACITY - RATE && level instanceof ServerLevel server) {
            BlockPos neighbor = worldPosition.relative(rear());
            if (LocalPowerGrid.exceedsLimit(server, neighbor)) return Condition.CIRCUIT_LIMIT;
            if (!LocalPowerGrid.hasReceiver(server, neighbor, rear().getOpposite())) return Condition.NO_DESTINATION;
            return Condition.RESERVE_FULL;
        }
        return burn == 0 && slots.getStackInSlot(FUEL).isEmpty() ? Condition.NO_FUEL : Condition.RESERVE_FULL;
    }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++) {
            ItemStack stack = slots.getStackInSlot(slot);
            if (!stack.isEmpty())
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
        }
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(ElectricalBlocks.GENERATOR_MENU.get(), id, inventory, MachineMenu.Layout.GENERATOR, this, slots,
                index -> switch (index) {
                    case 0 -> condition().ordinal();
                    case 1 -> burn;
                    case 2 -> BURN_TICKS;
                    case 3 -> stored();
                    case 4 -> CAPACITY;
                    case 5 -> recentOutput();
                    default -> 0;
                });
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Reserve", stored());
        tag.putInt("Burn", burn);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        slots.deserializeNBT(registries, tag.getCompound("Inventory"));
        reserve.restore(tag.getInt("Reserve"));
        burn = Math.clamp(tag.getInt("Burn"), 0, BURN_TICKS);
        lastSignal = signal();
        outputTick = Long.MIN_VALUE;
        lit = false;
    }
}
