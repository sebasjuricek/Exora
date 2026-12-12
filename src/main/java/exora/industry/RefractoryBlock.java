package exora.industry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class RefractoryBlock extends Block {
    private static final MapCodec<RefractoryBlock> CODEC = simpleCodec(RefractoryBlock::new);
    RefractoryBlock(Properties properties) { super(properties); }
    @Override protected MapCodec<RefractoryBlock> codec() { return CODEC; }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        FurnaceStructure.invalidate(level);
    }
    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        FurnaceStructure.invalidate(level);
        super.onRemove(state, level, pos, next, moved);
    }
}
