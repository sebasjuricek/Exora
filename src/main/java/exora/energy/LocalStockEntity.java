package exora.energy;

import exora.core.LoadedBlocks;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** A filter is a comparison value only. No item ever resides in the fitting or the line. */
public final class LocalStockEntity extends BlockEntity implements MenuProvider {
    public enum State {
        READER, SAMPLE, PAIR, SEND, RECEIVE, PATH, ACCESS, CONFLICT, DIFFERENT, POWER, HOLD, KEEP, TARGET, FULL, MOVED;
        public Component message() {
            return Component.translatable("stock.exora." + name().toLowerCase(Locale.ROOT));
        }
    }

    static final int PRICE = 4;
    static final int PERIOD = 5;
    static final int[] COUNTS = {0, 1, 4, 8, 16, 32, 64};
    private UUID owner, pair;
    private List<UUID> bound = List.of();
    private ItemStack filter = ItemStack.EMPTY;
    private boolean sending, busy, needsCredit;
    private int reserve, target;
    private long lastAttempt = Long.MIN_VALUE;
    private State state = State.SAMPLE;
    private final PowerBuffer credit = new PowerBuffer(PRICE, PRICE, 0,
            () -> level.getGameTime(), this::setChanged);

    public LocalStockEntity(BlockPos pos, BlockState state) {
        super(UtilityBlocks.STOCK_ENTITY.get(), pos, state);
    }

    boolean reader() { return getBlockState().is(UtilityBlocks.READER.get()); }
    boolean source() { return sending && pair != null; }
    boolean free() { return owner == null; }
    ItemStack filter() { return filter; }
    int reserve() { return reserve; }
    int target() { return target; }
    int energy() { return credit.getEnergyStored(); }
    State status() { return reader() ? State.READER : state; }

    private boolean live(ServerLevel server) {
        return !isRemoved() && ChestAccess.active(server, worldPosition) && server.getBlockEntity(worldPosition) == this;
    }

    private boolean permitted(Player player) {
        return player != null && player.level() == level && player.isAlive() && !player.isSpectator()
                && level instanceof ServerLevel server && live(server) && level.mayInteract(player, worldPosition)
                && (reader() || player.mayBuild() && (free() || player.getUUID().equals(owner)));
    }

    boolean accessible(Player player) {
        return permitted(player) && player.canInteractWithBlock(worldPosition, 0);
    }

    ChestAccess chest(Player player) {
        if (!permitted(player)) return null;
        BlockPos behind = worldPosition.relative(getBlockState().getValue(LocalStockBlock.FACING).getOpposite());
        return ChestAccess.at((ServerLevel) level, behind, player);
    }

    State sample(Player player, ItemStack sample) {
        if (reader() || !accessible(player) || busy || sample.isEmpty() || !free()) return State.ACCESS;
        var server = (ServerLevel) level;
        var here = chest(player);
        if (here == null) return State.ACCESS;
        if (!here.exclusive(server, worldPosition)) return State.CONFLICT;
        var other = LocalLinks.other(server, this, player);
        if (other == null) return State.PATH;
        if (!other.permitted(player) || other.busy || other.pair != null) return State.ACCESS;
        if (other.free()) {
            bind(player, here, sample, true);
            return state = State.PAIR;
        }
        if (!other.sending || !ItemStack.isSameItemSameComponents(sample, other.filter)) return State.DIFFERENT;
        var from = other.chest(player);
        if (from == null || !from.matches(other.bound)) return State.ACCESS;
        if (!from.exclusive(server, other.worldPosition)) return State.CONFLICT;
        pair = other.pair = UUID.randomUUID();
        bind(player, here, sample, false);
        other.state = State.SEND;
        other.updateRole();
        ElectricalSound.play(level, worldPosition, ElectricalSound.SEAT, .32f);
        return state = State.RECEIVE;
    }

    private void bind(Player player, ChestAccess chest, ItemStack sample, boolean source) {
        owner = player.getUUID();
        bound = chest.bind();
        filter = sample.copyWithCount(1);
        sending = source;
        updateRole();
    }

    private void updateRole() {
        var current = getBlockState();
        var next = current.setValue(LocalStockBlock.ROLE, free() ? 0 : sending ? 1 : 2);
        if (current != next) level.setBlock(worldPosition, next, Block.UPDATE_ALL);
        level.invalidateCapabilities(worldPosition);
        setChanged();
    }

    boolean control(Player player, int button) {
        if (busy || reader() || !accessible(player) || free() || button < 0) return false;
        int expected = button >> 2;
        switch (button & 3) {
            case 0 -> {
                if (!source() || expected != reserve) return false;
                reserve = (reserve + 1) % COUNTS.length;
            }
            case 1 -> {
                if (!source() || expected != target) return false;
                target = (target + 1) % COUNTS.length;
            }
            case 2 -> {
                if (expected != (source() ? 1 : 0)) return false;
                var other = LocalLinks.other((ServerLevel) level, this, player);
                if (other != null && pair != null && pair.equals(other.pair) && other.permitted(player)
                        && !other.busy) other.clear();
                clear();
            }
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    private void clear() {
        needsCredit = false;
        filter = ItemStack.EMPTY;
        owner = pair = null;
        bound = List.of();
        sending = false;
        state = State.SAMPLE;
        reserve = target = 0;
        updateRole();
    }

    IEnergyStorage port(Direction side) {
        if (reader() || side == null || !side.getAxis().isVertical()) return null;
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                return canReceive() && needsCredit && !LoadedBlocks.hasNeighborSignal((ServerLevel) level, worldPosition)
                        ? credit.receiveEnergy(amount, simulate) : 0;
            }
            @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
            @Override public int getEnergyStored() { return energy(); }
            @Override public int getMaxEnergyStored() { return PRICE; }
            @Override public boolean canExtract() { return false; }
            @Override public boolean canReceive() {
                return source() && !busy && level instanceof ServerLevel server && live(server);
            }
        };
    }

