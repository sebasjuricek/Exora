package exora.industry;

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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ElectricPressBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<ElectricPressBlock> CODEC = simpleCodec(ElectricPressBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape CASING = Shapes.or(box(.4, 0, .4, 15.6, 3.25, 15.6),
            box(3.75, 3.25, 3.75, 12.25, 4.5, 12.25), box(.7, 10.7, .7, 15.3, 16, 15.3));
    private static final VoxelShape NS = Shapes.or(CASING, box(1, 3.25, 2, 4, 10.7, 14), box(12, 3.25, 2, 15, 10.7, 14));
    private static final VoxelShape EW = Shapes.or(CASING, box(2, 3.25, 1, 14, 10.7, 4), box(2, 3.25, 12, 14, 10.7, 15));
    private static final VoxelShape NORTH = Shapes.or(NS, box(4, 3.25, 12, 12, 11, 14), box(4, 4, 14, 12, 12, 16));
    private static final VoxelShape SOUTH = Shapes.or(NS, box(4, 3.25, 2, 12, 11, 4), box(4, 4, 0, 12, 12, 2));
    private static final VoxelShape EAST = Shapes.or(EW, box(2, 3.25, 4, 4, 11, 12), box(0, 4, 4, 2, 12, 12));
    private static final VoxelShape WEST = Shapes.or(EW, box(12, 3.25, 4, 14, 11, 12), box(14, 4, 4, 16, 12, 12));

    public ElectricPressBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override protected MapCodec<ElectricPressBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, LIT); }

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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ElectricPressEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ElectricalMachines.PRESS_ENTITY.get() ? null : (world, pos, current, entity) -> {
            if (entity instanceof ElectricPressEntity press) press.run((ServerLevel) world, current);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ElectricPressEntity press)
            player.openMenu(new SimpleMenuProvider((id, inv, viewer) ->
                    new ElectricPressMenu(id, inv, press, ContainerLevelAccess.create(level, pos)), getName()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (replacement.is(this) && state.getValue(FACING) != replacement.getValue(FACING))
            level.invalidateCapabilities(pos);
        if (!level.isClientSide && !replacement.is(this) && level.getBlockEntity(pos) instanceof ElectricPressEntity press)
            press.dropContents();
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ElectricPressEntity press ? press.signal() : 0;
    }
}
