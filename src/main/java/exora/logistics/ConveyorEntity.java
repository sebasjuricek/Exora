package exora.logistics;

import exora.core.LoadedBlocks;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** One private parcel per deck. Decks push to the next deck, so a downstream pull cannot skip travel. */
public final class ConveyorEntity extends BlockEntity {
    private static final int LOAD = 8;
    private static final int TRAVEL = 10;
    private static final int PROBES = 27;
    private final EnumMap<Direction, Port> ports = new EnumMap<>(Direction.class);
    private final boolean gate;
    private ItemStack cargo = ItemStack.EMPTY;
    private ItemStack sample = ItemStack.EMPTY;
    private Direction entry = Direction.SOUTH;
    private int travel;
    private int retry, sourceCursor, targetCursor;
    private boolean transferring;
    private Flow flow = Flow.IDLE;
    private int scanned, scanSize;
    private boolean capacityBlocked;
    private int lastFace = -1;
    private long[] waiting;

    /** A transport stop and a right turn are independent. Only cargo and travel are saved. */
    public enum Flow {
        IDLE, MOVING, UNSET, HELD, UNLOADED, MISSING, REJECTED, FULL, CHECKING, QUEUED, CONFIGURE, RELEASE, PARTIAL;

        public boolean stopped() { return this != IDLE && this != MOVING && this != CHECKING; }
        public Component hint() {
            return Component.translatable("handling.exora.flow." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    public Flow flow() { return gate && sample.isEmpty() ? Flow.UNSET : flow; }
    public boolean isGate() { return gate; }
    private long displayTick;

    ConveyorEntity(BlockPos pos, BlockState state) {
        super(Handling.CONVEYOR.get(), pos, state);
        gate = state.is(Handling.FILTER_GATE.get());
        retry = Math.floorMod(pos.hashCode(), 8);
    }

    public ItemStack cargo() { return cargo; }
    public ItemStack sample() { return sample; }
    public Direction entry() { return entry; }
    private Direction face() { return getBlockState().getValue(HandlingBlock.FACING); }
    public boolean turns() { return gate && !cargo.isEmpty() && ItemStack.isSameItemSameComponents(cargo, sample); }
    public Direction exit() { return turns() ? face().getClockWise() : face(); }

    public float fraction(float partial) {
        float elapsed = flow == Flow.MOVING && level != null ? Math.max(0, level.getGameTime() - displayTick + partial) : 0;
        return Math.min(1, (travel + elapsed) / TRAVEL);
    }

    private boolean paused() { return !(level instanceof ServerLevel server) || LoadedBlocks.hasNeighborSignal(server, worldPosition); }
    private boolean ready() { return cargo.isEmpty() && (!gate || !sample.isEmpty()); }

    IItemHandler port(Direction side) {
        if (side == null || side == face() || (gate && side == face().getClockWise())) return null;
        return ports.computeIfAbsent(side, Port::new);
    }

    private final class Port implements IItemHandler {
        private final Direction side;
        Port(Direction side) { this.side = side; }
        Flow request(long now) { return ConveyorEntity.this.request(side, now); }
        void granted() {
            lastFace = side.get2DDataValue();
            waiting[lastFace] = 0;
        }
        @Override public int getSlots() { return 1; }
        @Override public int getSlotLimit(int slot) { return LOAD; }
        @Override public ItemStack getStackInSlot(int slot) { return slot == 0 && !isRemoved() ? cargo : ItemStack.EMPTY; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && side != Direction.DOWN; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack) || stack.isEmpty() || !ready() || transferring || isRemoved() || paused()) return stack;
            int count = Math.min(stack.getCount(), Math.min(LOAD, stack.getMaxStackSize()));
            if (!simulate) stage(stack.copyWithCount(count), side == Direction.UP ? face().getOpposite() : side);
            return stack.copyWithCount(stack.getCount() - count);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0 || amount <= 0 || side != Direction.DOWN || cargo.isEmpty() || isRemoved() || transferring
                    || (flow == Flow.MOVING && !paused())) return ItemStack.EMPTY;
            ItemStack taken = cargo.copyWithCount(Math.min(amount, cargo.getCount()));
            if (!simulate) {
                cargo.shrink(taken.getCount());
                publish(cargo.isEmpty() ? Flow.IDLE : paused() ? Flow.HELD : flow);
            }
            return taken;
        }
    }

