package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DynamoBlock extends HorizontalDirectionalBlock implements EntityBlock {
    static final int STROKE_EVENT = 0;
    static final int DIAL_EVENT = 1;
    private static final MapCodec<DynamoBlock> CODEC = simpleCodec(DynamoBlock::new);

    private static final VoxelShape CASE = box(.5, 0, .5, 15.5, 16, 15.5);
    private static final VoxelShape NORTH = Shapes.or(CASE, box(6, 11, 0, 10, 15, .5), box(4, 4, 15.5, 12, 12, 16));
    private static final VoxelShape SOUTH = Shapes.or(CASE, box(6, 11, 15.5, 10, 15, 16), box(4, 4, 0, 12, 12, .5));
    private static final VoxelShape WEST = Shapes.or(CASE, box(0, 11, 6, .5, 15, 10), box(15.5, 4, 4, 16, 12, 12));
    private static final VoxelShape EAST = Shapes.or(CASE, box(15.5, 11, 6, 16, 15, 10), box(0, 4, 4, .5, 12, 12));

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    public DynamoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<DynamoBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DynamoEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ElectricalBlocks.DYNAMO_ENTITY.get() ? null : (world, pos, current, entity) -> {
            if (entity instanceof DynamoEntity dynamo) dynamo.schedule((ServerLevel) world);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof DynamoEntity dynamo)
            player.openMenu(new SimpleMenuProvider((id, inv, viewer) ->
                    new DynamoMenu(id, inv, dynamo, ContainerLevelAccess.create(level, pos)), getName()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int parameter) {
        if (id == DIAL_EVENT && level.getBlockEntity(pos) instanceof DynamoEntity dynamo) {
            dynamo.setDial(parameter);
            return true;
        }
        if (id == STROKE_EVENT && level.getBlockEntity(pos) instanceof DynamoEntity dynamo) {
            dynamo.animateStroke();
            return true;
        }
        return super.triggerEvent(state, level, pos, id, parameter);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (replacement.is(this) && state.getValue(FACING) != replacement.getValue(FACING))
            level.invalidateCapabilities(pos);
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DynamoEntity dynamo ? dynamo.signal() : 0;
    }
}
