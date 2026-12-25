package exora.energy;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LocalCableBlock extends Block implements LocalPowerGrid.Conductor {
    private static final Map<Direction, BooleanProperty> CONNECTIONS = Map.of(
            Direction.DOWN, BlockStateProperties.DOWN, Direction.UP, BlockStateProperties.UP,
            Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH,
            Direction.WEST, BlockStateProperties.WEST, Direction.EAST, BlockStateProperties.EAST);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);
    private static final VoxelShape HUB = box(5, 5, 5, 11, 11, 11);
    static {
        ARMS.put(Direction.DOWN, box(6, 0, 6, 10, 5, 10));
        ARMS.put(Direction.UP, box(6, 11, 6, 10, 16, 10));
        ARMS.put(Direction.NORTH, box(6, 6, 0, 10, 10, 5));
        ARMS.put(Direction.SOUTH, box(6, 6, 11, 10, 10, 16));
        ARMS.put(Direction.WEST, box(0, 6, 6, 5, 10, 10));
        ARMS.put(Direction.EAST, box(11, 6, 6, 16, 10, 10));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator() || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            int arms = 0;
            for (var property : CONNECTIONS.values()) if (state.getValue(property)) arms++;
            player.displayClientMessage(LocalPowerGrid.exceedsLimit(server, pos)
                    ? Component.translatable("meter.exora.limit_fault")
                    : Component.translatable("cable.exora.rating", arms, rate), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private final boolean reinforced;
    private final int rate;

    @Override public int lineRate(BlockState state) { return rate; }

    public LocalCableBlock(Properties properties) { this(properties, false); }

    public LocalCableBlock(Properties properties, boolean reinforced) {
        this(properties, reinforced, reinforced ? LocalPowerGrid.REINFORCED_RATE : LocalPowerGrid.RATE);
    }

    public LocalCableBlock(Properties properties, boolean reinforced, int rate) {
        super(properties);
        if (rate <= 0) throw new IllegalArgumentException("Invalid cable rate");
        this.rate = rate;
        this.reinforced = reinforced;
        BlockState state = stateDefinition.any();
        for (var property : CONNECTIONS.values()) state = state.setValue(property, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTIONS.values().toArray(BooleanProperty[]::new));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getLevel() instanceof ServerLevel level
                ? readConnections(defaultBlockState(), level, context.getClickedPos()) : defaultBlockState();
    }

    private BlockState readConnections(BlockState state, ServerLevel level, BlockPos pos) {
        for (var entry : CONNECTIONS.entrySet()) {
            Direction side = entry.getKey();
            BlockPos neighbor = pos.relative(side);
            state = state.setValue(entry.getValue(), LocalPowerGrid.physicalTerminal(level, neighbor, side.getOpposite()));
        }
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!previous.is(this)) {
            level.invalidateCapabilities(pos);
            if (level instanceof ServerLevel server) server.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!replacement.is(this)) level.invalidateCapabilities(pos);
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        if (level instanceof ServerLevel server) server.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState updated = readConnections(state, level, pos);
        if (updated != state) level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state;
        for (Direction side : Direction.values())
            rotated = rotated.setValue(CONNECTIONS.get(rotation.rotate(side)), state.getValue(CONNECTIONS.get(side)));
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Direction side : Direction.values())
            mirrored = mirrored.setValue(CONNECTIONS.get(mirror.mirror(side)), state.getValue(CONNECTIONS.get(side)));
        return mirrored;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = reinforced ? box(4, 4, 4, 12, 12, 12) : HUB;
        for (var entry : CONNECTIONS.entrySet()) {
            if (state.getValue(entry.getValue())) shape = Shapes.or(shape, reinforced ? armoredArm(entry.getKey()) : ARMS.get(entry.getKey()));
        }
        return shape;
    }

    private static VoxelShape armoredArm(Direction side) {
        return switch (side) {
            case DOWN -> box(5, 0, 5, 11, 4, 11);
            case UP -> box(5, 12, 5, 11, 16, 11);
            case NORTH -> box(5, 5, 0, 11, 11, 4);
            case SOUTH -> box(5, 5, 12, 11, 11, 16);
            case WEST -> box(0, 5, 5, 4, 11, 11);
            case EAST -> box(12, 5, 5, 16, 11, 11);
        };
    }
}