    void use(Player player, ItemStack held) {
        if (transferring || isRemoved()) return;
        if (held.isEmpty() && player.isShiftKeyDown() && !cargo.isEmpty()) {
            ItemStack recovered = cargo;
            cargo = ItemStack.EMPTY;
            publish(Flow.IDLE);
            player.getInventory().placeItemBackInInventory(recovered);
        } else if (gate && (!held.isEmpty() || player.isShiftKeyDown())) {
            if (!cargo.isEmpty()) {
                player.displayClientMessage(Component.translatable("handling.exora.occupied"), true);
                return;
            }
            sample = held.copyWithCount(1);
            publish(Flow.IDLE);
            HandlingBlock.click(level, worldPosition, !sample.isEmpty());
        } else if (!held.isEmpty()) {
            int count = held.getCount() - port(Direction.UP).insertItem(0, held, false).getCount();
            held.consume(count, player);
        }
        player.displayClientMessage(status(), true);
    }

    public Component status() {
        if (flow() == Flow.IDLE && gate) return Component.translatable("handling.exora.sample", sample.getHoverName());
        return cargo.isEmpty() ? flow().hint() : Component.translatable("handling.exora.cargo", flow().hint(),
                cargo.getCount(), cargo.getHoverName(), Component.translatable(turns() ? "handling.exora.right" : "handling.exora.forward"));
    }

    private void stage(ItemStack stock, Direction from) {
        cargo = stock;
        entry = from;
        travel = retry = targetCursor = 0;
        scanned = 0;
        publish(Flow.MOVING);
        if (turns()) level.playSound(null, worldPosition, Handling.TURN.get(), SoundSource.BLOCKS, .19F, .96F);
    }

    void run(ServerLevel server) {
        if (transferring || isRemoved()) return;
        if (retry > 0) { retry--; return; }
        if (cargo.isEmpty()) {
            retry = 7;
            if (!ready()) return;
            if (paused()) change(Flow.HELD);
            else {
                change(Flow.IDLE);
                pull(server);
            }
            return;
        }
        Direction outlet = exit();
        BlockPos destination = worldPosition.relative(outlet);
        BlockState target = LoadedBlocks.loadedState(server, destination);
        if (target == null || paused()) {
            stop(target == null ? Flow.UNLOADED : Flow.HELD);
            return;
        }
        if (travel < TRAVEL) {
            change(Flow.MOVING);
            travel++;
            server.blockEntityChanged(worldPosition);
            if (travel < TRAVEL) return;
        }
        if (target.isAir()) { stop(Flow.MISSING); return; }
        transferring = true;
        try {
            var neighbor = server.getBlockEntity(destination);
            var handler = server.getCapability(Capabilities.ItemHandler.BLOCK, destination, outlet.getOpposite());
            if (isRemoved()) return;
            if (handler == null) stop(Flow.MISSING);
            else if (handler instanceof Port port) {
                Flow block = port.request(server.getGameTime());
                if (block != null) stop(block);
                else push(server, destination, target, neighbor, handler);
            } else push(server, destination, target, neighbor, handler);
        } finally {
            transferring = false;
        }
    }

    // A request records no stock and is never made from a capability simulation. A blocked
    // feeder retries every four ticks. A vanished contender therefore costs at most one retry.
    private Flow request(Direction side, long now) {
        if (gate && sample.isEmpty()) return Flow.CONFIGURE;
        if (paused()) return Flow.RELEASE;
        int face = side.get2DDataValue();
        if (waiting == null) waiting = new long[4];
        waiting[face] = now + 4;
        if (!ready() || transferring || isRemoved()) return Flow.QUEUED;
        for (int i = 1; i <= 4; i++) {
            int candidate = (lastFace + i) & 3;
            if (waiting[candidate] != 0 && waiting[candidate] >= now)
                return candidate == face ? null : Flow.QUEUED;
        }
        return null;
    }

    private boolean current(ServerLevel server, BlockPos pos, BlockState state, BlockEntity neighbor) {
        return !isRemoved() && LoadedBlocks.loadedState(server, pos) == state
                && server.getBlockEntity(pos) == neighbor && !paused();
    }

    // Scan a bounded window even on very large modded containers. Extraction is reserved
    // by the empty deck. A downstream belt may never pull a parcel across a travel boundary.
    private void pull(ServerLevel server) {
        Direction rear = face().getOpposite();
        BlockPos source = worldPosition.relative(rear);
        var state = LoadedBlocks.loadedState(server, source);
        if (state == null || state.isAir() || state.is(Handling.BELT_CONVEYOR.get()) || state.is(Handling.FILTER_GATE.get())) return;
        transferring = true;
        try {
            var neighbor = server.getBlockEntity(source);
            var handler = server.getCapability(Capabilities.ItemHandler.BLOCK, source, face());
            if (handler == null || isRemoved()) return;
            int slots = handler.getSlots();
            for (int i = 0; i < Math.min(PROBES, slots) && !isRemoved(); i++) {
                if (sourceCursor >= slots) sourceCursor = 0;
                int slot = sourceCursor++;
                if (handler.extractItem(slot, LOAD, true).isEmpty()) continue;
                if (!current(server, source, state, neighbor)) return;
                var extracted = handler.extractItem(slot, LOAD, false);
                if (extracted.isEmpty()) return;
                if (isRemoved()) Block.popResource(server, worldPosition, extracted);
                else stage(extracted, rear);
                return;
            }
        } finally {
            transferring = false;
        }
    }

