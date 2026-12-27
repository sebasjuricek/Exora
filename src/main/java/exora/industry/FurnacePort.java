package exora.industry;

import static exora.core.LoadedBlocks.loadedState;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandler;

/** A stateless window. A retained capability never owns stock or references an unloaded controller. */
public final class FurnacePort extends HorizontalDirectionalBlock {
    private static final MapCodec<FurnacePort> CODEC = simpleCodec(FurnacePort::new);
    FurnacePort(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }
    @Override protected MapCodec<FurnacePort> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        FurnaceStructure.invalidate(level);
        level.invalidateCapabilities(pos);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        FurnaceStructure.invalidate(level);
        level.invalidateCapabilities(pos);
        super.onRemove(state, level, pos, next, moved);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            var owner = new View(server, pos, state).owner();
            if (owner == null) player.displayClientMessage(Component.translatable("foundry.exora.unlinked"), true);
            else player.openMenu(owner);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static IItemHandler view(Level level, BlockPos pos, BlockState state, BlockEntity entity, Direction side) {
        return level instanceof ServerLevel server ? new View(server, pos.immutable(), state) : null;
    }

    static boolean disconnected(ServerLevel level, BlockPos pos, BlockState state) {
        var view = new View(level, pos, state);
        return loadedState(level, view.base()) != null && (view.fuel() || loadedState(level, view.base().below()) != null)
                && view.owner() == null;
    }

    private record View(ServerLevel level, BlockPos pos, BlockState state) implements IItemHandler {
        private boolean fuel() { return state.is(FoundryMachines.FUEL_HATCH.get()); }
        private BlockPos base() {
            Direction front = state.getValue(FACING);
            return pos.relative(fuel() ? front.getCounterClockWise() : front.getClockWise());
        }

        private FoundryEntity owner() {
            if (loadedState(level, pos) != state) return null;
            BlockPos base = base();
            var controller = connected(base);
            return controller != null || fuel() ? controller : connected(base.below());
        }

        private FoundryEntity connected(BlockPos controller) {
            BlockState block = loadedState(level, controller);
            return block != null && block.is(FoundryMachines.FURNACE_CONTROLLER.get())
                    && block.getValue(FACING) == state.getValue(FACING)
                    && level.getBlockEntity(controller) instanceof FoundryEntity machine
                    && machine.formed() ? machine : null;
        }

        private IItemHandler target() {
            var machine = owner();
            if (machine == null) return null;
            return machine.furnacePort(fuel(), machine.getBlockPos().getY() < pos.getY());
        }

        // Keep the advertised size stable across reformation. An upper port only uses lane 0.
        @Override public int getSlots() { return fuel() ? 1 : 3; }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public ItemStack getStackInSlot(int slot) {
            var port = target();
            return port != null && slot < port.getSlots() ? port.getStackInSlot(slot) : ItemStack.EMPTY;
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            var port = target();
            return port != null && slot < port.getSlots() && port.isItemValid(slot, stack);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            var port = target();
            return port != null && slot < port.getSlots() ? port.insertItem(slot, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var port = target();
            return port != null && slot < port.getSlots() ? port.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    }
}
