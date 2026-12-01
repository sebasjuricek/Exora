package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WaterWheelBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<WaterWheelBlock> CODEC = simpleCodec(WaterWheelBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape NORTH_SOUTH = box(1, 1, 3, 15, 15, 13);
    private static final VoxelShape EAST_WEST = box(3, 1, 1, 13, 15, 15);
    private static final int INTERVAL = 8;

    public WaterWheelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<WaterWheelBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WaterWheelEntity(pos, state); }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!level.isClientSide && !previous.is(this)) level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
            BlockPos pos, BlockPos neighborPos) {
        if (side == Direction.DOWN && !level.isClientSide()) level.scheduleTick(pos, this, INTERVAL);
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }

    static boolean hasFlow(ServerLevel level, BlockPos pos) {
        var water = level.getFluidState(pos.below());
        return water.is(FluidTags.WATER) && !water.isSource();
    }

    public static Component flowStatus(ServerLevel level, BlockPos pos) {
        return Component.translatable(hasFlow(level, pos) ? "wheel.exora.flowing" : "wheel.exora.dry");
    }

    private static RotaryReceiver receiver(ServerLevel level, ShaftRoute.End end) {
        if (!end.reachesEndpoint() || !level.shouldTickBlocksAt(end.pos())) return null;
        if (level.getBlockEntity(end.pos()) instanceof RotaryReceiver receiver && receiver.acceptsRotary(end.port())) return receiver;
        return null;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean flowing = hasFlow(level, pos);
        if (state.getValue(POWERED) != flowing) level.setBlock(pos, state.setValue(POWERED, flowing), Block.UPDATE_CLIENTS);
        if (!flowing) return;
        var end = ShaftRoute.trace(level, pos, state.getValue(FACING));
        RotaryReceiver receiver = receiver(level, end);
        if (receiver != null) receiver.receiveRotaryWork(end.port());
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            boolean flowing = hasFlow(server, pos);
            Component status = flowStatus(server, pos);
            if (flowing) {
                var end = ShaftRoute.trace(server, pos, state.getValue(FACING));
                RotaryReceiver receiver = receiver(server, end);
                status = Component.translatable("wheel.exora.inspect", status,
                        receiver == null ? end.status() : receiver.rotaryStatus());
            }
            player.displayClientMessage(status, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
