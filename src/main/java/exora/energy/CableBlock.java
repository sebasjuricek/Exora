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
 * A copper conductor. Both tiers share this block; the tier decides the transfer budget of the
 * connected run. The model and the outline follow the faces that actually carry a connection, so a
 * corner, a straight run and a junction look different.
 */
public final class CableBlock extends Block implements EntityBlock {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final Map<Direction, BooleanProperty> BY_DIRECTION = Map.of(
            Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH,
            Direction.WEST, WEST, Direction.UP, UP, Direction.DOWN, DOWN);

    private static final VoxelShape CORE = box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape[] ARMS = new VoxelShape[6];

    static {
        ARMS[Direction.NORTH.get3DDataValue()] = box(6, 6, 0, 10, 10, 6);
        ARMS[Direction.SOUTH.get3DDataValue()] = box(6, 6, 10, 10, 10, 16);
        ARMS[Direction.WEST.get3DDataValue()] = box(0, 6, 6, 6, 10, 10);
        ARMS[Direction.EAST.get3DDataValue()] = box(10, 6, 6, 16, 10, 10);
        ARMS[Direction.DOWN.get3DDataValue()] = box(6, 0, 6, 10, 6, 10);
        ARMS[Direction.UP.get3DDataValue()] = box(6, 10, 6, 10, 16, 10);
    }

    private final CableTier tier;
    private final MapCodec<CableBlock> codec;

    public CableBlock(CableTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = simpleCodec(properties1 -> new CableBlock(tier, properties1));
        BlockState state = defaultBlockState();
        for (BooleanProperty property : BY_DIRECTION.values()) state = state.setValue(property, false);
        registerDefaultState(state);
    }

    public CableTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connectAll(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    private BlockState connectAll(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState result = state;
        for (Direction direction : Direction.values()) {
            result = result.setValue(BY_DIRECTION.get(direction),
                    connectsTo(level, pos, direction));
        }
        return result;
    }

    private boolean connectsTo(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.getBlock() instanceof CableBlock) return true;
        BlockEntity entity = level.getBlockEntity(neighborPos);
        return entity instanceof EnergyPort port && port.connectsEnergy(direction.getOpposite());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BooleanProperty property = BY_DIRECTION.get(side);
        boolean connected = neighborState.getBlock() instanceof CableBlock || connectsTo(level, pos, side);
        return state.setValue(property, connected);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return shape(state);
    }

    private static VoxelShape shape(BlockState state) {
        VoxelShape result = CORE;
        for (Direction direction : Direction.values()) {
            if (state.getValue(BY_DIRECTION.get(direction))) result = Shapes.or(result, ARMS[direction.get3DDataValue()]);
        }
        return result;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CableBlockEntity(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (!oldState.is(this) && level instanceof net.minecraft.server.level.ServerLevel server) {
            CableNetworks.of(server).markDirty(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!state.is(replacement.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel server) {
            CableNetworks.of(server).markDirty(pos);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
