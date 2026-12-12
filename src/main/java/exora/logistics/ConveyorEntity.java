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
import net.minecraft.sounds.SoundEvents;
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
    private boolean moving;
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
    private boolean turns() { return gate && !cargo.isEmpty() && ItemStack.isSameItemSameComponents(cargo, sample); }
    public Direction exit() { return turns() ? face().getClockWise() : face(); }

    public float fraction(float partial) {
        float elapsed = moving && level != null ? Math.max(0, level.getGameTime() - displayTick + partial) : 0;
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
        @Override public int getSlots() { return 1; }
        @Override public int getSlotLimit(int slot) { return LOAD; }
        @Override public ItemStack getStackInSlot(int slot) { return slot == 0 ? cargo : ItemStack.EMPTY; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && side != Direction.DOWN; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack) || stack.isEmpty() || !ready() || transferring || isRemoved() || paused()) return stack;
            int count = Math.min(stack.getCount(), Math.min(LOAD, stack.getMaxStackSize()));
            if (!simulate) stage(stack.copyWithCount(count), side == Direction.UP ? face().getOpposite() : side);
            return stack.copyWithCount(stack.getCount() - count);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0 || amount <= 0 || side != Direction.DOWN || cargo.isEmpty() || isRemoved() || transferring
                    || (moving && !paused())) return ItemStack.EMPTY;
            ItemStack taken = cargo.copyWithCount(Math.min(amount, cargo.getCount()));
            if (!simulate) {
                cargo.shrink(taken.getCount());
                publish(!cargo.isEmpty() && moving && !paused());
            }
            return taken;
        }
    }

    void use(Player player, ItemStack held) {
        if (transferring || isRemoved()) return;
        if (held.isEmpty() && player.isShiftKeyDown() && !cargo.isEmpty()) {
            ItemStack recovered = cargo;
            cargo = ItemStack.EMPTY;
            publish(false);
            player.getInventory().placeItemBackInInventory(recovered);
        } else if (gate && (!held.isEmpty() || player.isShiftKeyDown())) {
            if (!cargo.isEmpty()) {
                player.displayClientMessage(Component.translatable("handling.exora.occupied"), true);
                return;
            }
            sample = held.copyWithCount(1);
            publish(false);
            HandlingBlock.click(level, worldPosition, !sample.isEmpty());
        } else if (!held.isEmpty()) {
            int count = held.getCount() - port(Direction.UP).insertItem(0, held, false).getCount();
            held.consume(count, player);
        }
        player.displayClientMessage(status(), true);
    }

    private Component status() {
        if (gate && sample.isEmpty()) return Component.translatable("handling.exora.unset");
        if (cargo.isEmpty() && !paused()) return gate ? Component.translatable("handling.exora.sample", sample.getHoverName())
                : Component.translatable("handling.exora.empty");
        Component state = Component.translatable(paused() ? "handling.exora.paused" : moving ? "handling.exora.moving" :
                travel == TRAVEL ? "handling.exora.blocked" : "handling.exora.offline");
        return cargo.isEmpty() ? state : Component.translatable("handling.exora.cargo", state, cargo.getCount(),
                cargo.getHoverName(), Component.translatable(turns() ? "handling.exora.right" : "handling.exora.forward"));
    }

    private void stage(ItemStack stock, Direction from) {
        cargo = stock;
        entry = from;
        travel = retry = targetCursor = 0;
        publish(true);
        if (turns()) level.playSound(null, worldPosition, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.16F, 0.85F);
    }

    void run(ServerLevel server) {
        if (retry > 0) { retry--; return; }
        if (cargo.isEmpty()) {
            retry = 7;
            if (ready() && !paused()) pull(server);
            return;
        }
        Direction outlet = exit();
        BlockPos destination = worldPosition.relative(outlet);
        BlockState target = LoadedBlocks.loadedState(server, destination);
        if (target == null || paused()) {
            if (moving) publish(false);
            retry = 3;
            return;
        }
        if (travel < TRAVEL) {
            if (!moving) publish(true);
            travel++;
            server.blockEntityChanged(worldPosition);
            if (travel < TRAVEL) return;
        }

        var handler = target.isAir() ? null : server.getCapability(Capabilities.ItemHandler.BLOCK, destination, outlet.getOpposite());
        if (handler != null) push(handler);
        if (moving) publish(false);
        if (!cargo.isEmpty()) retry = 3;
    }

    // Scan a bounded window even on very large modded containers. The slot itself is the
    // reservation: extraction can only start when the entire requested load fits here.
    private void pull(ServerLevel server) {
        Direction rear = face().getOpposite();
        BlockPos source = worldPosition.relative(rear);
        var state = LoadedBlocks.loadedState(server, source);
        if (state == null || state.isAir() || state.is(Handling.BELT_CONVEYOR.get()) || state.is(Handling.FILTER_GATE.get())) return;
        var handler = server.getCapability(Capabilities.ItemHandler.BLOCK, source, face());
        if (handler == null) return;
        transferring = true;
        try {
            int slots = handler.getSlots();
            for (int i = 0; i < Math.min(PROBES, slots); i++) {
                if (sourceCursor >= slots) sourceCursor = 0;
                int slot = sourceCursor++;
                if (handler.extractItem(slot, LOAD, true).isEmpty()) continue;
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

    // Simulated capacity can change before commit. Only the actual returned remainder stays here.
    private void push(IItemHandler handler) {
        transferring = true;
        try {
            int slots = handler.getSlots();
            for (int i = 0; i < Math.min(PROBES, slots); i++) {
                if (targetCursor >= slots) targetCursor = 0;
                int slot = targetCursor++;
                if (handler.insertItem(slot, cargo, true).getCount() >= cargo.getCount()) continue;
                ItemStack offer = cargo;
                cargo = ItemStack.EMPTY;
                cargo = handler.insertItem(slot, offer, false);
                if (isRemoved()) dropContents();
                else publish(false);
                return;
            }
        } finally {
            transferring = false;
        }
    }

    void dropContents() {
        if (!cargo.isEmpty()) Block.popResource(level, worldPosition, cargo);
        cargo = ItemStack.EMPTY;
    }

    private void publish(boolean advancing) {
        moving = advancing;
        setChanged();
        BlockState state = getBlockState();
        boolean lit = gate ? turns() : moving;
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
        moving = !cargo.isEmpty() && travel < TRAVEL;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        saveAdditional(tag, registries);
        tag.putBoolean("Moving", moving);
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
        moving = tag.getBoolean("Moving");
        displayTick = level == null ? 0 : level.getGameTime();
    }
    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
