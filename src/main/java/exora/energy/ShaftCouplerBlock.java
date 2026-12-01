package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ShaftCouplerBlock extends Block {
    private static final MapCodec<ShaftCouplerBlock> CODEC = simpleCodec(ShaftCouplerBlock::new);
    public static final DirectionProperty INLET = DirectionProperty.create("inlet");
    public static final DirectionProperty OUTLET = DirectionProperty.create("outlet");
    public static final BooleanProperty ENGAGED = BooleanProperty.create("engaged");
    private static final VoxelShape BODY = box(4, 4, 4, 12, 12, 12);

    public ShaftCouplerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(INLET, Direction.NORTH)
                .setValue(OUTLET, Direction.EAST).setValue(ENGAGED, true));
    }

    @Override
    protected MapCodec<ShaftCouplerBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INLET, OUTLET, ENGAGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction inlet = context.getClickedFace().getOpposite();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis() != inlet.getAxis()) return defaultBlockState().setValue(INLET, inlet).setValue(OUTLET, direction);
        }
        return defaultBlockState();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(INLET, rotation.rotate(state.getValue(INLET))).setValue(OUTLET, rotation.rotate(state.getValue(OUTLET)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(INLET, mirror.mirror(state.getValue(INLET))).setValue(OUTLET, mirror.mirror(state.getValue(OUTLET)));
    }

    static Direction outlet(BlockState state, Direction inlet) {
        Direction a = state.getValue(INLET);
        Direction b = state.getValue(OUTLET);
        if (a.getAxis() == b.getAxis()) return null;
        if (inlet == a) return b;
        return inlet == b ? a : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.or(BODY, arm(state.getValue(INLET)), arm(state.getValue(OUTLET)));
    }

    private static VoxelShape arm(Direction port) {
        return switch (port) {
            case DOWN -> box(6, 0, 6, 10, 4, 10);
            case UP -> box(6, 12, 6, 10, 16, 10);
            case NORTH -> box(6, 6, 0, 10, 10, 4);
            case SOUTH -> box(6, 6, 12, 10, 10, 16);
            case WEST -> box(0, 6, 6, 4, 10, 10);
            case EAST -> box(12, 6, 6, 16, 10, 10);
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (player.isShiftKeyDown()) {
                state = state.cycle(ENGAGED);
                level.setBlockAndUpdate(pos, state);
            }
            Component status = Component.translatable("coupler.exora.engaged");
            if (!state.getValue(ENGAGED)) {
                status = Component.translatable("drive.exora.open");
            } else {
                var first = ShaftRoute.trace(server, pos, state.getValue(INLET));
                var second = ShaftRoute.trace(server, pos, state.getValue(OUTLET));
                if (first.reachesWheel() || second.reachesWheel()) {
                    status = WaterWheelBlock.flowStatus(server, first.reachesWheel() ? first.pos() : second.pos());
                }
            }
            player.displayClientMessage(status, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
