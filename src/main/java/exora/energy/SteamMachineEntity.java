package exora.energy;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public abstract class SteamMachineEntity extends BlockEntity implements MenuProvider, MachineMenu.View {
    final ItemStackHandler slots;
    Status status = Status.IDLE;
    private final SteamMachineBlock.Kind kind;
    private int lastSignal;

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
        OUTPUT_BLOCKED
    }

    final Direction front() { return getBlockState().getValue(SteamMachineBlock.FACING); }
    final void markDirty() { if (level != null) level.blockEntityChanged(worldPosition); }
    final boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }
    abstract Status work(ServerLevel server);
    abstract int signal();

    final void run(ServerLevel server, BlockState state) {
        status = work(server);
        boolean active = status == Status.WORKING;
        if (state.getValue(SteamMachineBlock.LIT) != active)
            server.setBlock(worldPosition, state.setValue(SteamMachineBlock.LIT, active), Block.UPDATE_CLIENTS);
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            server.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    boolean acceptsStock(ItemStack stack) { return false; }
    void dropContents() {}

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(SteamWorks.menuType(kind), id, inventory, kind.layout(), this, slots, this);
    }
}
