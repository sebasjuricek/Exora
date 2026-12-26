package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Purely mechanical insulation. The arm mask is visual, never a cached route. */
public final class ItemLinkBlock extends PipeBlock {
    private static final MapCodec<ItemLinkBlock> CODEC = simpleCodec(ItemLinkBlock::new);

    ItemLinkBlock(Properties properties) {
        super(2.5f / 16, properties);
        var state = defaultBlockState();
        for (var arm : PROPERTY_BY_DIRECTION.values()) state = state.setValue(arm, false);
        registerDefaultState(state);
    }

    @Override protected MapCodec<ItemLinkBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    static boolean connects(BlockState state, Direction toward) {
        return state.is(UtilityBlocks.LINK.get()) || state.is(UtilityBlocks.CLIP.get())
                && state.getValue(LocalStockBlock.FACING) != toward;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState();
        for (var side : Direction.values()) {
            var next = context.getClickedPos().relative(side);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(context.getLevel().getBlockState(next), side));
        }
        return state;
    }

    @Override protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor world,
            BlockPos pos, BlockPos neighbor) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(other, side));
    }
}
