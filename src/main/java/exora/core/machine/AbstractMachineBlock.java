package exora.core.machine;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A machine with one face, a panel and a sided inventory. Using it opens the shared
 * {@link MachineMenu}; shift use collects committed output.
 */
public abstract class AbstractMachineBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private final MachineKind kind;

    protected AbstractMachineBlock(MachineKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public MachineKind kind() {
        return kind;
    }

    /** @return a fresh block of the same machine, used by the block codec. */
    protected abstract AbstractMachineBlock createMachineBlock(Properties properties);

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(this::createMachineBlock);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(0, 0, 0, 16, 16, 16);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AbstractMachineEntity machine) {
            if (player.isShiftKeyDown()) {
                collect(machine, player);
            } else {
                player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new MachineMenu(
                        kind, id, inventory, machine, ContainerLevelAccess.create(level, pos)),
                        Component.translatable(kind.titleKey())));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Shift use returns committed output to the player. */
    protected void collect(AbstractMachineEntity machine, Player player) {
        for (int slot = 0; slot < machine.getContainerSize(); slot++) {
            if (!kind.isOutput(slot)) continue;
            ItemStack stack = machine.removeItem(slot, Integer.MAX_VALUE);
            if (!stack.isEmpty()) player.getInventory().placeItemBackInInventory(stack);
        }
        player.displayClientMessage(Component.translatable(machine.status().translationKey()), true);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof AbstractMachineEntity machine)) return 0;
        int best = 0;
        for (int slot = 0; slot < machine.getContainerSize(); slot++) {
            if (!kind.isOutput(slot)) continue;
            ItemStack stack = machine.getItem(slot);
            if (stack.isEmpty()) continue;
            best = Math.max(best, 1 + 14 * stack.getCount() / stack.getMaxStackSize());
        }
        return best;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof AbstractMachineEntity machine) machine.serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof AbstractMachineEntity machine) {
            machine.dropContents();
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override
    public abstract BlockEntity newBlockEntity(BlockPos pos, BlockState state);
}
