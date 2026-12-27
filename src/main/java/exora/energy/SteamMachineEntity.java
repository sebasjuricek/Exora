package exora.energy;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;

public abstract class SteamMachineEntity extends BlockEntity implements MenuProvider, MachineMenu.View {
    final MachineInventory slots;
    private int lastDisplay;
    private int display;
    private boolean running;
    Status status = Status.IDLE;
    private final SteamMachineBlock.Kind kind;
    private int lastSignal;
    private long nextPulse;

    final void pulse(ServerLevel server, DeferredHolder<SoundEvent, SoundEvent> sound, float volume) {
        if (server.getGameTime() >= nextPulse) {
            nextPulse = server.getGameTime() + 16;
            ElectricalSound.play(server, worldPosition, sound, volume);
        }
    }

    SteamMachineEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount) {
        super(type, pos, state);
        this.kind = ((SteamMachineBlock) state.getBlock()).kind();
        slots = new MachineInventory(slotCount) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return acceptsStock(stack); }
            @Override protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    public enum Status {
        IDLE, WORKING, PAUSED, NO_WATER, NO_FUEL, STEAM_FULL, NO_STEAM, NO_COUPLING, RESERVE_FULL, NO_POWER, NO_OUTLET,
        OUTPUT_BLOCKED, PIPE_LIMIT, PIPE_EDGE, NO_STEAM_OUTLET
    }

    // Resolve only an obstructed discharge, at most once per four-tick dispatch.
    final Status blocked(ServerLevel server, FluidPipeBlock pipe, Status fallback) {
        return blocked(server, pipe, Direction.UP, fallback);
    }

    final Status blocked(ServerLevel server, FluidPipeBlock pipe, Direction face, Status fallback) {
        var outlet = worldPosition.relative(face);
        if (LoadedBlocks.loadedState(server, outlet) == null) return Status.PIPE_EDGE;
        if (!FluidRoutes.terminal(server, outlet, face.getOpposite(), pipe))
            return pipe == SteamWorks.WATER_PIPE.get() ? Status.NO_OUTLET : Status.NO_STEAM_OUTLET;
        var route = FluidRoutes.inspect(server, worldPosition, face, pipe.medium());
        if (route.oversized()) return Status.PIPE_LIMIT;
        return route.edge() ? Status.PIPE_EDGE : fallback;
    }

    final boolean live() {
        return !isRemoved() && level instanceof ServerLevel server
                && LoadedBlocks.loadedState(server, worldPosition) != null && server.getBlockEntity(worldPosition) == this;
    }

    @Override public boolean accessible(Player player) {
        return live() && player.level() == level && level.mayInteract(player, worldPosition);
    }

    final Direction front() { return getBlockState().getValue(SteamMachineBlock.FACING); }
    final void markDirty() { if (level != null) level.blockEntityChanged(worldPosition); }
    final boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }
    abstract Status work(ServerLevel server);
    abstract int signal();

    final void run(ServerLevel server, BlockState state) {
        if (running || isRemoved()) return;
        running = true;
        try {
            status = work(server);
        } finally {
            running = false;
        }
        // An external fluid or power endpoint can remove or rotate its supplier during acceptance.
        if (isRemoved() || getBlockState() != state) return;
        int sample = displaySample();
        if (sample != lastDisplay) {
            lastDisplay = sample;
            server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
        boolean active = status == Status.WORKING;
        if (state.getValue(SteamMachineBlock.LIT) != active)
            server.setBlock(worldPosition, state.setValue(SteamMachineBlock.LIT, active), Block.UPDATE_CLIENTS);
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    // The world mesh needs just the gauge steps or drive state. Menus retain exact units.
    int displaySample() { return 0; }
    public final int displayed() { return display; }
    static int step(int amount, int capacity) {
        return amount == 0 ? 0 : 1 + amount * 7 / capacity;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.putInt("Display", displaySample());
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        display = tag.getInt("Display");
    }
    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    boolean acceptsStock(ItemStack stack) { return false; }
    void dropContents() {}

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(SteamWorks.menuType(kind), id, inventory, kind.layout(), this, slots, this);
    }
}
