package exora.energy;

import exora.equipment.EngineerEquipment;
import exora.equipment.ElectricalEquipment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public final class ChargingDockEntity extends UtilityDevice implements LocalPowerGrid.Source {
    public static final int RATE = 32;
    private final int chargeRate;
    private final int supplyRate;
    private boolean supply;
    private boolean partialExport;
    private long transferTick = Long.MIN_VALUE;
    private int transferred;
    private ItemStack displayed = ItemStack.EMPTY;

    private final IItemHandler feed = new RangedWrapper(slots, 0, 1) {
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
    };
    private final IItemHandler retrieval = new RangedWrapper(slots, 0, 1) {
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var storage = item();
            return partialExport || (storage != null && storage.getMaxEnergyStored() > 0
                    && storage.getEnergyStored() >= storage.getMaxEnergyStored())
                    ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };
    private final IEnergyStorage terminal = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            return canReceive() ? transact(amount, simulate, true) : 0;
        }
        @Override public int extractEnergy(int amount, boolean simulate) {
            return canExtract() ? transact(amount, simulate, false) : 0;
        }
        @Override public int getEnergyStored() { var storage = item(); return storage == null ? 0 : storage.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { var storage = item(); return storage == null ? 0 : storage.getMaxEnergyStored(); }
        @Override public boolean canReceive() { return !supply; }
        @Override public boolean canExtract() { return supply; }
    };

    public ChargingDockEntity(BlockPos pos, BlockState state) {
        this(UtilityBlocks.DOCK_ENTITY.get(), pos, state,
            state.is(UtilityBlocks.DOCK_II.get()) ? 128 : RATE,
            state.is(UtilityBlocks.DOCK_II.get()) ? 64 : BatteryBankEntity.PACK_OUTPUT_RATE);
    }

    ChargingDockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
            int chargeRate, int supplyRate) {
        super(type, pos, state, 1);
        if (chargeRate <= 0 || supplyRate <= 0) throw new IllegalArgumentException("Invalid dock rates");
        this.chargeRate = chargeRate;
        this.supplyRate = supplyRate;
    }
    private IEnergyStorage item() { return slots.getStackInSlot(0).getCapability(Capabilities.EnergyStorage.ITEM); }
    private Direction rear() { return getBlockState().getValue(UtilityBlock.FACING).getOpposite(); }
    IEnergyStorage port(Direction side) { return side == rear() ? terminal : null; }
    IItemHandler itemPort(Direction side) { return side == Direction.UP ? feed : side == Direction.DOWN ? retrieval : null; }

    @Override boolean accepts(ItemStack stack) {
        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage != null && storage.canReceive() && storage.getMaxEnergyStored() > 0;
    }

    static int socketLimit(ItemStack stack, boolean charging, int limit) {
        if (stack.isEmpty() || stack.is(ElectricalEquipment.PACK_II.get())) return limit;
        return Math.min(limit, charging ? RATE : BatteryBankEntity.PACK_OUTPUT_RATE);
    }

    private int transact(int amount, boolean simulate, boolean charging) {
        if (isRemoved() || paused() || level == null) return 0;
        var storage = item();
        if (storage == null || !(charging ? storage.canReceive() : storage.canExtract())) return 0;
        long tick = level.getGameTime();
        int spent = tick == transferTick ? transferred : 0;
        int limit = socketLimit(slots.getStackInSlot(0), charging, charging ? chargeRate : supplyRate);
        int request = Math.clamp(amount, 0, Math.max(0, limit - spent));
        int moved = charging ? storage.receiveEnergy(request, simulate) : storage.extractEnergy(request, simulate);
        if (!simulate && moved > 0) {
            transferred = spent + moved;
            transferTick = tick;
            inventoryChanged();
        }
        return moved;
    }

    @Override void run(ServerLevel server) {
        if (supply) {
            if (terminal.extractEnergy(1, true) > 0) LocalPowerGrid.scheduleSource(server, worldPosition);
        } else {
            int room = terminal.receiveEnergy(chargeRate, true);
            if (room > 0) terminal.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, rear(), room), false);
        }
        BlockState state = getBlockState();
        boolean lit = recentTransfer() > 0;
        if (state.getValue(UtilityBlock.LIT) != lit)
            server.setBlock(worldPosition, state.setValue(UtilityBlock.LIT, lit), Block.UPDATE_CLIENTS);
    }

    @Override public boolean backup() { return true; }

    @Override public void distribute(ServerLevel server) {
        Direction side = rear();
        LocalPowerGrid.deliver(terminal, LocalPowerGrid.endpoint(server, worldPosition.relative(side), side.getOpposite()), supplyRate);
    }

    public ItemStack displayedItem() { return displayed; }

    @Override void inventoryChanged() {
        super.inventoryChanged();
        if (!(level instanceof ServerLevel server)) return;
        ItemStack current = slots.getStackInSlot(0);
        // The block renderer only needs appearance. Update at four charge steps rather than every FE transfer.
        boolean changedType = !ItemStack.isSameItem(current, displayed);
        if (!changedType && modelStep(current) == modelStep(displayed)) return;
        displayed = current.copy();
        BlockState state = getBlockState();
        server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    private static int modelStep(ItemStack stack) {
        if (EngineerEquipment.isPiece(stack)) return EngineerEquipment.gaugeStep(stack);
        var energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return energy == null || energy.getMaxEnergyStored() <= 0 ? 0
                : (int) (4L * energy.getEnergyStored() / energy.getMaxEnergyStored());
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.put("Stock", slots.getStackInSlot(0).saveOptional(registries));
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        displayed = ItemStack.parseOptional(registries, tag.getCompound("Stock"));
    }
    @Override public void onDataPacket(net.minecraft.network.Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    private int recentTransfer() {
        return level == null || transferTick == Long.MIN_VALUE || level.getGameTime() - transferTick > 1 ? 0 : transferred;
    }
    @Override int signal() {
        int max = terminal.getMaxEnergyStored();
        return max <= 0 ? 0 : (int) ((long) terminal.getEnergyStored() * 15 / max);
    }

    @Override public boolean control(int id) {
        switch (id) {
            case 0 -> {
                supply = !supply;
                level.invalidateCapabilities(worldPosition);
            }
            case 1 -> partialExport = !partialExport;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override public int read(int index) {
        var storage = item();
        return switch (index) {
            case 0 -> supply ? 1 : 0;
            case 1 -> partialExport ? 1 : 0;
            case 2 -> paused() ? 1 : 0;
            case 3 -> recentTransfer();
            case 5 -> supply ? supplyRate : chargeRate;
            case 6 -> socketLimit(slots.getStackInSlot(0), !supply, supply ? supplyRate : chargeRate);
            case 4 -> storage != null && storage.canExtract() ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Supply", supply);
        tag.putBoolean("PartialExport", partialExport);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        supply = tag.getBoolean("Supply");
        partialExport = tag.getBoolean("PartialExport");
    }
}
