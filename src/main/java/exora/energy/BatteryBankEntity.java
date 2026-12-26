package exora.energy;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class BatteryBankEntity extends UtilityDevice implements LocalPowerGrid.Source {
    public static final int CAPACITY = 32_000;
    public static final int RATE = 64;
    public static final int PACK_OUTPUT_RATE = 16;
    private static final Rating ELECTRICAL = new Rating(CAPACITY, RATE, ChargingDockEntity.RATE, PACK_OUTPUT_RATE,
            List.of(0, 1_600, 4_000, 8_000));

    private static final Rating MECHANIZED = new Rating(256_000, LocalPowerGrid.INDUSTRIAL_RATE, 128, 64,
            List.of(0, 12_800, 32_000, 64_000));

    record Rating(int capacity, int lineRate, int packCharge, int packDischarge, List<Integer> reserves) {
        Rating {
            reserves = List.copyOf(reserves);
            if (capacity < 1 || lineRate < 1 || packCharge < 1 || packDischarge < 1 || reserves.isEmpty()
                    || reserves.stream().anyMatch(value -> value < 0 || value > capacity))
                throw new IllegalArgumentException("Invalid battery bank rating");
        }
    }

    private final Rating rating;
    private int reserveIndex;
    private boolean chargePacks = true;
    private final PowerBuffer reserve;
    private long lastMoveTick = Long.MIN_VALUE;
    private int lastMove, lastInput;

    public BatteryBankEntity(BlockPos pos, BlockState state) {
        this(UtilityBlocks.BANK_ENTITY.get(), pos, state, state.is(UtilityBlocks.BANK_II.get()) ? MECHANIZED : ELECTRICAL);
    }

    BatteryBankEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Rating rating) {
        super(type, pos, state, 1);
        this.rating = rating;
        reserve = new PowerBuffer(rating.capacity(), rating.lineRate(), rating.lineRate(), true,
                () -> level == null ? 0L : level.getGameTime(), this::inventoryChanged);
    }

    @Override boolean accepts(ItemStack stack) {
        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage != null && storage.canReceive() && storage.canExtract();
    }

    public Direction input() {
        BlockState state = getBlockState();
        Direction left = UtilityBlock.left(state);
        return state.getValue(UtilityBlock.REVERSED) ? left.getOpposite() : left;
    }

    IEnergyStorage external(Direction side) {
        return guarded(port(side), () -> UtilityBlock.onAxis(getBlockState(), side));
    }

    IEnergyStorage port(Direction side) {
        if (!UtilityBlock.onAxis(getBlockState(), side)) return null;
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                return side == input() ? transfer(amount, simulate, true) : 0;
            }
            @Override public int extractEnergy(int amount, boolean simulate) {
                if (side == input()) return 0;
                return transfer(Math.min(amount, Math.max(0, stored() - neutralReserve())), simulate, false);
            }
            @Override public int getEnergyStored() { return stored(); }
            @Override public int getMaxEnergyStored() { return rating.capacity(); }
            @Override public boolean canReceive() { return side == input(); }
            @Override public boolean canExtract() { return side != input(); }
        };
    }

    private int transfer(int amount, boolean simulate, boolean charge) {
        if (isRemoved()) return 0;
        int moved = charge ? reserve.receiveEnergy(amount, simulate) : reserve.extractEnergy(amount, simulate);
        if (moved > 0 && !simulate && level != null) {
            long tick = level.getGameTime();
            if (lastMoveTick != tick) lastMove = lastInput = 0;
            if (charge) lastInput += moved;
            lastMoveTick = tick;
            lastMove += moved;
        }
        return moved;
    }

    @Override void run(ServerLevel server) {
        if (!paused()) {
            exchange(() -> {
                int first = Math.floorMod(server.getGameTime(), slots.getSlots());
                for (int i = 0; i < slots.getSlots(); i++) exchangePack((first + i) % slots.getSlots());
                int space = transfer(rating.lineRate(), true, true);
                if (space > 0) transfer(LocalPowerGrid.pullExternal(server, worldPosition, input(), space), false, true);
            });
            if (!isRemoved() && stored() > neutralReserve()) LocalPowerGrid.scheduleSource(server, worldPosition);
        }
        BlockState state = getBlockState();
        boolean lit = recentTransfer() > 0;
        syncCasing(server, state, lit);
    }

    private void syncCasing(ServerLevel server, BlockState state, boolean lit) {
        int fill = rating == MECHANIZED ? (int) Math.ceilDiv(4L * stored(), rating.capacity())
                : UtilityBlock.gauge(stored(), rating.capacity());
        var next = state.setValue(UtilityBlock.LIT, lit).setValue(UtilityBlock.CHARGE_LEVEL, fill);
        if (state != next && live()) server.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
    }

    private void exchangePack(int slot) {
        ItemStack stack = slots.getStackInSlot(slot);
        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (storage == null) return;
        int limit = ChargingDockEntity.socketLimit(stack, chargePacks, chargePacks ? rating.packCharge() : rating.packDischarge());
        int available = transfer(limit, true, !chargePacks);
        if (available <= 0) return;
        int moved = exora.equipment.ElectricalEquipment.socketTransfer(stack, storage, available, false, chargePacks);
        if (moved > 0) transfer(moved, false, !chargePacks);
    }

    @Override public boolean backup() { return true; }

    @Override public void distribute(ServerLevel server) {
        if (paused()) return;
        exchange(() -> {
            Direction output = input().getOpposite();
            LocalPowerGrid.deliver(port(output), LocalPowerGrid.endpoint(server, worldPosition.relative(output), input()),
                    rating.lineRate());
        });
    }

    @Override int signal() { return (int) (stored() * 15L / rating.capacity()); }
    public int stored() { return reserve.getEnergyStored(); }
    public int capacity() { return rating.capacity(); }
    public static int reserveSetting(int capacity, int value) {
        return (capacity == MECHANIZED.capacity() ? MECHANIZED : ELECTRICAL).reserves().indexOf(value);
    }
    public int neutralReserve() { return rating.reserves().get(reserveIndex); }
    private int recentTransfer() {
        return level == null || lastMoveTick == Long.MIN_VALUE || level.getGameTime() - lastMoveTick > 1 ? 0 : lastMove;
    }

    @Override int setting(int id) {
        return switch (id) {
            case 0 -> read(3);
            case 1 -> reserveIndex;
            case 2 -> read(2);
            default -> -1;
        };
    }

    @Override public boolean control(int id) {
        switch (id) {
            case 0 -> UtilityBlock.updateConnection(level, worldPosition, getBlockState().cycle(UtilityBlock.REVERSED));
            case 1 -> reserveIndex = (reserveIndex + 1) % rating.reserves().size();
            case 2 -> chargePacks = !chargePacks;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> stored();
            case 1 -> neutralReserve();
            case 2 -> chargePacks ? 0 : 1;
            case 3 -> getBlockState().getValue(UtilityBlock.REVERSED) ? 1 : 0;
            case 4 -> paused() ? 1 : 0;
            case 5 -> recentTransfer();
            case 6 -> rating.capacity();
            case 7 -> rating.lineRate();
            case 8 -> recentTransfer() == 0 ? 0 : lastInput;
            case 9 -> recentTransfer() == 0 ? 0 : lastMove - lastInput;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (rating == MECHANIZED) tag.putInt("StorageVersion", 1);
        tag.putInt("Energy", stored());
        tag.putInt("Reserve", reserveIndex);
        tag.putBoolean("DrainPacks", !chargePacks);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        reserve.restore(tag.getInt("Energy"));
        reserveIndex = Math.clamp(tag.getInt("Reserve"), 0, rating.reserves().size() - 1);
        chargePacks = !tag.getBoolean("DrainPacks");
    }
}
