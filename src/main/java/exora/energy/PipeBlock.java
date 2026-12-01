package exora.energy;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A fitting for water and steam. The same transport block is sold as a Steam Pipe and a Water Pipe
 * because the two lines behave alike; both carry the fluid their ends can take.
 */
public final class PipeBlock extends Block implements EntityBlock {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final Map<Direction, BooleanProperty> BY_DIRECTION = Map.of(
            Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH,
            Direction.WEST, WEST, Direction.UP, UP, Direction.DOWN, DOWN);
    private static final VoxelShape CORE = box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARMS = new VoxelShape[6];
    private static final MapCodec<PipeBlock> CODEC = simpleCodec(PipeBlock::new);

    static {
        ARMS[Direction.NORTH.get3DDataValue()] = box(5, 5, 0, 11, 11, 5);
        ARMS[Direction.SOUTH.get3DDataValue()] = box(5, 5, 11, 11, 11, 16);
        ARMS[Direction.WEST.get3DDataValue()] = box(0, 5, 5, 5, 11, 11);
        ARMS[Direction.EAST.get3DDataValue()] = box(11, 5, 5, 16, 11, 11);
        ARMS[Direction.DOWN.get3DDataValue()] = box(5, 0, 5, 11, 5, 11);
        ARMS[Direction.UP.get3DDataValue()] = box(5, 11, 5, 11, 16, 11);
    }

    public PipeBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (BooleanProperty property : BY_DIRECTION.values()) state = state.setValue(property, false);
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<PipeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(BY_DIRECTION.get(direction),
                    connects(context.getLevel(), context.getClickedPos(), direction));
        }
        return state;
    }

    private static boolean connects(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighbour = pos.relative(direction);
        if (level.getBlockState(neighbour).getBlock() instanceof PipeBlock) return true;
        BlockEntity entity = level.getBlockEntity(neighbour);
        return entity instanceof PipeEndpoint endpoint && endpoint.connectsPipe(direction.getOpposite());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbourState,
            LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(BY_DIRECTION.get(side), connects(level, pos, side));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Direction direction : Direction.values()) {
            if (state.getValue(BY_DIRECTION.get(direction))) {
                shape = Shapes.or(shape, ARMS[direction.get3DDataValue()]);
            }
        }
        return shape;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PipeEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (tickLevel, pos, tickState, entity) -> {
            if (entity instanceof PipeEntity pipe) pipe.serverTick();
        };
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!state.is(replacement.getBlock())) level.invalidateCapabilities(pos);
        super.onRemove(state, level, pos, replacement, moved);
    }
}
