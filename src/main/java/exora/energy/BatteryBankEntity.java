package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class BatteryBankEntity extends UtilityDevice implements LocalPowerGrid.Source {
    public static final int CAPACITY = 32_000;
    public static final int RATE = 64;
    public static final int PACK_OUTPUT_RATE = 16;
    private static final int[] RESERVES = {0, 1_600, 4_000, 8_000};
    private int reserveIndex;
    private boolean chargePacks = true;
    private final PowerBuffer reserve = new PowerBuffer(CAPACITY, RATE, RATE, true,
            () -> level == null ? 0L : level.getGameTime(), this::inventoryChanged);
    private long lastMoveTick = Long.MIN_VALUE;
    private int lastMove;

    public BatteryBankEntity(BlockPos pos, BlockState state) { super(UtilityBlocks.BANK_ENTITY.get(), pos, state, 1); }

    @Override boolean accepts(ItemStack stack) {
        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage != null && storage.canReceive() && storage.canExtract();
    }

    public Direction input() {
        BlockState state = getBlockState();
        Direction left = UtilityBlock.left(state);
        return state.getValue(UtilityBlock.REVERSED) ? left.getOpposite() : left;
    }

    IEnergyStorage port(Direction side) {
        if (!UtilityBlock.onAxis(getBlockState(), side)) return null;
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                return side == input() && !paused() ? transfer(amount, simulate, true) : 0;
            }
            @Override public int extractEnergy(int amount, boolean simulate) {
                if (side == input() || paused()) return 0;
                return transfer(Math.min(amount, Math.max(0, stored() - neutralReserve())), simulate, false);
            }
            @Override public int getEnergyStored() { return stored(); }
            @Override public int getMaxEnergyStored() { return CAPACITY; }
            @Override public boolean canReceive() { return side == input(); }
            @Override public boolean canExtract() { return side != input(); }
        };
    }

    private int transfer(int amount, boolean simulate, boolean charge) {
        int moved = charge ? reserve.receiveEnergy(amount, simulate) : reserve.extractEnergy(amount, simulate);
        if (moved > 0 && !simulate && level != null) {
            long tick = level.getGameTime();
            if (lastMoveTick != tick) lastMove = 0;
            lastMoveTick = tick;
            lastMove += moved;
        }
        return moved;
    }

    @Override void run(ServerLevel server) {
        if (!paused()) {
            // Rotate equivalent cell trays. Local exchange uses the same 64 FE/t as both line terminals.
            int first = Math.floorMod(server.getGameTime(), slots.getSlots());
            for (int i = 0; i < slots.getSlots(); i++) exchangePack((first + i) % slots.getSlots());
            int space = transfer(RATE, true, true);
            if (space > 0) transfer(LocalPowerGrid.pullExternal(server, worldPosition, input(), space), false, true);
            if (stored() > neutralReserve()) LocalPowerGrid.scheduleSource(server, worldPosition);
        }
        BlockState state = getBlockState();
        boolean lit = recentTransfer() > 0;
        syncCasing(server, state, lit);
    }

    private void syncCasing(ServerLevel server, BlockState state, boolean lit) {
        int fill = Math.ceilDiv(4 * stored(), CAPACITY);
        var next = state.setValue(UtilityBlock.LIT, lit).setValue(UtilityBlock.CHARGE_LEVEL, fill);
        if (state != next) server.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
    }

    private void exchangePack(int slot) {
        ItemStack stack = slots.getStackInSlot(slot);
        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (storage == null) return;
        int available = transfer(chargePacks ? ChargingDockEntity.RATE : PACK_OUTPUT_RATE, true, !chargePacks);
        int moved = chargePacks ? storage.receiveEnergy(available, false) : storage.extractEnergy(available, false);
        if (moved > 0) transfer(moved, false, !chargePacks);
    }

    @Override public boolean backup() { return true; }

    @Override public void distribute(ServerLevel server) {
        Direction output = input().getOpposite();
        LocalPowerGrid.deliver(port(output), LocalPowerGrid.endpoint(server, worldPosition.relative(output), input()), RATE);
    }

    @Override int signal() { return stored() * 15 / CAPACITY; }
    public int stored() { return reserve.getEnergyStored(); }
    public int neutralReserve() { return RESERVES[reserveIndex]; }
    private int recentTransfer() {
        return level == null || lastMoveTick == Long.MIN_VALUE || level.getGameTime() - lastMoveTick > 1 ? 0 : lastMove;
    }

    @Override public boolean control(int id) {
        switch (id) {
            case 0 -> UtilityBlock.updateConnection(level, worldPosition, getBlockState().cycle(UtilityBlock.REVERSED));
            case 1 -> reserveIndex = (reserveIndex + 1) % RESERVES.length;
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
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", stored());
        tag.putInt("Reserve", reserveIndex);
        tag.putBoolean("DrainPacks", !chargePacks);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        reserve.restore(tag.getInt("Energy"));
        reserveIndex = Math.clamp(tag.getInt("Reserve"), 0, RESERVES.length - 1);
        chargePacks = !tag.getBoolean("DrainPacks");
    }
}
