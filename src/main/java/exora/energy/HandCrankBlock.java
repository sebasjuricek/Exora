package exora.energy;

import com.mojang.serialization.MapCodec;
import exora.industry.MechanicalPressEntity;
import exora.industry.WorkshopSound;
import exora.core.LoadedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class HandCrankBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<HandCrankBlock> CODEC = simpleCodec(HandCrankBlock::new);
    public static final int STROKE_EVENT = 0;
    private static final VoxelShape NORTH = box(4.75, 9.9, 5, 11.25, 16, 16);
    private static final VoxelShape SOUTH = box(4.75, 9.9, 0, 11.25, 16, 11);
    private static final VoxelShape EAST = box(0, 9.9, 4.75, 11, 16, 11.25);
    private static final VoxelShape WEST = box(5, 9.9, 4.75, 16, 16, 11.25);

    public HandCrankBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<HandCrankBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (!face.getAxis().isHorizontal()) return null;
        BlockState mounted = defaultBlockState().setValue(FACING, face);
        return mounted.canSurvive(context.getLevel(), context.getClickedPos()) ? mounted : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction face = state.getValue(FACING);
        return level.getBlockEntity(pos.relative(face.getOpposite())) instanceof CrankReceiver receiver
                && receiver.acceptsCrank(face);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
            BlockPos pos, BlockPos neighborPos) {
        if (side == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            default -> WEST;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HandCrankBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            Direction face = state.getValue(FACING);
            BlockPos target = pos.relative(face.getOpposite());
            if (LoadedBlocks.loadedState(server, target) != null && server.mayInteract(player, target) && server.getBlockEntity(target) instanceof CrankReceiver receiver
                    && receiver.acceptsCrank(face)) {
                boolean accepted = receiver.crank(face, player);
                if (accepted) {
                    level.blockEvent(pos, this, STROKE_EVENT, 0);
                    if (receiver instanceof DynamoEntity)
                        ElectricalSound.play(server, target, ElectricalSound.WIND, .32f);
                } else if (receiver instanceof MechanicalPressEntity) {
                    WorkshopSound.play(server, pos, WorkshopSound.STOP, .19f);
                }
                if (!accepted && receiver instanceof DynamoEntity dynamo
                        && dynamo.stored() <= DynamoEntity.CAPACITY - DynamoEntity.STROKE) {
                    player.displayClientMessage(Component.translatable("dynamo.exora.reset"), true);
                    return InteractionResult.CONSUME;
                }
                player.displayClientMessage(accepted && receiver instanceof MechanicalPressEntity press && press.hasSettledOutput()
                        ? Component.translatable("press.exora.complete") : receiver.status(), true);
            } else {
                player.displayClientMessage(Component.translatable("crank.exora.no_machine"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        if (id == STROKE_EVENT && level.getBlockEntity(pos) instanceof HandCrankBlockEntity crank) {
            crank.stroke();
            return true;
        }
        return false;
    }
}
