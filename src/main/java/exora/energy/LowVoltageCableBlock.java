package exora.energy;

import com.mojang.serialization.MapCodec;
import exora.core.Exora;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public final class LowVoltageCableBlock extends PipeBlock {
    private static final MapCodec<LowVoltageCableBlock> CODEC = simpleCodec(LowVoltageCableBlock::new);
    private static final TagKey<Block> TERMINALS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "low_voltage_terminals"));

    public LowVoltageCableBlock(Properties properties) { super(0.125F, properties); }

    @Override
    protected MapCodec<LowVoltageCableBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = context.getClickedPos().relative(direction);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), joins(context.getLevel().getBlockState(neighbor), direction));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(side), joins(neighbor, side));
    }

    private static boolean joins(BlockState neighbor, Direction side) {
        if (neighbor.is(WorkshopGrid.DYNAMO.get())) return neighbor.getValue(DynamoBlock.FACING) == side;
        return WorkshopGrid.isConductor(neighbor) || neighbor.is(TERMINALS);
    }
}