    void tick(ServerLevel level) {
        if (source() && (lastAttempt == Long.MIN_VALUE || level.getGameTime() - lastAttempt >= PERIOD))
            LocalLinks.enqueue(level, worldPosition);
    }

    void dispatch(ServerLevel server) {
        if (!source()) return;
        Player player = server.getServer().getPlayerList().getPlayer(owner);
        long now = server.getGameTime();
        if (busy || (lastAttempt != Long.MIN_VALUE && now - lastAttempt < PERIOD)) return;
        lastAttempt = now;
        busy = true;
        try {
            if (needsCredit && energy() < PRICE && permitted(player)
                    && !LoadedBlocks.hasNeighborSignal(server, worldPosition)) {
                for (var side : List.of(Direction.DOWN, Direction.UP)) {
                    int room = PRICE - energy();
                    if (room > 0) credit.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, side, room), false);
                }
            }
            needsCredit = false;
            state = transfer(server, player);
            if (state == State.POWER) needsCredit = true;
        } finally { busy = false; }
    }

    private State transfer(ServerLevel server, Player player) {
        if (!permitted(player)) return State.ACCESS;
        var other = LocalLinks.other(server, this, player);
        if (other == null || other.sending || !pair.equals(other.pair) || other.busy
                || !owner.equals(other.owner) || !ItemStack.isSameItemSameComponents(filter, other.filter)) return State.PATH;
        if (!other.permitted(player)) return State.ACCESS;
        if (LoadedBlocks.hasNeighborSignal(server, worldPosition)
                || LoadedBlocks.hasNeighborSignal(server, other.worldPosition)) return State.HOLD;
        var from = chest(player);
        var to = other.chest(player);
        if (from == null || to == null || !from.matches(bound) || !to.matches(other.bound)) return State.ACCESS;
        if (!from.exclusive(server, worldPosition) || !to.exclusive(server, other.worldPosition)) return State.CONFLICT;
        var available = from.scan(filter);
        if (available.count() <= COUNTS[reserve]) return State.KEEP;
        var destination = to.scan(filter);
        if (target != 0 && destination.count() >= COUNTS[target]) return State.TARGET;
        if (destination.room() < 0) return State.FULL;
        if (energy() < PRICE) return State.POWER;

        // Only ordinary vanilla chests. No foreign handler calls, pending extraction or
        // callbacks between the two writes. Notify comparators after both owners settle.
        int out = available.first(), in = destination.room();
        ItemStack stack = from.stock().getItem(out);
        ItemStack existing = to.stock().getItem(in);
        if (!ItemStack.isSameItemSameComponents(stack, filter) || !from.stock().canTakeItem(to.stock(), out, stack)
                || !to.stock().canPlaceItem(in, stack) || (!existing.isEmpty()
                && (!ItemStack.isSameItemSameComponents(existing, stack)
                || existing.getCount() >= to.stock().getMaxStackSize(stack)))) return State.FULL;
        other.busy = true;
        try {
            var one = stack.getCount() == 1 ? from.stock().removeItemNoUpdate(out) : stack.split(1);
            if (existing.isEmpty()) to.stock().setItem(in, one);
            else existing.grow(1);
            credit.spend(PRICE);
            // Let a producer refill before the next five-tick turn, including on
            // a continuously loaded line. Never charge a second delivery up front.
            needsCredit = available.count() - 1 > COUNTS[reserve]
                    && (target == 0 || destination.count() + 1 < COUNTS[target]);
            from.stock().setChanged();
            to.stock().setChanged();
            return State.MOVED;
        } finally { other.busy = false; }
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public StockMenu createMenu(int id, Inventory inventory, Player player) {
        return accessible(player) ? new StockMenu(id, inventory, this) : null;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Credit", energy());
        if (free()) return;
        tag.putUUID("Owner", owner);
        if (pair != null) tag.putUUID("Pair", pair);
        tag.putUUID("Chest", bound.getFirst());
        if (bound.size() > 1) tag.putUUID("Second", bound.getLast());
        tag.put("Filter", filter.save(registries));
        tag.putBoolean("Send", sending);
        tag.putInt("Keep", reserve);
        tag.putInt("Target", target);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        credit.restore(tag.getInt("Credit"));
        if (reader() || !tag.hasUUID("Owner") || !tag.hasUUID("Chest")) return;
        filter = ItemStack.parseOptional(registries, tag.getCompound("Filter"));
        if (filter.isEmpty()) return;
        owner = tag.getUUID("Owner");
        pair = tag.hasUUID("Pair") ? tag.getUUID("Pair") : null;
        bound = tag.hasUUID("Second") ? List.of(tag.getUUID("Chest"), tag.getUUID("Second")) : List.of(tag.getUUID("Chest"));
        sending = tag.getBoolean("Send");
        reserve = Math.clamp(tag.getInt("Keep"), 0, COUNTS.length - 1);
        target = Math.clamp(tag.getInt("Target"), 0, COUNTS.length - 1);
        state = source() ? State.SEND : sending ? State.PAIR : State.RECEIVE;
    }
}
