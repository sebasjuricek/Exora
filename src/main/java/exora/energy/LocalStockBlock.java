package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LocalStockBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<LocalStockBlock> CODEC = simpleCodec(LocalStockBlock::new);
    public static final IntegerProperty ROLE = IntegerProperty.create("role", 0, 2);

    LocalStockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ROLE, 0));
    }

    @Override protected MapCodec<LocalStockBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ROLE);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        boolean reader = state.is(UtilityBlocks.READER.get());
        if (!reader) return net.minecraft.world.phys.shapes.Shapes.or(box(3, 2, 3, 13, 14, 13),
                box(0, 5.5, 5.5, 16, 10.5, 10.5), box(5.5, 5.5, 0, 10.5, 10.5, 16),
                box(5.5, 0, 5.5, 10.5, 16, 10.5), switch (state.getValue(FACING)) {
                    case NORTH -> box(3, 2, 13, 13, 14, 16);
                    case SOUTH -> box(3, 2, 0, 13, 14, 3);
                    case WEST -> box(13, 2, 3, 16, 14, 13);
                    default -> box(0, 2, 3, 3, 14, 13);
                });
        int edge = 1, front = 10;
        return switch (state.getValue(FACING)) {
            case NORTH -> box(edge, 2, front, 16-edge, 14, 16);
            case SOUTH -> box(edge, 2, 0, 16-edge, 14, 16-front);
            case EAST -> box(0, 2, edge, 16-front, 14, 16-edge);
            default -> box(front, 2, edge, 16, 14, 16-edge);
        };
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction side = context.getClickedFace();
        return defaultBlockState().setValue(FACING, side.getAxis().isHorizontal()
                ? side : context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LocalStockEntity(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || state.is(UtilityBlocks.READER.get()) || type != UtilityBlocks.STOCK_ENTITY.get()) return null;
        return (world, pos, current, entity) -> ((LocalStockEntity) entity).tick((ServerLevel) world);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        var held = player.getMainHandItem();
        // Sneak-place fittings. A normal use can filter any item, including cable and links.
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof LocalStockEntity device
                && device.accessible(player)) {
            if (held.isEmpty() || device.reader()) player.openMenu(device);
            else player.displayClientMessage(device.sample(player, held).message(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