    private void push(ServerLevel server, BlockPos destination, BlockState target, BlockEntity neighbor, IItemHandler handler) {
        int slots = handler.getSlots();
        if (scanSize != slots) { scanSize = slots; scanned = 0; }
        if (scanned == 0) capacityBlocked = false;
        // Include only the unvisited part of this scan in the next window. The hint never
        // authorizes transfer. Only the real returned remainder decides what was accepted.
        int limit = Math.min(PROBES, slots - scanned);
        for (int i = 0; i < limit && !isRemoved(); i++) {
            if (targetCursor >= slots) targetCursor = 0;
            int slot = targetCursor++;
            int before = cargo.getCount();
            if (handler.insertItem(slot, cargo, true).getCount() >= before) {
                if (isRemoved()) return;
                if (handler.isItemValid(slot, cargo)) {
                    var at = handler.getStackInSlot(slot);
                    capacityBlocked |= !at.isEmpty() && (!ItemStack.isSameItemSameComponents(at, cargo)
                            || at.getCount() >= Math.min(at.getMaxStackSize(), handler.getSlotLimit(slot)));
                }
                continue;
            }
            if (!current(server, destination, target, neighbor)) {
                if (!isRemoved()) stop(paused() ? Flow.HELD : Flow.CHECKING);
                return;
            }
            ItemStack offer = cargo;
            cargo = ItemStack.EMPTY;
            cargo = handler.insertItem(slot, offer, false);
            if (isRemoved()) { dropContents(); return; }
            int accepted = before - cargo.getCount();
            if (accepted <= 0) { stop(Flow.REJECTED); return; }
            if (handler instanceof Port port) port.granted();
            scanned = 0;
            retry = cargo.isEmpty() ? 0 : 3;
            publish(cargo.isEmpty() ? Flow.IDLE : Flow.PARTIAL);
            server.playSound(null, worldPosition, Handling.ARRIVE.get(), SoundSource.BLOCKS, .11F, 1);
            return;
        }
        if (isRemoved()) return;
        scanned += limit;
        if (scanned < slots) {
            if (flow != Flow.FULL && flow != Flow.REJECTED) change(Flow.CHECKING);
            retry = 3;
        } else stop(capacityBlocked ? Flow.FULL : Flow.REJECTED);
    }

    void dropContents() {
        var dropped = cargo;
        cargo = ItemStack.EMPTY;
        if (!dropped.isEmpty()) Block.popResource(level, worldPosition, dropped);
    }

    private void stop(Flow reason) {
        scanned = 0;
        retry = 3;
        change(reason);
    }

    private void change(Flow next) {
        if (flow != next) publish(next);
    }

    private void publish(Flow next) {
        flow = next;
        if (isRemoved() || level.getBlockEntity(worldPosition) != this) return;
        setChanged();
        if (isRemoved()) return;
        BlockState state = getBlockState();
        boolean lit = gate ? turns() : next == Flow.MOVING;
        if (state.getValue(HandlingBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(HandlingBlock.LIT, lit), Block.UPDATE_CLIENTS);
        else level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Cargo", cargo.saveOptional(registries));
        tag.put("Sample", sample.saveOptional(registries));
        tag.putInt("Travel", travel);
        tag.putInt("Entry", entry.get3DDataValue());
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cargo = ItemStack.parseOptional(registries, tag.getCompound("Cargo"));
        sample = ItemStack.parseOptional(registries, tag.getCompound("Sample"));
        travel = Math.clamp(tag.getInt("Travel"), 0, TRAVEL);
        entry = Direction.from3DDataValue(tag.getInt("Entry"));
        if (!cargo.isEmpty()) retry = 0;
        scanned = 0;
        flow = cargo.isEmpty() ? Flow.IDLE : travel < TRAVEL ? Flow.MOVING : Flow.CHECKING;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        saveAdditional(tag, registries);
        tag.putBoolean("Moving", flow == Flow.MOVING);
        tag.putByte("Flow", (byte) flow.ordinal());
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
        int code = tag.getByte("Flow");
        if (tag.contains("Flow") && code >= 0 && code < Flow.values().length) flow = Flow.values()[code];
        else if (!tag.getBoolean("Moving") && !cargo.isEmpty()) flow = Flow.QUEUED;
        displayTick = level == null ? 0 : level.getGameTime();
    }
    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
