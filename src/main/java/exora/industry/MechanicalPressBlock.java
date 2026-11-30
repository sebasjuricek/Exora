package exora.industry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MechanicalPressBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<MechanicalPressBlock> CODEC = simpleCodec(MechanicalPressBlock::new);
    private static final VoxelShape FRAME = Shapes.or(box(0, 0, 0, 16, 4, 16), box(0, 10, 0, 16, 16, 16));
    private static final VoxelShape NORTH_SOUTH = Shapes.or(FRAME, box(1, 4, 3, 4, 10, 13), box(12, 4, 3, 15, 10, 13));
    private static final VoxelShape EAST_WEST = Shapes.or(FRAME, box(3, 4, 1, 13, 10, 4), box(3, 4, 12, 13, 10, 15));

    public MechanicalPressBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<MechanicalPressBlock> codec() {
        return CODEC;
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
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MechanicalPressEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof MechanicalPressEntity press) || !press.canPlaceItem(MechanicalPressEntity.INPUT, held))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack queued = press.getItem(MechanicalPressEntity.INPUT);
            if (!queued.isEmpty() && !ItemStack.isSameItemSameComponents(held, queued)) {
                player.displayClientMessage(Component.translatable("press.exora.input_occupied"), true);
            } else {
                int count = Math.min(held.getCount(), held.getMaxStackSize() - queued.getCount());
                press.setItem(MechanicalPressEntity.INPUT, held.copyWithCount(queued.getCount() + count));
                held.consume(count, player);
                player.displayClientMessage(press.status(player), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MechanicalPressEntity press) {
            int slot = player.isShiftKeyDown() ? MechanicalPressEntity.INPUT : MechanicalPressEntity.OUTPUT;
            ItemStack taken = press.removeItem(slot, Integer.MAX_VALUE);
            if (taken.isEmpty() && slot == MechanicalPressEntity.INPUT && !player.isSpectator()) taken = press.cancelJob(player);
            if (!taken.isEmpty()) player.getInventory().placeItemBackInInventory(taken);
            press.commitIfReady();
            player.displayClientMessage(press.status(player), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof MechanicalPressEntity press) press.commitIfReady();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !state.is(replacement.getBlock()) && level.getBlockEntity(pos) instanceof MechanicalPressEntity press)
            press.dropContents();
        super.onRemove(state, level, pos, replacement, moved);
    }
}
